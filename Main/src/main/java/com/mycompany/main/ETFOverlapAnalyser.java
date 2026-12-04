/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.main;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 *
 * @author Sinakho
 */
public class ETFOverlapAnalyser {

    private static final double MAX_SAFE_OVERLAP_PERCENT = 30.0;
    private final String etfName;
    private final Map<String, Double> holdings; //Maps stock ticker -> percentage weight (e.g., "NVDA" -> 8.5)

    //Initialises an ETF profile with its ticker/name and underlying constituent weights.
    //etfName Display name or JSE/US ticker of the ETF (e.g., "STX500.JO")
    //holdings Map of underlying stock tickers to their percentage weights
    public ETFOverlapAnalyser(String etfName, Map<String, Double> holdings) {
        if (etfName == null || etfName.isBlank()) {
            throw new IllegalArgumentException("ETF name cannot be blank.");
        }
        if (holdings == null || holdings.isEmpty()) {
            throw new IllegalArgumentException("ETF holdings cannot be empty.");
        }
        this.etfName = etfName.toUpperCase();
        //Store a defensive copy so external edits cannot mutate internal state
        this.holdings = new HashMap<>(holdings);
    }

    //Calculates total percentage overlap between this ETF and another ETF.
    //Overlap is defined as the sum of the minimum shared weights across all common tickers.
    //otherETF The second ETF to compare against
    //Total overlapping weight percentage (0.0 to 100.0)
    public double calculateOverlapPercentage(ETFOverlapAnalyser otherETF) {
        //Find the intersection of tickers present in both ETFs
        Set<String> sharedTickers = new HashSet<>(this.holdings.keySet());
        sharedTickers.retainAll(otherETF.holdings.keySet());

        double totalOverlap = 0.0;
        for (String ticker : sharedTickers) {
            double weightInThis = this.holdings.get(ticker);
            double weightInOther = otherETF.holdings.get(ticker);
            //Shared exposure is bounded by the smaller weight in either fund
            totalOverlap += Math.min(weightInThis, weightInOther);
        }
        return totalOverlap;
    }

    //Prints a detailed overlap breakdown and triggers a concentration warning
    //If shared holdings exceed the 30% diversification threshold
    //otherETF The second ETF to evaluate
    public void printOverlapReport(ETFOverlapAnalyser otherETF) {
        Set<String> sharedTickers = new HashSet<>(this.holdings.keySet());
        sharedTickers.retainAll(otherETF.holdings.keySet());

        double overlapPercent = calculateOverlapPercentage(otherETF);

        System.out.println("=== ETF OVERLAP REPORT: " + this.etfName + " vs " + otherETF.etfName + " ===");
        if (sharedTickers.isEmpty()) {
            System.out.println("Shared Holdings: None (0.00% overlap).");
            return;
        }
        for (String ticker : sharedTickers) {
            double w1 = this.holdings.get(ticker);
            double w2 = otherETF.holdings.get(ticker);
            System.out.printf(" - %s: %.2f%% in %s | %.2f%% in %s (Shared: %.2f%%)%n",
                    ticker, w1, this.etfName, w2, otherETF.etfName, Math.min(w1, w2));
        }

        System.out.printf("Total Portfolio Overlap: %.2f%%%n", overlapPercent);
        if (overlapPercent > MAX_SAFE_OVERLAP_PERCENT) {
            System.out.printf("WARNING: Overlap exceeds %.1f%% limit. Buying both creates hidden mega-cap concentration.%n",
                    MAX_SAFE_OVERLAP_PERCENT);
        } else {
            System.out.println("STATUS: Acceptable diversification overlap.");
        }
    }

}
