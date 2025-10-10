// com/feature/operator/FloatSumOperator.java
package com.feature.operator;

/**
 * @author yihaibo
 * Float 类型求和算子
 */
public class FloatSumOperator extends BaseAggregationOperator<Float, Float> {
    private float sum = 0.0f;
    private long count = 0;

    public FloatSumOperator(String name) {
        super(name, Float.class, Float.class);
    }

    @Override
    public void initialize() {
        sum = 0.0f;
        count = 0;
    }

    @Override
    public void addValue(Float value) {
        if (value != null) {
            sum += value;
            count++;
        }
    }

    @Override
    public void retractValue(Float value) {
        if (value != null) {
            sum -= value;
            count--;
        }
    }

    @Override
    public Float getResult() {
        return count > 0 ? sum : 0.0f;
    }

    @Override
    public void merge(AggregationOperator<Float, Float> other) {
        if (other instanceof FloatSumOperator) {
            FloatSumOperator otherOp = (FloatSumOperator) other;
            this.sum += otherOp.sum;
            this.count += otherOp.count;
        }
    }

    @Override
    public void clear() {
        sum = 0.0f;
        count = 0;
    }
}
