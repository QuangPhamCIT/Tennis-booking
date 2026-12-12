package com.tennis.tennisbooking.service;

import com.tennis.tennisbooking.controller.CustomerController;
import com.tennis.tennisbooking.dto.SlotAvailability;
import com.tennis.tennisbooking.entity.Booking;
import com.tennis.tennisbooking.entity.Court;
import com.tennis.tennisbooking.entity.TimeSlot;
import com.tennis.tennisbooking.entity.User;
import com.tennis.tennisbooking.enums.CourtStatus;
import com.tennis.tennisbooking.enums.Role;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.repository.BookingRepository;
import com.tennis.tennisbooking.repository.CourtRepository;
import com.tennis.tennisbooking.repository.TimeSlotRepository;
import com.tennis.tennisbooking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.math.BigDecimal;
import java.security.Principal;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingAdvanceLimitTest {
	private static final LocalDate TODAY = LocalDate.of(2026, 11, 17);
	private final Clock clock = Clock.fixed(Instant.parse("2026-11-17T02:00:00Z"),
			ZoneId.of("Asia/Ho_Chi_Minh"));
	private final BookingRepository bookings = mock(BookingRepository.class);
	private final CourtRepository courts = mock(CourtRepository.class);
	private final TimeSlotRepository slots = mock(TimeSlotRepository.class);
	private final UserRepository users = mock(UserRepository.class);
	private final BookingService service = new BookingService(bookings, courts, slots, users, clock);
	private final User customer = new User("customer", "x", "Customer", null, Role.CUSTOMER);
	private final User admin = new User("admin", "x", "Admin", null, Role.ADMIN);
	private final Court court = new Court("S01", "Sân 1", null, BigDecimal.TEN, CourtStatus.ACTIVE);

	@BeforeEach
	void setup() {
		lenient().when(users.findById(1L)).thenReturn(Optional.of(customer));
		lenient().when(users.findById(2L)).thenReturn(Optional.of(admin));
		lenient().when(courts.findByIdForUpdate(3L)).thenReturn(Optional.of(court));
		lenient().when(slots.findById(4L)).thenReturn(
				Optional.of(new TimeSlot(LocalTime.of(10, 0), LocalTime.of(11, 0))));
		lenient().when(bookings.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));
	}

	@Test
	void customerIsLimitedToFourteenDays() {
		assertEquals(TODAY.plusDays(14), service.createBooking(1L, 3L, 4L, TODAY.plusDays(14)).getBookingDate());
		assertThrows(BusinessException.class, () -> service.createBooking(1L, 3L, 4L, TODAY.plusDays(15)));
	}

	@Test
	void adminCanBookBeyondFourteenDays() {
		assertEquals(TODAY.plusDays(100), service.createBooking(2L, 3L, 4L, TODAY.plusDays(100)).getBookingDate());
	}

	@Test
	void adminStillCannotBookPastSlots() {
		assertThrows(BusinessException.class, () -> service.createBooking(2L, 3L, 4L, TODAY.minusDays(1)));
		verify(bookings, never()).save(any(Booking.class));
	}

	@Test
	void customerCanBookAtTwoHoursButNotOneSecondLater() {
		when(slots.findById(4L)).thenReturn(
				Optional.of(new TimeSlot(LocalTime.of(11, 0), LocalTime.of(12, 0))));
		assertEquals(TODAY, service.createBooking(1L, 3L, 4L, TODAY).getBookingDate());

		when(slots.findById(4L)).thenReturn(
				Optional.of(new TimeSlot(LocalTime.of(10, 59, 59), LocalTime.of(12, 0))));
		assertEquals("Chỉ được đặt sân trước giờ chơi ít nhất 2 tiếng",
				assertThrows(BusinessException.class, () -> service.createBooking(1L, 3L, 4L, TODAY)).getMessage());
	}

	@Test
	void adminCanBookShortlyBeforeStartButNotAtStart() {
		when(slots.findById(4L)).thenReturn(
				Optional.of(new TimeSlot(LocalTime.of(9, 0, 1), LocalTime.of(10, 0))));
		assertEquals(TODAY, service.createBooking(2L, 3L, 4L, TODAY).getBookingDate());
		when(slots.findById(4L)).thenReturn(
				Optional.of(new TimeSlot(LocalTime.of(9, 0), LocalTime.of(10, 0))));
		assertThrows(BusinessException.class, () -> service.createBooking(2L, 3L, 4L, TODAY));
	}

	@Test
	void availabilityMatchesBookingRulesForBothRoles() {
		TimeSlot imminent = new TimeSlot(LocalTime.of(10, 0), LocalTime.of(11, 0));
		TimeSlot boundary = new TimeSlot(LocalTime.of(11, 0), LocalTime.of(12, 0));
		when(slots.findAllByOrderByStartTimeAsc()).thenReturn(List.of(imminent, boundary));
		when(bookings.findBookedSlotIds(any(), any(), any())).thenReturn(List.of());

		List<SlotAvailability> customerAvailability = service.getAvailability(3L, TODAY, Role.CUSTOMER);
		assertFalse(customerAvailability.get(0).isAvailable());
		assertEquals("Chỉ được đặt sân trước giờ chơi ít nhất 2 tiếng",
				customerAvailability.get(0).getReason());
		assertTrue(customerAvailability.get(1).isAvailable());
		List<SlotAvailability> adminAvailability = service.getAvailability(3L, TODAY, Role.ADMIN);
		assertTrue(adminAvailability.get(0).isAvailable());
		assertTrue(adminAvailability.get(1).isAvailable());
	}

	@Test
	void twoHourCutoffWorksAcrossMidnight() {
		Clock late = Clock.fixed(Instant.parse("2026-11-17T16:30:00Z"),
				ZoneId.of("Asia/Ho_Chi_Minh"));
		BookingService lateService = new BookingService(bookings, courts, slots, users, late);
		when(slots.findById(4L)).thenReturn(
				Optional.of(new TimeSlot(LocalTime.of(1, 30), LocalTime.of(2, 30))));
		assertEquals(TODAY.plusDays(1), lateService.createBooking(1L, 3L, 4L, TODAY.plusDays(1)).getBookingDate());
		when(slots.findById(4L)).thenReturn(
				Optional.of(new TimeSlot(LocalTime.of(1, 29), LocalTime.of(2, 30))));
		assertThrows(BusinessException.class, () -> lateService.createBooking(1L, 3L, 4L, TODAY.plusDays(1)));
	}

	@Test
	void courtDateSelectionUsesTheSameRoleRule() {
		CourtService courtService = mock(CourtService.class);
		UserService userService = mock(UserService.class);
		CustomerController controller = new CustomerController(courtService, service, userService, clock);
		when(courtService.get(3L)).thenReturn(court);
		when(userService.getRoleByUsername("admin")).thenReturn(Role.ADMIN);
		when(userService.getRoleByUsername("customer")).thenReturn(Role.CUSTOMER);
		LocalDate requested = TODAY.plusDays(100);

		ExtendedModelMap adminModel = new ExtendedModelMap();
		Principal adminPrincipal = () -> "admin";
		assertEquals("court-detail", controller.courtDetail(3L, requested, adminPrincipal, adminModel,
				new RedirectAttributesModelMap()));
		assertEquals(requested, adminModel.get("date"));
		assertFalse(adminModel.containsAttribute("maxDate"));

		ExtendedModelMap customerModel = new ExtendedModelMap();
		Principal customerPrincipal = () -> "customer";
		assertEquals("court-detail", controller.courtDetail(3L, requested, customerPrincipal, customerModel,
				new RedirectAttributesModelMap()));
		assertEquals(TODAY.plusDays(14), customerModel.get("date"));
		assertEquals(TODAY.plusDays(14), customerModel.get("maxDate"));
	}
}
