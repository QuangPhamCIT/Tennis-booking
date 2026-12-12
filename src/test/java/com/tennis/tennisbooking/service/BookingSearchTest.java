package com.tennis.tennisbooking.service;

import com.tennis.tennisbooking.dto.BookingView;
import com.tennis.tennisbooking.entity.Booking;
import com.tennis.tennisbooking.entity.Court;
import com.tennis.tennisbooking.entity.TimeSlot;
import com.tennis.tennisbooking.entity.User;
import com.tennis.tennisbooking.enums.BookingFilter;
import com.tennis.tennisbooking.enums.BookingStatus;
import com.tennis.tennisbooking.enums.CourtStatus;
import com.tennis.tennisbooking.enums.Role;
import com.tennis.tennisbooking.repository.BookingRepository;
import com.tennis.tennisbooking.repository.CourtRepository;
import com.tennis.tennisbooking.repository.TimeSlotRepository;
import com.tennis.tennisbooking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BookingSearchTest {
	private final BookingRepository repository = mock(BookingRepository.class);
	private final Clock clock = Clock.fixed(Instant.parse("2026-11-20T03:00:00Z"),
			ZoneId.of("Asia/Ho_Chi_Minh"));
	private final BookingService service = new BookingService(repository, mock(CourtRepository.class),
			mock(TimeSlotRepository.class), mock(UserRepository.class), clock);
	private Booking expired;
	private Booking future;
	private Booking approved;

	@BeforeEach
	void setup() {
		User alice = new User("alice", "x", "Nguyễn An", "0901234567", Role.CUSTOMER);
		User bob = new User("bob", "x", "Bob", null, Role.CUSTOMER);
		Court court = new Court("S01", "Sân Trung Tâm", null, BigDecimal.TEN, CourtStatus.ACTIVE);
		TimeSlot slot = new TimeSlot(LocalTime.of(10, 0), LocalTime.of(11, 0));
		expired = new Booking(alice, court, slot, LocalDate.of(2026, 11, 19), BigDecimal.TEN, BookingStatus.PENDING);
		future = new Booking(alice, court, slot, LocalDate.of(2026, 11, 22), BigDecimal.TEN, BookingStatus.PENDING);
		approved = new Booking(bob, court, slot, LocalDate.of(2026, 11, 19), BigDecimal.TEN, BookingStatus.APPROVED);
		ReflectionTestUtils.setField(expired, "id", 101L);
		ReflectionTestUtils.setField(future, "id", 102L);
		ReflectionTestUtils.setField(approved, "id", 103L);
	}

	@Test
	void adminSearchCombinesStatusAndFields() {
		when(repository.findByStatusOrderByCreatedAtDesc(BookingStatus.PENDING)).thenReturn(List.of(expired, future));
		assertEquals(List.of(101L), ids(service.searchAdminBookings(BookingFilter.EXPIRED, "  SÂN  ")));
		assertEquals(List.of(102L), ids(service.searchAdminBookings(BookingFilter.PENDING, "#102")));
		assertTrue(service.searchAdminBookings(BookingFilter.PENDING, "2026-11-19").isEmpty());
		assertEquals(List.of(102L), ids(service.searchAdminBookings(BookingFilter.PENDING, "090123")));
		assertEquals(List.of(102L), ids(service.searchAdminBookings(BookingFilter.PENDING, "NGUYỄN AN")));
		assertTrue(service.searchAdminBookings(BookingFilter.EXPIRED, "#102").isEmpty());
	}

	@Test
	void customerSearchIsScopedToOwnBookingsAndDoesNotMatchCustomerDetails() {
		when(repository.findByUser_IdOrderByCreatedAtDesc(1L)).thenReturn(List.of(expired, future));
		when(repository.findByUser_IdOrderByCreatedAtDesc(2L)).thenReturn(List.of(approved));
		assertEquals(List.of(101L), ids(service.searchUserBookings(1L, BookingFilter.EXPIRED, "s01")));
		assertEquals(List.of(102L), ids(service.searchUserBookings(1L, BookingFilter.PENDING, " ")));
		assertEquals(List.of(101L, 102L), ids(service.searchUserBookings(1L, null, " ")));
		assertTrue(service.searchUserBookings(1L, BookingFilter.APPROVED, "s01").isEmpty());
		assertTrue(service.searchUserBookings(1L, null, "090123").isEmpty());
		assertEquals(List.of(103L), ids(service.searchUserBookings(2L, BookingFilter.APPROVED, "s01")));
	}

	@Test
	void pendingAndExpiredSplitAtStartTimeForBothRoles() {
		Booking atStart = new Booking(expired.getUser(), expired.getCourt(), expired.getTimeSlot(),
				LocalDate.of(2026, 11, 20), BigDecimal.TEN, BookingStatus.PENDING);
		ReflectionTestUtils.setField(atStart, "id", 104L);
		when(repository.findByStatusOrderByCreatedAtDesc(BookingStatus.PENDING))
				.thenReturn(List.of(expired, atStart, future));
		when(repository.findByUser_IdOrderByCreatedAtDesc(1L)).thenReturn(List.of(expired, atStart, future));

		assertEquals(List.of(102L), ids(service.searchAdminBookings(BookingFilter.PENDING, null)));
		assertEquals(List.of(101L, 104L), ids(service.searchAdminBookings(BookingFilter.EXPIRED, null)));
		assertEquals(List.of(102L), ids(service.searchUserBookings(1L, BookingFilter.PENDING, null)));
		assertEquals(List.of(101L, 104L), ids(service.searchUserBookings(1L, BookingFilter.EXPIRED, null)));
	}

	private List<Long> ids(List<BookingView> views) {
		return views.stream().map(view -> view.getBooking().getId()).toList();
	}
}
