// com/feature/operator/IntegerMaxOperator.java
package com.feature.operator;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * Integer 类型最大值算子
 */
public class IntegerMaxOperator extends BaseAggregationOperator<Integer, Integer> {
    private Map<Integer, Integer> valueCounts;
    private Integer currentMax;

    public IntegerMaxOperator(String name) {
        super(name, Integer.class, Integer.class);
        this.valueCounts = new HashMap<>();
        this.currentMax = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMax = null;
    }

    @Override
    public void addValue(Integer value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMax == null || value > currentMax) {
                currentMax = value;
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
                    recalculateMax();
                } else {
                    valueCounts.put(value, count - 1);
                }
            }
        }
    }

    private void recalculateMax() {
        currentMax = null;
        for (Integer value : valueCounts.keySet()) {
            if (currentMax == null || value > currentMax) {
                currentMax = value;
            }
        }
    }

    @Override
    public Integer getResult() {
        return currentMax != null ? currentMax : Integer.MIN_VALUE;
    }

    @Override
    public void merge(AggregationOperator<Integer, Integer> other) {
        if (other instanceof IntegerMaxOperator) {
            IntegerMaxOperator otherOp = (IntegerMaxOperator) other;
            for (Map.Entry<Integer, Integer> entry : otherOp.valueCounts.entrySet()) {
                Integer value = entry.getKey();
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
