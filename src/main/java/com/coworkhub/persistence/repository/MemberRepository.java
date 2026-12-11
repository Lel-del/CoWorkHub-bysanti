package com.coworkhub.persistence.repository;

import com.coworkhub.persistence.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.*;

public interface MemberRepository extends JpaRepository<Member, Long> {
    @EntityGraph(attributePaths = {"plan", "userAccount"})
    List<Member> findAll();

    @EntityGraph(attributePaths = {"plan", "userAccount"})
    List<Member> findByFullNameContainingIgnoreCase(String name);

    @EntityGraph(attributePaths = {"plan", "userAccount"})
    List<Member> findByStatus(MemberStatus status);

    @EntityGraph(attributePaths = {"plan", "userAccount"})
    List<Member> findByFullNameContainingIgnoreCaseAndStatus(String name, MemberStatus status);

    Optional<Member> findByUserAccountUsername(String username);
    boolean existsByPlanId(Long planId);
    boolean existsByDocumentNumber(String documentNumber);
    boolean existsByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Member m where m.id = :id")
    Optional<Member> lockById(@Param("id") Long id);
}

