package com.amber.gkamber.dto;

import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.utils.NullEmptyUtils;
import lombok.Getter;

@Getter
public class UpdateFcmTokenRequest {
    private String oldToken;
    private String newToken;

    public void validate(String exceptionMessage, String logMessage) throws DataException {

        NullEmptyUtils.throwExceptionIfAnyNullOrEmpty(new ExceptionAndLogMessage(exceptionMessage, logMessage) , oldToken, newToken);

    }
}
