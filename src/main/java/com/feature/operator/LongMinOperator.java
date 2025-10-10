// com/feature/operator/LongMinOperator.java
package com.feature.operator;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * Long 类型最小值算子
 */
public class LongMinOperator extends BaseAggregationOperator<Long, Long> {
    private Map<Long, Integer> valueCounts;
    private Long currentMin;

    public LongMinOperator(String name) {
        super(name, Long.class, Long.class);
        this.valueCounts = new HashMap<>();
        this.currentMin = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMin = null;
    }

    @Override
    public void addValue(Long value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMin == null || value < currentMin) {
                currentMin = value;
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
                    recalculateMin();
                } else {
                    valueCounts.put(value, count - 1);
                }
            }
        }
    }

    private void recalculateMin() {
        currentMin = null;
        for (Long value : valueCounts.keySet()) {
            if (currentMin == null || value < currentMin) {
                currentMin = value;
            }
        }
    }

    @Override
    public Long getResult() {
        return currentMin != null ? currentMin : Long.MAX_VALUE;
    }

    @Override
    public void merge(AggregationOperator<Long, Long> other) {
        if (other instanceof LongMinOperator) {
            LongMinOperator otherOp = (LongMinOperator) other;
            for (Map.Entry<Long, Integer> entry : otherOp.valueCounts.entrySet()) {
                Long value = entry.getKey();
                Integer count = entry.getValue();
                valueCounts.put(value, valueCounts.getOrDefault(value, 0) + count);
                if (currentMin == null || value < currentMin) {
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
