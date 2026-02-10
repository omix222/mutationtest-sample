package com.example.mutation;

/**
 * 基本的な算術演算クラス。
 *
 * ミューテーションテストで学べるポイント:
 * - 算術演算変異 (Arithmetic Operator): + → -, * → / など
 * - 条件境界変異 (Conditionals Boundary): > → >=, < → <= など
 * - 返り値変異 (Return Values): 返り値の改ざん
 */
public class Calculator {

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new ArithmeticException("ゼロで除算できません");
        }
        return a / b;
    }

    /**
     * 絶対値を返す。
     * 条件境界変異: < が <= に変異した場合、0 の扱いが変わる
     */
    public int absolute(int value) {
        if (value < 0) {
            return -value;
        }
        return value;
    }

    /**
     * 2つの値のうち大きい方を返す。
     * 条件境界変異: > が >= に変異した場合、等しい値の扱いが変わる
     */
    public int max(int a, int b) {
        if (a > b) {
            return a;
        }
        return b;
    }

    /**
     * 値が指定範囲内にあるかを判定する。
     * 条件境界変異: >= と <= の境界が変わる
     */
    public boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    /**
     * 階乗を計算する。
     * 算術変異と条件変異の複合例
     */
    public long factorial(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("負の数の階乗は計算できません");
        }
        if (n <= 1) {
            return 1;
        }
        long result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }
}
