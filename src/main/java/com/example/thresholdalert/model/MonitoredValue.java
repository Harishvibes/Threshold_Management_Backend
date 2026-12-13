package com.example.thresholdalert.model;

import com.example.thresholdalert.model.enums.ValueStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.time.Instant;

/** Maps to the "monitored_values" collection. */
@Document(collection = "monitored_values")
@CompoundIndex(
        name = "submitted_by_submitted_at_idx",
        def = "{'submittedBy.userId': 1, 'submittedAt': -1}"
)
public class MonitoredValue {

    @Id
    private String id;

    private String metricName;

    private Double value;

    @Field(targetType = FieldType.OBJECT_ID)
    private String thresholdId;

    private UserRef submittedBy;

    private ValueStatus status;

    private Instant submittedAt;

    public MonitoredValue() {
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

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public String getThresholdId() {
        return thresholdId;
    }

    public void setThresholdId(String thresholdId) {
        this.thresholdId = thresholdId;
    }

    public UserRef getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(UserRef submittedBy) {
        this.submittedBy = submittedBy;
    }

    public ValueStatus getStatus() {
        return status;
    }

    public void setStatus(ValueStatus status) {
        this.status = status;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }
}
