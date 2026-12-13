package com.example.thresholdalert.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Maps to the "thresholds" collection.
 * Partial unique index ensures at most one active rule per metricName.
 */
@Document(collection = "thresholds")
@CompoundIndex(
        name = "unique_active_metric_idx",
        def = "{'metricName': 1}",
        unique = true,
        partialFilter = "{'active': true}"
)
public class Threshold {

    @Id
    private String id;

    private String metricName;

    private String unit;

    private Double minValue;

    private Double maxValue;

    private Boolean active = true;

    private UserRef createdBy;

    private Instant createdAt;

    private Instant updatedAt;

    public Threshold() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMetricName() {
        return metricName;
    }

    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Double getMinValue() {
        return minValue;
    }

    public void setMinValue(Double minValue) {
        this.minValue = minValue;
    }

    public Double getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(Double maxValue) {
        this.maxValue = maxValue;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public UserRef getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserRef createdBy) {
        this.createdBy = createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
