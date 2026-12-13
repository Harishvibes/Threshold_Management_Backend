package com.example.thresholdalert.controller;

import com.example.thresholdalert.dto.common.ApiResponse;
import com.example.thresholdalert.dto.value.MonitoredValueResponse;
import com.example.thresholdalert.dto.value.SubmitValueRequest;
import com.example.thresholdalert.security.CustomUserDetailsService;
import com.example.thresholdalert.service.ValueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/values")
@PreAuthorize("hasRole('OPERATOR')")
@Tag(name = "Monitored Values", description = "Submit and view numeric values (OPERATOR only; immutable)")
public class ValueController {

    private final ValueService valueService;

    public ValueController(ValueService valueService) {
        this.valueService = valueService;
    }

    @Operation(summary = "Submit a numeric value for evaluation against the active threshold (OPERATOR only)")
    @PostMapping
    public ResponseEntity<ApiResponse<MonitoredValueResponse>> submit(
            @Valid @RequestBody SubmitValueRequest request,
            @AuthenticationPrincipal CustomUserDetailsService.UserPrincipal operator) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Value submitted and evaluated", valueService.submitValue(request, operator)));
    }

    @Operation(summary = "List monitored values submitted by the authenticated operator (OPERATOR only)")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<MonitoredValueResponse>>> myValues(
            @AuthenticationPrincipal CustomUserDetailsService.UserPrincipal operator) {
        return ResponseEntity.ok(ApiResponse.success("Submitted values fetched", valueService.getMyValues(operator)));
    }
}
