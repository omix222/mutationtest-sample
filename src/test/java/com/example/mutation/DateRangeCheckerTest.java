package com.example.mutation;

import com.example.mutation.DateRangeChecker.PeriodCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DateRangeChecker のテスト。
 * 複雑な境界条件の網羅・enum返り値変異・否定条件変異を意識。
 */
class DateRangeCheckerTest {

    private DateRangeChecker checker;

    @BeforeEach
    void setUp() {
        checker = new DateRangeChecker();
    }

    @Nested
    @DisplayName("isOverlapping - 期間の重複判定")
    class IsOverlapping {

        @Test
        @DisplayName("完全に重なる期間")
        void fullyOverlapping() {
            LocalDate start = LocalDate.of(2025, 1, 1);
            LocalDate end = LocalDate.of(2025, 1, 10);
            assertTrue(checker.isOverlapping(start, end, start, end));
        }

        @Test
        @DisplayName("部分的に重なる（前方）")
        void partialOverlapFront() {
            assertTrue(checker.isOverlapping(
                    LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 10),
                    LocalDate.of(2025, 1, 5), LocalDate.of(2025, 1, 15)));
        }

        @Test
        @DisplayName("部分的に重なる（後方）")
        void partialOverlapBack() {
            assertTrue(checker.isOverlapping(
                    LocalDate.of(2025, 1, 5), LocalDate.of(2025, 1, 15),
                    LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 10)));
        }

        @Test
        @DisplayName("一方が他方を包含")
        void containedPeriod() {
            assertTrue(checker.isOverlapping(
                    LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31),
                    LocalDate.of(2025, 1, 10), LocalDate.of(2025, 1, 20)));
        }

        @Test
        @DisplayName("完全に離れている（前方）")
        void noOverlapBefore() {
            assertFalse(checker.isOverlapping(
                    LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 5),
                    LocalDate.of(2025, 1, 7), LocalDate.of(2025, 1, 10)));
        }

        @Test
        @DisplayName("完全に離れている（後方）")
        void noOverlapAfter() {
            assertFalse(checker.isOverlapping(
                    LocalDate.of(2025, 1, 7), LocalDate.of(2025, 1, 10),
                    LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 5)));
        }

        @Test
        @DisplayName("境界で隣接（end1 == start2 - 1）→ 重複なし")
        void adjacentNoOverlap() {
            assertFalse(checker.isOverlapping(
                    LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 5),
                    LocalDate.of(2025, 1, 6), LocalDate.of(2025, 1, 10)));
        }

        @Test
        @DisplayName("境界で接触（end1 == start2）→ 重複あり")
        void touchingOverlap() {
            assertTrue(checker.isOverlapping(
                    LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 5),
                    LocalDate.of(2025, 1, 5), LocalDate.of(2025, 1, 10)));
        }

        @Test
        @DisplayName("単日の期間同士が同日 → 重複あり")
        void sameSingleDayOverlaps() {
            LocalDate day = LocalDate.of(2025, 1, 1);
            assertTrue(checker.isOverlapping(day, day, day, day));
        }

        @Test
        @DisplayName("単日の期間同士が異日 → 重複なし")
        void differentSingleDayNoOverlap() {
            assertFalse(checker.isOverlapping(
                    LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 1),
                    LocalDate.of(2025, 1, 2), LocalDate.of(2025, 1, 2)));
        }

        @Test
        @DisplayName("開始日が終了日より後は例外")
        void invalidRangeThrows() {
            assertThrows(IllegalArgumentException.class, () ->
                    checker.isOverlapping(
                            LocalDate.of(2025, 1, 10), LocalDate.of(2025, 1, 1),
                            LocalDate.of(2025, 1, 5), LocalDate.of(2025, 1, 15)));
        }

        @Test
        @DisplayName("2つ目の期間が不正は例外")
        void invalidSecondRangeThrows() {
            assertThrows(IllegalArgumentException.class, () ->
                    checker.isOverlapping(
                            LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 10),
                            LocalDate.of(2025, 1, 15), LocalDate.of(2025, 1, 5)));
        }
    }

    @Nested
    @DisplayName("isBusinessDay - 営業日判定")
    class IsBusinessDay {

        private final List<LocalDate> holidays = List.of(
                LocalDate.of(2025, 1, 1),   // 元日（水曜日）
                LocalDate.of(2025, 1, 13)    // 成人の日（月曜日）
        );

        @Test
        @DisplayName("月曜日は営業日")
        void mondayIsBusinessDay() {
            assertTrue(checker.isBusinessDay(LocalDate.of(2025, 1, 6), holidays));
        }

        @Test
        @DisplayName("金曜日は営業日")
        void fridayIsBusinessDay() {
            assertTrue(checker.isBusinessDay(LocalDate.of(2025, 1, 3), holidays));
        }

        @Test
        @DisplayName("土曜日は非営業日")
        void saturdayIsNotBusinessDay() {
            assertFalse(checker.isBusinessDay(LocalDate.of(2025, 1, 4), holidays));
        }

        @Test
        @DisplayName("日曜日は非営業日")
        void sundayIsNotBusinessDay() {
            assertFalse(checker.isBusinessDay(LocalDate.of(2025, 1, 5), holidays));
        }

        @Test
        @DisplayName("祝日（平日）は非営業日")
        void holidayOnWeekdayIsNotBusinessDay() {
            assertFalse(checker.isBusinessDay(LocalDate.of(2025, 1, 1), holidays));
        }

        @Test
        @DisplayName("祝日リストにない平日は営業日")
        void nonHolidayWeekdayIsBusinessDay() {
            assertTrue(checker.isBusinessDay(LocalDate.of(2025, 1, 2), holidays));
        }

        @Test
        @DisplayName("祝日リストが空なら平日は全て営業日")
        void emptyHolidayListAllWeekdaysAreBusinessDays() {
            assertTrue(checker.isBusinessDay(LocalDate.of(2025, 1, 1), Collections.emptyList()));
        }
    }

    @Nested
    @DisplayName("countBusinessDays - 営業日数カウント")
    class CountBusinessDays {

        private final List<LocalDate> holidays = List.of(
                LocalDate.of(2025, 1, 1)
        );

        @Test
        @DisplayName("1週間の営業日数（祝日なし）")
        void oneWeekNoHolidays() {
            // 2025-01-06（月）〜 2025-01-10（金）= 5営業日
            int count = checker.countBusinessDays(
                    LocalDate.of(2025, 1, 6), LocalDate.of(2025, 1, 10), Collections.emptyList());
            assertEquals(5, count);
        }

        @Test
        @DisplayName("週末を含む1週間")
        void fullWeekWithWeekend() {
            // 2025-01-06（月）〜 2025-01-12（日）= 5営業日
            int count = checker.countBusinessDays(
                    LocalDate.of(2025, 1, 6), LocalDate.of(2025, 1, 12), Collections.emptyList());
            assertEquals(5, count);
        }

        @Test
        @DisplayName("祝日を含む期間")
        void periodWithHoliday() {
            // 2024-12-29（日）〜 2025-01-03（金）、1/1が祝日
            // 12/29(日)→休, 12/30(月)→営, 12/31(火)→営, 1/1(水・祝)→休, 1/2(木)→営, 1/3(金)→営
            // 営業日 = 4日
            int count = checker.countBusinessDays(
                    LocalDate.of(2024, 12, 29), LocalDate.of(2025, 1, 3), holidays);
            assertEquals(4, count);
        }

        @Test
        @DisplayName("同日の場合は1日（営業日なら）")
        void sameDayBusiness() {
            int count = checker.countBusinessDays(
                    LocalDate.of(2025, 1, 6), LocalDate.of(2025, 1, 6), Collections.emptyList());
            assertEquals(1, count);
        }

        @Test
        @DisplayName("同日が休日なら0日")
        void sameDayWeekend() {
            int count = checker.countBusinessDays(
                    LocalDate.of(2025, 1, 4), LocalDate.of(2025, 1, 4), Collections.emptyList());
            assertEquals(0, count);
        }

        @Test
        @DisplayName("開始日が終了日より後は例外")
        void invalidRangeThrows() {
            assertThrows(IllegalArgumentException.class, () ->
                    checker.countBusinessDays(
                            LocalDate.of(2025, 1, 10), LocalDate.of(2025, 1, 1), Collections.emptyList()));
        }
    }

    @Nested
    @DisplayName("categorizePeriod - 期間カテゴリ分類")
    class CategorizePeriod {

        @Test
        @DisplayName("0日以下は例外")
        void zeroDaysThrows() {
            assertThrows(IllegalArgumentException.class, () -> checker.categorizePeriod(0));
        }

        @Test
        @DisplayName("負の日数は例外")
        void negativeDaysThrows() {
            assertThrows(IllegalArgumentException.class, () -> checker.categorizePeriod(-1));
        }

        @Test
        @DisplayName("1日はSHORT - 下限境界値")
        void oneDayIsShort() {
            assertEquals(PeriodCategory.SHORT, checker.categorizePeriod(1));
        }

        @Test
        @DisplayName("3日はSHORT - 上限境界値")
        void threeDaysIsShort() {
            assertEquals(PeriodCategory.SHORT, checker.categorizePeriod(3));
        }

        @Test
        @DisplayName("4日はMEDIUM - 下限境界値")
        void fourDaysIsMedium() {
            assertEquals(PeriodCategory.MEDIUM, checker.categorizePeriod(4));
        }

        @Test
        @DisplayName("7日はMEDIUM - 上限境界値")
        void sevenDaysIsMedium() {
            assertEquals(PeriodCategory.MEDIUM, checker.categorizePeriod(7));
        }

        @Test
        @DisplayName("8日はLONG - 下限境界値")
        void eightDaysIsLong() {
            assertEquals(PeriodCategory.LONG, checker.categorizePeriod(8));
        }

        @Test
        @DisplayName("14日はLONG - 上限境界値")
        void fourteenDaysIsLong() {
            assertEquals(PeriodCategory.LONG, checker.categorizePeriod(14));
        }

        @Test
        @DisplayName("15日はEXTENDED - 下限境界値")
        void fifteenDaysIsExtended() {
            assertEquals(PeriodCategory.EXTENDED, checker.categorizePeriod(15));
        }

        @Test
        @DisplayName("100日はEXTENDED")
        void hundredDaysIsExtended() {
            assertEquals(PeriodCategory.EXTENDED, checker.categorizePeriod(100));
        }
    }

    @Nested
    @DisplayName("isWithinBusinessHours - 営業時間判定")
    class IsWithinBusinessHours {

        @Test
        @DisplayName("9:00は営業時間内 - 開始境界値")
        void nineAmIsWithin() {
            assertTrue(checker.isWithinBusinessHours(LocalTime.of(9, 0)));
        }

        @Test
        @DisplayName("8:59は営業時間外 - 開始境界値の直前")
        void beforeNineAmIsOutside() {
            assertFalse(checker.isWithinBusinessHours(LocalTime.of(8, 59)));
        }

        @Test
        @DisplayName("17:29は営業時間内 - 終了境界値の直前")
        void beforeEndIsWithin() {
            assertTrue(checker.isWithinBusinessHours(LocalTime.of(17, 29)));
        }

        @Test
        @DisplayName("17:30は営業時間外 - 終了境界値")
        void endTimeIsOutside() {
            assertFalse(checker.isWithinBusinessHours(LocalTime.of(17, 30)));
        }

        @Test
        @DisplayName("12:00は営業時間内")
        void noonIsWithin() {
            assertTrue(checker.isWithinBusinessHours(LocalTime.of(12, 0)));
        }

        @Test
        @DisplayName("0:00は営業時間外")
        void midnightIsOutside() {
            assertFalse(checker.isWithinBusinessHours(LocalTime.of(0, 0)));
        }

        @Test
        @DisplayName("23:59は営業時間外")
        void lateNightIsOutside() {
            assertFalse(checker.isWithinBusinessHours(LocalTime.of(23, 59)));
        }
    }
}
