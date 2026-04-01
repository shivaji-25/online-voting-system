# FIX VOTING NOW - SIMPLE STEPS

## The Problem
Your polls page shows "NO BALLOT REGISTERED" because the `poll_options` table is empty.

## The Solution
Run the complete setup SQL to add poll options.

---

## STEP-BY-STEP INSTRUCTIONS

### Step 1: Open H2 Console
1. Open your browser
2. Go to: http://localhost:8080/h2-console
3. You should see the H2 login page

### Step 2: Login to H2
Fill in these details:
- **JDBC URL**: `jdbc:h2:file:./data/securevote`
- **User Name**: `sa`
- **Password**: (leave empty)
- Click **Connect**

### Step 3: Run the SQL
1. Open the file: `sql-queries/00-COMPLETE-SETUP-ALL.sql`
2. Copy ALL the content (Ctrl+A, Ctrl+C)
3. Paste into the H2 Console SQL box
4. Click **Run** button

### Step 4: Verify It Worked
You should see output like:
```
Candidates: 1 Steve
Candidates: 2 Siva
Polls: 1 2024 General Election
Poll Options: 2 rows
```

### Step 5: Test Voting
1. Go to: http://localhost:3000/polls.html
2. Login with:
   - Voter ID: `789456123`
   - Password: `password123`
3. You should now see TWO voting buttons:
   - Steve - Party1
   - Siva - Party2
4. Click one to vote!

---

## What This SQL Does

1. Deletes all old data (votes, polls, candidates)
2. Adds 2 candidates: Steve and Siva
3. Adds 2 voters: VOTER001 and 789456123
4. Creates 1 poll: "2024 General Election"
5. **Adds 2 poll options** (this is what was missing!)
6. Shows verification queries

---

## If You Still See "NO BALLOT REGISTERED"

1. After running the SQL, **refresh** the polls page (F5)
2. Make sure you're logged in
3. Check H2 Console with this query:
   ```sql
   SELECT * FROM poll_options;
   ```
   You should see 2 rows

---

## Quick Test Query

Run this in H2 Console to check if poll options exist:
```sql
SELECT po.id, po.label, c.name as candidate_name, p.title as poll_title
FROM poll_options po
JOIN candidates c ON po.candidate_id = c.id
JOIN polls p ON po.poll_id = p.id;
```

Expected result:
```
id | label          | candidate_name | poll_title
1  | Steve - Party1 | Steve          | 2024 General Election
2  | Siva - Party2  | Siva           | 2024 General Election
```

---

## Summary

The issue is simple: poll_options table is empty. Running the SQL file will fix it in 30 seconds.

**DO THIS NOW:**
1. Open H2 Console: http://localhost:8080/h2-console
2. Login (sa, no password)
3. Copy/paste `sql-queries/00-COMPLETE-SETUP-ALL.sql`
4. Click Run
5. Refresh polls page
6. Vote!
