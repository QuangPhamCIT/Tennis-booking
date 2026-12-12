package com.tennis.tennisbooking.service;

import com.tennis.tennisbooking.dto.BookingView;
import com.tennis.tennisbooking.dto.SlotAvailability;
import com.tennis.tennisbooking.entity.Booking;
import com.tennis.tennisbooking.entity.Court;
import com.tennis.tennisbooking.entity.TimeSlot;
import com.tennis.tennisbooking.entity.User;
import com.tennis.tennisbooking.enums.BookingFilter;
import com.tennis.tennisbooking.enums.BookingStatus;
import com.tennis.tennisbooking.enums.CourtStatus;
import com.tennis.tennisbooking.enums.Role;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.repository.BookingRepository;
import com.tennis.tennisbooking.repository.CourtRepository;
import com.tennis.tennisbooking.repository.TimeSlotRepository;
import com.tennis.tennisbooking.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Service trung tâm xử lý toàn bộ nghiệp vụ đặt sân.
 *
 * <p>Chịu trách nhiệm cho: tạo đơn (kèm kiểm tra thời gian, trạng thái sân và chống
 * đặt trùng), duyệt/từ chối/hoàn tác đơn (phía quản trị), hủy đơn (phía khách), tính
 * tình trạng còn trống của khung giờ, và tra cứu/lọc danh sách đơn.</p>
 *
 * <p><b>Chống đặt trùng khi truy cập đồng thời:</b> các thao tác ghi tải sân bằng khóa
 * bi quan ({@code findByIdForUpdate}/{@code findByBookingIdForUpdate}) rồi mới kiểm tra
 * và lưu, nên hai yêu cầu cho cùng một sân sẽ được xử lý tuần tự, tránh hai người cùng
 * chiếm một khung giờ.</p>
 *
 * <p><b>Thời gian:</b> mọi mốc "hiện tại" đều lấy qua {@link Clock} được tiêm vào, giúp
 * kiểm thử tất định (xem {@link com.tennis.tennisbooking.config.ClockConfig}).</p>
 */
@Service
@Transactional
public class BookingService {

	/** Số ngày tối đa khách được đặt trước (admin không bị giới hạn). */
	public static final int MAX_ADVANCE_DAYS = 14;
	/** Phải đặt sân trước giờ chơi tối thiểu 2 tiếng (áp dụng cho khách). */
	static final Duration MIN_BOOKING_NOTICE = Duration.ofHours(2);
	/** Chỉ được hủy đơn khi còn cách giờ chơi tối thiểu 2 tiếng. */
	static final Duration MIN_CANCEL_NOTICE = Duration.ofHours(2);
	/** Các trạng thái "đang chiếm chỗ" của một khung giờ (để xét đụng độ). */
	private static final EnumSet<BookingStatus> ACTIVE_STATUSES =
			EnumSet.of(BookingStatus.PENDING, BookingStatus.APPROVED);

	private final BookingRepository bookingRepository;
	private final CourtRepository courtRepository;
	private final TimeSlotRepository timeSlotRepository;
	private final UserRepository userRepository;
	private final Clock clock;

	public BookingService(BookingRepository bookingRepository, CourtRepository courtRepository,
			TimeSlotRepository timeSlotRepository, UserRepository userRepository, Clock clock) {
		this.bookingRepository = bookingRepository;
		this.courtRepository = courtRepository;
		this.timeSlotRepository = timeSlotRepository;
		this.userRepository = userRepository;
		this.clock = clock;
	}

	/**
	 * Tạo một đơn đặt sân mới ở trạng thái {@link BookingStatus#PENDING}.
	 *
	 * <p>Trình tự kiểm tra: nạp người dùng; KHÓA GHI dòng sân (chống đặt đồng thời);
	 * nạp khung giờ; kiểm tra sân đang hoạt động; kiểm tra ràng buộc thời gian
	 * (đã qua giờ / phải đặt trước 2 tiếng); kiểm tra giới hạn đặt trước 14 ngày (với khách);
	 * kiểm tra khung giờ chưa bị chiếm; cuối cùng tính tiền và lưu đơn.</p>
	 *
	 * @param userId     id người đặt
	 * @param courtId    id sân
	 * @param timeSlotId id khung giờ
	 * @param bookingDate ngày chơi
	 * @return đơn vừa tạo
	 * @throws BusinessException nếu vi phạm bất kỳ ràng buộc nào ở trên
	 */
	public Booking createBooking(Long userId, Long courtId, Long timeSlotId, LocalDate bookingDate) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new BusinessException("Không tìm thấy người dùng"));
		// Khóa dòng sân để các yêu cầu đồng thời cho cùng sân được xử lý tuần tự
		Court court = courtRepository.findByIdForUpdate(courtId)
				.orElseThrow(() -> new BusinessException("Không tìm thấy sân"));
		TimeSlot slot = timeSlotRepository.findById(timeSlotId)
				.orElseThrow(() -> new BusinessException("Không tìm thấy khung giờ"));

		if (court.getStatus() != CourtStatus.ACTIVE) {
			throw new BusinessException("Sân đang bảo trì, không thể đặt");
		}
		LocalDateTime now = LocalDateTime.now(clock);
		// Kiểm tra ràng buộc thời gian của khung giờ so với hiện tại và theo vai trò
		String timeError = bookingTimeError(LocalDateTime.of(bookingDate, slot.getStartTime()),
				now, user.getRole());
		if (timeError != null) {
			throw new BusinessException(timeError);
		}
		// Khách chỉ được đặt trước tối đa MAX_ADVANCE_DAYS ngày; admin không bị giới hạn
		if (user.getRole() != Role.ADMIN && bookingDate.isAfter(now.toLocalDate().plusDays(MAX_ADVANCE_DAYS))) {
			throw new BusinessException("Chỉ được đặt sân trước tối đa " + MAX_ADVANCE_DAYS + " ngày");
		}
		// Khóa và kiểm tra khung giờ đã bị chiếm bởi đơn PENDING/APPROVED nào chưa
		if (!bookingRepository.findActiveSlotBookingsForUpdate(
				courtId, bookingDate, timeSlotId, ACTIVE_STATUSES).isEmpty()) {
			throw new BusinessException("Sân đã được đặt trong khung giờ này");
		}

		Booking booking = new Booking(user, court, slot, bookingDate,
				calculatePrice(court, slot), BookingStatus.PENDING);
		return bookingRepository.save(booking);
	}

	/**
	 * Duyệt một đơn đang chờ: chuyển PENDING -> APPROVED.
	 *
	 * @throws BusinessException nếu đơn không ở trạng thái PENDING hoặc đã hết hạn
	 */
	public Booking approve(Long bookingId) {
		Booking booking = getPendingBooking(bookingId);
		booking.setStatus(BookingStatus.APPROVED);
		return booking;
	}

	/**
	 * Từ chối một đơn đang chờ: chuyển PENDING -> REJECTED.
	 *
	 * @throws BusinessException nếu đơn không ở trạng thái PENDING hoặc đã hết hạn
	 */
	public Booking reject(Long bookingId) {
		Booking booking = getPendingBooking(bookingId);
		booking.setStatus(BookingStatus.REJECTED);
		return booking;
	}

	/**
	 * Hoàn tác quyết định đã duyệt/từ chối, đưa đơn trở lại PENDING.
	 *
	 * <p>Khóa ghi theo thứ tự SÂN trước, ĐƠN sau (trùng thứ tự khóa của luồng đặt sân)
	 * để tránh deadlock. Chỉ hoàn tác được khi: đơn đang APPROVED hoặc REJECTED, và giờ
	 * chơi vẫn còn ở tương lai. Riêng với đơn đã bị từ chối, trước khi mở lại còn phải
	 * chắc chắn sân đang hoạt động và khung giờ hiện chưa bị đơn khác chiếm.</p>
	 *
	 * @throws BusinessException nếu không tìm thấy đơn, trạng thái không hợp lệ, đã qua giờ,
	 *                           sân đang bảo trì hoặc khung giờ đã bị chiếm
	 */
	public Booking undoDecision(Long bookingId) {
		// Khóa sân trước (qua bookingId), rồi khóa đơn — cùng thứ tự với createBooking
		Court court = courtRepository.findByBookingIdForUpdate(bookingId)
				.orElseThrow(() -> new BusinessException("Không tìm thấy đơn đặt sân"));
		Booking booking = bookingRepository.findByIdForUpdate(bookingId)
				.orElseThrow(() -> new BusinessException("Không tìm thấy đơn đặt sân"));
		if (booking.getStatus() != BookingStatus.APPROVED && booking.getStatus() != BookingStatus.REJECTED) {
			throw new BusinessException("Chỉ có thể hoàn tác đơn đã duyệt hoặc bị từ chối");
		}
		if (!startTime(booking).isAfter(LocalDateTime.now(clock))) {
			throw new BusinessException("Không thể thực hiện thao tác");
		}
		// Mở lại đơn đã từ chối: phải bảo đảm chỗ còn trống và sân còn hoạt động
		if (booking.getStatus() == BookingStatus.REJECTED) {
			if (court.getStatus() != CourtStatus.ACTIVE) {
				throw new BusinessException("Sân đang bảo trì, không thể hoàn tác đơn");
			}
			if (!bookingRepository.findActiveSlotBookingsForUpdate(
					court.getId(), booking.getBookingDate(), booking.getTimeSlot().getId(), ACTIVE_STATUSES).isEmpty()) {
				throw new BusinessException("Sân đã được đặt trong khung giờ này, không thể hoàn tác đơn");
			}
		}
		booking.setStatus(BookingStatus.PENDING);
		return booking;
	}

	/**
	 * Khách hủy đơn của chính mình.
	 *
	 * @param bookingId id đơn
	 * @param userId    id người yêu cầu hủy (phải là chủ đơn)
	 * @throws BusinessException nếu không phải chủ đơn, trạng thái không cho hủy, hoặc quá hạn hủy
	 */
	public Booking cancel(Long bookingId, Long userId) {
		Booking booking = findBooking(bookingId);
		if (!booking.getUser().getId().equals(userId)) {
			throw new BusinessException("Bạn không có quyền hủy đơn này");
		}
		if (!isCancellableStatus(booking)) {
			throw new BusinessException("Đơn ở trạng thái hiện tại không thể hủy");
		}
		if (!isWithinCancelWindow(booking)) {
			throw new BusinessException("Chỉ được hủy đơn trước giờ chơi ít nhất 2 tiếng");
		}
		booking.setStatus(BookingStatus.CANCELLED);
		return booking;
	}

	/**
	 * Tính tình trạng còn trống của tất cả khung giờ cho một sân vào một ngày.
	 *
	 * <p>Với mỗi khung giờ: nếu vi phạm ràng buộc thời gian thì trả lý do tương ứng;
	 * nếu đã có người đặt (PENDING/APPROVED) thì đánh dấu không trống; ngược lại là trống.</p>
	 *
	 * @param role vai trò người xem (admin không bị ràng buộc "đặt trước 2 tiếng")
	 */
	@Transactional(readOnly = true)
	public List<SlotAvailability> getAvailability(Long courtId, LocalDate date, Role role) {
		Set<Long> booked = new HashSet<>(bookingRepository.findBookedSlotIds(courtId, date, ACTIVE_STATUSES));
		LocalDateTime now = LocalDateTime.now(clock);
		return timeSlotRepository.findAllByOrderByStartTimeAsc().stream().map(slot -> {
			String timeError = bookingTimeError(LocalDateTime.of(date, slot.getStartTime()), now, role);
			if (timeError != null) {
				return new SlotAvailability(slot, false, timeError);
			}
			if (booked.contains(slot.getId())) {
				return new SlotAvailability(slot, false, "Đã có người đặt");
			}
			return new SlotAvailability(slot, true, null);
		}).toList();
	}

	/**
	 * Kiểm tra ràng buộc thời gian của một mốc bắt đầu chơi.
	 *
	 * @return thông điệp lỗi nếu vi phạm, hoặc {@code null} nếu hợp lệ
	 */
	private String bookingTimeError(LocalDateTime start, LocalDateTime now, Role role) {
		if (!start.isAfter(now)) {
			return "Khung giờ này đã qua, vui lòng chọn thời gian khác";
		}
		// Khách phải đặt trước ít nhất 2 tiếng; admin được miễn
		if (role != Role.ADMIN && now.isAfter(start.minus(MIN_BOOKING_NOTICE))) {
			return "Chỉ được đặt sân trước giờ chơi ít nhất 2 tiếng";
		}
		return null;
	}

	/** Lấy danh sách đơn của một người, kèm cờ hủy được/hết hạn, dùng cho trang "Đơn của tôi". */
	@Transactional(readOnly = true)
	public List<BookingView> getBookingViewsOfUser(Long userId) {
		LocalDateTime now = LocalDateTime.now(clock);
		return bookingRepository.findByUser_IdOrderByCreatedAtDesc(userId).stream()
				.map(b -> toView(b, now))
				.toList();
	}

	/** Kiểm tra đơn còn trong hạn hủy so với thời điểm hiện tại. */
	private boolean isWithinCancelWindow(Booking booking) {
		return isWithinCancelWindow(booking, LocalDateTime.now(clock));
	}

	/** Đơn còn trong hạn hủy nếu "bây giờ" chưa vượt mốc (giờ chơi trừ 2 tiếng). */
	private boolean isWithinCancelWindow(Booking booking, LocalDateTime now) {
		return !now.isAfter(startTime(booking).minus(MIN_CANCEL_NOTICE));
	}

	/**
	 * Trạng thái có cho phép hủy không: đơn phải đang PENDING/APPROVED. Đơn đã APPROVED
	 * thì chỉ admin mới được hủy (khách không tự hủy đơn đã duyệt).
	 */
	private boolean isCancellableStatus(Booking booking) {
		return ACTIVE_STATUSES.contains(booking.getStatus())
				&& (booking.getStatus() != BookingStatus.APPROVED || booking.getUser().getRole() == Role.ADMIN);
	}

	/** Ghép ngày chơi với giờ bắt đầu của khung giờ thành mốc bắt đầu chơi. */
	private LocalDateTime startTime(Booking booking) {
		return LocalDateTime.of(booking.getBookingDate(), booking.getTimeSlot().getStartTime());
	}

	/** Đơn được coi là HẾT HẠN khi vẫn ở PENDING mà giờ chơi đã tới/đã qua. */
	private boolean isExpired(Booking booking, LocalDateTime now) {
		return booking.getStatus() == BookingStatus.PENDING && !startTime(booking).isAfter(now);
	}

	/** Gói một đơn thành {@link BookingView} với cờ hủy được và hết hạn tính theo "now". */
	private BookingView toView(Booking booking, LocalDateTime now) {
		return new BookingView(booking,
				isCancellableStatus(booking) && isWithinCancelWindow(booking, now),
				isExpired(booking, now));
	}

	/** Lấy danh sách đơn thô của một người (không kèm cờ hiển thị). */
	@Transactional(readOnly = true)
	public List<Booking> getBookingsOfUser(Long userId) {
		return bookingRepository.findByUser_IdOrderByCreatedAtDesc(userId);
	}

	/** Lấy đơn theo trạng thái; nếu {@code status} null thì lấy tất cả (mới nhất trước). */
	@Transactional(readOnly = true)
	public List<Booking> getBookings(BookingStatus status) {
		return status == null
				? bookingRepository.findAllByOrderByCreatedAtDesc()
				: bookingRepository.findByStatusOrderByCreatedAtDesc(status);
	}

	/** Như {@link #getBookings(BookingStatus)} nhưng trả về dạng {@link BookingView}. */
	@Transactional(readOnly = true)
	public List<BookingView> getBookingViews(BookingStatus status) {
		LocalDateTime now = LocalDateTime.now(clock);
		return getBookings(status).stream().map(booking -> toView(booking, now)).toList();
	}

	/** Tra cứu đơn cho màn hình quản trị: lọc theo bộ lọc trạng thái và từ khóa (có cả thông tin khách). */
	@Transactional(readOnly = true)
	public List<BookingView> searchAdminBookings(BookingFilter status, String query) {
		return filterBookings(getBookingViews(status == null ? null : status.getBookingStatus()), status, query, true);
	}

	/** Tra cứu đơn cho khách: chỉ trong phạm vi đơn của chính họ (không tìm theo thông tin khách). */
	@Transactional(readOnly = true)
	public List<BookingView> searchUserBookings(Long userId, BookingFilter status, String query) {
		return filterBookings(getBookingViewsOfUser(userId), status, query, false);
	}

	/**
	 * Lọc danh sách đơn theo bộ lọc trạng thái và từ khóa tìm kiếm.
	 *
	 * <p>Quy tắc theo bộ lọc: EXPIRED chỉ giữ các đơn hết hạn; PENDING loại bỏ các đơn
	 * đã hết hạn (để không lẫn lộn); các bộ lọc còn lại so khớp theo trạng thái nền.</p>
	 *
	 * @param includeCustomer có cho phép tìm theo tên/sđt khách hay không (true cho admin)
	 */
	private List<BookingView> filterBookings(List<BookingView> bookings, BookingFilter status, String query,
			boolean includeCustomer) {
		String keyword = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
		return bookings.stream()
				.filter(view -> status == null || (status == BookingFilter.EXPIRED
						? view.isExpired() : view.getBooking().getStatus() == status.getBookingStatus()
								&& (status != BookingFilter.PENDING || !view.isExpired())))
				.filter(view -> matchesSearch(view.getBooking(), keyword, includeCustomer))
				.toList();
	}

	/** So khớp từ khóa với mã đơn, tên/mã sân, ngày chơi (và tên/sđt khách nếu là admin). */
	private boolean matchesSearch(Booking booking, String keyword, boolean includeCustomer) {
		if (keyword.isEmpty()) {
			return true;
		}
		return containsText("#" + booking.getId(), keyword)
				|| containsText(booking.getCourt().getName(), keyword)
				|| containsText(booking.getCourt().getCode(), keyword)
				|| containsText(booking.getBookingDate().toString(), keyword)
				|| (includeCustomer && (containsText(booking.getUser().getFullName(), keyword)
						|| containsText(booking.getUser().getPhone(), keyword)));
	}

	/** Chứa chuỗi con không phân biệt hoa thường; an toàn với giá trị null. */
	private boolean containsText(String value, String keyword) {
		return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
	}

	/** Danh sách đơn đang chờ duyệt, cũ nhất trước (hàng đợi xử lý của admin). */
	@Transactional(readOnly = true)
	public List<Booking> getPendingBookings() {
		return bookingRepository.findByStatusOrderByCreatedAtAsc(BookingStatus.PENDING);
	}

	/**
	 * Lấy đơn đang chờ duyệt để xử lý (duyệt/từ chối), đồng thời kiểm tra điều kiện.
	 *
	 * @throws BusinessException nếu đơn không ở PENDING hoặc đã hết hạn (qua giờ chơi)
	 */
	private Booking getPendingBooking(Long bookingId) {
		Booking booking = findBooking(bookingId);
		if (booking.getStatus() != BookingStatus.PENDING) {
			throw new BusinessException("Chỉ có thể xử lý đơn đang chờ duyệt");
		}
		if (isExpired(booking, LocalDateTime.now(clock))) {
			throw new BusinessException("Đơn đặt sân đã hết hạn, không thể duyệt hoặc từ chối");
		}
		return booking;
	}

	/** Tìm đơn theo id hoặc ném ngoại lệ nghiệp vụ nếu không có. */
	private Booking findBooking(Long bookingId) {
		return bookingRepository.findById(bookingId)
				.orElseThrow(() -> new BusinessException("Không tìm thấy đơn đặt sân"));
	}

	/**
	 * Tính tổng tiền của đơn = đơn giá/giờ của sân nhân theo độ dài khung giờ (phút/60),
	 * làm tròn tới 2 chữ số thập phân theo quy tắc HALF_UP. Dùng {@link BigDecimal}
	 * để bảo đảm chính xác khi tính tiền.
	 */
	private BigDecimal calculatePrice(Court court, TimeSlot slot) {
		long minutes = Duration.between(slot.getStartTime(), slot.getEndTime()).toMinutes();
		return court.getPricePerHour()
				.multiply(BigDecimal.valueOf(minutes))
				.divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
	}
}
