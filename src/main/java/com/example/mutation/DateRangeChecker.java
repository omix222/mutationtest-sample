package com.example.mutation;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * 日付範囲チェッカー（複雑な境界条件 + enum）。
 *
 * ミューテーションテストで学べるポイント:
 * - 条件境界変異の複合: < → <=, > → >= の組合せ
 * - enum 返り値変異: 区分の返り値入れ替え
 * - 否定条件変異のネスト: ! の追加・削除
 */
public class DateRangeChecker {

    private static final LocalTime BUSINESS_START = LocalTime.of(9, 0);
    private static final LocalTime BUSINESS_END = LocalTime.of(17, 30);

    public enum PeriodCategory {
        SHORT, MEDIUM, LONG, EXTENDED
    }

    /**
     * 2つの期間が重複しているかを判定する。
     * 重複条件: !(end1 < start2 || end2 < start1)
     */
    public boolean isOverlapping(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        if (start1.isAfter(end1) || start2.isAfter(end2)) {
            throw new IllegalArgumentException("開始日は終了日以前である必要があります");
        }
        return !(end1.isBefore(start2) || end2.isBefore(start1));
    }

    /**
     * 指定日が営業日かどうかを判定する。
     * 営業日: 曜日が月〜金 && 祝日リストに含まれない
     */
    public boolean isBusinessDay(LocalDate date, List<LocalDate> holidays) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            return false;
        }
        return !holidays.contains(date);
    }

    /**
     * 指定期間内の営業日数をカウントする（from と to の両端を含む）。
     */
    public int countBusinessDays(LocalDate from, LocalDate to, List<LocalDate> holidays) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("開始日は終了日以前である必要があります");
        }

        int count = 0;
        LocalDate current = from;
        while (!current.isAfter(to)) {
            if (isBusinessDay(current, holidays)) {
                count++;
            }
            current = current.plusDays(1);
        }
        return count;
    }

    /**
     * 日数に応じた期間カテゴリを返す。
     * - 1〜3日: SHORT
     * - 4〜7日: MEDIUM
     * - 8〜14日: LONG
     * - 15日以上: EXTENDED
     * - 0以下: IllegalArgumentException
     */
    public PeriodCategory categorizePeriod(long days) {
        if (days <= 0) {
            throw new IllegalArgumentException("日数は1以上である必要があります");
        }
        if (days <= 3) {
            return PeriodCategory.SHORT;
        }
        if (days <= 7) {
            return PeriodCategory.MEDIUM;
        }
        if (days <= 14) {
            return PeriodCategory.LONG;
        }
        return PeriodCategory.EXTENDED;
    }

    /**
     * 指定時刻が営業時間内かどうかを判定する。
     * 営業時間: 09:00 <= time < 17:30
     */
    public boolean isWithinBusinessHours(LocalTime time) {
        return !time.isBefore(BUSINESS_START) && time.isBefore(BUSINESS_END);
    }
}
