# 🗳️ Voting System — Java Console Application

A fully-featured console-based voting system built in Java, demonstrating core data structures, OOP principles, and file handling.

## 🧠 Concepts Demonstrated

| Concept | Where Used |
|---|---|
| `HashMap<String, Candidate>` | Stores candidates keyed by their unique ID |
| `HashSet<String>` | Tracks voter IDs to prevent duplicate voting |
| OOP (Class Design) | `Candidate`, `VotingSystem`, `VotingException` |
| Exception Handling | Custom `VotingException`, try-catch throughout |
| File I/O | `BufferedWriter` saves results to `election_results.txt` |
| Java Streams | Sorting candidates by vote count |
| `Comparable<T>` | `Candidate` implements descending sort by votes |

## 📁 Project Structure

```
VotingSystem/
├── src/
│   └── voting/
│       ├── Candidate.java         # Data model (OOP)
│       ├── VotingSystem.java      # Core logic (HashMap, HashSet, File I/O)
│       ├── VotingException.java   # Custom exception
│       ├── Main.java              # Console UI entry point
│       └── VotingSystemTest.java  # Unit tests (no JUnit needed)
└── README.md
```

## ✨ Features

- ✅ Add / Remove candidates
- ✅ Cast vote with **duplicate prevention** (HashSet)
- ✅ Display live ranked results
- ✅ Announce winner or detect tie
- ✅ Save results to `election_results.txt`
- ✅ Close election to lock further changes
- ✅ Custom exception handling at every layer
- ✅ Unit tests covering all edge cases

## 🚀 How to Run

### Compile
```bash
cd VotingSystem/src
javac voting/*.java
```

### Run the Application
```bash
java voting.Main
```

### Run Tests
```bash
java voting.VotingSystemTest
```

## 💡 Sample Session

```
  1. Add Candidate  →  ID: C001, Name: Alice Johnson, Party: Independent
  2. Add Candidate  →  ID: C002, Name: Bob Smith,    Party: National Party
  3. Cast Vote      →  Voter: V001, Candidate: C001
  4. Cast Vote      →  Voter: V002, Candidate: C001
  5. Cast Vote      →  Voter: V003, Candidate: C002
  6. Display Results
  7. Save to File
```

## 📄 Output File (`election_results.txt`)

```
╔══════════════════════════════════════════════════╗
║    ELECTION RESULTS — 2024-01-15 14:30:00        ║
╚══════════════════════════════════════════════════╝
Total Votes Cast : 3
Total Candidates : 2

ID     | Name                 | Party              | Votes
────────────────────────────────────────────────────────────
C001   | Alice Johnson        | Independent        | 2 vote(s)
C002   | Bob Smith            | National Party     | 1 vote(s)

🏆 WINNER: Alice Johnson (Independent) with 2 vote(s).
```

## 🔑 Key Design Decisions

1. **`HashMap` over `ArrayList`** — O(1) lookup by candidate ID instead of O(n) search
2. **`HashSet` for voters** — O(1) duplicate-vote detection
3. **Custom Exception** — Separates voting-domain errors from generic exceptions
4. **`Comparable<Candidate>`** — Clean stream-based sorting without lambda clutter
5. **Immutable candidate ID** — Prevents accidental key corruption in the map

---
*Built as part of a college project submission — Java, Data Structures, OOP*
