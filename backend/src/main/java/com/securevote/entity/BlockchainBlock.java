package com.securevote.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * Represents a block in the voting blockchain ledger.
 * Each vote is hashed and chained to previous blocks for immutability.
 */
@Entity
@Table(name = "blockchain_blocks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BlockchainBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "block_index", nullable = false, unique = true)
    private Long blockIndex;

    @Column(name = "previous_hash")
    private String previousHash;

    @Column(name = "block_hash", nullable = false, unique = true)
    private String blockHash;

    @Column(name = "data_hash", nullable = false)
    private String dataHash;

    @Column(nullable = false)
    private Long timestamp;

    @Column(name = "vote_id")
    private Long voteId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
