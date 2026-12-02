\# FinTech Risk Guardrail Engine



A Java (Maven) retail investing and trading risk-management engine designed to enforce disciplined decision-making, eliminate emotional FOMO trades, and prevent portfolio over-concentration.



\## Core Guardrails Implemented

\* \*\*Mandatory 3-Part Investment Thesis (`StockThesis`):\*\* Blocks single-stock positions unless a clear catalyst (\*The Change\*), financial driver (\*Money Impact\*), and measurable invalidation trigger (\*Kill Switch\*) are defined upfront.

\* \*\*Single-Stock Concentration Cap:\*\* Enforces a strict \*\*5% maximum allocation\*\* per individual equity to protect overall portfolio capital from single-company drawdowns.



\## How to Run
1. Clone this repository:



&#x09;git clone https://github.com/sinakho-dev/fintech-risk-guardrail.git



2\. Navigate into the Maven project folder and run via Maven (or open 'Main' in Apache NetBeans):



&#x09;cd Main

&#x09;mvn compile exec:java -Dexec.mainClass="com.mycompany.main.Main"



\## Roadmap

\- \[x] \*\*Module 1:\*\* Single-stock thesis validator \& 5% concentration guardrail

\- \[x] \*\*Module 2:\*\* Active trading risk calculator (0.5% max risk per trade) \& automated 2-loss daily lockout

\- \[ ] \*\*Module 3:\*\* ETF holdings overlap analyzer

\- \[ ] \*\*Module 4:\*\* Persistent trade journal storage (SQL / JDBC) \& live market data integration

