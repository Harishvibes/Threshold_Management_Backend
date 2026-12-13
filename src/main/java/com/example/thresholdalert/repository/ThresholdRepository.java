package com.example.thresholdalert.repository;

import com.example.thresholdalert.model.Threshold;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ThresholdRepository extends MongoRepository<Threshold, String> {

    Optional<Threshold> findByMetricNameAndActiveTrue(String metricName);

    boolean existsByMetricNameAndActiveTrue(String metricName);

    boolean existsByMetricNameAndActiveTrueAndIdNot(String metricName, String id);

    List<Threshold> findAllByOrderByCreatedAtDesc();

    List<Threshold> findByActiveOrderByCreatedAtDesc(Boolean active);
}
