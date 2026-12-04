/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.main;

import java.time.LocalDate;
import java.util.Map;

/**
 *
 * @author Sinakho
 */
public class Main {

    public static void main(String[] args) {
        // --- MODULE 1: Long-Term Equity Concentration Guardrail ---
        double totalPortfolioZar = 79292.00;
        double proposedSingleStockBuy = 20000.00;

        StockThesis pepkor = new StockThesis(
                "PPH.JO",
                "new store rollouts and fintech/flash services",
                "higher headline earnings per share over 3 years",
                "headline earnings per share fall in two consecutive results",
                LocalDate.of(2027, 5, 31)
        );

        pepkor.printSummary();

        //Verify whether R20,000 fits within the 5% single-stock cap (R3,964.60 max)
        if (pepkor.passesPositionCap(proposedSingleStockBuy, totalPortfolioZar)) {
            System.out.println("STATUS: Approved to buy.");
        } else {
            System.out.printf("BLOCKED: R%.2f exceeds your 5%% single-stock cap (Max allowed: R%.2f)%n",
                    proposedSingleStockBuy, totalPortfolioZar * 0.05);
        }

        // --- MODULE 2: Active Trading Risk & Circuit-Breaker Guardrail ---
        System.out.println("\n=== MODULE 2: Active Trading Guardrail ===");
        TradingRiskGuardrail cfdGuard = new TradingRiskGuardrail(5000.00); // $5,000 equity -> $25 max risk

        cfdGuard.validateTrade(50.00);          //Blocked: exceeds $25 (0.5% cap)
        cfdGuard.validateTrade(25.00);          //Approved: exact 0.5% risk
        cfdGuard.recordTradeOutcome(-25.00);    //Loss 1 recorded ($4,975 equity remaining)

        cfdGuard.validateTrade(24.00);          //Approved: within 0.5% of $4,975 ($24.88 max)
        cfdGuard.recordTradeOutcome(-24.00);    //Loss 2 recorded -> Triggers daily lockout

        cfdGuard.validateTrade(10.00);          //Blocked: account locked until next trading session

        // --- MODULE 3: ETF Holdings Overlap Analyser ---
        System.out.println("\n=== MODULE 3: ETF OVERLAP ANALYSER ===");
        Map<String, Double> satrixSp500Holdings = Map.of(
                "AAPL", 7.10,
                "MSFT", 6.80,
                "NVDA", 6.50,
                "AMZN", 3.80,
                "BRK.B", 1.70
        );

        Map<String, Double> satrixNasdaqHoldings = Map.of(
                "AAPL", 8.90,
                "MSFT", 8.40,
                "NVDA", 8.10,
                "AMZN", 5.20,
                "META", 4.90
        );

        ETFOverlapAnalyser sp500 = new ETFOverlapAnalyser("STX500.JO", satrixSp500Holdings);
        ETFOverlapAnalyser nasdaq = new ETFOverlapAnalyser("STXNDQ.JO", satrixNasdaqHoldings);

        sp500.printOverlapReport(nasdaq);

        // --- MODULE 4: Persistent SQLite Trade & Thesis Journal ---
        System.out.println("\n=== Module 4: SQLite PERSISTENCE ===");
        GuardrailDatabase db = new GuardrailDatabase();

        db.saveThesis(
                "PPH.JO",
                "new store rollouts and fintech/flash services",
                "higher headline earnings per share over 3 years",
                "headline earnings per share fall in two consecutive results",
                "2027-05-31"
        );

        db.logTradeOutcome(-25.00, 4975.00, false);
        db.logTradeOutcome(-24.00, 4951.00, true);
        db.printTradeHistory();
    }
}
