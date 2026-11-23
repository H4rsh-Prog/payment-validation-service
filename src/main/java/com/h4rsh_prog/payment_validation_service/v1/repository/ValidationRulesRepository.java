package com.h4rsh_prog.payment_validation_service.v1.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.h4rsh_prog.payment_validation_service.v1.repository.entity.ValidationRulesEntity;

public interface ValidationRulesRepository extends JpaRepository<ValidationRulesEntity, Long> {

    @Query(nativeQuery = true, value = "SELECT validator_name FROM pis_validation_ms.validation_rules WHERE is_active = true ORDER BY priority")
    List<String> findValidatorNameByIsActiveTrueOrderByPriorityAsc();
    
    @Query("SELECT DISTINCT vr FROM ValidationRulesEntity vr LEFT JOIN FETCH vr.params WHERE vr.isActive = true ORDER BY vr.priority")
    List<ValidationRulesEntity> findValidationRulesWithParamsByIsActiveTrueOrderByPriority();
}
