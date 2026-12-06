package com.example.rh_managment.repository;

import com.example.rh_managment.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<RoleEntity, Long> {
    boolean existsByNameRoleIgnoreCase(String nameRole);
    boolean existsByNameRoleIgnoreCaseAndIdRoleNot(String nameRole, Long idRole);
    Optional<RoleEntity> findByNameRoleIgnoreCase(String nameRole);
}