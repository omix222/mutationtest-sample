package com.example.mutation;

import com.example.mutation.PasswordValidator.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * PasswordValidator の境界値を意識したテスト。
 */
class PasswordValidatorTest {

    private PasswordValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PasswordValidator();
    }

    @Nested
    @DisplayName("validate - パスワードバリデーション")
    class Validate {

        @Test
        @DisplayName("有効なパスワード")
        void validPassword() {
            ValidationResult result = validator.validate("Passw0rd!");
            assertTrue(result.valid());
            assertEquals("有効なパスワードです", result.message());
        }

        @Test
        @DisplayName("nullは無効")
        void nullIsInvalid() {
            ValidationResult result = validator.validate(null);
            assertFalse(result.valid());
            assertEquals("パスワードが空です", result.message());
        }

        @Test
        @DisplayName("空文字は無効")
        void emptyIsInvalid() {
            ValidationResult result = validator.validate("");
            assertFalse(result.valid());
            assertEquals("パスワードが空です", result.message());
        }

        @Test
        @DisplayName("7文字は短すぎる - 境界値テスト")
        void sevenCharsIsTooShort() {
            ValidationResult result = validator.validate("Abcde1!");
            assertFalse(result.valid());
            assertTrue(result.message().contains("8文字以上"));
        }

        @Test
        @DisplayName("8文字はOK - 境界値テスト")
        void eightCharsIsValid() {
            ValidationResult result = validator.validate("Abcdef1!");
            assertTrue(result.valid());
        }

        @Test
        @DisplayName("64文字はOK - 最大境界値テスト")
        void sixtyFourCharsIsValid() {
            String password = "A" + "a".repeat(57) + "bcde1!";
            assertEquals(64, password.length());
            ValidationResult result = validator.validate(password);
            assertTrue(result.valid());
        }

        @Test
        @DisplayName("65文字は長すぎる - 最大境界値テスト")
        void sixtyFiveCharsIsTooLong() {
            String password = "A" + "a".repeat(58) + "bcde1!";
            assertEquals(65, password.length());
            ValidationResult result = validator.validate(password);
            assertFalse(result.valid());
            assertTrue(result.message().contains("64文字以下"));
        }

        @Test
        @DisplayName("大文字がないと無効")
        void noUpperCaseIsInvalid() {
            ValidationResult result = validator.validate("abcdef1!");
            assertFalse(result.valid());
            assertTrue(result.message().contains("大文字"));
        }

        @Test
        @DisplayName("小文字がないと無効")
        void noLowerCaseIsInvalid() {
            ValidationResult result = validator.validate("ABCDEF1!");
            assertFalse(result.valid());
            assertTrue(result.message().contains("小文字"));
        }

        @Test
        @DisplayName("数字がないと無効")
        void noDigitIsInvalid() {
            ValidationResult result = validator.validate("Abcdefgh!");
            assertFalse(result.valid());
            assertTrue(result.message().contains("数字"));
        }

        @Test
        @DisplayName("特殊文字がないと無効")
        void noSpecialCharIsInvalid() {
            ValidationResult result = validator.validate("Abcdefg1");
            assertFalse(result.valid());
            assertTrue(result.message().contains("特殊文字"));
        }
    }

    @Nested
    @DisplayName("calculateStrength - 強度スコア計算")
    class CalculateStrength {

        @Test
        @DisplayName("nullは強度0")
        void nullIsZeroStrength() {
            assertEquals(0, validator.calculateStrength(null));
        }

        @Test
        @DisplayName("短いパスワードは長さスコアなし")
        void shortPasswordNoLengthScore() {
            assertEquals(0, validator.calculateStrength("abc"));
        }

        @Test
        @DisplayName("長さのみで1ポイント")
        void lengthOnlyGivesOne() {
            assertEquals(1, validator.calculateStrength("abcdefgh"));
        }

        @Test
        @DisplayName("長さ + 大文字で2ポイント")
        void lengthPlusUpperGivesTwo() {
            assertEquals(2, validator.calculateStrength("Abcdefgh"));
        }

        @Test
        @DisplayName("長さ + 大文字 + 数字で3ポイント")
        void lengthUpperDigitGivesThree() {
            assertEquals(3, validator.calculateStrength("Abcdefg1"));
        }

        @Test
        @DisplayName("すべての条件を満たすと4ポイント")
        void allConditionsGiveFour() {
            assertEquals(4, validator.calculateStrength("Abcdef1!"));
        }

        @Test
        @DisplayName("大文字のみ（長さ不足）で1ポイント")
        void upperOnlyGivesOne() {
            assertEquals(1, validator.calculateStrength("ABC"));
        }

        @Test
        @DisplayName("数字のみ（長さ不足）で1ポイント")
        void digitOnlyGivesOne() {
            assertEquals(1, validator.calculateStrength("123"));
        }

        @Test
        @DisplayName("特殊文字のみ（長さ不足）で1ポイント")
        void specialOnlyGivesOne() {
            assertEquals(1, validator.calculateStrength("!@#"));
        }
    }

    @Nested
    @DisplayName("ヘルパーメソッド - 文字種判定")
    class HelperMethods {

        @Test
        @DisplayName("大文字を含む文字列")
        void containsUpperCase() {
            assertTrue(validator.containsUpperCase("Hello"));
            assertFalse(validator.containsUpperCase("hello"));
        }

        @Test
        @DisplayName("小文字を含む文字列")
        void containsLowerCase() {
            assertTrue(validator.containsLowerCase("Hello"));
            assertFalse(validator.containsLowerCase("HELLO"));
        }

        @Test
        @DisplayName("数字を含む文字列")
        void containsDigit() {
            assertTrue(validator.containsDigit("abc123"));
            assertFalse(validator.containsDigit("abcdef"));
        }

        @Test
        @DisplayName("特殊文字を含む文字列")
        void containsSpecialChar() {
            assertTrue(validator.containsSpecialChar("hello!"));
            assertFalse(validator.containsSpecialChar("hello"));
        }

        @Test
        @DisplayName("空文字列には何も含まれない")
        void emptyStringContainsNothing() {
            assertFalse(validator.containsUpperCase(""));
            assertFalse(validator.containsLowerCase(""));
            assertFalse(validator.containsDigit(""));
            assertFalse(validator.containsSpecialChar(""));
        }
    }
}
