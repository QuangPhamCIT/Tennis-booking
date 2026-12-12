package com.tennis.tennisbooking.service;

import com.tennis.tennisbooking.dto.CourtForm;
import com.tennis.tennisbooking.entity.Court;
import com.tennis.tennisbooking.enums.BookingStatus;
import com.tennis.tennisbooking.enums.CourtStatus;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.repository.BookingRepository;
import com.tennis.tennisbooking.repository.CourtRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

/**
 * Service quản lý sân tennis: liệt kê, xem, thêm, sửa, đổi trạng thái và xóa.
 *
 * <p>Các quy tắc nghiệp vụ chính:
 * <ul>
 *   <li>Mã sân và tên sân phải duy nhất (không phân biệt hoa thường).</li>
 *   <li>Không chuyển sân sang BẢO TRÌ khi sân còn lịch đặt sắp tới đang chờ duyệt/đã duyệt.</li>
 *   <li>Không xóa sân đã phát sinh đơn (chỉ được chuyển sang bảo trì).</li>
 * </ul></p>
 */
@Service
@Transactional
public class CourtService {

	private final CourtRepository courtRepository;
	private final BookingRepository bookingRepository;
	private final Clock clock;

	public CourtService(CourtRepository courtRepository, BookingRepository bookingRepository, Clock clock) {
		this.courtRepository = courtRepository;
		this.bookingRepository = bookingRepository;
		this.clock = clock;
	}

	/** Lấy tất cả sân, sắp xếp theo id (màn hình quản trị). */
	@Transactional(readOnly = true)
	public List<Court> findAll() {
		return courtRepository.findAll(Sort.by("id"));
	}

	/** Lấy một sân theo id, ném ngoại lệ nếu không tồn tại. */
	@Transactional(readOnly = true)
	public Court get(Long id) {
		return courtRepository.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy sân"));
	}

	/** Lấy danh sách sân đang hoạt động (hiển thị cho khách ở trang chủ). */
	@Transactional(readOnly = true)
	public List<Court> findActive() {
		return courtRepository.findByStatusOrderByIdAsc(CourtStatus.ACTIVE);
	}

	/**
	 * Thêm sân mới. Mã sân được chuẩn hóa in hoa; kiểm tra trùng mã và tên trước khi lưu.
	 *
	 * @throws BusinessException nếu mã hoặc tên sân đã tồn tại
	 */
	public Court create(CourtForm form) {
		String code = form.getCode().trim().toUpperCase();
		String name = form.getName().trim();
		if (courtRepository.existsByCodeIgnoreCase(code)) {
			throw new BusinessException("Mã sân \"" + code + "\" đã tồn tại");
		}
		if (courtRepository.existsByNameIgnoreCase(name)) {
			throw new BusinessException("Tên sân \"" + name + "\" đã tồn tại");
		}
		return courtRepository.save(new Court(code, name, clean(form.getDescription()),
				form.getPricePerHour(), form.getStatus()));
	}

	/**
	 * Cập nhật thông tin sân. Kiểm tra trùng mã/tên với các sân KHÁC (loại trừ chính nó).
	 *
	 * @throws BusinessException nếu mã hoặc tên trùng với sân khác
	 */
	public Court update(Long id, CourtForm form) {
		Court court = get(id);
		String code = form.getCode().trim().toUpperCase();
		String name = form.getName().trim();
		if (courtRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
			throw new BusinessException("Mã sân \"" + code + "\" đã tồn tại");
		}
		if (courtRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
			throw new BusinessException("Tên sân \"" + name + "\" đã tồn tại");
		}
		court.setCode(code);
		court.setName(name);
		court.setDescription(clean(form.getDescription()));
		court.setPricePerHour(form.getPricePerHour());
		court.setStatus(form.getStatus());
		return court;
	}

	/**
	 * Đổi trạng thái sân (ACTIVE &lt;-&gt; MAINTENANCE).
	 *
	 * <p>Khóa ghi dòng sân trước khi đổi. Không cho chuyển sang BẢO TRÌ nếu sân còn
	 * lịch đặt sắp tới đang hoạt động, tránh "hủy ngầm" các đơn khách đã đặt.</p>
	 *
	 * @throws BusinessException nếu không tìm thấy sân, hoặc còn lịch đặt khi muốn bảo trì
	 */
	public Court changeStatus(Long id, CourtStatus status) {
		Court court = courtRepository.findByIdForUpdate(id)
				.orElseThrow(() -> new BusinessException("Không tìm thấy sân"));
		if (status == CourtStatus.MAINTENANCE && hasUpcomingActiveBookings(id)) {
			throw new BusinessException(
					"Không thể chuyển sang bảo trì vì sân này còn lịch đặt đang chờ duyệt hoặc đã được duyệt!");
		}
		court.setStatus(status);
		return court;
	}

	/**
	 * Kiểm tra sân còn đơn PENDING/APPROVED cho thời điểm từ "bây giờ" trở đi hay không.
	 *
	 * <p>Gồm hai phần: (1) các ngày trong tương lai; (2) trong chính ngày hôm nay nhưng
	 * khung giờ bắt đầu từ giờ hiện tại trở đi.</p>
	 */
	private boolean hasUpcomingActiveBookings(Long courtId) {
		LocalDate today = LocalDate.now(clock);
		EnumSet<BookingStatus> activeStatuses =
				EnumSet.of(BookingStatus.PENDING, BookingStatus.APPROVED);
		return bookingRepository.existsByCourt_IdAndStatusInAndBookingDateGreaterThan(
				courtId, activeStatuses, today)
				|| bookingRepository.existsByCourt_IdAndStatusInAndBookingDateAndTimeSlot_StartTimeGreaterThanEqual(
						courtId, activeStatuses, today, LocalTime.now(clock));
	}

	/**
	 * Xóa sân. Chỉ xóa được khi sân chưa từng có đơn nào; nếu đã có đơn thì yêu cầu
	 * chuyển sang bảo trì thay vì xóa (bảo toàn dữ liệu lịch sử).
	 *
	 * @throws BusinessException nếu sân đã có đơn đặt
	 */
	public void delete(Long id) {
		Court court = get(id);
		if (bookingRepository.existsByCourt_Id(id)) {
			throw new BusinessException("Sân đã có đơn đặt nên không thể xóa, hãy chuyển sang trạng thái bảo trì");
		}
		courtRepository.delete(court);
	}

	/** Chuẩn hóa chuỗi mô tả: rỗng/toàn khoảng trắng -> null, ngược lại cắt khoảng trắng thừa. */
	private String clean(String text) {
		return text == null || text.isBlank() ? null : text.trim();
	}
}
