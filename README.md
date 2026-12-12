# LAB 06 - QUẢN LÝ WORKSHOP

## 1. Công nghệ
- Java 21
- Spring Boot 3.3.5
- Spring MVC, Spring Data JPA
- SQL Server
- Thymeleaf, Maven

## 2. Chuẩn bị database
1. Mở SQL Server Management Studio.
2. Chạy toàn bộ file `database/lab06.sql`.
3. File `database/lab06_Update.sql` tạo bảng Accounts bổ sung; không bắt buộc cho các chức năng Workshop/Registration.
4. Mở `src/main/resources/application.properties`, sửa username và password SQL Server.
5. Đảm bảo SQL Server đang bật TCP/IP và cổng kết nối đúng với URL (mặc định 1433).

## 3. Chạy project
Mở thư mục project bằng IntelliJ IDEA hoặc Eclipse, chờ Maven tải thư viện, sau đó chạy:
`Sof3022WorkshopApplication.java`

Truy cập:
- http://localhost:8080/workshops
- http://localhost:8080/registrations

## 4. Chức năng
- Workshop: xem, thêm, sửa, xóa.
- Registration: xem, thêm, sửa, xóa; chọn Workshop từ database.
- Workshop: sắp xếp theo tiêu đề, chủ đề, học phí, ngày tổ chức, số lượng chỗ.
- Phân trang 4 workshop/trang, có First, Previous, Next, Last.
- Không cho xóa Workshop đã có Registration để tránh lỗi khóa ngoại.
- Đã tách Controller -> Service Interface -> Service Impl -> Repository -> Database (bài 5).

## 5. Cấu trúc
`controller`: nhận request và trả về view.
`entity`: ánh xạ bảng SQL Server.
`repository`: thao tác database bằng JpaRepository.
`service`: khai báo nghiệp vụ.
`service/impl`: triển khai nghiệp vụ.
`templates`: giao diện Thymeleaf.

## 6. Lưu ý
- `spring.jpa.hibernate.ddl-auto=none`: Hibernate không tự tạo/sửa bảng, vì database được tạo từ script SQL.
- Tên bảng/cột và quan hệ được giữ đúng theo file SQL đính kèm.
- Mật khẩu SQL Server trong properties là giá trị mẫu; cần thay bằng mật khẩu máy của bạn.
