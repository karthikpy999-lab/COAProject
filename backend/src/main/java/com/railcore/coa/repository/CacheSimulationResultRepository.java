package com.railcore.coa.repository;
import com.railcore.coa.entity.CacheSimulationResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CacheSimulationResultRepository extends JpaRepository<CacheSimulationResultEntity, Long> {
    Optional<CacheSimulationResultEntity> findByRunId(Long runId);
    java.util.List<CacheSimulationResultEntity> findByRunIdIn(java.util.Collection<Long> runIds);
}
