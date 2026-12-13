package com.railcore.coa.repository;
import com.railcore.coa.entity.ConcurrencySimulationResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ConcurrencySimulationResultRepository extends JpaRepository<ConcurrencySimulationResultEntity, Long> {
    Optional<ConcurrencySimulationResultEntity> findByRunId(Long runId);
    java.util.List<ConcurrencySimulationResultEntity> findByRunIdIn(java.util.Collection<Long> runIds);
}
