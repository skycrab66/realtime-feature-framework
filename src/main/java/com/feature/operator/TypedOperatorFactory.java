// com/feature/operator/TypedOperatorFactory.java
package com.feature.operator;

import java.math.BigDecimal;

/**
 * @author yihaibo
 */
public class TypedOperatorFactory {

    @SuppressWarnings("unchecked")
    public static <T, R> AggregationOperator<T, R> createTypedOperator(
            String aggType,
            String featureName,
            Class<T> valueType) {

        switch (aggType.toLowerCase()) {
            case "sum":
                return (AggregationOperator<T, R>) createSumOperator(valueType, featureName);
            case "max":
                return (AggregationOperator<T, R>) createMaxOperator(valueType, featureName);
            case "min":
                return (AggregationOperator<T, R>) createMinOperator(valueType, featureName);
            case "count":
                return (AggregationOperator<T, R>) new CountOperator(featureName);
            case "avg":
                return (AggregationOperator<T, R>) createAvgOperator(valueType, featureName);
            default:
                throw new IllegalArgumentException("Unsupported aggregation type: " + aggType);
        }
    }

    private static AggregationOperator<?, ?> createSumOperator(Class<?> valueType, String name) {
        if (valueType == Integer.class || valueType == int.class) {
            return new IntegerSumOperator(name);
        } else if (valueType == Long.class || valueType == long.class) {
            return new LongSumOperator(name);
        } else if (valueType == Double.class || valueType == double.class) {
            return new DoubleSumOperator(name);
        } else if (valueType == Float.class || valueType == float.class) {
            return new FloatSumOperator(name);
        } else if (valueType == BigDecimal.class) {
            return new BigDecimalSumOperator(name);
        }
        throw new IllegalArgumentException("Cannot perform sum on type: " + valueType);
    }

    private static AggregationOperator<?, ?> createMaxOperator(Class<?> valueType, String name) {
        if (Number.class.isAssignableFrom(valueType)) {
            if (valueType == Integer.class || valueType == int.class) {
                return new IntegerMaxOperator(name);
            } else if (valueType == Long.class || valueType == long.class) {
                return new LongMaxOperator(name);
            } else if (valueType == Double.class || valueType == double.class) {
                return new DoubleMaxOperator(name);
            } else if (valueType == Float.class || valueType == float.class) {
                return new FloatMaxOperator(name);
            } else if (valueType == BigDecimal.class) {
                return new BigDecimalMaxOperator(name);
            }
        } else if (valueType == String.class) {
            return new StringMaxOperator(name);
        }
        throw new IllegalArgumentException("Cannot perform max on type: " + valueType);
    }

    private static AggregationOperator<?, ?> createMinOperator(Class<?> valueType, String name) {
        if (Number.class.isAssignableFrom(valueType)) {
            if (valueType == Integer.class || valueType == int.class) {
                return new IntegerMinOperator(name);
            } else if (valueType == Long.class || valueType == long.class) {
                return new LongMinOperator(name);
            } else if (valueType == Double.class || valueType == double.class) {
                return new DoubleMinOperator(name);
            } else if (valueType == Float.class || valueType == float.class) {
                return new FloatMinOperator(name);
            } else if (valueType == BigDecimal.class) {
                return new BigDecimalMinOperator(name);
            }
        } else if (valueType == String.class) {
            return new StringMinOperator(name);
        }
        throw new IllegalArgumentException("Cannot perform min on type: " + valueType);
    }

    private static AggregationOperator<?, ?> createAvgOperator(Class<?> valueType, String name) {
        if (Number.class.isAssignableFrom(valueType)) {
            return new AvgOperator(name);
        }
        throw new IllegalArgumentException("Cannot perform avg on non-numeric type: " + valueType);
    }

    // 根据实际值推断类型
    public static Class<?> inferValueType(Object value) {
        if (value == null) {
            return Object.class;
        }
        return value.getClass();
    }
}
