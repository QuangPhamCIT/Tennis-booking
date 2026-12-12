package com.tennis.tennisbooking.controller;

import com.tennis.tennisbooking.dto.RegisterForm;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller xử lý xác thực: hiển thị trang đăng nhập và xử lý đăng ký tài khoản.
 *
 * <p>Việc đăng nhập/đăng xuất do Spring Security đảm nhiệm (xem {@code SecurityConfig});
 * controller này chỉ cung cấp view đăng nhập và luồng đăng ký khách hàng.</p>
 */
@Controller
public class AuthController {

	private final UserService userService;

	public AuthController(UserService userService) {
		this.userService = userService;
	}

	/** Hiển thị trang đăng nhập (view {@code login.jsp}). */
	@GetMapping("/login")
	public String login() {
		return "login";
	}

	/** Hiển thị form đăng ký với một {@link RegisterForm} rỗng. */
	@GetMapping("/register")
	public String registerForm(Model model) {
		model.addAttribute("registerForm", new RegisterForm());
		return "register";
	}

	/**
	 * Xử lý gửi form đăng ký.
	 *
	 * <p>Nếu dữ liệu không hợp lệ (ràng buộc {@code @Valid}) thì quay lại form. Nếu tên
	 * đăng nhập trùng, gắn lỗi vào trường {@code username}. Thành công thì chuyển hướng
	 * về trang đăng nhập kèm cờ {@code registered} để hiển thị thông báo.</p>
	 */
	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("registerForm") RegisterForm form, BindingResult result,
			RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			return "register";
		}
		try {
			userService.registerCustomer(form);
		} catch (BusinessException e) {
			result.rejectValue("username", "duplicate", e.getMessage());
			return "register";
		}
		redirectAttributes.addFlashAttribute("registered", true);
		return "redirect:/login";
	}
}
