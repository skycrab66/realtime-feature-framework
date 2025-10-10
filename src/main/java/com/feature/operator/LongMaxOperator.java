// com/feature/operator/LongMaxOperator.java
package com.feature.operator;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * Long 类型最大值算子
 */
public class LongMaxOperator extends BaseAggregationOperator<Long, Long> {
    private Map<Long, Integer> valueCounts;
    private Long currentMax;

    public LongMaxOperator(String name) {
        super(name, Long.class, Long.class);
        this.valueCounts = new HashMap<>();
        this.currentMax = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMax = null;
    }

    @Override
    public void addValue(Long value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMax == null || value > currentMax) {
                currentMax = value;
            }
        }
    }

    @Override
    public void retractValue(Long value) {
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
        for (Long value : valueCounts.keySet()) {
            if (currentMax == null || value > currentMax) {
                currentMax = value;
            }
        }
    }

    @Override
    public Long getResult() {
        return currentMax != null ? currentMax : Long.MIN_VALUE;
    }

    @Override
    public void merge(AggregationOperator<Long, Long> other) {
        if (other instanceof LongMaxOperator) {
            LongMaxOperator otherOp = (LongMaxOperator) other;
            for (Map.Entry<Long, Integer> entry : otherOp.valueCounts.entrySet()) {
                Long value = entry.getKey();
                Integer count = entry.getValue();
                valueCounts.put(value, valueCounts.getOrDefault(value, 0) + count);
                if (currentMax == null || value > currentMax) {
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
