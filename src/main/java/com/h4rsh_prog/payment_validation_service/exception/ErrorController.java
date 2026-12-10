package com.h4rsh_prog.payment_validation_service.exception;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpServerErrorException;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.exception.dto.Error;

import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice 
@Slf4j
public class ErrorController {

    @ExceptionHandler(exception = Error.class)
    public ResponseEntity<ErrorResponse> sendErrorResponse(Error error){
        return generateErrorResponse(error);
    }
    @ExceptionHandler(exception = MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> sendInvalidFieldsResponse(MethodArgumentNotValidException error){
        List<FieldError> fieldErrors = error.getFieldErrors();
        StringBuilder concatenatedErrorMessage = new StringBuilder();
        fieldErrors.stream().forEach( field -> {
            concatenatedErrorMessage.append(field.getField() + ": " + field.getDefaultMessage()+"; ");
        } );
        return generateErrorResponse(new Error("1040001", HttpStatus.BAD_REQUEST, "The request body contains invalid fields."+" {"+concatenatedErrorMessage.toString()+"}"));
    }
    @ExceptionHandler(exception = HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> sendInvalidRequestBodyResponse(HttpMessageNotReadableException e){
        Error error = ErrorEnum.PV_INVALID_REQUEST_BODY.getError();
        return generateErrorResponse(error);
    }
    // @ExceptionHandler(exception = HttpServerErrorException.class)
    // public ResponseEntity<ErrorResponse> sendInvalidRequestBodyResponse(HttpServerErrorException e){
    //     ErrorResponse response = e.getResponseBodyAs(ErrorResponse.class);
    //     return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(response);
    // }

        // EXCEPTIONS THROWN BY EXTERNAL MICROSERVICES END UP AS GLOBAL EXCEPTION OF THE VALIDATION-SERVICE. NEED TO FIX
    @ExceptionHandler(exception = Exception.class)
    public ResponseEntity<ErrorResponse> sendDefaultErrorResponse(Exception e) {
        log.error(e.toString());
        Error error = ErrorEnum.PV_GLOBAL_EXCEPTION.getError();
        return generateErrorResponse(error);
    }
    record ErrorResponse(String ErrorCode, String ErrorMessage) {}

    public static ResponseEntity<ErrorResponse> generateErrorResponse(Error error) {
        return ResponseEntity.status(error.getStatus()).body(new ErrorResponse(error.getCode(), error.getMessage()));
    }
}