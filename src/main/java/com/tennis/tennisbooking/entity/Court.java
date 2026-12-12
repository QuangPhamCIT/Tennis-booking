package com.tennis.tennisbooking.entity;

import com.tennis.tennisbooking.enums.CourtStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;

import java.math.BigDecimal;

/**
 * Thực thể Sân tennis — ánh xạ tới bảng {@code courts}.
 *
 * <p>Mỗi sân có mã sân ({@code code}) duy nhất, tên, mô tả, đơn giá theo giờ và
 * trạng thái hoạt động. Đơn giá dùng {@link BigDecimal} để tính tiền chính xác,
 * tránh sai số của số thực dấu phẩy động.</p>
 */
@Entity
@Table(name = "courts", uniqueConstraints = {
		@UniqueConstraint(name = "uk_courts_code", columnNames = "code")
})
public class Court {

	/** Khóa chính, tự tăng. */
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Mã sân (duy nhất, ví dụ "S01"), tối đa 20 ký tự. */
	@Column(nullable = false, length = 20)
	private String code;

	/** Tên sân, tối đa 100 ký tự. */
	@Column(nullable = false, length = 100)
	private String name;

	/** Mô tả chi tiết (kiểu TEXT, có thể để trống). */
	@Column(columnDefinition = "TEXT")
	private String description;

	/** Đơn giá theo giờ (>= 0, tối đa 10 chữ số phần nguyên và 2 chữ số thập phân). */
	@DecimalMin("0.0")
	@Digits(integer = 10, fraction = 2)
	@Column(name = "price_per_hour", nullable = false, precision = 12, scale = 2)
	private BigDecimal pricePerHour;

	/** Trạng thái sân (ACTIVE/MAINTENANCE), lưu dạng chuỗi. */
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private CourtStatus status;

	/** Hàm dựng không tham số cho JPA. */
	protected Court() {
	}

	/**
	 * @param code         mã sân (duy nhất)
	 * @param name         tên sân
	 * @param description  mô tả (có thể null)
	 * @param pricePerHour đơn giá theo giờ
	 * @param status       trạng thái ban đầu
	 */
	public Court(String code, String name, String description, BigDecimal pricePerHour, CourtStatus status) {
		this.code = code;
		this.name = name;
		this.description = description;
		this.pricePerHour = pricePerHour;
		this.status = status;
	}

	// ----- Getter/Setter -----

	public Long getId() {
		return id;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public BigDecimal getPricePerHour() {
		return pricePerHour;
	}

	public void setPricePerHour(BigDecimal pricePerHour) {
		this.pricePerHour = pricePerHour;
	}

	public CourtStatus getStatus() {
		return status;
	}

	public void setStatus(CourtStatus status) {
		this.status = status;
	}
}
