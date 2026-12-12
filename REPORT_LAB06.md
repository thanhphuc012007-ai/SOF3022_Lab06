# BÁO CÁO LAB 06 – KẾT NỐI SQL SERVER VÀ CRUD VỚI JPA REPOSITORY

## I. Mục tiêu
- Kết nối ứng dụng Spring Boot với SQL Server.
- Ánh xạ bảng database thành Entity.
- Ánh xạ quan hệ một-nhiều giữa Workshop và Registration.
- Sử dụng JpaRepository để thao tác dữ liệu.
- Xây dựng CRUD cho Workshop và Registration.
- Bổ sung sắp xếp và phân trang danh sách Workshop.
- Tách tầng Service và Interface.

## II. Cách thực hiện
1. Chạy script `database/lab06.sql` trong SQL Server Management Studio để tạo database `Lab06`, bảng `Workshops`, `Registrations` và dữ liệu mẫu.
2. Mở `application.properties`, cập nhật username/password SQL Server.
3. Chạy lớp `Sof3022WorkshopApplication`.
4. Mở `http://localhost:8080/workshops` để quản lý Workshop.
5. Mở `http://localhost:8080/registrations` để quản lý lượt đăng ký.

## III. Trả lời câu hỏi tư duy

### Bài 1 – Kết nối SQL Server và Entity Mapping

**1. Entity trong JPA dùng để làm gì?**  
Entity là lớp Java đại diện cho một bảng trong database. Mỗi object thường tương ứng với một dòng dữ liệu.

**2. @Entity, @Table, @Id có vai trò gì?**  
- `@Entity`: đánh dấu lớp là một entity được JPA quản lý.
- `@Table`: chỉ định tên bảng trong database.
- `@Id`: xác định khóa chính của entity.

**3. Vì sao bảng Registrations cần khóa ngoại WorkshopId?**  
Vì mỗi lượt đăng ký phải thuộc về một Workshop. Khóa ngoại giúp liên kết dữ liệu và đảm bảo lượt đăng ký tham chiếu đến Workshop có thật.

**4. @OneToMany và @ManyToOne thể hiện quan hệ gì?**  
`@OneToMany` thể hiện một Workshop có nhiều Registration. `@ManyToOne` thể hiện nhiều Registration có thể cùng thuộc một Workshop.

**5. Vì sao nên dùng ddl-auto=none?**  
Vì database đã được tạo bằng script SQL. `none` giúp Hibernate không tự tạo, sửa hoặc xóa cấu trúc bảng, tránh làm thay đổi database mẫu.

### Bài 2 – Repository và CRUD Workshop

**1. JpaRepository cung cấp sẵn những method CRUD nào?**  
Một số method thường dùng: `findAll()`, `findById(id)`, `save(entity)`, `deleteById(id)`, `existsById(id)`, `count()`.

**2. Vì sao WorkshopRepository không cần tự viết findAll, save, deleteById?**  
Vì `WorkshopRepository` kế thừa `JpaRepository<Workshop, Integer>`. Spring Data JPA tự cung cấp các method này.

**3. Khi nào save() là thêm mới, khi nào là cập nhật?**  
Thông thường, entity có ID chưa tồn tại hoặc ID là null thì `save()` thêm mới. Nếu ID đã tồn tại thì `save()` cập nhật dữ liệu tương ứng.

**4. Vì sao sau Create/Update/Delete thường dùng redirect?**  
Redirect giúp trình duyệt gửi request GET mới sau khi thao tác POST hoàn tất, tránh gửi lại dữ liệu khi người dùng tải lại trang.

**5. Nếu xóa Workshop đã có Registration thì có thể xảy ra lỗi gì?**  
Có thể vi phạm ràng buộc khóa ngoại vì Registration vẫn tham chiếu đến Workshop. Project kiểm tra lượt đăng ký trước khi xóa và thông báo không cho xóa nếu còn dữ liệu liên quan.

### Bài 3 – CRUD Registration

**1. Vì sao Registration cần quan hệ với Workshop?**  
Vì mỗi lượt đăng ký phải xác định sinh viên đăng ký Workshop nào. Quan hệ giúp lấy thông tin Workshop từ lượt đăng ký.

**2. @ManyToOne dùng trong trường hợp nào?**  
Dùng khi nhiều bản ghi của entity hiện tại cùng tham chiếu đến một bản ghi của entity khác. Trong bài này, nhiều Registration có thể thuộc một Workshop.

**3. @JoinColumn(name = "WorkshopId") có ý nghĩa gì?**  
Chỉ định cột `WorkshopId` trong bảng `Registrations` làm khóa ngoại liên kết với khóa chính của bảng `Workshops`.

**4. Vì sao form đăng ký cần lấy danh sách Workshop từ database?**  
Để người dùng chọn một Workshop đang tồn tại. Khi lưu, ứng dụng lấy Workshop theo ID được chọn rồi gán vào Registration.

**5. Khi hiển thị Registration, làm thế nào để lấy tên Workshop?**  
Thông qua quan hệ `registration.getWorkshop().getTitle()`. Trong Thymeleaf có thể hiển thị bằng `r.workshop.title`.

### Bài 4 – Sắp xếp và phân trang

**1. Khi đổi trang, dữ liệu hiển thị đúng theo trang được chọn bằng cách nào?**  
Controller nhận tham số `page`, tạo `PageRequest` với số trang tương ứng và kích thước trang là 4. Spring Data JPA truy vấn đúng phần dữ liệu của trang đó.

**2. Các yêu cầu sắp xếp được thực hiện như thế nào?**  
Controller nhận `sort` và `dir`, sau đó tạo `Sort` tăng dần hoặc giảm dần. Các trường hỗ trợ gồm `title`, `topic`, `fee`, `startDate`, `capacity`.

**3. First, Previous, Next, Last hoạt động như thế nào?**  
- First: chuyển về trang 0.
- Previous: lùi một trang, không nhỏ hơn trang 0.
- Next: tiến một trang, không vượt quá trang cuối.
- Last: chuyển đến trang cuối cùng.

## IV. Bài 5 – Tách tầng Service và Interface

Project áp dụng luồng:
`View → Controller → Service Interface → Service Impl → Repository → Database`

- Controller: tiếp nhận request, gọi Service và trả về giao diện.
- Service Interface: khai báo các nghiệp vụ.
- Service Impl: triển khai nghiệp vụ và gọi Repository.
- Repository: sử dụng JpaRepository để truy vấn database.
- Entity: ánh xạ dữ liệu SQL Server.

## V. Kiểm tra chức năng

| STT | Chức năng | Kết quả mong đợi |
|---|---|---|
| 1 | Mở `/workshops` | Hiển thị danh sách Workshop |
| 2 | Thêm Workshop hợp lệ | Lưu dữ liệu và quay về danh sách |
| 3 | Sửa Workshop | Thông tin được cập nhật |
| 4 | Xóa Workshop chưa có đăng ký | Xóa thành công |
| 5 | Xóa Workshop đã có đăng ký | Hiển thị thông báo không cho xóa |
| 6 | Mở `/registrations` | Hiển thị danh sách đăng ký và tên Workshop |
| 7 | Thêm Registration | Lưu lượt đăng ký gắn với Workshop đã chọn |
| 8 | Sửa Registration | Cập nhật thông tin đăng ký |
| 9 | Xóa Registration | Xóa lượt đăng ký |
| 10 | Sắp xếp Workshop | Danh sách đổi theo trường và chiều sắp xếp |
| 11 | Phân trang Workshop | Mỗi trang tối đa 4 bản ghi |
| 12 | First/Previous/Next/Last | Điều hướng đúng trang |

## VI. Kết luận
Sau khi hoàn thành Lab 06, ứng dụng đã kết nối SQL Server bằng Spring Data JPA, ánh xạ hai entity có quan hệ một-nhiều, xây dựng CRUD cho Workshop và Registration, hỗ trợ sắp xếp, phân trang 4 bản ghi mỗi trang và tách tầng Service theo yêu cầu nâng cao.
