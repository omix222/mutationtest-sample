package com.example.mutation;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 予約システム（状態管理 + 複合条件 + コレクション操作）。
 *
 * ミューテーションテストで学べるポイント:
 * - 論理演算子変異 (&&→||): 複合条件の判定
 * - void呼出削除変異: 状態変更メソッドの副作用
 * - コレクション操作変異: List/Map の追加・削除
 * - 状態遷移変異: enum ステータスの変更
 */
public class BookingSystem {

    private final Map<String, Booking> bookings = new HashMap<>();
    private final int capacity;
    private int currentCount;
    private int nextId = 1;

    public BookingSystem(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("容量は1以上である必要があります");
        }
        this.capacity = capacity;
        this.currentCount = 0;
    }

    /**
     * 予約を作成する。
     *
     * 条件: (空き枠あり) && (人数 > 0) && (会員 || !ピーク時)
     * - 非会員はピーク時に予約不可
     */
    public BookingResult book(String guestName, int numberOfGuests, boolean isMember, boolean isPeakSeason) {
        if (guestName == null || guestName.isBlank()) {
            return new BookingResult(false, null, "ゲスト名が未入力です");
        }

        if (numberOfGuests <= 0) {
            return new BookingResult(false, null, "人数は1名以上である必要があります");
        }

        if (currentCount + numberOfGuests > capacity) {
            return new BookingResult(false, null, "空き枠が不足しています");
        }

        if (!isMember && isPeakSeason) {
            return new BookingResult(false, null, "ピーク時は会員のみ予約可能です");
        }

        String bookingId = "BK-" + nextId++;
        Booking booking = new Booking(bookingId, guestName, numberOfGuests, BookingStatus.CONFIRMED);
        bookings.put(bookingId, booking);
        currentCount += numberOfGuests;

        return new BookingResult(true, bookingId, "予約が完了しました");
    }

    /**
     * 予約をキャンセルする。
     *
     * @return キャンセルが成功した場合 true
     */
    public boolean cancel(String bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            return false;
        }

        if (booking.status() == BookingStatus.CANCELLED) {
            return false;
        }

        Booking cancelled = new Booking(
                booking.id(), booking.guestName(), booking.numberOfGuests(), BookingStatus.CANCELLED);
        bookings.put(bookingId, cancelled);
        currentCount -= booking.numberOfGuests();

        return true;
    }

    /**
     * 予約を検索する。
     *
     * @return 予約が見つからない場合は null
     */
    public Booking findBooking(String bookingId) {
        return bookings.get(bookingId);
    }

    /**
     * 利用可能な残り枠数を返す。
     */
    public int getAvailableCapacity() {
        return capacity - currentCount;
    }

    /**
     * アクティブ（キャンセルされていない）な予約の一覧を返す。
     */
    public List<Booking> getActiveBookings() {
        return bookings.values().stream()
                .filter(b -> b.status() != BookingStatus.CANCELLED)
                .collect(Collectors.toList());
    }

    /**
     * 予約の総件数（キャンセル含む）を返す。
     */
    public int getTotalBookingCount() {
        return bookings.size();
    }

    public enum BookingStatus {
        CONFIRMED, CANCELLED
    }

    public record Booking(String id, String guestName, int numberOfGuests, BookingStatus status) {
    }

    public record BookingResult(boolean success, String bookingId, String message) {
    }
}
