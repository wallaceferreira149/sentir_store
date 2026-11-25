package dev.arcanus.api_sgcc.modules.ops_logs.services;

import dev.arcanus.api_sgcc.domain.exceptions.SGCCInvalidRequestException;
import dev.arcanus.api_sgcc.domain.exceptions.SGCCResourceNotFoundException;
import dev.arcanus.api_sgcc.modules.ops_logs.dtos.FlightControlRequestDto;
import dev.arcanus.api_sgcc.modules.ops_logs.dtos.OperationalLogRequestDto;
import dev.arcanus.api_sgcc.modules.ops_logs.dtos.OperationalLogResponseDto;
import dev.arcanus.api_sgcc.modules.ops_logs.entities.*;
import dev.arcanus.api_sgcc.modules.ops_logs.mappers.OperationalLogMapper;
import dev.arcanus.api_sgcc.modules.ops_logs.repositories.*;
import dev.arcanus.api_sgcc.modules.ops_logs.value_objects.FlightControl;
import dev.arcanus.api_sgcc.modules.ops_logs.value_objects.FlightInfo;
import dev.arcanus.api_sgcc.modules.ops_logs.value_objects.IFF;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OperationalLogService {


}
