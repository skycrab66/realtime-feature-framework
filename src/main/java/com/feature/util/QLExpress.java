package com.feature.util;

import com.ql.util.express.DefaultContext;
import com.ql.util.express.ExpressRunner;
import com.ql.util.express.IExpressContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;

/**
 * @author yihaibo
 */
public class QLExpress {

    private static final Logger logger = LoggerFactory.getLogger(QLExpress.class);

    private static final ExpressRunner runner = new ExpressRunner();

    public static boolean filter(String expr, Map<String, Object> data) {
        try {
            IExpressContext<String, Object> context = new DefaultContext<>();
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                context.put(entry.getKey(), entry.getValue());
            }
            Object result = runner.execute(expr, context, null, true, false);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            logger.error("QLExpress eval error: {}", expr, e);
            return false;
        }
    }

    public static Object eval(String expr, Map<String, Object> data) {
        try {
            IExpressContext<String, Object> context = new DefaultContext<>();
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                context.put(entry.getKey(), entry.getValue());
            }
            return runner.execute(expr, context, null, true, false);
        } catch (Exception e) {
            logger.error("QLExpress eval error: {}", expr, e);
            return null;
        }
    }

}
