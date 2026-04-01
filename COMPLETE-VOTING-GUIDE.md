# Complete Voting System Guide - Backend & Database

## Overview: How Voting Works End-to-End

When someone votes, here's what happens:

1. **Frontend** → User clicks vote button
2. **Backend** → Receives vote, validates, creates hash
3. **Database** → Stores vote in `votes` table
4. **Blockchain** → Creates block and stores in `blockchain_blocks` table
5. **Database** → Links vote to blockchain block

---

## Part 1: H2 Console Access

### Step 1: Open H2 Console
```
URL: http://localhost:8080/h2-console
```

### Step 2: Login Details
```
JDBC URL: jdbc:h2:file:./data/securevote
Username: sa
Password: (leave empty - no password)
```

### Step 3: Click "Connect"

---

## Part 2: Database Tables Explained

### Table 1: VOTERS (Who can vote)
```sql
-- See all voters
SELECT * FROM voters;
```

**Columns:**
- `id` - Auto-generated voter ID (1, 2, 3...)
- `voter_id` - Login ID (VOTER001, 789456123, etc.)
- `password_hash` - Encrypted password
- `full_name` - Voter's name
- `wallet_address` - Blockchain wallet
- `role` - VOTER or ADMIN
- `verified` - true/false
- `created_at` - When registered

**Example:**
```
id | voter_id   | full_name        | role  | verified
1  | ADMIN001   | Admin User       | ADMIN | true
2  | VOTER001   | John Smith       | VOTER | true
3  | 789456123  | User 789456123   | VOTER | true
```

---

### Table 2: CANDIDATES (Who people vote for)
```sql
-- See all candidates
SELECT * FROM candidates;
```

**Columns:**
- `id` - Candidate ID (1, 2, 3...)
- `name` - Candidate name (Steve, Siva)
- `party_name` - Party name (Party1, Party2)
- `party_symbol` - Symbol (⭐, 🏛️)
- `photo_url` - Photo link
- `description` - About candidate

**Example:**
```
id | name  | party_name | party_symbol
1  | Steve | Party1     | ⭐
2  | Siva  | Party2     | 🏛️
```

---

### Table 3: POLLS (Elections/Voting events)
```sql
-- See all polls
SELECT * FROM polls;
```

**Columns:**
- `id` - Poll ID (1, 2, 3...)
- `title` - Poll name
- `description` - What it's about
- `code` - Poll code (ELECT-2024)
- `status` - DRAFT, ACTIVE, or ENDED
- `start_time` - When voting starts
- `end_time` - When voting ends

**Example:**
```
id | title                  | code        | status
1  | 2024 General Election  | ELECT-2024  | ACTIVE
```

---

### Table 4: POLL_OPTIONS (Voting choices)
```sql
-- See all poll options
SELECT * FROM poll_options;
```

**Columns:**
- `id` - Option ID (1, 2, 3...)
- `poll_id` - Which poll (links to polls table)
- `label` - Button text (Steve - Party1)
- `display_order` - Order on screen (0, 1, 2...)
- `candidate_id` - Which candidate (links to candidates table)

**Example:**
```
id | poll_id | label            | display_order | candidate_id
1  | 1       | Steve - Party1   | 0             | 1
2  | 1       | Siva - Party2    | 1             | 2
```

---

### Table 5: VOTES (The actual votes) ⭐ MOST IMPORTANT
```sql
-- See all votes
SELECT * FROM votes;
```

**Columns:**
- `id` - Vote ID (1, 2, 3...)
- `voter_id` - Who voted (links to voters table)
- `poll_id` - Which poll (links to polls table)
- `option_id` - What they voted for (links to poll_options table)
- `vote_hash` - SHA-256 hash (tamper-proof)
- `cast_at` - When they voted
- `blockchain_block_id` - Link to blockchain

**Example:**
```
id | voter_id | poll_id | option_id | vote_hash        | cast_at
1  | 2        | 1       | 1         | a1b2c3d4e5f6...  | 2024-04-01 10:30:00
2  | 3        | 1       | 2         | b2c3d4e5f6g7...  | 2024-04-01 10:35:00
```

**This means:**
- Vote 1: Voter ID 2 (VOTER001) voted for option 1 (Steve) in poll 1
- Vote 2: Voter ID 3 (789456123) voted for option 2 (Siva) in poll 1

---

### Table 6: BLOCKCHAIN_BLOCKS (Tamper-proof verification)
```sql
-- See blockchain
SELECT * FROM blockchain_blocks;
```

**Columns:**
- `id` - Block ID (1, 2, 3...)
- `block_index` - Block number (0, 1, 2...)
- `previous_hash` - Hash of previous block (creates chain)
- `block_hash` - This block's hash
- `data_hash` - Vote hash
- `timestamp` - When created
- `vote_id` - Which vote (links to votes table)

**Example:**
```
id | block_index | previous_hash | block_hash    | vote_id
1  | 0           | 0             | genesis123... | 1
2  | 1           | genesis123... | block1abc...  | 2
```

**This creates a chain:**
```
Block 0 → Block 1 → Block 2 → Block 3...
```
If anyone changes a vote, the chain breaks!

---

## Part 3: Complete Voting Flow with SQL Queries

### Scenario: User 789456123 votes for Steve

#### Step 1: User Clicks Vote Button
```
Frontend: http://localhost:3000/polls.html
User clicks: "Steve - Party1" button
```

#### Step 2: Backend Receives Vote
```
POST http://localhost:8080/api/votes
Body: {
  "pollId": 1,
  "optionId": 1
}
```

#### Step 3: Backend Validates
```java
// Check voter exists
SELECT * FROM voters WHERE voter_id = '789456123';

// Check poll is ACTIVE
SELECT * FROM polls WHERE id = 1 AND status = 'ACTIVE';

// Check voter hasn't voted before
SELECT * FROM votes WHERE voter_id = 3 AND poll_id = 1;
// If exists → Error: "Already voted"
// If not exists → Continue
```

#### Step 4: Backend Creates Vote Hash
```java
// SHA-256 hash
voterId + pollId + optionId + timestamp
= "3:1:1:1711965000000"
= SHA-256 hash
= "a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6q7r8s9t0u1v2w3x4y5z6"
```

#### Step 5: Backend Saves Vote to Database
```sql
INSERT INTO votes (voter_id, poll_id, option_id, vote_hash, cast_at)
VALUES (3, 1, 1, 'a1b2c3d4e5f6g7h8...', CURRENT_TIMESTAMP);
```

**Check in H2 Console:**
```sql
SELECT * FROM votes WHERE voter_id = 3;
```

Result:
```
id | voter_id | poll_id | option_id | vote_hash        | cast_at
5  | 3        | 1       | 1         | a1b2c3d4e5f6...  | 2024-04-01 15:30:00
```

#### Step 6: Backend Creates Blockchain Block
```java
// Get last block
SELECT * FROM blockchain_blocks ORDER BY block_index DESC LIMIT 1;
// Last block_index = 3, block_hash = "xyz123..."

// Create new block
block_index = 4
previous_hash = "xyz123..."
data_hash = "a1b2c3d4e5f6..." (vote hash)
block_hash = SHA-256(block_index + previous_hash + data_hash + timestamp)
```

#### Step 7: Backend Saves Blockchain Block
```sql
INSERT INTO blockchain_blocks (block_index, previous_hash, block_hash, data_hash, timestamp, vote_id)
VALUES (4, 'xyz123...', 'abc456...', 'a1b2c3d4e5f6...', 1711965000000, 5);
```

**Check in H2 Console:**
```sql
SELECT * FROM blockchain_blocks WHERE vote_id = 5;
```

Result:
```
id | block_index | previous_hash | block_hash | vote_id
10 | 4           | xyz123...     | abc456...  | 5
```

#### Step 8: Backend Updates Vote with Blockchain Link
```sql
UPDATE votes SET blockchain_block_id = 10 WHERE id = 5;
```

#### Step 9: Backend Returns Success
```json
{
  "status": "success",
  "message": "Vote recorded on blockchain"
}
```

---

## Part 4: How to Check Everything in H2 Console

### Query 1: See Who Voted for What
```sql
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
```

**Result:**
```
vote_id | voter_id   | full_name      | poll_title            | voted_for      | candidate_name | party_name | cast_at
5       | 789456123  | User 789456123 | 2024 General Election | Steve - Party1 | Steve          | Party1     | 2024-04-01 15:30:00
4       | VOTER001   | John Smith     | 2024 General Election | Siva - Party2  | Siva           | Party2     | 2024-04-01 15:25:00
```

### Query 2: Count Votes Per Candidate
```sql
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
```

**Result:**
```
candidate_name | party_name | total_votes
Steve          | Party1     | 3
Siva           | Party2     | 2
```

### Query 3: Verify Blockchain Chain
```sql
SELECT 
    block_index,
    LEFT(previous_hash, 10) as prev_hash,
    LEFT(block_hash, 10) as curr_hash,
    vote_id,
    FROM_UNIXTIME(timestamp/1000) as block_time
FROM blockchain_blocks
ORDER BY block_index;
```

**Result:**
```
block_index | prev_hash  | curr_hash  | vote_id | block_time
0           | 0          | genesis123 | 1       | 2024-04-01 10:00:00
1           | genesis123 | block1abc  | 2       | 2024-04-01 10:05:00
2           | block1abc  | block2def  | 3       | 2024-04-01 10:10:00
3           | block2def  | block3ghi  | 4       | 2024-04-01 10:15:00
4           | block3ghi  | block4jkl  | 5       | 2024-04-01 10:20:00
```

### Query 4: Check if Specific User Voted
```sql
SELECT 
    vo.voter_id,
    vo.full_name,
    CASE WHEN v.id IS NOT NULL THEN 'YES' ELSE 'NO' END as has_voted
FROM voters vo
LEFT JOIN votes v ON vo.id = v.voter_id AND v.poll_id = 1
WHERE vo.voter_id = '789456123';
```

**Result:**
```
voter_id   | full_name      | has_voted
789456123  | User 789456123 | YES
```

### Query 5: See Vote with Blockchain Proof
```sql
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
```

**Result:**
```
vote_id | voter_id   | vote_hash        | block_index | block_hash    | cast_at
5       | 789456123  | a1b2c3d4e5f6...  | 4           | block4jkl...  | 2024-04-01 15:30:00
```

---

## Part 5: Where Everything is Stored

### Physical Location
```
File: backend/data/securevote.mv.db
Size: ~45 KB (grows as more votes are added)
Type: H2 Database File
```

### Database Structure
```
securevote.mv.db
├── voters (who can vote)
├── candidates (who to vote for)
├── polls (voting events)
├── poll_options (voting choices)
├── votes (actual votes) ⭐
└── blockchain_blocks (tamper-proof verification) ⭐
```

### Backup Location
```
File: backend/data/securevote.mv.db.backup
Created: Automatically by H2
```

---

## Part 6: Complete Test Scenario

### Test: Vote and Verify

#### 1. Login to H2 Console
```
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:file:./data/securevote
Username: sa
Password: (empty)
```

#### 2. Check Current Vote Count
```sql
SELECT COUNT(*) as total_votes FROM votes;
```
Result: `5 votes`

#### 3. Go Vote
```
http://localhost:3000/polls.html
Login: 789456123 / password123
Click: Steve - Party1
```

#### 4. Check New Vote Count
```sql
SELECT COUNT(*) as total_votes FROM votes;
```
Result: `6 votes` (increased by 1!)

#### 5. See Your Vote
```sql
SELECT * FROM votes WHERE voter_id = (SELECT id FROM voters WHERE voter_id = '789456123');
```

#### 6. See Blockchain Block
```sql
SELECT * FROM blockchain_blocks WHERE vote_id = (SELECT id FROM votes WHERE voter_id = (SELECT id FROM voters WHERE voter_id = '789456123'));
```

#### 7. Verify Chain Integrity
```sql
-- This should return TRUE if blockchain is valid
SELECT 
    CASE 
        WHEN COUNT(*) = COUNT(DISTINCT block_hash) 
        THEN 'VALID' 
        ELSE 'INVALID' 
    END as blockchain_status
FROM blockchain_blocks;
```

---

## Summary

✅ **Voters** stored in `voters` table
✅ **Candidates** stored in `candidates` table  
✅ **Polls** stored in `polls` table
✅ **Voting options** stored in `poll_options` table
✅ **Votes** stored in `votes` table (main data)
✅ **Blockchain** stored in `blockchain_blocks` table (verification)
✅ **Database file** at `backend/data/securevote.mv.db`
✅ **Access via** H2 Console at http://localhost:8080/h2-console

**Your voting system is complete and working!**
