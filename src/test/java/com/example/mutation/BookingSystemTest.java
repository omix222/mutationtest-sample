package com.example.mutation;

import com.example.mutation.BookingSystem.Booking;
import com.example.mutation.BookingSystem.BookingResult;
import com.example.mutation.BookingSystem.BookingStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BookingSystem のテスト。
 * 状態遷移・論理演算子変異・コレクション操作変異を意識。
 */
class BookingSystemTest {

    private BookingSystem system;

    @BeforeEach
    void setUp() {
        system = new BookingSystem(10);
    }

    @Nested
    @DisplayName("コンストラクタ")
    class Constructor {

        @Test
        @DisplayName("容量0以下は例外")
        void zeroCapacityThrows() {
            assertThrows(IllegalArgumentException.class, () -> new BookingSystem(0));
        }

        @Test
        @DisplayName("負の容量は例外")
        void negativeCapacityThrows() {
            assertThrows(IllegalArgumentException.class, () -> new BookingSystem(-1));
        }

        @Test
        @DisplayName("容量1は正常")
        void capacityOneIsValid() {
            BookingSystem s = new BookingSystem(1);
            assertEquals(1, s.getAvailableCapacity());
        }
    }

    @Nested
    @DisplayName("book - 予約作成")
    class Book {

        @Test
        @DisplayName("正常な予約")
        void successfulBooking() {
            BookingResult result = system.book("田中", 2, true, false);

            assertTrue(result.success());
            assertNotNull(result.bookingId());
            assertEquals("予約が完了しました", result.message());
        }

        @Test
        @DisplayName("予約IDが生成される")
        void bookingIdIsGenerated() {
            BookingResult result = system.book("田中", 1, true, false);
            assertTrue(result.bookingId().startsWith("BK-"));
        }

        @Test
        @DisplayName("連続予約でIDが異なる")
        void consecutiveBookingsHaveDifferentIds() {
            BookingResult first = system.book("田中", 1, true, false);
            BookingResult second = system.book("鈴木", 1, true, false);

            assertNotEquals(first.bookingId(), second.bookingId());
        }

        @Test
        @DisplayName("ゲスト名がnullは失敗")
        void nullGuestNameFails() {
            BookingResult result = system.book(null, 2, true, false);
            assertFalse(result.success());
            assertNull(result.bookingId());
        }

        @Test
        @DisplayName("ゲスト名が空白は失敗")
        void blankGuestNameFails() {
            BookingResult result = system.book("  ", 2, true, false);
            assertFalse(result.success());
        }

        @Test
        @DisplayName("人数0は失敗")
        void zeroGuestsFails() {
            BookingResult result = system.book("田中", 0, true, false);
            assertFalse(result.success());
        }

        @Test
        @DisplayName("負の人数は失敗")
        void negativeGuestsFails() {
            BookingResult result = system.book("田中", -1, true, false);
            assertFalse(result.success());
        }

        @Test
        @DisplayName("人数1は成功 - 境界値")
        void oneGuestSucceeds() {
            BookingResult result = system.book("田中", 1, true, false);
            assertTrue(result.success());
        }

        @Test
        @DisplayName("容量ちょうどは成功 - 境界値")
        void exactCapacitySucceeds() {
            BookingResult result = system.book("田中", 10, true, false);
            assertTrue(result.success());
        }

        @Test
        @DisplayName("容量超過は失敗 - 境界値")
        void overCapacityFails() {
            BookingResult result = system.book("田中", 11, true, false);
            assertFalse(result.success());
            assertTrue(result.message().contains("空き枠"));
        }

        @Test
        @DisplayName("累積で容量超過は失敗")
        void cumulativeOverCapacityFails() {
            system.book("田中", 8, true, false);
            BookingResult result = system.book("鈴木", 3, true, false);
            assertFalse(result.success());
        }

        @Test
        @DisplayName("累積で容量ちょうどは成功")
        void cumulativeExactCapacitySucceeds() {
            system.book("田中", 8, true, false);
            BookingResult result = system.book("鈴木", 2, true, false);
            assertTrue(result.success());
        }

        // --- 論理演算子変異 (&&→||) の検出テスト ---

        @Test
        @DisplayName("会員 + ピーク時 = 予約可能")
        void memberInPeakSeasonCanBook() {
            BookingResult result = system.book("田中", 1, true, true);
            assertTrue(result.success());
        }

        @Test
        @DisplayName("非会員 + 非ピーク時 = 予約可能")
        void nonMemberInOffPeakCanBook() {
            BookingResult result = system.book("田中", 1, false, false);
            assertTrue(result.success());
        }

        @Test
        @DisplayName("非会員 + ピーク時 = 予約不可")
        void nonMemberInPeakSeasonCannotBook() {
            BookingResult result = system.book("田中", 1, false, true);
            assertFalse(result.success());
            assertTrue(result.message().contains("会員のみ"));
        }

        @Test
        @DisplayName("会員 + 非ピーク時 = 予約可能")
        void memberInOffPeakCanBook() {
            BookingResult result = system.book("田中", 1, true, false);
            assertTrue(result.success());
        }

        @Test
        @DisplayName("予約後に空き枠が減る")
        void capacityDecreasesAfterBooking() {
            assertEquals(10, system.getAvailableCapacity());
            system.book("田中", 3, true, false);
            assertEquals(7, system.getAvailableCapacity());
        }
    }

    @Nested
    @DisplayName("cancel - 予約キャンセル")
    class Cancel {

        @Test
        @DisplayName("正常なキャンセル")
        void successfulCancel() {
            BookingResult booked = system.book("田中", 3, true, false);
            boolean cancelled = system.cancel(booked.bookingId());
            assertTrue(cancelled);
        }

        @Test
        @DisplayName("存在しない予約IDはキャンセル失敗")
        void cancelNonExistentFails() {
            assertFalse(system.cancel("BK-999"));
        }

        @Test
        @DisplayName("既にキャンセル済みは再キャンセル失敗")
        void cancelAlreadyCancelledFails() {
            BookingResult booked = system.book("田中", 3, true, false);
            system.cancel(booked.bookingId());
            assertFalse(system.cancel(booked.bookingId()));
        }

        @Test
        @DisplayName("キャンセル後にステータスがCANCELLEDになる")
        void statusChangesToCancelled() {
            BookingResult booked = system.book("田中", 3, true, false);
            system.cancel(booked.bookingId());
            Booking booking = system.findBooking(booked.bookingId());
            assertEquals(BookingStatus.CANCELLED, booking.status());
        }

        @Test
        @DisplayName("キャンセル後に空き枠が戻る")
        void capacityRestoresAfterCancel() {
            BookingResult booked = system.book("田中", 3, true, false);
            assertEquals(7, system.getAvailableCapacity());
            system.cancel(booked.bookingId());
            assertEquals(10, system.getAvailableCapacity());
        }

        @Test
        @DisplayName("キャンセル後に再予約可能")
        void canBookAfterCancel() {
            BookingResult first = system.book("田中", 10, true, false);
            system.cancel(first.bookingId());

            BookingResult second = system.book("鈴木", 10, true, false);
            assertTrue(second.success());
        }
    }

    @Nested
    @DisplayName("findBooking - 予約検索")
    class FindBooking {

        @Test
        @DisplayName("存在する予約を検索")
        void findExistingBooking() {
            BookingResult booked = system.book("田中", 2, true, false);
            Booking found = system.findBooking(booked.bookingId());

            assertNotNull(found);
            assertEquals("田中", found.guestName());
            assertEquals(2, found.numberOfGuests());
            assertEquals(BookingStatus.CONFIRMED, found.status());
        }

        @Test
        @DisplayName("存在しない予約はnull")
        void findNonExistentReturnsNull() {
            assertNull(system.findBooking("BK-999"));
        }
    }

    @Nested
    @DisplayName("getActiveBookings - アクティブ予約一覧")
    class GetActiveBookings {

        @Test
        @DisplayName("予約なしは空リスト")
        void emptyWhenNoBookings() {
            assertTrue(system.getActiveBookings().isEmpty());
        }

        @Test
        @DisplayName("アクティブな予約のみ返す")
        void returnsOnlyActiveBookings() {
            BookingResult first = system.book("田中", 1, true, false);
            system.book("鈴木", 1, true, false);
            system.cancel(first.bookingId());

            List<Booking> active = system.getActiveBookings();
            assertEquals(1, active.size());
            assertEquals("鈴木", active.get(0).guestName());
        }

        @Test
        @DisplayName("全てキャンセルなら空リスト")
        void emptyWhenAllCancelled() {
            BookingResult booked = system.book("田中", 1, true, false);
            system.cancel(booked.bookingId());

            assertTrue(system.getActiveBookings().isEmpty());
        }
    }

    @Nested
    @DisplayName("getTotalBookingCount - 予約総件数")
    class GetTotalBookingCount {

        @Test
        @DisplayName("初期値は0")
        void initialCountIsZero() {
            assertEquals(0, system.getTotalBookingCount());
        }

        @Test
        @DisplayName("予約するとカウントが増える")
        void countIncreasesWithBooking() {
            system.book("田中", 1, true, false);
            assertEquals(1, system.getTotalBookingCount());
        }

        @Test
        @DisplayName("キャンセルしても総件数は減らない")
        void countDoesNotDecreaseWithCancel() {
            BookingResult booked = system.book("田中", 1, true, false);
            system.cancel(booked.bookingId());
            assertEquals(1, system.getTotalBookingCount());
        }
    }
}
