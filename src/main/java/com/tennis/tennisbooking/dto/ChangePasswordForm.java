package com.tennis.tennisbooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO cho form Đổi mật khẩu (mật khẩu hiện tại và mật khẩu mới).
 */
public class ChangePasswordForm {

	/** Mật khẩu hiện tại: bắt buộc, dùng để xác thực trước khi đổi. */
	@NotBlank(message = "Vui lòng nhập mật khẩu hiện tại")
	private String currentPassword;

	/** Mật khẩu mới: 6–72 ký tự. */
	@NotBlank(message = "Vui lòng nhập mật khẩu mới")
	@Size(min = 6, max = 72, message = "Mật khẩu từ 6 đến 72 ký tự")
	private String newPassword;

	// ----- Getter/Setter -----

	public String getCurrentPassword() {
		return currentPassword;
	}

	public void setCurrentPassword(String currentPassword) {
		this.currentPassword = currentPassword;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}
}
