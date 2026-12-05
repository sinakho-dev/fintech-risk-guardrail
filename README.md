# FinTech Risk Guardrail Engine

A Java (Maven) retail investing and trading risk-management engine designed to enforce disciplined decision-making, eliminate emotional FOMO trades, and prevent portfolio over-concentration.

## Core Guardrails Implemented
- **Mandatory 3-Part Investment Thesis (`StockThesis`):** Blocks single-stock positions unless a clear catalyst (*The Change*), financial driver (*Money Impact*), and measurable invalidation trigger (*Kill Switch*) are defined upfront.
- **Single-Stock Concentration Cap:** Enforces a strict **5% maximum allocation** per individual equity to protect overall portfolio capital from single-company drawdowns.
- **Active Trading Risk & Circuit Breaker (`TradingRiskGuardrail`):** Caps per-trade stop-loss risk at **0.5% of account equity** and triggers an automated session lockout after 2 consecutive daily losses.
- **ETF Holdings Overlap Analyser (`ETFOverlapAnalyser`):** Compares constituent weights across ETFs using set intersections to flag hidden portfolio concentration above 30%.
- **Persistent Trade & Thesis Journal (`GuardrailDatabase`):** Stores validated theses and active trade outcomes in a local SQLite database via JDBC (`PreparedStatement`) so risk records survive across sessions.
- **Interactive CLI Control Terminal (`Main`):** Provides a menu-driven `Scanner` interface to validate new investment theses, enforce real-time trade risk caps, record PnL outcomes, and query historical records from SQLite.

## How to Run
1. Clone this repository:

    git clone https://github.com/sinakho-dev/fintech-risk-guardrail.git

2. Navigate into the Maven project folder and run via Maven (or open 'Main' in Apache NetBeans):

    cd Main
    mvn compile exec:java -Dexec.mainClass="com.mycompany.main.Main"

## Roadmap
- [x] **Module 1:** Single-stock thesis validator & 5% concentration guardrail
- [x] **Module 2:** Active trading risk calculator (0.5% max risk per trade) & automated 2-loss daily lockout
- [x] **Module 3:** ETF holdings overlap analyzer
- [x] **Module 4:** Persistent trade journal storage (SQL / JDBC)
- [x] **Phase 1 Upgrade:** Interactive CLI terminal & persistent thesis vault viewer