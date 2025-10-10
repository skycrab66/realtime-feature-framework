// com/feature/operator/AggregationOperator.java
package com.feature.operator;

import java.io.Serializable;

/**
 * @author yihaibo
 * 泛型聚合算子接口
 * @param <T> 输入值类型
 * @param <R> 输出结果类型
 */
public interface AggregationOperator<T, R> extends Serializable {
    /**
     * 初始化算子状态
     */
    void initialize();

    /**
     * 添加新值到算子
     */
    void addValue(T value);

    /**
     * 撤销操作 - 从聚合结果中减去指定值
     */
    void retractValue(T value) throws UnsupportedOperationException;

    /**
     * 获取当前聚合结果
     */
    R getResult();

    /**
     * 合并另一个算子的状态
     */
    void merge(AggregationOperator<T, R> other);

    /**
     * 清理资源
     */
    void clear();

    /**
     * 获取算子名称
     */
    String getName();

    /**
     * 获取值类型
     */
    Class<T> getValueType();

    /**
     * 获取结果类型
     */
    Class<R> getResultType();
}
