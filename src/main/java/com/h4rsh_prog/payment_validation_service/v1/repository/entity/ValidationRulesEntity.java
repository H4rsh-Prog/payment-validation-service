package com.h4rsh_prog.payment_validation_service.v1.repository.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@Entity
@Table(name = "validation_rules", schema = "pis_validation_ms", uniqueConstraints = @UniqueConstraint(name = "uk_validator_name", columnNames = "validator_name"))
public class ValidationRulesEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id", nullable = false)
        private Long id;

        @Column(name = "validator_name", nullable = false, length = 50)
        private String validatorName;

        @Column(name = "is_active", nullable = false)
        private Boolean isActive = true;

        @Column(name = "priority", nullable = false)
        private Short priority;

        @OneToMany(mappedBy = "validationRule", fetch = FetchType.LAZY)
        @ToString.Exclude
        @EqualsAndHashCode.Exclude
        private List<ValidationRuleParamEntity> params = new ArrayList<>();

        @Column(name = "created_at", nullable = false, insertable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
        private LocalDateTime createdAt;

        @Column(name = "updated_at", nullable = false, insertable = false, updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
        private LocalDateTime updatedAt;

        public ValidationRulesEntity(String validatorName, Boolean isActive, Short priority) {
                this.validatorName = validatorName;
                this.isActive = isActive;
                this.priority = priority;
        }
}
