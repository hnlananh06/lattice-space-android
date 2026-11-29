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

## 2. Hướng dẫn chạy

### Môi trường

| Thành phần | Cấu hình dự án |
| --- | --- |
| Ngôn ngữ | Java 17 |
| Giao diện | Android Views/XML, Material Components, View Binding |
| Android Gradle Plugin / Gradle Wrapper | 8.13.2 / 8.13 |
| Android SDK | min 26, compile 36, target 36 |
| SDK Build Tools | 36.0.0 |
| Thiết bị chạy | Android 8.0/API 26 trở lên hoặc emulator tương ứng |

Cần Android Studio có hỗ trợ AGP của dự án, JDK 17 và Android SDK. Lần build đầu cần mạng để tải Gradle/dependency nếu máy chưa có cache. Không cần API key hoặc máy chủ ứng dụng.

### Android Studio

1. Clone repository rồi mở thư mục gốc chứa `settings.gradle` và `gradlew`.
2. Trong SDK Manager, cài **Android SDK Platform 36** và **Build Tools 36.0.0**.
3. Vào **Settings → Build, Execution, Deployment → Build Tools → Gradle**, chọn **Gradle JDK 17**, rồi **Sync Project with Gradle Files**.
4. Chọn cấu hình **app**, chọn emulator/thiết bị rồi nhấn **Run ▶**.

Nếu chưa có cấu hình chạy sau khi Sync thành công: **Run → Edit Configurations → + → Android App**, chọn module `app` và **Launch: Default Activity**. Android Studio có thể tự tạo `local.properties` để lưu đường dẫn SDK riêng của máy; không đưa file này vào Git.

### Dòng lệnh trên macOS/Linux

Đảm bảo `JAVA_HOME` trỏ tới JDK 17 và Android SDK được khai báo qua `ANDROID_HOME` hoặc `local.properties` tại máy:

```bash
java -version
javac -version
./gradlew --version
./gradlew :app:assembleDebug
```

APK nằm tại `app/build/outputs/apk/debug/app-debug.apk`. Khi đã kết nối đúng một thiết bị/emulator:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.latticespace.app/.ui.MainActivity
```

### Chạy trên Windows

#### Cách 1: Dùng Android Studio

1. Cài **JDK 17** và **Android Studio**.
2. Mở thư mục dự án trong Android Studio.
3. Vào **Tools → SDK Manager**, cài:
   - Android SDK Platform **36**.
   - Android SDK Build-Tools **36.0.0**.
   - Android SDK Platform-Tools.
4. Vào **File → Settings → Build, Execution, Deployment → Build Tools → Gradle**, chọn **Gradle JDK 17**.
5. Chạy **Sync Project with Gradle Files** và chờ hoàn tất.
6. Vào **Tools → Device Manager**, tạo và khởi động máy ảo Android API 26 trở lên.
7. Chọn cấu hình **app**, chọn máy ảo rồi nhấn **Run ▶**.

Có thể dùng điện thoại thay máy ảo: bật **USB debugging**, kết nối USB và chấp nhận yêu cầu cho phép gỡ lỗi trên điện thoại.

#### Cách 2: Dùng PowerShell

**Bước 1 — Mở PowerShell tại thư mục dự án**

Mở thư mục chứa `gradlew.bat` trong File Explorer, nhấp chuột phải và chọn **Open in Terminal**.

**Bước 2 — Khai báo JDK và Android SDK**

Thay đường dẫn JDK bên dưới bằng thư mục JDK 17 trên máy. Thư mục này phải chứa `bin\java.exe`.

```powershell
$env:JAVA_HOME = "C:\duong-dan-toi-jdk-17"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:Path"
```

Nếu SDK được cài ở vị trí khác, thay giá trị `ANDROID_HOME`. Có thể xem đường dẫn trong **Tools → SDK Manager → Android SDK Location**. Các thiết lập trên chỉ áp dụng cho cửa sổ PowerShell hiện tại.

**Bước 3 — Kiểm tra và build APK**

```powershell
java -version
javac -version
.\gradlew.bat --version
.\gradlew.bat :app:assembleDebug
```

Java, Javac và JVM của Gradle phải là **17**. Khi xuất hiện **BUILD SUCCESSFUL**, APK được tạo tại:

```text
app\build\outputs\apk\debug\app-debug.apk
```

**Bước 4 — Cài và mở ứng dụng**

Khởi động máy ảo hoặc kết nối điện thoại đã bật USB debugging, sau đó chạy:

```powershell
adb devices
adb install -r .\app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.latticespace.app/.ui.MainActivity
```

| Tình huống | Cách xử lý |
| --- | --- |
| Thiết bị hiện `unauthorized` | Mở điện thoại và chấp nhận yêu cầu USB debugging |
| Không thấy thiết bị | Kiểm tra máy ảo, cáp USB hoặc driver USB của điện thoại |
| Có nhiều thiết bị | Thêm `-s <serial>` sau `adb` ở lệnh cài/mở ứng dụng; lấy serial từ `adb devices` |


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

### Kiểm chứng và giới hạn

Hiệu năng được khảo sát bằng thao tác native pan, pinch-to-zoom, selection và animated Reset ở cả Portrait/Landscape trên emulator Pixel 9/API 35; có AVD độ phân giải thấp hơn để đối chiếu. Các lượt đo được tách khỏi quay video, profiler và regression test, sử dụng số liệu thời gian frame từ `gfxinfo` kết hợp quan sát thao tác.

Kết quả vẫn ghi nhận frame chậm trong một số thao tác, đặc biệt pinch/selection. Đối chiếu AVD chưa đủ để quy toàn bộ nguyên nhân cho emulator hoặc GPU. Chưa kiểm chứng trên thiết bị Android vật lý và không khẳng định mọi thao tác luôn đạt 60 FPS. Video demo phục vụ minh họa chức năng, không được dùng thay cho số liệu đo hiệu năng.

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
| Tạo bộ test kiểm thử | Sinh/chỉnh sửa JUnit tests cho domain, dữ liệu, state, tọa độ, hit-testing và routing; Android instrumented tests cho gesture, UI và recreation | Test có thể bỏ sót trường hợp biên; thao tác tự động có thể phụ thuộc timing/IME; test PASS không thay thế đánh giá trực quan hoặc đo hiệu năng | Rà soát assertion và trường hợp biên; tái hiện lỗi bằng test trước khi sửa, chạy lại test liên quan và đối chiếu với thao tác thực tế trên emulator |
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
