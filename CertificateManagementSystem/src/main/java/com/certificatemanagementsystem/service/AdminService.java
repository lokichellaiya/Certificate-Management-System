package com.certificatemanagementsystem.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.certificatemanagementsystem.model.Admin;
import com.certificatemanagementsystem.repository.AdminRepository;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    public Admin getAdminByUsername(String username) {
        return adminRepository.findByUsername(username);  // ✅ OK
    }

    public boolean validateAdminLogin(String username, String password) {
        Admin admin = adminRepository.findByUsername(username);

        System.out.println("USERNAME: " + username);
        System.out.println("PASSWORD: " + password);
        System.out.println("DB ADMIN: " + (admin != null ? admin.getUsername() : "null"));
        System.out.println("DB PASS: " + (admin != null ? admin.getPassword() : "null"));

        return admin != null && admin.getPassword().equals(password);
    }


}
