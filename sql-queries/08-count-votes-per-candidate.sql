-- Count total votes for each candidate
SELECT 
    c.name as candidate_name,
    c.party_name,
    COUNT(v.id) as total_votes
FROM candidates c
LEFT JOIN poll_options po ON c.id = po.candidate_id
LEFT JOIN votes v ON po.id = v.option_id
WHERE po.poll_id = 1
GROUP BY c.id, c.name, c.party_name
ORDER BY total_votes DESC;
