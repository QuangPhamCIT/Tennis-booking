package com.tennis.tennisbooking.enums;

/**
 * Bộ lọc trạng thái đơn đặt sân dùng cho màn hình tra cứu (của khách và của admin).
 *
 * <p>Khác với {@link BookingStatus}, enum này tách riêng trường hợp {@link #EXPIRED}
 * (đơn còn ở trạng thái PENDING nhưng đã qua giờ chơi) để hiển thị như một nhóm riêng,
 * dù về bản chất trong CSDL nó vẫn mang trạng thái {@code PENDING}. Mỗi phần tử ánh xạ
 * tới một {@link BookingStatus} nền để phục vụ truy vấn/so khớp.</p>
 */
public enum BookingFilter {
	PENDING(BookingStatus.PENDING),
	APPROVED(BookingStatus.APPROVED),
	REJECTED(BookingStatus.REJECTED),
	CANCELLED(BookingStatus.CANCELLED),
	/** Đơn chờ duyệt nhưng đã quá giờ chơi (ánh xạ nền là PENDING). */
	EXPIRED(BookingStatus.PENDING);

	/** Trạng thái CSDL tương ứng với bộ lọc này. */
	private final BookingStatus bookingStatus;

	BookingFilter(BookingStatus bookingStatus) {
		this.bookingStatus = bookingStatus;
	}

	/** @return trạng thái {@link BookingStatus} nền của bộ lọc. */
	public BookingStatus getBookingStatus() {
		return bookingStatus;
	}
}
