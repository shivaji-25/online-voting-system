package com.securevote.controller;

import com.securevote.dto.PollCreateRequest;
import com.securevote.dto.PollResponse;
import com.securevote.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/polls")
    public ResponseEntity<PollResponse> createPoll(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody PollCreateRequest req) {
        return ResponseEntity.ok(adminService.createPoll(user.getUsername(), req));
    }

    @PostMapping("/polls/{id}/start")
    public ResponseEntity<Void> startPoll(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        adminService.startPoll(user.getUsername(), id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/polls/{id}/end")
    public ResponseEntity<Void> endPoll(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long id) {
        adminService.endPoll(user.getUsername(), id);
        return ResponseEntity.ok().build();
    }
}
