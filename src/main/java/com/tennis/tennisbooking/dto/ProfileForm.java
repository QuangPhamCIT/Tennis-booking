package com.tennis.tennisbooking.dto;

import com.tennis.tennisbooking.entity.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO cho form Cập nhật thông tin cá nhân (họ tên, số điện thoại).
 */
public class ProfileForm {

	/** Họ tên: bắt buộc, tối đa 100 ký tự. */
	@NotBlank(message = "Vui lòng nhập họ tên")
	@Size(max = 100, message = "Họ tên tối đa 100 ký tự")
	private String fullName;

	/** Số điện thoại: để trống hoặc 8–20 ký tự hợp lệ. */
	@Pattern(regexp = "|[0-9+ ]{8,20}", message = "Số điện thoại không hợp lệ")
	private String phone;

	/**
	 * Tạo form từ một {@link User} có sẵn để đổ dữ liệu lên màn hình chỉnh sửa.
	 *
	 * @param user người dùng nguồn
	 * @return form đã điền sẵn họ tên và số điện thoại
	 */
	public static ProfileForm from(User user) {
		ProfileForm form = new ProfileForm();
		form.fullName = user.getFullName();
		form.phone = user.getPhone();
		return form;
	}

	// ----- Getter/Setter -----

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}
}
