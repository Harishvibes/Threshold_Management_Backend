package com.example.thresholdalert.controller;

import com.example.thresholdalert.dto.alert.AlertResponse;
import com.example.thresholdalert.dto.common.ApiResponse;
import com.example.thresholdalert.model.enums.AlertType;
import com.example.thresholdalert.security.CustomUserDetailsService;
import com.example.thresholdalert.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@Tag(name = "Alerts", description = "Read-only automatically generated threshold breach alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @Operation(summary = "List alerts generated from the authenticated operator's own submissions (OPERATOR only)")
    @GetMapping("/my")
    @PreAuthorize("hasRole('OPERATOR')")
    public ResponseEntity<ApiResponse<List<AlertResponse>>> myAlerts(
            @AuthenticationPrincipal CustomUserDetailsService.UserPrincipal operator,
            @RequestParam(required = false) AlertType alertType) {
        return ResponseEntity.ok(ApiResponse.success("Operator alerts fetched",
                alertService.getMyAlerts(operator, alertType)));
    }

    @Operation(summary = "List all alerts generated across the system (ADMIN only)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<AlertResponse>>> allAlerts(
            @RequestParam(required = false) AlertType alertType,
            @RequestParam(required = false) String metricName) {
        return ResponseEntity.ok(ApiResponse.success("All alerts fetched",
                alertService.getAllAlerts(alertType, metricName)));
    }
}
