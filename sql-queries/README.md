# SQL Queries - Run in Order

## How to Use These Files

1. Open H2 Console: http://localhost:8080/h2-console
2. Login:
   - JDBC URL: `jdbc:h2:file:./data/securevote`
   - Username: `sa`
   - Password: (leave empty)
3. Open each file below in order
4. Copy the SQL query
5. Paste into H2 Console
6. Click "Run"

---

## Step-by-Step Guide

### BEFORE VOTING - Check Setup

#### File 1: `01-view-all-voters.sql`
**What it does:** Shows all registered voters
**When to run:** Before voting to see who can vote
**Expected result:** List of voters (ADMIN001, VOTER001, 789456123, etc.)

#### File 2: `02-view-all-candidates.sql`
**What it does:** Shows all candidates
**When to run:** Before voting to see who people can vote for
**Expected result:** Steve (Party1), Siva (Party2)

#### File 3: `03-view-all-polls.sql`
**What it does:** Shows all polls/elections
**When to run:** Before voting to see active polls
**Expected result:** 2024 General Election (ELECT-2024, ACTIVE)

#### File 4: `04-view-poll-options.sql`
**What it does:** Shows voting buttons/options
**When to run:** Before voting to verify options exist
**Expected result:** Steve - Party1, Siva - Party2

---

### AFTER VOTING - Check Results

#### File 5: `05-view-all-votes.sql` ⭐ MOST IMPORTANT
**What it does:** Shows all votes cast
**When to run:** After someone votes
**Expected result:** List of all votes with voter_id, poll_id, option_id, vote_hash

**Example output:**
```
id | voter_id | poll_id | option_id | vote_hash        | cast_at
1  | 2        | 1       | 1         | a1b2c3d4e5f6...  | 2024-04-01 10:30:00
2  | 3        | 1       | 2         | b2c3d4e5f6g7...  | 2024-04-01 10:35:00
```

#### File 6: `06-view-blockchain.sql`
**What it does:** Shows blockchain blocks
**When to run:** After voting to verify blockchain
**Expected result:** Chain of blocks linked by hashes

---

### DETAILED ANALYSIS

#### File 7: `07-who-voted-for-what.sql`
**What it does:** Shows detailed voting information
**When to run:** To see who voted for which candidate
**Expected result:** Readable table with voter names and candidate names

**Example output:**
```
vote_id | voter_id   | full_name      | voted_for      | candidate_name | party_name
1       | 789456123  | User 789456123 | Steve - Party1 | Steve          | Party1
2       | VOTER001   | John Smith     | Siva - Party2  | Siva           | Party2
```

#### File 8: `08-count-votes-per-candidate.sql`
**What it does:** Counts total votes for each candidate
**When to run:** To see election results
**Expected result:** Vote count per candidate

**Example output:**
```
candidate_name | party_name | total_votes
Steve          | Party1     | 3
Siva           | Party2     | 2
```

#### File 9: `09-check-if-user-voted.sql`
**What it does:** Checks if a specific user has voted
**When to run:** To verify if someone already voted
**Expected result:** YES or NO

**Example output:**
```
voter_id   | full_name      | has_voted
789456123  | User 789456123 | YES
```

#### File 10: `10-verify-blockchain-chain.sql`
**What it does:** Shows blockchain chain structure
**When to run:** To verify blockchain integrity
**Expected result:** Chain of blocks showing links

**Example output:**
```
block_index | prev_hash  | curr_hash  | vote_id
0           | 0          | genesis123 | 1
1           | genesis123 | block1abc  | 2
2           | block1abc  | block2def  | 3
```

#### File 11: `11-view-vote-with-blockchain-proof.sql`
**What it does:** Shows a vote with its blockchain proof
**When to run:** To verify a specific vote is on blockchain
**Expected result:** Vote details with blockchain block info

**Example output:**
```
vote_id | voter_id   | vote_hash        | block_index | block_hash
1       | 789456123  | a1b2c3d4e5f6...  | 0           | genesis123...
```

#### File 12: `12-count-total-votes.sql`
**What it does:** Counts total votes in system
**When to run:** Quick check of total votes
**Expected result:** Single number

**Example output:**
```
total_votes
5
```

---

## Complete Testing Workflow

### Scenario: Test the entire voting system

**Step 1: Check Setup (Before Voting)**
```
Run files: 01, 02, 03, 04
Verify: Voters exist, candidates exist, poll is ACTIVE, options exist
```

**Step 2: Vote**
```
Go to: http://localhost:3000/polls.html
Login: 789456123 / password123
Click: Steve - Party1
```

**Step 3: Verify Vote (After Voting)**
```
Run file: 05 (view all votes)
Check: New vote appears in table
```

**Step 4: Verify Blockchain**
```
Run file: 06 (view blockchain)
Check: New block appears with vote_id
```

**Step 5: See Results**
```
Run file: 07 (who voted for what)
Check: Your vote shows with candidate name
```

**Step 6: Count Votes**
```
Run file: 08 (count votes per candidate)
Check: Vote count increased for your candidate
```

**Step 7: Verify Your Vote**
```
Run file: 09 (check if user voted)
Check: Shows "YES" for your voter ID
```

**Step 8: Verify Blockchain Proof**
```
Run file: 11 (view vote with blockchain proof)
Check: Your vote has blockchain block linked
```

---

## Quick Reference

| File | Purpose | When to Run |
|------|---------|-------------|
| 01 | View voters | Before voting |
| 02 | View candidates | Before voting |
| 03 | View polls | Before voting |
| 04 | View options | Before voting |
| 05 | View votes ⭐ | After voting |
| 06 | View blockchain | After voting |
| 07 | Who voted what | Analysis |
| 08 | Count votes | Results |
| 09 | Check user voted | Verification |
| 10 | Verify chain | Blockchain check |
| 11 | Vote + proof | Detailed verification |
| 12 | Total votes | Quick count |

---

## Common Tasks

### Task 1: "Did my vote get recorded?"
```
Run: 05-view-all-votes.sql
Look for: Your voter_id in the results
```

### Task 2: "Who is winning?"
```
Run: 08-count-votes-per-candidate.sql
Look at: total_votes column
```

### Task 3: "Is my vote on the blockchain?"
```
Run: 11-view-vote-with-blockchain-proof.sql
Check: block_hash is not null
```

### Task 4: "How many people voted?"
```
Run: 12-count-total-votes.sql
See: total_votes number
```

---

## Summary

✅ 12 SQL query files created
✅ Organized by purpose
✅ Clear instructions for each
✅ Example outputs provided
✅ Complete testing workflow included

**Start with files 01-04 before voting, then use 05-12 after voting!**
