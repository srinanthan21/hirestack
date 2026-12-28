package com.hirestack.repository;

import com.hirestack.entity.ApplicationStatusHistory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public interface ApplicationStatusHistoryRepository
        extends JpaRepository<ApplicationStatusHistory, Long> {

    Page<ApplicationStatusHistory>
        findByCompanyIdAndApplicationIdOrderByChangedAtDesc(
            Long companyId,
            Long applicationId,
            Pageable pageable
        );
}