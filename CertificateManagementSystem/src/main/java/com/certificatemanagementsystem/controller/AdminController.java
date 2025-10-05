package com.certificatemanagementsystem.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.certificatemanagementsystem.model.CertificateRequest;
import com.certificatemanagementsystem.model.Student;
import com.certificatemanagementsystem.repository.CertificateRequestRepository;
import com.certificatemanagementsystem.service.CertificateService;
import com.certificatemanagementsystem.service.PDFGeneratorService;
import com.certificatemanagementsystem.service.StudentService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CertificateService certificateService;

    @Autowired
    private StudentService studentService;

    @Autowired
    private PDFGeneratorService pdfGeneratorService;
    
    @Autowired
    private CertificateRequestRepository certificateRequestRepository;


    // 1. Admin Login Page
    @GetMapping("/login")
    public String loginForm() {
        return "admin/login";
    }

    // 2. Handle Admin Login Submission
    @PostMapping("/login")
    public String loginSubmit(@RequestParam String username,
                              @RequestParam String password,
                              Model model,
                              HttpSession session) {

        // Hardcoded admin credentials
        if (username.equals("admin") && password.equals("admin123")) {
            session.setAttribute("adminUsername", username);
            return "redirect:/admin/dashboard";
        } else {
            model.addAttribute("error", "Invalid admin credentials");
            return "admin/login";
        }
    }

    // 3. Admin Dashboard (Optional landing page after login)
    @GetMapping("/dashboard")
    public String adminDashboard() {
        return "admin/dashboard";
    }

    // 4. View All Certificate Requests
    @GetMapping("/requests")
    public String viewRequests(Model model, HttpSession session) {
        if (session.getAttribute("adminUsername") == null) {
            return "redirect:/admin/login";
        }

        List<CertificateRequest> requests = certificateService.getAllRequests();
        model.addAttribute("requests", requests);
        return "admin/requests";
    }

    // 5. Approve Request and Generate PDF
    @PostMapping("/approve/{id}")
    public String approveRequest(@PathVariable Long id, HttpSession session) throws Exception {
        if (session.getAttribute("adminUsername") == null) {
            return "redirect:/admin/login";
        }

        CertificateRequest request = certificateService.getRequestById(id);
        Student student = studentService.getStudentById(request.getStudentId());

        String pdfPath = pdfGeneratorService.generateCertificatePdf(request, student);
        certificateService.approveRequest(id, pdfPath);

        return "redirect:/admin/requests";
    }

    // 6. Reject Request
    @PostMapping("/reject/{id}")
    public String rejectRequest(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("adminUsername") == null) {
            return "redirect:/admin/login";
        }

        certificateService.rejectRequest(id);
        return "redirect:/admin/requests";
    }
    @PostMapping("/delete-request/{id}")
    public String deleteRequest(@PathVariable Long id) {
        certificateRequestRepository.deleteById(id);
        return "redirect:/admin/requests";
    }
}
