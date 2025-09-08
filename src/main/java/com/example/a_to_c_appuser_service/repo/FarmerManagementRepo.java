package com.example.a_to_c_appuser_service.repo;

import com.example.a_to_c_appuser_service.entity.Farmer;
import com.example.a_to_c_appuser_service.entity.FarmerAccountManagement;
import com.example.a_to_c_appuser_service.entity.FarmerManagement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FarmerManagementRepo extends JpaRepository<FarmerManagement,Long> {

}
