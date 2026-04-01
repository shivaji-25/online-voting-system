-- See a specific vote with its blockchain proof
-- Replace '789456123' with the voter ID you want to check
SELECT 
    v.id as vote_id,
    vo.voter_id,
    v.vote_hash,
    bb.block_index,
    bb.block_hash,
    v.cast_at
FROM votes v
JOIN voters vo ON v.voter_id = vo.id
LEFT JOIN blockchain_blocks bb ON v.blockchain_block_id = bb.id
WHERE vo.voter_id = '789456123';
