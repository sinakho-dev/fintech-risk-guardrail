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
        
        if (pepkor.passesPositionCap(proposedSingleStockBuy, totalPortfolioZar)){
            System.out.println("STATUS: Approved to buy.");
        } else {
            System.out.printf("BLOCKED: R%.2f exceeds your 5%% single-stock cap (Max allowed: R%.2f)%n",
                    proposedSingleStockBuy, totalPortfolioZar * 0.05);
        }
    }
}
