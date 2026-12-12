package com.tennis.tennisbooking.entity;

import com.tennis.tennisbooking.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Thực thể Người dùng — ánh xạ tới bảng {@code users}.
 *
 * <p>Đại diện cho cả khách hàng và quản trị viên (phân biệt qua trường {@link #role}).
 * Tên đăng nhập là duy nhất (ràng buộc {@code uk_users_username}). Mật khẩu luôn lưu
 * dưới dạng băm BCrypt, không lưu dạng rõ.</p>
 */
@Entity
@Table(name = "users", uniqueConstraints = {
		@UniqueConstraint(name = "uk_users_username", columnNames = "username")
})
public class User {

	/** Khóa chính, tự tăng. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Tên đăng nhập, duy nhất, tối đa 50 ký tự. */
	@Column(nullable = false, length = 50)
	private String username;

	/** Mật khẩu đã băm BCrypt (độ dài chuỗi băm ~60 ký tự, để 255 cho an toàn). */
	@Column(nullable = false, length = 255)
	private String password;

	/** Họ tên đầy đủ, cột {@code full_name}. */
	@Column(name = "full_name", nullable = false, length = 100)
	private String fullName;

	/** Số điện thoại (có thể để trống). */
	@Column(length = 20)
	private String phone;

	/** Vai trò (CUSTOMER/ADMIN), lưu dạng chuỗi. */
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Role role;

	/** Hàm dựng không tham số — JPA yêu cầu; để {@code protected} tránh dùng ngoài ý muốn. */
	protected User() {
	}

	/**
	 * Tạo người dùng mới.
	 *
	 * @param username tên đăng nhập
	 * @param password mật khẩu ĐÃ được băm (không truyền mật khẩu rõ)
	 * @param fullName họ tên
	 * @param phone    số điện thoại (có thể null)
	 * @param role     vai trò
	 */
	public User(String username, String password, String fullName, String phone, Role role) {
		this.username = username;
		this.password = password;
		this.fullName = fullName;
		this.phone = phone;
		this.role = role;
	}

	// ----- Getter/Setter truy cập các thuộc tính -----

	public Long getId() {
		return id;
	}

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

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}
}
