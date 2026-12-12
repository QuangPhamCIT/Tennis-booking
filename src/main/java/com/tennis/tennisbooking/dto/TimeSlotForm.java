package com.tennis.tennisbooking.dto;

import com.tennis.tennisbooking.entity.TimeSlot;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalTime;

/**
 * DTO cho form Thêm/Sửa khung giờ (phía quản trị).
 *
 * <p>{@code @DateTimeFormat(ISO.TIME)} giúp Spring chuyển chuỗi "HH:mm" từ input
 * kiểu {@code time} của HTML sang {@link LocalTime}.</p>
 */
public class TimeSlotForm {

	/** Giờ bắt đầu: bắt buộc. */
	@NotNull(message = "Vui lòng chọn giờ bắt đầu")
	@DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
	private LocalTime startTime;

	/** Giờ kết thúc: bắt buộc (nghiệp vụ yêu cầu phải sau giờ bắt đầu). */
	@NotNull(message = "Vui lòng chọn giờ kết thúc")
	@DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
	private LocalTime endTime;

	/**
	 * Tạo form từ một {@link TimeSlot} có sẵn để đổ lên màn hình chỉnh sửa.
	 */
	public static TimeSlotForm from(TimeSlot slot) {
		TimeSlotForm form = new TimeSlotForm();
		form.startTime = slot.getStartTime();
		form.endTime = slot.getEndTime();
		return form;
	}

	// ----- Getter/Setter -----

	public LocalTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}

	public LocalTime getEndTime() {
		return endTime;
	}

	public void setEndTime(LocalTime endTime) {
		this.endTime = endTime;
	}
}
