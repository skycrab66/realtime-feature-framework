// com/feature/operator/LongSumOperator.java
package com.feature.operator;

/**
 * @author yihaibo
 * Long 类型求和算子
 */
public class LongSumOperator extends BaseAggregationOperator<Long, Long> {
    private long sum = 0L;
    private long count = 0;

    public LongSumOperator(String name) {
        super(name, Long.class, Long.class);
    }

    @Override
    public void initialize() {
        sum = 0L;
        count = 0;
    }

    @Override
    public void addValue(Long value) {
        if (value != null) {
            sum += value;
            count++;
        }
    }

    @Override
    public void retractValue(Long value) {
        if (value != null) {
            sum -= value;
            count--;
        }
    }

    @Override
    public Long getResult() {
        return count > 0 ? sum : 0L;
    }

    @Override
    public void merge(AggregationOperator<Long, Long> other) {
        if (other instanceof LongSumOperator) {
            LongSumOperator otherOp = (LongSumOperator) other;
            this.sum += otherOp.sum;
            this.count += otherOp.count;
        }
    }

    @Override
    public void clear() {
        sum = 0L;
        count = 0;
    }
}
