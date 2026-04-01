-- Verify blockchain chain integrity
SELECT 
    block_index,
    LEFT(previous_hash, 10) as prev_hash,
    LEFT(block_hash, 10) as curr_hash,
    vote_id
FROM blockchain_blocks
ORDER BY block_index;
