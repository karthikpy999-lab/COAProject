package com.railcore.coa.repository;
import com.railcore.coa.entity.Ieee754ResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface Ieee754ResultRepository extends JpaRepository<Ieee754ResultEntity, Long> {
    Optional<Ieee754ResultEntity> findByRunId(Long runId);
    java.util.List<Ieee754ResultEntity> findByRunIdIn(java.util.Collection<Long> runIds);
}
