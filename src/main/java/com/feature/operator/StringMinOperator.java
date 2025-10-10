// com/feature/operator/StringMinOperator.java
package com.feature.operator;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * String 类型最小值算子（字典序）
 */
public class StringMinOperator extends BaseAggregationOperator<String, String> {
    private Map<String, Integer> valueCounts;
    private String currentMin;

    public StringMinOperator(String name) {
        super(name, String.class, String.class);
        this.valueCounts = new HashMap<>();
        this.currentMin = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMin = null;
    }

    @Override
    public void addValue(String value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMin == null || value.compareTo(currentMin) < 0) {
                currentMin = value;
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
                    recalculateMin();
                } else {
                    valueCounts.put(value, count - 1);
                }
            }
        }
    }

    private void recalculateMin() {
        currentMin = null;
        for (String value : valueCounts.keySet()) {
            if (currentMin == null || value.compareTo(currentMin) < 0) {
                currentMin = value;
            }
        }
    }

    @Override
    public String getResult() {
        return currentMin;
    }

    @Override
    public void merge(AggregationOperator<String, String> other) {
        if (other instanceof StringMinOperator) {
            StringMinOperator otherOp = (StringMinOperator) other;
            for (Map.Entry<String, Integer> entry : otherOp.valueCounts.entrySet()) {
                String value = entry.getKey();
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
