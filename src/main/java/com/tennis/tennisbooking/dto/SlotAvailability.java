package com.tennis.tennisbooking.dto;

import com.tennis.tennisbooking.entity.TimeSlot;

/**
 * DTO (chỉ đọc) mô tả tình trạng còn trống của một khung giờ đối với một sân/ngày.
 *
 * <p>Dùng để hiển thị lưới chọn giờ ở trang chi tiết sân: mỗi khung giờ kèm cờ
 * {@code available} và lý do không đặt được ({@code reason}) nếu có (đã qua giờ,
 * đã có người đặt, phải đặt trước 2 tiếng...).</p>
 */
public class SlotAvailability {

	/** Khung giờ tương ứng. */
	private final TimeSlot slot;
	/** {@code true} nếu khung giờ còn đặt được. */
	private final boolean available;
	/** Lý do không đặt được (null khi còn trống). */
	private final String reason;

	public SlotAvailability(TimeSlot slot, boolean available, String reason) {
		this.slot = slot;
		this.available = available;
		this.reason = reason;
	}

	public TimeSlot getSlot() {
		return slot;
	}

	public boolean isAvailable() {
		return available;
	}

	public String getReason() {
		return reason;
	}
}
