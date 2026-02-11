package com.example.mutation;

import com.example.mutation.BankAccount.Transaction;
import com.example.mutation.BankAccount.TransactionType;
import com.example.mutation.BankAccount.TransferResult;
import com.example.mutation.BankAccount.WithdrawalResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BankAccount のテスト。
 * 副作用（履歴記録）・制約条件・void呼出削除変異を意識。
 */
class BankAccountTest {

    private BankAccount account;

    @BeforeEach
    void setUp() {
        account = new BankAccount(1000.0, 500.0);
    }

    @Nested
    @DisplayName("コンストラクタ")
    class Constructor {

        @Test
        @DisplayName("正常な初期化")
        void validInitialization() {
            BankAccount acc = new BankAccount(100.0, 50.0);
            assertEquals(100.0, acc.getBalance());
            assertEquals(0.0, acc.getTodayWithdrawn());
            assertTrue(acc.getTransactionHistory().isEmpty());
        }

        @Test
        @DisplayName("初期残高0は正常")
        void zeroBalanceIsValid() {
            BankAccount acc = new BankAccount(0.0, 100.0);
            assertEquals(0.0, acc.getBalance());
        }

        @Test
        @DisplayName("負の初期残高は例外")
        void negativeBalanceThrows() {
            assertThrows(IllegalArgumentException.class, () -> new BankAccount(-1.0, 100.0));
        }

        @Test
        @DisplayName("出金限度額0は例外")
        void zeroLimitThrows() {
            assertThrows(IllegalArgumentException.class, () -> new BankAccount(100.0, 0.0));
        }

        @Test
        @DisplayName("負の出金限度額は例外")
        void negativeLimitThrows() {
            assertThrows(IllegalArgumentException.class, () -> new BankAccount(100.0, -1.0));
        }
    }

    @Nested
    @DisplayName("deposit - 入金")
    class Deposit {

        @Test
        @DisplayName("正常な入金")
        void successfulDeposit() {
            account.deposit(500.0);
            assertEquals(1500.0, account.getBalance());
        }

        @Test
        @DisplayName("入金額0は例外")
        void zeroAmountThrows() {
            assertThrows(IllegalArgumentException.class, () -> account.deposit(0.0));
        }

        @Test
        @DisplayName("負の入金額は例外")
        void negativeAmountThrows() {
            assertThrows(IllegalArgumentException.class, () -> account.deposit(-100.0));
        }

        @Test
        @DisplayName("入金後に履歴が記録される - void呼出削除変異対策")
        void depositRecordsHistory() {
            account.deposit(200.0);

            List<Transaction> history = account.getTransactionHistory();
            assertEquals(1, history.size());
            assertEquals(TransactionType.DEPOSIT, history.get(0).type());
            assertEquals(200.0, history.get(0).amount());
            assertEquals(1200.0, history.get(0).balanceAfter());
        }

        @Test
        @DisplayName("連続入金で履歴が蓄積される")
        void multipleDepositsAccumulateHistory() {
            account.deposit(100.0);
            account.deposit(200.0);

            assertEquals(1300.0, account.getBalance());
            assertEquals(2, account.getTransactionHistory().size());
        }
    }

    @Nested
    @DisplayName("withdraw - 出金")
    class Withdraw {

        @Test
        @DisplayName("正常な出金")
        void successfulWithdrawal() {
            WithdrawalResult result = account.withdraw(300.0);

            assertTrue(result.success());
            assertEquals(700.0, account.getBalance());
        }

        @Test
        @DisplayName("出金額0以下は失敗")
        void zeroAmountFails() {
            WithdrawalResult result = account.withdraw(0.0);
            assertFalse(result.success());
            assertEquals(1000.0, account.getBalance());
        }

        @Test
        @DisplayName("負の出金額は失敗")
        void negativeAmountFails() {
            WithdrawalResult result = account.withdraw(-100.0);
            assertFalse(result.success());
        }

        @Test
        @DisplayName("残高ちょうどの出金は成功 - 境界値")
        void exactBalanceSucceeds() {
            BankAccount acc = new BankAccount(500.0, 500.0);
            WithdrawalResult result = acc.withdraw(500.0);

            assertTrue(result.success());
            assertEquals(0.0, acc.getBalance());
        }

        @Test
        @DisplayName("残高超過の出金は失敗 - 境界値")
        void overBalanceFails() {
            BankAccount acc = new BankAccount(500.0, 1000.0);
            WithdrawalResult result = acc.withdraw(500.01);

            assertFalse(result.success());
            assertTrue(result.message().contains("残高不足"));
        }

        @Test
        @DisplayName("日次限度額ちょうどは成功 - 境界値")
        void exactDailyLimitSucceeds() {
            WithdrawalResult result = account.withdraw(500.0);
            assertTrue(result.success());
            assertEquals(500.0, account.getTodayWithdrawn());
        }

        @Test
        @DisplayName("日次限度額超過は失敗 - 境界値")
        void overDailyLimitFails() {
            WithdrawalResult result = account.withdraw(500.01);
            assertFalse(result.success());
            assertTrue(result.message().contains("日次出金限度額"));
        }

        @Test
        @DisplayName("累積で日次限度額を超過")
        void cumulativeDailyLimitExceeded() {
            account.withdraw(300.0);
            WithdrawalResult result = account.withdraw(201.0);

            assertFalse(result.success());
            assertTrue(result.message().contains("日次出金限度額"));
        }

        @Test
        @DisplayName("出金後に履歴が記録される")
        void withdrawalRecordsHistory() {
            account.withdraw(300.0);

            List<Transaction> history = account.getTransactionHistory();
            assertEquals(1, history.size());
            assertEquals(TransactionType.WITHDRAWAL, history.get(0).type());
            assertEquals(300.0, history.get(0).amount());
            assertEquals(700.0, history.get(0).balanceAfter());
        }

        @Test
        @DisplayName("出金後にtodayWithdrawnが増える")
        void todayWithdrawnIncreases() {
            account.withdraw(200.0);
            assertEquals(200.0, account.getTodayWithdrawn());

            account.withdraw(100.0);
            assertEquals(300.0, account.getTodayWithdrawn());
        }
    }

    @Nested
    @DisplayName("transfer - 送金")
    class Transfer {

        private BankAccount target;

        @BeforeEach
        void setUp() {
            target = new BankAccount(500.0, 1000.0);
        }

        @Test
        @DisplayName("正常な送金")
        void successfulTransfer() {
            TransferResult result = account.transfer(target, 200.0);

            assertTrue(result.success());
            assertEquals(800.0, account.getBalance());
            assertEquals(700.0, target.getBalance());
        }

        @Test
        @DisplayName("送金先nullは失敗")
        void nullTargetFails() {
            TransferResult result = account.transfer(null, 200.0);
            assertFalse(result.success());
            assertEquals(1000.0, account.getBalance());
        }

        @Test
        @DisplayName("自分自身への送金は失敗")
        void selfTransferFails() {
            TransferResult result = account.transfer(account, 200.0);
            assertFalse(result.success());
            assertEquals(1000.0, account.getBalance());
        }

        @Test
        @DisplayName("残高不足の送金は失敗")
        void insufficientBalanceFails() {
            TransferResult result = account.transfer(target, 1001.0);
            assertFalse(result.success());
            assertEquals(1000.0, account.getBalance());
            assertEquals(500.0, target.getBalance());
        }

        @Test
        @DisplayName("送金で両方の履歴が記録される")
        void transferRecordsHistoryOnBothAccounts() {
            account.transfer(target, 200.0);

            assertEquals(1, account.getTransactionHistory().size());
            assertEquals(TransactionType.WITHDRAWAL, account.getTransactionHistory().get(0).type());

            assertEquals(1, target.getTransactionHistory().size());
            assertEquals(TransactionType.DEPOSIT, target.getTransactionHistory().get(0).type());
        }
    }

    @Nested
    @DisplayName("calculateInterest - 利息計算")
    class CalculateInterest {

        @Test
        @DisplayName("通常の利息計算")
        void normalInterestCalculation() {
            double interest = account.calculateInterest(0.05, 365);
            assertEquals(50.0, interest, 0.001);
        }

        @Test
        @DisplayName("半年分の利息")
        void halfYearInterest() {
            double interest = account.calculateInterest(0.05, 182);
            double expected = 1000.0 * 0.05 * 182 / 365.0;
            assertEquals(expected, interest, 0.001);
        }

        @Test
        @DisplayName("0日の利息は0")
        void zeroDaysIsZero() {
            assertEquals(0.0, account.calculateInterest(0.05, 0));
        }

        @Test
        @DisplayName("利率0の利息は0")
        void zeroRateIsZero() {
            assertEquals(0.0, account.calculateInterest(0.0, 365));
        }

        @Test
        @DisplayName("負の利率は例外")
        void negativeRateThrows() {
            assertThrows(IllegalArgumentException.class, () -> account.calculateInterest(-0.01, 365));
        }

        @Test
        @DisplayName("負の日数は例外")
        void negativeDaysThrows() {
            assertThrows(IllegalArgumentException.class, () -> account.calculateInterest(0.05, -1));
        }
    }

    @Nested
    @DisplayName("resetDailyWithdrawn - 日次出金額リセット")
    class ResetDailyWithdrawn {

        @Test
        @DisplayName("リセットで日次出金額が0に戻る")
        void resetClearsTodayWithdrawn() {
            account.withdraw(300.0);
            assertEquals(300.0, account.getTodayWithdrawn());

            account.resetDailyWithdrawn();
            assertEquals(0.0, account.getTodayWithdrawn());
        }

        @Test
        @DisplayName("リセット後に再度出金可能")
        void canWithdrawAfterReset() {
            account.withdraw(500.0);
            account.resetDailyWithdrawn();

            WithdrawalResult result = account.withdraw(500.0);
            assertTrue(result.success());
        }
    }

    @Nested
    @DisplayName("getTransactionHistory - 履歴の不変性")
    class TransactionHistory {

        @Test
        @DisplayName("返却リストは変更不可")
        void historyIsUnmodifiable() {
            account.deposit(100.0);
            List<Transaction> history = account.getTransactionHistory();
            assertThrows(UnsupportedOperationException.class, () -> history.clear());
        }
    }
}
