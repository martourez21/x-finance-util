package com.codedstreams.xfinanceutils.repository;

import com.codedstreams.xfinanceutils.entity.ApiUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ApiUsageRepository extends JpaRepository<ApiUsage, Long> {

    @Query("SELECT COUNT(u) FROM ApiUsage u WHERE u.user.id = ?1 AND u.timestamp >= ?2")
    long countByUserIdAndTimestampAfter(Long userId, LocalDateTime timestamp);

    List<ApiUsage> findByUserIdAndTimestampBetween(Long userId, LocalDateTime start, LocalDateTime end);
}
