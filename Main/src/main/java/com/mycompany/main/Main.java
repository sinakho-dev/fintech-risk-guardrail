/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.main;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Interactive CLI entry point for the FinTech Risk Guardrail Engine.
 *
 * @author Sinakho
 */
public class Main {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        GuardrailDatabase db = new GuardrailDatabase();
        TradingRiskGuardrail cfdGuard = new TradingRiskGuardrail(5000.00);
        boolean running = true;

        while (running) {
            System.out.println("\n=== FINTECH RISK GUARDRAIL ENGINE ===");
            System.out.println("1. Validate & Save New Stock Thesis");
            System.out.println("2. View Saved Theses (from SQLite)");
            System.out.println("3. Validate Active Trade Risk (0.5% Cap)");
            System.out.println("4. Record Closed Trade Outcome");
            System.out.println("5. View Persistent Trade History (from SQLite)");
            System.out.println("0. Exit");
            System.out.println("Select an option: ");
            int choice;
            try {
                choice = Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("INPUT ERROR: Please enter a valid menu number.");
                continue; //Jumps straight back to the top of the while loop
            }

            switch (choice) {
                case 1 ->
                    handleNewThesis(input, db);

                case 2 ->
                    db.printSavedTheses();

                case 3 ->
                    handleValidateTrade(input, cfdGuard);

                case 4 ->
                    handleRecordOutcome(input, cfdGuard, db);

                case 5 ->
                    db.printTradeHistory();

                case 0 -> {
                    running = false;
                    System.out.println("Guardrail session closed. Stay disciplined");
                }

                default ->
                    System.out.println("Invalid option. Try again.");
            }

        }
        input.close();
    }

    //Case 1: Collects thesis inputs, enforces 5% cap and saves to SQLite if apprved.
    private static void handleNewThesis(Scanner input, GuardrailDatabase db) {
        try {
            System.out.print("Ticker (e.g., PPH.JO): ");
            String ticker = input.nextLine();

            System.out.print("The Change (catalyst): ");
            String theChange = input.nextLine();

            System.out.print("Money impact (financial driver): ");
            String moneyImpact = input.nextLine();

            System.out.print("Kill Switch (invalidation trigger): ");
            String killSwitch = input.nextLine();

            System.out.print("Review Date (YYYY-MM-DD): ");
            String reviewDateText = input.nextLine().trim();
            LocalDate reviewDate = LocalDate.parse(reviewDateText);

            System.out.print("Total Portfolio Value (ZAR): ");
            double portfolioZar = Double.parseDouble(input.nextLine().trim());

            System.out.print("Proposed Buy Amount (ZAR): ");
            double proposedBuyZar = Double.parseDouble(input.nextLine().trim());

            //Validates that none of the 4 thesis fields are blank
            StockThesis thesis = new StockThesis(ticker, theChange, moneyImpact, killSwitch, reviewDate);
            thesis.printSummary();

            if (thesis.passesPositionCap(proposedBuyZar, portfolioZar)) {
                System.out.println("STATUS: Approved to buy.");
                db.saveThesis(ticker, theChange, moneyImpact, killSwitch, reviewDateText);
            } else {
                System.out.printf("BLOCKED: R%.2f exceeds your 5%% single-stock cap (Max allowed: R%.2f)%n",
                        proposedBuyZar, portfolioZar * 0.05);
            }
        } catch (DateTimeParseException e) {
            System.out.println("INPUT ERROR: Use YYYY-MM-DD format for the date (e.g., 2027-05-31).");
        } catch (NumberFormatException e) {
            System.out.println("INPUT ERROR: Enter valid numbers for ZAR amounts.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage()); //Catches blank thesis fields cleanly!
        }
    }

    //Case 3: Checks if a proposed stop-loss risk fits within 0.5% of account equity.
    private static void handleValidateTrade(Scanner input, TradingRiskGuardrail cfdGuard) {
        try {
            System.out.print("Proposed Risk Amount ($): ");
            double riskAmount = Double.parseDouble(input.nextLine().trim());
            cfdGuard.validateTrade(riskAmount);
        } catch (NumberFormatException e) {
            System.out.println("INPUT ERROR: Enter a valid dollar amount.");
        }
    }

    //Case 4: Records a closed trade's PnL and persists the updated state to SQLite.
    private static void handleRecordOutcome(Scanner input, TradingRiskGuardrail cfdGuard, GuardrailDatabase db) {
        try {
            System.out.print("Closed Trade PnL ($ - use negative for loss, e.g. -25.00): ");
            double pnl = Double.parseDouble(input.nextLine().trim());
            cfdGuard.recordTradeOutcome(pnl);
            db.logTradeOutcome(pnl, cfdGuard.getCurrentEquity(), cfdGuard.isLockedOut());
        } catch (NumberFormatException e) {
            System.out.println("INPUT ERROR: Enter a valid dollar amount.");
        }
    }
}
