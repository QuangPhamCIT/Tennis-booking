package com.tennis.tennisbooking.exception;

/**
 * Ngoại lệ nghiệp vụ dùng chung cho toàn hệ thống.
 *
 * <p>Được ném ra khi một quy tắc nghiệp vụ bị vi phạm (ví dụ: sân đã được đặt,
 * đặt sân sai thời gian, không đủ quyền...). Kế thừa {@link RuntimeException}
 * nên không bắt buộc khai báo {@code throws}; các controller sẽ bắt ngoại lệ này
 * và chuyển thông điệp {@code message} thành thông báo lỗi hiển thị cho người dùng.</p>
 */
public class BusinessException extends RuntimeException {

	/**
	 * @param message thông điệp lỗi, hiển thị trực tiếp cho người dùng cuối
	 */
	public BusinessException(String message) {
		super(message);
	}
}
