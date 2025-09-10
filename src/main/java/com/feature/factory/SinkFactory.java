package com.feature.factory;

import com.feature.config.SinkConfig;
import com.feature.model.FeatureResult;
import org.apache.flink.streaming.api.datastream.DataStream;

/**
 * @author yihaibo
 */
public class SinkFactory {
    public static void write(DataStream<FeatureResult> stream, SinkConfig sinkConfig) {
        if ("file".equalsIgnoreCase(sinkConfig.getType())) {
            stream.writeAsText(sinkConfig.getPath());
        } else {
            throw new IllegalArgumentException("Unsupported sink type: " + sinkConfig.getType());
        }
    }
}
