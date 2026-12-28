package com.hirestack.repository;

import com.hirestack.entity.Job;
import com.hirestack.entity.JobStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository
        extends JpaRepository<Job, Long> {

    List<Job> findByCompanyId(Long companyId);

    Optional<Job> findByIdAndCompanyId(
        Long id,
        Long companyId
    );

    List<Job> findByCompanyIdAndStatus(
        Long companyId,
        JobStatus status
    );
}