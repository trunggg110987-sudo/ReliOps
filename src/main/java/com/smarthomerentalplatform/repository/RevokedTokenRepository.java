package com.smarthomerentalplatform.repository;

import com.smarthomerentalplatform.repository.entity.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, String> {
    long deleteByExpiresAtBefore(Instant time);

    @Query(value = "SELECT GET_LOCK(:lockName, 0)", nativeQuery = true)
    Integer tryAcquireLock(@Param("lockName") String lockName);

    @Query(value = "SELECT RELEASE_LOCK(:lockName)", nativeQuery = true)
    Integer releaseLock(@Param("lockName") String lockName);
}
