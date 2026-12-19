# TestLogic

Ứng dụng Android Kotlin GUI theo Material 3 để kiểm chứng thuật toán thống kê cục bộ.

## Tính năng

- Nhập hoặc thêm nhanh các phiên `L`/`H`.
- Tính hai tỷ lệ theo logic đã trích xuất: chia nguyên; nếu kết quả bằng 50 thì dùng random 47/53.
- Cần ít nhất 10 phiên.
- Giao diện Material 3 sáng/tối với `MaterialCardView`, `TextInputLayout` và `MaterialButton`.
- ViewBinding thay cho `findViewById`.
- Nút **Chạy 80 test** chạy self-test trên executor nền và cập nhật kết quả trên UI thread.

Ứng dụng chỉ để kiểm chứng logic, không phải AI và không đảm bảo thắng cược.

## Build và test

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew testDebugUnitTest assembleDebug
```

APK debug được tạo tại `app/build/outputs/apk/debug/app-debug.apk`.
Bản đã build cũng được lưu tại `artifacts/TestLogic-debug.apk` trên branch này.

## CI

GitHub Actions chạy `testDebugUnitTest` và `assembleDebug` trên mỗi push/PR.
