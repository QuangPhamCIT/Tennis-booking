package com.tennis.tennisbooking.controller;

import com.tennis.tennisbooking.enums.BookingFilter;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.service.BookingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller quản trị đơn đặt sân (chỉ ADMIN truy cập được nhờ cấu hình bảo mật).
 *
 * <p>Cho phép liệt kê/tra cứu đơn và thực hiện các thao tác duyệt, từ chối, hoàn tác.
 * Mọi đường dẫn bắt đầu bằng {@code /admin/bookings}.</p>
 */
@Controller
@RequestMapping("/admin/bookings")
public class AdminBookingController {

	private final BookingService bookingService;

	public AdminBookingController(BookingService bookingService) {
		this.bookingService = bookingService;
	}

	/** Danh sách đơn kèm tra cứu theo bộ lọc trạng thái và từ khóa. */
	@GetMapping
	public String list(@RequestParam(required = false) BookingFilter status,
			@RequestParam(required = false) String q, Model model) {
		model.addAttribute("bookings", bookingService.searchAdminBookings(status, q));
		model.addAttribute("status", status);
		model.addAttribute("q", q);
		return "admin/bookings";
	}

	/** Duyệt đơn; kết quả thông báo qua flash message. */
	@PostMapping("/{id}/approve")
	public String approve(@PathVariable Long id, RedirectAttributes redirect) {
		try {
			bookingService.approve(id);
			redirect.addFlashAttribute("success", "Đã duyệt đơn #" + id);
		} catch (BusinessException e) {
			redirect.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/bookings";
	}

	/** Từ chối đơn; kết quả thông báo qua flash message. */
	@PostMapping("/{id}/reject")
	public String reject(@PathVariable Long id, RedirectAttributes redirect) {
		try {
			bookingService.reject(id);
			redirect.addFlashAttribute("success", "Đã từ chối đơn #" + id);
		} catch (BusinessException e) {
			redirect.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/bookings";
	}

	/** Hoàn tác quyết định đã duyệt/từ chối, đưa đơn về trạng thái chờ duyệt. */
	@PostMapping("/{id}/undo")
	public String undo(@PathVariable Long id, RedirectAttributes redirect) {
		try {
			bookingService.undoDecision(id);
			redirect.addFlashAttribute("success", "Đã hoàn tác đơn #" + id + " về trạng thái chờ duyệt");
		} catch (BusinessException e) {
			redirect.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/admin/bookings";
	}
}
