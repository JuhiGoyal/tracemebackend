package com.traceme.controller;

import com.traceme.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;
    public AdminController(AdminService adminService) { this.adminService = adminService; }

    @PostMapping("/assign")
    public ResponseEntity<?> assign(@RequestParam Long reportId, @RequestParam Long policeUserId) {
        adminService.assignCase(reportId, policeUserId);
        return ResponseEntity.ok("Assigned");
    }
}
