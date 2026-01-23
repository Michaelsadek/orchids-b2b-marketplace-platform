package com.teleport.marketplace.controller;

import com.teleport.marketplace.entity.DeviceFingerprint;
import com.teleport.marketplace.security.CurrentUser;
import com.teleport.marketplace.security.UserDetailsImpl;
import com.teleport.marketplace.service.DeviceFingerprintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/security/fingerprint")
@Tag(name = "Device Fingerprinting", description = "Endpoints for device security and fraud detection")
public class DeviceFingerprintController {

    @Autowired
    private DeviceFingerprintService fingerprintService;

    @Operation(summary = "Capture device fingerprint")
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> captureFingerprint(
            @RequestBody DeviceFingerprintService.FingerprintData fingerprintData,
            HttpServletRequest request,
            @CurrentUser UserDetailsImpl currentUser) {

        fingerprintService.captureFingerprint(currentUser.getId(), request, fingerprintData);
        return ResponseEntity.ok().build();
    }
}
