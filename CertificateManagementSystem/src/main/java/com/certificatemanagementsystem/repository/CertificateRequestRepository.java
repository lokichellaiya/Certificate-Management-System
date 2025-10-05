package com.certificatemanagementsystem.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.certificatemanagementsystem.model.CertificateRequest;

public interface CertificateRequestRepository extends JpaRepository<CertificateRequest, Long> {
	    List<CertificateRequest> findByStudentId(String studentId);
}



