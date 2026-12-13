package com.railcore.coa.repository;
import com.railcore.coa.entity.SimulatedTrainServiceEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
public interface SimulatedTrainServiceRepository extends JpaRepository<SimulatedTrainServiceEntity, Long> {
    List<SimulatedTrainServiceEntity> findByActiveTrueOrderByDepartureTimeAsc();
    Optional<SimulatedTrainServiceEntity> findByIdAndActiveTrue(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from SimulatedTrainServiceEntity t where t.id = :id and t.active = true")
    Optional<SimulatedTrainServiceEntity> findActiveByIdForUpdate(@Param("id") Long id);
}
