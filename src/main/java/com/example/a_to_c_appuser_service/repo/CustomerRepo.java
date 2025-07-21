package com.example.a_to_c_appuser_service.repo;

import com.example.a_to_c_appuser_service.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepo extends JpaRepository<Customer,Long> {
//    @Query("SELECT u FROM User u WHERE u.emailId = :email")
//    boolean findByEmail(@Param("email") String email);
//
//    @Query(value = "SELECT * FROM users WHERE email_id = :email", nativeQuery = true)
//    boolean findByEmailNative(@Param("email") String email);

}
