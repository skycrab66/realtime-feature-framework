// src/main/java/com/feature/factory/SourceFactory.java
package com.feature.factory;

import com.feature.config.SourceConfig;
import org.apache.flink.api.common.typeinfo.TypeInformation;
import org.apache.flink.api.java.typeutils.RowTypeInfo;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.streaming.api.functions.source.SourceFunction;
import org.apache.flink.types.Row;

import java.util.*;

/**
 * @author yihaibo
 */
public class SourceFactory {

    // 定义 Row 的 schema
    public static final String[] FIELD_NAMES = {"timestamp", "cfrnid", "credit_status", "credit_line"};
    public static final TypeInformation<?>[] FIELD_TYPES = {
            TypeInformation.of(Long.class),
            TypeInformation.of(String.class),
            TypeInformation.of(String.class),
            TypeInformation.of(Double.class)
    };

    public static final RowTypeInfo ROW_TYPE_INFO = new RowTypeInfo(FIELD_TYPES, FIELD_NAMES);

    public static DataStream<Row> create(
            StreamExecutionEnvironment env,
            SourceConfig sourceConfig) {

        if ("file".equalsIgnoreCase(sourceConfig.getType())) {
            return createTestData(env);
        }

        throw new IllegalArgumentException("Unsupported source type: " + sourceConfig.getType());
    }

    private static DataStream<Row> createTestData(StreamExecutionEnvironment env) {
        // 使用硬编码测试数据
        return env.addSource(new TestDataSource())
                .returns(ROW_TYPE_INFO);
    }

    public static class TestDataSource implements SourceFunction<Row> {
        private volatile boolean isRunning = true;

        @Override
        public void run(SourceContext<Row> ctx) throws Exception {
            // 创建测试数据
            List<Row> testData = createTestDataList();

            for (Row record : testData) {
                if (!isRunning) {
                    break;
                }

                ctx.collect(record);

                // 添加小延迟，模拟实时数据流
                Thread.sleep(1500);
            }

            Thread.sleep(10000);
        }

        @Override
        public void cancel() {
            isRunning = false;
        }

        private List<Row> createTestDataList() {
            List<Row> testData = new ArrayList<>();

            long baseTime = System.currentTimeMillis() - 3600000; // 1小时前

            // 添加测试数据
            testData.add(createRecord(baseTime, "A", "fail", 1000.0));
            testData.add(createRecord(baseTime + 5000, "A", "succ", 2000.0));
            testData.add(createRecord(baseTime + 7000, "A", "fail", 1500.0));
            testData.add(createRecord(baseTime + 3000, "B", "fail", 800.0));
            testData.add(createRecord(baseTime + 8000, "A", "succ", 3000.0));
            testData.add(createRecord(baseTime + 5000, "B", "succ", 1200.0));
            testData.add(createRecord(baseTime + 10000, "A", "fail", 500.0));
            testData.add(createRecord(baseTime + 7000, "B", "fail", 1000.0));
            testData.add(createRecord(baseTime + 8000, "C", "succ", 2500.0));
            testData.add(createRecord(baseTime + 9000, "C", "fail", 750.0));

            // 加入一条乱序数据
            testData.add(createRecord(baseTime - 3600000, "A", "succ", 88.0));

            testData.add(createRecord(baseTime + 12000, "A", "fail", 400.0));

            return testData;
        }

        private Row createRecord(long timestamp, String cfrnid, String status, double creditLine) {
            return Row.of(timestamp, cfrnid, status, creditLine);
        }
    }

}
