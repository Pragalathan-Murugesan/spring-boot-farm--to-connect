package com.example.a_to_c_appuser_service.repo;

import com.example.a_to_c_appuser_service.entity.FarmerApproval;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FarmerApprovalRepo extends JpaRepository<FarmerApproval,Long> {
}
