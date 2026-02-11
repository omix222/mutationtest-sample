package com.example.mutation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 銀行口座（状態変更の副作用 + 例外処理 + 履歴管理）。
 *
 * ミューテーションテストで学べるポイント:
 * - void呼出削除変異: history.add() の削除
 * - インクリメント変異: balance += → balance -=
 * - 算術変異（複合代入 +=, -=）: 残高の増減
 * - 例外処理変異: throw 文の削除
 */
public class BankAccount {

    private double balance;
    private final double dailyWithdrawalLimit;
    private double todayWithdrawn;
    private final List<Transaction> history = new ArrayList<>();

    public BankAccount(double initialBalance, double dailyWithdrawalLimit) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("初期残高は0以上である必要があります");
        }
        if (dailyWithdrawalLimit <= 0) {
            throw new IllegalArgumentException("日次出金限度額は0より大きい必要があります");
        }
        this.balance = initialBalance;
        this.dailyWithdrawalLimit = dailyWithdrawalLimit;
        this.todayWithdrawn = 0;
    }

    /**
     * 入金する。
     * balance += amount; history.add(...)
     * void呼出削除変異で history.add が削除されるケースを検出するために、
     * テストでは履歴の記録も検証する必要がある。
     */
    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("入金額は0より大きい必要があります");
        }
        balance += amount;
        history.add(new Transaction(TransactionType.DEPOSIT, amount, balance));
    }

    /**
     * 出金する。
     * 複数制約: amount > 0 && amount <= balance && (todayWithdrawn + amount) <= dailyWithdrawalLimit
     */
    public WithdrawalResult withdraw(double amount) {
        if (amount <= 0) {
            return new WithdrawalResult(false, "出金額は0より大きい必要があります");
        }

        if (amount > balance) {
            return new WithdrawalResult(false, "残高不足です");
        }

        if (todayWithdrawn + amount > dailyWithdrawalLimit) {
            return new WithdrawalResult(false, "日次出金限度額を超過します");
        }

        balance -= amount;
        todayWithdrawn += amount;
        history.add(new Transaction(TransactionType.WITHDRAWAL, amount, balance));

        return new WithdrawalResult(true, "出金が完了しました");
    }

    /**
     * 送金する（自分から引いて相手に足す）。
     */
    public TransferResult transfer(BankAccount target, double amount) {
        if (target == null) {
            return new TransferResult(false, "送金先が指定されていません");
        }

        if (target == this) {
            return new TransferResult(false, "自分自身への送金はできません");
        }

        WithdrawalResult withdrawalResult = withdraw(amount);
        if (!withdrawalResult.success()) {
            return new TransferResult(false, withdrawalResult.message());
        }

        target.deposit(amount);

        return new TransferResult(true, "送金が完了しました");
    }

    /**
     * 利息を計算する（残高 × 年利率 × 日数 / 365）。
     */
    public double calculateInterest(double annualRate, int days) {
        if (annualRate < 0) {
            throw new IllegalArgumentException("年利率は0以上である必要があります");
        }
        if (days < 0) {
            throw new IllegalArgumentException("日数は0以上である必要があります");
        }
        return balance * annualRate * days / 365.0;
    }

    public double getBalance() {
        return balance;
    }

    public double getTodayWithdrawn() {
        return todayWithdrawn;
    }

    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * 日次出金額をリセットする（日付が変わった想定）。
     */
    public void resetDailyWithdrawn() {
        todayWithdrawn = 0;
    }

    public enum TransactionType {
        DEPOSIT, WITHDRAWAL
    }

    public record Transaction(TransactionType type, double amount, double balanceAfter) {
    }

    public record WithdrawalResult(boolean success, String message) {
    }

    public record TransferResult(boolean success, String message) {
    }
}
