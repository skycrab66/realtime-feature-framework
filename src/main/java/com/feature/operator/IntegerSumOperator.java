// com/feature/operator/IntegerSumOperator.java
package com.feature.operator;

/**
 * @author yihaibo
 * Integer 类型求和算子
 */
public class IntegerSumOperator extends BaseAggregationOperator<Integer, Integer> {
    private int sum = 0;
    private long count = 0;

    public IntegerSumOperator(String name) {
        super(name, Integer.class, Integer.class);
    }

    @Override
    public void initialize() {
        sum = 0;
        count = 0;
    }

    @Override
    public void addValue(Integer value) {
        if (value != null) {
            sum += value;
            count++;
        }
    }

    @Override
    public void retractValue(Integer value) {
        if (value != null) {
            sum -= value;
            count--;
        }
    }

    @Override
    public Integer getResult() {
        return count > 0 ? sum : 0;
    }

    @Override
    public void merge(AggregationOperator<Integer, Integer> other) {
        if (other instanceof IntegerSumOperator) {
            IntegerSumOperator otherOp = (IntegerSumOperator) other;
            this.sum += otherOp.sum;
            this.count += otherOp.count;
        }
    }

    @Override
    public void clear() {
        sum = 0;
        count = 0;
    }
}
