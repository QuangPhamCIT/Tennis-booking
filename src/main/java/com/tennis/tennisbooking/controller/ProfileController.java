package com.tennis.tennisbooking.controller;

import com.tennis.tennisbooking.dto.ChangePasswordForm;
import com.tennis.tennisbooking.dto.ProfileForm;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller trang Hồ sơ cá nhân: xem/cập nhật thông tin và đổi mật khẩu.
 *
 * <p>Tất cả đường dẫn đều bắt đầu bằng {@code /profile} và áp dụng cho người dùng
 * đang đăng nhập (lấy tên đăng nhập từ {@link SecurityContextHolder}).</p>
 */
@Controller
@RequestMapping("/profile")
public class ProfileController {

	private final ProfileService profileService;

	public ProfileController(ProfileService profileService) {
		this.profileService = profileService;
	}

	/** Hiển thị trang hồ sơ: nạp sẵn form thông tin và form đổi mật khẩu rỗng. */
	@GetMapping
	public String profile(Model model) {
		model.addAttribute("profileForm", profileService.getProfile(username()));
		model.addAttribute("changePasswordForm", new ChangePasswordForm());
		return "profile";
	}

	/** Cập nhật thông tin cá nhân; lỗi ràng buộc sẽ quay lại trang hồ sơ. */
	@PostMapping("/update")
	public String update(@Valid @ModelAttribute("profileForm") ProfileForm form, BindingResult result,
			Model model, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			model.addAttribute("changePasswordForm", new ChangePasswordForm());
			return "profile";
		}
		profileService.update(username(), form);
		redirect.addFlashAttribute("success", "Đã cập nhật thông tin cá nhân");
		return "redirect:/profile";
	}

	/**
	 * Đổi mật khẩu. Gộp lỗi ràng buộc và lỗi nghiệp vụ (mật khẩu hiện tại sai...)
	 * rồi hiển thị lại form; khi thất bại thì xóa nội dung mật khẩu đã nhập vì lý do an toàn.
	 */
	@PostMapping("/change-password")
	public String changePassword(@Valid @ModelAttribute("changePasswordForm") ChangePasswordForm form,
			BindingResult result, Model model, RedirectAttributes redirect) {
		if (!result.hasErrors()) {
			try {
				profileService.changePassword(username(), form.getCurrentPassword(), form.getNewPassword());
			} catch (BusinessException e) {
				result.reject("passwordChange", e.getMessage());
			}
		}
		if (result.hasErrors()) {
			form.setCurrentPassword(null);
			form.setNewPassword(null);
			model.addAttribute("profileForm", profileService.getProfile(username()));
			return "profile";
		}
		redirect.addFlashAttribute("success", "Đã đổi mật khẩu");
		return "redirect:/profile";
	}

	/** Lấy tên đăng nhập của người dùng hiện tại từ ngữ cảnh bảo mật. */
	private String username() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}
}
