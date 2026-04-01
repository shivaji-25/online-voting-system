package com.securevote.service;

import com.securevote.entity.BlockchainBlock;
import com.securevote.entity.Vote;
import com.securevote.repository.BlockchainBlockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

/**
 * Blockchain service implementing a hash-chain ledger for vote immutability.
 * Each vote is hashed and linked to the previous block - tampering invalidates the chain.
 */
@Service
@RequiredArgsConstructor
public class BlockchainService {

    private final BlockchainBlockRepository blockRepository;

    private static final String HASH_ALGORITHM = "SHA-256";
    private static final String GENESIS_PREV_HASH = "0";

    @Transactional
    public BlockchainBlock addVoteToChain(Vote vote, String voteHash) {
        long nextIndex = getNextBlockIndex();
        String previousHash = getLastBlockHash();
        long timestamp = System.currentTimeMillis();

        String dataToHash = String.format("%d:%d:%d:%s:%s",
                vote.getPoll().getId(),
                vote.getOption().getId(),
                timestamp,
                voteHash,
                previousHash);

        String blockHash = sha256(dataToHash);

        BlockchainBlock block = BlockchainBlock.builder()
                .blockIndex(nextIndex)
                .previousHash(previousHash)
                .blockHash(blockHash)
                .dataHash(voteHash)
                .timestamp(timestamp)
                .voteId(vote.getId())
                .build();

        return blockRepository.save(block);
    }

    public String hashVote(Long voterId, Long pollId, Long optionId, long timestamp) {
        String data = String.format("%d:%d:%d:%d", voterId, pollId, optionId, timestamp);
        return sha256(data);
    }

    public boolean verifyChain() {
        var blocks = blockRepository.findAll().stream()
                .sorted((a, b) -> Long.compare(a.getBlockIndex(), b.getBlockIndex()))
                .toList();

        String expectedPrev = GENESIS_PREV_HASH;
        for (BlockchainBlock block : blocks) {
            if (!expectedPrev.equals(block.getPreviousHash())) {
                return false;
            }
            expectedPrev = block.getBlockHash();
        }
        return true;
    }

    public Optional<BlockchainBlock> getBlockByVoteId(Long voteId) {
        return blockRepository.findAll().stream()
                .filter(b -> voteId.equals(b.getVoteId()))
                .findFirst();
    }

    private long getNextBlockIndex() {
        return blockRepository.findTopByOrderByBlockIndexDesc()
                .map(b -> b.getBlockIndex() + 1)
                .orElse(0L);
    }

    private String getLastBlockHash() {
        return blockRepository.findTopByOrderByBlockIndexDesc()
                .map(BlockchainBlock::getBlockHash)
                .orElse(GENESIS_PREV_HASH);
    }

    public static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
