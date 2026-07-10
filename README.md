# EcomLogistics - Hệ thống Quản lý Đơn hàng & Logistics

EcomLogistics là một hệ thống backend RESTful API được xây dựng dựa trên Spring Boot, phục vụ cho việc quản lý các hoạt động thương mại điện tử và logistics. Hệ thống cung cấp giải pháp toàn diện cho việc quản lý Đơn hàng, Sản phẩm, Tồn kho, Giao hàng (Shipment) và xác thực người dùng.

## 🚀 Các tính năng chính (Features)

*   **Xác thực và Phân quyền (Authentication & Authorization)**: 
    *   Tích hợp Spring Security với JWT (JSON Web Token).
    *   Hỗ trợ Refresh Token.
    *   Phân quyền theo vai trò (Role-based access control).
*   **Quản lý Người dùng (User Management)**: Đăng ký, đăng nhập và quản lý thông tin người dùng hệ thống.
*   **Quản lý Sản phẩm (Product Management)**: Thêm, sửa, xóa và truy xuất thông tin danh mục sản phẩm.
*   **Quản lý Tồn kho (Inventory Management)**: Quản lý số lượng và trạng thái hàng hóa trong kho.
*   **Quản lý Đơn hàng (Order Management)**: Xử lý và quản lý vòng đời đơn hàng, chi tiết đơn hàng (Order Items).
*   **Quản lý Giao hàng (Shipment Management)**: Theo dõi trạng thái vận chuyển và hành trình giao hàng.
*   **Dashboard & Báo cáo**: Cung cấp các endpoint thống kê dữ liệu cho trang Dashboard quản trị.
*   **Nhật ký Hệ thống (Audit Logging)**: Theo dõi và lưu trữ lại lịch sử hoạt động của người dùng (sử dụng Spring AOP).

## 🛠 Công nghệ sử dụng (Tech Stack)

*   **Ngôn ngữ**: Java 17
*   **Framework**: Spring Boot 3.5.x
*   **Cơ sở dữ liệu**: MySQL (dành cho môi trường Production/Dev), H2 Database (cho môi trường Test)
*   **Bảo mật**: Spring Security, JWT (jjwt)
*   **ORM**: Spring Data JPA / Hibernate
*   **Công cụ hỗ trợ**: Lombok, Spring AOP
*   **Tài liệu API**: Springdoc OpenAPI / Swagger UI

## 📁 Cấu trúc thư mục (Project Structure)

```text
src/main/java/com/example/EcomLogistics
 ├── aspect/         # Các lớp AOP (Ví dụ: Audit Logging)
 ├── config/         # Cấu hình hệ thống (Security, Swagger, Web, v.v.)
 ├── controller/     # Nơi tiếp nhận và xử lý các RESTful API requests
 ├── dto/            # Data Transfer Objects
 ├── exception/      # Xử lý các ngoại lệ chung (Global Exception Handling)
 ├── model/          # Các thực thể database (Entities)
 ├── repository/     # Giao tiếp với Cơ sở dữ liệu thông qua Spring Data JPA
 ├── security/       # Cấu hình bảo mật, JWT filters, authentication
 └── service/        # Chứa Business logic của ứng dụng
```

## ⚙️ Hướng dẫn cài đặt (Setup & Installation)

### Yêu cầu hệ thống:
*   [Java Development Kit (JDK) 17](https://jdk.java.net/17/)
*   [Maven](https://maven.apache.org/) (hoặc sử dụng Maven wrapper đi kèm project)
*   [MySQL Server](https://dev.mysql.com/downloads/mysql/)

### Các bước cài đặt:

1.  **Clone repository** về máy (nếu chưa có) hoặc mở thư mục project:
    ```bash
    cd EcomLogistics
    ```

2.  **Cấu hình Cơ sở dữ liệu**:
    Mở file `src/main/resources/application.properties` (hoặc `application.yml`) và cập nhật thông tin kết nối MySQL của bạn:
    ```properties
    spring.datasource.url=jdbc:mysql://localhost:3306/ecomlogistics_db
    spring.datasource.username=your_mysql_username
    spring.datasource.password=your_mysql_password
    ```

3.  **Build ứng dụng**:
    ```bash
    ./mvnw clean install
    ```

4.  **Chạy ứng dụng**:
    ```bash
    ./mvnw spring-boot:run
    ```
    *(Mặc định, server sẽ chạy ở cổng 8080)*

## 📚 Tài liệu API (API Documentation)

Hệ thống đã được tích hợp sẵn Swagger UI để giúp bạn dễ dàng xem và test trực tiếp các API.
Sau khi khởi động ứng dụng thành công, vui lòng truy cập đường dẫn sau trên trình duyệt:

*   **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
*   **OpenAPI JSON**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
