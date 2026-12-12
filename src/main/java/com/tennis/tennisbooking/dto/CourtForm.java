package com.tennis.tennisbooking.dto;

import com.tennis.tennisbooking.entity.Court;
import com.tennis.tennisbooking.enums.CourtStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO cho form Thêm/Sửa sân (phía quản trị).
 */
public class CourtForm {

	/** Mã sân: 2–20 ký tự chữ/số/gạch ngang/gạch dưới (ví dụ S01). */
	@NotBlank(message = "Vui lòng nhập mã sân")
	@Pattern(regexp = "^[A-Za-z0-9_-]{2,20}$",
			message = "Mã sân gồm 2-20 ký tự chữ, số, gạch ngang hoặc gạch dưới (VD: S01)")
	private String code;

	/** Tên sân: bắt buộc, tối đa 100 ký tự. */
	@NotBlank(message = "Vui lòng nhập tên sân")
	@Size(max = 100, message = "Tên sân tối đa 100 ký tự")
	private String name;

	/** Mô tả: tùy chọn, tối đa 2000 ký tự. */
	@Size(max = 2000, message = "Mô tả tối đa 2000 ký tự")
	private String description;

	/** Đơn giá theo giờ: bắt buộc, lớn hơn 0, tối đa 2 chữ số thập phân. */
	@NotNull(message = "Vui lòng nhập đơn giá")
	@DecimalMin(value = "0", inclusive = false, message = "Đơn giá phải lớn hơn 0")
	@Digits(integer = 10, fraction = 2, message = "Đơn giá không hợp lệ")
	private BigDecimal pricePerHour;

	/** Trạng thái sân: bắt buộc, mặc định ACTIVE. */
	@NotNull(message = "Vui lòng chọn trạng thái")
	private CourtStatus status = CourtStatus.ACTIVE;

	/**
	 * Tạo form từ một {@link Court} có sẵn để đổ lên màn hình chỉnh sửa.
	 *
	 * @param court sân nguồn
	 * @return form đã điền sẵn thông tin sân
	 */
	public static CourtForm from(Court court) {
		CourtForm form = new CourtForm();
		form.code = court.getCode();
		form.name = court.getName();
		form.description = court.getDescription();
		form.pricePerHour = court.getPricePerHour();
		form.status = court.getStatus();
		return form;
	}

	// ----- Getter/Setter -----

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
