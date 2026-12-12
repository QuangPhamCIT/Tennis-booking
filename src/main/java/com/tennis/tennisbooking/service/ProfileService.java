package com.tennis.tennisbooking.service;

import com.tennis.tennisbooking.dto.ProfileForm;
import com.tennis.tennisbooking.entity.User;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

/**
 * Service quản lý hồ sơ cá nhân: xem/cập nhật thông tin và đổi mật khẩu.
 *
 * <p>Nhờ cập nhật trong giao dịch, việc thay đổi thuộc tính của thực thể {@link User}
 * đã được quản lý (managed) sẽ tự động được JPA ghi xuống CSDL khi kết thúc giao dịch
 * (cơ chế dirty checking) mà không cần gọi {@code save} tường minh.</p>
 */
@Service
@Transactional
public class ProfileService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public ProfileService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	/** Lấy thông tin hồ sơ hiện tại để hiển thị lên form. */
	@Transactional(readOnly = true)
	public ProfileForm getProfile(String username) {
		return ProfileForm.from(findUser(username));
	}

	/**
	 * Cập nhật họ tên và số điện thoại của người dùng hiện tại.
	 * (Không gọi save: dirty checking tự lưu khi commit giao dịch.)
	 */
	public void update(String username, ProfileForm form) {
		User user = findUser(username);
		user.setFullName(form.getFullName().trim());
		user.setPhone(form.getPhone() == null || form.getPhone().isBlank() ? null : form.getPhone().trim());
	}

	/**
	 * Đổi mật khẩu sau khi xác thực mật khẩu hiện tại.
	 *
	 * @param currentPassword mật khẩu hiện tại (so khớp với bản băm đang lưu)
	 * @param newPassword     mật khẩu mới
	 * @throws BusinessException nếu mật khẩu hiện tại sai, hoặc mật khẩu mới vượt 72 byte UTF-8
	 */
	public void changePassword(String username, String currentPassword, String newPassword) {
		User user = findUser(username);
		if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
			throw new BusinessException("Mật khẩu hiện tại không đúng");
		}
		// BCrypt chỉ xử lý tối đa 72 byte; chặn sớm để tránh mật khẩu bị cắt ngầm
		if (newPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new BusinessException("Mật khẩu mới không được vượt quá 72 byte khi mã hóa UTF-8");
		}
		user.setPassword(passwordEncoder.encode(newPassword));
	}

	/** Tìm người dùng theo tên đăng nhập hoặc ném ngoại lệ nghiệp vụ nếu không có. */
	private User findUser(String username) {
		return userRepository.findByUsername(username)
				.orElseThrow(() -> new BusinessException("Không tìm thấy người dùng"));
	}
}
