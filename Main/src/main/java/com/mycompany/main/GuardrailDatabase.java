/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.main;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Manages SQLite persistence via JDBC for validated stock theses and active
 * trading journal entries so risk records survive across sessions.
 *
 * @author Sinakho
 */
public class GuardrailDatabase {

    private static final String DB_URL = "jdbc:sqlite:guardrail.db";

    //Initialises the database file and ceates required tables if they do not exist.
    public GuardrailDatabase() {
        String createThesesTable = """
                CREATE TABLE IF NOT EXISTS stock_theses (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,               
                    ticker TEXT NOT NULL,               
                    the_change TEXT NOT NULL,               
                    money_impact TEXT NOT NULL,               
                    kill_switch TEXT NOT NULL,               
                    review_date TEXT NOT NULL,               
                    created_at TEXT NOT NULL               
                );
                """;

        String createTradesTable = """
                CREATE TABLE IF NOT EXISTS trade_journal (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,               
                    recorded_at TEXT NOT NULL,               
                    pnl_amount REAL NOT NULL,               
                    resulting_equity REAL NOT NULL,               
                    locked_out INTEGER NOT NULL
                );
                """;

        try (Connection conn = DriverManager.getConnection(DB_URL); Statement stmt = conn.createStatement()) {
            stmt.execute(createThesesTable);
            stmt.execute(createTradesTable);
        } catch (SQLException e) {
            System.err.println("DATABASE ERROR (Init): " + e.getMessage());
        }
    }

    //Persists a validated investment thesis to the SQLite database.
    public void saveThesis(String ticker, String theChange, String moneyImpact,
            String killSwitch, String reviewDate) {
        String sql = """
                INSERT INTO stock_theses (ticker, the_change, money_impact, kill_switch, review_date, created_at)
                VALUES (?, ?, ?, ?, ?, ?);
                     """;

        try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ticker.toUpperCase());
            pstmt.setString(2, theChange);
            pstmt.setString(3, moneyImpact);
            pstmt.setString(4, killSwitch);
            pstmt.setString(5, reviewDate);
            pstmt.setString(6, LocalDateTime.now().toString());
            pstmt.executeUpdate();
            System.out.println("DB SAVED: Thesis for " + ticker.toUpperCase() + " persisted to guardrail.db.");
        } catch (SQLException e) {
            System.err.println("DATABASE ERROR (Save Thesis): " + e.getMessage());
        }
    }

    //Logs a closed trade outcome and current lockout status to the trade journal table.
    public void logTradeOutcome(double pnlAmount, double resultingEquity, boolean lockedOut) {
        String sql = """
                INSERT INTO trade_journal (recorded_at, pnl_amount, resulting_equity, locked_out)
                VALUES (?, ?, ?, ?);
                     """;

        try (Connection conn = DriverManager.getConnection(DB_URL); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, LocalDateTime.now().toString());
            pstmt.setDouble(2, pnlAmount);
            pstmt.setDouble(3, resultingEquity);
            pstmt.setInt(4, lockedOut ? 1 : 0);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("DATABASE ERROR (Log Trade): " + e.getMessage());
        }
    }

    //Queries and prints all recorded trades from the persistent journal.
    public void printTradeHistory() {
        String sql = "SELECT id, recorded_at, pnl_amount, resulting_equity, locked_out FROM trade_journal;";

        System.out.println("=== PERSISTENT TRADE JOURNAL (SQLite) ===");
        try (Connection conn = DriverManager.getConnection(DB_URL); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String timestamp = rs.getString("recorded_at");
                double pnl = rs.getDouble("pnl_amount");
                double equity = rs.getDouble("resulting_equity");
                boolean locked = rs.getInt("locked_out") == 1;

                System.out.printf("#%d [%s] PnL: $%.2f | Equity: $%.2f | Lockout Triggered: %s%n",
                        id, timestamp, pnl, equity, locked ? "YES" : "NO");
            }
        } catch (SQLException e) {
            System.err.println("DATABASE ERROR (Read History): " + e.getMessage());
        }
    }

    //Prints all the theses
    public void printSavedTheses() {
        String sql = "SELECT id, ticker, the_change, money_impact, kill_switch, review_date FROM stock_theses;";

        System.out.println("=== SAVED INVESTMENT THESES (SQLite) ===");

        try (Connection conn = DriverManager.getConnection(DB_URL); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String ticker = rs.getString("ticker");
                String the_change = rs.getString("the_change");
                String money_impact = rs.getString("money_impact");
                String kill_switch = rs.getString("kill_switch");
                String review_date = rs.getString("review_date");

                System.out.printf("#%d Ticker: %s | Change: %s | Money: %s | KillSwitch Triggered: %s | Review Date: %s%n",
                        id, ticker, the_change, money_impact, kill_switch, review_date);
            }
        } catch (SQLException e) {
            System.err.println("DATABASE ERROR (Read History): " + e.getMessage());
        }
    }

}
