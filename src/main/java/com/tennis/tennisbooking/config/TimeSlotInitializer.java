package com.tennis.tennisbooking.config;

import com.tennis.tennisbooking.entity.TimeSlot;
import com.tennis.tennisbooking.repository.TimeSlotRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Tạo sẵn dữ liệu khung giờ (time slot) mặc định khi khởi động.
 *
 * <p>Nếu bảng {@code time_slots} còn trống, sinh ra các khung giờ dài 1 tiếng
 * liên tiếp từ 06:00 đến 22:00 (06-07, 07-08, ... 21-22). Nếu bảng đã có dữ liệu
 * thì không làm gì, tránh tạo trùng.</p>
 */
@Component
public class TimeSlotInitializer implements ApplicationRunner {

	private final TimeSlotRepository timeSlotRepository;

	public TimeSlotInitializer(TimeSlotRepository timeSlotRepository) {
		this.timeSlotRepository = timeSlotRepository;
	}

	/** Sinh các khung giờ 1 tiếng từ 06:00 đến 22:00 nếu bảng khung giờ đang rỗng. */
	@Override
	public void run(ApplicationArguments args) {
		// Đã có dữ liệu thì bỏ qua để không tạo trùng
		if (timeSlotRepository.count() > 0) {
			return;
		}
		List<TimeSlot> slots = new ArrayList<>();
		for (int hour = 6; hour < 22; hour++) {
			slots.add(new TimeSlot(LocalTime.of(hour, 0), LocalTime.of(hour + 1, 0)));
		}
		timeSlotRepository.saveAll(slots);
	}
}
