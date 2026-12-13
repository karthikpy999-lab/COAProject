package com.railcore.coa.repository;

import com.railcore.coa.entity.ModuleType;
import com.railcore.coa.entity.SimulationRunEntity;
import com.railcore.coa.entity.SimulationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SimulationRunRepository extends JpaRepository<SimulationRunEntity, Long> {
    List<SimulationRunEntity> findTop50ByOrderByStartedAtDesc();
    List<SimulationRunEntity> findTop50ByModuleTypeOrderByStartedAtDesc(ModuleType moduleType);
    Page<SimulationRunEntity> findAllByOrderByStartedAtDesc(Pageable pageable);
    Page<SimulationRunEntity> findByModuleTypeOrderByStartedAtDesc(ModuleType moduleType, Pageable pageable);
    long countByStatus(SimulationStatus status);
    long countByModuleType(ModuleType moduleType);
    long countByModuleTypeAndStatus(ModuleType moduleType, SimulationStatus status);
}
