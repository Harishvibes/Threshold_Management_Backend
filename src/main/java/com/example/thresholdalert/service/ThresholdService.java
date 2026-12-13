package com.example.thresholdalert.service;

import com.example.thresholdalert.dto.threshold.CreateThresholdRequest;
import com.example.thresholdalert.dto.threshold.ThresholdResponse;
import com.example.thresholdalert.dto.threshold.UpdateThresholdRequest;
import com.example.thresholdalert.exception.BadRequestException;
import com.example.thresholdalert.exception.ConflictException;
import com.example.thresholdalert.exception.ResourceNotFoundException;
import com.example.thresholdalert.mapper.DtoMapper;
import com.example.thresholdalert.model.Threshold;
import com.example.thresholdalert.model.UserRef;
import com.example.thresholdalert.repository.ThresholdRepository;
import com.example.thresholdalert.security.CustomUserDetailsService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class ThresholdService {

    private final ThresholdRepository thresholdRepository;

    public ThresholdService(ThresholdRepository thresholdRepository) {
        this.thresholdRepository = thresholdRepository;
    }

    public ThresholdResponse create(CreateThresholdRequest request, CustomUserDetailsService.UserPrincipal admin) {
        validateRange(request.minValue(), request.maxValue());
        String metricName = normalizeMetric(request.metricName());

        if (thresholdRepository.existsByMetricNameAndActiveTrue(metricName)) {
            throw new ConflictException("An active threshold rule already exists for metric: " + metricName);
        }

        Instant now = Instant.now();
        Threshold threshold = new Threshold();
        threshold.setMetricName(metricName);
        threshold.setUnit(request.unit().trim());
        threshold.setMinValue(request.minValue());
        threshold.setMaxValue(request.maxValue());
        threshold.setActive(true);
        threshold.setCreatedBy(new UserRef(admin.getId(), admin.getName()));
        threshold.setCreatedAt(now);
        threshold.setUpdatedAt(now);

        try {
            return DtoMapper.threshold(thresholdRepository.save(threshold));
        } catch (DuplicateKeyException ex) {
            throw new ConflictException("An active threshold rule already exists for metric: " + metricName);
        }
    }

    public ThresholdResponse update(String id, UpdateThresholdRequest request) {
        Threshold threshold = findOrThrow(id);
        validateRange(request.minValue(), request.maxValue());
        String metricName = normalizeMetric(request.metricName());
        boolean targetActive = request.active() != null
                ? request.active()
                : Boolean.TRUE.equals(threshold.getActive());

        if (targetActive && thresholdRepository.existsByMetricNameAndActiveTrueAndIdNot(metricName, id)) {
            throw new ConflictException("An active threshold rule already exists for metric: " + metricName);
        }

        threshold.setMetricName(metricName);
        threshold.setUnit(request.unit().trim());
        threshold.setMinValue(request.minValue());
        threshold.setMaxValue(request.maxValue());
        threshold.setActive(targetActive);
        threshold.setUpdatedAt(Instant.now());

        try {
            return DtoMapper.threshold(thresholdRepository.save(threshold));
        } catch (DuplicateKeyException ex) {
            throw new ConflictException("An active threshold rule already exists for metric: " + metricName);
        }
    }

    /** Soft-deactivates a threshold rule (sets active = false) without deleting history. */
    public ThresholdResponse deactivate(String id) {
        Threshold threshold = findOrThrow(id);
        threshold.setActive(false);
        threshold.setUpdatedAt(Instant.now());
        return DtoMapper.threshold(thresholdRepository.save(threshold));
    }

    public List<ThresholdResponse> list(Boolean active) {
        List<Threshold> thresholds = active == null
                ? thresholdRepository.findAllByOrderByCreatedAtDesc()
                : thresholdRepository.findByActiveOrderByCreatedAtDesc(active);
        return thresholds.stream().map(DtoMapper::threshold).toList();
    }

    public ThresholdResponse getById(String id) {
        return DtoMapper.threshold(findOrThrow(id));
    }

    private Threshold findOrThrow(String id) {
        return thresholdRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Threshold not found with id: " + id));
    }

    private void validateRange(Double minValue, Double maxValue) {
        if (!Double.isFinite(minValue) || !Double.isFinite(maxValue)) {
            throw new BadRequestException("minValue and maxValue must be finite numbers");
        }
        if (minValue >= maxValue) {
            throw new BadRequestException("minValue must be strictly less than maxValue");
        }
    }

    private String normalizeMetric(String metricName) {
        return metricName.trim().toUpperCase(Locale.ROOT);
    }
}
