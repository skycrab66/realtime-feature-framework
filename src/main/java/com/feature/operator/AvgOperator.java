// com/feature/operator/AvgOperator.java
package com.feature.operator;

/**
 * @author yihaibo
 * 平均值算子
 */
public class AvgOperator extends BaseAggregationOperator<Number, Double> {
    private double sum = 0.0;
    private long count = 0;

    public AvgOperator(String name) {
        super(name, Number.class, Double.class);
    }

    @Override
    public void initialize() {
        sum = 0.0;
        count = 0;
    }

    @Override
    public void addValue(Number value) {
        if (value != null) {
            sum += value.doubleValue();
            count++;
        }
    }

    @Override
    public void retractValue(Number value) {
        if (value != null) {
            sum -= value.doubleValue();
            count--;
        }
    }

    @Override
    public Double getResult() {
        return count > 0 ? sum / count : 0.0;
    }

    @Override
    public void merge(AggregationOperator<Number, Double> other) {
        if (other instanceof AvgOperator) {
            AvgOperator otherOp = (AvgOperator) other;
            this.sum += otherOp.sum;
            this.count += otherOp.count;
        }
    }

    @Override
    public void clear() {
        sum = 0.0;
        count = 0;
    }
}
