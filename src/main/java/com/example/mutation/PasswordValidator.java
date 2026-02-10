package com.example.mutation;

/**
 * パスワードバリデーションクラス。
 *
 * ミューテーションテストで学べるポイント:
 * - 条件否定変異 (Negate Conditionals): 条件の反転
 * - 返り値変異 (Return Values): true → false, false → true
 * - Void Method Call 変異: メソッド呼び出しの削除
 */
public class PasswordValidator {

    private static final int MIN_LENGTH = 8;
    private static final int MAX_LENGTH = 64;

    /**
     * パスワードの強度を検証する。
     *
     * @param password 検証対象のパスワード
     * @return バリデーション結果
     */
    public ValidationResult validate(String password) {
        if (password == null || password.isEmpty()) {
            return new ValidationResult(false, "パスワードが空です");
        }

        if (password.length() < MIN_LENGTH) {
            return new ValidationResult(false,
                    "パスワードは" + MIN_LENGTH + "文字以上である必要があります");
        }

        if (password.length() > MAX_LENGTH) {
            return new ValidationResult(false,
                    "パスワードは" + MAX_LENGTH + "文字以下である必要があります");
        }

        if (!containsUpperCase(password)) {
            return new ValidationResult(false, "大文字を1文字以上含む必要があります");
        }

        if (!containsLowerCase(password)) {
            return new ValidationResult(false, "小文字を1文字以上含む必要があります");
        }

        if (!containsDigit(password)) {
            return new ValidationResult(false, "数字を1文字以上含む必要があります");
        }

        if (!containsSpecialChar(password)) {
            return new ValidationResult(false, "特殊文字を1文字以上含む必要があります");
        }

        return new ValidationResult(true, "有効なパスワードです");
    }

    /**
     * パスワードの強度をスコアで返す (0〜4)。
     * - 長さ8以上: +1
     * - 大文字を含む: +1
     * - 数字を含む: +1
     * - 特殊文字を含む: +1
     */
    public int calculateStrength(String password) {
        if (password == null) {
            return 0;
        }

        int score = 0;
        if (password.length() >= MIN_LENGTH) {
            score++;
        }
        if (containsUpperCase(password)) {
            score++;
        }
        if (containsDigit(password)) {
            score++;
        }
        if (containsSpecialChar(password)) {
            score++;
        }
        return score;
    }

    boolean containsUpperCase(String str) {
        for (char c : str.toCharArray()) {
            if (Character.isUpperCase(c)) {
                return true;
            }
        }
        return false;
    }

    boolean containsLowerCase(String str) {
        for (char c : str.toCharArray()) {
            if (Character.isLowerCase(c)) {
                return true;
            }
        }
        return false;
    }

    boolean containsDigit(String str) {
        for (char c : str.toCharArray()) {
            if (Character.isDigit(c)) {
                return true;
            }
        }
        return false;
    }

    boolean containsSpecialChar(String str) {
        String specialChars = "!@#$%^&*()_+-=[]{}|;':\",./<>?";
        for (char c : str.toCharArray()) {
            if (specialChars.indexOf(c) >= 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * バリデーション結果を表すレコード。
     */
    public record ValidationResult(boolean valid, String message) {
    }
}
