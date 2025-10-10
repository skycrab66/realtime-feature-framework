// com/feature/operator/BaseAggregationOperator.java
package com.feature.operator;

/**
 * @author yihaibo
 * 泛型聚合算子基类
 * @param <T> 输入值类型
 * @param <R> 输出结果类型
 */
public abstract class BaseAggregationOperator<T, R> implements AggregationOperator<T, R> {
    protected final String name;
    protected final Class<T> valueType;
    protected final Class<R> resultType;

    public BaseAggregationOperator(String name, Class<T> valueType, Class<R> resultType) {
        this.name = name;
        this.valueType = valueType;
        this.resultType = resultType;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Class<T> getValueType() {
        return valueType;
    }

    @Override
    public String toString() {
        return "BaseAggregationOperator{" +
                "name='" + name + '\'' +
                ", valueType=" + valueType +
                ", resultType=" + resultType +
                '}';
    }

    @Override
    public Class<R> getResultType() {
        return resultType;
    }

    @Override
    public void retractValue(T value) throws UnsupportedOperationException {
        throw new UnsupportedOperationException("Retract not supported for " + getName());
    }

    @Override
    public void merge(AggregationOperator<T, R> other) {
        throw new UnsupportedOperationException("Merge not supported for " + getName());
    }


}
