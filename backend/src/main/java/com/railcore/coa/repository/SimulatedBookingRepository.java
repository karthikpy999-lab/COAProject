package com.railcore.coa.repository;
import com.railcore.coa.entity.SimulatedBookingEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface SimulatedBookingRepository extends JpaRepository<SimulatedBookingEntity, Long> {
    Optional<SimulatedBookingEntity> findByPnrIgnoreCase(String pnr);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from SimulatedBookingEntity b where upper(b.pnr) = upper(:pnr)")
    Optional<SimulatedBookingEntity> findByPnrForUpdate(@Param("pnr") String pnr);

    boolean existsByPnr(String pnr);
    List<SimulatedBookingEntity> findTop20ByClientScopeKeyOrderByCreatedAtDesc(String clientScopeKey);

    long countByTrainServiceIdAndJourneyDateAndTravelClassAndBookingStatus(Long trainServiceId, LocalDate journeyDate, String travelClass, String bookingStatus);

    long countByTrainServiceIdAndJourneyDateAndTravelClassAndQuotaAndBookingStatus(Long trainServiceId, LocalDate journeyDate, String travelClass, String quota, String bookingStatus);
}
