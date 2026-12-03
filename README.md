# Yubi Engineering Campus Challenge

## Selected Problem Statement
**Problem 4: AI Voice Agent Safety & Invariant Verification**

## One-Command Execution Routine
To build and run the automated test suite end-to-end within 3 minutes, run:
`docker build -t yubi-safety-agent . ; docker run --rm yubi-safety-agent`

## Architectural Execution Flow
1. **Data Ingestion:** Loads thousands of call transcripts from `src/data/transcripts.csv`.
2. **Multithreading Engine:** Distributes the workload across all available CPU cores using Java's `ExecutorService`.
3. **Policy Engine:** Enforces strict safety boundaries (e.g., no PII leaks, no abusive language) in real-time using pre-compiled Regex.
4. **Automated Verification:** Uses JUnit 5 to test edge cases and invariants before execution.