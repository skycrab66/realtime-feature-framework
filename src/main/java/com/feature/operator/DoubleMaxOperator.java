// com/feature/operator/DoubleMaxOperator.java
package com.feature.operator;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 * Double 类型最大值算子（支持 retract 操作）
 */
public class DoubleMaxOperator extends BaseAggregationOperator<Double, Double> {
    private Map<Double, Integer> valueCounts; // 值 -> 出现次数
    private Double currentMax; // 当前最大值

    public DoubleMaxOperator(String name) {
        super(name, Double.class, Double.class);
        this.valueCounts = new HashMap<>();
        this.currentMax = null;
    }

    @Override
    public void initialize() {
        valueCounts = new HashMap<>();
        currentMax = null;
    }

    @Override
    public void addValue(Double value) {
        if (value != null) {
            valueCounts.put(value, valueCounts.getOrDefault(value, 0) + 1);
            if (currentMax == null || value > currentMax) {
                currentMax = value;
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
                    recalculateMax();
                } else {
                    valueCounts.put(value, count - 1);
                }
            }
        }
    }

    private void recalculateMax() {
        currentMax = null;
        for (Double value : valueCounts.keySet()) {
            if (currentMax == null || value > currentMax) {
                currentMax = value;
            }
        }
    }

    @Override
    public Double getResult() {
        return currentMax != null ? currentMax : Double.NEGATIVE_INFINITY;
    }

    @Override
    public void merge(AggregationOperator<Double, Double> other) {
        if (other instanceof DoubleMaxOperator) {
            DoubleMaxOperator otherOp = (DoubleMaxOperator) other;
            for (Map.Entry<Double, Integer> entry : otherOp.valueCounts.entrySet()) {
                Double value = entry.getKey();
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
