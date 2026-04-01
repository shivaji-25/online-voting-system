package com.securevote.service;

import com.securevote.entity.Poll;
import com.securevote.entity.PollOption;
import com.securevote.entity.Poll.PollStatus;
import com.securevote.repository.PollRepository;
import com.securevote.dto.PollCreateRequest;
import com.securevote.dto.PollResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PollService {

    private final PollRepository pollRepository;

    @Transactional
    public PollResponse create(PollCreateRequest req) {
        String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Poll poll = Poll.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .code(code)
                .status(PollStatus.DRAFT)
                .build();

        int order = 0;
        for (String label : req.getOptions()) {
            PollOption opt = PollOption.builder()
                    .poll(poll)
                    .label(label)
                    .displayOrder(order++)
                    .build();
            poll.getOptions().add(opt);
        }
        poll = pollRepository.save(poll);
        return toResponse(poll);
    }

    @Transactional(readOnly = true)
    public List<PollResponse> listActive() {
        return pollRepository.findByStatus(PollStatus.ACTIVE).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PollResponse getByCode(String code) {
        Poll poll = pollRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Poll not found"));
        return toResponse(poll);
    }

    @Transactional(readOnly = true)
    public PollResponse getById(Long id) {
        Poll poll = pollRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Poll not found"));
        return toResponse(poll);
    }

    @Transactional
    public void startPoll(Long id) {
        Poll poll = pollRepository.findById(id).orElseThrow();
        poll.setStatus(PollStatus.ACTIVE);
        poll.setStartTime(java.time.Instant.now());
        pollRepository.save(poll);
    }

    @Transactional
    public void endPoll(Long id) {
        Poll poll = pollRepository.findById(id).orElseThrow();
        poll.setStatus(PollStatus.ENDED);
        poll.setEndTime(java.time.Instant.now());
        pollRepository.save(poll);
    }

    private PollResponse toResponse(Poll poll) {
        var options = poll.getOptions().stream()
                .map(o -> {
                    PollResponse.CandidateDto candidateDto = null;
                    if (o.getCandidate() != null) {
                        var c = o.getCandidate();
                        candidateDto = PollResponse.CandidateDto.builder()
                                .id(c.getId())
                                .name(c.getName())
                                .partyName(c.getPartyName())
                                .partySymbol(c.getPartySymbol())
                                .photoUrl(c.getPhotoUrl())
                                .description(c.getDescription())
                                .build();
                    }
                    return new PollResponse.OptionDto(o.getId(), o.getLabel(), o.getDisplayOrder(), candidateDto);
                })
                .collect(Collectors.toList());
        return PollResponse.builder()
                .id(poll.getId())
                .title(poll.getTitle())
                .description(poll.getDescription())
                .code(poll.getCode())
                .status(poll.getStatus().name())
                .options(options)
                .startTime(poll.getStartTime())
                .endTime(poll.getEndTime())
                .build();
    }
}
