// com/feature/operator/FloatMinOperator.java
package com.feature.operator;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * Float 类型最小值算子
 */
public class FloatMinOperator extends BaseAggregationOperator<Float, Float> {
    private Map<Float, Integer> valueCounts;
    private Float currentMin;

    public FloatMinOperator(String name) {
        super(name, Float.class, Float.class);
        this.valueCounts = new HashMap<>();
        this.currentMin = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMin = null;
    }

    @Override
    public void addValue(Float value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMin == null || value < currentMin) {
                currentMin = value;
            }
        }
    }

    @Override
    public void retractValue(Float value) {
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
        for (Float value : valueCounts.keySet()) {
            if (currentMin == null || value < currentMin) {
                currentMin = value;
            }
        }
    }

    @Override
    public Float getResult() {
        return currentMin != null ? currentMin : Float.POSITIVE_INFINITY;
    }

    @Override
    public void merge(AggregationOperator<Float, Float> other) {
        if (other instanceof FloatMinOperator) {
            FloatMinOperator otherOp = (FloatMinOperator) other;
            for (Map.Entry<Float, Integer> entry : otherOp.valueCounts.entrySet()) {
                Float value = entry.getKey();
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
