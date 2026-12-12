package com.tennis.tennisbooking.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Cấu hình bảo mật (Spring Security) cho ứng dụng.
 *
 * <p>Khai báo hai bean chính: bộ mã hóa mật khẩu và chuỗi filter bảo mật
 * (phân quyền truy cập URL, trang đăng nhập, đăng xuất, chống CSRF).</p>
 */
@Configuration
public class SecurityConfig {

	/**
	 * Bộ mã hóa mật khẩu dùng thuật toán BCrypt.
	 *
	 * <p>Mật khẩu người dùng luôn được lưu dưới dạng băm (hash) BCrypt, không bao giờ
	 * lưu dạng rõ. Cùng một bean này được dùng cả khi đăng ký (mã hóa) lẫn khi đăng nhập
	 * (so khớp).</p>
	 */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/**
	 * Định nghĩa chuỗi filter bảo mật: quy tắc phân quyền, form đăng nhập, đăng xuất, CSRF.
	 *
	 * @param http đối tượng cấu hình HttpSecurity do Spring cung cấp
	 * @return chuỗi filter bảo mật đã dựng
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.authorizeHttpRequests(auth -> auth
						// JSP được render qua forward nội bộ, không phải request từ trình duyệt
						.dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.INCLUDE, DispatcherType.ERROR).permitAll()
						// Các đường dẫn công khai: đăng nhập, đăng ký, tài nguyên tĩnh, trang lỗi
						.requestMatchers("/login", "/register", "/css/**", "/js/**", "/images/**", "/vendor/**", "/error").permitAll()
						// Khu vực quản trị chỉ dành cho vai trò ADMIN
						.requestMatchers("/admin/**").hasRole("ADMIN")
						// Mọi request còn lại đều phải đăng nhập
						.anyRequest().authenticated())
				.formLogin(form -> form
						.loginPage("/login")              // trang đăng nhập tùy biến
						.defaultSuccessUrl("/", false)    // sau khi đăng nhập về trang chủ
						.permitAll())
				.logout(logout -> logout
						.logoutSuccessUrl("/login?logout") // sau khi đăng xuất về trang đăng nhập
						.permitAll())
				.csrf(Customizer.withDefaults());          // bật bảo vệ CSRF mặc định cho form POST
		return http.build();
	}
}
