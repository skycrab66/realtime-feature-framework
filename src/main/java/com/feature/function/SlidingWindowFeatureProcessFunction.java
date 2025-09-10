// com/feature/function/SimplifiedCorrectSlidingWindowFeatureProcessFunction.java
package com.feature.function;

import com.feature.config.DataUnit;
import com.feature.model.CompositeKey;
import com.feature.model.FeatureResult;
import com.feature.model.SlidingWindowState;
import com.feature.operator.AggregationOperator;
import com.feature.operator.TypedOperatorFactory;
import com.feature.util.RowAccessor;
import org.apache.flink.api.common.state.MapState;
import org.apache.flink.api.common.state.MapStateDescriptor;
import org.apache.flink.api.common.state.ValueState;
import org.apache.flink.api.common.state.ValueStateDescriptor;
import org.apache.flink.api.common.typeinfo.TypeInformation;
import org.apache.flink.api.common.typeinfo.Types;
import org.apache.flink.api.java.typeutils.RowTypeInfo;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.streaming.api.functions.KeyedProcessFunction;
import org.apache.flink.types.Row;
import org.apache.flink.util.Collector;
import org.apache.flink.api.common.typeinfo.TypeHint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * @author yihaibo
 *
 * 简化版正确的滑动窗口特征处理函数
 * 只需要维护定时器列表，不需要cleanupTime到eventTime的映射
 *
 * 检查点机制
 * 当Flink创建检查点时，会自动保存：
 *   1. 所有用户自定义状态（ValueState, MapState等）
 *   2. 所有已注册的定时器信息
 *   3. 定时器的时间戳和相关元数据
 *
 * 作业恢复过程
 * 作业重启时：
 *   1. 从最近的检查点恢复所有状态
 *   2. 自动重新注册之前的所有定时器
 *   3. 定时器会在正确的时间触发onTimer方法
 *
 */
public class SlidingWindowFeatureProcessFunction
        extends KeyedProcessFunction<CompositeKey, Row, FeatureResult> {

    private static final Logger logger = LoggerFactory.getLogger(SlidingWindowFeatureProcessFunction.class);

    private static final long WATERMARK_NOT_INITIALIZED = Long.MIN_VALUE;

    private final List<DataUnit> featureDefinitions;
    // TODO 类型信息应从source和expr透传，可整体封装在DataUnit
    private final Map<String, Class<?>> featureValueTypes = new HashMap<>();

    private final RowAccessor rowAccessor;

    // 存储每个时间点的数据列表 <featureName, <timestamp, List<SlidingWindowState>>>
    private Map<String, MapState<Long, List<SlidingWindowState>>> featureValueStates;

    // 直接存储算子对象 <featureName, AggregationOperator>
    // 修改状态存储
    private Map<String, ValueState<AggregationOperator<?, ?>>> featureOperators;

    // 存储所有需要清理的时间点 <featureName, Set<cleanupTime>>
    private Map<String, ValueState<Set<Long>>> cleanupTimers;

    public SlidingWindowFeatureProcessFunction(List<DataUnit> featureDefinitions, RowTypeInfo rowTypeInfo) {
        this.featureDefinitions = featureDefinitions;
        this.rowAccessor = new RowAccessor(rowTypeInfo);
    }

    @Override
    public void open(Configuration parameters) throws Exception {
        super.open(parameters);
        featureValueStates = new HashMap<>();
        featureOperators = new HashMap<>();
        cleanupTimers = new HashMap<>();

        // 为每个特征初始化状态
        for (DataUnit feature : featureDefinitions) {
            // 时间序列数据状态 - List存储同一时间的多条数据
            MapStateDescriptor<Long, List<SlidingWindowState>> valueDescriptor =
                    new MapStateDescriptor<>(
                            "feature-values-" + feature.getName(),
                            Types.LONG,
                            TypeInformation.of(new TypeHint<List<SlidingWindowState>>() {})
                    );
            featureValueStates.put(feature.getName(), getRuntimeContext().getMapState(valueDescriptor));

            // 直接存储算子对象
            ValueStateDescriptor<AggregationOperator<?, ?>> operatorDescriptor =
                    new ValueStateDescriptor<>(
                            "feature-operator-" + feature.getName(),
                            TypeInformation.of(new TypeHint<AggregationOperator<?, ?>>() {})
                    );
            featureOperators.put(feature.getName(), getRuntimeContext().getState(operatorDescriptor));

            // 存储所有清理时间点
            ValueStateDescriptor<Set<Long>> timerDescriptor =
                    new ValueStateDescriptor<>(
                            "cleanup-timers-" + feature.getName(),
                            TypeInformation.of(new TypeHint<Set<Long>>() {})
                    );
            cleanupTimers.put(feature.getName(), getRuntimeContext().getState(timerDescriptor));
        }
    }

    @Override
    public void processElement(
            Row record,
            Context context,
            Collector<FeatureResult> out) throws Exception {

        long eventTime = context.timestamp();
        if (eventTime <= 0) {
            eventTime = System.currentTimeMillis();
        }
        long currentWatermark = context.timerService().currentWatermark();
        long lateness = currentWatermark - eventTime;
        long systemTime = System.currentTimeMillis();

        logger.debug("处理元素 - 事件时间: {}, 系统时间: {}, 当前水印: {}, 延迟: {}ms",
                new Date(eventTime),
                new Date(systemTime),
                new Date(currentWatermark),
                lateness);

        // 遍历所有特征定义
        for (DataUnit feature : featureDefinitions) {
            try {
                // 1. 过滤判断
                if (!rowAccessor.filter(feature.getFilter(), record)) {
                    continue;
                }

                // 2. 解析时间窗口
                long windowSize = feature.getWindowSize();
                if (windowSize <= 0) continue;

                // 数据过期检查
                if (currentWatermark != WATERMARK_NOT_INITIALIZED && lateness > windowSize) {
                    logger.debug("跳过过期数据 - 特征: {}, 事件时间: {}, 延迟: {}ms",
                            feature.getName(), new Date(eventTime), lateness);
                    continue;
                }

                // 3. 计算表达式值
                Object valueObj = rowAccessor.eval(feature.getExpr(), record);
                if (valueObj == null) {
                    continue;
                }

                // 推断值类型
                Class<?> valueType = TypedOperatorFactory.inferValueType(valueObj);
                if(!featureValueTypes.containsKey(feature.getName())) {
                    featureValueTypes.put(feature.getName(), valueType);
                }

                // 4. 获取算子
                AggregationOperator<Object, Object> operator = getAggregationOperator(feature, valueType);

                logger.debug("operator:{}, addValue:{}, record:{}",
                        operator, valueObj, record);

                // 5. 增量聚合：添加新值
                operator.addValue(valueObj);

                // 6. 保存算子状态
                featureOperators.get(feature.getName()).update(operator);

                // 7. 存储新值到时间序列状态
                List<SlidingWindowState> stateList = featureValueStates.get(feature.getName()).get(eventTime);
                if (stateList == null) {
                    stateList = new ArrayList<>();
                }
                SlidingWindowState newState = new SlidingWindowState(eventTime, valueObj);
                stateList.add(newState);
                featureValueStates.get(feature.getName()).put(eventTime, stateList);

                // 8. 输出当前结果
                FeatureResult featureResult = createFeatureResult(
                        feature.getName(), context, operator.getResult(), eventTime);
                out.collect(featureResult);

                logger.debug("operator:{}, result:{}", operator, featureResult);

                // 9. 注册清理定时器
                long cleanupTime = eventTime + windowSize;
                registerCleanupTimer(feature.getName(), cleanupTime, context);

            } catch (Exception e) {
                logger.error("处理特征 {} 时发生错误: {}", feature.getName(), e.getMessage(), e);
            }
        }
    }

    @Override
    public void onTimer(long timestamp, OnTimerContext ctx, Collector<FeatureResult> out) throws Exception {
        logger.debug("定时器触发 - 时间戳: {}", new Date(timestamp));

        // 检查每个特征是否需要在当前时间点进行清理
        for (DataUnit feature : featureDefinitions) {
            try {
                ValueState<Set<Long>> timerState = cleanupTimers.get(feature.getName());
                Set<Long> cleanupTimes = timerState.value();

                if (cleanupTimes != null && cleanupTimes.contains(timestamp)) {
                    logger.debug("特征 {} 触发清理 - 清理时间: {}",
                            feature.getName(), new Date(timestamp));

                    // 执行滑动窗口清理逻辑
                    performSlidingWindowCleanup(feature, timestamp, ctx, out);

                    // 从清理时间集合中移除已处理的时间
                    cleanupTimes.remove(timestamp);
                    if (cleanupTimes.isEmpty()) {
                        timerState.clear();
                    } else {
                        timerState.update(cleanupTimes);
                    }

                    logger.debug("清除定时器 - 特征: {}, 清理时间: {}", feature.getName(), new Date(timestamp));
                }
            } catch (Exception e) {
                logger.error("处理定时器特征 {} 时发生错误，时间戳: {}",
                        feature.getName(), timestamp, e);
            }
        }
    }

    /**
     * 执行滑动窗口清理：遍历所有状态数据，清理过期数据
     */
    private void performSlidingWindowCleanup(
            DataUnit feature,
            long cleanupTime,
            OnTimerContext ctx,
            Collector<FeatureResult> out) throws Exception {

        logger.debug("开始执行窗口清理 - 特征: {}, 清理时间: {}",
                feature.getName(), new Date(cleanupTime));

        long windowSize = feature.getWindowSize();
        long windowStart = cleanupTime - windowSize;  // 窗口开始时间

        // 获取时间序列状态
        MapState<Long, List<SlidingWindowState>> valueState = featureValueStates.get(feature.getName());
        if (valueState == null) return;

        // 获取算子
        Class<?> valueType = featureValueTypes.get(feature.getName());
        AggregationOperator<Object, Object> operator = getAggregationOperator(feature, valueType);

        // 遍历所有时间点的数据，找出过期数据
        Iterator<Map.Entry<Long, List<SlidingWindowState>>> iterator = valueState.iterator();
        boolean hasExpiredData = false;
        List<Long> expiredEventTimes = new ArrayList<>();

        while (iterator.hasNext()) {
            Map.Entry<Long, List<SlidingWindowState>> entry = iterator.next();
            Long eventTime = entry.getKey();
            List<SlidingWindowState> stateList = entry.getValue();

            // 判断是否过期 (事件时间 <= 窗口开始时间)
            if (eventTime <= windowStart) {
                // 处理该时间点的所有数据
                for (SlidingWindowState state : stateList) {
                    // 使用retractValue撤销过期数据
                    try {
                        Object prev = operator.getResult();
                        operator.retractValue(state.getValue());
                        logger.debug("撤销过期数据 - 特征: {}, 值: {}, 之前结果: {}, 当前结果: {}, 事件时间: {}",
                                feature.getName(), state.getValue(), prev, operator.getResult(), new Date(eventTime));
                        hasExpiredData = true;
                    } catch (UnsupportedOperationException e) {
                        logger.warn("算子 {} 不支持撤销操作", feature.getAgg());
                    }
                }
                // 标记该事件时间点的数据已过期
                expiredEventTimes.add(eventTime);
            }
        }

        // 删除已过期的状态条目
        for (Long expiredEventTime : expiredEventTimes) {
            valueState.remove(expiredEventTime);
        }

        // 如果有数据被撤销，更新算子状态并输出结果
        if (hasExpiredData) {
            featureOperators.get(feature.getName()).update(operator);

            // 输出清理后的结果
            FeatureResult featureResult = createFeatureResult(
                    feature.getName() + "_cleanup", ctx, operator.getResult(), cleanupTime);
            out.collect(featureResult);

            logger.debug("窗口清理完成 - 特征: {}, 清理时间: {}, 清理事件时间数量: {}",
                    feature.getName(), new Date(cleanupTime), expiredEventTimes.size());
        }
    }

    /**
     * 注册清理定时器
     */
    private void registerCleanupTimer(String featureName, long cleanupTime, Context context) throws Exception {
        ValueState<Set<Long>> timerState = cleanupTimers.get(featureName);
        Set<Long> cleanupTimes = timerState.value();

        if (cleanupTimes == null) {
            cleanupTimes = new HashSet<>();
        }

        // 如果定时器时间已存在，则不需要重复注册
        if (!cleanupTimes.contains(cleanupTime)) {
            cleanupTimes.add(cleanupTime);
            timerState.update(cleanupTimes);
            context.timerService().registerEventTimeTimer(cleanupTime);
            logger.debug("注册清理定时器 - 特征: {}, 清理时间: {}",
                    featureName, new Date(cleanupTime));
        }
    }

    /**
     * 获取算子
     */
    private AggregationOperator<Object, Object> getAggregationOperator(DataUnit feature, Class<?> valueType) throws Exception {
        @SuppressWarnings("unchecked")
        AggregationOperator<Object, Object> operator =
                (AggregationOperator<Object, Object>) featureOperators.get(feature.getName()).value();

        if (operator == null) {
            // 创建类型化的算子
            operator = TypedOperatorFactory.createTypedOperator(
                    feature.getAgg(), feature.getName(), (Class<Object>) valueType);
            operator.initialize();
        }
        return operator;
    }

    /**
     * 创建特征结果
     */
    private FeatureResult createFeatureResult(
            String featureName,
            Context context,
            Object value,
            long timestamp) {

        FeatureResult featureResult = new FeatureResult();
        featureResult.setFeatureName(featureName);
        featureResult.setKey(context.getCurrentKey());
        featureResult.setValue(value);
        featureResult.setTimestamp(timestamp);
        return featureResult;
    }

}
