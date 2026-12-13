package com.example.thresholdalert.repository;

import com.example.thresholdalert.model.MonitoredValue;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MonitoredValueRepository extends MongoRepository<MonitoredValue, String> {

    List<MonitoredValue> findBySubmittedByUserIdOrderBySubmittedAtDesc(String userId);
}
