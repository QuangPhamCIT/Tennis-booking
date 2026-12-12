package com.tennis.tennisbooking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Cấu hình bean {@link Clock} cho toàn ứng dụng.
 *
 * <p>Mục đích: tách việc "lấy thời gian hiện tại" khỏi nghiệp vụ. Thay vì gọi
 * {@code LocalDateTime.now()} trực tiếp, các service tiêm (inject) {@link Clock}
 * và gọi {@code LocalDateTime.now(clock)}. Nhờ đó khi viết unit test có thể thay
 * bằng {@code Clock.fixed(...)} để cố định thời gian, giúp kiểm thử các ràng buộc
 * theo giờ (đặt trước 2 tiếng, giới hạn 14 ngày...) một cách tất định.</p>
 */
@Configuration
public class ClockConfig {

	/** Trả về đồng hồ theo múi giờ mặc định của hệ thống. */
	@Bean
	public Clock clock() {
		return Clock.systemDefaultZone();
	}
}
