package com.amber.gkamber.repository;

import com.amber.gkamber.enums.TokenType;
import com.amber.gkamber.models.AuthTokenModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuthTokenRepository extends JpaRepository<AuthTokenModel, String> {

    List<AuthTokenModel> findByUser_IdAndDeviceFcmTokenAndRevokedFalse(Long userId, String deviceInfo);


    Optional<AuthTokenModel> findByTokenAndTokenTypeAndRevokedFalse(String token, TokenType tokenType);

    @Modifying
    @Transactional
    @Query("UPDATE AuthTokenModel at SET at.revoked = :value WHERE at.user.id = :userId AND at.revoked = false")
    int updateRevokedByUser_IdAndRevokedFalse(@Param("value") boolean value, @Param("userId") Long userId);

    Optional<AuthTokenModel> findByToken(String token);
}
