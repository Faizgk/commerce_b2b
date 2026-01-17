package com.amber.gkamber.handlers;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.exceptions.DataException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(DataException.class)
    public ResponseEntity<?> handleDataException(DataException e){
        log.info("-----------------------------------------------------------------------------------------");
        log.error("DataException occurred : {}", e.getErrorMessage(), e);
        log.info("---------------------------------END OF ERROR LOG----------------------------------------");
        return ResponseEntity.status(e.getHttpStatus())
                .body(e.getErrorMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneralException(Exception e){
        log.info("-----------------------------------------------------------------------------------------");
        log.error("General Exception occurred : {}",e.getMessage(), e);
        log.info("---------------------------------END OF ERROR LOG----------------------------------------");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(GeneralConstants.SOMETHING_WENT_WRONG);
    }

}
