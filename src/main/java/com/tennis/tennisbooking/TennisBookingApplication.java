package com.tennis.tennisbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi động (entry point) của ứng dụng đặt sân tennis.
 *
 * <p>Annotation {@code @SpringBootApplication} gộp ba annotation:
 * {@code @Configuration} (lớp cấu hình), {@code @EnableAutoConfiguration}
 * (tự cấu hình theo thư viện có trong classpath) và {@code @ComponentScan}
 * (quét bean trong gói {@code com.tennis.tennisbooking} và các gói con).</p>
 */
@SpringBootApplication
public class TennisBookingApplication {

	/**
	 * Hàm main: nạp Spring context và chạy embedded Tomcat khi chạy ở chế độ ứng dụng độc lập.
	 *
	 * @param args tham số dòng lệnh truyền cho Spring Boot
	 */
	public static void main(String[] args) {
		SpringApplication.run(TennisBookingApplication.class, args);
	}

}
