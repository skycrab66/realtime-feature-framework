// com/feature/operator/IntegerMinOperator.java
package com.feature.operator;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * Integer 类型最小值算子
 */
public class IntegerMinOperator extends BaseAggregationOperator<Integer, Integer> {
    private Map<Integer, Integer> valueCounts;
    private Integer currentMin;

    public IntegerMinOperator(String name) {
        super(name, Integer.class, Integer.class);
        this.valueCounts = new HashMap<>();
        this.currentMin = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMin = null;
    }

    @Override
    public void addValue(Integer value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMin == null || value < currentMin) {
                currentMin = value;
            }
        }
    }

    @Override
    public void retractValue(Integer value) {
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
        for (Integer value : valueCounts.keySet()) {
            if (currentMin == null || value < currentMin) {
                currentMin = value;
            }
        }
    }

    @Override
    public Integer getResult() {
        return currentMin != null ? currentMin : Integer.MAX_VALUE;
    }

    @Override
    public void merge(AggregationOperator<Integer, Integer> other) {
        if (other instanceof IntegerMinOperator) {
            IntegerMinOperator otherOp = (IntegerMinOperator) other;
            for (Map.Entry<Integer, Integer> entry : otherOp.valueCounts.entrySet()) {
                Integer value = entry.getKey();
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
