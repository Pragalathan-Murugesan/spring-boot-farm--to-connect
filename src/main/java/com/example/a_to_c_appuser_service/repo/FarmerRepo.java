package com.example.a_to_c_appuser_service.repo;

import com.example.a_to_c_appuser_service.entity.Farmer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FarmerRepo extends JpaRepository<Farmer,Long> {
}
