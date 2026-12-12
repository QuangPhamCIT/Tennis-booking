package com.tennis.tennisbooking.repository;

import com.tennis.tennisbooking.entity.Court;
import com.tennis.tennisbooking.enums.CourtStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repository cho thực thể {@link Court}.
 *
 * <p>Ngoài các truy vấn kiểm tra trùng mã/tên và lọc theo trạng thái, repository này
 * còn có hai truy vấn dùng khóa bi quan ({@code PESSIMISTIC_WRITE}) để khóa dòng sân
 * khi đặt/hoàn tác đơn, nhằm chống tình trạng hai người đặt trùng khung giờ do truy cập
 * đồng thời (race condition).</p>
 */
public interface CourtRepository extends JpaRepository<Court, Long> {

	/** Kiểm tra trùng mã sân, bỏ qua chính bản ghi đang sửa (phân biệt hoa thường). */
	boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

	/** Kiểm tra trùng tên sân, bỏ qua chính bản ghi đang sửa. */
	boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

	/** Kiểm tra trùng mã sân (khi thêm mới). */
	boolean existsByCodeIgnoreCase(String code);

	/** Kiểm tra trùng tên sân (khi thêm mới). */
	boolean existsByNameIgnoreCase(String name);

	/** Lấy danh sách sân theo trạng thái. */
	List<Court> findByStatus(CourtStatus status);

	/** Lấy danh sách sân theo trạng thái, sắp xếp theo id tăng dần. */
	List<Court> findByStatusOrderByIdAsc(CourtStatus status);

	/**
	 * Lấy sân theo id và KHÓA GHI dòng đó cho tới hết giao dịch.
	 * Dùng khi tạo đơn đặt để các yêu cầu đồng thời cho cùng một sân được xử lý tuần tự.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select c from Court c where c.id = :id")
	Optional<Court> findByIdForUpdate(@Param("id") Long id);

	/**
	 * Khóa ghi dòng sân tương ứng với một đơn đặt (tìm sân qua bookingId).
	 * Dùng khi hoàn tác đơn để khóa đúng thứ tự tài nguyên, tránh deadlock.
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select c from Court c where c.id = (select b.court.id from Booking b where b.id = :bookingId)")
	Optional<Court> findByBookingIdForUpdate(@Param("bookingId") Long bookingId);
}
