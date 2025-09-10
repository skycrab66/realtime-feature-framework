package com.feature.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.feature.util.TimeWindowParser;
import org.apache.flink.streaming.api.windowing.time.Time;

import java.io.Serializable;
import java.util.List;

/**
 * @author yihaibo
 */
public class DataUnit implements Serializable {
    private String name;
    private String filter;
    @JsonProperty("group_by")
    private List<String> groupBy;
    @JsonProperty("key_by")
    private List<String> keyBy;
    private String agg;
    private String expr;
    @JsonProperty("time_window")
    private String timeWindow;
    // Non-serialized field: window size in milliseconds
    @JsonIgnore
    private long windowSize = -1L;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFilter() { return filter; }
    public void setFilter(String filter) { this.filter = filter; }

    public List<String> getGroupBy() { return groupBy; }
    public void setGroupBy(List<String> groupBy) { this.groupBy = groupBy; }

    public List<String> getKeyBy() { return keyBy; }
    public void setKeyBy(List<String> keyBy) { this.keyBy = keyBy; }

    public String getAgg() { return agg; }
    public void setAgg(String agg) { this.agg = agg; }

    public String getExpr() { return expr; }
    public void setExpr(String expr) { this.expr = expr; }

    public String getTimeWindow() { return timeWindow; }
    @JsonSetter("time_window")
    public void setTimeWindow(String timeWindow) {
        this.timeWindow = timeWindow;
        updateWindowSize();
    }

    public long getWindowSize() {
        return windowSize;
    }

    private void updateWindowSize() {
        if (timeWindow != null && !timeWindow.isEmpty()) {
            Time windowTime = TimeWindowParser.parse(timeWindow);
            this.windowSize = windowTime.toMilliseconds();
        }
    }
}
