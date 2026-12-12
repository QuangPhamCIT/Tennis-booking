package com.tennis.tennisbooking.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalTime;

/**
 * Thực thể Khung giờ — ánh xạ tới bảng {@code time_slots}.
 *
 * <p>Mỗi khung giờ là một khoảng thời gian trong ngày (giờ bắt đầu — giờ kết thúc)
 * mà khách có thể đặt sân, ví dụ 06:00–07:00. Cặp (start_time, end_time) là duy nhất.</p>
 */
@Entity
@Table(name = "time_slots", uniqueConstraints = {
		@UniqueConstraint(name = "uk_time_slots_start_end", columnNames = { "start_time", "end_time" })
})
public class TimeSlot {

	/** Khóa chính, tự tăng. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Giờ bắt đầu, cột {@code start_time}. */
	@Column(name = "start_time", nullable = false)
	private LocalTime startTime;

	/** Giờ kết thúc, cột {@code end_time}. */
	@Column(name = "end_time", nullable = false)
	private LocalTime endTime;

	/** Hàm dựng không tham số cho JPA. */
	protected TimeSlot() {
	}

	/**
	 * @param startTime giờ bắt đầu
	 * @param endTime   giờ kết thúc (phải sau giờ bắt đầu)
	 */
	public TimeSlot(LocalTime startTime, LocalTime endTime) {
		this.startTime = startTime;
		this.endTime = endTime;
	}

	// ----- Getter/Setter -----

	public Long getId() {
		return id;
	}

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
