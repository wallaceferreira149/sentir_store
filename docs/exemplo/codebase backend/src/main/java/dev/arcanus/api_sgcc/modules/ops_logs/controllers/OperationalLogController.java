package dev.arcanus.api_sgcc.modules.ops_logs.controllers;

import dev.arcanus.api_sgcc.modules.ops_logs.dtos.OperationalLogFilter;
import dev.arcanus.api_sgcc.modules.ops_logs.dtos.OperationalLogRequestDto;
import dev.arcanus.api_sgcc.modules.ops_logs.dtos.OperationalLogResponseDto;
import dev.arcanus.api_sgcc.modules.ops_logs.useCases.CreateOperationalLogUseCase;
import dev.arcanus.api_sgcc.modules.ops_logs.useCases.ListAllOperationalLogUseCase;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Instant;

@RestController
@RequestMapping("/api/v1/ops-logs")
@Validated
public class OperationalLogController {

    private final CreateOperationalLogUseCase createUseCase;
    private final ListAllOperationalLogUseCase listAllUseCase;

    public OperationalLogController(
            CreateOperationalLogUseCase createUseCase,
            ListAllOperationalLogUseCase listAllUseCase
    ) {
        this.createUseCase = createUseCase;
        this.listAllUseCase = listAllUseCase;
    }

    @PostMapping
    public ResponseEntity<OperationalLogResponseDto> createOpLog(
            @Valid @RequestBody OperationalLogRequestDto request,
            UriComponentsBuilder uriBuilder
    ) {
        OperationalLogResponseDto response = createUseCase.execute(request);
        URI uri = uriBuilder.path("/api/v1/ops-logs/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<OperationalLogResponseDto>> listAllOpsLogsPaged(
            @RequestParam(required = false) String cursor,
            @RequestParam(required = false) String operatorId,
            @RequestParam(required = false) String instructorId,
            @RequestParam(required = false) String assistantId,
            @RequestParam(required = false) String localeId,
            @RequestParam(required = false) String instructionOrderId,
            @RequestParam(required = false) String opsRoleId,
            @RequestParam(required = false) Boolean isReal,
            @RequestParam(required = false) Instant startDate,
            @RequestParam(required = false) Instant endDate,
            @RequestParam(defaultValue = "20") int size,
            Pageable pageable
    ) {
        if (size > 100) {
            size = 100;
        }

        OperationalLogFilter filter = null;
        boolean hasFilterParams = operatorId != null || instructorId != null
            || assistantId != null || localeId != null
            || instructionOrderId != null || opsRoleId != null
            || isReal != null || startDate != null || endDate != null;

        if (hasFilterParams) {
            filter = new OperationalLogFilter();
            if (operatorId != null) filter.setOperatorId(Long.valueOf(operatorId));
            if (assistantId != null) filter.setAssistantId(Long.valueOf(assistantId));
            if (instructorId != null) filter.setInstructorId(Long.valueOf(instructorId));
            if (localeId != null) filter.setLocaleId(Long.valueOf(localeId));
            if (instructionOrderId != null) filter.setInstructionOrderId(Long.valueOf(instructionOrderId));
            if (opsRoleId != null) filter.setOpsRoleId(Long.valueOf(opsRoleId));
            if (isReal != null) filter.setIsReal(isReal);
            if (startDate != null) filter.setStartDate(startDate);
            if (endDate != null) filter.setEndDate(endDate);
            filter.setSize(size);
        }

        Page<OperationalLogResponseDto> result = listAllUseCase.executeWithCursorAndFilters(cursor, filter, size);
        return ResponseEntity.ok(result);
    }
}
