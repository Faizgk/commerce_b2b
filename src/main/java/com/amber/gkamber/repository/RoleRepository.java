package com.amber.gkamber.repository;

import com.amber.gkamber.enums.RoleEnum;
import com.amber.gkamber.models.RoleModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<RoleModel, Integer> {

    Optional<RoleModel> findByRoleName(RoleEnum role);
}
