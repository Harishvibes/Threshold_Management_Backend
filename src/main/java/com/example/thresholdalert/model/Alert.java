package com.example.thresholdalert.model;

import com.example.thresholdalert.model.enums.AlertType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.time.Instant;

/**
 * Maps to the "alerts" collection.
 * Alerts are generated automatically by the backend only; never created or modified via endpoints.
 */
@Document(collection = "alerts")
@CompoundIndex(
        name = "submitted_by_created_at_idx",
        def = "{'submittedBy.userId': 1, 'createdAt': -1}"
)
public class Alert {

    @Id
    private String id;

    @Indexed(unique = true)
    @Field(targetType = FieldType.OBJECT_ID)
    private String monitoredValueId;

    @Field(targetType = FieldType.OBJECT_ID)
    private String thresholdId;

    private String metricName;

    private Double submittedValue;

    private AlertType alertType;

    private Double breachedLimit;

    private ThresholdSnapshot thresholdSnapshot;

    private String message;

    private UserRef submittedBy;

    private Instant createdAt;

    public Alert() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMonitoredValueId() {
        return monitoredValueId;
    }

    public void setMonitoredValueId(String monitoredValueId) {
        this.monitoredValueId = monitoredValueId;
    }

    public String getThresholdId() {
        return thresholdId;
    }

    public void setThresholdId(String thresholdId) {
        this.thresholdId = thresholdId;
    }

    public String getMetricName() {
        return metricName;
    }

    public void setMetricName(String metricName) {
        this.metricName = metricName;
    }

    public Double getSubmittedValue() {
        return submittedValue;
    }

    public void setSubmittedValue(Double submittedValue) {
        this.submittedValue = submittedValue;
    }

    public AlertType getAlertType() {
        return alertType;
    }

    public void setAlertType(AlertType alertType) {
        this.alertType = alertType;
    }

    public Double getBreachedLimit() {
        return breachedLimit;
    }

    public void setBreachedLimit(Double breachedLimit) {
        this.breachedLimit = breachedLimit;
    }

    public ThresholdSnapshot getThresholdSnapshot() {
        return thresholdSnapshot;
    }

    public void setThresholdSnapshot(ThresholdSnapshot thresholdSnapshot) {
        this.thresholdSnapshot = thresholdSnapshot;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public UserRef getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(UserRef submittedBy) {
        this.submittedBy = submittedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    /** Embedded snapshot of the threshold limits at the time the alert was generated. */
    public static class ThresholdSnapshot {
        private Double minValue;
        private Double maxValue;
        private String unit;

        public ThresholdSnapshot() {
        }

        public ThresholdSnapshot(Double minValue, Double maxValue, String unit) {
            this.minValue = minValue;
            this.maxValue = maxValue;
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

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }
    }
}
