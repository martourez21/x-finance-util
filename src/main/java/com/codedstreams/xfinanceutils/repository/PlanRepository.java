package com.codedstreams.xfinanceutils.repository;

import com.codedstreams.xfinanceutils.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {
    Optional<Plan> findByNameIgnoreCase(String name);
    List<Plan> findByActiveTrue();
}
