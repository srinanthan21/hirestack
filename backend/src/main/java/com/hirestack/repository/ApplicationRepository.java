package com.hirestack.repository;

import com.hirestack.entity.Application;
import com.hirestack.entity.ApplicationStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    Page<Application> findByCompanyId(
        Long companyId,
        Pageable pageable
    );

    Optional<Application> findByIdAndCompanyId(
        Long id,
        Long companyId
    );

    boolean existsByCompanyIdAndJobIdAndCandidateId(
        Long companyId,
        Long jobId,
        Long candidateId
    );

    Page<Application> findByCompanyIdAndJobId(
        Long companyId,
        Long jobId,
        Pageable pageable
    );

    Page<Application> findByCompanyIdAndCandidateId(
        Long companyId,
        Long candidateId,
        Pageable pageable
    );

    Page<Application> findByCompanyIdAndStatus(
        Long companyId,
        ApplicationStatus status,
        Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a FROM Application a
        WHERE a.id = :applicationId
        AND a.company.id = :companyId
        """)
    Optional<Application> findForUpdate(
        @Param("applicationId") Long applicationId,
        @Param("companyId") Long companyId
    );
}