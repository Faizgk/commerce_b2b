package com.amber.gkamber.utils;

import com.amber.gkamber.commons.GeneralConstants;
import com.amber.gkamber.dto.ExceptionAndLogMessage;
import com.amber.gkamber.exceptions.DataException;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Contract;
import org.springframework.http.HttpStatus;

import java.lang.reflect.Array;
import java.util.*;

/**
 * @author sandeshaj
 * @author faiz
 **/
@Slf4j
public class NullEmptyUtils {

    private NullEmptyUtils()
    {
    }

    @Contract("null -> true")
    public static boolean isNullOrZero(Number val )
    {
        return isNull(val) || val.doubleValue() == 0.0D;
    }

    @Contract("null -> true")
    public static boolean isNullOrNegative(Number val )
    {
        return isNull(val) || val.doubleValue() < 0.0D;
    }


    @Contract("null -> true")
    public static boolean isNullOrZeroOrNegative(Number val )
    {
        return isNull(val) || val.doubleValue() <= 0.0D;
    }

    @Contract("null -> true")
    public static <T> boolean isNullOrEmptyOrZeroOrNegative(T val )
    {
        if(isNullOrEmpty(val)){
            return true;
        }

        return val instanceof Number number && isNullOrZeroOrNegative(number);
    }

    @Contract("null -> true")
    public static <T> boolean isNullOrEmptyOrZero(T val )
    {
        if(isNullOrEmpty(val)) {
            return true;
        }
        return val instanceof Number number && isNullOrZero(number);
    }

    /**
     * Returns true if any argument is null or empty. If values is null or empty array, this returns true.
     */
    @Contract("null -> true")
    public static boolean isAnyNullOrEmpty(Object... values) {
        if (values == null || values.length == 0) {
            return true;
        }
        return Arrays.stream(values).anyMatch(NullEmptyUtils::isNullOrEmpty);
    }

    /**
     * Returns true if any argument is null or empty or a zero. If values is null or empty array, this returns true.
     */
    @Contract("null -> true")
    public static boolean isAnyNullOrEmptyOrZero(Object... values) {
        if (values == null || values.length == 0) {
            return true;
        }
        return Arrays.stream(values).anyMatch(NullEmptyUtils::isNullOrEmptyOrZero);
    }

    /**
     * Returns true if any argument is null or empty or a zero or a negative number. If values is null or empty array, this returns true.
     */
    @Contract("null -> true")
    public static boolean isAnyNullOrEmptyOrZeroOrNegative(Object... values )
    {
        if (values == null || values.length == 0) {
            return true;
        }
        return Arrays.stream(values).anyMatch(NullEmptyUtils::isNullOrEmptyOrZeroOrNegative);
    }

    @Contract("null -> true")
    public static boolean isAllNull(Object... values) {
        if (values == null || values.length == 0) {
            return true;
        }
        return Arrays.stream(values).allMatch(Objects::isNull);
    }
    @Contract("null -> true")
    public static boolean isAllNullOrEmpty(Object... values) {
        if (values == null || values.length == 0) {
            return true;
        }
        return Arrays.stream(values).allMatch(NullEmptyUtils::isNullOrEmpty);
    }

    @Contract("null -> true; !null -> false")
    public static boolean isNull( Object val )
    {
        return val == null;
    }


    @Contract("null -> true")
    public static <T> boolean isNullOrEmpty(T val) {

        if (val == null) {
            return true;
        }

        if (val instanceof String str) {
            return str.trim().isEmpty();
        }

        if (val instanceof Collection<?> col) {
            return col.isEmpty();
        }

        if (val instanceof Map<?, ?> map) {
            return map.isEmpty();
        }

        if (val.getClass().isArray()) {
            return Array.getLength(val) == 0;
        }

        return false;
    }
    @Deprecated(forRemoval = true, since = "1.0")
    public static boolean isNullOrEmpty(Number number) {
        throw new UnsupportedOperationException(
                "Numbers are not supported. Use isNullOrZero(...) or isNullOrZeroOrNegative(...) instead."
        );
    }

    public static void throwExceptionIfStringLengthExceeds(String string, long maxLengthValid, String exceptionMessage) throws DataException
    {
        if(isNull(string)){
            throwExceptionWithMessage("Invalid input");
        }
        if( string.length() > maxLengthValid ) {
            throwExceptionWithMessage(exceptionMessage);
        }
    }

    public static  <T extends Number> void throwExceptionIfStringLengthExceeds(Map<String, T> mapOfStringAndTheirValidMaxLength, String exceptionMessage) throws DataException
    {
        for(String key : mapOfStringAndTheirValidMaxLength.keySet()){
            if(isNull(key)){
                throwExceptionWithMessage("Invalid input");
            }
            if( key.length() > mapOfStringAndTheirValidMaxLength.get(key).longValue()) {
                throwExceptionWithMessage(exceptionMessage);
            }
        }

    }


    public static void throwExceptionIfNullOrZeroOrNegative(Number val , String exceptionMessage) throws DataException {
        if( isNullOrZeroOrNegative(val)){
            throwExceptionWithMessage(exceptionMessage);
        }
    }

    public static void throwExceptionIfNullOrEmpty(Object object, String exceptionMessage) throws DataException
    {
        if(isNullOrEmpty(object)){
            throwExceptionWithMessage(exceptionMessage);
        }

    }


    public static void throwExceptionIfNullOrNegative(Number val, String exceptionMessage) throws DataException {
        if(isNullOrNegative(val)){
            throwExceptionWithMessage(exceptionMessage);
        }
    }

    public static void throwExceptionIfAnyNullOrEmpty(String exceptionMessage, Object... values) throws DataException{
        if (isAnyNullOrEmpty(values)) {
            throwExceptionWithMessage(exceptionMessage);
        }
    }
    public static void throwExceptionIfAnyNullOrEmpty(ExceptionAndLogMessage exceptionAndLogMessage, Object... values) throws DataException{
        if (isAnyNullOrEmpty(values)) {
            throwExceptionWithMessage(exceptionAndLogMessage.getExceptionMessage(), exceptionAndLogMessage.getLogMessage());
        }
    }

    public static void throwExceptionIfAnyNullOrEmptyOrZeroOrNegative(String exceptionMessage, Object... values) throws DataException{

        if(isAnyNullOrEmptyOrZeroOrNegative(values)){
            throwExceptionWithMessage(exceptionMessage);
        }

    }

    public static void throwExceptionIfAnyNullOrEmptyOrZeroOrNegative(ExceptionAndLogMessage exceptionAndLogMessage, Object... values) throws DataException{

        if(isAnyNullOrEmptyOrZeroOrNegative(values)){
            throwExceptionWithMessage(exceptionAndLogMessage.getExceptionMessage(), exceptionAndLogMessage.getLogMessage());
        }

    }

    public static void throwExceptionWithMessage(String exceptionMessage) throws DataException {
        log.warn(exceptionMessage);
        throw new DataException(GeneralConstants.ERROR, exceptionMessage, HttpStatus.BAD_REQUEST);
    }

    public static void throwExceptionWithMessage(String exceptionMessage, String logOnlyMessage) throws DataException {
        log.warn(logOnlyMessage);
        throw new DataException(GeneralConstants.ERROR, exceptionMessage, HttpStatus.BAD_REQUEST);
    }


}
