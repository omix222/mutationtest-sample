package com.example.mutation;

/**
 * 価格計算クラス（割引・税金のビジネスロジック）。
 *
 * ミューテーションテストで学べるポイント:
 * - 条件否定変異 (Negate Conditionals): == → !=, > → <= など
 * - 算術変異 (Math Mutator): * → /, - → + など
 * - 複合条件の変異: && → ||, || → && など
 */
public class PriceCalculator {

    private static final double TAX_RATE = 0.10;

    /**
     * 会員ランクに応じた割引率を返す。
     *
     * @param memberRank 会員ランク ("gold", "silver", "bronze", それ以外は一般)
     * @return 割引率 (0.0 〜 1.0)
     */
    public double getDiscountRate(String memberRank) {
        if (memberRank == null) {
            return 0.0;
        }
        return switch (memberRank.toLowerCase()) {
            case "gold" -> 0.20;
            case "silver" -> 0.10;
            case "bronze" -> 0.05;
            default -> 0.0;
        };
    }

    /**
     * 割引後の価格を計算する。
     *
     * @param price 元の価格
     * @param discountRate 割引率 (0.0 〜 1.0)
     * @return 割引後の価格
     */
    public double applyDiscount(double price, double discountRate) {
        if (price < 0) {
            throw new IllegalArgumentException("価格は0以上である必要があります");
        }
        if (discountRate < 0.0 || discountRate > 1.0) {
            throw new IllegalArgumentException("割引率は0.0〜1.0の範囲である必要があります");
        }
        return price * (1.0 - discountRate);
    }

    /**
     * 税込み価格を計算する。
     *
     * @param price 税抜き価格
     * @return 税込み価格
     */
    public double calculateTax(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("価格は0以上である必要があります");
        }
        return price * (1.0 + TAX_RATE);
    }

    /**
     * 合計金額に応じた送料を計算する。
     * - 5000円以上: 送料無料
     * - 3000円以上: 300円
     * - それ以下: 500円
     */
    public int calculateShippingFee(double totalPrice) {
        if (totalPrice >= 5000) {
            return 0;
        } else if (totalPrice >= 3000) {
            return 300;
        }
        return 500;
    }

    /**
     * 最終的な支払い金額を計算する。
     * (元の価格 - 割引) × 税率 + 送料
     */
    public double calculateFinalPrice(double price, String memberRank) {
        double discountRate = getDiscountRate(memberRank);
        double discountedPrice = applyDiscount(price, discountRate);
        double taxIncludedPrice = calculateTax(discountedPrice);
        int shippingFee = calculateShippingFee(taxIncludedPrice);
        return taxIncludedPrice + shippingFee;
    }
}
