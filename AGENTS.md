# Hướng dẫn cho các lần làm việc tiếp theo

## Mục tiêu và yêu cầu

- Đây là addon client-side cho Meteor Client, tên hiển thị **PhongPhu Client**.
- Phiên bản mục tiêu: Minecraft `1.21.11`, Fabric Loader `0.18.2`, Java `21`, Meteor Client `1.21.11-SNAPSHOT`.
- Dùng cấu trúc Gradle và Fabric của template chính thức [MeteorDevelopment/meteor-addon-template](https://github.com/MeteorDevelopment/meteor-addon-template).
- `Base Finder` chỉ được phân tích các chunk đã có trong client (`Utils.chunks()`); không yêu cầu tải chunk, không đọc dữ liệu server chưa gửi, không tìm căn cứ hay người chơi trong vùng chưa tải.
- Không thêm RAT, mã thu thập mật khẩu, token, session hoặc thông tin tài khoản; không thêm hành vi gửi dữ liệu ra ngoài.
- Giữ giao diện cấu hình gọn, tối theo giao diện Meteor hiện có; settings phải có tên và mô tả dễ hiểu.

## Quy tắc code

- Giữ Java 21 và Yarn mappings của nhánh Meteor `1.21.11`; kiểm tra API Meteor tương ứng trước khi đổi phiên bản.
- Đặt code addon trong `com.minhphet618.phongphu`, module trong package con `modules`.
- Tên module và settings dùng kebab-case; setting phải khai báo description, default và giới hạn phù hợp.
- Chỉ dùng event bus và API client-side sẵn có của Meteor/Fabric. Không kích hoạt tải chunk hoặc tạo request mạng trong Base Finder.
- Xóa marker khi module tắt hoặc đổi world; không giữ kết quả từ world trước.
- Không ghi đè hoặc xóa file/dự án ngoài repo. Giữ các thay đổi không liên quan của người dùng.
- Sửa tài liệu liên quan cùng lúc với thay đổi hành vi/build.

## Build và kiểm tra

- Build đầy đủ: `./gradlew clean build`
- JAR được tạo trong `build/libs/`; artifact phát hành phải nhắm Minecraft `1.21.11` và yêu cầu Java 21.
- Workflow `.github/workflows/build.yml` build trên Java 21 và upload JAR làm artifact cho mỗi lần push/pull request.
- Trước khi bàn giao, xác nhận build kết thúc thành công và kiểm tra JAR tồn tại. Không mô tả build là thành công nếu chưa có kết quả thành công.
- Khi kiểm thử trong game, dùng Fabric `1.21.11` cùng Meteor Client tương thích; bật/tắt `Base Finder`, kiểm tra màu gợi ý/tránh, và xác nhận không xuất hiện marker từ world đã thoát.
