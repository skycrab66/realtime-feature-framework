// com/feature/operator/BigDecimalMaxOperator.java
package com.feature.operator;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * BigDecimal 类型最大值算子
 */
public class BigDecimalMaxOperator extends BaseAggregationOperator<BigDecimal, BigDecimal> {
    private Map<BigDecimal, Integer> valueCounts;
    private BigDecimal currentMax;

    public BigDecimalMaxOperator(String name) {
        super(name, BigDecimal.class, BigDecimal.class);
        this.valueCounts = new HashMap<>();
        this.currentMax = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMax = null;
    }

    @Override
    public void addValue(BigDecimal value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMax == null || value.compareTo(currentMax) > 0) {
                currentMax = value;
            }
        }
    }

    @Override
    public void retractValue(BigDecimal value) {
        if (value != null) {
            Integer count = valueCounts.get(value);
            if (count != null) {
                if (count <= 1) {
                    valueCounts.remove(value);
                    recalculateMax();
                } else {
                    valueCounts.put(value, count - 1);
                }
            }
        }
    }

    private void recalculateMax() {
        currentMax = null;
        for (BigDecimal value : valueCounts.keySet()) {
            if (currentMax == null || value.compareTo(currentMax) > 0) {
                currentMax = value;
            }
        }
    }

    @Override
    public BigDecimal getResult() {
        return currentMax != null ? currentMax : BigDecimal.valueOf(Double.NEGATIVE_INFINITY);
    }

    @Override
    public void merge(AggregationOperator<BigDecimal, BigDecimal> other) {
        if (other instanceof BigDecimalMaxOperator) {
            BigDecimalMaxOperator otherOp = (BigDecimalMaxOperator) other;
            for (Map.Entry<BigDecimal, Integer> entry : otherOp.valueCounts.entrySet()) {
                BigDecimal value = entry.getKey();
                Integer count = entry.getValue();
                valueCounts.put(value, valueCounts.getOrDefault(value, 0) + count);
                if (currentMax == null || value.compareTo(currentMax) > 0) {
                    currentMax = value;
                }
            }
        }
    }

    @Override
    public void clear() {
        valueCounts.clear();
        currentMax = null;
    }
}
