package com.amber.gkamber.controllers;

import com.amber.gkamber.dto.LicenseDataDto;
import com.amber.gkamber.dto.LicenseRenewRequest;
import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.services.indirectServices.LicenseService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/app/license")
@RequiredArgsConstructor
@Tag(name = "License services", description = "App license status and license renewal services")
public class LicenseController {

    private final LicenseService licenseService;

    @PostMapping("/renew")
    public ResponseEntity<String> renew(@RequestBody LicenseRenewRequest request) throws DataException {

       return ResponseEntity.ok(licenseService.renewLicense(request));
    }

    @PostMapping("/disable")
    public ResponseEntity<String> disable(@RequestHeader("X-Disable-Secret") String secret) throws DataException {
        return  ResponseEntity.ok(licenseService.disableLicense(secret));
    }

    @GetMapping("/status")
    public ResponseEntity<LicenseDataDto> status() {
        return ResponseEntity.ok(licenseService.getLicenseInfo());
    }
}
