package com.example.thresholdalert.controller;

import com.example.thresholdalert.dto.common.ApiResponse;
import com.example.thresholdalert.dto.threshold.CreateThresholdRequest;
import com.example.thresholdalert.dto.threshold.ThresholdResponse;
import com.example.thresholdalert.dto.threshold.UpdateThresholdRequest;
import com.example.thresholdalert.security.CustomUserDetailsService;
import com.example.thresholdalert.service.ThresholdService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/thresholds")
@Tag(name = "Thresholds", description = "Threshold rule configuration (ADMIN write, ADMIN/OPERATOR read)")
public class ThresholdController {

    private final ThresholdService thresholdService;

    public ThresholdController(ThresholdService thresholdService) {
        this.thresholdService = thresholdService;
    }

    @Operation(summary = "Create a new active threshold rule (ADMIN only)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ThresholdResponse>> create(
            @Valid @RequestBody CreateThresholdRequest request,
            @AuthenticationPrincipal CustomUserDetailsService.UserPrincipal admin) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Threshold rule created", thresholdService.create(request, admin)));
    }

    @Operation(summary = "Update an existing threshold rule (ADMIN only)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ThresholdResponse>> update(
            @PathVariable String id,
            @Valid @RequestBody UpdateThresholdRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Threshold rule updated", thresholdService.update(id, request)));
    }

    @Operation(summary = "Deactivate a threshold rule by setting active=false (ADMIN only)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ThresholdResponse>> deactivate(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Threshold rule deactivated", thresholdService.deactivate(id)));
    }

    @Operation(summary = "List threshold rules, optionally filtered by active flag (ADMIN and OPERATOR)")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<List<ThresholdResponse>>> list(
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(ApiResponse.success("Threshold rules fetched", thresholdService.list(active)));
    }

    @Operation(summary = "Get a single threshold rule by ID (ADMIN and OPERATOR)")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
    public ResponseEntity<ApiResponse<ThresholdResponse>> getById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Threshold rule fetched", thresholdService.getById(id)));
    }
}
