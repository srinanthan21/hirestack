package com.hirestack.repository;

import com.hirestack.entity.Interview;
import com.hirestack.entity.InterviewStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface InterviewRepository
        extends JpaRepository<Interview, Long> {

    Page<Interview> findByCompanyId(
        Long companyId,
        Pageable pageable
    );

    Optional<Interview> findByIdAndCompanyId(
        Long id,
        Long companyId
    );

    Page<Interview> findByCompanyIdAndApplicationId(
        Long companyId,
        Long applicationId,
        Pageable pageable
    );

    Page<Interview> findByCompanyIdAndInterviewerId(
        Long companyId,
        Long interviewerId,
        Pageable pageable
    );

    Page<Interview> findByCompanyIdAndStatus(
        Long companyId,
        InterviewStatus status,
        Pageable pageable
    );

    List<Interview> findByCompanyIdAndInterviewerIdAndStatus(
        Long companyId,
        Long interviewerId,
        InterviewStatus status
    );
}