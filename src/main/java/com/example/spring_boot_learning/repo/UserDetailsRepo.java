package com.example.spring_boot_learning.repo;

import com.example.spring_boot_learning.entity.UserDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserDetailsRepo extends JpaRepository<UserDetails,Integer> {
//    @Query("SELECT u FROM User u WHERE u.emailId = :email")
//    boolean findByEmail(@Param("email") String email);
//
//    @Query(value = "SELECT * FROM users WHERE email_id = :email", nativeQuery = true)
//    boolean findByEmailNative(@Param("email") String email);

}
