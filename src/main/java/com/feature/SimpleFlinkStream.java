package com.feature;

import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

public class SimpleFlinkStream {
    public static void main(String[] args) throws Exception {
        // 1. 创建执行环境
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();

        // 2. 创建数据流（生成1到10的数字）
        DataStream<Integer> numberStream = env.fromElements(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);

        // 3. 打印数据流
        numberStream.print();

        // 4. 执行任务
        env.execute("Simple Flink Stream");
    }
}