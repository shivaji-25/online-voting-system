-- See who voted for which candidate
SELECT 
    v.id as vote_id,
    vo.voter_id,
    vo.full_name,
    p.title as poll_title,
    po.label as voted_for,
    c.name as candidate_name,
    c.party_name,
    v.cast_at
FROM votes v
JOIN voters vo ON v.voter_id = vo.id
JOIN polls p ON v.poll_id = p.id
JOIN poll_options po ON v.option_id = po.id
LEFT JOIN candidates c ON po.candidate_id = c.id
ORDER BY v.cast_at DESC;
