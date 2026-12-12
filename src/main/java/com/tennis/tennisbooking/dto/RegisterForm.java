package com.tennis.tennisbooking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTO nhận dữ liệu từ form Đăng ký tài khoản khách hàng.
 *
 * <p>Các annotation của Bean Validation ({@code @NotBlank}, {@code @Size},
 * {@code @Pattern}) mô tả ràng buộc đầu vào; khi controller đánh dấu {@code @Valid},
 * Spring tự kiểm tra và trả về thông báo lỗi tiếng Việt kèm theo nếu vi phạm.</p>
 */
public class RegisterForm {

	/** Tên đăng nhập: 4–50 ký tự, chỉ gồm chữ, số, dấu chấm và gạch dưới. */
	@NotBlank(message = "Vui lòng nhập tên đăng nhập")
	@Size(min = 4, max = 50, message = "Tên đăng nhập từ 4 đến 50 ký tự")
	@Pattern(regexp = "[A-Za-z0-9_.]*", message = "Tên đăng nhập chỉ gồm chữ, số, dấu chấm và gạch dưới")
	private String username;

	/** Mật khẩu: 6–72 ký tự (72 là giới hạn của thuật toán BCrypt). */
	@NotBlank(message = "Vui lòng nhập mật khẩu")
	@Size(min = 6, max = 72, message = "Mật khẩu từ 6 đến 72 ký tự")
	private String password;

	/** Họ tên: bắt buộc, tối đa 100 ký tự. */
	@NotBlank(message = "Vui lòng nhập họ tên")
	@Size(max = 100, message = "Họ tên tối đa 100 ký tự")
	private String fullName;

	/** Số điện thoại: để trống, hoặc 8–20 ký tự số/khoảng trắng/dấu cộng. */
	@Pattern(regexp = "|[0-9+ ]{8,20}", message = "Số điện thoại không hợp lệ")
	private String phone;

	// ----- Getter/Setter -----

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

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
