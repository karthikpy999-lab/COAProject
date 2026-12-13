package com.railcore.coa.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.railcore.coa.dto.config.SimulationConfigRequest;
import com.railcore.coa.dto.config.SimulationConfigResponse;
import com.railcore.coa.entity.ModuleType;
import com.railcore.coa.entity.SimulationConfigEntity;
import com.railcore.coa.exception.BadRequestException;
import com.railcore.coa.exception.ConflictException;
import com.railcore.coa.exception.NotFoundException;
import com.railcore.coa.repository.SimulationConfigRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class SimulationConfigService {

    private final SimulationConfigRepository repository;
    private final ObjectMapper objectMapper;

    public SimulationConfigService(SimulationConfigRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public SimulationConfigResponse create(SimulationConfigRequest request) {
        validateBusinessRules(request);
        if (repository.existsByNameAndModuleType(request.getName().trim(), request.getModuleType())) {
            throw new ConflictException("Config name already exists for this module type");
        }
        SimulationConfigEntity entity = new SimulationConfigEntity();
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional
    public SimulationConfigResponse update(Long id, SimulationConfigRequest request) {
        validateBusinessRules(request);
        SimulationConfigEntity entity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Simulation config not found: " + id));
        if (repository.existsByNameAndModuleTypeAndIdNot(request.getName().trim(), request.getModuleType(), id)) {
            throw new ConflictException("Config name already exists for this module type");
        }
        apply(entity, request);
        return toResponse(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public SimulationConfigResponse get(Long id) {
        SimulationConfigEntity entity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Simulation config not found: " + id));
        return toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<SimulationConfigResponse> list(ModuleType moduleType) {
        List<SimulationConfigEntity> entities = moduleType == null
                ? repository.findAllByOrderByUpdatedAtDesc()
                : repository.findByModuleTypeOrderByUpdatedAtDesc(moduleType);
        return entities.stream().map(this::toResponse).toList();
    }

    @Transactional
    public void delete(Long id) {
        SimulationConfigEntity entity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Simulation config not found: " + id));
        repository.delete(entity);
    }

    private void validateBusinessRules(SimulationConfigRequest request) {
        if (request.getConfig() == null || request.getConfig().isEmpty()) {
            throw new BadRequestException("config must not be empty");
        }
        // JSON serializability check to ensure valid persisted config payload.
        writeJson(request.getConfig());
    }

    private void apply(SimulationConfigEntity entity, SimulationConfigRequest request) {
        entity.setName(request.getName().trim());
        entity.setModuleType(request.getModuleType());
        entity.setDescription(request.getDescription());
        entity.setConfigJson(writeJson(request.getConfig()));
    }

    private SimulationConfigResponse toResponse(SimulationConfigEntity entity) {
        SimulationConfigResponse dto = new SimulationConfigResponse();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setModuleType(entity.getModuleType());
        dto.setDescription(entity.getDescription());
        dto.setConfig(readJson(entity.getConfigJson()));
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    private String writeJson(Map<String, Object> value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("config must be valid JSON");
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> readJson(String json) {
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception e) {
            throw new BadRequestException("Stored config JSON is invalid");
        }
    }
}
