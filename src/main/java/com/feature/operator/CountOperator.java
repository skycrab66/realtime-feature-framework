// com/feature/operator/CountOperator.java
package com.feature.operator;

/**
 * @author yihaibo
 * 计数算子
 */
public class CountOperator extends BaseAggregationOperator<Object, Long> {
    private long count = 0;

    public CountOperator(String name) {
        super(name, Object.class, Long.class);
    }

    @Override
    public void initialize() {
        count = 0;
    }

    @Override
    public void addValue(Object value) {
        count++;
    }

    @Override
    public void retractValue(Object value) {
        count--;
    }

    @Override
    public Long getResult() {
        return count;
    }

    @Override
    public void merge(AggregationOperator<Object, Long> other) {
        if (other instanceof CountOperator) {
            CountOperator otherOp = (CountOperator) other;
            this.count += otherOp.count;
        }
    }

    @Override
    public void clear() {
        count = 0;
    }
}
