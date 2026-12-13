package com.example.thresholdalert.service;

import com.example.thresholdalert.dto.threshold.CreateThresholdRequest;
import com.example.thresholdalert.dto.value.MonitoredValueResponse;
import com.example.thresholdalert.dto.value.SubmitValueRequest;
import com.example.thresholdalert.exception.BadRequestException;
import com.example.thresholdalert.exception.ConflictException;
import com.example.thresholdalert.model.Alert;
import com.example.thresholdalert.model.MonitoredValue;
import com.example.thresholdalert.model.Threshold;
import com.example.thresholdalert.model.User;
import com.example.thresholdalert.model.enums.AlertType;
import com.example.thresholdalert.model.enums.Role;
import com.example.thresholdalert.model.enums.ValueStatus;
import com.example.thresholdalert.repository.AlertRepository;
import com.example.thresholdalert.repository.MonitoredValueRepository;
import com.example.thresholdalert.repository.ThresholdRepository;
import com.example.thresholdalert.security.CustomUserDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ThresholdAndValueServiceTest {

    @Mock
    private ThresholdRepository thresholdRepository;

    @Mock
    private MonitoredValueRepository monitoredValueRepository;

    @Mock
    private AlertRepository alertRepository;

    private ThresholdService thresholdService;
    private ValueService valueService;
    private CustomUserDetailsService.UserPrincipal adminPrincipal;
    private CustomUserDetailsService.UserPrincipal operatorPrincipal;

    @BeforeEach
    void setUp() {
        thresholdService = new ThresholdService(thresholdRepository);
        valueService = new ValueService(thresholdRepository, monitoredValueRepository, alertRepository);

        User admin = new User("Priya Sharma", "priya@alertsystem.test", "hash", Role.ADMIN);
        admin.setId("665f1a2b3c4d5e6f70000001");
        adminPrincipal = new CustomUserDetailsService.UserPrincipal(admin);

        User operator = new User("Ravi Kumar", "ravi@alertsystem.test", "hash", Role.OPERATOR);
        operator.setId("665f1a2b3c4d5e6f70000002");
        operatorPrincipal = new CustomUserDetailsService.UserPrincipal(operator);
    }

    @Test
    void createThresholdRejectsMinGreaterOrEqualMax() {
        var req = new CreateThresholdRequest("TEMPERATURE", "°C", 80.0, 80.0);
        assertThrows(BadRequestException.class, () -> thresholdService.create(req, adminPrincipal));
        verifyNoInteractions(thresholdRepository);
    }

    @Test
    void createThresholdRejectsDuplicateActiveMetric() {
        when(thresholdRepository.existsByMetricNameAndActiveTrue("TEMPERATURE")).thenReturn(true);
        var req = new CreateThresholdRequest("temperature", "°C", 10.0, 80.0);
        assertThrows(ConflictException.class, () -> thresholdService.create(req, adminPrincipal));
        verify(thresholdRepository, never()).save(any());
    }

    @Test
    void submitValueRejectsWhenNoActiveThresholdExists() {
        when(thresholdRepository.findByMetricNameAndActiveTrue("TEMPERATURE")).thenReturn(Optional.empty());
        var req = new SubmitValueRequest("temperature", 50.0);
        assertThrows(BadRequestException.class, () -> valueService.submitValue(req, operatorPrincipal));
        verifyNoInteractions(monitoredValueRepository, alertRepository);
    }

    @Test
    void submitValueEqualToLimitsIsNormalAndCreatesNoAlert() {
        Threshold rule = activeTempRule();
        when(thresholdRepository.findByMetricNameAndActiveTrue("TEMPERATURE")).thenReturn(Optional.of(rule));
        when(monitoredValueRepository.save(any(MonitoredValue.class))).thenAnswer(inv -> {
            MonitoredValue mv = inv.getArgument(0);
            mv.setId("665f1a2b3c4d5e6f70002001");
            return mv;
        });

        MonitoredValueResponse minBoundary = valueService.submitValue(
                new SubmitValueRequest("TEMPERATURE", 10.0), operatorPrincipal);
        MonitoredValueResponse maxBoundary = valueService.submitValue(
                new SubmitValueRequest("TEMPERATURE", 80.0), operatorPrincipal);

        assertEquals(ValueStatus.NORMAL, minBoundary.status());
        assertEquals(ValueStatus.NORMAL, maxBoundary.status());
        verifyNoInteractions(alertRepository);
    }

    @Test
    void submitValueAboveMaxCreatesAboveMaxAlert() {
        Threshold rule = activeTempRule();
        when(thresholdRepository.findByMetricNameAndActiveTrue("TEMPERATURE")).thenReturn(Optional.of(rule));
        when(monitoredValueRepository.save(any(MonitoredValue.class))).thenAnswer(inv -> {
            MonitoredValue mv = inv.getArgument(0);
            mv.setId("665f1a2b3c4d5e6f70002002");
            return mv;
        });

        MonitoredValueResponse resp = valueService.submitValue(
                new SubmitValueRequest("TEMPERATURE", 95.0), operatorPrincipal);

        assertEquals(ValueStatus.ALERT, resp.status());
        ArgumentCaptor<Alert> alertCaptor = ArgumentCaptor.forClass(Alert.class);
        verify(alertRepository).save(alertCaptor.capture());
        Alert savedAlert = alertCaptor.getValue();
        assertEquals(AlertType.ABOVE_MAX, savedAlert.getAlertType());
        assertEquals(80.0, savedAlert.getBreachedLimit());
        assertEquals(95.0, savedAlert.getSubmittedValue());
        assertEquals("665f1a2b3c4d5e6f70002002", savedAlert.getMonitoredValueId());
        assertEquals("665f1a2b3c4d5e6f70000002", savedAlert.getSubmittedBy().getUserId());
        assertNotNull(savedAlert.getThresholdSnapshot());
        assertEquals(10.0, savedAlert.getThresholdSnapshot().getMinValue());
        assertEquals(80.0, savedAlert.getThresholdSnapshot().getMaxValue());
    }

    @Test
    void submitValueBelowMinCreatesBelowMinAlert() {
        Threshold rule = activeTempRule();
        when(thresholdRepository.findByMetricNameAndActiveTrue("TEMPERATURE")).thenReturn(Optional.of(rule));
        when(monitoredValueRepository.save(any(MonitoredValue.class))).thenAnswer(inv -> {
            MonitoredValue mv = inv.getArgument(0);
            mv.setId("665f1a2b3c4d5e6f70002003");
            return mv;
        });

        MonitoredValueResponse resp = valueService.submitValue(
                new SubmitValueRequest("TEMPERATURE", 5.0), operatorPrincipal);

        assertEquals(ValueStatus.ALERT, resp.status());
        ArgumentCaptor<Alert> alertCaptor = ArgumentCaptor.forClass(Alert.class);
        verify(alertRepository).save(alertCaptor.capture());
        assertEquals(AlertType.BELOW_MIN, alertCaptor.getValue().getAlertType());
        assertEquals(10.0, alertCaptor.getValue().getBreachedLimit());
    }

    private Threshold activeTempRule() {
        Threshold t = new Threshold();
        t.setId("665f1a2b3c4d5e6f70001001");
        t.setMetricName("TEMPERATURE");
        t.setUnit("°C");
        t.setMinValue(10.0);
        t.setMaxValue(80.0);
        t.setActive(true);
        return t;
    }
}
