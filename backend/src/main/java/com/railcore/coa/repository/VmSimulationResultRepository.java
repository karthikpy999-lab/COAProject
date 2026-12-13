package com.railcore.coa.repository;
import com.railcore.coa.entity.VmSimulationResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface VmSimulationResultRepository extends JpaRepository<VmSimulationResultEntity, Long> {
    Optional<VmSimulationResultEntity> findByRunId(Long runId);
    java.util.List<VmSimulationResultEntity> findByRunIdIn(java.util.Collection<Long> runIds);
}
