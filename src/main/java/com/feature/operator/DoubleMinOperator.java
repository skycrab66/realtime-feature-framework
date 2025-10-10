// com/feature/operator/DoubleMinOperator.java
package com.feature.operator;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * Double 类型最小值算子
 */
public class DoubleMinOperator extends BaseAggregationOperator<Double, Double> {
    private Map<Double, Integer> valueCounts;
    private Double currentMin;

    public DoubleMinOperator(String name) {
        super(name, Double.class, Double.class);
        this.valueCounts = new HashMap<>();
        this.currentMin = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMin = null;
    }

    @Override
    public void addValue(Double value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMin == null || value < currentMin) {
                currentMin = value;
            }
        }
    }

    @Override
    public void retractValue(Double value) {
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
        for (Double value : valueCounts.keySet()) {
            if (currentMin == null || value < currentMin) {
                currentMin = value;
            }
        }
    }

    @Override
    public Double getResult() {
        return currentMin != null ? currentMin : Double.POSITIVE_INFINITY;
    }

    @Override
    public void merge(AggregationOperator<Double, Double> other) {
        if (other instanceof DoubleMinOperator) {
            DoubleMinOperator otherOp = (DoubleMinOperator) other;
            for (Map.Entry<Double, Integer> entry : otherOp.valueCounts.entrySet()) {
                Double value = entry.getKey();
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
