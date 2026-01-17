package com.amber.gkamber.services.indirectServices;

import com.amber.gkamber.dto.LicenseDataDto;
import com.amber.gkamber.dto.LicenseRenewRequest;
import com.amber.gkamber.exceptions.DataException;
import org.springframework.stereotype.Service;

@Service
public interface LicenseService {

    boolean isLicenseValid();

    String disableLicense(String secretKey) throws DataException;

    String renewLicense(LicenseRenewRequest licenseRenewRequest) throws DataException;

    LicenseDataDto getLicenseInfo();

}
