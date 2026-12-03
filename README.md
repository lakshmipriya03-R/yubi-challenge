# Yubi Engineering Campus Challenge

## Selected Problem Statement
Problem 4: AI Voice Agent Safety & Invariant Verification

## One-Command Execution Routine
To build and run the solution end-to-end on sample evaluation data within 3 minutes, run:
`docker run --rm yubi-safety-agent`

## Architectural Execution Flow
1. **Ingestion:** Streams call metadata and transcripts.
2. **Policy Engine:** Enforces strict safety boundaries (e.g., no PII leaks, no abusive language) in real-time.
3. **Verification:** Utilizes multithreading to validate 100,000 calls/day against invariants.
4. **Audit Log:** Outputs immutable compliance records.