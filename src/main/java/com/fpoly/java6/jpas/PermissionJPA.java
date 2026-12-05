package com.fpoly.java6.jpas;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.fpoly.java6.entities.PermissionEntity;

public interface PermissionJPA extends JpaRepository<PermissionEntity, Integer> {
    @Query(value = "SELECT p.code FROM permissions p JOIN user_permissions up ON up.permission_id = p.id WHERE up.user_id = ?1", nativeQuery = true)
    List<String> findCodesByUserId(Integer userId);
}
