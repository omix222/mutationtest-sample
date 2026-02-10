package com.example.mutation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Calculator の強いテスト例。
 * ミュータントを効果的に殺すテストの書き方を示す。
 */
class CalculatorTest {

    private Calculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new Calculator();
    }

    @Nested
    @DisplayName("add - 加算")
    class Add {
        @Test
        @DisplayName("正の数同士の加算")
        void addsPositiveNumbers() {
            assertEquals(5, calculator.add(2, 3));
        }

        @Test
        @DisplayName("負の数を含む加算")
        void addsNegativeNumbers() {
            assertEquals(-1, calculator.add(2, -3));
        }

        @Test
        @DisplayName("ゼロとの加算")
        void addsWithZero() {
            assertEquals(3, calculator.add(3, 0));
        }
    }

    @Nested
    @DisplayName("subtract - 減算")
    class Subtract {
        @Test
        @DisplayName("正の数同士の減算")
        void subtractsPositiveNumbers() {
            // add との変異を殺す: a + b = 5 だが a - b = -1
            assertEquals(-1, calculator.subtract(2, 3));
        }

        @Test
        @DisplayName("負の数を含む減算")
        void subtractsNegativeNumbers() {
            assertEquals(5, calculator.subtract(2, -3));
        }
    }

    @Nested
    @DisplayName("multiply - 乗算")
    class Multiply {
        @Test
        @DisplayName("正の数同士の乗算")
        void multipliesPositiveNumbers() {
            assertEquals(6, calculator.multiply(2, 3));
        }

        @Test
        @DisplayName("ゼロとの乗算")
        void multipliesWithZero() {
            assertEquals(0, calculator.multiply(5, 0));
        }

        @Test
        @DisplayName("負の数との乗算")
        void multipliesWithNegative() {
            assertEquals(-6, calculator.multiply(2, -3));
        }
    }

    @Nested
    @DisplayName("divide - 除算")
    class Divide {
        @Test
        @DisplayName("正の数同士の除算")
        void dividesPositiveNumbers() {
            assertEquals(3, calculator.divide(6, 2));
        }

        @Test
        @DisplayName("ゼロ除算で例外がスローされる")
        void throwsOnDivisionByZero() {
            ArithmeticException ex = assertThrows(ArithmeticException.class,
                    () -> calculator.divide(6, 0));
            assertEquals("ゼロで除算できません", ex.getMessage());
        }

        @Test
        @DisplayName("ゼロ以外では例外がスローされない")
        void doesNotThrowForNonZeroDivisor() {
            assertDoesNotThrow(() -> calculator.divide(6, 1));
        }
    }

    @Nested
    @DisplayName("absolute - 絶対値")
    class Absolute {
        @Test
        @DisplayName("正の値はそのまま返す")
        void returnsPositiveValue() {
            assertEquals(5, calculator.absolute(5));
        }

        @Test
        @DisplayName("負の値は正に変換する")
        void convertsNegativeToPositive() {
            assertEquals(5, calculator.absolute(-5));
        }

        @Test
        @DisplayName("ゼロはゼロのまま - 境界値テスト")
        void zeroRemainsZero() {
            // 条件境界変異 < → <= を殺す重要なテスト
            assertEquals(0, calculator.absolute(0));
        }
    }

    @Nested
    @DisplayName("max - 最大値")
    class Max {
        @Test
        @DisplayName("第1引数が大きい場合")
        void returnsFirstWhenLarger() {
            assertEquals(5, calculator.max(5, 3));
        }

        @Test
        @DisplayName("第2引数が大きい場合")
        void returnsSecondWhenLarger() {
            assertEquals(5, calculator.max(3, 5));
        }

        @Test
        @DisplayName("等しい場合は第2引数を返す - 境界値テスト")
        void returnsSecondWhenEqual() {
            // 条件境界変異 > → >= を殺すテスト
            assertEquals(3, calculator.max(3, 3));
        }
    }

    @Nested
    @DisplayName("isInRange - 範囲判定")
    class IsInRange {
        @Test
        @DisplayName("範囲内の値")
        void trueForValueInRange() {
            assertTrue(calculator.isInRange(5, 1, 10));
        }

        @Test
        @DisplayName("範囲外の値（小さすぎる）")
        void falseForValueBelowRange() {
            assertFalse(calculator.isInRange(0, 1, 10));
        }

        @Test
        @DisplayName("範囲外の値（大きすぎる）")
        void falseForValueAboveRange() {
            assertFalse(calculator.isInRange(11, 1, 10));
        }

        @Test
        @DisplayName("最小境界値 - 境界値テスト")
        void trueForMinBoundary() {
            // >= が > に変異した場合を殺す
            assertTrue(calculator.isInRange(1, 1, 10));
        }

        @Test
        @DisplayName("最大境界値 - 境界値テスト")
        void trueForMaxBoundary() {
            // <= が < に変異した場合を殺す
            assertTrue(calculator.isInRange(10, 1, 10));
        }

        @Test
        @DisplayName("最小境界値の直下")
        void falseJustBelowMin() {
            assertFalse(calculator.isInRange(0, 1, 10));
        }

        @Test
        @DisplayName("最大境界値の直上")
        void falseJustAboveMax() {
            assertFalse(calculator.isInRange(11, 1, 10));
        }
    }

    @Nested
    @DisplayName("factorial - 階乗")
    class Factorial {
        @Test
        @DisplayName("0の階乗は1")
        void factorialOfZero() {
            assertEquals(1, calculator.factorial(0));
        }

        @Test
        @DisplayName("1の階乗は1")
        void factorialOfOne() {
            assertEquals(1, calculator.factorial(1));
        }

        @Test
        @DisplayName("5の階乗は120")
        void factorialOfFive() {
            assertEquals(120, calculator.factorial(5));
        }

        @Test
        @DisplayName("負の数で例外がスローされる")
        void throwsForNegativeNumber() {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.factorial(-1));
        }

        @Test
        @DisplayName("2の階乗は2 - ループ実行の検証")
        void factorialOfTwo() {
            assertEquals(2, calculator.factorial(2));
        }
    }
}
