package com.market.acm.Valdtion.Errors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.Set;

@Service
public class SqlErrors {

    private static final Logger logger = LoggerFactory.getLogger(SqlErrors.class);

    private final Set<Integer> serverErrors = Set.of(1049, 1054, 1064, 1146, 1213, 2002, 2006);
    private final Set<Integer> deleteUpdateError = Set.of(1451, 1452);
    private final int wrongInput = 1045;
    private final int usedData = 1062;
    private final int requiredData = 1364;

    private final int notFound = 0;

    public Object createDataErrors(int ErrorCode, String data) {
        logger.error("SQL Error {}: Data={}", ErrorCode, data);

        switch (ErrorCode) {
            case usedData:
                return buildErrorResponse(HttpStatus.CONFLICT, "This data: " + data + " already used");
            case requiredData:
                return buildErrorResponse(HttpStatus.BAD_REQUEST, "This data: " + data + " required");
            case wrongInput:
                return buildErrorResponse(HttpStatus.BAD_REQUEST, "This data: " + data + " wrong input");
            case notFound:
                return buildErrorResponse(HttpStatus.NOT_FOUND, "This data: " + data + " not found");
            default:
                return createModificationsErrors(ErrorCode);
        }
    }

    public Object createModificationsErrors(int ErrorCode) {
        if (deleteUpdateError.contains(ErrorCode)) {
            logger.error("Modification error: {}", ErrorCode);
            return buildErrorResponse(HttpStatus.CONFLICT, "We could not modify your data.");
        }
        return createServerErrors(ErrorCode);
    }

    public Object createServerErrors(int ErrorCode) {
        if (serverErrors.contains(ErrorCode)) {
            logger.error("Server error: {}", ErrorCode);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Server error occurred.");
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Service is temporarily unavailable.");
    }

    private ResponseEntity<String> buildErrorResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(message);
    }
}

