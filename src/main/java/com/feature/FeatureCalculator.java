// src/main/java/com/feature/FeatureCalculator.java
package com.feature;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.feature.config.FeatureConfig;
import com.feature.config.DataUnit;
import com.feature.factory.SinkFactory;
import com.feature.factory.SourceFactory;
import com.feature.function.SlidingWindowFeatureProcessFunction;
import com.feature.model.CompositeKey;
import com.feature.model.KeyExtractor;
import com.feature.model.FeatureResult;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.java.typeutils.RowTypeInfo;
import org.apache.flink.streaming.api.TimeCharacteristic;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.datastream.KeyedStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.types.Row;

import java.io.File;
import java.time.Duration;
import java.util.List;

/**
 * @author yihaibo
 */
public class FeatureCalculator {
    public static void main(String[] args) throws Exception {
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
        env.setStreamTimeCharacteristic(TimeCharacteristic.EventTime);

        // 1. 解析配置
        FeatureConfig config = loadConfig("src/main/resources/config2.json");

        // 2. 创建 Source (现在返回 Row)
        DataStream<Row> sourceStream = SourceFactory.create(env, config.getSource());

        // 3. 提取时间戳和Watermark
        DataStream<Row> timedStream = sourceStream
                .assignTimestampsAndWatermarks(
                        WatermarkStrategy
                                .<Row>forBoundedOutOfOrderness(Duration.ofSeconds(2))
                                .withTimestampAssigner((row, recordTimestamp) -> {
                                    Object timestampObj = row.getField("timestamp");
                                    if (timestampObj instanceof Number) {
                                        return ((Number) timestampObj).longValue();
                                    }
                                    return System.currentTimeMillis();
                                })
                );
        // 获取 RowTypeInfo
        RowTypeInfo rowTypeInfo = (RowTypeInfo) timedStream.getType();

        List<DataUnit> dataUnits = config.getDataUnitList();
        List<String> keyFieldName = dataUnits.get(0).getGroupBy();

        KeyedStream<Row, CompositeKey> keyedStream = timedStream
                .keyBy(new KeyExtractor(keyFieldName));

        // 4. 应用多特征处理函数 (需要修改为处理 Row)
        DataStream<FeatureResult> featureStream = keyedStream
                .process(new SlidingWindowFeatureProcessFunction(dataUnits, rowTypeInfo));

        // 5. 输出到 Sink
        SinkFactory.write(featureStream, config.getSink());

        env.execute("Multi-Feature Real-time Calculation Job");
    }

    private static FeatureConfig loadConfig(String path) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(new File(path), FeatureConfig.class);
    }
}
