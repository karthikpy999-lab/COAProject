package com.railcore.coa.repository;
import com.railcore.coa.entity.SimulatedRefundEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface SimulatedRefundRepository extends JpaRepository<SimulatedRefundEntity, Long> {
    Optional<SimulatedRefundEntity> findByBookingId(Long bookingId);
    boolean existsByRefundReference(String refundReference);
}
