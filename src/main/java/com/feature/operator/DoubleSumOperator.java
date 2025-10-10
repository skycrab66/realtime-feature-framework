// com/feature/operator/DoubleSumOperator.java
package com.feature.operator;

/**
 * @author yihaibo
 * Double 类型求和算子
 */
public class DoubleSumOperator extends BaseAggregationOperator<Double, Double> {
    private double sum = 0.0;
    private long count = 0;

    public DoubleSumOperator(String name) {
        super(name, Double.class, Double.class);
    }

    @Override
    public void initialize() {
        sum = 0.0;
        count = 0;
    }

    @Override
    public void addValue(Double value) {
        if (value != null) {
            sum += value;
            count++;
        }
    }

    @Override
    public void retractValue(Double value) {
        if (value != null) {
            sum -= value;
            count--;
        }
    }

    @Override
    public Double getResult() {
        return count > 0 ? sum : 0.0;
    }

    @Override
    public void merge(AggregationOperator<Double, Double> other) {
        if (other instanceof DoubleSumOperator) {
            DoubleSumOperator otherOp = (DoubleSumOperator) other;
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
