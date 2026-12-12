package com.tennis.tennisbooking.service;

import com.tennis.tennisbooking.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Cầu nối giữa Spring Security và bảng người dùng của ứng dụng.
 *
 * <p>Spring Security gọi {@link #loadUserByUsername(String)} trong quá trình đăng nhập
 * để lấy thông tin tài khoản (mật khẩu băm và quyền). Lớp này nạp {@link com.tennis.tennisbooking.entity.User}
 * từ CSDL rồi chuyển thành đối tượng {@code UserDetails} chuẩn của Spring Security,
 * gắn quyền dạng {@code ROLE_<tên vai trò>}.</p>
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	/**
	 * Nạp thông tin đăng nhập theo tên người dùng.
	 *
	 * @param username tên đăng nhập người dùng nhập ở form login
	 * @return đối tượng UserDetails (username, mật khẩu băm, quyền)
	 * @throws UsernameNotFoundException nếu không tìm thấy tài khoản
	 */
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return userRepository.findByUsername(username)
				.map(u -> new org.springframework.security.core.userdetails.User(u.getUsername(), u.getPassword(),
						List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()))))
				.orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng"));
	}
}
