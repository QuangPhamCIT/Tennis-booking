package com.tennis.tennisbooking.enums;

/**
 * Trạng thái của một đơn đặt sân (lưu xuống CSDL dưới dạng chuỗi).
 */
public enum BookingStatus {
	/** Chờ duyệt: khách vừa đặt, đang đợi quản trị viên xử lý. */
	PENDING,
	/** Đã duyệt: quản trị viên chấp nhận đơn. */
	APPROVED,
	/** Bị từ chối: quản trị viên từ chối đơn. */
	REJECTED,
	/** Đã hủy: khách hàng (hoặc admin) hủy đơn. */
	CANCELLED
}
