package com.tennis.tennisbooking.repository;

import com.tennis.tennisbooking.entity.Booking;
import com.tennis.tennisbooking.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Repository cho thực thể {@link Booking} — nơi tập trung các truy vấn đặt sân.
 *
 * <p>Điểm đáng chú ý:
 * <ul>
 *   <li>Các phương thức {@code ...ForUpdate} dùng khóa bi quan để chống đặt trùng
 *       khi có truy cập đồng thời.</li>
 *   <li>{@code @EntityGraph} nạp sẵn (eager) các quan hệ user/court/timeSlot trong cùng
 *       một truy vấn, tránh lỗi N+1 query khi hiển thị danh sách đơn.</li>
 * </ul></p>
 */
public interface BookingRepository extends JpaRepository<Booking, Long> {

	/** Lấy đơn theo id kèm KHÓA GHI (dùng khi duyệt/từ chối/hoàn tác đơn). */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select b from Booking b where b.id = :id")
	Optional<Booking> findByIdForUpdate(@Param("id") Long id);

	/**
	 * Lấy (và khóa ghi) các đơn đang chiếm chỗ của một sân, tại một ngày và khung giờ,
	 * với các trạng thái cho trước. Dùng để kiểm tra đụng độ chỗ trước khi tạo/hoàn tác đơn.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select b from Booking b where b.court.id = :courtId and b.bookingDate = :date "
			+ "and b.timeSlot.id = :slotId and b.status in :statuses")
	List<Booking> findActiveSlotBookingsForUpdate(@Param("courtId") Long courtId,
			@Param("date") LocalDate date, @Param("slotId") Long slotId,
			@Param("statuses") Collection<BookingStatus> statuses);

	/** Sân có đơn (ở các trạng thái cho trước) vào ngày sau {@code bookingDate} hay không. */
	boolean existsByCourt_IdAndStatusInAndBookingDateGreaterThan(
			Long courtId, Collection<BookingStatus> statuses, LocalDate bookingDate);

	/** Sân có đơn trong ngày {@code bookingDate} với giờ bắt đầu >= {@code startTime} hay không. */
	boolean existsByCourt_IdAndStatusInAndBookingDateAndTimeSlot_StartTimeGreaterThanEqual(
			Long courtId, Collection<BookingStatus> statuses, LocalDate bookingDate,
			java.time.LocalTime startTime);

	/** Lấy danh sách id khung giờ đã bị đặt của một sân trong một ngày (để tô "đã có người đặt"). */
	@Query("select b.timeSlot.id from Booking b where b.court.id = :courtId "
			+ "and b.bookingDate = :date and b.status in :statuses")
	List<Long> findBookedSlotIds(@Param("courtId") Long courtId, @Param("date") LocalDate date,
			@Param("statuses") Collection<BookingStatus> statuses);

	/** Sân đã từng có bất kỳ đơn nào chưa (dùng để chặn xóa sân). */
	boolean existsByCourt_Id(Long courtId);

	/** Lịch sử đặt của một người, mới nhất trước; nạp sẵn user/court/timeSlot. */
	@EntityGraph(attributePaths = { "user", "court", "timeSlot" })
	List<Booking> findByUser_IdOrderByCreatedAtDesc(Long userId);

	/** Đơn theo trạng thái, cũ nhất trước (dùng cho hàng đợi chờ duyệt). */
	@EntityGraph(attributePaths = { "user", "court", "timeSlot" })
	List<Booking> findByStatusOrderByCreatedAtAsc(BookingStatus status);

	/** Đơn theo trạng thái, mới nhất trước. */
	@EntityGraph(attributePaths = { "user", "court", "timeSlot" })
	List<Booking> findByStatusOrderByCreatedAtDesc(BookingStatus status);

	/** Toàn bộ đơn, mới nhất trước (màn hình quản trị khi không lọc trạng thái). */
	@EntityGraph(attributePaths = { "user", "court", "timeSlot" })
	List<Booking> findAllByOrderByCreatedAtDesc();

	/** Khung giờ đã từng có đơn nào chưa (dùng để chặn sửa/xóa khung giờ). */
	boolean existsByTimeSlot_Id(Long timeSlotId);
}
