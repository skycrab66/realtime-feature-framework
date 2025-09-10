package com.feature.model;

import java.io.Serializable;
/**
 * @author yihaibo
 * 滑动窗口状态 - 存储单个时间点的值
 */
public class SlidingWindowState implements Serializable {
    private long timestamp; // 数据到达时间
    private Object value;   // 数据值
    private boolean isExpired = false; // 是否已过期被清理

    public SlidingWindowState(long timestamp, Object value) {
        this.timestamp = timestamp;
        this.value = value;
    }

    // Getters and Setters
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public Object getValue() { return value; }
    public void setValue(Object value) { this.value = value; }

    public boolean isExpired() { return isExpired; }
    public void setExpired(boolean expired) { isExpired = expired; }
}
