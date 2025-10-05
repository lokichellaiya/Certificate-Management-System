package com.certificatemanagementsystem.service;


	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.stereotype.Service;

	import java.util.List;

	import com.certificatemanagementsystem.model.CertificateRequest;
	import com.certificatemanagementsystem.repository.CertificateRequestRepository;

	@Service
	public class CertificateService {

	    @Autowired
	    private CertificateRequestRepository certificateRequestRepository;

	    public CertificateRequest applyForCertificate(CertificateRequest request) {
	        request.setStatus("Pending");
	        return certificateRequestRepository.save(request);
	    }

	    public List<CertificateRequest> getRequestsByStudentId(String studentId) {
	        return certificateRequestRepository.findByStudentId(studentId);
	    }

	    public List<CertificateRequest> getAllRequests() {
	        return certificateRequestRepository.findAll();
	    }

	    public CertificateRequest approveRequest(Long requestId, String pdfPath) {
	        CertificateRequest request = certificateRequestRepository.findById(requestId).orElse(null);
	        if (request != null) {
	            request.setStatus("Approved");
	            request.setPdfFilePath(pdfPath);
	            certificateRequestRepository.save(request);
	        }
	        return request;
	    }

	    public CertificateRequest rejectRequest(Long requestId) {
	        CertificateRequest request = certificateRequestRepository.findById(requestId).orElse(null);
	        if (request != null) {
	            request.setStatus("Rejected");
	            certificateRequestRepository.save(request);
	        }
	        return request;
	    }

	    public CertificateRequest getRequestById(Long id) {
	        return certificateRequestRepository.findById(id).orElse(null);
	    }
	}



