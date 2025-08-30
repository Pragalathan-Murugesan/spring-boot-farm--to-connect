package com.example.a_to_c_appuser_service.repo;

import com.example.a_to_c_appuser_service.entity.AppUser;
import com.example.a_to_c_appuser_service.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppUserRepo extends JpaRepository<AppUser,Long> {
}
