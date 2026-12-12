package com.tennis.tennisbooking.service;

import com.tennis.tennisbooking.controller.AdminBookingController;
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
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BookingUndoTest {
	private final BookingRepository bookings = mock(BookingRepository.class);
	private final CourtRepository courts = mock(CourtRepository.class);
	private final Clock clock = Clock.fixed(Instant.parse("2026-11-20T03:00:00Z"),
			ZoneId.of("Asia/Ho_Chi_Minh"));
	private final BookingService service = new BookingService(bookings, courts, mock(TimeSlotRepository.class),
			mock(UserRepository.class), clock);
	private final Court court = new Court("S01", "Court", null, BigDecimal.TEN, CourtStatus.ACTIVE);
	private final User customer = new User("customer", "x", "Customer", null, Role.CUSTOMER);
	private final TimeSlot slot = new TimeSlot(LocalTime.of(11, 0), LocalTime.of(12, 0));

	@BeforeEach
	void setup() {
		ReflectionTestUtils.setField(court, "id", 1L);
		ReflectionTestUtils.setField(slot, "id", 2L);
		when(courts.findByBookingIdForUpdate(10L)).thenReturn(Optional.of(court));
	}

	@Test
	void approvedAndRejectedFutureBookingsReturnToPending() {
		for (BookingStatus status : new BookingStatus[] { BookingStatus.APPROVED, BookingStatus.REJECTED }) {
			Booking booking = booking(status, LocalDate.of(2026, 11, 20));
			when(bookings.findByIdForUpdate(10L)).thenReturn(Optional.of(booking));
			assertEquals(BookingStatus.PENDING, service.undoDecision(10L).getStatus());
		}
	}

	@Test
	void startTimeAndPastBookingsAreRejectedWithRequestedMessage() {
		Booking atStart = booking(BookingStatus.APPROVED, LocalDate.of(2026, 11, 20));
		atStart.setTimeSlot(new TimeSlot(LocalTime.of(10, 0), LocalTime.of(11, 0)));
		when(bookings.findByIdForUpdate(10L)).thenReturn(Optional.of(atStart));
		AdminBookingController controller = new AdminBookingController(service);
		RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();
		assertEquals("redirect:/admin/bookings", controller.undo(10L, redirect));
		assertEquals("Không thể thực hiện thao tác", redirect.getFlashAttributes().get("error"));
		assertEquals(BookingStatus.APPROVED, atStart.getStatus());

		Booking past = booking(BookingStatus.REJECTED, LocalDate.of(2026, 11, 19));
		when(bookings.findByIdForUpdate(10L)).thenReturn(Optional.of(past));
		assertThrows(BusinessException.class, () -> service.undoDecision(10L));
		assertEquals(BookingStatus.REJECTED, past.getStatus());
	}

	@Test
	void rejectedCannotBeRestoredWhenOccupiedOrUnderMaintenance() {
		Booking rejected = booking(BookingStatus.REJECTED, LocalDate.of(2026, 11, 21));
		when(bookings.findByIdForUpdate(10L)).thenReturn(Optional.of(rejected));
		when(bookings.findActiveSlotBookingsForUpdate(1L,
				rejected.getBookingDate(), 2L, EnumSet.of(BookingStatus.PENDING, BookingStatus.APPROVED)))
				.thenReturn(List.of(booking(BookingStatus.APPROVED, rejected.getBookingDate())));
		assertThrows(BusinessException.class, () -> service.undoDecision(10L));
		assertEquals(BookingStatus.REJECTED, rejected.getStatus());
		court.setStatus(CourtStatus.MAINTENANCE);
		assertThrows(BusinessException.class, () -> service.undoDecision(10L));
		assertEquals(BookingStatus.REJECTED, rejected.getStatus());
	}

	@Test
	void pendingAndCancelledCannotBeUndone() {
		for (BookingStatus status : new BookingStatus[] { BookingStatus.PENDING, BookingStatus.CANCELLED }) {
			Booking booking = booking(status, LocalDate.of(2026, 11, 21));
			when(bookings.findByIdForUpdate(10L)).thenReturn(Optional.of(booking));
			assertThrows(BusinessException.class, () -> service.undoDecision(10L));
			assertEquals(status, booking.getStatus());
		}
	}

	private Booking booking(BookingStatus status, LocalDate date) {
		return new Booking(customer, court, slot, date, BigDecimal.TEN, status);
	}
}
