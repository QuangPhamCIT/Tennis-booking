package com.tennis.tennisbooking.enums;

/**
 * Vai trò của người dùng trong hệ thống, quyết định quyền truy cập.
 */
public enum Role {
	/** Khách hàng: đặt sân, xem và hủy đơn của chính mình. */
	CUSTOMER,
	/** Quản trị viên: quản lý sân, khung giờ và duyệt/từ chối đơn đặt. */
	ADMIN
}
