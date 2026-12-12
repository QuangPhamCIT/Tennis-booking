package com.tennis.tennisbooking;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * Lớp cấu hình cho phép đóng gói ứng dụng thành file WAR và triển khai (deploy)
 * lên một servlet container bên ngoài (ví dụ Tomcat cài sẵn), thay vì chỉ chạy
 * bằng embedded Tomcat.
 *
 * <p>Vì {@code pom.xml} khai báo {@code <packaging>war</packaging>} nên cần lớp này
 * để container bên ngoài biết lớp cấu hình gốc của ứng dụng.</p>
 */
public class ServletInitializer extends SpringBootServletInitializer {

	/**
	 * Khai báo lớp cấu hình gốc ({@link TennisBookingApplication}) cho servlet container ngoài.
	 */
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(TennisBookingApplication.class);
	}

}
