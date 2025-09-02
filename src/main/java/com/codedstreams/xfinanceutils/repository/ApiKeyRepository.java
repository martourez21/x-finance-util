package com.codedstreams.xfinanceutils.repository;

import com.codedstreams.xfinanceutils.entity.ApiKey;
import com.codedstreams.xfinanceutils.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {
    Optional<ApiKey> findByKeyIdAndStatus(String keyId, ApiKey.KeyStatus status);
    List<ApiKey> findByUserIdAndStatus(Long userId, ApiKey.KeyStatus status);
    Optional<ApiKey> findByKeyId(String keyId);

    @Query("SELECT a FROM ApiKey a " +
            "JOIN FETCH a.user u " +
            "JOIN FETCH u.plan " +
            "WHERE a.keyId = :keyId")
    Optional<ApiKey> findByKeyIdWithUserAndPlan(@Param("keyId") String keyId);

    @Query("SELECT a FROM ApiKey a " +
            "JOIN FETCH a.user u " +
            "JOIN FETCH u.plan " +
            "WHERE a.keyId = :keyId AND a.status = :status")
    Optional<ApiKey> findByKeyIdWithUserAndPlan(@Param("keyId") String keyId,
                                                @Param("status") ApiKey.KeyStatus status);

}
