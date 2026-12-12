# Tennis Booking — Hệ thống đặt sân tennis

Ứng dụng web quản lý và đặt sân tennis, xây dựng bằng **Spring Boot** theo kiến trúc
phân lớp MVC. Khách hàng đăng ký tài khoản, xem sân, chọn khung giờ và đặt sân; quản
trị viên quản lý sân, khung giờ và duyệt/từ chối các đơn đặt.

## Tính năng chính

**Khách hàng**
- Đăng ký, đăng nhập, quản lý hồ sơ cá nhân và đổi mật khẩu.
- Xem danh sách sân đang hoạt động và chi tiết từng sân.
- Xem lưới khung giờ còn trống theo ngày và đặt sân (đơn ở trạng thái *chờ duyệt*).
- Xem lịch sử đặt, tra cứu theo trạng thái/từ khóa và hủy đơn (trước giờ chơi ≥ 2 tiếng).

**Quản trị viên**
- Quản lý sân: thêm, sửa, xóa, chuyển trạng thái hoạt động/bảo trì.
- Quản lý khung giờ: thêm, sửa, xóa (chặn trùng/chồng lấn khung giờ).
- Duyệt, từ chối và hoàn tác đơn đặt; tra cứu đơn theo trạng thái và từ khóa.

## Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 17 |
| Framework | Spring Boot 4.0.9 (Spring MVC, Spring Data JPA, Spring Security, Validation) |
| Giao diện | JSP + JSTL, Bootstrap 5 |
| Cơ sở dữ liệu | MySQL 8 |
| Build & đóng gói | Maven (Maven Wrapper), đóng gói WAR |

## Yêu cầu môi trường

- JDK 17 trở lên.
- MySQL 8 (đang chạy, có thể kết nối).
- Không cần cài Maven riêng — dùng Maven Wrapper (`mvnw`/`mvnw.cmd`) kèm theo dự án.

## Cấu hình cơ sở dữ liệu

Tạo database (mã hóa UTF-8):

```sql
CREATE DATABASE tennis_booking CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Các tham số kết nối đọc từ biến môi trường, có giá trị mặc định trong
`src/main/resources/application.properties`:

| Biến môi trường | Mặc định | Ý nghĩa |
|---|---|---|
| `DB_HOST` | `localhost` | Host MySQL |
| `DB_PORT` | `3306` | Cổng MySQL |
| `DB_NAME` | `tennis_booking` | Tên database |
| `DB_USERNAME` | `root` | Tài khoản MySQL |
| `DB_PASSWORD` | `12345` | Mật khẩu MySQL |
| `ADMIN_USERNAME` | `admin` | Tên đăng nhập admin được tạo lúc khởi động |
| `ADMIN_PASSWORD` | *(rỗng)* | Mật khẩu admin — **phải đặt** thì tài khoản admin mới được tạo |

> Lược đồ bảng được Hibernate tự tạo/cập nhật (`spring.jpa.hibernate.ddl-auto=update`).
> Khi khởi động lần đầu, hệ thống tự sinh các khung giờ 1 tiếng từ 06:00 đến 22:00.

## Chạy ứng dụng

Windows (PowerShell/CMD):

```bat
set DB_PASSWORD=mat_khau_mysql
set ADMIN_PASSWORD=mat_khau_admin
mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
export DB_PASSWORD=mat_khau_mysql
export ADMIN_PASSWORD=mat_khau_admin
./mvnw spring-boot:run
```

Sau khi khởi động, truy cập: **http://localhost:8080**

- Trang khách: `/` (đăng ký tại `/register`, đăng nhập tại `/login`).
- Trang quản trị: `/admin/courts`, `/admin/time-slots`, `/admin/bookings` (đăng nhập bằng tài khoản admin).

## Đóng gói WAR

```bash
./mvnw clean package
```

File WAR được tạo trong thư mục `target/`. Có thể chạy bằng embedded Tomcat hoặc
triển khai lên một Tomcat ngoài (dự án đã có `ServletInitializer`).

## Chạy kiểm thử

```bash
./mvnw test
```

Bộ test dùng JUnit 5 + Mockito, kiểm thử các ràng buộc nghiệp vụ đặt/hủy/hoàn tác đơn
và phân quyền thao tác hoàn tác.

## Cấu trúc thư mục

```
tennis-booking/
├─ src/main/java/com/tennis/tennisbooking/
│  ├─ config/        # Cấu hình bảo mật, đồng hồ, khởi tạo admin & khung giờ
│  ├─ controller/    # Lớp điều khiển (web MVC) cho khách và quản trị
│  ├─ service/       # Xử lý nghiệp vụ
│  ├─ repository/    # Truy xuất dữ liệu (Spring Data JPA)
│  ├─ entity/        # Thực thể ánh xạ bảng CSDL
│  ├─ dto/           # Đối tượng form/truyền dữ liệu
│  ├─ enums/         # Kiểu liệt kê (vai trò, trạng thái, bộ lọc)
│  └─ exception/     # Ngoại lệ nghiệp vụ
├─ src/main/resources/
│  ├─ application.properties
│  └─ static/        # CSS, font, thư viện giao diện (Bootstrap)
├─ src/main/webapp/WEB-INF/views/   # Trang JSP
├─ src/test/java/    # Kiểm thử JUnit
└─ pom.xml
```

## Ghi chú nghiệp vụ

- Mật khẩu lưu dưới dạng băm BCrypt.
- Khách chỉ được đặt trước tối đa **14 ngày** và trước giờ chơi ít nhất **2 tiếng**.
- Chống đặt trùng khung giờ bằng khóa bi quan ở tầng dữ liệu khi có truy cập đồng thời.
- Không xóa được sân/khung giờ đã phát sinh đơn; sân đang có lịch đặt không được chuyển sang bảo trì.
