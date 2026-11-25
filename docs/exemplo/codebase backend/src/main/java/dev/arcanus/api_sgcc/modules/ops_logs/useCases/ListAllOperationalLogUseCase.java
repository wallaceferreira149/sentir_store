package dev.arcanus.api_sgcc.modules.ops_logs.useCases;

import dev.arcanus.api_sgcc.modules.ops_logs.dtos.OperationalLogFilter;
import dev.arcanus.api_sgcc.modules.ops_logs.dtos.OperationalLogResponseDto;
import dev.arcanus.api_sgcc.modules.ops_logs.mappers.OperationalLogMapper;
import dev.arcanus.api_sgcc.modules.ops_logs.repositories.OperationalLogRepository;
import dev.arcanus.api_sgcc.modules.ops_logs.specifications.OperationalLogSpecifications;
import dev.arcanus.api_sgcc.modules.ops_logs.value_objects.Cursor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListAllOperationalLogUseCase {

    private final OperationalLogRepository repository;
    private final OperationalLogMapper mapper;

    public ListAllOperationalLogUseCase(OperationalLogRepository repository, OperationalLogMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

//    @Transactional(readOnly = true)
//    public List<OperationalLogResponseDto> execute(OperationalLogFilter filter) {
//
//        if (filter == null || filter.getSize() == null) {
//            return
//        }
//
//        // Get all logs ordered by createdAt desc and map to DTOs
//        return repository.findFirstByOrderByCreatedAtDesc(Pageable.unpaged())
//                .stream()
//                .map(OperationalLogMapper::toResponse)
//                .collect(Collectors.toList());
//    }

    @Transactional
    public Page<OperationalLogResponseDto> executeWithCursorAndFilters(String cursor, OperationalLogFilter filter, int size) {
        Pageable pageable = PageRequest.of(0, size);

//      Se o cursor for enviado, ignora os filtros
        if  (cursor != null && !cursor.isBlank()) {
            Cursor c = Cursor.decode(cursor);
            return repository.findAfter(c.getId(), c.getCreatedAt(), pageable)
                    .map(OperationalLogMapper::toResponse);
        }

//        Se o filtro for enviado, aplica os filtros através da especificação
        if (filter != null) {
            Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
            Pageable pageableWithSort = PageRequest.of(0, filter.getSize()).withSort(sort);
            return repository.findAll(new OperationalLogSpecifications(filter), pageableWithSort)
                    .map(OperationalLogMapper::toResponse);
        }

//        Se não teve cursor nem filto, significa que é o primeiro pedido, então pega o primeiro registro
        return repository.findFirstByOrderByCreatedAtDesc(pageable)
            .map(OperationalLogMapper::toResponse);
    }
}
