// com/feature/util/TypeInferenceUtil.java
package com.feature.util;

import java.math.BigDecimal;
import java.math.BigInteger;

public class TypeInferenceUtil {

    public static Class<?> inferValueType(Object value) {
        if (value == null) {
            return Object.class;
        }
        return value.getClass();
    }

    public static Class<?> getNumericType(Class<?> type1, Class<?> type2) {
        // 数值类型提升规则
        if (type1 == Double.class || type2 == Double.class) {
            return Double.class;
        } else if (type1 == Float.class || type2 == Float.class) {
            return Double.class; // Float 提升为 Double
        } else if (type1 == Long.class || type2 == Long.class) {
            return Long.class;
        } else if (type1 == Integer.class || type2 == Integer.class) {
            return Integer.class;
        } else if (type1 == BigInteger.class || type2 == BigInteger.class) {
            return BigInteger.class;
        } else if (type1 == BigDecimal.class || type2 == BigDecimal.class) {
            return BigDecimal.class;
        }

        return Double.class; // 默认返回 Double
    }
}
