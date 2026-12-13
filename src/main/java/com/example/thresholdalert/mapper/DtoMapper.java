package com.example.thresholdalert.mapper;

import com.example.thresholdalert.dto.alert.AlertResponse;
import com.example.thresholdalert.dto.alert.ThresholdSnapshotDto;
import com.example.thresholdalert.dto.auth.UserResponse;
import com.example.thresholdalert.dto.common.UserRefDto;
import com.example.thresholdalert.dto.threshold.ThresholdResponse;
import com.example.thresholdalert.dto.value.MonitoredValueResponse;
import com.example.thresholdalert.model.Alert;
import com.example.thresholdalert.model.MonitoredValue;
import com.example.thresholdalert.model.Threshold;
import com.example.thresholdalert.model.User;
import com.example.thresholdalert.model.UserRef;

/** Converts MongoDB documents into safe API response DTOs. */
public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserResponse user(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }

    public static ThresholdResponse threshold(Threshold threshold) {
        return new ThresholdResponse(
                threshold.getId(),
                threshold.getMetricName(),
                threshold.getUnit(),
                threshold.getMinValue(),
                threshold.getMaxValue(),
                threshold.getActive(),
                userRef(threshold.getCreatedBy()),
                threshold.getCreatedAt(),
                threshold.getUpdatedAt()
        );
    }

    public static MonitoredValueResponse monitoredValue(MonitoredValue mv) {
        return new MonitoredValueResponse(
                mv.getId(),
                mv.getMetricName(),
                mv.getValue(),
                mv.getThresholdId(),
                userRef(mv.getSubmittedBy()),
                mv.getStatus(),
                mv.getSubmittedAt()
        );
    }

    public static AlertResponse alert(Alert alert) {
        ThresholdSnapshotDto snapshot = alert.getThresholdSnapshot() == null
                ? null
                : new ThresholdSnapshotDto(
                        alert.getThresholdSnapshot().getMinValue(),
                        alert.getThresholdSnapshot().getMaxValue(),
                        alert.getThresholdSnapshot().getUnit()
                );

        return new AlertResponse(
                alert.getId(),
                alert.getMonitoredValueId(),
                alert.getThresholdId(),
                alert.getMetricName(),
                alert.getSubmittedValue(),
                alert.getAlertType(),
                alert.getBreachedLimit(),
                snapshot,
                alert.getMessage(),
                userRef(alert.getSubmittedBy()),
                alert.getCreatedAt()
        );
    }

    private static UserRefDto userRef(UserRef ref) {
        return ref == null ? null : new UserRefDto(ref.getUserId(), ref.getName());
    }
}
