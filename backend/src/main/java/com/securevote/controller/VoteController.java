package com.securevote.controller;

import com.securevote.dto.VoteRequest;
import com.securevote.dto.VoteResultResponse;
import com.securevote.dto.VoteReceiptResponse;
import com.securevote.service.VoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/votes")
@RequiredArgsConstructor
public class VoteController {

    private final VoteService voteService;

    @PostMapping
    public ResponseEntity<Map<String, String>> castVote(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody VoteRequest req) {
        voteService.castVote(user.getUsername(), req);
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Vote recorded on blockchain"));
    }

    @GetMapping("/results/{pollId}")
    public ResponseEntity<VoteResultResponse> getResults(@PathVariable Long pollId) {
        return ResponseEntity.ok(voteService.getResults(pollId));
    }


    @GetMapping("/verify/{voteId}")
    public ResponseEntity<?> getVoteReceipt(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long voteId) {
        return ResponseEntity.ok(voteService.getVoteReceipt(user.getUsername(), voteId));
    }

}
