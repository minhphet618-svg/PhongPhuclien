# PhongPhu Client

Addon client-side cho Meteor Client, mục tiêu Minecraft **1.21.11**, Fabric và Java **21**.

## Module hiện có

- **Tự Nạp Anchor**: nhận diện Respawn Anchor đang được ngắm; tìm Glowstone trong hotbar để nạp; có cài đặt phạm vi phát hiện người chơi, độ trễ thao tác và khoảng cách an toàn.
- Các module khác chỉ được xem là hoàn tất khi đã có mã nguồn hoạt động và build kiểm tra thành công.

## Build

```bash
./gradlew clean build
```

JAR được tạo trong `build/libs/`. Cài JAR vào thư mục `mods` cùng Fabric Loader, Fabric API và Meteor Client đúng phiên bản Minecraft 1.21.11.

GitHub Actions sẽ build khi có commit mới. Chỉ sử dụng JAR từ lần chạy Actions có trạng thái **success**.

## Phát triển

Giữ Java 21 và Minecraft 1.21.11. Trước khi bàn giao, phải chạy build và kiểm tra JAR đầu ra; không đánh dấu hoàn tất nếu Actions thất bại.
