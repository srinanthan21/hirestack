package com.hirestack.repository;

import com.hirestack.entity.Membership;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface MembershipRepository
        extends JpaRepository<Membership, Long> {

    Optional<Membership> findByCompanyIdAndUserId(
        Long companyId,
        Long userId
    );

    List<Membership> findByUserId(Long userId);

    List<Membership> findByCompanyId(Long companyId);

    boolean existsByCompanyIdAndUserId(
        Long companyId,
        Long userId
    );
}