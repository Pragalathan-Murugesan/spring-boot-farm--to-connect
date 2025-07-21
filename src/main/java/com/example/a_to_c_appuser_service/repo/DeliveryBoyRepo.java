package com.example.a_to_c_appuser_service.repo;

import com.example.a_to_c_appuser_service.entity.DeliveryBoy;
import jdk.jfr.Registered;
import org.springframework.data.jpa.repository.JpaRepository;

@Registered
public interface DeliveryBoyRepo extends JpaRepository<DeliveryBoy,Long> {
}
