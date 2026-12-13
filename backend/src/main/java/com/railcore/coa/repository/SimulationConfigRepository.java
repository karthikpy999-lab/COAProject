package com.railcore.coa.repository;

import com.railcore.coa.entity.ModuleType;
import com.railcore.coa.entity.SimulationConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SimulationConfigRepository extends JpaRepository<SimulationConfigEntity, Long> {
    List<SimulationConfigEntity> findByModuleTypeOrderByUpdatedAtDesc(ModuleType moduleType);
    List<SimulationConfigEntity> findAllByOrderByUpdatedAtDesc();
    boolean existsByNameAndModuleType(String name, ModuleType moduleType);
    boolean existsByNameAndModuleTypeAndIdNot(String name, ModuleType moduleType, Long id);
}
