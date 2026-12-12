package com.tennis.tennisbooking.repository;

import com.tennis.tennisbooking.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository cho thực thể {@link TimeSlot}.
 */
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

	/** Lấy toàn bộ khung giờ, sắp xếp tăng dần theo giờ bắt đầu (để hiển thị đúng thứ tự). */
	List<TimeSlot> findAllByOrderByStartTimeAsc();
}
