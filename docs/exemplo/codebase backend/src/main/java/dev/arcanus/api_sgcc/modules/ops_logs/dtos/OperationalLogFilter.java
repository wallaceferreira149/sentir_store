package dev.arcanus.api_sgcc.modules.ops_logs.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OperationalLogFilter {

    private Long operatorId;
    private Long instructorId;
    private Long assistantId;
    private Long localeId;
    private Long instructionOrderId;
    private Long opsRoleId;
    private Boolean isReal;
    private Instant startDate;
    private Instant endDate;

    @Min(1)
    @Max(100)
    private Integer size = 20;

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public Long getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(Long instructorId) {
        this.instructorId = instructorId;
    }

    public Long getAssistantId() {
        return assistantId;
    }

    public void setAssistantId(Long assistantId) {
        this.assistantId = assistantId;
    }

    public Long getLocaleId() {
        return localeId;
    }

    public void setLocaleId(Long localeId) {
        this.localeId = localeId;
    }

    public Long getInstructionOrderId() {
        return instructionOrderId;
    }

    public void setInstructionOrderId(Long instructionOrderId) {
        this.instructionOrderId = instructionOrderId;
    }

    public Long getOpsRoleId() {
        return opsRoleId;
    }

    public void setOpsRoleId(Long opsRoleId) {
        this.opsRoleId = opsRoleId;
    }

    public Boolean getIsReal() {
        return isReal;
    }

    public void setIsReal(Boolean real) {
        isReal = real;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public void setStartDate(Instant startDate) {
        this.startDate = startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }

    public void setEndDate(Instant endDate) {
        this.endDate = endDate;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }
}
