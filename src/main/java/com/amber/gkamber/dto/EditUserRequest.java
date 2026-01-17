package com.amber.gkamber.dto;

import com.amber.gkamber.exceptions.DataException;
import com.amber.gkamber.utils.NullEmptyUtils;
import lombok.Getter;

@Getter
public class EditUserRequest {

    String userName;
    String address;
    String phone;


    public void validate(ExceptionAndLogMessage exceptionAndLogMessage) throws DataException{

        if(NullEmptyUtils.isNullOrEmpty(this.userName))
            NullEmptyUtils.throwExceptionIfAnyNullOrEmpty(exceptionAndLogMessage, this.userName);
        if(NullEmptyUtils.isNullOrEmpty(this.address))
            NullEmptyUtils.throwExceptionIfAnyNullOrEmpty(exceptionAndLogMessage, this.address);
        if(NullEmptyUtils.isNullOrEmpty(this.phone))
            NullEmptyUtils.throwExceptionIfAnyNullOrEmpty(exceptionAndLogMessage, this.phone);

    }
}
