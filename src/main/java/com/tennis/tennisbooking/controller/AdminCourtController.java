package com.tennis.tennisbooking.controller;

import com.tennis.tennisbooking.dto.CourtForm;
import com.tennis.tennisbooking.enums.CourtStatus;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.service.CourtService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản trị sân (chỉ ADMIN). Cung cấp CRUD cho sân, đổi trạng thái
 * (hoạt động/bảo trì) dưới đường dẫn {@code /admin/courts}.
 *
 * <p>Với thao tác thêm/sửa, lỗi ràng buộc dữ liệu ({@code @Valid}) và lỗi nghiệp vụ
 * (trùng mã/tên) đều được hiển thị lại trên chính form; các thao tác đổi trạng thái/xóa
 * dùng flash message để báo kết quả sau khi chuyển hướng.</p>
 */
@Controller
@RequestMapping("/admin/courts")
public class AdminCourtController {

	private final CourtService courtService;

	public AdminCourtController(CourtService courtService) {
		this.courtService = courtService;
	}

	/** Danh sách toàn bộ sân. */
	@GetMapping
	public String list(Model model) {
		model.addAttribute("courts", courtService.findAll());
		return "admin/courts";
	}

	/** Hiển thị form thêm sân mới. */
	@GetMapping("/new")
	public String newForm(Model model) {
		model.addAttribute("courtForm", new CourtForm());
		model.addAttribute("formAction", "/admin/courts");
		model.addAttribute("formTitle", "Thêm sân mới");
		return "admin/court-form";
	}

	/** Xử lý thêm sân; lỗi ràng buộc hoặc trùng mã/tên thì hiển thị lại form. */
	@PostMapping
	public String create(@Valid @ModelAttribute("courtForm") CourtForm form, BindingResult result, Model model,
			RedirectAttributes redirect) {
		if (result.hasErrors()) {
			model.addAttribute("formAction", "/admin/courts");
			model.addAttribute("formTitle", "Thêm sân mới");
			return "admin/court-form";
		}
		try {
			courtService.create(form);
		} catch (BusinessException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("formAction", "/admin/courts");
			model.addAttribute("formTitle", "Thêm sân mới");
			return "admin/court-form";
		}
		redirect.addFlashAttribute("success", "Đã thêm sân mới");
		return "redirect:/admin/courts";
	}

	/** Hiển thị form sửa sân; nếu không tìm thấy thì quay lại danh sách. */
	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
		try {
			model.addAttribute("courtForm", CourtForm.from(courtService.get(id)));
		} catch (BusinessException e) {
			redirect.addFlashAttribute("error", e.getMessage());
			return "redirect:/admin/courts";
		}
		model.addAttribute("formAction", "/admin/courts/" + id);
		model.addAttribute("formTitle", "Cập nhật sân");
		return "admin/court-form";
	}

	/** Xử lý cập nhật sân; lỗi thì hiển thị lại form sửa. */
	@PostMapping("/{id}")
	public String update(@PathVariable Long id, @Valid @ModelAttribute("courtForm") CourtForm form,
			BindingResult result, Model model, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			model.addAttribute("formAction", "/admin/courts/" + id);
			model.addAttribute("formTitle", "Cập nhật sân");
			return "admin/court-form";
		}
		try {
			courtService.update(id, form);
			redirect.addFlashAttribute("success", "Đã cập nhật sân");
		} catch (BusinessException e) {
			model.addAttribute("error", e.getMessage());
			model.addAttribute("formAction", "/admin/courts/" + id);
			model.addAttribute("formTitle", "Cập nhật sân");
			return "admin/court-form";
		}
		return "redirect:/admin/courts";
	}

	/** Đổi trạng thái sân (hoạt động/bảo trì); thông báo kết quả qua flash message. */
	@PostMapping("/{id}/status")
	public String changeStatus(@PathVariable Long id, @RequestParam CourtStatus status,
			RedirectAttributes redirect) {
		try {
			courtService.changeStatus(id, status);
			redirect.addFlashAttribute("success", status == CourtStatus.MAINTENANCE
					? "Đã chuyển sân sang bảo trì" : "Sân đã hoạt động trở lại");
		} catch (BusinessException e) {
			redirect.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/courts";
	}

	/** Xóa sân; thông báo kết quả qua flash message. */
	@PostMapping("/{id}/delete")
	public String delete(@PathVariable Long id, RedirectAttributes redirect) {
		try {
			courtService.delete(id);
			redirect.addFlashAttribute("success", "Đã xóa sân");
		} catch (BusinessException e) {
			redirect.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/courts";
	}
}
