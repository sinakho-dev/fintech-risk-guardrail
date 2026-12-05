/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.main;

/**
 *
 * @author Sinakho
 */
public class TradingRiskGuardrail {

    private static final double MAX_RISK_PERCENT = 0.005; // 0.5% maximum risk per trade
    private static final int MAX_DAILY_LOSSES = 2;        //Circuit breaker threshold
    private double accountEquity;
    private int consecutiveLossesToday;
    private boolean lockedOut;

    //Initializes the trading risk guardrail with the session's starting equity.
    //startingEquity Current account balance/equity (must be > 0)
    public TradingRiskGuardrail(double startingEquity) {
        if (startingEquity <= 0) {
            throw new IllegalArgumentException("Starting equity must be positive.");
        }
        this.accountEquity = startingEquity;
        this.consecutiveLossesToday = 0;
        this.lockedOut = false;
    }

    //Calculates the maximum monetary risk allowed on the next trade (0.5% of current equity).
    //Maximum allowable dollar/rand risk amount
    public double getMaxAllowedRiskAmount() {
        return accountEquity * MAX_RISK_PERCENT;
    }

    //Returns the current active trading account equity after recorded wins and losses.
    public double getCurrentEquity() {
        return accountEquity;
    }

    //Returns true if the daily consecutive-loss circuit breaker has locked the account.
    public boolean isLockedOut() {
        return lockedOut;
    }

    //Evaluates whether a proposed trade is permitted under daily lockout status
    //and the 0.5% per-trade risk cap.
    //proposedRiskAmount Monetary stop-loss risk on the proposed trade
    //true if the trade passes all risk checks, false if blocked
    public boolean validateTrade(double proposedRiskAmount) {
        //Check daily circuit breaker first before evaluating position size
        if (lockedOut) {
            System.out.println("LOCKED OUT: 2 consecutive losses reached today. Trading disabled until tomorrow.");
            return false;
        }

        double maxRisk = getMaxAllowedRiskAmount();
        if (proposedRiskAmount > maxRisk) {
            System.out.printf("BLOCKED: Proposed risk ($%.2f) exceeds 0.5%% limit ($%.2f).%n",
                    proposedRiskAmount, maxRisk);
            return false;
        }
        System.out.printf("APPROVED: Risk ($%.2f) is within 0.5%% cap ($%.2f).%n",
                proposedRiskAmount, maxRisk);
        return true;
    }

    //Updates account equity with realised PnL and tracks consecutive losses.
    //Triggers a full session lockout if consecutive losses reach the daily limit.
    //pnlAmount Realised profit (positive) or loss (negative) from a closed trade
    public void recordTradeOutcome(double pnlAmount) {
        accountEquity += pnlAmount;

        if (pnlAmount < 0) {
            consecutiveLossesToday++;
            System.out.printf("LOSS RECORDED: $%.2f | New Equity: $%.2f | Daily Losses: %d/%d%n",
                    pnlAmount, accountEquity, consecutiveLossesToday, MAX_DAILY_LOSSES);

            //Engage circuit breaker to prevent revenge trading after 2 straight losses
            if (consecutiveLossesToday >= MAX_DAILY_LOSSES) {
                lockedOut = true;
                System.out.println("ALERT: Daily loss limit triggered. Terminal locked for the rest of the session.");
            }
        } else {
            //A profitable trade resets the consecutive loss streak
            consecutiveLossesToday = 0;
            System.out.printf("WIN RECORD: +$%.2f | New Equity: $%.2f | Daily loss counter reset.%n",
                    pnlAmount, accountEquity);
        }
    }

    //Resets daily loss counters and unlocks the guardrail for a new trading day.
    public void startNewTradingDay() {
        consecutiveLossesToday = 0;
        lockedOut = false;
        System.out.println("NEW SESSION: Daily loss counter reset. Guardrails active.");
    }

}
