package com.tennis.tennisbooking.entity;

import com.tennis.tennisbooking.enums.BookingStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Thực thể Đơn đặt sân — ánh xạ tới bảng {@code bookings}.
 *
 * <p>Một đơn đặt sân nối ba thực thể: người đặt ({@link User}), sân ({@link Court})
 * và khung giờ ({@link TimeSlot}) trong một ngày cụ thể ({@link #bookingDate}),
 * kèm tổng tiền và trạng thái xử lý.</p>
 *
 * <p>Hai chỉ mục (index) được khai báo nhằm tăng tốc các truy vấn thường dùng:
 * <ul>
 *   <li>{@code idx_bookings_schedule} (court_id, booking_date, time_slot_id, status):
 *       kiểm tra một sân đã bị đặt ở khung giờ/ngày nào chưa.</li>
 *   <li>{@code idx_bookings_user_created} (user_id, created_at):
 *       liệt kê lịch sử đặt của một người theo thời gian.</li>
 * </ul>
 * Các quan hệ {@code @ManyToOne} dùng {@code FetchType.LAZY} để tránh tải thừa dữ liệu.</p>
 */
@Entity
@Table(name = "bookings", indexes = {
		@Index(name = "idx_bookings_schedule", columnList = "court_id, booking_date, time_slot_id, status"),
		@Index(name = "idx_bookings_user_created", columnList = "user_id, created_at")
})
public class Booking {

	/** Khóa chính, tự tăng. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Người đặt (khóa ngoại {@code user_id}). */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	/** Sân được đặt (khóa ngoại {@code court_id}). */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "court_id", nullable = false)
	private Court court;

	/** Khung giờ được đặt (khóa ngoại {@code time_slot_id}). */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "time_slot_id", nullable = false)
	private TimeSlot timeSlot;

	/** Ngày chơi, cột {@code booking_date}. */
	@Column(name = "booking_date", nullable = false)
	private LocalDate bookingDate;

	/** Tổng tiền của đơn (đơn giá sân nhân theo độ dài khung giờ). */
	@DecimalMin("0.0")
	@Digits(integer = 10, fraction = 2)
	@Column(name = "total_price", nullable = false, precision = 12, scale = 2)
	private BigDecimal totalPrice;

	/** Trạng thái đơn (PENDING/APPROVED/REJECTED/CANCELLED). */
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private BookingStatus status;

	/** Thời điểm tạo đơn; chỉ ghi một lần ({@code updatable = false}). */
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	/** Hàm dựng không tham số cho JPA. */
	protected Booking() {
	}

	/**
	 * Tạo đơn đặt sân mới.
	 *
	 * @param user        người đặt
	 * @param court       sân
	 * @param timeSlot    khung giờ
	 * @param bookingDate ngày chơi
	 * @param totalPrice  tổng tiền đã tính sẵn
	 * @param status      trạng thái ban đầu (thường là PENDING)
	 */
	public Booking(User user, Court court, TimeSlot timeSlot, LocalDate bookingDate,
			BigDecimal totalPrice, BookingStatus status) {
		this.user = user;
		this.court = court;
		this.timeSlot = timeSlot;
		this.bookingDate = bookingDate;
		this.totalPrice = totalPrice;
		this.status = status;
	}

	/**
	 * Callback JPA chạy ngay trước khi lưu lần đầu: gán thời điểm tạo nếu chưa có.
	 * Nhờ đó {@code created_at} luôn được điền tự động mà nghiệp vụ không phải lo.
	 */
	@PrePersist
	void setCreationTime() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}

	// ----- Getter/Setter -----

	public Long getId() {
		return id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Court getCourt() {
		return court;
	}

	public void setCourt(Court court) {
		this.court = court;
	}

	public TimeSlot getTimeSlot() {
		return timeSlot;
	}

	public void setTimeSlot(TimeSlot timeSlot) {
		this.timeSlot = timeSlot;
	}

	public LocalDate getBookingDate() {
		return bookingDate;
	}

	public void setBookingDate(LocalDate bookingDate) {
		this.bookingDate = bookingDate;
	}

	public BigDecimal getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(BigDecimal totalPrice) {
		this.totalPrice = totalPrice;
	}

	public BookingStatus getStatus() {
		return status;
	}

	public void setStatus(BookingStatus status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}
