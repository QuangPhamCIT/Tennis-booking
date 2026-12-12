package com.tennis.tennisbooking.service;

import com.tennis.tennisbooking.dto.TimeSlotForm;
import com.tennis.tennisbooking.entity.TimeSlot;
import com.tennis.tennisbooking.exception.BusinessException;
import com.tennis.tennisbooking.repository.BookingRepository;
import com.tennis.tennisbooking.repository.TimeSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service quản lý khung giờ (phía quản trị): liệt kê, thêm, sửa, xóa.
 *
 * <p>Ràng buộc nghiệp vụ quan trọng: không cho hai khung giờ chồng lấn nhau, và không
 * cho sửa/xóa khung giờ đã phát sinh đơn đặt (giữ toàn vẹn dữ liệu lịch sử).</p>
 */
@Service
@Transactional
public class TimeSlotService {

	private final TimeSlotRepository timeSlotRepository;
	private final BookingRepository bookingRepository;

	public TimeSlotService(TimeSlotRepository timeSlotRepository, BookingRepository bookingRepository) {
		this.timeSlotRepository = timeSlotRepository;
		this.bookingRepository = bookingRepository;
	}

	/** Lấy tất cả khung giờ theo thứ tự giờ bắt đầu tăng dần. */
	@Transactional(readOnly = true)
	public List<TimeSlot> findAll() {
		return timeSlotRepository.findAllByOrderByStartTimeAsc();
	}

	/** Lấy một khung giờ theo id, ném ngoại lệ nếu không tồn tại. */
	@Transactional(readOnly = true)
	public TimeSlot get(Long id) {
		return timeSlotRepository.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy khung giờ"));
	}

	/** Thêm khung giờ mới sau khi kiểm tra hợp lệ (không chồng lấn). */
	public TimeSlot create(TimeSlotForm form) {
		validate(form, null);
		return timeSlotRepository.save(new TimeSlot(form.getStartTime(), form.getEndTime()));
	}

	/**
	 * Cập nhật khung giờ. Chặn sửa nếu khung giờ đã có đơn đặt, rồi mới kiểm tra chồng lấn.
	 *
	 * @throws BusinessException nếu khung giờ đã phát sinh đơn, hoặc dữ liệu không hợp lệ
	 */
	public TimeSlot update(Long id, TimeSlotForm form) {
		TimeSlot slot = get(id);
		if (bookingRepository.existsByTimeSlot_Id(id)) {
			throw new BusinessException("Khung giờ đã có đơn đặt sân, không thể sửa");
		}
		validate(form, id);
		slot.setStartTime(form.getStartTime());
		slot.setEndTime(form.getEndTime());
		return slot;
	}

	/**
	 * Xóa khung giờ. Chặn xóa nếu khung giờ đã có đơn đặt.
	 *
	 * @throws BusinessException nếu khung giờ đã phát sinh đơn
	 */
	public void delete(Long id) {
		TimeSlot slot = get(id);
		if (bookingRepository.existsByTimeSlot_Id(id)) {
			throw new BusinessException("Khung giờ đã có đơn đặt sân, không thể xóa");
		}
		timeSlotRepository.delete(slot);
	}

	/**
	 * Kiểm tra tính hợp lệ của khung giờ.
	 *
	 * <p>Khung giờ chồng lấn sẽ làm hai khách đặt trùng thời gian mà không bị phát hiện,
	 * nên bắt buộc: (1) giờ kết thúc sau giờ bắt đầu; (2) không giao với bất kỳ khung giờ
	 * nào khác. Điều kiện giao nhau: start &lt; end_khác VÀ start_khác &lt; end.</p>
	 *
	 * @param form   dữ liệu khung giờ cần kiểm tra
	 * @param selfId id của chính khung giờ đang sửa (để bỏ qua khi so trùng); null khi thêm mới
	 */
	private void validate(TimeSlotForm form, Long selfId) {
		if (!form.getStartTime().isBefore(form.getEndTime())) {
			throw new BusinessException("Giờ kết thúc phải sau giờ bắt đầu");
		}
		boolean overlap = timeSlotRepository.findAll().stream()
				.filter(s -> !s.getId().equals(selfId))
				.anyMatch(s -> s.getStartTime().isBefore(form.getEndTime())
						&& form.getStartTime().isBefore(s.getEndTime()));
		if (overlap) {
			throw new BusinessException("Khung giờ bị trùng hoặc chồng lấn với khung giờ đã có");
		}
	}
}
