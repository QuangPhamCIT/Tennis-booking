package com.tennis.tennisbooking.service;

import com.tennis.tennisbooking.dto.RegisterForm;
import com.tennis.tennisbooking.entity.User;
import com.tennis.tennisbooking.enums.Role;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service xử lý nghiệp vụ liên quan đến tài khoản người dùng: đăng ký khách hàng,
 * tra cứu id/vai trò theo tên đăng nhập, và tạo tài khoản admin.
 *
 * <p>{@code @Transactional} ở cấp lớp: mỗi phương thức chạy trong một giao dịch;
 * các phương thức chỉ đọc được đánh dấu {@code readOnly = true} để tối ưu.</p>
 */
@Service
@Transactional
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	/**
	 * Đăng ký một khách hàng mới.
	 *
	 * <p>Chuẩn hóa dữ liệu (trim), kiểm tra trùng tên đăng nhập, mã hóa mật khẩu bằng
	 * BCrypt rồi lưu với vai trò {@link Role#CUSTOMER}.</p>
	 *
	 * @param form dữ liệu đăng ký đã qua kiểm tra ràng buộc
	 * @return người dùng vừa tạo
	 * @throws BusinessException nếu tên đăng nhập đã tồn tại
	 */
	public User registerCustomer(RegisterForm form) {
		String username = form.getUsername().trim();
		if (userRepository.existsByUsername(username)) {
			throw new BusinessException("Tên đăng nhập đã tồn tại");
		}
		// Chuẩn hóa số điện thoại: rỗng -> null để lưu nhất quán
		String phone = form.getPhone() == null || form.getPhone().isBlank() ? null : form.getPhone().trim();
		return userRepository.save(new User(username, passwordEncoder.encode(form.getPassword()),
				form.getFullName().trim(), phone, Role.CUSTOMER));
	}

	/**
	 * Lấy id người dùng theo tên đăng nhập (dùng để gắn người đặt vào đơn).
	 *
	 * @throws BusinessException nếu không tìm thấy người dùng
	 */
	@Transactional(readOnly = true)
	public Long getIdByUsername(String username) {
		return userRepository.findByUsername(username)
				.orElseThrow(() -> new BusinessException("Không tìm thấy người dùng")).getId();
	}

	/**
	 * Lấy vai trò người dùng theo tên đăng nhập (dùng để áp quy tắc theo vai trò).
	 *
	 * @throws BusinessException nếu không tìm thấy người dùng
	 */
	@Transactional(readOnly = true)
	public Role getRoleByUsername(String username) {
		return userRepository.findByUsername(username)
				.orElseThrow(() -> new BusinessException("Không tìm thấy người dùng")).getRole();
	}

	/**
	 * Tạo tài khoản admin nếu chưa tồn tại (idempotent).
	 *
	 * <p>Nếu đã có tài khoản cùng tên thì trả về tài khoản đó, không tạo trùng.
	 * Được {@link com.tennis.tennisbooking.config.AdminInitializer} gọi lúc khởi động.</p>
	 */
	public User createAdminIfMissing(String username, String rawPassword, String fullName) {
		return userRepository.findByUsername(username).orElseGet(() -> userRepository.save(
				new User(username, passwordEncoder.encode(rawPassword), fullName, null, Role.ADMIN)));
	}
}
