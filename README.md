# PhongPhu Client

Addon client-side cho Meteor Client, nhắm Minecraft **1.21.11**, Fabric Loader **0.18.2** và Java **21**.

## Base Finder

`Base Finder` đánh dấu chunk có địa hình tương đối bằng phẳng, ít nước là **đề xuất**; chunk quá gồ ghề hoặc nhiều nước là **nên tránh**. Module chỉ dùng chunk đã được client tải, không dò dữ liệu server chưa gửi và không nhận diện căn cứ/người chơi.

Trong Meteor GUI, bật hoặc tắt module **Base Finder** ở nhóm **PhongPhu**. Settings cho phép chỉnh chu kỳ quét, độ chênh cao tối đa, ngưỡng nước và khoảng cách/màu hiển thị. Giao diện cấu hình sử dụng giao diện tối mặc định của Meteor với màu nhấn tím trầm.

## Build và cài đặt

```bash
./gradlew clean build
```

JAR đầu ra: `build/libs/phongphu-client-1.0.0.jar`. Chép JAR vào thư mục `mods` cùng với Meteor Client và Fabric Loader tương thích Minecraft 1.21.11.

GitHub Actions tự build khi push hoặc mở pull request. Tải JAR tại **Actions → Build PhongPhu Client → chọn lần chạy thành công → Artifacts**.

## Phát triển

Xem [AGENTS.md](AGENTS.md) để biết phiên bản bắt buộc, phạm vi dữ liệu Base Finder, quy tắc code và các bước kiểm tra.