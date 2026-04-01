-- Check if a specific user has voted
-- Replace '789456123' with the voter ID you want to check
SELECT 
    vo.voter_id,
    vo.full_name,
    CASE WHEN v.id IS NOT NULL THEN 'YES' ELSE 'NO' END as has_voted
FROM voters vo
LEFT JOIN votes v ON vo.id = v.voter_id AND v.poll_id = 1
WHERE vo.voter_id = '789456123';
