package com.example.ss12_ss03.controller;

import com.example.ss12_ss03.dto.AdminLoginRequest;
import com.example.ss12_ss03.dto.EkycSessionResponse;
import com.example.ss12_ss03.dto.GenericResponse;
import com.example.ss12_ss03.entity.AuditLog;
import com.example.ss12_ss03.service.AdminService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @PostMapping("/login")
    public ResponseEntity<GenericResponse<Map<String, String>>> login(@RequestBody @Valid AdminLoginRequest request) {
        String token = adminService.login(request);
        return ResponseEntity.ok(GenericResponse.success(Map.of("adminToken", token), "Đăng nhập hệ thống quản trị thành công"));
    }

    @GetMapping("/sessions/pending")
    public ResponseEntity<GenericResponse<List<EkycSessionResponse>>> getPendingSessions() {
        List<EkycSessionResponse> list = adminService.getPendingSessions();
        return ResponseEntity.ok(GenericResponse.success(list, "Lấy danh sách hồ sơ chờ duyệt thành công"));
    }

    @GetMapping("/sessions/{id}")
    public ResponseEntity<GenericResponse<EkycSessionResponse>> getSessionDetail(
            @PathVariable("id") UUID id,
            Principal principal,
            HttpServletRequest request) {
        String ipAddress = request.getRemoteAddr();
        EkycSessionResponse response = adminService.getSessionDetail(id, principal.getName(), ipAddress);
        return ResponseEntity.ok(GenericResponse.success(response, "Lấy thông tin chi tiết hồ sơ thành công"));
    }

    @PostMapping("/sessions/{id}/approve")
    public ResponseEntity<GenericResponse<Object>> approveSession(
            @PathVariable("id") UUID id,
            @RequestBody Map<String, String> body,
            Principal principal,
            HttpServletRequest request) {
        String reviewNotes = body.getOrDefault("reviewNotes", "Phê duyệt thủ công từ chuyên viên");
        String ipAddress = request.getRemoteAddr();
        adminService.approveSession(id, principal.getName(), reviewNotes, ipAddress);
        return ResponseEntity.ok(GenericResponse.success("Phê duyệt hồ sơ eKYC và kích hoạt tài khoản thành công"));
    }

    @PostMapping("/sessions/{id}/reject")
    public ResponseEntity<GenericResponse<Object>> rejectSession(
            @PathVariable("id") UUID id,
            @RequestBody Map<String, String> body,
            Principal principal,
            HttpServletRequest request) {
        String reviewNotes = body.getOrDefault("reviewNotes", "Từ chối hồ sơ do thông tin không hợp lệ");
        String ipAddress = request.getRemoteAddr();
        adminService.rejectSession(id, principal.getName(), reviewNotes, ipAddress);
        return ResponseEntity.ok(GenericResponse.success("Từ chối hồ sơ eKYC thành công"));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<GenericResponse<List<AuditLog>>> getAuditLogs(
            Principal principal,
            HttpServletRequest request) {
        String ipAddress = request.getRemoteAddr();
        List<AuditLog> logs = adminService.getAuditLogs(principal.getName(), ipAddress);
        return ResponseEntity.ok(GenericResponse.success(logs, "Truy xuất danh sách nhật ký kiểm toán thành công"));
    }
}
