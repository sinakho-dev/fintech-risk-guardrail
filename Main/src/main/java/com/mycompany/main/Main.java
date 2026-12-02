/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.main;

import java.time.LocalDate;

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
        if (pepkor.passesPositionCap(proposedSingleStockBuy, totalPortfolioZar)){
            System.out.println("STATUS: Approved to buy.");
        } else {
            System.out.printf("BLOCKED: R%.2f exceeds your 5%% single-stock cap (Max allowed: R%.2f)%n",
                    proposedSingleStockBuy, totalPortfolioZar * 0.05);
        }
        
        // --- MODULE 2: Active Trading Risk & Circuit-Breaker Guardrail Guardrail ---
        System.out.println("\n=== MODULE 2: Active Trading Guardrail ===");
        TradingRiskGuardrail cfdGuard = new TradingRiskGuardrail(5000.00); // $5,000 equity -> $25 max risk
        
        cfdGuard.validateTrade(50.00);          //Blocked: exceeds $25 (0.5% cap)
        cfdGuard.validateTrade(25.00);          //Approved: exact 0.5% risk
        cfdGuard.recordTradeOutcome(-25.00);    //Loss 1 recorded ($4,975 equity remaining)
        
        cfdGuard.validateTrade(24.00);          //Approved: within 0.5% of $4,975 ($24.88 max)
        cfdGuard.recordTradeOutcome(-24.00);    //Loss 2 recorded -> Triggers daily lockout
        
        cfdGuard.validateTrade(10.00);          //Blocked: account locked until next trading session
    }
}
