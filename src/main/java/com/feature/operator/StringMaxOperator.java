// com/feature/operator/StringMaxOperator.java
package com.feature.operator;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * String 类型最大值算子（字典序）
 */
public class StringMaxOperator extends BaseAggregationOperator<String, String> {
    private Map<String, Integer> valueCounts;
    private String currentMax;

    public StringMaxOperator(String name) {
        super(name, String.class, String.class);
        this.valueCounts = new HashMap<>();
        this.currentMax = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMax = null;
    }

    @Override
    public void addValue(String value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMax == null || value.compareTo(currentMax) > 0) {
                currentMax = value;
            }
        }
    }

    @Override
    public void retractValue(String value) {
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
        for (String value : valueCounts.keySet()) {
            if (currentMax == null || value.compareTo(currentMax) > 0) {
                currentMax = value;
            }
        }
    }

    @Override
    public String getResult() {
        return currentMax;
    }

    @Override
    public void merge(AggregationOperator<String, String> other) {
        if (other instanceof StringMaxOperator) {
            StringMaxOperator otherOp = (StringMaxOperator) other;
            for (Map.Entry<String, Integer> entry : otherOp.valueCounts.entrySet()) {
                String value = entry.getKey();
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
