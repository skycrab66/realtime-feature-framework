// com/feature/model/KeyExtractor.java
package com.feature.model;

import org.apache.flink.api.java.functions.KeySelector;
import org.apache.flink.types.Row;
import java.util.List;

/**
 * @author yihaibo
 */
public class KeyExtractor implements KeySelector<Row, CompositeKey> {
    private final List<String> keyFieldNames;

    public KeyExtractor(List<String> keyFieldNames) {
        this.keyFieldNames = keyFieldNames;
    }

    @Override
    public CompositeKey getKey(Row row) throws Exception {
        Object[] keys = new Object[keyFieldNames.size()];
        for (int i = 0; i < keyFieldNames.size(); i++) {
            String fieldName = keyFieldNames.get(i);
            // 直接通过字段名获取值（如果 Row 支持的话）
            Object value = row.getField(fieldName);
            keys[i] = value != null ? value.toString() : "unknown";
        }
        return new CompositeKey(keys, keyFieldNames);
    }
}
