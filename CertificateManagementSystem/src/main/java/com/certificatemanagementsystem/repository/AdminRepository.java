package com.certificatemanagementsystem.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.certificatemanagementsystem.model.Admin;


@Repository
public interface AdminRepository extends JpaRepository<Admin, String> {
    Admin findByUsername(String username);  // ✅ Matches your entity field
}





