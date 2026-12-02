/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.main;

import java.time.LocalDate;

/**
 *
 * @author Sinakho
 */
public class StockThesis {

    private final String ticker;
    private final String theChange;
    private final String moneyImpact;
    private final String killSwitch;
    private final LocalDate reviewDate;

    public StockThesis(String ticker, String theChange, String moneyImpact, String killSwitch, LocalDate reviewDate) {
        if (ticker == null || ticker.isBlank()
                || theChange == null || theChange.isBlank()
                || moneyImpact == null || moneyImpact.isBlank()
                || killSwitch == null || killSwitch.isBlank()) {
            throw new IllegalArgumentException(
                    "BLOCKED: Every single-stock position requires a Ticker, Change, Money Impact, and Kill Switch."
            );
        }
        this.ticker = ticker;
        this.theChange = theChange;
        this.moneyImpact = moneyImpact;
        this.killSwitch = killSwitch;
        this.reviewDate = reviewDate;
    }

    public boolean passesPositionCap(double proposedAmountZar, double totalPortfolioZar) {
        if (totalPortfolioZar <= 0) {
            return false;
        }
        double weightPercent = (proposedAmountZar / totalPortfolioZar) * 100.0;
        return weightPercent <= 5.0;
    }

    public void printSummary() {
        System.out.println("=== THESIS VAULT: " + ticker + " ===");
        System.out.println("Thesis: Buying because " + theChange + " will drive " + moneyImpact + ".");
        System.out.println("Kill Switch: Exit if " + killSwitch + " (Review Date: " + reviewDate + ")");
    }

}
