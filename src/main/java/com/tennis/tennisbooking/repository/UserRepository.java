package com.tennis.tennisbooking.repository;

import com.tennis.tennisbooking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository (DAO) cho thực thể {@link User}.
 *
 * <p>Kế thừa {@link JpaRepository} nên đã có sẵn các thao tác CRUD cơ bản
 * (save, findById, findAll, delete...). Spring Data JPA tự sinh câu truy vấn
 * từ tên phương thức.</p>
 */
public interface UserRepository extends JpaRepository<User, Long> {

	/** Tìm người dùng theo tên đăng nhập (dùng khi đăng nhập, lấy hồ sơ). */
	Optional<User> findByUsername(String username);

	/** Kiểm tra tên đăng nhập đã tồn tại chưa (dùng khi đăng ký). */
	boolean existsByUsername(String username);
}
