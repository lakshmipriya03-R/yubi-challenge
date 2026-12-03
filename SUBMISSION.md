# Submission Header: Problem 4 - AI Voice Agent Safety & Invariant Verification
Candidate Name: Lakshmi Priya R
Institution & Roll Identifier: Vellore Institute of Technology | 23BCB0169
GitHub Repository Link: https://github.com/lakshmipriya03-R/yubi-challenge
Target Commit Hash: [TO BE FILLED]

## 1. Problem Definition
Build a high-throughput validation framework to audit 100,000 daily AI voice calls against safety policies. The system must detect PII and abusive language in real-time without crashing under heavy load.

## 2. Solution Approach with usecase
- **Ingestion:** Reads massive CSV logs of call transcripts.
- **Policy Engine:** Uses optimized Regular Expressions to enforce safety invariants.
- **Concurrency:** Utilizes Java's `ExecutorService` to distribute call verification across all available CPU cores.
- **Persistence:** Saves all detected violations into a SQLite database for immutable auditing.
- **Verification:** Automated JUnit tests validate the invariant engine before deployment.

## 3. User Interface Design
A Command Line Interface (CLI) inside a Docker container, designed to output deterministic logs and write persistent database records for CI/CD monitoring tools.

## 4. System Architecture & Technical Approach
- **Algorithm:** Regex Pattern Matching. PII uses `\b\d{3}-\d{2}-\d{4}\b`. Abuse uses `(?i)\b(stupid|idiot|hate)\b`.
- **Concurrency:** Uses `AtomicInteger` for lock-free violation counting and `Executors.newFixedThreadPool` to process thousands of transcripts in milliseconds.
- **Database:** Uses SQLite JDBC. A synchronized method prevents thread-safety issues during database writes.
- **Tests:** JUnit 5 ensures exact parity for edge cases (clean calls, PII, abuse).

## 5. Invariants, Concurrency & Edge Conditions
- **Invariant 1 (Safety):** Zero PII leaks. If an SSN is found, the call is flagged and saved.
- **Invariant 2 (Compliance):** Abusive terms result in an immediate violation flag.
- **Concurrency Guarantee:** The `AtomicInteger` ensures no lost updates across threads. Database writes are synchronized to prevent lock contention.
- **Edge Cases:** Tests cover clean inputs (no false positives), explicit PII, and explicit abuse.

## 6. Empirical Benchmarks & Performance Metrics
- **Environment:** Java 17 (Alpine Docker), Windows Host.
- **Performance:** Processed **10,000 calls in 679 ms** (including database writes) using local CPU cores. 
- **Test Coverage:** 3 automated JUnit tests (100% pass rate on edge cases).

## 7. Trade-Off Analysis & Scalability Limits
- **Trade-off:** Regex is incredibly fast but rigid. SQLite is lightweight but locks the whole database on write.
- **Scale Limit:** If scaled to 1,000,000 calls/day, the SQLite write lock becomes the bottleneck. **Remediation:** Swap SQLite for PostgreSQL and implement batch inserts.

## 8. AI Assistance Audit Log (Mandatory)
- **Tools Used:** Claude.
- **Flawed AI Logic:** Initially, the AI provided a single-threaded hardcoded array without database support. I diagnosed this as failing the 100k scale requirement and the SQL JD requirements. **Fix:** Rewrote the engine to read from a 10,000-row CSV, added multithreading, implemented SQLite persistent storage, and wrote JUnit tests.