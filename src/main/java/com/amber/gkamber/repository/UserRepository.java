package com.amber.gkamber.repository;

import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.models.UserModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserModel, Long> {
    boolean existsByEmailAndDeleteFlagFalse(String email);
    boolean existsByPhoneAndDeleteFlagFalse(String phoneNumber);
    Optional<UserModel> findByEmailAndDeleteFlagFalse(String email);
    boolean existsByRoleModel_RoleNameAndDeleteFlagFalse(RoleEnum roleEnum);
    int countByRoleModel_RoleNameAndDeleteFlagFalse(RoleEnum roleEnum);
    Page<UserModel> findByRoleModel_RoleName(RoleEnum roleEnum, Pageable pageable);

    @Query("""
    SELECT DISTINCT u 
    FROM UserModel u
    JOIN FETCH u.authTokenModels t
    WHERE u.roleModel.roleName = :role
    """)
    Page<UserModel> findUsersByRoleJoinedWithAuthTokensModel(@Param("role") RoleEnum role, Pageable pageable);

    Optional<UserModel> findByIdAndDeleteFlagFalse(Long userId);
}
