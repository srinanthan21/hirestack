package com.hirestack.repository;

import com.hirestack.entity.Candidate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CandidateRepository
        extends JpaRepository<Candidate, Long> {

    Page<Candidate> findByCompanyId(
        Long companyId,
        Pageable pageable
    );

    Optional<Candidate> findByIdAndCompanyId(
        Long id,
        Long companyId
    );

    boolean existsByCompanyIdAndEmailIgnoreCase(
        Long companyId,
        String email
    );

    Page<Candidate>
        findByCompanyIdAndFullNameContainingIgnoreCase(
            Long companyId,
            String fullName,
            Pageable pageable
        );

    Page<Candidate>
        findByCompanyIdAndSkillsContainingIgnoreCase(
            Long companyId,
            String skills,
            Pageable pageable
        );
}
