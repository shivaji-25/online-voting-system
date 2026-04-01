-- INSERT POLL OPTIONS (Run this FIRST to enable voting)

-- Step 1: Delete old poll options
DELETE FROM poll_options;

-- Step 2: Add poll options using correct candidate IDs
INSERT INTO poll_options (poll_id, label, display_order, candidate_id) 
SELECT 1, 'Steve - Party1', 0, id FROM candidates WHERE name = 'Steve';

INSERT INTO poll_options (poll_id, label, display_order, candidate_id) 
SELECT 1, 'Siva - Party2', 1, id FROM candidates WHERE name = 'Siva';

-- Step 3: Verify poll options were added
SELECT * FROM poll_options;
