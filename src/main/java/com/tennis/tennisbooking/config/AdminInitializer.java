package com.tennis.tennisbooking.config;

import com.tennis.tennisbooking.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Khởi tạo tài khoản quản trị (admin) lúc ứng dụng khởi động.
 *
 * <p>Chỉ tạo khi biến môi trường / cấu hình {@code app.admin.password} được đặt
 * (khác rỗng). Nhờ vậy mật khẩu admin không bị ghi cứng trong mã nguồn mà lấy từ
 * biến môi trường khi triển khai. Việc tạo được ủy quyền cho
 * {@link UserService#createAdminIfMissing}, bảo đảm chỉ tạo khi tài khoản chưa tồn tại.</p>
 *
 * <p>{@link ApplicationRunner} là cơ chế của Spring Boot để chạy một đoạn mã
 * ngay sau khi context đã sẵn sàng.</p>
 */
@Component
public class AdminInitializer implements ApplicationRunner {

	private final UserService userService;
	/** Tên đăng nhập admin, lấy từ cấu hình {@code app.admin.username}, mặc định "admin". */
	private final String username;
	/** Mật khẩu admin, lấy từ cấu hình {@code app.admin.password}, mặc định rỗng (không tạo). */
	private final String password;

	/**
	 * @param userService service thao tác người dùng
	 * @param username    tên đăng nhập admin (từ cấu hình)
	 * @param password    mật khẩu admin dạng rõ (từ cấu hình); rỗng nghĩa là bỏ qua
	 */
	public AdminInitializer(UserService userService,
			@Value("${app.admin.username:admin}") String username,
			@Value("${app.admin.password:}") String password) {
		this.userService = userService;
		this.username = username;
		this.password = password;
	}

	/** Tạo tài khoản admin nếu có cấu hình mật khẩu; bỏ qua nếu mật khẩu để trống. */
	@Override
	public void run(ApplicationArguments args) {
		if (!password.isBlank()) {
			userService.createAdminIfMissing(username, password, "Quản trị viên");
		}
	}
}
