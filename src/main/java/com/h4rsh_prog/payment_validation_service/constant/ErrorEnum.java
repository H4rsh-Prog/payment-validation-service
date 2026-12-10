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
     * 004 -> JsonUtil
     * 004 -> JsonUtil
     * 005 -> ValidationUtil
     * 
    */
    // GENERIC ERRORS
    PV_GLOBAL_EXCEPTION(new Error(                 "1050000", HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred. Please try again later.")),
    PV_UNIMPLEMENTED_OPERATION(new Error(          "1050001", HttpStatus.INTERNAL_SERVER_ERROR, "This operation is not supported.")),
    PV_INVALID_REQUEST_BODY(new Error(             "1040000", HttpStatus.BAD_REQUEST, "The request body is invalid or does not match the expected format.")),
    PV_INVALID_FIELDS(new Error(                   "1040001", HttpStatus.BAD_REQUEST, "The request body contains invalid fields.")), // REGENERATED AT CONTROLLER, HERE ONLY FOR REFERENCE
    
    // HMAC ERRORS
    HMAC_GENERATION_FAILURE(new Error(          "1050020", HttpStatus.INTERNAL_SERVER_ERROR, "The HMAC-SHA256 signature could not be generated.")),
    HMAC_INVALID_SIGNATURE(new Error(           "1040020", HttpStatus.BAD_REQUEST, "The HMAC signature is invalid.")),
    HMAC_MISSING_SIGNATURE(new Error(           "1040021", HttpStatus.BAD_REQUEST, "The HMAC signature is required.")),
    HMAC_MISSING_HEADER(new Error(              "1040022", HttpStatus.BAD_REQUEST, "The HMAC-Signature header is required.")),
    HMAC_INVALID_PAYLOAD(new Error(             "1040023", HttpStatus.BAD_REQUEST, "The request body must contain valid JSON.")),
    HMAC_MISSING_PAYLOAD(new Error(             "1040024", HttpStatus.BAD_REQUEST, "The request body is required.")),

    // VALIDATION ERRORS
    VALIDATOR_CONFIGURATION_FAILURE(new Error(  "1050030", HttpStatus.INTERNAL_SERVER_ERROR, "Payment validation rules are misconfigured.")),
    INVALID_VALIDATION_RULE_PARAM(new Error(    "1050031", HttpStatus.INTERNAL_SERVER_ERROR, "Invalid validation rule parameter.")),
    PAYMENT_VALIDATION_FAILED(new Error(        "1040030", HttpStatus.BAD_REQUEST, "The payment request failed validation.")),
    DUPLICATE_TXN_REFERNCE(new Error(           "1040031", HttpStatus.BAD_REQUEST, "The payment request contains duplicate merchant transaction reference.")),
    PAYMENT_ATTEMPT_THRESHOLD_REACHED(new Error("1040032", HttpStatus.BAD_REQUEST, "The maximum number of payment attempts has been reached.")),

    // JSON UTILITY ERRORS
    JSON_SERIALIZATION_FAILURE(new Error(        "1050040", HttpStatus.INTERNAL_SERVER_ERROR, "The object could not be serialized as JSON.")),
    JSON_INPUT_MISSING(new Error(                "1040040", HttpStatus.BAD_REQUEST, "JSON input is required.")),
    JSON_INPUT_INVALID(new Error(                "1040041", HttpStatus.BAD_REQUEST, "The input is not valid JSON.")),
    JSON_OBJECT_MISSING(new Error(               "1040042", HttpStatus.BAD_REQUEST, "The object to serialize is required.")),

    // VALIDATION UTILITY ERRORS
    VALIDATION_VALUE_NULL(new Error(              "1040050", HttpStatus.BAD_REQUEST, "A value is required.")),
    VALIDATION_VALUE_BLANK(new Error(             "1040051", HttpStatus.BAD_REQUEST, "A value must not be blank.")),


    //  // STRIPE PROVIDER ERRORS
    // GENERIC ERRORS
    SP_GLOBAL_EXCEPTION(new Error(                 "3050000", HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred. Please try again later.")),
    SP_UNIMPLEMENTED_OPERATION(new Error(          "3050001", HttpStatus.INTERNAL_SERVER_ERROR, "This operation is not supported.")),
    SP_INVALID_REQUEST_BODY(new Error(             "3040000", HttpStatus.BAD_REQUEST, "The request body is invalid or does not match the expected format.")),
    
    HTTP_CLIENT_ERROR(new Error(              "3050002", HttpStatus.BAD_GATEWAY, "The payment provider rejected the request.")),
    HTTP_SERVER_ERROR(new Error(              "3050003", HttpStatus.BAD_GATEWAY, "The payment provider encountered an error.")),
    HTTP_NO_RESPONSE(new Error(                 "3050004", HttpStatus.GATEWAY_TIMEOUT, "No response was received from the payment provider.")),
    STRIPE_PROVIDER_UNAVAILABLE(new Error(     "3050007", HttpStatus.SERVICE_UNAVAILABLE, "The payment provider is currently unavailable.")),
    
    INVALID_STRIPE_RESPONSE(new Error(          "3050005", HttpStatus.BAD_GATEWAY, "The payment provider returned an invalid response.")),
    INVALID_WEBHOOK_SIGNATURE(new Error(        "3050006", HttpStatus.UNAUTHORIZED, "Webhook signature verification failed. The event could not be authenticated.")),
    

    ;
    private final Error error;
    private ErrorEnum(Error error) {
        this.error = error;
    }

    public Error getError(){
        return this.error;
    }
}
