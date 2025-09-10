package com.feature.model;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

/**
 * @author yihaibo
 * 创建自定义 Key 类
 */
public class CompositeKey implements Serializable {
    private final Object[] keys;
    private final List<String> names;

    public CompositeKey(Object[] keys, List<String> names) {
        this.keys = keys != null ? keys.clone() : new Object[0];
        this.names = names;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CompositeKey that = (CompositeKey) o;
        return Arrays.equals(keys, that.keys);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(keys);
    }

    @Override
    public String toString() {
        return Arrays.toString(keys);
    }
}
