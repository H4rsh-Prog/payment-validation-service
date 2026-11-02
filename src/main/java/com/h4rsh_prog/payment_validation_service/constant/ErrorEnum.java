package com.h4rsh_prog.payment_validation_service.constant;

import org.springframework.http.HttpStatus;

import com.h4rsh_prog.payment_validation_service.exception.dto.Error;

public enum ErrorEnum {
    /**
     * ERROR CODE STRUCTURE : [00][0][000][0..] -> [MICROSERVICE][TYPE][COMPONENT][SEQUENCE]
     *
     * SERVICES : [10:PAYMENT-VALIDATION-SERVICE], [30:STRIPE-PROVIDER-SERVICE]
     *
     * TYPE:
     * 4: BadRequest - User's Fault
     * 5: InternalError - Server's Fault
     * 
     * 
     * COMPONENTS : 
     * 001 -> PaymentService
     * 002 -> HmacSHA256Service
     * 003 -> Validator
     * 
    */

    GLOBAL_EXCEPTION(new Error(                 "1050000", HttpStatus.INTERNAL_SERVER_ERROR, "Something went Wrong, Please try again later")),
    INVALID_REQUEST_BODY(new Error(             "1040000", HttpStatus.BAD_REQUEST, "Invalid request body, Please provide proper request structure")),
    
    // HMAC ERRORS
    HMAC_GENERATION_FAILURE(new Error(          "1050020", HttpStatus.INTERNAL_SERVER_ERROR, "Unable to generate HMAC-SHA256 signature")),
    HMAC_INVALID_SIGNATURE(new Error(           "1040020", HttpStatus.BAD_REQUEST, "Invalid Signature, Incoming Signature from Invoker did not Match Expecting Signature")),
    HMAC_MISSING_SIGNATURE(new Error(           "1040021", HttpStatus.BAD_REQUEST, "Missing Hmac Signature, Could not find a Signature in Hmac-Signature Header from Invoker")),
    HMAC_MISSING_HEADER(new Error(              "1040022", HttpStatus.BAD_REQUEST, "Missing Hmac-Signature Header, Could not find neccessary header from Invoker")),
    HMAC_INVALID_PAYLOAD(new Error(             "1040023", HttpStatus.BAD_REQUEST, "Invalid Payload, Request Body must provide valid JSON.")),
    HMAC_MISSING_PAYLOAD(new Error(             "1040024", HttpStatus.BAD_REQUEST, "Missing Payload, Could not find incoming Payload from Invoker")),

    // VALIDATION ERRORS
    PAYMENT_VALIDATION_FAILED(new Error(        "1040030", HttpStatus.BAD_REQUEST, "Payment request validation failed")),
    VALIDATOR_CONFIGURATION_FAILURE(new Error(  "1050030", HttpStatus.INTERNAL_SERVER_ERROR, "Payment validation rules are misconfigured")),


    ;
    private final Error error;
    private ErrorEnum(Error error) {
        this.error = error;
    }

    public Error getError(){
        return this.error;
    }
}
