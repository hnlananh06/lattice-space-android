# Lattice Space – Application Architecture

## 1. Document Information

| Thuộc tính | Nội dung |
|---|---|
| Project | Lattice Space |
| Task ID | T05 – Application Architecture |
| Epic | 02 – System Design |
| Priority | P0 |
| Version | 1.0.0 |
| Architecture | MVVM + Layered Architecture + UDF |
| Status | Kiến trúc đã chốt; triển khai và kiểm chứng ở các task phát triển |
| Dependencies | T03 v2.1.0, T04 – Technology Stack Selection |
| Blocks | T08, T09 |
| Deliverable | `docs/architecture/05-architecture.md` |
| Trello | [T05 – Application Architecture](https://trello.com/c/jkQxw63S/5-t05-application-architecture) |

## 2. Architecture Overview

**Kiến trúc chính thức: MVVM + Layered Architecture + Unidirectional Data Flow (UDF).**

| Khía cạnh | Quyết định kiến trúc |
|---|---|
| Architecture Style | Layered Architecture: Presentation, Application & State, Domain, Data |
| Presentation Pattern | MVVM (Model–View–ViewModel) |
| Data Flow | Unidirectional Data Flow (UDF) |
| Dependency Rule | Dependency Inversion tại ranh giới repository; domain độc lập Android |
| Data Access | Repository Pattern |
| Dependency Injection | Manual DI |
| Module Strategy | Một Gradle module `app`; phân chia bằng Java package |
| UI Organization | Feature-based: Explore, Routes, My Space |
| State Management | Activity-scoped ViewModel + LiveData; Single Source of Truth |
| Navigation | Single Activity + Fragment + Navigation Component |
| Platform & UI | Native Android, Java, XML Layout, Material Components for Android |
| Spatial Rendering | `SpatialMapView` + Android Canvas; dùng chung renderer giữa Explore và Routes |
| Data & Background Tasks | Local JSON, AssetManager, Gson, Mock Repository, ExecutorService |

Phạm vi kiến trúc: 49 P0 (33 Core, 16 Extension); 53 P1 nằm ngoài phiên bản hiện tại. Guest-first, không đăng nhập, không backend, không GPS. Mỗi màn hình bản đồ sử dụng một Canvas để vẽ toàn bộ sơ đồ.

### 2.1. Sơ đồ các thành phần và giao tiếp lúc chạy

```mermaid
flowchart TD
    A[MainActivity / NavHostFragment] --> E[ExploreFragment]
    A --> R[RoutesFragment]
    A --> M[MySpaceFragment]
    E --> C[SpatialMapView / MapRenderer]
    R --> C
    E -->|UI actions| V[EventViewModel]
    R -->|UI actions| V
    M -->|UI actions| V
    V -->|LiveData EventUiState| E
    V -->|LiveData EventUiState| R
    V -->|LiveData EventUiState| M
    V --> D[Domain services]
    V -->|Load event via interface| Q[MockEventRepository]
    Q --> J[Local JSON / Assets]
    X[AppContainer / ViewModelFactory] -. inject .-> V
```

### 2.2. Thành phần MVVM

| Thành phần | Vị trí triển khai |
|---|---|
| Model | Domain models, domain services, repository interface và data implementation |
| View | MainActivity, Fragment, XML, SpatialMapView, Bottom Sheet, RecyclerView |
| ViewModel | EventViewModel, EventUiState và UiAction |

## 3. Layers & Dependency Rules

| Layer | Package | Trách nhiệm |
|---|---|---|
| Presentation | `ui` | Activity, Fragment, XML, View Binding, adapters, Custom View, animation, giao tiếp người dùng |
| Application & State | `application` | ViewModel, UI actions, state snapshots, điều phối nghiệp vụ, quản lý tác vụ |
| Domain | `domain` | Mô hình dữ liệu, hợp đồng repository, quy tắc đăng ký, tìm/lọc, hình học và Dijkstra |
| Data | `data` | AssetManager, Gson, DTO, mapper, kiểm tra dữ liệu và triển khai repository |
| Composition Root | `di` | Manual DI, tạo repository, services, executor và ViewModel factory |

Hướng phụ thuộc mã nguồn (khác với luồng giao tiếp lúc chạy):

```mermaid
flowchart TD
    UI[Presentation - ui] --> APP[Application - application]
    UI --> DOMAIN[Domain - domain]
    APP --> DOMAIN
    DATA[Data - data] --> DOMAIN
    DI[Composition Root - di] --> APP
    DI --> DATA
    DI --> DOMAIN
```

`EventRepository` nằm trong Domain; `MockEventRepository` nằm trong Data và triển khai interface này. Application chỉ biết interface; Composition Root cung cấp implementation.

Quy tắc phụ thuộc:

- `ui` phụ thuộc hợp đồng/state của `application` và các mô hình/hàm hình học cần để render; không gọi trực tiếp repository hoặc tự sửa dữ liệu nghiệp vụ.
- `application` phụ thuộc `domain`, nhận repository thông qua interface.
- `domain` là Java thuần, không phụ thuộc Activity, Fragment, View, LiveData, Gson hoặc Android Context; dùng các kiểu hình học world Java thuần.
- `data` triển khai interface của `domain`, chuyển DTO thành domain model; không phụ thuộc `ui` hoặc ViewModel.
- `di` nối các implementation; không chứa quy tắc nghiệp vụ. `Application` chỉ giữ dependencies dùng chung, không giữ UI state của khách.
- `Matrix`, `Canvas`, `Paint`, `Path`, `RectF`, `MotionEvent` thuộc adapter/rendering Android ở `ui/map`, không đưa vào domain.

## 4. Application Navigation

```mermaid
flowchart LR
    Start[Mo ung dung] --> E[Explore]
    E <--> R[Routes]
    E <--> M[My Space]
    R <--> M
```

| Destination | Trách nhiệm | Thành phần chính |
|---|---|---|
| Explore | Bản đồ mặc định, tìm kiếm, lọc, legend, reset, thông tin, chọn, đăng ký/hủy, yêu thích | SpatialMapView, BottomSheetBehavior, RecyclerView, Material components |
| Routes | Chọn nguồn/đích thủ công, điểm dừng, đổi thứ tự, tính/xóa tuyến, xem bản đồ | SpatialMapView, route controls, RecyclerView |
| My Space | Danh sách yêu thích, đăng ký hiệu lực; bỏ yêu thích, hủy, mở địa điểm trên bản đồ | RecyclerView, danh sách rỗng, hộp thoại xác nhận |

`MainActivity` chứa `NavHostFragment` và `BottomNavigationView`; Explore là start destination. Các Fragment dùng cùng `EventViewModel` lấy từ `ViewModelProvider(requireActivity(), factory)`. Khi mở một địa điểm từ My Space, gửi ID vào state dùng chung rồi điều hướng Explore và thực hiện focus khi View sẵn sàng. Không tạo Login, Agenda, Admin hoặc destination P1.

## 5. Domain Models & Class Responsibilities

### 5.1. Domain models

| Class / Enum | Nội dung |
|---|---|
| `EventMap` | ID sự kiện, bounds, phân khu, địa điểm, tiện ích, hình học nền và đồ thị |
| `Zone` | ID, nhãn, vùng phân khu |
| `MapPlace` | ID, tên, loại, phân khu, mô tả, hình học, điểm tiếp cận, dữ liệu đăng ký nếu áp dụng, ID hồ sơ nếu có |
| `PlaceType` | BOOTH, MEETING_ROOM, AUDITORIUM, RESTROOM, EXIT, INFORMATION_DESK, ENTRANCE |
| `ExhibitorProfile` | ID, tên, giới thiệu, lĩnh vực, đường dẫn tài nguyên ảnh/logo |
| `RegistrationInfo` | Điều kiện mở/đóng, tổng sức chứa, số suất khả dụng ban đầu |
| `RegistrationStatus` | NONE, REGISTERED, CANCELLED |
| `AvailabilityStatus` | AVAILABLE, UNAVAILABLE, NOT_APPLICABLE |
| `WorldPoint`, `WorldBounds`, `PlaceGeometry` | Tọa độ và vùng hình học Java thuần |
| `GraphNode`, `GraphEdge`, `WalkwayGraph` | Nút, cạnh đi được, trọng số không âm, adjacency list |
| `RouteEndpoint` | Vị trí xuất phát/đích, nút tiếp cận hoặc điểm hợp lệ trên cạnh |
| `RouteResult` | Các chặng, nút/tọa độ tuyến, điểm dừng, kết quả hoặc lỗi |
| `FilterCriteria` | Tập phân khu, loại, trạng thái hiển thị được chọn |

Các model là immutable hoặc được đóng gói để không bị sửa từ bên ngoài. ID là `String` ổn định. Chi tiết JSON schema, kích thước hình học, vị trí tiện ích và đồ thị chốt ở task dữ liệu/bố cục; danh sách class là hợp đồng kiến trúc cho các task triển khai.

### 5.2. Domain services

| Class / Interface | Trách nhiệm |
|---|---|
| `EventRepository` | Hợp đồng tải dữ liệu sự kiện đã được kiểm tra |
| `RegistrationService` | Kiểm tra tính khả dụng, đăng ký/hủy/đăng ký lại từng ID; trả kết quả nghiệp vụ |
| `AvailabilityResolver` | Suy ra số suất và khả dụng từ dữ liệu ban đầu + trạng thái đăng ký |
| `DiscoveryEngine` | Tìm theo tên/mã, kết hợp AND/OR, trả tập ID khớp và số kết quả |
| `HitTestEngine` | Kiểm tra điểm world thuộc vùng đối tượng theo quy tắc biên nhất quán |
| `DijkstraRouter` | Tìm đường ngắn nhất với PriorityQueue trên đồ thị có trọng số không âm |
| `RoutePlanner` | Ánh xạ điểm tiếp cận, tính từng chặng theo thứ tự, xử lý tuyến không khả thi |

Các service không sở hữu bản sao trạng thái khách và không cập nhật View. ViewModel điều phối kết quả và phát snapshot mới.

### 5.3. Application, data & UI classes

| Class | Trách nhiệm |
|---|---|
| `EventViewModel` | Nguồn ghi duy nhất của state khách, xử lý action, điều phối repository/services, phát LiveData |
| `EventViewModelFactory` | Cung cấp dependencies cho ViewModel |
| `EventUiState` | Snapshot bất biến của trạng thái sự kiện và tương tác |
| `UiAction` | Hợp đồng hành động có kiểu rõ ràng; Java class/enum và payload tương ứng |
| `MockEventRepository` | Đọc và kiểm tra JSON cục bộ, cung cấp EventMap immutable |
| `AssetJsonDataSource` | Mở stream assets, đọc JSON, đóng stream và trả DTO |
| `EventDataMapper`, `EventDataValidator` | Ánh xạ DTO, kiểm tra ID, tham chiếu, số suất, geometry và graph |
| `AppContainer` | Cung cấp repository và domain services, factory; quản lý dependency scope |
| `MainActivity` | Navigation, system insets, ViewModel scope |
| `ExploreFragment`, `RoutesFragment`, `MySpaceFragment` | Observe state bằng viewLifecycleOwner, bind UI, gửi action |
| `SpatialMapView` | Custom View: gesture, draw, viewport adapter, báo ID/action; không sở hữu nghiệp vụ |
| `MapRenderer` | Vẽ nền, đối tượng, nhãn, trạng thái, tuyến và marker; cache tài nguyên đồ họa |
| `ViewportController` | Matrix/inverse, pan/zoom clamp, focus/reset animation, chuyển kích thước |
| `MapGestureHandler` | Phối hợp GestureDetector và ScaleGestureDetector; phân biệt tap/pan/pinch |
| `BottomSheetController` | Đồng bộ BottomSheetBehavior và nội dung sheet với state |
| `PlaceAdapter`, `SelectionAdapter`, `RouteStopAdapter` | RecyclerView, bind dữ liệu, phát callback theo ID; không giữ state nghiệp vụ |

## 6. State Management

### 6.1. State ownership

`EventViewModel` giữ `private MutableLiveData<EventUiState>`; expose `LiveData<EventUiState>` chỉ đọc. Mọi cập nhật nghiệp vụ đi qua `dispatch(UiAction)` trên main thread. Snapshot mới chứa các collection không thể sửa từ bên ngoài; tái sử dụng dữ liệu sự kiện/hình học immutable thay vì sao chép toàn bộ 200 đối tượng mỗi lần gesture.

| State | Nội dung chính | Nguồn ghi |
|---|---|---|
| `EventUiState` | Load status, EventMap, các state con, phản hồi hiện tại nếu có | EventViewModel |
| `VisitorState` | `selectedIds`, `favoriteIds`, `registrationStatusById` | EventViewModel qua domain services |
| `DiscoveryState` | Query, FilterCriteria; kết quả khớp và số lượng suy ra | EventViewModel qua DiscoveryEngine |
| `MapViewportState` | Scale tương đối fit mặc định, world center; snapshot độc lập cho Explore/Routes | EventViewModel nhận viewport commit |
| `BottomSheetState` | Focused place ID (nullable), mức thu gọn/mở rộng, chế độ chi tiết/danh sách | EventViewModel |
| `RouteState` | Nguồn, danh sách điểm dừng có thứ tự (gồm đích cuối), kết quả/lỗi, request revision | EventViewModel qua RoutePlanner |

Focus không đồng nghĩa Selection; trạng thái yêu thích độc lập. `registeredIds`, số suất còn lại, khả dụng, trạng thái màu, danh sách My Space, kết quả tìm/lọc là dữ liệu suy ra từ snapshot, không phải các nguồn ghi độc lập. Có thể memoize theo dependency thay đổi, không chạy lại bộ lọc/đồ thị cho mỗi khung pan.

Viewport tạm thời trong một gesture/animation thuộc `ViewportController`; commit snapshot vào ViewModel khi kết thúc gesture/animation, khi rời màn hình hoặc lưu cấu hình. Không để snapshot cũ ghi đè animation đang chạy. Khi focus/reset mới, thao tác cũ bị hủy và trạng thái cuối được đồng bộ. Nếu View bị tái tạo trong khi gesture, lưu viewport gần nhất hợp lệ và khôi phục trước khi nhận thao tác mới.

### 6.2. Registration invariants

- Mặc định ID chưa có trong map trạng thái đăng ký là NONE. Giữ CANCELLED trong map suốt phiên.
- Chỉ đối tượng nghiệp vụ có RegistrationInfo mới đăng ký được; tiện ích NOT_APPLICABLE.
- `remainingSlots = initialAvailableSlots - (status == REGISTERED ? 1 : 0)`.
- Kiểm tra mở/đóng, số suất, trạng thái và ID ngay lúc xác nhận. Một lượt đăng ký/hủy tương ứng một ID.
- REGISTERED không nằm trong selectedIds; khi đăng ký thành công bỏ ID đó khỏi lựa chọn. Khi hủy không tự chọn lại; yêu thích không đổi.
- REGISTERED là tập duy nhất hiển thị ở My Space – Đã đăng ký; CANCELLED hiện nhãn trong Bottom Sheet. Không lưu lịch sử nhiều lần.

```mermaid
stateDiagram-v2
    [*] --> NONE
    NONE --> REGISTERED: Confirm valid registration
    REGISTERED --> CANCELLED: Confirm cancellation
    CANCELLED --> REGISTERED: Confirm valid re-registration
```

Mỗi chuyển trạng thái hợp lệ phát một snapshot nhất quán. Đăng ký trùng, hủy lặp, đóng/hết suất và dismiss hộp thoại không thay đổi trạng thái/số suất. Availability của địa điểm được tính độc lập với trạng thái đăng ký cá nhân.

### 6.3. Map render state

Ưu tiên trạng thái chính: REGISTERED > UNAVAILABLE > SELECTED > AVAILABLE. CANCELLED không có màu nền riêng; hiển thị theo khả dụng/lựa chọn. Tiện ích dùng ký hiệu loại riêng. Favorite, focus, dim do filter, tuyến và marker là lớp hiển thị bổ sung.

`MapRenderState` (UI projection) gồm reference EventMap, tập ID khớp, trạng thái hiển thị theo ID, favorite/focus, tuyến và điểm dừng. Renderer nhận snapshot chỉ đọc, không sửa domain model. Bottom Sheet, My Space, filter count và Canvas cùng nhận state mới từ ViewModel.

## 7. Unidirectional Data Flow

```mermaid
sequenceDiagram
    participant U as Guest Visitor
    participant F as Fragment / SpatialMapView
    participant V as EventViewModel
    participant D as Domain Service
    U->>F: Action
    F->>V: dispatch(UiAction)
    V->>D: Validate / Compute
    D-->>V: Result
    V->>V: Build next immutable state
    V-->>F: LiveData EventUiState
    F->>F: Render / Bind / Invalidate if changed
```

| Luồng | Hành động và cập nhật |
|---|---|
| Tải sự kiện | ViewModel phát Loading; executor đọc repository; main thread phát Ready hoặc Error (có retry). Không tạo lại dữ liệu khách khi xoay màn hình. |
| Tap / bỏ chọn | Viewport inverse -> world hit-test -> ID -> action; ViewModel cập nhật focus và selectedIds theo BR-06–13; sheet/map cùng nhận snapshot. |
| Tìm/lọc | Query + criteria -> DiscoveryEngine -> matched IDs/count; giữ lựa chọn, yêu thích, đăng ký và route; cập nhật dim, empty result. |
| Đăng ký | ConfirmRegistration(id) -> kiểm tra -> REGISTERED + bỏ chọn -> cập nhật số suất, Canvas, sheet, kết quả lọc và My Space. |
| Hủy | ConfirmCancellation(id) -> CANCELLED nếu REGISTERED -> hoàn suất suy ra -> cập nhật UI, giữ favorite. |
| Yêu thích | ToggleFavorite(id) -> thay đổi tập ID; không thay đổi đăng ký, lựa chọn. |
| Focus / Reset | FocusPlace(id) hoặc ResetViewport -> yêu cầu animation của View -> commit viewport; không xóa filter/route/visitor state. |
| Dẫn đường | Thay nguồn/điểm dừng -> tăng revision, hủy/vô hiệu tuyến cũ -> executor tính route -> kiểm tra revision -> phát kết quả/lỗi. |
| Xóa tuyến | Tăng revision để vô hiệu kết quả đang chạy, xóa cấu hình/kết quả tuyến; không xóa dữ liệu khách. |

Thông báo và điều hướng một lần được biểu diễn bằng yêu cầu có ID và xác nhận tiêu thụ sau khi xử lý; không phát lại thao tác đăng ký khi observer được gắn lại. Hộp thoại chỉ gửi action sau khi người dùng xác nhận, không sửa state từ listener của adapter.

## 8. Spatial Rendering & Gesture Architecture

### 8.1. Render pipeline

Một `SpatialMapView.onDraw(Canvas)` vẽ theo thứ tự: nền/tường/lối đi → phân khu → đối tượng và trạng thái → nhãn/ký hiệu → tuyến/marker và focus. Dùng `canvas.save()`, transform và `restore()`; route không tạo lớp View riêng và không tham gia hit-testing. Các công cụ XML (legend, search, bottom sheet, navigation) nằm ngoài bề mặt vẽ, không thay thế đối tượng bản đồ.

- Renderer cache Paint, Path, RectF, text metrics, geometry và bitmap cần thiết ngoài vòng `onDraw()`; cập nhật cache khi dữ liệu/style đổi.
- Vẽ lại khi snapshot hiển thị, kích thước, viewport hoặc animation đổi. Không gọi invalidate liên tục trong onDraw. Dùng postInvalidateOnAnimation cho gesture/animation.
- Không đọc JSON, decode ảnh, chạy Dijkstra hay cấp phát đồ họa nặng trong onDraw; không tạo 200 View/Button.
- Culling theo bounds viewport khi cần; hit-test chỉ trên ID có thể tương tác theo state tìm/lọc và chế độ hiện tại.

### 8.2. Coordinate contract

World là hệ tọa độ cố định của sơ đồ; Screen là tọa độ pixel cục bộ của SpatialMapView (không phải tọa độ toàn màn hình). Tại một kích thước View, `s > 0` là scale thực và `t` là offset pixel:

```text
screen = s * world + t
world  = (screen - t) / s
```

`Matrix` biểu diễn phép biến đổi trên, inverse dùng cùng snapshot. Không dùng hai công thức/offset độc lập cho renderer và hit-test. Với centroid cũ `f0`, centroid mới `f1`, scale đã clamp `s1`, tính điểm neo `w = (f0 - t0) / s0` và offset `t1 = f1 - s1 * w`; sau đó clamp pan. Nếu centroid không dịch chuyển, điểm neo giữ nguyên vị trí trên màn hình trừ khi chạm biên. Không cộng pan hai lần trong pinch.

Scale mặc định fit toàn bộ bounds vào vùng Canvas khả dụng với padding. Giới hạn zoom và pan được cấu hình tại task spatial; luôn giữ phần sơ đồ có thể quan sát, căn giữa trục nếu nội dung nhỏ hơn viewport. Khi xoay, tính lại fit scale theo kích thước mới, phục hồi zoom tương đối và world center, clamp lại. Reset dùng ValueAnimator về fit scale/center mặc định, chỉ thay đổi viewport.

### 8.3. Gesture pipeline

```text
MotionEvent -> MapGestureHandler -> ViewportController (pan / pinch)
                                -> inverse Matrix -> HitTestEngine (tap)
                                -> callback UiAction (place ID / route point)
```

GestureDetector xử lý tap/pan; ScaleGestureDetector xử lý pinch. Sau khi drag vượt touch slop hoặc có multi-touch, không phát tap cho cùng chuỗi touch. Hủy animation focus/reset nếu bắt đầu gesture mới. `performClick()` cho tap hợp lệ; xử lý CANCEL và giải phóng gesture state. Tap vùng trống không xóa lựa chọn. Trong Routes, chế độ chọn nguồn/đích sử dụng điểm world/ID hợp lệ thay vì thay đổi selectedIds đăng ký.

## 9. Data Architecture & Routing

### 9.1. Local data

| Tài nguyên | Vị trí | Nội dung |
|---|---|---|
| Event JSON | `assets/data/event.json` | Sự kiện, phân khu, địa điểm, tiện ích, hình học nền |
| Exhibitor JSON | `assets/data/exhibitors.json` | Hồ sơ và tham chiếu ảnh |
| Graph JSON | `assets/data/walkway_graph.json` | Node, edge, trọng số, điểm tiếp cận |
| Images | `assets/images/` hoặc `res/drawable/` | Logo, ảnh, placeholder |

Dữ liệu tải qua AssetJsonDataSource -> DTO (Gson) -> Mapper/Validator -> EventMap -> EventViewModel. Kiểm tra ID duy nhất, tham chiếu tồn tại, số suất hợp lệ, bounds, trọng số hữu hạn không âm, node/edge và điểm tiếp cận hợp lệ; dữ liệu lỗi báo lỗi tải thay vì phát state nửa chừng. Thiếu ảnh dùng placeholder. Dữ liệu sự kiện immutable, trạng thái khách không ghi ngược vào JSON.

### 9.2. Routing engine

- Đồ thị adjacency list, mỗi edge mang chiều đi cho phép và trọng số chiều dài trong world units (không công bố khoảng cách thực hoặc ETA trong P0).
- Điểm nguồn/đích từ địa điểm hoặc điểm lối đi hợp lệ. Nếu nằm giữa cạnh, tạo node tạm và chia cạnh theo vị trí, giữ chiều đi và tổng trọng số; không nối xuyên vật cản. Đồ thị gốc không bị sửa.
- Dijkstra + PriorityQueue, bỏ entry cũ trong queue, lưu predecessor để khôi phục đường. Nguồn trùng đích trả tuyến độ dài 0; không có đường trả lỗi rõ ràng.
- RoutePlanner ghép các chặng ngắn nhất theo thứ tự người dùng chọn, gộp điểm trùng liên tiếp; nếu một chặng lỗi, không công bố tuyến hoàn chỉnh. Không tối ưu hoán vị.
- Filter không làm thay đổi graph; trạng thái khả dụng đăng ký không đồng nghĩa quyền đi qua. Điểm đến phải có lối tiếp cận công cộng hợp lệ. Không có dẫn đường khẩn cấp.

## 10. Lifecycle, Threading & Error Handling

| Phạm vi dữ liệu | Vòng đời |
|---|---|
| EventMap, hồ sơ, graph | Immutable sau tải; repository/ViewModel giữ reference trong phiên |
| VisitorState (kể cả CANCELLED), discovery, route | Activity-scoped ViewModel; giữ qua đổi Fragment và configuration change |
| Viewport, focus, sheet | Snapshot ViewModel; View khôi phục sau layout và đồng bộ kích thước mới |
| Binding, adapter, renderer, animation | Vòng đời View của Fragment; tạo lại khi View tạo lại, giải phóng khi hủy |
| Process death / kết thúc phiên | Không cam kết lưu bền; SYS-10 vẫn P1; khởi tạo dữ liệu mock ở phiên mới |

- Observe LiveData bằng `getViewLifecycleOwner()`; bỏ binding/listener và hủy animation trong `onDestroyView()`. Không giữ Activity/Fragment/View trong ViewModel hoặc repository.
- Không dùng `android:configChanges` để né kiểm thử xoay; hỗ trợ portrait/landscape bằng layout và resource qualifiers, xử lý system insets. Bottom Sheet không che hoàn toàn vùng tương tác; khôi phục mức sheet sau layout.
- ExecutorService riêng cho ViewModel (inject qua factory) thực hiện đọc dữ liệu/route; chuyển kết quả về main thread để commit state. Tác vụ route dùng immutable request và revision; kết quả cũ không ghi đè request mới. Hủy Future khi thay yêu cầu nếu có thể, kiểm tra revision kể cả khi hủy không thành công.
- ViewModel.onCleared hủy tác vụ và shutdown executor do ViewModel sở hữu; callback không commit sau khi scope kết thúc. Không shutdown khi chỉ đổi hướng hoặc hủy View.
- UI update và mọi mutation state chạy main thread, không ghi đồng thời từ worker. Load error, empty search, invalid registration và route error có phản hồi riêng; không crash hoặc giữ tuyến cũ như kết quả mới.

## 11. Project & Package Structure

Package/applicationId cơ sở: `com.latticespace.app`; cấu hình tại T09. Tên lớp dưới đây là thiết kế trách nhiệm; không tạo class/module rỗng cho P1.

```text
Lattice-Space/
├── app/
│   ├── build.gradle
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/latticespace/app/
│       │   │   ├── LatticeSpaceApplication.java
│       │   │   ├── di/
│       │   │   │   └── AppContainer.java
│       │   │   ├── application/
│       │   │   │   ├── EventViewModel.java
│       │   │   │   ├── EventViewModelFactory.java
│       │   │   │   ├── action/UiAction.java
│       │   │   │   └── state/
│       │   │   │       ├── EventUiState.java
│       │   │   │       ├── VisitorState.java
│       │   │   │       ├── DiscoveryState.java
│       │   │   │       ├── MapViewportState.java
│       │   │   │       ├── BottomSheetState.java
│       │   │   │       └── RouteState.java
│       │   │   ├── domain/
│       │   │   │   ├── model/
│       │   │   │   ├── repository/EventRepository.java
│       │   │   │   ├── registration/
│       │   │   │   │   ├── RegistrationService.java
│       │   │   │   │   └── AvailabilityResolver.java
│       │   │   │   ├── discovery/DiscoveryEngine.java
│       │   │   │   ├── spatial/HitTestEngine.java
│       │   │   │   └── routing/
│       │   │   │       ├── DijkstraRouter.java
│       │   │   │       └── RoutePlanner.java
│       │   │   ├── data/
│       │   │   │   ├── local/AssetJsonDataSource.java
│       │   │   │   ├── dto/
│       │   │   │   ├── mapper/EventDataMapper.java
│       │   │   │   ├── validation/EventDataValidator.java
│       │   │   │   └── repository/MockEventRepository.java
│       │   │   └── ui/
│       │   │       ├── MainActivity.java
│       │   │       ├── explore/ExploreFragment.java
│       │   │       ├── routes/RoutesFragment.java
│       │   │       ├── myspace/MySpaceFragment.java
│       │   │       ├── map/
│       │   │       │   ├── SpatialMapView.java
│       │   │       │   ├── MapRenderState.java
│       │   │       │   ├── MapRenderer.java
│       │   │       │   ├── ViewportController.java
│       │   │       │   └── MapGestureHandler.java
│       │   │       ├── component/BottomSheetController.java
│       │   │       └── adapter/
│       │   │           ├── PlaceAdapter.java
│       │   │           ├── SelectionAdapter.java
│       │   │           └── RouteStopAdapter.java
│       │   ├── res/
│       │   │   ├── layout/
│       │   │   │   ├── activity_main.xml
│       │   │   │   ├── fragment_explore.xml
│       │   │   │   ├── fragment_routes.xml
│       │   │   │   ├── fragment_my_space.xml
│       │   │   │   ├── bottom_sheet_details.xml
│       │   │   │   └── item_place.xml
│       │   │   ├── layout-land/ (khi cần)
│       │   │   ├── navigation/nav_graph.xml
│       │   │   ├── menu/bottom_navigation.xml
│       │   │   ├── drawable/
│       │   │   └── values/ (strings, colors, dimens, themes)
│       │   └── assets/
│       │       ├── data/
│       │       │   ├── event.json
│       │       │   ├── exhibitors.json
│       │       │   └── walkway_graph.json
│       │       └── images/
│       ├── test/java/com/latticespace/app/
│       │   ├── domain/
│       │   ├── application/
│       │   └── data/
│       └── androidTest/java/com/latticespace/app/ui/
├── gradle/libs.versions.toml
├── build.gradle
├── settings.gradle
├── docs/
│   ├── planning/
│   │   ├── 01-topic-selection.md
│   │   ├── 02-requirements.md
│   │   ├── 03-product-scope.md
│   │   └── 04-technology-stack.md
│   ├── architecture/05-architecture.md
│   └── ai-agent-log.md
└── README.md
```

## 12. Traceability & Verification

| Phạm vi P0 | Thành phần chịu trách nhiệm | Kiểm chứng |
|---|---|---|
| MAP-01–09, MAP-11 | SpatialMapView, MapRenderer, ViewportController, HitTestEngine, EventMap | Một Canvas, 200 đối tượng nghiệp vụ + tiện ích trong giới hạn 250; pan/zoom đúng tâm và giới hạn, hit-test sau transform; legend/reset |
| SRC-01–07 | DiscoveryEngine, DiscoveryState, ExploreFragment | Tên/mã, AND/OR, count, empty result, giữ state |
| PLC-01–07 | BottomSheetController, PlaceAdapter, ExhibitorProfile | Tóm tắt/chi tiết, scroll, ảnh placeholder, vùng map tương tác |
| REG-01–08, REG-10, REG-12 | VisitorState, EventViewModel, RegistrationService, AvailabilityResolver | Chọn/bỏ chọn, đồng bộ, NONE/REGISTERED/CANCELLED, hoàn suất đúng một lần, đăng ký lại |
| NAV-01–05, NAV-07 | ViewportController, RoutePlanner, DijkstraRouter, RouteState | Focus, nguồn thủ công, đường ngắn nhất, nhiều chặng, không xuyên vật cản, lỗi đồ thị, request cũ |
| MY-01–02 | MySpaceFragment, VisitorState, PlaceAdapter | Yêu thích độc lập, chỉ đăng ký hiệu lực, cập nhật hai chiều |
| SYS-01–07 | Toàn bộ layers, ViewModel, repository, renderer | Phân lớp, nguồn state duy nhất, tọa độ, cache/redraw, xoay ngang/dọc, dữ liệu offline |

| Test | Công cụ | Kịch bản |
|---|---|---|
| Domain unit | JUnit 4 | Đăng ký/hủy/đăng ký lại, hết suất/đóng, filter, hit-test world, graph ngắn nhất, nguồn trùng đích, disconnected, nhiều điểm |
| ViewModel | JUnit 4 + InstantTaskExecutorRule, fake repository/executor | State nhất quán; snapshot không sửa được; stale route result; đăng ký không replay |
| Data | JUnit 4 / instrumentation khi đọc assets | JSON parse, ID/tham chiếu lỗi, trọng số, giới hạn số suất, thiếu ảnh |
| UI | Espresso + instrumentation | Canvas touch, sheet, navigation, My Space, rotate, reset, filter; test tọa độ bằng sự kiện touch/kiểm tra state vì đối tượng Canvas không phải View riêng |
| Rendering | Instrumentation, Emulator, Profiler, System Trace | Matrix inverse, centroid, giới hạn, orientation, 200+ đối tượng, độ mượt và cấp phát trong onDraw |

Các kịch bản là kế hoạch xác minh, chưa phải kết quả test. Yêu cầu nộp bài DEL-01–09 giữ nguyên theo T03.

## 13. Acceptance Criteria & Handoff

- [ ] Sơ đồ kiến trúc, hướng phụ thuộc và trách nhiệm lớp được rà soát.
- [ ] Luồng action -> ViewModel -> domain -> state -> UI được xác định, không có nguồn ghi trùng.
- [ ] Thiết kế trạng thái CANCELLED, yêu thích, lựa chọn, filter, route và viewport phù hợp T03.
- [ ] Có chiến lược giữ state khi xoay/chuyển màn hình và giải phóng View.
- [ ] Cấu trúc package, resources, data và test phù hợp Java/XML ở T04.
- [ ] Phủ đủ 49 đầu mục P0 và không tự nâng SYS-10 hoặc chức năng P1.
- [ ] Người dùng nghiệm thu, cập nhật AI Agent Log, commit/push và merge theo quy trình đã duyệt.

T08 sử dụng hợp đồng domain model, repository và dữ liệu; T09 sử dụng cấu trúc package, module, DI và điều hướng để khởi tạo dự án. Thiết kế UI chi tiết, schema dữ liệu và thông số spatial được chốt tại các task tương ứng. Không tự bắt đầu task tiếp theo.

## 14. References

- `docs/planning/02-requirements.md`
- `docs/planning/03-product-scope.md` (v2.1.0)
- `docs/planning/04-technology-stack.md`
- `De_thi_giua_ky_CNTN2024.pdf`
- [T05 – Application Architecture](https://trello.com/c/jkQxw63S/5-t05-application-architecture)
