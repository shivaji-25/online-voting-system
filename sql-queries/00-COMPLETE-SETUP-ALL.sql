-- COMPLETE SETUP - Run this ENTIRE file to set up everything

-- Step 1: Delete all old data
DELETE FROM blockchain_blocks;
DELETE FROM votes;
DELETE FROM audit_logs;
DELETE FROM poll_options;
DELETE FROM polls;
DELETE FROM candidates;
DELETE FROM voters WHERE voter_id != 'ADMIN001';

-- Step 2: Add candidates FIRST
INSERT INTO candidates (name, party_name, party_symbol, photo_url, description) 
VALUES ('Steve', 'Party1', '⭐', 'https://i.pravatar.cc/150?img=12', 'Candidate from Party1');

INSERT INTO candidates (name, party_name, party_symbol, photo_url, description) 
VALUES ('Siva', 'Party2', '🏛️', 'https://i.pravatar.cc/150?img=33', 'Candidate from Party2');

-- Step 3: Add voters
INSERT INTO voters (voter_id, password_hash, full_name, wallet_address, role, verified, blockchain_identity_hash, created_at, updated_at) 
VALUES ('VOTER001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO', 'John Smith', '0x1234567890ABCDEF', 'VOTER', true, 'hash001', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO voters (voter_id, password_hash, full_name, wallet_address, role, verified, blockchain_identity_hash, created_at, updated_at) 
VALUES ('789456123', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhkO', 'User 789456123', '0x789456123ABC', 'VOTER', true, 'hash789456123', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Step 4: Create poll
INSERT INTO polls (title, description, code, status, created_at, start_time, end_time) 
VALUES ('2024 General Election', 'Vote for your representative', 'ELECT-2024', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, DATEADD('DAY', 7, CURRENT_TIMESTAMP));

-- Step 5: Get the IDs we just created
SELECT 'Candidates:' as info, id, name FROM candidates;
SELECT 'Polls:' as info, id, title FROM polls;

-- Step 6: Add poll options (this will work now because candidates and polls exist)
-- We use the LAST_INSERT_ID or we can hardcode based on what we see above
INSERT INTO poll_options (poll_id, label, display_order, candidate_id) 
VALUES (
    (SELECT id FROM polls WHERE code = 'ELECT-2024'),
    'Steve - Party1',
    0,
    (SELECT id FROM candidates WHERE name = 'Steve')
);

INSERT INTO poll_options (poll_id, label, display_order, candidate_id) 
VALUES (
    (SELECT id FROM polls WHERE code = 'ELECT-2024'),
    'Siva - Party2',
    1,
    (SELECT id FROM candidates WHERE name = 'Siva')
);

-- Step 7: Verify everything
SELECT 'Setup Complete!' as status;
SELECT 'Voters:' as table_name, COUNT(*) as count FROM voters;
SELECT 'Candidates:' as table_name, COUNT(*) as count FROM candidates;
SELECT 'Polls:' as table_name, COUNT(*) as count FROM polls;
SELECT 'Poll Options:' as table_name, COUNT(*) as count FROM poll_options;

-- Step 8: Show the poll options
SELECT po.id, po.poll_id, po.label, c.name as candidate_name, c.party_name
FROM poll_options po
JOIN candidates c ON po.candidate_id = c.id;
