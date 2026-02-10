package com.example.mutation;

import java.util.ArrayList;
import java.util.List;

/**
 * FizzBuzzクラス（古典的なプログラミング問題）。
 *
 * ミューテーションテストで学べるポイント:
 * - 条件境界変異: % 演算の条件変更
 * - 返り値変異: 文字列の返り値変更
 * - 等価変異 (Equivalent Mutant): 意味的に同じ変異の認識
 */
public class FizzBuzz {

    /**
     * FizzBuzz変換を行う。
     * - 3の倍数: "Fizz"
     * - 5の倍数: "Buzz"
     * - 15の倍数（3と5の両方の倍数）: "FizzBuzz"
     * - それ以外: 数値の文字列表現
     *
     * @param number 変換対象の数値
     * @return 変換結果
     */
    public String convert(int number) {
        if (number <= 0) {
            throw new IllegalArgumentException("1以上の正の整数を指定してください");
        }

        boolean divisibleBy3 = (number % 3 == 0);
        boolean divisibleBy5 = (number % 5 == 0);

        if (divisibleBy3 && divisibleBy5) {
            return "FizzBuzz";
        }
        if (divisibleBy3) {
            return "Fizz";
        }
        if (divisibleBy5) {
            return "Buzz";
        }
        return String.valueOf(number);
    }

    /**
     * 1からnまでのFizzBuzz結果をリストで返す。
     *
     * @param n 上限値
     * @return FizzBuzz結果のリスト
     */
    public List<String> generateRange(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("1以上の正の整数を指定してください");
        }

        List<String> results = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            results.add(convert(i));
        }
        return results;
    }

    /**
     * 指定範囲内のFizzBuzzの数をカウントする。
     *
     * @param from 開始値（含む）
     * @param to 終了値（含む）
     * @return FizzBuzz（15の倍数）の数
     */
    public int countFizzBuzz(int from, int to) {
        if (from <= 0 || to <= 0) {
            throw new IllegalArgumentException("1以上の正の整数を指定してください");
        }
        if (from > to) {
            throw new IllegalArgumentException("fromはto以下である必要があります");
        }

        int count = 0;
        for (int i = from; i <= to; i++) {
            if (i % 15 == 0) {
                count++;
            }
        }
        return count;
    }
}
