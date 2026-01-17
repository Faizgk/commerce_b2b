package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.LicenseDataDto;
import com.amber.gkamber.dto.LicenseRenewRequest;
import com.amber.gkamber.exceptions.DataException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

@Service
@Slf4j
public class LicenseServiceImpl implements LicenseService{

    private final String licenseSecretKey;
    private final String licenseFilePath;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private File licenseFile;
    private LicenseDataDto license;

    @Autowired
    public LicenseServiceImpl(@Value("${license.secret}") String licenseSecretKey, @Value("${license.file.path}") String licenseFilePath) {
        this.licenseSecretKey = licenseSecretKey;
        this.licenseFilePath = licenseFilePath;
    }

    @PostConstruct
    public void init() {
        licenseFile = new File(licenseFilePath);
        loadLicense();
    }

    private void validateSecret(String secret) throws DataException {
        if (!licenseSecretKey.equals(secret)) {
            throw new DataException(GeneralConstants.ERROR, "Incorrect Secret key", HttpStatus.BAD_REQUEST);
        }
    }

    private void loadLicense() {
        try {
            if (!licenseFile.exists()) {
                throw new RuntimeException("License file missing!");
            }
            this.license = objectMapper.readValue(licenseFile, LicenseDataDto.class);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read license file", e);
        }
    }

    private void saveLicense() {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(licenseFile, license);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save license file", e);
        }
    }

    public boolean isLicenseValid() {
        if (license == null || license.isDisabled()) return false;

        try {
            ZonedDateTime expiryUtc = ZonedDateTime.parse(license.getExpiry()).plusDays(1);
            ZonedDateTime nowUtc = ZonedDateTime.now(ZoneOffset.UTC);

            return !nowUtc.isAfter(expiryUtc);

        } catch (Exception e) {
            return false; // treat as expired
        }
    }

    public synchronized String disableLicense(String secretKey) throws DataException {
        validateSecret(secretKey);
        license.setDisabled(true);
        saveLicense();
        log.warn("License disabled");
        return "License Disabled";
    }

    public synchronized String renewLicense(LicenseRenewRequest licenseRenewRequest) throws DataException {

        validateSecret(licenseRenewRequest.secret());

        ZonedDateTime utcExpiry = licenseRenewRequest.newExpiry()
                .atStartOfDay(ZoneOffset.UTC);

        license.setExpiry(utcExpiry.toString());
        license.setDisabled(false);

        saveLicense();

        log.info("License renewed until {} UTC", utcExpiry);
        return "License renewed until " + licenseRenewRequest.newExpiry() + " i.e, UTC : " +utcExpiry;
    }

    public LicenseDataDto getLicenseInfo() {
        return license;
    }


}
