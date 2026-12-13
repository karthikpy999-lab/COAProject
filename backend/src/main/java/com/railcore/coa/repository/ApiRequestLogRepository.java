package com.railcore.coa.repository;
import com.railcore.coa.entity.ApiRequestLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ApiRequestLogRepository extends JpaRepository<ApiRequestLogEntity, Long> {}
