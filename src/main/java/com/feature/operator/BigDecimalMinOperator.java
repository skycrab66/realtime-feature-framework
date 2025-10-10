// com/feature/operator/BigDecimalMinOperator.java
package com.feature.operator;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * BigDecimal 类型最小值算子
 */
public class BigDecimalMinOperator extends BaseAggregationOperator<BigDecimal, BigDecimal> {
    private Map<BigDecimal, Integer> valueCounts;
    private BigDecimal currentMin;

    public BigDecimalMinOperator(String name) {
        super(name, BigDecimal.class, BigDecimal.class);
        this.valueCounts = new HashMap<>();
        this.currentMin = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMin = null;
    }

    @Override
    public void addValue(BigDecimal value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMin == null || value.compareTo(currentMin) < 0) {
                currentMin = value;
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
                    recalculateMin();
                } else {
                    valueCounts.put(value, count - 1);
                }
            }
        }
    }

    private void recalculateMin() {
        currentMin = null;
        for (BigDecimal value : valueCounts.keySet()) {
            if (currentMin == null || value.compareTo(currentMin) < 0) {
                currentMin = value;
            }
        }
    }

    @Override
    public BigDecimal getResult() {
        return currentMin != null ? currentMin : BigDecimal.valueOf(Double.POSITIVE_INFINITY);
    }

    @Override
    public void merge(AggregationOperator<BigDecimal, BigDecimal> other) {
        if (other instanceof BigDecimalMinOperator) {
            BigDecimalMinOperator otherOp = (BigDecimalMinOperator) other;
            for (Map.Entry<BigDecimal, Integer> entry : otherOp.valueCounts.entrySet()) {
                BigDecimal value = entry.getKey();
                Integer count = entry.getValue();
                valueCounts.put(value, valueCounts.getOrDefault(value, 0) + count);
                if (currentMin == null || value.compareTo(currentMin) < 0) {
                    currentMin = value;
                }
            }
        }
    }

    @Override
    public void clear() {
        valueCounts.clear();
        currentMin = null;
    }
}
