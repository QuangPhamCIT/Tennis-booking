package com.tennis.tennisbooking.controller;

import com.tennis.tennisbooking.dto.TimeSlotForm;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.service.TimeSlotService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản trị khung giờ (chỉ ADMIN). Cung cấp CRUD cho khung giờ dưới
 * đường dẫn {@code /admin/time-slots}.
 *
 * <p>Lỗi nghiệp vụ (trùng/chồng lấn, đã có đơn...) được hiển thị lại ngay trên form
 * thêm/sửa thông qua thuộc tính {@code error} trong model.</p>
 */
@Controller
@RequestMapping("/admin/time-slots")
public class AdminTimeSlotController {

	private final TimeSlotService timeSlotService;

	public AdminTimeSlotController(TimeSlotService timeSlotService) {
		this.timeSlotService = timeSlotService;
	}

	/** Danh sách khung giờ. */
	@GetMapping
	public String list(Model model) {
		model.addAttribute("slots", timeSlotService.findAll());
		return "admin/time-slots";
	}

	/** Hiển thị form thêm khung giờ mới. */
	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("timeSlotForm", new TimeSlotForm());
		return form(model, "/admin/time-slots", "Thêm khung giờ");
	}

	/** Xử lý thêm khung giờ; nếu lỗi ràng buộc hoặc nghiệp vụ thì hiển thị lại form. */
	@PostMapping
	public String create(@Valid @ModelAttribute("timeSlotForm") TimeSlotForm form, BindingResult result,
			Model model, RedirectAttributes redirect) {
		if (!result.hasErrors()) {
			try {
				timeSlotService.create(form);
				redirect.addFlashAttribute("success", "Đã thêm khung giờ");
				return "redirect:/admin/time-slots";
			} catch (BusinessException e) {
				model.addAttribute("error", e.getMessage());
			}
		}
		return form(model, "/admin/time-slots", "Thêm khung giờ");
	}

	/** Hiển thị form sửa khung giờ; nếu không tìm thấy thì quay lại danh sách. */
	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
		try {
			model.addAttribute("timeSlotForm", TimeSlotForm.from(timeSlotService.get(id)));
		} catch (BusinessException e) {
			redirect.addFlashAttribute("error", e.getMessage());
			return "redirect:/admin/time-slots";
		}
		return form(model, "/admin/time-slots/" + id, "Sửa khung giờ");
	}

	/** Xử lý cập nhật khung giờ; lỗi thì hiển thị lại form sửa. */
	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("timeSlotForm") TimeSlotForm form,
			BindingResult result, Model model, RedirectAttributes redirect) {
		if (!result.hasErrors()) {
			try {
				timeSlotService.update(id, form);
				redirect.addFlashAttribute("success", "Đã cập nhật khung giờ");
				return "redirect:/admin/time-slots";
			} catch (BusinessException e) {
				model.addAttribute("error", e.getMessage());
			}
		}
		return form(model, "/admin/time-slots/" + id, "Sửa khung giờ");
	}

	/** Xóa khung giờ; kết quả thông báo qua flash message. */
	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes redirect) {
		try {
			timeSlotService.delete(id);
			redirect.addFlashAttribute("success", "Đã xóa khung giờ");
		} catch (BusinessException e) {
			redirect.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/time-slots";
	}

	/** Gom phần thiết lập chung cho view form (đường dẫn submit và tiêu đề). */
	private String form(Model model, String action, String title) {
		model.addAttribute("formAction", action);
		model.addAttribute("formTitle", title);
		return "admin/time-slot-form";
	}
}
