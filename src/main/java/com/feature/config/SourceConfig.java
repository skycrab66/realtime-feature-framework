package com.feature.config;

import java.io.Serializable;

/**
 * @author yihaibo
 */
public class SourceConfig implements Serializable {
    private String type;
    private String path;

    // Getters and Setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
}
