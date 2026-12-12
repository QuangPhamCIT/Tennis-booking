package com.tennis.tennisbooking.dto;

import com.tennis.tennisbooking.entity.Booking;

/**
 * DTO (chỉ đọc) bọc một {@link Booking} kèm các cờ trạng thái đã tính sẵn cho giao diện.
 *
 * <p>Việc tính "có hủy được không" và "đã hết hạn chưa" phụ thuộc thời điểm hiện tại,
 * nên được tính một lần ở tầng service rồi gói vào đây, giúp trang JSP chỉ việc hiển thị
 * mà không chứa logic nghiệp vụ.</p>
 */
public class BookingView {

	/** Đơn đặt sân gốc. */
	private final Booking booking;
	/** {@code true} nếu đơn đang có thể hủy (đúng trạng thái và còn trong hạn hủy). */
	private final boolean cancellable;
	/** {@code true} nếu đơn chờ duyệt nhưng đã qua giờ chơi (hết hạn). */
	private final boolean expired;

	public BookingView(Booking booking, boolean cancellable, boolean expired) {
		this.booking = booking;
		this.cancellable = cancellable;
		this.expired = expired;
	}

	public Booking getBooking() {
		return booking;
	}

	public boolean isCancellable() {
		return cancellable;
	}

	public boolean isExpired() {
		return expired;
	}
}
