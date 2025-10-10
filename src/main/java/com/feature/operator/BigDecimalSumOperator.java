// com/feature/operator/BigDecimalSumOperator.java
package com.feature.operator;

import java.math.BigDecimal;

/**
 * @author yihaibo
 * BigDecimal 类型求和算子
 */
public class BigDecimalSumOperator extends BaseAggregationOperator<BigDecimal, BigDecimal> {
    private BigDecimal sum = BigDecimal.ZERO;
    private long count = 0;

    public BigDecimalSumOperator(String name) {
        super(name, BigDecimal.class, BigDecimal.class);
    }

    @Override
    public void initialize() {
        sum = BigDecimal.ZERO;
        count = 0;
    }

    @Override
    public void addValue(BigDecimal value) {
        if (value != null) {
            sum = sum.add(value);
            count++;
        }
    }

    @Override
    public void retractValue(BigDecimal value) {
        if (value != null) {
            sum = sum.subtract(value);
            count--;
        }
    }

    @Override
    public BigDecimal getResult() {
        return count > 0 ? sum : BigDecimal.ZERO;
    }

    @Override
    public void merge(AggregationOperator<BigDecimal, BigDecimal> other) {
        if (other instanceof BigDecimalSumOperator) {
            BigDecimalSumOperator otherOp = (BigDecimalSumOperator) other;
            this.sum = this.sum.add(otherOp.sum);
            this.count += otherOp.count;
        }
    }

    @Override
    public void clear() {
        sum = BigDecimal.ZERO;
        count = 0;
    }
}
