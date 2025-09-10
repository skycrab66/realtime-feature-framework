package com.feature.util;

import com.ql.util.express.DefaultContext;
import com.ql.util.express.ExpressRunner;
import com.ql.util.express.IExpressContext;
import org.apache.flink.api.java.typeutils.RowTypeInfo;
import org.apache.flink.types.Row;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * @author yihaibo
 */
public class RowAccessor implements Serializable {
    private static final Logger logger = LoggerFactory.getLogger(RowAccessor.class);

    private static final ExpressRunner runner = new ExpressRunner();

    private final RowTypeInfo rowTypeInfo;
    private final Map<String, Integer> fieldIndexCache;
    private final String[] fieldNames;

    public RowAccessor(RowTypeInfo rowTypeInfo) {
        this.rowTypeInfo = rowTypeInfo;
        this.fieldNames = rowTypeInfo.getFieldNames();
        this.fieldIndexCache = new HashMap<>();
        initializeFieldIndexCache();
    }

    private void initializeFieldIndexCache() {
        for (int i = 0; i < fieldNames.length; i++) {
            fieldIndexCache.put(fieldNames[i], i);
        }
    }

    public Object getFieldValue(Row row, String fieldName) {
        Integer index = fieldIndexCache.get(fieldName);
        return index != null ? row.getField(index) : null;
    }

    public int getFieldIndex(String fieldName) {
        return fieldIndexCache.getOrDefault(fieldName, -1);
    }

    public <T> T getFieldValueAs(Row row, String fieldName, Class<T> targetType) {
        Object value = getFieldValue(row, fieldName);
        if (value != null && targetType.isInstance(value)) {
            return targetType.cast(value);
        }
        return null;
    }

    public Map<String, Object> rowToMap(Row row) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < fieldNames.length; i++) {
            map.put(fieldNames[i], row.getField(i));
        }
        return map;
    }

    public String[] getFieldNames() {
        return fieldNames;
    }

    private IExpressContext<String, Object> createContext(Row row) {
        IExpressContext<String, Object> context = new DefaultContext<>();
        for (int i = 0; i < fieldNames.length; i++) {
            context.put(fieldNames[i], row.getField(i));
        }
        return context;
    }

    // 添加直接 eval 的方法
    public Object eval(String expr, Row row) {
        try {
            IExpressContext<String, Object> context = createContext(row);
            return runner.execute(expr, context, null, true, false);
        } catch (Exception e) {
            logger.error("QLExpress eval error: {}", expr, e);
            return null;
        }
    }

    // 添加直接 filter 的方法
    public boolean filter(String expr, Row row) {
        if (expr == null || expr.trim().isEmpty()) {
            return true;
        }
        Object result = eval(expr, row);
        return result instanceof Boolean ? (Boolean) result : true;
    }
}
