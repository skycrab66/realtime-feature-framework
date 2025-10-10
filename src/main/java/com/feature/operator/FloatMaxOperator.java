// com/feature/operator/FloatMaxOperator.java
package com.feature.operator;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * Float 类型最大值算子
 */
public class FloatMaxOperator extends BaseAggregationOperator<Float, Float> {
    private Map<Float, Integer> valueCounts;
    private Float currentMax;

    public FloatMaxOperator(String name) {
        super(name, Float.class, Float.class);
        this.valueCounts = new HashMap<>();
        this.currentMax = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMax = null;
    }

    @Override
    public void addValue(Float value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMax == null || value > currentMax) {
                currentMax = value;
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
                    recalculateMax();
                } else {
                    valueCounts.put(value, count - 1);
                }
            }
        }
    }

    private void recalculateMax() {
        currentMax = null;
        for (Float value : valueCounts.keySet()) {
            if (currentMax == null || value > currentMax) {
                currentMax = value;
            }
        }
    }

    @Override
    public Float getResult() {
        return currentMax != null ? currentMax : Float.NEGATIVE_INFINITY;
    }

    @Override
    public void merge(AggregationOperator<Float, Float> other) {
        if (other instanceof FloatMaxOperator) {
            FloatMaxOperator otherOp = (FloatMaxOperator) other;
            for (Map.Entry<Float, Integer> entry : otherOp.valueCounts.entrySet()) {
                Float value = entry.getKey();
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
