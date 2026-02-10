package com.example.mutation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PriceCalculator の弱いテスト例。
 *
 * これらのテストはコードカバレッジ（行カバレッジ）は高いが、
 * ミューテーションテストで多くのミュータントが生き残る。
 * テストの品質が低いことを示す例。
 *
 * 問題点:
 * 1. 境界値をテストしていない
 * 2. 具体的な計算結果を検証していない（assertNotNull のみ）
 * 3. 条件分岐の境界を正確に検証していない
 */
@DisplayName("PriceCalculator - 弱いテスト（アンチパターン）")
class PriceCalculatorWeakTest {

    private PriceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PriceCalculator();
    }

    @Test
    @DisplayName("割引率が返される（具体値を検証していない）")
    void getDiscountRate_returnsValue() {
        // 弱い: 具体的な割引率を検証していない
        double rate = calculator.getDiscountRate("gold");
        assertTrue(rate > 0);  // 0.20 であることを検証すべき
    }

    @Test
    @DisplayName("割引が適用される（結果の正確さを検証していない）")
    void applyDiscount_appliesDiscount() {
        // 弱い: 割引後の正確な金額を検証していない
        double result = calculator.applyDiscount(1000, 0.1);
        assertTrue(result < 1000);  // 900.0 であることを検証すべき
    }

    @Test
    @DisplayName("税込み価格が元の価格より大きい")
    void calculateTax_increasePrice() {
        // 弱い: 税率の正確さを検証していない
        double result = calculator.calculateTax(1000);
        assertTrue(result > 1000);  // 1100.0 であることを検証すべき
    }

    @Test
    @DisplayName("送料が返される")
    void calculateShippingFee_returnsFee() {
        // 弱い: 送料無料の境界値(5000円)を正確に検証していない
        assertEquals(0, calculator.calculateShippingFee(10000));
    }

    @Test
    @DisplayName("最終価格が計算される")
    void calculateFinalPrice_calculatesPrice() {
        // 弱い: 結果の正確な値を検証していない
        double result = calculator.calculateFinalPrice(10000, "gold");
        assertTrue(result > 0);
    }
}
