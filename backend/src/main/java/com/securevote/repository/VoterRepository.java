package com.securevote.repository;

import com.securevote.entity.Voter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoterRepository extends JpaRepository<Voter, Long> {

    Optional<Voter> findByVoterId(String voterId);
    Optional<Voter> findByWalletAddress(String walletAddress);
    boolean existsByVoterId(String voterId);
}
