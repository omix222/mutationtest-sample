package com.example.mutation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FizzBuzz の網羅的なテスト。
 */
class FizzBuzzTest {

    private FizzBuzz fizzBuzz;

    @BeforeEach
    void setUp() {
        fizzBuzz = new FizzBuzz();
    }

    @Nested
    @DisplayName("convert - 単一変換")
    class Convert {

        @Test
        @DisplayName("1は数値文字列を返す")
        void returnsNumberForOne() {
            assertEquals("1", fizzBuzz.convert(1));
        }

        @Test
        @DisplayName("2は数値文字列を返す")
        void returnsNumberForTwo() {
            assertEquals("2", fizzBuzz.convert(2));
        }

        @ParameterizedTest
        @ValueSource(ints = {3, 6, 9})
        @DisplayName("3の倍数はFizzを返す")
        void returnsFizzForMultiplesOf3(int number) {
            assertEquals("Fizz", fizzBuzz.convert(number));
        }

        @ParameterizedTest
        @ValueSource(ints = {5, 10, 20})
        @DisplayName("5の倍数はBuzzを返す")
        void returnsBuzzForMultiplesOf5(int number) {
            assertEquals("Buzz", fizzBuzz.convert(number));
        }

        @ParameterizedTest
        @ValueSource(ints = {15, 30, 45})
        @DisplayName("15の倍数はFizzBuzzを返す")
        void returnsFizzBuzzForMultiplesOf15(int number) {
            assertEquals("FizzBuzz", fizzBuzz.convert(number));
        }

        @Test
        @DisplayName("4は3の倍数でも5の倍数でもないので数値文字列")
        void returnsNumberForNonFizzBuzz() {
            assertEquals("4", fizzBuzz.convert(4));
        }

        @Test
        @DisplayName("0以下で例外がスローされる")
        void throwsForZero() {
            assertThrows(IllegalArgumentException.class,
                    () -> fizzBuzz.convert(0));
        }

        @Test
        @DisplayName("負の数で例外がスローされる")
        void throwsForNegative() {
            assertThrows(IllegalArgumentException.class,
                    () -> fizzBuzz.convert(-1));
        }
    }

    @Nested
    @DisplayName("generateRange - 範囲生成")
    class GenerateRange {

        @Test
        @DisplayName("1まで: [1]")
        void rangeOfOne() {
            List<String> result = fizzBuzz.generateRange(1);
            assertEquals(List.of("1"), result);
        }

        @Test
        @DisplayName("5まで: 1, 2, Fizz, 4, Buzz")
        void rangeOfFive() {
            List<String> result = fizzBuzz.generateRange(5);
            assertEquals(List.of("1", "2", "Fizz", "4", "Buzz"), result);
        }

        @Test
        @DisplayName("15まで: FizzBuzzを含む完全な結果")
        void rangeOfFifteen() {
            List<String> result = fizzBuzz.generateRange(15);
            assertEquals(15, result.size());
            assertEquals("FizzBuzz", result.get(14)); // 15番目の要素
            assertEquals("1", result.get(0));
            assertEquals("Fizz", result.get(2));  // 3
            assertEquals("Buzz", result.get(4));   // 5
        }

        @Test
        @DisplayName("0以下で例外がスローされる")
        void throwsForZeroOrNegative() {
            assertThrows(IllegalArgumentException.class,
                    () -> fizzBuzz.generateRange(0));
            assertThrows(IllegalArgumentException.class,
                    () -> fizzBuzz.generateRange(-5));
        }
    }

    @Nested
    @DisplayName("countFizzBuzz - FizzBuzzカウント")
    class CountFizzBuzz {

        @Test
        @DisplayName("1-15の範囲にFizzBuzzは1つ（15のみ）")
        void countInFirst15() {
            assertEquals(1, fizzBuzz.countFizzBuzz(1, 15));
        }

        @Test
        @DisplayName("1-30の範囲にFizzBuzzは2つ（15, 30）")
        void countInFirst30() {
            assertEquals(2, fizzBuzz.countFizzBuzz(1, 30));
        }

        @Test
        @DisplayName("1-14の範囲にFizzBuzzは0")
        void countInFirst14() {
            assertEquals(0, fizzBuzz.countFizzBuzz(1, 14));
        }

        @Test
        @DisplayName("15-15の範囲にFizzBuzzは1つ")
        void countExact15() {
            assertEquals(1, fizzBuzz.countFizzBuzz(15, 15));
        }

        @Test
        @DisplayName("16-29の範囲にFizzBuzzは0")
        void countBetween15and30() {
            assertEquals(0, fizzBuzz.countFizzBuzz(16, 29));
        }

        @Test
        @DisplayName("0以下で例外がスローされる")
        void throwsForZeroOrNegative() {
            assertThrows(IllegalArgumentException.class,
                    () -> fizzBuzz.countFizzBuzz(0, 15));
            assertThrows(IllegalArgumentException.class,
                    () -> fizzBuzz.countFizzBuzz(1, 0));
        }

        @Test
        @DisplayName("fromがtoより大きい場合に例外がスローされる")
        void throwsWhenFromGreaterThanTo() {
            assertThrows(IllegalArgumentException.class,
                    () -> fizzBuzz.countFizzBuzz(30, 15));
        }
    }
}
