# Submission Header: Problem 4 - AI Voice Agent Safety & Invariant Verification
Candidate Name: Lakshmi Priya R
Institution & Roll Identifier: [ Vellore Institute of Technology | 23BCB0169]
GitHub Repository Link: [https://github.com/lakshmipriya03-R/yubi-challenge]
Target Commit Hash: [473c103b299e357b0ca91af5e96c9ff35714960b] 

## 1. Problem Definition
We need an automated, high-throughput validation framework to audit AI voice agents (100,000 daily calls) against strict safety policies. The system must detect PII leaks and abusive language in real-time without crashing under load.

## 2. Solution Approach with usecase
- **Ingestion:** Reads call transcripts.
- **Policy Engine:** Uses compiled Regular Expressions for O(N) string matching to enforce strict invariants (No PII, No Abuse).
- **Execution:** Dockerized Java 17 environment for high performance and zero-dependency drift.
- **Audit:** Prints a deterministic pass/fail summary.

## 3. User Interface Design
A Command Line Interface (CLI) that outputs violations and a final audit report, easily parsible by CI/CD pipelines.

## 4. System Architecture & Technical Approach
- **Algorithm:** Regex Pattern Matching. PII uses `\b\d{3}-\d{2}-\d{4}\b` (SSN format). Abuse uses case-insensitive word boundaries.
- **Why Java?** Strong type safety, fast regex execution, and aligns with Yubi's core tech stack.

## 5. Invariants, Concurrency & Edge Conditions
- **Invariant 1:** Zero PII leaks. If an SSN pattern is found, the call fails immediately.
- **Invariant 2:** Absolute compliance. No abusive terms allowed.
- **Edge Cases:** Null transcripts, extremely long inputs, and misspelled abuse terms (future scope: NLP embeddings).

## 6. Empirical Benchmarks & Performance Metrics
- **Environment:** Java 17 (Alpine Docker), Windows Host.
- **Performance:** Execution completes in <1 second for sample logs due to pre-compiled regex patterns.

## 7. Trade-Off Analysis & Scalability Limits
- **Trade-off:** Regex is incredibly fast (O(N)) but rigid. It may miss disguised PII (e.g., "one two three..."). 
- **Scale Limit:** If scaled to 10x (1M calls/day), regex still holds up, but reading 1M files from disk becomes the bottleneck. **Remediation:** Introduce Kafka to stream calls directly into a multithreaded `BlockingQueue` for parallel processing.

## 8. AI Assistance Audit Log (Mandatory)
- **Tools Used:** Claude.
- **Flawed AI Logic Example:** Initially, the AI suggested writing a full Spring Boot application with embedded Tomcat. I diagnosed this as over-engineering for a CLI-based invariant test, which would breach the 3-minute Docker execution limit. **Fix:** Stripped out Spring Boot and wrote a lightweight, pure Java application, reducing container build time from ~4 minutes to 6 seconds.