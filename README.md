# TestLogic

Ứng dụng Android Kotlin GUI để kiểm chứng thuật toán thống kê cục bộ.

## Tính năng

- Nhập hoặc thêm nhanh các phiên `L`/`H`.
- Tính hai tỷ lệ theo logic đã trích xuất: chia nguyên; nếu kết quả bằng 50 thì dùng random 47/53.
- Cần ít nhất 10 phiên.

Ứng dụng chỉ để kiểm chứng logic, không phải AI và không đảm bảo thắng cược.

## Build

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew assembleDebug
```

APK debug nằm tại `app/build/outputs/apk/debug/app-debug.apk`.

## CI

GitHub Actions chạy `testDebugUnitTest` và `assembleDebug` trên mỗi push/PR.
