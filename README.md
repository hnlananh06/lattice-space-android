# Lattice Space

> Connect. Explore. Expand.

Ứng dụng Android cho **đề tài 4 - Sơ đồ phòng hội nghị/triển lãm tương tác**, thuộc bài thi giữa kỳ học phần Phát triển phần mềm cho thiết bị di động. Bản đồ được vẽ bằng Android Canvas, hỗ trợ khám phá địa điểm, lựa chọn, đăng ký giả lập và tìm đường trong một mặt bằng.

Ứng dụng dùng dữ liệu mô phỏng, chạy offline sau khi cài đặt; không có tài khoản, backend, GPS hoặc giao dịch đăng ký thực tế. Tên sự kiện và đơn vị trưng bày không đại diện tổ chức có thật.

## 1. Mô tả đề tài

**Lattice Space** triển khai đề tài **Sơ đồ phòng hội nghị/triển lãm tương tác** trên Android. Ứng dụng giúp khách tham quan quan sát mặt bằng, tìm địa điểm, xem thông tin và lập lộ trình di chuyển trong không gian sự kiện.

Mặt bằng được biểu diễn bằng **một bản đồ Canvas**, gồm **226 địa điểm thuộc 8 phân khu A, B, C, D, H, M, L, S**. Các gian hàng, hội trường, phòng họp và tiện ích được phân biệt bằng màu sắc, ranh giới, mã địa điểm và ký hiệu trong chú thích. Người dùng có thể kéo, phóng/thu và chạm trực tiếp vào đối tượng để khám phá bản đồ.

Ứng dụng hỗ trợ tìm kiếm theo tên hoặc mã, lọc địa điểm, quản lý danh sách đã chọn và đăng ký tham gia giả lập. Chức năng tìm đường sử dụng graph nội bộ, cho phép lập lộ trình với tối đa **3 địa điểm đích**, không tính điểm khởi hành. Giao diện thích ứng với màn hình dọc/ngang và giữ trạng thái khi xoay thiết bị.

Phạm vi đề tài là **một sự kiện mô phỏng trên một tầng**, sử dụng dữ liệu JSON đóng gói trong ứng dụng và hoạt động offline. Thông tin đơn vị trưng bày, lựa chọn và đăng ký phục vụ minh họa nghiệp vụ; ứng dụng không kết nối hệ thống đăng ký thực tế, không yêu cầu tài khoản hoặc GPS.

### Danh sách chức năng

| Nhóm | Chức năng |
| --- | --- |
| Hiển thị bản đồ | Vẽ mặt bằng bằng Canvas; thể hiện phân khu, địa điểm, hành lang và tiện ích; chú thích màu sắc, ký hiệu và trạng thái |
| Điều khiển bản đồ | Kéo trong giới hạn, pinch-to-zoom theo tâm hai ngón, nút phóng/thu, fit-to-screen, Reset có animation và chế độ toàn màn hình |
| Tương tác địa điểm | Tap để xem thông tin; hiển thị focus; thêm/bỏ lựa chọn và phản hồi trực quan trên bản đồ |
| Tìm kiếm và bộ lọc | Tìm theo tên/mã địa điểm; lọc theo phân khu, loại địa điểm và tình trạng khả dụng; xóa điều kiện lọc |
| Thông tin chi tiết | Bottom sheet có thể mở rộng/thu gọn; xem thông tin và định vị địa điểm trên bản đồ |
| Lựa chọn và đăng ký | Quản lý địa điểm đã chọn; đăng ký/hủy đăng ký giả lập theo khả năng và tình trạng của địa điểm; hoàn tác xóa lựa chọn |
| Tìm đường | Chọn điểm khởi hành và tối đa 3 điểm đích; điều chỉnh thứ tự điểm đến, hiển thị lộ trình và khoảng cách; kết thúc lộ trình |
| Không gian cá nhân | Xem, tìm kiếm và sắp xếp danh sách đã chọn/đã đăng ký; xem thông tin sự kiện và ứng dụng |
| Giao diện thích ứng | Hỗ trợ màn hình dọc/ngang, giữ trạng thái khi xoay và bố trí nội dung theo vùng an toàn của thiết bị |
| Hoạt động offline | Sử dụng dataset JSON đóng gói sẵn, không cần đăng nhập hoặc kết nối máy chủ khi sử dụng |

## 2. Hướng dẫn cài đặt và chạy dự án

### 2.1. Yêu cầu môi trường

| Thành phần | Yêu cầu |
| --- | --- |
| Hệ điều hành | macOS hoặc Windows |
| IDE | Android Studio |
| Quản lý mã nguồn | Git |
| Ngôn ngữ lập trình | Java 17 |
| JDK | JDK 17 (khuyến nghị Eclipse Temurin) |
| Android Gradle Plugin | 8.13.2 |
| Gradle Wrapper | 8.13 |
| Minimum SDK | API 26 – Android 8.0 |
| Compile SDK | API 36 |
| Target SDK | API 36 |
| Android SDK Build-Tools | 36.0.0 |
| Android SDK Platform-Tools | ADB |
| Thiết bị chạy | Android Emulator hoặc thiết bị Android API 26 trở lên |

Dự án đã tích hợp Gradle Wrapper nên không cần cài đặt Gradle riêng.

Ứng dụng sử dụng dữ liệu JSON được đóng gói sẵn, không yêu cầu API Key, cơ sở dữ liệu, tài khoản người dùng hoặc máy chủ backend.

Lần biên dịch đầu tiên cần kết nối Internet để tải Gradle và các thư viện phụ thuộc.

### 2.2. Chuẩn bị công cụ

Cài đặt các công cụ sau:

- [Git](https://git-scm.com/downloads)
- [Android Studio](https://developer.android.com/studio)
- [Eclipse Temurin JDK 17](https://adoptium.net/temurin/releases/?version=17)

Trong Android Studio, truy cập **Tools → SDK Manager**.

Tại tab **SDK Platforms**, cài đặt:

- Android SDK Platform 36.

Tại tab **SDK Tools**, cài đặt:

- Android SDK Build-Tools 36.0.0.
- Android SDK Platform-Tools.
- Android SDK Command-line Tools.
- Android Emulator.

Có thể bật **Show Package Details** để lựa chọn chính xác phiên bản Build-Tools 36.0.0.

### 2.3. Clone mã nguồn từ GitHub

Repository:

https://github.com/hnlananh06/lattice-space-android

Mở Terminal trên macOS hoặc PowerShell trên Windows và thực hiện:

```bash
git clone https://github.com/hnlananh06/lattice-space-android.git
cd lattice-space-android
```

Kiểm tra nhánh hiện tại:

```bash
git branch --show-current
```

Nhánh bàn giao chính thức là `main`.

Nếu repository ở chế độ Private, tài khoản GitHub thực hiện clone phải được cấp quyền truy cập.

Sau khi clone, thư mục dự án cần chứa các thành phần chính:

```text
lattice-space-android/
├── app/
├── gradle/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
└── README.md
```

---

### 2.4. Cài đặt và chạy trên macOS

#### Bước 1 — Cấu hình JDK 17

Mở Terminal tại thư mục gốc của dự án:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH="$JAVA_HOME/bin:$PATH"
```

Kiểm tra:

```bash
java -version
javac -version
echo "$JAVA_HOME"
```

Java và Javac cần sử dụng phiên bản 17.

Nếu hệ thống chưa tìm thấy JDK 17, kiểm tra danh sách JDK đã cài đặt:

```bash
/usr/libexec/java_home -V
```

#### Bước 2 — Cấu hình Android SDK

Đường dẫn Android SDK mặc định trên macOS thường là:

```text
~/Library/Android/sdk
```

Khai báo biến môi trường:

```bash
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
```

Kiểm tra:

```bash
echo "$ANDROID_HOME"
ls "$ANDROID_HOME"
adb version
```

Nếu Android SDK được cài đặt tại vị trí khác, xem đường dẫn thực tế trong **Android Studio → Tools → SDK Manager → Android SDK Location** và thay đổi giá trị `ANDROID_HOME` tương ứng.

Có thể lưu cấu hình vào `~/.zshrc` nếu muốn sử dụng cho các phiên Terminal tiếp theo.

#### Bước 3 — Kiểm tra Gradle

```bash
chmod +x gradlew
./gradlew --version
```

Kiểm tra Gradle Wrapper sử dụng Gradle 8.13 và JVM tương thích với JDK 17.

#### Bước 4 — Biên dịch ứng dụng

```bash
./gradlew clean :app:assembleDebug
```

Khi quá trình biên dịch thành công, Terminal hiển thị:

```text
BUILD SUCCESSFUL
```

Tệp APK được tạo tại:

```text
app/build/outputs/apk/debug/app-debug.apk
```

#### Bước 5 — Khởi động Android Emulator

Trong Android Studio:

1. Truy cập **Tools → Device Manager**.
2. Chọn **Create Virtual Device**.
3. Chọn thiết bị, ví dụ Pixel 9.
4. Chọn Android System Image, ví dụ Android 15 – API 35.
5. Sử dụng ARM64 System Image đối với Mac Apple Silicon hoặc x86_64 System Image đối với Mac Intel.
6. Hoàn tất cấu hình và khởi động emulator.

Kiểm tra thiết bị đã kết nối:

```bash
adb devices
```

Ví dụ:

```text
List of devices attached
emulator-5554    device
```

#### Bước 6 — Cài đặt ứng dụng

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Khi cài đặt thành công:

```text
Success
```

#### Bước 7 — Khởi chạy Lattice Space

```bash
adb shell am start -n com.latticespace.app/.ui.MainActivity
```

Ứng dụng sẽ được mở trên emulator hoặc thiết bị Android đang kết nối.

---

### 2.5. Cài đặt và chạy trên Windows

#### Bước 1 — Mở PowerShell

Mở thư mục dự án bằng File Explorer.

Nhấp chuột phải tại thư mục chứa `gradlew.bat`, sau đó chọn **Open in Terminal** hoặc mở PowerShell và chuyển đến thư mục dự án.

#### Bước 2 — Cấu hình JDK 17

Xác định đường dẫn thực tế của thư mục JDK 17 đã cài đặt.

Ví dụ cấu hình:

```powershell
$env:JAVA_HOME = "C:\duong-dan-toi-jdk-17"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

Thay `C:\duong-dan-toi-jdk-17` bằng đường dẫn JDK 17 thực tế trên máy.

Thư mục này phải chứa:

```text
bin\java.exe
bin\javac.exe
```

Kiểm tra:

```powershell
java -version
javac -version
$env:JAVA_HOME
```

Java và Javac cần sử dụng phiên bản 17.

#### Bước 3 — Cấu hình Android SDK

Đường dẫn Android SDK mặc định trên Windows thường là:

```text
C:\Users\<Username>\AppData\Local\Android\Sdk
```

Khai báo biến môi trường trong PowerShell:

```powershell
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path = "$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:Path"
```

Kiểm tra:

```powershell
$env:ANDROID_HOME
Get-ChildItem "$env:ANDROID_HOME"
adb version
```

Nếu Android SDK được cài đặt tại vị trí khác, xem đường dẫn trong **Android Studio → Tools → SDK Manager → Android SDK Location** và thay đổi giá trị `ANDROID_HOME`.

Các biến môi trường được khai báo bằng `$env:` chỉ có hiệu lực trong phiên PowerShell hiện tại.

Để lưu cấu hình lâu dài, có thể sử dụng **System Properties → Advanced → Environment Variables**.

#### Bước 4 — Kiểm tra Gradle

```powershell
.\gradlew.bat --version
```

Kiểm tra Gradle Wrapper sử dụng Gradle 8.13 và JVM tương thích với JDK 17.

#### Bước 5 — Biên dịch ứng dụng

```powershell
.\gradlew.bat clean :app:assembleDebug
```

Khi quá trình biên dịch thành công, PowerShell hiển thị:

```text
BUILD SUCCESSFUL
```

Tệp APK được tạo tại:

```text
app\build\outputs\apk\debug\app-debug.apk
```

#### Bước 6 — Khởi động Android Emulator

Trong Android Studio:

1. Truy cập **Tools → Device Manager**.
2. Chọn **Create Virtual Device**.
3. Chọn thiết bị, ví dụ Pixel 9.
4. Chọn Android System Image, ví dụ Android 15 – API 35.
5. Chọn System Image phù hợp với kiến trúc CPU.
6. Hoàn tất cấu hình và khởi động emulator.

Nếu emulator không thể khởi động, kiểm tra tính năng ảo hóa phần cứng trong BIOS/UEFI và Windows Hypervisor Platform.

Kiểm tra thiết bị đã kết nối:

```powershell
adb devices
```

Emulator cần xuất hiện với trạng thái `device`.

#### Bước 7 — Cài đặt ứng dụng

```powershell
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
```

Khi cài đặt thành công:

```text
Success
```

#### Bước 8 — Khởi chạy Lattice Space

```powershell
adb shell am start -n com.latticespace.app/.ui.MainActivity
```

Ứng dụng sẽ được mở trên emulator hoặc thiết bị Android đang kết nối.

---

### 2.6. Chạy trực tiếp bằng Android Studio

Phương pháp này áp dụng cho cả macOS và Windows.

1. Clone repository theo hướng dẫn tại mục 2.3.
2. Khởi động Android Studio.
3. Chọn **Open**.
4. Chọn thư mục gốc `lattice-space-android` chứa `settings.gradle`.
5. Mở phần cấu hình Gradle:
   - macOS: **Android Studio → Settings**.
   - Windows: **File → Settings**.
6. Truy cập **Build, Execution, Deployment → Build Tools → Gradle**.
7. Thiết lập **Gradle JDK** là JDK 17.
8. Chọn **Sync Project with Gradle Files**.
9. Chờ Gradle tải các thư viện và đồng bộ dự án.
10. Khởi động emulator từ **Tools → Device Manager**.
11. Chọn cấu hình chạy `app`.
12. Chọn emulator hoặc thiết bị Android.
13. Nhấn **Run** để biên dịch, cài đặt và khởi chạy ứng dụng.

Nếu chưa xuất hiện cấu hình chạy `app` sau khi Gradle Sync thành công:

1. Truy cập **Run → Edit Configurations**.
2. Chọn **+ → Android App**.
3. Đặt tên cấu hình là `app`.
4. Chọn module `app`.
5. Chọn **Launch: Default Activity**.
6. Lưu cấu hình và thực hiện Run.

Android Studio có thể tự tạo tệp `local.properties` để lưu đường dẫn Android SDK của máy.

---

### 2.7. Chạy trên thiết bị Android vật lý

Ngoài emulator, ứng dụng có thể được cài đặt trên thiết bị Android đáp ứng Minimum SDK 26.

1. Mở Settings trên điện thoại.
2. Kích hoạt Developer Options bằng cách nhấn liên tiếp vào Build Number theo hướng dẫn của thiết bị.
3. Bật USB Debugging.
4. Kết nối điện thoại với máy tính bằng cáp USB hỗ trợ truyền dữ liệu.
5. Chấp nhận yêu cầu cho phép USB Debugging.
6. Kiểm tra kết nối:

```bash
adb devices
```

7. Chọn thiết bị trong Android Studio và nhấn Run, hoặc cài đặt APK bằng ADB theo hướng dẫn tương ứng với hệ điều hành.

Nếu có nhiều thiết bị hoặc emulator đang kết nối, sử dụng tham số `-s` để chỉ định thiết bị:

```bash
adb -s <serial> shell am start -n com.latticespace.app/.ui.MainActivity
```

Thay `<serial>` bằng mã thiết bị thực tế lấy từ `adb devices`.

---

### 2.8. Xử lý các lỗi thường gặp

| Lỗi | Nguyên nhân và cách xử lý |
| --- | --- |
| `Repository not found` | Kiểm tra đường dẫn GitHub và quyền truy cập repository |
| `SDK location not found` | Khai báo `ANDROID_HOME` hoặc cấu hình Android SDK trong Android Studio |
| `JAVA_HOME is not set` | Khai báo `JAVA_HOME` trỏ đến thư mục JDK 17 |
| JDK không tương thích | Kiểm tra `java -version`, `javac -version` và Gradle JDK |
| `Permission denied: ./gradlew` | Trên macOS, chạy `chmod +x gradlew` |
| Thiếu Android SDK Platform | Cài đặt Android SDK Platform 36 |
| Thiếu Android SDK Build-Tools | Cài đặt phiên bản 36.0.0 trong SDK Manager |
| Chưa chấp nhận giấy phép Android SDK | Cài đặt các thành phần SDK qua SDK Manager và chấp nhận giấy phép |
| Gradle Sync thất bại | Kiểm tra kết nối Internet, JDK, Android SDK và thông báo lỗi Gradle |
| `adb: command not found` | Bổ sung thư mục `platform-tools` vào biến môi trường PATH |
| `no devices/emulators found` | Khởi động emulator hoặc kiểm tra kết nối USB |
| `device unauthorized` | Chấp nhận yêu cầu USB Debugging trên điện thoại |
| `more than one device/emulator` | Sử dụng `adb -s <serial>` để chỉ định thiết bị |
| Emulator không khởi động | Kiểm tra System Image, kiến trúc CPU, ảo hóa phần cứng và cấu hình đồ họa |
| Không có cấu hình chạy `app` | Thực hiện Gradle Sync, sau đó kiểm tra hoặc tạo Android App Run Configuration |

### 2.9. Lưu ý khi sử dụng

- `local.properties` chứa đường dẫn Android SDK riêng của từng máy nên không được đưa vào Git.
- Không cần thay đổi mã nguồn để cấu hình đường dẫn SDK hoặc JDK.
- Không cần cài đặt Gradle riêng vì dự án đã cung cấp Gradle Wrapper.
- Các thư mục `build/`, `.gradle/` và tệp APK được tạo tự động trong quá trình biên dịch.
- Ứng dụng có thể hoạt động offline sau khi cài đặt thành công.
- Dữ liệu lựa chọn và đăng ký là dữ liệu mô phỏng trong phiên sử dụng, không phải giao dịch thực tế.



## 3. Cấu trúc cây thư mục mã nguồn

```text
LatticeSpace/
├── app/
│   ├── artwork/                          # Artwork và thông tin nguồn tài nguyên
│   ├── src/main/
│   │   ├── AndroidManifest.xml           # Khai báo ứng dụng và Activity
│   │   ├── java/com/latticespace/app/
│   │   │   ├── domain/                   # Model và nghiệp vụ Java độc lập Android
│   │   │   │   ├── model/                # Sự kiện, địa điểm, geometry, graph
│   │   │   │   ├── repository/           # Hợp đồng truy xuất dữ liệu và lỗi tải
│   │   │   │   └── service/              # Hit-testing, tìm kiếm, đăng ký, routing
│   │   │   ├── data/                     # Đọc, kiểm tra và ánh xạ dữ liệu
│   │   │   │   ├── dto/                  # Cấu trúc dữ liệu JSON
│   │   │   │   ├── source/               # Đọc assets và JSON
│   │   │   │   ├── validator/            # Validation và kiểm tra toàn vẹn
│   │   │   │   ├── mapper/               # Chuyển DTO sang domain model
│   │   │   │   └── repository/           # MockEventRepository
│   │   │   ├── application/              # Điều phối state và tác vụ ứng dụng
│   │   │   │   ├── action/               # Action từ UI và kết quả tác vụ
│   │   │   │   ├── state/                # State snapshot và reducer
│   │   │   │   ├── projection/           # Suy ra dữ liệu trình bày
│   │   │   │   └── viewmodel/            # ViewModel và điều phối tác vụ nền
│   │   │   ├── ui/
│   │   │   │   ├── MainActivity.java     # Activity duy nhất, host điều hướng
│   │   │   │   ├── map/                 # Canvas, renderer, cache, transform, gesture
│   │   │   │   ├── explore/             # Bản đồ, tìm kiếm, bộ lọc, chú thích, sheet
│   │   │   │   ├── personal/            # Không gian cá nhân và thông tin ứng dụng
│   │   │   │   └── common/              # Thành phần giao diện dùng chung
│   │   │   └── di/                      # Manual dependency injection
│   │   ├── assets/
│   │   │   ├── data/                    # Năm file JSON runtime mock
│   │   │   └── licenses/                # Giấy phép font
│   │   └── res/
│   │       ├── drawable/                # Icon và nền giao diện
│   │       ├── font/                    # Plus Jakarta Sans
│   │       ├── layout/                  # Layout XML mặc định
│   │       ├── layout-land/             # Layout riêng cho màn hình ngang
│   │       ├── mipmap-anydpi-v26/       # Adaptive launcher icon
│   │       ├── navigation/              # Navigation graph
│   │       ├── values/                  # Chuỗi, màu, kích thước và theme
│   │       ├── values-v27/              # Theme theo phiên bản Android
│   │       └── xml/                     # Quy tắc trích xuất dữ liệu ứng dụng
│   ├── build.gradle                     # Cấu hình module app
│   └── proguard-rules.pro               # Quy tắc ProGuard
├── gradle/
│   ├── libs.versions.toml               # Version Catalog
│   └── wrapper/                         # Gradle Wrapper JAR và properties
├── build.gradle                         # Cấu hình plugin cấp dự án
├── settings.gradle                      # Module và repository dependency
├── gradle.properties                    # Thuộc tính Gradle
├── gradlew                              # Script build macOS/Linux
├── gradlew.bat                          # Script build Windows
└── README.md
```

Các thư mục cấu hình repository như `.github/` và các file hỗ trợ phát triển không được liệt kê trong sơ đồ trên. Mã ứng dụng được tổ chức theo **MVVM/UDF**; luồng cập nhật chính là **UI → Action → ViewModel/Reducer → State → UI**.


### Sơ đồ kiến trúc

```mermaid
flowchart TB
    subgraph UI["UI — Android Views / XML"]
        View["Activity / Fragment / Bottom Sheet"]
        Canvas["SpatialMapView / MapRenderer"]
    end

    subgraph Application["Application — MVVM / UDF"]
        VM["EventViewModel"]
        Reducer["StateReducer"]
        State["EventUiState"]
        Projection["StateProjection"]
        Effects["EffectDispatcher — tác vụ nền"]
    end

    subgraph Domain["Domain — Java độc lập Android"]
        Models["Domain Models"]
        Contract["EventRepository — interface"]
        Services["Discovery / Registration / Hit-testing / Routing"]
    end

    subgraph Data["Data"]
        Repo["MockEventRepository"]
        Source["AssetJsonDataSource"]
        Validator["EventDataValidator"]
        Mapper["EventDataMapper"]
        JSON[("JSON assets")]
    end

    DI["Manual DI — AppContainer"]

    View -->|"dispatch Action"| VM
    Canvas -->|"gesture / tap Action"| VM
    VM -->|"reduce"| Reducer
    Reducer -->|"snapshot mới"| State
    State --> Projection
    Projection -->|"dữ liệu trình bày"| View
    State -->|"LiveData / render"| Canvas
    VM -->|"điều phối effect"| Effects
    Effects -->|"kết quả thành Action"| VM
    Effects -->|"load"| Contract
    Effects -->|"tính đường"| Services
    Reducer -->|"quy tắc nghiệp vụ"| Services
    Canvas -->|"truy vấn hình học"| Services
    Repo -.->|"implements"| Contract
    Repo --> Source
    Source --> JSON
    Repo --> Validator
    Repo --> Mapper
    Mapper -->|"tạo model"| Models
    State -->|"tham chiếu model"| Models
    DI -.->|"khởi tạo và kết nối"| VM
    DI -.-> Repo
```

Mũi tên liền biểu diễn lời gọi hoặc luồng dữ liệu; mũi tên nét đứt thể hiện quan hệ triển khai interface và lắp ghép dependency. `domain` không phụ thuộc `application`, `data` hoặc `ui`; `data` triển khai hợp đồng repository của `domain`. UI gửi action và render state, không sở hữu business state riêng. Các tác vụ tải dữ liệu và tính đường trả kết quả về ViewModel qua action.

## 4. Tổ chức dữ liệu

Dataset đóng gói trong [`app/src/main/assets/data/`](app/src/main/assets/data/), trạng thái **RUNTIME_MOCK**, schema version **1.0.0**, dataset revision **1.0.4**:

| File | Nội dung |
| --- | --- |
| `dataset-manifest.json` | Dataset ID, revision, số lượng đối tượng và SHA-256 của bốn JSON dữ liệu |
| `event.json` | Thông tin sự kiện mô phỏng |
| `floor-plan.json` | Hệ tọa độ, boundary, Place, zone/region, walkway, vật cản và tường |
| `place-details.json` | Nội dung chi tiết và hồ sơ đơn vị trưng bày gắn với Place ID |
| `navigation-graph.json` | Node, edge và access point phục vụ tìm đường |

Manifest ghi nhận **226 Place, 8 zone, 37 zone region, 17 walkway, 222 node, 253 edge và 230 access point**. ID ổn định dùng để liên kết dữ liệu; mã hiển thị như A02 không thay thế ID nội bộ.

`MockEventRepository` đọc đủ bộ dữ liệu, kiểm tra JSON, checksum, revision, quan hệ và hợp đồng không gian trước khi ánh xạ. Chỉ công bố một `EventData` hoàn chỉnh; không hiển thị dataset tải dở. Lỗi tải dùng `DataLoadException`/`DataErrorCode`. Collections được bảo vệ bằng defensive copy và giao diện bất biến trong model.

Dữ liệu thiết kế, generator, fixture và kiểm thử phát triển được giữ tại máy, không thuộc cây bàn giao hiện tại. Runtime assets đã có đầy đủ nên build/chạy không cần các tài nguyên đó. Dữ liệu runtime không được sửa trực tiếp để giải quyết lỗi vẽ.

## 5. Chuyển đổi tọa độ và viewport

[`MapTransform`](app/src/main/java/com/latticespace/app/ui/map/MapTransform.java) là phép biến đổi chung cho vẽ và hit-testing. Với điểm world `w = (x, y)`, điểm màn hình cục bộ `p = (u, v)`, scale dương `s`, translation `t = (tx, ty)`:

```text
p = s · Rθ · w + t
w = Rθ⁻¹ · ((p − t) / s)
```

Ứng dụng dùng **θ = 90° ở Portrait**, **θ = 0° ở Landscape**. Trong hệ tọa độ Canvas có trục Y hướng xuống:

```text
Landscape (0°): u = s·x + tx       v = s·y + ty
                x = (u−tx)/s      y = (v−ty)/s

Portrait (90°): u = −s·y + tx      v = s·x + ty
                x = (v−ty)/s      y = −(u−tx)/s
```

Scale mặc định được tính từ bounds sau xoay và safe viewport:

```text
sFit = min((viewportWidth − 2·padding) / rotatedWorldWidth,
           (viewportHeight − 2·padding) / rotatedWorldHeight)
s = sFit · relativeZoom
```

Padding ngoài bản đồ là **16dp**, đổi sang pixel theo mật độ thiết bị. Relative zoom được giới hạn **0,8–8 lần** scale fit. Khi pinch, lấy điểm world `a` dưới tâm cũ bằng phép biến đổi ngược, rồi tính `tNew = centroidNew − sNew·Rθ·a`; sau đó clamp theo cùng safe viewport. Clamp có thể khiến tâm neo dịch chuyển tại giới hạn biên.

[`ViewportController`](app/src/main/java/com/latticespace/app/ui/map/ViewportController.java) quản lý cùng một phép biến đổi cho pan/zoom/fit, căn giữa khi bản đồ nhỏ hơn vùng khả dụng. Insets của system bars/cutout được xử lý tại Activity; overlay/sheet tham gia xác định vùng nội dung an toàn. Nhãn/icon giữ hướng đọc tự nhiên, không xoay chữ cùng world geometry.

## 6. Hit-testing

[`HitTestEngine`](app/src/main/java/com/latticespace/app/domain/service/HitTestEngine.java) thực hiện truy vấn hình học bằng Java:

1. Đổi tap từ tọa độ local của View về world bằng **nghịch đảo của transform đang vẽ**, kể cả pan, zoom và rotation.
2. Lọc candidate bằng bounding box; kiểm tra chính xác rectangle/polygon. Polygon dùng ray casting và kiểm tra cạnh, xét outer ring và holes; không chọn chỉ dựa trên bounding box.
3. Marker dạng point được xét bằng khoảng cách màn hình và bán kính marker/touch thực tế.
4. Nếu không trúng trực tiếp, xét tolerance gần biên với kiểm tra che chắn bởi vật cản, tường hoặc nội thất của Place khác. Nhiều candidate cùng hợp lệ trả `AMBIGUOUS` thay vì chọn tùy ý.
5. Trường hợp exact hit chồng nhau được giải quyết theo thứ tự vẽ xác định. Kết quả trả stable Place ID để dispatch action.

Vì phép vẽ và phép chạm dùng chung transform, vị trí chọn vẫn khớp sau xoay và thay đổi viewport; không thay thế polygon bằng ảnh nền hoặc hit box chữ nhật đơn giản.

## 7. Quản lý trạng thái

### Một nguồn trạng thái dùng chung

`EventViewModel` có scope Activity, sở hữu `EventUiState` và công bố qua `LiveData`. Bản đồ, danh sách và bottom sheet cùng đọc state này; UI gửi action để yêu cầu thay đổi thay vì tự sửa business state.

| Nhóm trạng thái | Thành phần | Nội dung |
| --- | --- | --- |
| Dữ liệu | `loadStatus`, `eventData`, `loadError` | Trạng thái tải, dataset đã kiểm tra và lỗi tải |
| Người dùng | `VisitorState` | Tập Place ID đã chọn và trạng thái đăng ký |
| Tìm kiếm/bộ lọc | `DiscoveryState` | Truy vấn và điều kiện lọc hiện hành |
| Bản đồ | `MapViewportState`, `MapPresentationState` | Tâm world, relative zoom và chế độ trình bày |
| Bảng thông tin | `BottomSheetState` | Ngữ cảnh, địa điểm đang xem và tab của sheet |
| Tìm đường | `RouteState` | Điểm khởi hành, các điểm đích và trạng thái/kết quả tính đường |
| Phản hồi thao tác | `pendingConfirmation`, `feedback`, `selectionUndo` | Xác nhận, thông báo và dữ liệu hoàn tác lựa chọn |

### Luồng cập nhật một chiều

```mermaid
flowchart LR
    UI["Thao tác người dùng"] --> Action["UiAction"]
    Action --> VM["EventViewModel"]
    VM --> Reducer["StateReducer"]
    Reducer --> State["EventUiState mới"]
    State --> LiveData["LiveData"]
    LiveData --> Render["Bản đồ / Danh sách / Sheet"]
```

1. UI phát action, chẳng hạn chọn địa điểm, đổi bộ lọc hoặc yêu cầu tìm đường.
2. ViewModel xử lý action theo thứ tự trên main thread; reducer kiểm tra quy tắc và tạo snapshot mới khi có thay đổi.
3. `LiveData` thông báo state mới để các View cập nhật đồng bộ. `StateProjection` suy ra dữ liệu trình bày và trạng thái hiển thị từ snapshot.
4. Với tải dữ liệu/tính đường, `EffectDispatcher` thực hiện công việc nền và trả kết quả về bằng action. Generation/revision guard ngăn kết quả cũ ghi đè yêu cầu mới; truy vấn tìm kiếm có debounce.

### Hành vi theo thao tác

| Thao tác | Cách quản lý state |
| --- | --- |
| Tap xem một địa điểm | Cập nhật focus/ngữ cảnh thông tin; focus được phân biệt với tập địa điểm đã chọn |
| Thêm/bỏ lựa chọn | Cập nhật `VisitorState`; bản đồ và danh sách cùng phản ánh snapshot mới |
| Đăng ký/hủy đăng ký | Kiểm tra capability và điều kiện nghiệp vụ, cập nhật trạng thái đăng ký và cách hiển thị liên quan |
| Tìm kiếm/lọc | Cập nhật discovery và kết quả trình bày; không tự xóa lựa chọn hoặc đăng ký |
| Pan/pinch | Giữ transform tạm tại View/controller trong gesture; commit tâm world và zoom tại ranh giới thao tác |
| Reset bản đồ | Thay đổi camera về khung nhìn mặc định, giữ lựa chọn và đăng ký |
| Xoay màn hình | View được tạo lại và đọc state từ ViewModel còn tồn tại; tính lại phép chiếu theo kích thước/hướng mới |

### Vòng đời và giới hạn lưu trữ

- State được biểu diễn bằng snapshot bất biến; UI không giữ một business store riêng. Binding và observer gắn với vòng đời View của Fragment.
- Activity/Fragment được recreation bình thường khi xoay, không dùng orientation lock hoặc `configChanges` để bỏ qua cơ chế này.
- Giữ state khi xoay không đồng nghĩa lưu bền sau khi process bị hệ điều hành hủy. Lựa chọn và đăng ký là dữ liệu phiên mô phỏng, không phải đăng ký trên máy chủ.

## 8. Tối ưu hiệu năng

### Tách xử lý dữ liệu khỏi luồng giao diện

Đọc, parse, kiểm tra dataset và tính đường được thực hiện trên executor nền. Repository chỉ trả về dataset hoàn chỉnh sau khi validation thành công, tránh hiển thị dữ liệu tải dở. Kết quả bất đồng bộ được kiểm tra generation/revision trước khi cập nhật state để không ghi đè yêu cầu mới bằng kết quả cũ.

Trong pan/pinch, View và `ViewportController` giữ transform tạm; viewport được commit tại ranh giới thao tác thay vì phát business state cho từng pixel di chuyển. Cách này giảm các lần cập nhật state và UI không cần thiết trong gesture.

### Cache hình học và tài nguyên vẽ

`GeometryCache` lưu Path và thông tin hình học để tái sử dụng khi render. Pan thay đổi phép chiếu world → screen, không dựng lại world geometry. Renderer tái sử dụng Paint, tài nguyên đồ họa và dữ liệu đo chữ khi phù hợp; hạn chế cấp phát đối tượng và tránh phép toán hình học nặng trong `onDraw()`.

### Giới hạn đối tượng cần xử lý theo viewport

`VisiblePlaceBatch` lưu danh sách Place giao với vùng nhìn có vùng đệm. Khi pan vẫn nằm trong coverage đã chuẩn bị, renderer tái sử dụng danh sách; khi vượt coverage hoặc điều kiện cache thay đổi, danh sách được xây dựng lại. Vùng đệm giúp tránh duyệt lại toàn bộ Place sau mỗi dịch chuyển nhỏ, đồng thời chuẩn bị nội dung ở biên khi kéo.

Danh sách giữ thứ tự vẽ xác định. Lọc theo viewport chỉ phục vụ render, không thay đổi dataset hoặc thay thế phép kiểm tra hình học chính xác khi hit-testing.

### Giữ lại lệnh vẽ và cập nhật style chọn lọc

Renderer giữ lại các lệnh vẽ theo Place để tái sử dụng qua những lần camera di chuyển, tách việc thay đổi transform khỏi việc xây dựng lại nội dung từng địa điểm.

Khi focus, selection hoặc registration thay đổi, cơ chế selective semantic invalidation xác định các Place cần cập nhật style và tái sử dụng style không đổi. Vì vậy, thao tác chọn một gian hàng không buộc tính lại toàn bộ style của bản đồ.

### Bố trí nhãn theo mức chi tiết

`LabelLayout` và `RenderPolicy` chọn mức chi tiết (LOD) theo zoom, đo chữ, kiểm tra containment và xử lý collision trước khi vẽ. Thứ tự ưu tiên xác định giúp nhãn ổn định hơn; ở mức tổng quan, ưu tiên nhận diện phân khu, còn khi phóng gần thì bổ sung chi tiết địa điểm.

Nhãn chỉ hiển thị khi đủ không gian theo quy tắc bố trí, không thu nhỏ chữ tùy ý hoặc thay đổi geometry để ép nhãn vừa.

### Redraw theo thay đổi

Ứng dụng yêu cầu redraw khi state hiển thị, viewport, kích thước hoặc animation thay đổi. Không duy trì vòng lặp vẽ liên tục khi bản đồ đứng yên. Geometry cache, visibility batch và dữ liệu vẽ được tái sử dụng trong phạm vi hợp lệ của từng cache.

## 9. Video demo

**Liên kết video:** https://drive.google.com/file/d/1BhG4wWyIuBV920dRcIEJvJzzMVUe_eHY/view?usp=sharing

Bản demo đã chuẩn bị dài khoảng **4 phút 56 giây**, có phụ đề thao tác và ghi rõ thiết bị thực hiện là **máy ảo Pixel 9, Android 15/API 35 trên macOS**. Video có cảnh xoay dọc → ngang và ngang → dọc, pan/pinch, chọn địa điểm, tìm kiếm/bộ lọc, đăng ký, chú thích, Reset và tìm đường. Video gồm các chương ghép; cảnh xoay được ghi liên tục trong từng đoạn.

## 11. Nhật ký sử dụng AI Agent

### Công cụ và trách nhiệm

Sử dụng **OpenAI Codex** trong workspace/IDE để hỗ trợ đọc đặc tả, sinh/chỉnh sửa Java/XML, kiểm thử, điều tra lỗi và biên soạn tài liệu/video demo. Không xác nhận model hoặc phiên bản cụ thể khi không có bằng chứng của từng phiên. Sinh viên giao nhiệm vụ, quyết định phạm vi, kiểm tra kết quả và chịu trách nhiệm về bản nộp.

Bảng dưới tổng hợp các giai đoạn sử dụng AI; không thay thế lịch sử commit và không gán lại thời gian hoặc tác giả cho những việc không có bằng chứng.

| Nhiệm vụ giao cho Agent | Phần được sinh/chỉnh sửa | Lỗi hoặc hạn chế phát hiện | Cách kiểm tra, điều chỉnh |
| --- | --- | --- | --- |
| Tìm hiểu kiến trúc ứng dụng | Phân tích MVVM/UDF, trách nhiệm các layer, tổ chức package và luồng Action → Reducer → State → UI; hỗ trợ giải thích trước khi triển khai | Giải thích tổng quát có thể chưa khớp ràng buộc riêng của dự án | Đối chiếu với đặc tả và mã nguồn; kiểm tra hướng phụ thuộc, vai trò ViewModel/repository và luồng cập nhật state |
| Tìm kiếm asset | Hỗ trợ tìm nguồn font Plus Jakarta Sans, tra cứu giấy phép và chuẩn bị tài nguyên đồ họa theo nhận diện của dự án | Asset tham khảo cần kiểm tra giấy phép, khả năng hiển thị tiếng Việt và độ phù hợp khi dùng trên Android | Kiểm tra nguồn font và giấy phép SIL OFL; đóng gói font offline, ghi nguồn trong `app/artwork/NOTICE.md` và kiểm tra hiển thị trên emulator |
| Chuẩn bị nền tảng Android theo kiến trúc đã chốt | Gradle/Version Catalog, Activity/Fragment, resources, manual DI | JDK của IDE không tương thích Gradle; cấu hình CLI không chứng minh IDE đã Sync | Chuyển sang Temurin 17 ổn định; kiểm tra Java/Javac/Gradle JVM; sinh viên chọn JDK và xác nhận Sync/Run |
| Xây dựng runtime mock, domain và repository | `domain/model`, `data/*`, JSON runtime assets | Dữ liệu mock ban đầu ít đa dạng; cần bảo toàn stable ID, geometry và contract | Thống kê/review dữ liệu; chủ dự án duyệt; kiểm tra checksum, mapping, repository và lỗi tải |
| Xây dựng state và các luồng ứng dụng | `application/*`, selection/registration, discovery, routing | Nguy cơ state bất nhất, kết quả nền cũ và mất state khi xoay | Kiểm thử reducer/domain/recreation; dùng snapshot bất biến, guard và ViewModel; duyệt luồng trên emulator |
| Vẽ bản đồ, tọa độ và tương tác | `ui/map/*`, `MapTransform`, `ViewportController`, `HitTestEngine` | Màu nền/đường biên, nhãn thiếu nhất quán, vùng an toàn và feedback chọn chưa phù hợp | Chủ dự án xem ảnh Portrait/Landscape, yêu cầu chỉnh từng vòng; thử pan, pinch, tap và xoay; chạy kiểm thử có mục tiêu |
| Hoàn thiện UI/UX | Explore, legend, sheet, tìm kiếm/bộ lọc và trang cá nhân | Sheet/controls chiếm nhiều diện tích ngang; thông báo che bản đồ; hướng icon và chú thích chưa thống nhất | Sinh viên kiểm tra giao diện thực tế, đưa feedback; Agent sửa theo phạm vi được duyệt và trình duyệt UI lại |

### Nguyên tắc kiểm tra kết quả AI

- Đối chiếu mã với đặc tả và quyết định đã được chủ dự án chấp nhận, không coi nội dung Agent sinh ra là mặc nhiên đúng.
- Kiểm tra diff, chạy build/kiểm thử phù hợp và quan sát emulator; phân biệt kết quả đã chạy với dự kiến hoặc kết quả lịch sử.
- Giữ Source Lock và ngoại lệ đã duyệt trong bộ hồ sơ tại máy; không thay đổi dữ liệu/spec để che lỗi render hoặc validation.
- Chỉ triển khai giai đoạn kế tiếp sau xác nhận của chủ dự án; không tự commit/push thay cho việc nghiệm thu.
- Trước khi nộp, sinh viên đọc, đối chiếu nhật ký này với quá trình thực tế và có thể giải thích kiến trúc, công thức, hit-testing, state và giới hạn hiệu năng.

## 12. Tài nguyên

Font **Plus Jakarta Sans** được đóng gói offline; giấy phép **SIL Open Font License 1.1** nằm tại [`app/src/main/assets/licenses/plus_jakarta_sans_ofl.txt`](app/src/main/assets/licenses/plus_jakarta_sans_ofl.txt). Nguồn artwork/font được ghi trong [`app/artwork/NOTICE.md`](app/artwork/NOTICE.md). Một số tài liệu tham chiếu thiết kế của notice thuộc hồ sơ lưu tại máy và không nằm trong cây bàn giao này.
