package com.securevote.repository;

import com.securevote.entity.BlockchainBlock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BlockchainBlockRepository extends JpaRepository<BlockchainBlock, Long> {

    Optional<BlockchainBlock> findTopByOrderByBlockIndexDesc();
}
