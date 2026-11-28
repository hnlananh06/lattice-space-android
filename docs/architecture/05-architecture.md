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
| UI Organization | Feature-based: Explore, Personal Space, My Places, Event Information, About |
| State Management | Activity-scoped ViewModel + LiveData; Single Source of Truth |
| Navigation | Single Activity + Fragment + Navigation Component |
| Platform & UI | Native Android, Java, XML Layout, Material Components for Android |
| Spatial Rendering | Một `SpatialMapView` + Android Canvas và một Explore viewport; route trong contextual sheet |
| Data & Background Tasks | Local JSON, AssetManager, Gson, Mock Repository, ExecutorService |

Phạm vi kiến trúc: 49 P0 (33 Core, 16 Extension); 53 P1 nằm ngoài phiên bản hiện tại. Guest-first, không đăng nhập, không backend, không GPS. Explore sở hữu một Canvas để vẽ toàn bộ 226 Place; không có màn hình/viewport tuyến riêng. Đồng bộ T09.02 theo T03/T04/T06/T07/T08 đã khóa, không khởi tạo Android Project trong tài liệu này.

### 2.1. Sơ đồ các thành phần và giao tiếp lúc chạy

```mermaid
flowchart TD
    A[MainActivity / NavHostFragment] --> E[ExploreFragment]
    A --> P[PersonalSpaceFragment]
    A --> M[MyPlacesFragment]
    A --> I[EventInformationFragment]
    A --> B[AboutFragment]
    E --> C[SpatialMapView / MapRenderer / one viewport]
    E --> S[Single Context-aware Bottom Sheet]
    S --> RP[Route Planner / Route Overview]
    E -->|dispatch| V[EventViewModel]
    P -->|dispatch| V
    M -->|dispatch| V
    I -->|observe| V
    V -->|LiveData EventUiState| E
    V -->|LiveData EventUiState| P
    V -->|LiveData EventUiState| M
    V --> D[Domain services]
    V -->|EventRepository interface| Q[MockEventRepository]
    Q --> J[Five validated local JSON files]
    X[AppContainer / EventViewModelFactory] -. inject .-> V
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
    Start[Open app] --> E[ExploreFragment]
    E <--> P[PersonalSpaceFragment]
    P <--> M[MyPlacesFragment]
    P <--> I[EventInformationFragment]
    P <--> B[AboutFragment]
    M -->|Locate / Directions| E
    P -->|View / Edit active route| E
    E --> S[Context-aware Bottom Sheet]
    S --> RP[Route Planner / Route Overview]
```

| Destination | Trách nhiệm | Thành phần chính |
|---|---|---|
| ExploreFragment | Màn hình mặc định: Canvas, Search/Quick Zone Selector, Filter, Legend/STATUS-ZONE, Reset, Focus/Selection, đăng ký/favorite, route | SpatialMapView, một BottomSheetBehavior, RecyclerView, Material Components |
| PersonalSpaceFragment | Guest Dashboard, thống kê và inline Active Route summary; truy cập My Places/Event Information/About | Derived state và Material Views |
| MyPlacesFragment | Ba tab Yêu thích/Đã đăng ký/Đã chọn; locate/chỉ đường về Explore | RecyclerView, empty state, cùng VisitorState |
| EventInformationFragment | Metadata sự kiện mock và thống kê dataset | Nội dung cuộn |
| AboutFragment | Logo/tagline/giới thiệu mô phỏng | Nội dung cuộn |

MainActivity chứa NavHostFragment; Explore là start destination, không BottomNavigationView hoặc RoutesFragment. Route Planner/Overview là context của sheet trong Explore, không phải destination riêng. Một Explore viewport và một EventViewModel scope Activity qua ViewModelProvider. Locate gửi ID/ViewportCommand, chuyển về Explore và tiêu thụ khi View đã layout; không tự Selection hoặc đổi filter. Không tạo Login/Agenda/Admin/destination P1.


## 5. Domain Models & Class Responsibilities

### 5.1. Domain models

| Class / Enum | Nội dung chính thức theo T08 |
|---|---|
| EventData | Aggregate metadata, Event, FloorPlan, exhibitorsById, NavigationGraph; immutable |
| Event / DatasetMetadata | Metadata mock, version/revision, manifest/hashes |
| FloorPlan | CoordinateSystem, boundary, zones/regions, places, walkways, obstacles/walls, walkableArea |
| Place | id/code/displayName/shortName, type/subtype/zoneId, geometry/anchors, capabilities, details, registrationConfig?, accessPointIds, boothClass? |
| PlaceType | BOOTH, CONFERENCE, MEETING, DEMONSTRATION, FACILITY |
| PlaceSubtype | EXHIBITION_BOOTH; CONFERENCE_HALL/FORUM; MEETING_ROOM/B2B_MEETING_AREA; LIVE_LAB/DEMO_AREA; ENTRANCE/EXIT/INFORMATION_DESK/REGISTRATION_DESK/RESTROOM/LOUNGE/DINING_AREA |
| PlaceDetails / PlaceCapabilities | Chi tiết và capability searchable/selectable/favoritable/registrable/navigable; composition, không subtype class Booth/Hall |
| Zone / ZoneRegion | Zone(id,code,displayName,overviewColor); region Polygon outerRing/holes, không bỏ lỗ hoặc nối vùng rời |
| RegistrationConfig | registrationOpen, totalCapacity, initialAvailableSlots, unavailableReason; null khi non-registrable |
| RegistrationStatus / AvailabilityStatus | NONE/REGISTERED/CANCELLED và AVAILABLE/UNAVAILABLE/NOT_APPLICABLE độc lập |
| ExhibitorProfile / OpeningHours | Hồ sơ mock, local asset nullable, giờ optional theo schema |
| WorldPoint / BoundingBox / Geometry | double hữu hạn; Rectangle/Polygon/Point cho Place, Polyline cho edge/connector/wall; bbox dẫn xuất |
| GraphNode / GraphEdge / AccessPoint / NavigationGraph | 222 node, 253 edge dương, 230 access point; adjacency dẫn xuất hai hướng, connector >=0 theo T08 |
| RouteDraft / RouteRequest | originId và orderedStopIds; request thêm requestRevision/datasetRevision |
| RouteLeg / RouteResult | Access/edge IDs, polyline/distance liên tục; result giữ request, chosenAccessIds, legs, totalDistance, estimated=true |
| FilterCriteria / DiscoveryResult | zoneIds/types/statuses; matchedIds/rankedIds dẫn xuất, không lưu filtered flag trên Place |

Composition-based Domain Modeling + Immutable Data + Centralized State Management. ID String ổn định theo T07; không đổi hình học hoặc ID để khớp schema. Model private final/defensive copy/read-only collection; không serialize enum ordinal hoặc dùng Gson reflection trực tiếp vào immutable domain. Field/enum/nullable/constraint chi tiết tại Data Dictionary và schema T08 đã khóa.


### 5.2. Domain services

| Class / Interface | Trách nhiệm |
|---|---|
| `EventRepository` | Hợp đồng tải dữ liệu sự kiện đã được kiểm tra |
| `RegistrationService` | Kiểm tra tính khả dụng, đăng ký/hủy/đăng ký lại từng ID; trả kết quả nghiệp vụ |
| `AvailabilityResolver` | Suy ra số suất và khả dụng từ dữ liệu ban đầu + trạng thái đăng ký |
| `DiscoveryEngine` | Tìm code/displayName/shortName không dấu, ranking ổn định, AND/OR, trả matchedIds/rankedIds/count |
| `HitTestEngine` | Kiểm tra điểm world thuộc vùng đối tượng theo quy tắc biên nhất quán |
| `DijkstraSolver` | Dijkstra thuần Java với PriorityQueue, bỏ stale entry, predecessor edge, tie-break ID trên graph trọng số dương |
| `RoutingEngine` | Điều phối validate request, DijkstraSolver, AccessPointOptimizer và RouteAssembler; không đổi thứ tự stop |
| `AccessPointOptimizer` | Layered Dynamic Programming tối ưu chuỗi access theo thứ tự origin/stop đã chọn, cache Dijkstra mỗi source trong request |
| `RouteAssembler` | Đảo polyline theo hướng duyệt, ghép connector/edge, giữ revisit/stop anchor; xác minh distance và không publish partial route |

Các service không sở hữu bản sao trạng thái khách và không cập nhật View. ViewModel điều phối kết quả và phát snapshot mới.

### 5.3. Application, data & UI classes

| Class | Trách nhiệm |
|---|---|
| `EventViewModel` | Nguồn ghi duy nhất của state khách, xử lý action, điều phối repository/services, phát LiveData |
| `EventViewModelFactory` | Cung cấp dependencies cho ViewModel |
| `EventUiState` | Snapshot bất biến của trạng thái sự kiện và tương tác |
| `UiAction` | Hợp đồng hành động có kiểu rõ ràng; Java class/enum và payload tương ứng |
| `MockEventRepository` | Đọc và kiểm tra JSON cục bộ, cung cấp EventData immutable đã kiểm chứng đầy đủ 5 JSON |
| `AssetJsonDataSource` | Mở stream assets, đọc JSON, đóng stream và trả DTO |
| `EventDataMapper`, `EventDataValidator` | Ánh xạ DTO, kiểm tra ID, tham chiếu, số suất, geometry và graph |
| `AppContainer` | Cung cấp repository và domain services, factory; quản lý dependency scope |
| `MainActivity` | Navigation, system insets, ViewModel scope |
| `ExploreFragment`, `PersonalSpaceFragment`, `MyPlacesFragment`, `EventInformationFragment`, `AboutFragment` | Observe state bằng viewLifecycleOwner, bind UI, gửi action |
| `SpatialMapView` | Custom View: gesture, draw, viewport adapter, báo ID/action; không sở hữu nghiệp vụ |
| `MapRenderer` | Vẽ nền, đối tượng, nhãn, trạng thái, tuyến và marker; cache tài nguyên đồ họa |
| `ViewportController` | Matrix/inverse, pan/zoom clamp, focus/reset animation, chuyển kích thước |
| `MapGestureHandler` | Phối hợp GestureDetector và ScaleGestureDetector; phân biệt tap/pan/pinch |
| `BottomSheetController` | Đồng bộ BottomSheetBehavior và nội dung sheet với state |
| `PlaceAdapter`, `SelectionAdapter`, `RouteStopAdapter` | RecyclerView, bind dữ liệu, phát callback theo ID; không giữ state nghiệp vụ |

## 6. State Management

### 6.1. State ownership

`EventViewModel` giữ `private MutableLiveData<EventUiState>`; expose `LiveData<EventUiState>` chỉ đọc. Mọi cập nhật nghiệp vụ đi qua `dispatch(UiAction)` trên main thread. Snapshot mới chứa các collection không thể sửa từ bên ngoài; tái sử dụng dữ liệu sự kiện/hình học immutable thay vì sao chép toàn bộ 226 Place mỗi lần gesture.

| State | Nội dung chính | Nguồn ghi |
|---|---|---|
| EventUiState | loadStatus, eventData?, visitor/discovery/viewport/presentation/sheet/route, pendingConfirmation?, feedback?, revision | EventViewModel |
| VisitorState | selectedIds/favoriteIds ordered unique Set, registrationStatusById; NONE implicit | EventViewModel qua domain services |
| DiscoveryState | queryText/appliedQuery, appliedFilters/draftFilters; kết quả dẫn xuất | EventViewModel |
| MapViewportState | relativeZoom [0.8,8], worldCenter; chỉ một Explore viewport | EventViewModel nhận commit |
| MapPresentationState | displayMode STATUS/ZONE, pureMap; mặc định STATUS/false | EventViewModel |
| BottomSheetState | context, height, tab, focusedPlaceId?, previousContext?; một sheet | EventViewModel |
| RouteState | draft: RouteDraft, activeRoute: RouteResult?, status/error?, requestRevision | EventViewModel điều phối RoutingEngine |
| MapRenderState | Read-only projection từ dataset/visitor/discovery/presentation/route/focus và transient viewport/LOD | Projection/renderer; không nguồn business state riêng |


Focus không đồng nghĩa Selection; trạng thái yêu thích độc lập. `registeredIds`, số suất còn lại, khả dụng, trạng thái màu, danh sách Personal Space, kết quả tìm/lọc là dữ liệu suy ra từ snapshot, không phải các nguồn ghi độc lập. Có thể memoize theo dependency thay đổi, không chạy lại bộ lọc/đồ thị cho mỗi khung pan.

Viewport tạm thời trong một gesture/animation thuộc `ViewportController`; commit snapshot vào ViewModel khi kết thúc gesture/animation, khi rời màn hình hoặc lưu cấu hình. Không để snapshot cũ ghi đè animation đang chạy. Khi focus/reset mới, thao tác cũ bị hủy và trạng thái cuối được đồng bộ. Nếu View bị tái tạo trong khi gesture, lưu viewport gần nhất hợp lệ và khôi phục trước khi nhận thao tác mới.

### 6.2. Registration invariants

- Mặc định ID chưa có trong map trạng thái đăng ký là NONE. Giữ CANCELLED trong map suốt phiên.
- Chỉ đối tượng nghiệp vụ có RegistrationConfig mới đăng ký được; tiện ích NOT_APPLICABLE.
- `remainingSlots = initialAvailableSlots - (status == REGISTERED ? 1 : 0)`.
- Kiểm tra mở/đóng, số suất, trạng thái và ID ngay lúc xác nhận. Một lượt đăng ký/hủy tương ứng một ID.
- REGISTERED không nằm trong selectedIds; khi đăng ký thành công cập nhật status và bỏ ID đó khỏi lựa chọn trong một snapshot nguyên tử. Khi hủy không tự chọn lại; yêu thích không đổi.
- REGISTERED là tập duy nhất hiển thị ở My Places – Đã đăng ký; CANCELLED hiện nhãn trong Bottom Sheet. Không lưu lịch sử nhiều lần.

```mermaid
stateDiagram-v2
    [*] --> NONE
    NONE --> REGISTERED: Confirm valid registration
    REGISTERED --> CANCELLED: Confirm cancellation
    CANCELLED --> REGISTERED: Confirm valid re-registration
```

Mỗi chuyển trạng thái hợp lệ phát một snapshot nhất quán. Đăng ký trùng, hủy lặp, đóng/hết suất và dismiss hộp thoại không thay đổi trạng thái/số suất. Availability của địa điểm được tính độc lập với trạng thái đăng ký cá nhân.

### 6.3. Map render state

Ưu tiên trạng thái chính: REGISTERED > UNAVAILABLE > SELECTED > AVAILABLE. CANCELLED không có màu nền riêng; hiển thị theo khả dụng/lựa chọn. Tiện ích giữ NOT_APPLICABLE; nếu selectable được Add thì dùng selected overlay, không tạo RegistrationConfig/số suất. Favorite, focus, dim do filter, tuyến và marker là lớp hiển thị bổ sung.

`MapRenderState` (UI projection) gồm reference EventData/FloorPlan, matched IDs, semantic state, favorite/focus, tuyến/điểm dừng, mode/LOD và zone data. STATUS LOD0 dùng overviewColor, LOD1–3 neutral #E8E2D6 alpha35%, viền dashed #94A3B8 1dp; ZONE fill theo zone và semantic border/icon; dim ngoài kết quả28%, Active Route không dim. Renderer nhận snapshot chỉ đọc, không sửa domain model. Bottom Sheet, Personal Space, filter count và Canvas cùng nhận state mới từ ViewModel.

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
| Tap / ClearFocus | Inverse transform → HitTestEngine → ID → TapPlace/ClearFocus chỉ đổi BottomSheetState.focusedPlaceId; không Selection. |
| Add / Remove / Clear / Undo | AddSelection kiểm tra capability/applied query/filter, chưa selected/REGISTERED, registrable AVAILABLE; facility selectable được Add. Remove luôn được; Undo kiểm tra ID/guard/revision và thao tác sau clear. |
| Tìm/lọc | queryText hiển thị ngay, appliedQuery debounce 200ms với revision guard; draft/applied độc lập, Apply mới commit. Quick Zone Selector dùng cùng appliedFilters.zoneIds; OR trong nhóm, AND giữa nhóm/query, giữ visitor/route. |
| Map display mode | SetMapDisplayMode chỉ đổi MapPresentationState và render projection; không query/filter/visitor/route; Pure Map ẩn selector và controls, tap place thoát Pure Map mở preview. |
| Đăng ký | ConfirmRegistration(id) -> kiểm tra -> REGISTERED + bỏ chọn -> cập nhật số suất, Canvas, sheet, kết quả lọc và Personal Space. |
| Hủy | ConfirmCancellation(id) -> CANCELLED nếu REGISTERED -> hoàn suất suy ra -> cập nhật UI, giữ favorite. |
| Yêu thích | ToggleFavorite(id) -> thay đổi tập ID; không thay đổi đăng ký, lựa chọn. |
| Focus / Reset | Locate(id) hoặc ResetViewport -> yêu cầu animation của View -> commit viewport; không xóa filter/route/visitor state. |
| Dẫn đường | Sửa draft tăng requestRevision, cancel Future nếu được; giữ active cũ. Executor tính, main kiểm tra requestRevision + datasetRevision; chỉ SUCCESS thay active nguyên tử/fit, lỗi giữ active và draft sửa được. |
| Kết thúc tuyến | Xác nhận → tăng revision vô hiệu callback → clear active; giữ Selection/Favorite/Registration. Draft và active có vòng đời độc lập theo T08. |

Thông báo và điều hướng một lần được biểu diễn bằng yêu cầu có ID và xác nhận tiêu thụ sau khi xử lý; không phát lại thao tác đăng ký khi observer được gắn lại. Hộp thoại chỉ gửi action sau khi người dùng xác nhận, không sửa state từ listener của adapter.

## 8. Spatial Rendering & Gesture Architecture

### 8.1. Render pipeline

Một `SpatialMapView.onDraw(Canvas)` vẽ theo thứ tự: nền/tường/lối đi → phân khu → đối tượng và trạng thái → nhãn/ký hiệu → tuyến/marker và focus. Dùng `canvas.save()`, transform và `restore()`; route không tạo lớp View riêng và không tham gia hit-testing. Các công cụ XML (legend, search, bottom sheet, navigation) nằm ngoài bề mặt vẽ, không thay thế đối tượng bản đồ.

- Renderer cache Paint, Path, RectF, text metrics, geometry và bitmap cần thiết ngoài vòng `onDraw()`; cập nhật cache khi dữ liệu/style đổi.
- Vẽ lại khi snapshot hiển thị, kích thước, viewport hoặc animation đổi. Không gọi invalidate liên tục trong onDraw. Dùng postInvalidateOnAnimation cho gesture/animation.
- Không đọc JSON, decode ảnh, chạy Dijkstra hay cấp phát đồ họa nặng trong onDraw; không tạo 226 View/Button.
- Culling theo bounds viewport khi cần; hit-test theo geometry hợp lệ, exact hit trước tolerance. Địa điểm ngoài kết quả vẫn có thể Focus với notice/outline, không Add mới và không chọn xuyên sang Place khác.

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
                                -> callback UiAction (Place ID)
```

GestureDetector xử lý tap/pan; ScaleGestureDetector xử lý pinch. Sau khi drag vượt touch slop hoặc có multi-touch, không phát tap cho cùng chuỗi touch. Hủy animation focus/reset nếu bắt đầu gesture mới. `performClick()` cho tap hợp lệ; xử lý CANCEL và giải phóng gesture state. Tap vùng trống không xóa lựa chọn. Tap chỉ focus, không Add/Remove. Route Planner trong Explore nhận Entrance/Place ID hợp lệ có navigable/access, không chọn điểm world tự do hoặc tạo node tạm.

## 9. Data Architecture & Routing

### 9.1. Local data

Năm runtime asset tại T10 (chưa có trong app ở T09.02):

```text
app/src/main/assets/data/
├── event.json
├── floor-plan.json
├── place-details.json
├── navigation-graph.json
└── dataset-manifest.json
```

| File | Nội dung |
|---|---|
| event.json | Event metadata mock, version/dataset/revision |
| floor-plan.json | FloorPlan, Place, zone/region, geometry/anchors/capabilities, walkways/obstacles/walls |
| place-details.json | Join mỗi placeId đúng một details, exhibitor profiles, RegistrationConfig khi registrable |
| navigation-graph.json | floorId, node/edge/access/connector |
| dataset-manifest.json | Supported version/revision, status RUNTIME_MOCK, counts, baseline/source và payload hashes |

AssetJsonDataSource → Gson DTO → EventDataValidator → EventDataMapper → EventRepository → EventData immutable → EventViewModel. T08 fixtures có status DESIGN_FIXTURE, không tự đưa vào runtime hoặc chấp nhận như RUNTIME_MOCK. Schema Draft2020-12 với local $defs; Java validator kiểm tra UTF-8/duplicate keys/nonfinite/unknown fields/version/hash/ID/joins/capacity/geometry/graph trước publish; dữ liệu lỗi có mã và không partial load. Không thêm thư viện JSON Schema bắt buộc vào Android. Ảnh nullable dùng placeholder, không decode/read file trong onDraw. Không ghi session state vào JSON.

### 9.2. Routing engine

- Origin thủ công là Entrance hoặc Place hợp lệ có navigable/access; stops là Place ID duy nhất toàn request, từ chối Origin trùng Destination. Không GPS, node tạm trên cạnh hoặc snap xuyên vật cản.
- NavigationGraph immutable từ T07/T08: 222 node, 253 edge dương/hai chiều và 230 access; adjacency dẫn xuất. Connector >=0, zero chỉ ngoại lệ marker entrance/exit theo T08; không thêm graph edge 0.
- RoutingEngine validate rồi gọi DijkstraSolver với PriorityQueue, bỏ stale entry và lưu predecessor edge; NO_PATH khi không thể đến. Trọng số là chiều dài Euclid trong world mô phỏng.
- Với cửa a/b, D(a,b)=connector(a)+dGraph(node(a),node(b))+connector(b). AccessPointOptimizer dùng Layered DP: DP[0,a]=0 và DP[i,a]=min_b(DP[i-1,b]+D(b,a)), truy vết chuỗi access tốt nhất cho thứ tự cố định; cache theo source node trong request. Điểm trung gian đến/rời cùng cửa, không teleport hoặc TSP.
- RouteAssembler ghép edge đúng hướng và connector, bỏ điểm liên tiếp trùng nhưng giữ revisit/stop anchor; verify tổng distance bằng các leg và tuyến liên tục. Chặng 0 chỉ khi Place ID khác có access/connector trùng theo T08. Chặng lỗi không publish tuyến thiếu.
- Draft/Active độc lập; requestRevision/datasetRevision chặn callback cũ, error giữ active cũ, success thay nguyên tử và fit. End route có xác nhận. Query/filter/registration/gesture không sửa graph hoặc tự tính lại tuyến.
- Hiển thị “Khoảng cách ước tính theo mặt bằng mô phỏng”, không ETA/đo đạc thật/khẩn cấp. Targets chưa benchmark: ≤100ms single, ≤300ms 10 stops; ExecutorService ngoài UI thread.


## 10. Lifecycle, Threading & Error Handling

| Phạm vi dữ liệu | Vòng đời |
|---|---|
| EventData, hồ sơ, graph | Immutable sau tải; repository/ViewModel giữ reference trong phiên |
| VisitorState (kể cả CANCELLED), discovery, route | Activity-scoped ViewModel; giữ qua đổi Fragment và configuration change |
| Viewport, presentation, focus, sheet | Snapshot ViewModel; View khôi phục sau layout; pixel transform/LOD transient không là nguồn business state |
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
app/src/main/
├── java/com/latticespace/app/
│   ├── LatticeSpaceApplication.java
│   ├── application/
│   │   ├── viewmodel/{EventViewModel,EventViewModelFactory}.java
│   │   ├── action/UiAction.java
│   │   ├── state/{EventUiState,VisitorState,DiscoveryState,MapViewportState,MapPresentationState,BottomSheetState,RouteState}.java
│   │   └── projection/
│   ├── data/
│   │   ├── dto/
│   │   ├── source/AssetJsonDataSource.java
│   │   ├── mapper/EventDataMapper.java
│   │   ├── validator/EventDataValidator.java
│   │   └── repository/MockEventRepository.java
│   ├── domain/
│   │   ├── model/{event,spatial,geometry,place,exhibitor,registration,navigation}/
│   │   ├── repository/EventRepository.java
│   │   └── service/{RegistrationService,AvailabilityResolver,DiscoveryEngine,HitTestEngine,RoutingEngine,DijkstraSolver,AccessPointOptimizer,RouteAssembler}.java
│   ├── di/AppContainer.java
│   └── ui/
│       ├── MainActivity.java
│       ├── explore/ExploreFragment.java
│       ├── personal/PersonalSpaceFragment.java
│       ├── myplaces/MyPlacesFragment.java
│       ├── event/EventInformationFragment.java
│       ├── about/AboutFragment.java
│       ├── map/{SpatialMapView,MapRenderState,MapRenderer,ViewportController,MapGestureHandler}.java
│       ├── sheet/BottomSheetController.java
│       └── adapter/{PlaceAdapter,SelectionAdapter,RouteStopAdapter}.java
├── res/
│   ├── layout/{activity_main,fragment_explore,fragment_personal_space,fragment_my_places,fragment_event_information,fragment_about}.xml
│   ├── layout-land/ (khi cần, cùng ID)
│   ├── navigation/nav_graph.xml
│   ├── drawable/
│   └── values/{strings,colors,dimens,themes}.xml
├── assets/
│   ├── data/{event,floor-plan,place-details,navigation-graph,dataset-manifest}.json
│   └── images/
└── AndroidManifest.xml
```

Cây là hợp đồng package/resource mục tiêu, cú pháp `{...}` là nhóm tệp minh họa; chưa tạo các thư mục/lớp Android. Root target dùng `build.gradle`, `settings.gradle`, `gradle/libs.versions.toml` và `app/build.gradle` theo T04; test tương ứng tại `app/src/test/java/com/latticespace/app/` và `app/src/androidTest/java/com/latticespace/app/`. Repository tài liệu hiện tại gồm docs/planning, docs/architecture, docs/design, docs/development và tools theo T09.01.


## 12. Traceability & Verification

| Phạm vi P0 | Thành phần chịu trách nhiệm | Kiểm chứng |
|---|---|---|
| MAP-01–09, MAP-11 | SpatialMapView, MapRenderer, ViewportController, HitTestEngine, EventData | Một Canvas, 226 Place/8 zone/18 region; STATUS/ZONE, selector và LOD; pan/zoom đúng tâm và giới hạn, hit-test sau transform; legend/reset |
| SRC-01–07 | DiscoveryEngine, DiscoveryState, ExploreFragment | code/displayName/shortName không dấu, debounce200ms, AND/OR, applied/draft + quick selector, count/empty, giữ state |
| PLC-01–07 | BottomSheetController, PlaceAdapter, ExhibitorProfile | Tóm tắt/chi tiết, scroll, ảnh placeholder, vùng map tương tác |
| REG-01–08, REG-10, REG-12 | VisitorState, EventViewModel, RegistrationService, AvailabilityResolver | Chọn/bỏ chọn, đồng bộ, NONE/REGISTERED/CANCELLED, hoàn suất đúng một lần, đăng ký lại |
| NAV-01–05, NAV-07 | ViewportController, RoutingEngine, DijkstraSolver, AccessPointOptimizer, RouteAssembler, RouteState | Focus, nguồn thủ công, đường ngắn nhất, nhiều chặng, không xuyên vật cản, lỗi đồ thị, request cũ |
| MY-01–02 | PersonalSpaceFragment, MyPlacesFragment, VisitorState, PlaceAdapter | Yêu thích độc lập, chỉ đăng ký hiệu lực, cập nhật hai chiều |
| SYS-01–07 | Toàn bộ layers, ViewModel, repository, renderer | Phân lớp, nguồn state duy nhất, tọa độ, cache/redraw, xoay ngang/dọc, dữ liệu offline |

| Test | Công cụ | Kịch bản |
|---|---|---|
| Domain unit | JUnit 4 | Đăng ký/hủy/đăng ký lại, hết suất/đóng, filter, hit-test world, graph ngắn nhất, nguồn trùng đích, disconnected, nhiều điểm |
| ViewModel | JUnit 4 + InstantTaskExecutorRule, fake repository/executor | State nhất quán; snapshot không sửa được; stale route result; đăng ký không replay |
| Data | JUnit 4 / instrumentation khi đọc assets | JSON parse, ID/tham chiếu lỗi, trọng số, giới hạn số suất, thiếu ảnh |
| UI | Espresso + instrumentation | Canvas touch, sheet, navigation, Personal Space, rotate, reset, filter; test tọa độ bằng sự kiện touch/kiểm tra state vì đối tượng Canvas không phải View riêng |
| Rendering | Instrumentation, Emulator, Profiler, System Trace | Matrix inverse, centroid, giới hạn, orientation, 226–250 đối tượng, độ mượt và cấp phát trong onDraw |

Các kịch bản là kế hoạch xác minh, chưa phải kết quả test. Yêu cầu nộp bài DEL-01–09 giữ nguyên theo T03.

## 13. Acceptance Criteria & Handoff

- [ ] Sơ đồ kiến trúc, hướng phụ thuộc và trách nhiệm lớp được rà soát.
- [ ] Luồng action -> ViewModel -> domain -> state -> UI được xác định, không có nguồn ghi trùng.
- [ ] Thiết kế trạng thái CANCELLED, yêu thích, lựa chọn, filter, route và viewport phù hợp T03.
- [ ] Có chiến lược giữ state khi xoay/chuyển màn hình và giải phóng View.
- [ ] Cấu trúc package, resources, data và test phù hợp Java/XML ở T04.
- [ ] Phủ đủ 49 đầu mục P0 và không tự nâng SYS-10 hoặc chức năng P1.
- [ ] Người dùng nghiệm thu; cập nhật AI Agent Log; chỉ commit/push trên main khi được chỉ dẫn, không yêu cầu PR/merge cho commit trực tiếp.

T05 hiện đồng bộ theo hợp đồng T08 đã khóa về domain/repository/state/schema, T07 về spatial/graph và T06 về UI. T09 khởi tạo dự án theo cấu trúc này khi được giao; T10 xây dataset nghiệp vụ/model/repository, T11 triển khai state. Không tự bắt đầu task tiếp theo.

## 14. References

- `docs/planning/02-requirements.md`
- `docs/planning/03-product-scope.md` (v2.1.0)
- `docs/planning/04-technology-stack.md`
- `De_thi_giua_ky_CNTN2024.pdf`
- [T05 – Application Architecture](https://trello.com/c/jkQxw63S/5-t05-application-architecture)

- [T06 UI/UX](../design/design-specification.md), [T07 Map Design](07-map-design.md), [T08 Data & State](08-data-state-design.md), [Data Dictionary](data-state-design/data-dictionary.md).
