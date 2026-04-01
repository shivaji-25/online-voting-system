package com.securevote.controller;

import com.securevote.dto.PollCreateRequest;
import com.securevote.dto.PollResponse;
import com.securevote.service.PollService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/polls")
@RequiredArgsConstructor
public class PollController {

    private final PollService pollService;

    @PostMapping
    public ResponseEntity<PollResponse> create(@Valid @RequestBody PollCreateRequest req) {
        return ResponseEntity.ok(pollService.create(req));
    }

    @GetMapping
    public ResponseEntity<List<PollResponse>> listActive() {
        return ResponseEntity.ok(pollService.listActive());
    }

    @GetMapping("/public/active")
    public ResponseEntity<List<PollResponse>> listActivePublic() {
        return ResponseEntity.ok(pollService.listActive());
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<PollResponse> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(pollService.getByCode(code));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PollResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(pollService.getById(id));
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<Void> start(@PathVariable Long id) {
        pollService.startPoll(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/end")
    public ResponseEntity<Void> end(@PathVariable Long id) {
        pollService.endPoll(id);
        return ResponseEntity.ok().build();
    }
}
