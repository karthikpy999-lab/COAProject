package com.railcore.coa.repository;
import com.railcore.coa.entity.IoSimulationResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface IoSimulationResultRepository extends JpaRepository<IoSimulationResultEntity, Long> {
    Optional<IoSimulationResultEntity> findByRunId(Long runId);
    java.util.List<IoSimulationResultEntity> findByRunIdIn(java.util.Collection<Long> runIds);
}
