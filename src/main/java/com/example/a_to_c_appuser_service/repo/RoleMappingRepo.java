package com.example.a_to_c_appuser_service.repo;

import com.example.a_to_c_appuser_service.entity.RoleMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleMappingRepo extends JpaRepository<RoleMapping,Long> {
}
