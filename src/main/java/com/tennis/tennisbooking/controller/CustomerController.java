package com.tennis.tennisbooking.controller;

import com.tennis.tennisbooking.entity.Court;
import com.tennis.tennisbooking.enums.BookingFilter;
import com.tennis.tennisbooking.enums.CourtStatus;
import com.tennis.tennisbooking.enums.Role;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.service.BookingService;
import com.tennis.tennisbooking.service.CourtService;
import com.tennis.tennisbooking.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.Clock;
import java.time.LocalDate;

/**
 * Controller phía khách hàng: trang chủ (danh sách sân), chi tiết sân và chọn giờ,
 * đặt sân, xem và hủy đơn của chính mình.
 *
 * <p>{@link Principal} do Spring cấp cho biết người dùng đang đăng nhập; từ đó tra id
 * và vai trò qua {@link UserService}. {@link Clock} dùng để xác định ngày "hôm nay" và
 * giới hạn ngày đặt, nhất quán với tầng service.</p>
 */
@Controller
public class CustomerController {

	private final CourtService courtService;
	private final BookingService bookingService;
	private final UserService userService;
	private final Clock clock;

	public CustomerController(CourtService courtService, BookingService bookingService, UserService userService,
			Clock clock) {
		this.courtService = courtService;
		this.bookingService = bookingService;
		this.userService = userService;
		this.clock = clock;
	}

	/** Trang chủ: hiển thị danh sách các sân đang hoạt động. */
	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("courts", courtService.findActive());
		return "home";
	}

	/**
	 * Trang chi tiết sân kèm lưới chọn khung giờ theo ngày.
	 *
	 * <p>Chuẩn hóa ngày được chọn: không cho chọn ngày quá khứ (đưa về hôm nay) và với
	 * khách thì không vượt quá giới hạn đặt trước {@code MAX_ADVANCE_DAYS} ngày. Nếu sân
	 * đang bảo trì hoặc không tồn tại thì quay về trang chủ kèm thông báo lỗi.</p>
	 *
	 * @param id        id sân
	 * @param date      ngày muốn xem (tùy chọn; mặc định hôm nay)
	 * @param principal người dùng hiện tại
	 */
	@GetMapping("/courts/{id}")
	public String courtDetail(@PathVariable Long id,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
			Principal principal, Model model, RedirectAttributes redirect) {
		Court court;
		try {
			court = courtService.get(id);
		} catch (BusinessException e) {
			redirect.addFlashAttribute("error", e.getMessage());
			return "redirect:/";
		}
		if (court.getStatus() != CourtStatus.ACTIVE) {
			redirect.addFlashAttribute("error", "Sân đang bảo trì, không thể đặt");
			return "redirect:/";
		}
		LocalDate today = LocalDate.now(clock);
		LocalDate maxDate = today.plusDays(BookingService.MAX_ADVANCE_DAYS);
		Role role = userService.getRoleByUsername(principal.getName());
		boolean isAdmin = role == Role.ADMIN;
		// Kẹp ngày được chọn vào khoảng hợp lệ [hôm nay, maxDate] (admin không bị chặn trần)
		LocalDate selected = date == null || date.isBefore(today) ? today : date;
		if (!isAdmin && selected.isAfter(maxDate)) {
			selected = maxDate;
		}
		model.addAttribute("court", court);
		model.addAttribute("date", selected);
		model.addAttribute("today", today);
		if (!isAdmin) {
			model.addAttribute("maxDate", maxDate);
		}
		model.addAttribute("slots", bookingService.getAvailability(id, selected, role));
		return "court-detail";
	}

	/**
	 * Xử lý đặt sân. Thành công thì chuyển về "Đơn của tôi"; lỗi nghiệp vụ thì quay lại
	 * trang chi tiết sân đúng ngày đã chọn kèm thông báo.
	 */
	@PostMapping("/courts/{id}/book")
	public String book(@PathVariable Long id, @RequestParam Long slotId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
			Principal principal, RedirectAttributes redirect) {
		try {
			bookingService.createBooking(userService.getIdByUsername(principal.getName()), id, slotId, date);
		} catch (BusinessException e) {
			redirect.addFlashAttribute("error", e.getMessage());
			return "redirect:/courts/" + id + "?date=" + date;
		}
		redirect.addFlashAttribute("success", "Đã gửi yêu cầu đặt sân, vui lòng chờ quản lý duyệt");
		return "redirect:/my-bookings";
	}

	/** Trang "Đơn của tôi": tra cứu đơn của người dùng theo bộ lọc trạng thái và từ khóa. */
	@GetMapping("/my-bookings")
	public String myBookings(Principal principal, @RequestParam(required = false) BookingFilter status,
			@RequestParam(required = false) String q, Model model) {
		model.addAttribute("bookings",
				bookingService.searchUserBookings(userService.getIdByUsername(principal.getName()), status, q));
		model.addAttribute("status", status);
		model.addAttribute("q", q);
		return "my-bookings";
	}

	/** Hủy một đơn của chính người dùng; kết quả hiển thị qua flash message. */
	@PostMapping("/my-bookings/{id}/cancel")
	public String cancel(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
		try {
			bookingService.cancel(id, userService.getIdByUsername(principal.getName()));
			redirect.addFlashAttribute("success", "Đã hủy đơn #" + id);
		} catch (BusinessException e) {
			redirect.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/my-bookings";
	}
}
