package com.securevote.service;

import com.securevote.entity.*;
import com.securevote.repository.PollRepository;
import com.securevote.repository.VoteRepository;
import com.securevote.repository.VoterRepository;
import com.securevote.dto.VoteRequest;
import com.securevote.dto.VoteResultResponse;
import com.securevote.dto.VoteReceiptResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository voteRepository;
    private final VoterRepository voterRepository;
    private final PollRepository pollRepository;
    private final BlockchainService blockchainService;

    @Transactional
    public Vote castVote(String voterId, VoteRequest req) {
        Voter voter = voterRepository.findByVoterId(voterId)
                .orElseThrow(() -> new IllegalArgumentException("Voter not found"));
        Poll poll = pollRepository.findById(req.getPollId())
                .orElseThrow(() -> new IllegalArgumentException("Poll not found"));
        PollOption option = poll.getOptions().stream()
                .filter(o -> o.getId().equals(req.getOptionId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid option"));

        if (poll.getStatus() != Poll.PollStatus.ACTIVE) {
            throw new IllegalStateException("Poll is not active for voting");
        }
        if (voteRepository.existsByVoterIdAndPollId(voter.getId(), poll.getId())) {
            throw new IllegalStateException("Already voted in this poll");
        }

        long timestamp = System.currentTimeMillis();
        String voteHash = blockchainService.hashVote(voter.getId(), poll.getId(), option.getId(), timestamp);

        Vote vote = Vote.builder()
                .voter(voter)
                .poll(poll)
                .option(option)
                .voteHash(voteHash)
                .build();
        vote = voteRepository.save(vote);

        BlockchainBlock block = blockchainService.addVoteToChain(vote, voteHash);
        vote.setBlockchainBlockId(block.getId());
        vote = voteRepository.save(vote);

        return vote;
    }

    public VoteResultResponse getResults(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new IllegalArgumentException("Poll not found"));

        List<Object[]> counts = voteRepository.countVotesByOption(pollId);
        Map<Long, Long> optionVotes = counts.stream()
                .collect(Collectors.toMap(row -> (Long) row[0], row -> (Long) row[1]));

        var optionResults = poll.getOptions().stream()
                .map(o -> new VoteResultResponse.OptionResult(
                        o.getId(), o.getLabel(), optionVotes.getOrDefault(o.getId(), 0L)))
                .collect(Collectors.toList());

        long total = optionResults.stream().mapToLong(VoteResultResponse.OptionResult::getCount).sum();

        return VoteResultResponse.builder()
                .pollId(pollId)
                .pollTitle(poll.getTitle())
                .totalVotes(total)
                .options(optionResults)
                .blockchainVerified(blockchainService.verifyChain())
                .build();
    }


    public VoteReceiptResponse getVoteReceipt(String voterId, Long voteId) {
        Voter voter = voterRepository.findByVoterId(voterId)
                .orElseThrow(() -> new IllegalArgumentException("Voter not found"));

        Vote vote = voteRepository.findById(voteId)
                .orElseThrow(() -> new IllegalArgumentException("Vote not found"));

        if (!vote.getVoter().getId().equals(voter.getId())) {
            throw new IllegalArgumentException("Vote does not belong to this voter");
        }

        var block = blockchainService.getBlockByVoteId(voteId);

        return VoteReceiptResponse.builder()
                .voteId(vote.getId())
                .voteHash(vote.getVoteHash())
                .blockchainBlockId(vote.getBlockchainBlockId())
                .blockHash(block.map(b -> b.getBlockHash()).orElse(null))
                .pollId(vote.getPoll().getId())
                .pollTitle(vote.getPoll().getTitle())
                .votedAt(vote.getCastAt())
                .verified(block.isPresent())
                .build();
    }

}
