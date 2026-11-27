# Lattice Space – Technology Stack Selection

## 1. Document Information

| Thuộc tính | Nội dung |
|---|---|
| Project | Lattice Space |
| Task ID | T04 – Technology Stack Selection |
| Epic | 01 – Planning & Analysis |
| Priority | P0 |
| Dependency | T03 – Product Scope & Business Rules v2.1.0 |
| Blocks | T05, T06, T09 |
| Deliverable | `docs/planning/04-technology-stack.md` |
| Trello | [T04 – Technology Stack Selection](https://trello.com/c/gsTFd3Vo/4-t04-technology-stack-selection) |

## 2. Core Technology Stack

| Thành phần | Công nghệ |
|---|---|
| Platform | Native Android |
| Programming Language | Java |
| UI Framework | Android Views |
| UI Layout | XML Layout |
| Design System | Material Design 3 – Material Components for Android |
| Spatial Rendering | Custom View + `android.graphics.Canvas` |
| Architecture | MVVM (Model–View–ViewModel) |
| Data Flow | Unidirectional Data Flow (UDF) |
| State Management | AndroidX ViewModel + LiveData |
| View Access | View Binding |
| Navigation | Single Activity + Fragment + Navigation Component |
| Data Source | Local JSON (Mock Data) + Mock Repository |
| JSON Serialization / Deserialization | Gson |
| Routing Algorithm | Dijkstra + `PriorityQueue` |
| Background Processing | `ExecutorService` |
| Dependency Injection | Manual DI |
| Build System | Gradle – Groovy DSL |
| Dependency Version Management | Gradle Version Catalog (`gradle/libs.versions.toml`) |
| Testing | JUnit 4 + Espresso |

## 3. UI Components

| Thành phần | Công nghệ / API |
|---|---|
| Activity và Fragment | AndroidX AppCompat, Fragment |
| Bố cục giao diện | ConstraintLayout, CoordinatorLayout, XML Layout |
| Thanh tìm kiếm | TextInputLayout, TextInputEditText |
| Bộ lọc | Chip, ChipGroup |
| Bản đồ tương tác | Custom View (`SpatialMapView`) |
| Bottom Sheet | BottomSheetBehavior + CoordinatorLayout |
| Danh sách kết quả, lựa chọn, yêu thích và đăng ký | RecyclerView |
| Nút thao tác | MaterialButton, FloatingActionButton |
| Hộp thoại xác nhận | MaterialAlertDialogBuilder |
| Thông báo phản hồi | Snackbar |
| Thanh điều hướng | BottomNavigationView + Navigation Component |
| Màu sắc, typography, theme và kích thước | Android XML Resources |
| Logo và hình ảnh địa điểm | ImageView, Drawable Resources, Assets |
| Portrait và Landscape | Android Resource Qualifiers (`layout`, `layout-land` khi cần) |

## 4. Spatial Engine & Navigation

| Thành phần | Công nghệ / API |
|---|---|
| Vẽ toàn bộ sơ đồ | `android.graphics.Canvas`, Custom View, `onDraw()` |
| Tài nguyên đồ họa | `Paint`, `Path`, `RectF`, `Bitmap` |
| Chuyển đổi tọa độ World / Screen | `Matrix`, `PointF` |
| Xử lý sự kiện chạm | `MotionEvent`, `onTouchEvent()` |
| Tap và Pan | `GestureDetector` |
| Pinch-to-Zoom | `ScaleGestureDetector` |
| Hit-testing | Kiểm tra hình học trong hệ tọa độ World |
| Reset View và Focus Animation | `ValueAnimator` |
| Cập nhật vùng vẽ | `invalidate()`, `postInvalidateOnAnimation()` |
| Đồ thị lối đi | Weighted Graph, Adjacency List |
| Tìm đường ngắn nhất | Dijkstra, `java.util.PriorityQueue` |
| Lộ trình nhiều điểm | Dijkstra theo từng chặng, theo thứ tự điểm dừng người dùng chọn |
| Vẽ tuyến đường | `Canvas`, `Path`, `Paint` |

## 5. Architecture & State Management

| Thành phần | Công nghệ / Mô hình |
|---|---|
| Presentation | Activity, Fragment, Android Views, View Binding |
| Application State | Shared ViewModel, LiveData / MutableLiveData |
| State Flow | Unidirectional Data Flow (UDF) |
| Business Logic | Java classes, enums và các lớp xử lý nghiệp vụ |
| Data Access | Mock Repository |
| Dependency Injection | Manual DI |
| Background Tasks | `ExecutorService` |
| Registration State | `Map<ID, RegistrationStatus>` – NONE, REGISTERED, CANCELLED |
| Selection / Favorite State | Các tập ID độc lập (`Set`) |
| Orientation State | ViewModel dùng chung qua configuration change |
| Guest Session | Trạng thái cục bộ trong phiên sử dụng |

## 6. Data & Resources

| Thành phần | Công nghệ / Vị trí |
|---|---|
| Dữ liệu sự kiện, địa điểm và đồ thị | JSON trong `app/src/main/assets/` |
| Đọc dữ liệu | Android AssetManager |
| Ánh xạ JSON sang Java model | Gson |
| Data Models | Java classes và enums |
| Logo và ảnh | Android Drawable Resources / Assets |
| Giao diện và tài nguyên | `app/src/main/res/` |
| Trạng thái khách tham dự | Shared ViewModel, bộ nhớ trong phiên |
| Chế độ truy cập | Guest-first, không yêu cầu tài khoản |
| Kết nối | Dữ liệu cục bộ, không yêu cầu Internet hoặc backend trong P0 |

## 7. Development Environment

| Thành phần | Cấu hình cơ sở |
|---|---|
| IDE | Android Studio Stable, tương thích AGP |
| JDK | 17 |
| Java source / target compatibility | Java 17 |
| Android Gradle Plugin (AGP) | 8.13.2 |
| Gradle Wrapper | 8.13 |
| Minimum SDK | API 26 – Android 8.0 |
| Compile SDK | API 36 |
| Target SDK | API 36 |
| Build Scripts | Groovy DSL (`build.gradle`, `settings.gradle`) |
| Version Catalog | `gradle/libs.versions.toml` |
| Version Control | Git |
| Source Repository | GitHub |
| Project Management | Trello |

Cấu hình SDK, phiên bản Gradle và phiên bản thư viện cụ thể được xác nhận, khóa phiên bản và kiểm tra build tại T09 – Project & GitHub Setup.

## 8. Dependencies

| Thư viện | Artifact |
|---|---|
| AndroidX Core | `androidx.core:core` |
| AppCompat | `androidx.appcompat:appcompat` |
| Material Components for Android | `com.google.android.material:material` |
| AndroidX Fragment | `androidx.fragment:fragment` |
| ConstraintLayout | `androidx.constraintlayout:constraintlayout` |
| CoordinatorLayout | `androidx.coordinatorlayout:coordinatorlayout` |
| Lifecycle ViewModel | `androidx.lifecycle:lifecycle-viewmodel` |
| Lifecycle LiveData | `androidx.lifecycle:lifecycle-livedata` |
| Navigation Fragment | `androidx.navigation:navigation-fragment` |
| Navigation UI | `androidx.navigation:navigation-ui` |
| RecyclerView | `androidx.recyclerview:recyclerview` |
| Gson | `com.google.code.gson:gson` |
| JUnit 4 | `junit:junit` |
| AndroidX Test JUnit | `androidx.test.ext:junit` |
| AndroidX Test Runner | `androidx.test:runner` |
| Espresso Core | `androidx.test.espresso:espresso-core` |
| AndroidX Core Testing | `androidx.arch.core:core-testing` |

View Binding được bật trong cấu hình Android Gradle Plugin.

## 9. Testing & Development Tools

| Thành phần | Công cụ |
|---|---|
| Unit Testing | JUnit 4 |
| ViewModel / LiveData Testing | AndroidX Core Testing (`InstantTaskExecutorRule`) |
| Instrumentation Testing | AndroidX Test Runner |
| UI Testing | Espresso |
| Device Testing | Android Emulator, thiết bị Android thực tế nếu có |
| Static Analysis | Android Lint |
| Performance Profiling | Android Studio Profiler, System Trace |
| Debugging | Android Studio Debugger, Logcat |
