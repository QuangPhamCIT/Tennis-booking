package com.tennis.tennisbooking.service;

import com.tennis.tennisbooking.controller.CustomerController;
import com.tennis.tennisbooking.entity.Booking;
import com.tennis.tennisbooking.entity.Court;
import com.tennis.tennisbooking.entity.TimeSlot;
import com.tennis.tennisbooking.entity.User;
import com.tennis.tennisbooking.enums.BookingStatus;
import com.tennis.tennisbooking.enums.CourtStatus;
import com.tennis.tennisbooking.enums.Role;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.repository.BookingRepository;
import com.tennis.tennisbooking.repository.CourtRepository;
import com.tennis.tennisbooking.repository.TimeSlotRepository;
import com.tennis.tennisbooking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BookingCancellationTest {
	private final BookingRepository bookings = mock(BookingRepository.class);
	private final Clock clock = Clock.fixed(Instant.parse("2026-11-20T03:00:00Z"),
			ZoneId.of("Asia/Ho_Chi_Minh"));
	private final BookingService service = new BookingService(bookings, mock(CourtRepository.class),
			mock(TimeSlotRepository.class), mock(UserRepository.class), clock);
	private User customer;
	private User admin;
	private Court court;

	@BeforeEach
	void setup() {
		customer = new User("customer", "x", "Customer", null, Role.CUSTOMER);
		admin = new User("admin", "x", "Admin", null, Role.ADMIN);
		ReflectionTestUtils.setField(customer, "id", 1L);
		ReflectionTestUtils.setField(admin, "id", 2L);
		court = new Court("S01", "Court", null, BigDecimal.TEN, CourtStatus.ACTIVE);
	}

	@Test
	void customerCannotCancelApprovedBookingEvenThroughDirectRequest() {
		Booking approved = booking(customer, BookingStatus.APPROVED, LocalTime.of(12, 0));
		when(bookings.findById(10L)).thenReturn(Optional.of(approved));
		UserService userService = mock(UserService.class);
		when(userService.getIdByUsername("customer")).thenReturn(1L);
		CustomerController controller = new CustomerController(mock(CourtService.class), service, userService, clock);
		RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

		assertEquals("redirect:/my-bookings", controller.cancel(10L, () -> "customer", redirect));
		assertEquals("Đơn ở trạng thái hiện tại không thể hủy", redirect.getFlashAttributes().get("error"));
		assertEquals(BookingStatus.APPROVED, approved.getStatus());
		when(bookings.findByUser_IdOrderByCreatedAtDesc(1L)).thenReturn(List.of(approved));
		assertFalse(service.getBookingViewsOfUser(1L).get(0).isCancellable());
	}

	@Test
	void customerMayCancelPendingOnlyBeforeCutoff() {
		Booking pending = booking(customer, BookingStatus.PENDING, LocalTime.of(12, 0));
		Booking tooLate = booking(customer, BookingStatus.PENDING, LocalTime.of(11, 59));
		when(bookings.findById(10L)).thenReturn(Optional.of(pending));
		when(bookings.findById(11L)).thenReturn(Optional.of(tooLate));
		when(bookings.findByUser_IdOrderByCreatedAtDesc(1L)).thenReturn(List.of(pending, tooLate));

		assertTrue(service.getBookingViewsOfUser(1L).get(0).isCancellable());
		assertFalse(service.getBookingViewsOfUser(1L).get(1).isCancellable());
		assertThrows(BusinessException.class, () -> service.cancel(11L, 1L));
		assertEquals(BookingStatus.CANCELLED, service.cancel(10L, 1L).getStatus());
	}

	@Test
	void adminCanStillCancelOwnApprovedBookingButNotSomeoneElses() {
		Booking approved = booking(admin, BookingStatus.APPROVED, LocalTime.of(12, 0));
		when(bookings.findById(10L)).thenReturn(Optional.of(approved));
		when(bookings.findByUser_IdOrderByCreatedAtDesc(2L)).thenReturn(List.of(approved));
		assertTrue(service.getBookingViewsOfUser(2L).get(0).isCancellable());
		assertThrows(BusinessException.class, () -> service.cancel(10L, 1L));
		assertEquals(BookingStatus.CANCELLED, service.cancel(10L, 2L).getStatus());
	}

	private Booking booking(User user, BookingStatus status, LocalTime start) {
		return new Booking(user, court, new TimeSlot(start, start.plusHours(1)),
				LocalDate.of(2026, 11, 20), BigDecimal.TEN, status);
	}
}
