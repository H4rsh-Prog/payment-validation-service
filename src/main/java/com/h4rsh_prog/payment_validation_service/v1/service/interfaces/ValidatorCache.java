package com.h4rsh_prog.payment_validation_service.v1.service.interfaces;

import java.util.List;

public interface ValidatorCache {
    List<String> getValidatorNames();
    String getParam(String validatorName, String paramName);
}
