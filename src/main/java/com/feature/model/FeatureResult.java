package com.feature.model;

/**
 * @author yihaibo
 */
public class FeatureResult {
    private String featureName;
    private CompositeKey key;
    private Object value;
    private long timestamp;
    private long windowStart;
    private long windowEnd;

    // Getters and Setters
    public String getFeatureName() { return featureName; }
    public void setFeatureName(String featureName) { this.featureName = featureName; }

    public CompositeKey getKey() { return key; }
    public void setKey(CompositeKey key) { this.key = key; }

    public Object getValue() { return value; }
    public void setValue(Object value) { this.value = value; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public long getWindowStart() {
        return windowStart;
    }

    public void setWindowStart(long windowStart) {
        this.windowStart = windowStart;
    }

    public long getWindowEnd() {
        return windowEnd;
    }

    public void setWindowEnd(long windowEnd) {
        this.windowEnd = windowEnd;
    }

    @Override
    public String toString() {
        return "FeatureResult{" +
                "featureName='" + featureName + '\'' +
                ", key='" + key + '\'' +
                ", value=" + value +
                ", timestamp=" + timestamp +
                ", windowStart=" + windowStart +
                ", windowEnd=" + windowEnd +
                '}';
    }
}
