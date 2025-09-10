package com.feature.config;

import java.io.Serializable;
import java.util.List;

/**
 * @author yihaibo
 */
public class FeatureConfig implements Serializable {
    private String name;
    private SourceConfig source;
    private SinkConfig sink;
    private List<DataUnit> dataUnitList;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public SourceConfig getSource() { return source; }
    public void setSource(SourceConfig source) { this.source = source; }

    public SinkConfig getSink() { return sink; }
    public void setSink(SinkConfig sink) { this.sink = sink; }

    public List<DataUnit> getDataUnitList() { return dataUnitList; }
    public void setDataUnitList(List<DataUnit> dataUnitList) { this.dataUnitList = dataUnitList; }
}
