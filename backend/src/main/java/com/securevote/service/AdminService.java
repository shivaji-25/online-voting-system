package com.securevote.service;

import com.securevote.dto.PollCreateRequest;
import com.securevote.dto.PollResponse;
import com.securevote.entity.AuditLog;
import com.securevote.entity.Poll;
import com.securevote.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final PollService pollService;
    private final AuditLogRepository auditLogRepository;

    @Transactional
    public PollResponse createPoll(String adminVoterId, PollCreateRequest req) {
        PollResponse poll = pollService.create(req);
        logAction(adminVoterId, "CREATE_POLL", "Created poll: " + poll.getTitle());
        return poll;
    }

    @Transactional
    public void startPoll(String adminVoterId, Long pollId) {
        pollService.startPoll(pollId);
        logAction(adminVoterId, "START_POLL", "Started poll ID: " + pollId);
    }

    @Transactional
    public void endPoll(String adminVoterId, Long pollId) {
        pollService.endPoll(pollId);
        logAction(adminVoterId, "END_POLL", "Ended poll ID: " + pollId);
    }

    private void logAction(String voterId, String action, String details) {
        AuditLog log = AuditLog.builder()
                .action(action)
                .performedBy(voterId)
                .details(details)
                .build();
        auditLogRepository.save(log);
    }
}
