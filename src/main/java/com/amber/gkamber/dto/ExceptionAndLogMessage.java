package com.amber.gkamber.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
@AllArgsConstructor
public class ExceptionAndLogMessage {
    String exceptionMessage;
    String logMessage;
}
