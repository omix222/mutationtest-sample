package com.example.mutation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PriceCalculator の強いテスト例。
 *
 * 弱いテスト（PriceCalculatorWeakTest）を改善したバージョン。
 * - 具体的な値を検証する
 * - 境界値を網羅する
 * - 異常系も検証する
 */
@DisplayName("PriceCalculator - 強いテスト（改善版）")
class PriceCalculatorStrongTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    @Nested
    @DisplayName("getDiscountRate - 割引率取得")
    class GetDiscountRate {
        @Test
        @DisplayName("ゴールド会員は20%割引")
        void goldMemberGets20PercentDiscount() {
            assertEquals(0.20, calculator.getDiscountRate("gold"));
        }

        @Test
        @DisplayName("シルバー会員は10%割引")
        void silverMemberGets10PercentDiscount() {
            assertEquals(0.10, calculator.getDiscountRate("silver"));
        }

        @Test
        @DisplayName("ブロンズ会員は5%割引")
        void bronzeMemberGets5PercentDiscount() {
            assertEquals(0.05, calculator.getDiscountRate("bronze"));
        }

        @Test
        @DisplayName("一般会員は割引なし")
        void regularMemberGetsNoDiscount() {
            assertEquals(0.0, calculator.getDiscountRate("regular"));
        }

        @Test
        @DisplayName("nullの場合は割引なし")
        void nullMemberRankGetsNoDiscount() {
            assertEquals(0.0, calculator.getDiscountRate(null));
        }

        @Test
        @DisplayName("大文字小文字を区別しない")
        void caseInsensitive() {
            assertEquals(0.20, calculator.getDiscountRate("GOLD"));
            assertEquals(0.10, calculator.getDiscountRate("Silver"));
        }
    }

    @Nested
    @DisplayName("applyDiscount - 割引適用")
    class ApplyDiscount {
        @Test
        @DisplayName("10%割引が正確に適用される")
        void applies10PercentDiscount() {
            assertEquals(900.0, calculator.applyDiscount(1000, 0.10), 0.01);
        }

        @Test
        @DisplayName("20%割引が正確に適用される")
        void applies20PercentDiscount() {
            assertEquals(800.0, calculator.applyDiscount(1000, 0.20), 0.01);
        }

        @Test
        @DisplayName("割引率0%の場合は元の価格のまま")
        void noDiscountReturnsOriginalPrice() {
            assertEquals(1000.0, calculator.applyDiscount(1000, 0.0), 0.01);
        }

        @Test
        @DisplayName("割引率100%の場合は0円")
        void fullDiscountReturnsZero() {
            assertEquals(0.0, calculator.applyDiscount(1000, 1.0), 0.01);
        }

        @Test
        @DisplayName("負の価格で例外がスローされる")
        void throwsForNegativePrice() {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.applyDiscount(-100, 0.10));
        }

        @Test
        @DisplayName("不正な割引率で例外がスローされる")
        void throwsForInvalidDiscountRate() {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.applyDiscount(1000, -0.1));
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.applyDiscount(1000, 1.1));
        }
    }

    @Nested
    @DisplayName("calculateTax - 税計算")
    class CalculateTax {
        @Test
        @DisplayName("1000円の税込み価格は1100円")
        void calculates10PercentTax() {
            assertEquals(1100.0, calculator.calculateTax(1000), 0.01);
        }

        @Test
        @DisplayName("0円の税込み価格は0円")
        void zeroPrice() {
            assertEquals(0.0, calculator.calculateTax(0), 0.01);
        }

        @Test
        @DisplayName("負の価格で例外がスローされる")
        void throwsForNegativePrice() {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.calculateTax(-100));
        }
    }

    @Nested
    @DisplayName("calculateShippingFee - 送料計算")
    class CalculateShippingFee {
        @Test
        @DisplayName("5000円以上は送料無料")
        void freeShippingAbove5000() {
            assertEquals(0, calculator.calculateShippingFee(5001));
        }

        @Test
        @DisplayName("ちょうど5000円は送料無料 - 境界値テスト")
        void freeShippingAt5000() {
            assertEquals(0, calculator.calculateShippingFee(5000));
        }

        @Test
        @DisplayName("4999円は送料無料ではない - 境界値テスト")
        void notFreeAt4999() {
            assertEquals(300, calculator.calculateShippingFee(4999));
        }

        @Test
        @DisplayName("3000円以上5000円未満は300円")
        void reducedShippingAbove3000() {
            assertEquals(300, calculator.calculateShippingFee(3500));
        }

        @Test
        @DisplayName("ちょうど3000円は300円 - 境界値テスト")
        void reducedShippingAt3000() {
            assertEquals(300, calculator.calculateShippingFee(3000));
        }

        @Test
        @DisplayName("2999円は500円 - 境界値テスト")
        void fullShippingAt2999() {
            assertEquals(500, calculator.calculateShippingFee(2999));
        }

        @Test
        @DisplayName("3000円未満は500円")
        void fullShippingBelow3000() {
            assertEquals(500, calculator.calculateShippingFee(1000));
        }
    }

    @Nested
    @DisplayName("calculateFinalPrice - 最終価格計算")
    class CalculateFinalPrice {
        @Test
        @DisplayName("ゴールド会員の高額注文（送料無料）")
        void goldMemberHighOrder() {
            // 10000 * (1 - 0.20) = 8000
            // 8000 * 1.10 = 8800 (>= 5000 なので送料無料)
            // 8800 + 0 = 8800
            assertEquals(8800.0, calculator.calculateFinalPrice(10000, "gold"), 0.01);
        }

        @Test
        @DisplayName("一般会員の低額注文（送料500円）")
        void regularMemberLowOrder() {
            // 2000 * (1 - 0.0) = 2000
            // 2000 * 1.10 = 2200 (< 3000 なので送料500円)
            // 2200 + 500 = 2700
            assertEquals(2700.0, calculator.calculateFinalPrice(2000, "regular"), 0.01);
        }

        @Test
        @DisplayName("シルバー会員の中額注文（送料300円）")
        void silverMemberMidOrder() {
            // 3500 * (1 - 0.10) = 3150
            // 3150 * 1.10 = 3465 (>= 3000 && < 5000 なので送料300円)
            // 3465 + 300 = 3765
            assertEquals(3765.0, calculator.calculateFinalPrice(3500, "silver"), 0.01);
        }
    }
}
