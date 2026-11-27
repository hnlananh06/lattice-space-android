# Lattice Space – Data Model & State Design

## Document information

| Thuộc tính | Nội dung |
|---|---|
| Task | T08 – Data Model & State Design |
| Epic / Priority | 02 – System Design / P0 |
| Version | 1.0.0 – thiết kế bàn giao nghiệm thu |
| Ngày | 28/11/2026 |
| Dependencies | T05, T07; ràng buộc nghiệp vụ T03, công nghệ T04, UX T06 |
| Blocks | T09, T10, T14; nguồn thiết kế cho T11–T12 |
| Trello | [T08](https://trello.com/c/e6pMFVaL/8-t08-data-model-state-design) |
| Deliverable | `docs/architecture/08-data-state-design.md`, `data-state-design/`, `tools/data-design/` |

Tài liệu đặc tả dữ liệu và state, không phải mã Android đã triển khai. Hai mục đầu được duyệt riêng; các chi tiết còn lại được hoàn thiện theo yêu cầu làm toàn bộ T08 và trình nghiệm thu trong gói này. T10 triển khai Java Model/Mock Repository và dataset nghiệp vụ; T11 triển khai state holder, T14 chuyển tọa độ. Không thêm backend, database, GPS, Compose hay Kotlin.

## 1. Data Architecture & Modeling Strategy (T08.01)

**Composition-based Domain Modeling + Immutable Data + Centralized State Management.** Java thuần trong domain, Gson DTO riêng ở data, AndroidX ViewModel/LiveData và UDF tại application. Một dataset bất biến dùng chung; một state khách duy nhất, không giữ bản sao có thể ghi ở Canvas, adapter hoặc sheet. Tài liệu chi tiết kiểu trường: [Data Dictionary](data-state-design/data-dictionary.md).

![Data relationships](data-state-design/diagrams/data-relationships.png)

- Static Spatial Data: coordinate system, boundary, Place, Zone, ZoneRegion, Walkway, Wall, Obstacle, walkable area.
- Static Business Data: Event, PlaceDetails, ExhibitorProfile, RegistrationConfig, capabilities.
- Navigation Data: nodes, edges, access points và connectors, adjacency index dẫn xuất.
- Session State: VisitorState, DiscoveryState, MapViewportState, BottomSheetState, RouteState và MapDisplayMode.
- Derived Data: registeredIds, remainingSlots, availability, visual state, matches, result counts, UI projections. Không ghi trực tiếp những giá trị này vào Place hoặc JSON.

Pipeline `AssetJsonDataSource → DTO → EventDataValidator → EventDataMapper → EventRepository → EventViewModel → UI projection`. DTO có thể mutable trong phạm vi parse; chỉ publish aggregate đã kiểm tra và được defensive copy. `EventRepository.load()` trả một `EventData` hoặc lỗi có mã; đọc assets bằng background executor. Không cung cấp partial dataset; retry không xóa phiên hợp lệ đang sử dụng. `EventData` và collection read-only, không lộ backing array/map hoặc mutable element; dùng private final, constructor có invariant, getter. `equals/hashCode` theo ID đối với entity trong cùng dataset; value object theo giá trị. Không dùng Java serialization hay enum ordinal cho JSON.

### Baseline T07

| Place | Type | Count |
|---|---|---:|
| A–D | BOOTH | 196 (51/65/46/34) |
| H | CONFERENCE | 5 |
| M | MEETING | 12 |
| L | DEMONSTRATION | 4 |
| S | FACILITY | 9 |
| Tổng | | 226 |

8 zones, 18 regions (2 có lỗ), 17 walkways, 222 graph nodes, 253 edges, 230 access points; 217 registrable và 9 non-registrable. 222 rectangle, 1 polygon, 3 point. Baseline SHA-256 `bb3ab98115c8e86fe7c4af281d013a741532a1a71d8bac6a917c717d445fa2c2`. Đọc từ `T07/docs/architecture/map-design/spatial-candidate.json`; bytes khớp ZIP T07. Không sửa baseline. Fixture T08 chuyển định dạng có kiểm chứng, không sinh lại mặt bằng. Không đưa nguồn PDF hoặc hình nguồn vào đây; quyền công bố bản vẽ dẫn xuất và dữ liệu hình học vẫn cần xác minh trước khi push public.

## 2. Core Domain Models & Enums (T08.02)

![Domain model](data-state-design/diagrams/domain-model.png)

| Class | Trường cốt lõi / vai trò |
|---|---|
| EventData | metadata, event, floorPlan, exhibitorsById, navigationGraph; aggregate root |
| DatasetMetadata | schemaVersion, datasetId, revision, source hash, baseline hash, payload hashes, counts |
| Event | id, name, description, organizerName, venueName, venueAddress, startDate/endDate (LocalDate), timeZoneId, nullable bannerAssetPath/websiteUrl, mock |
| FloorPlan | id, CoordinateSystem, boundary, zonesById, regions, placesById, walkways, obstacles, walls, walkableArea |
| Place | id, code, type/subtype, zoneId, displayName, shortName, geometry, labelAnchor, focusAnchor, capabilities, details, nullable registrationConfig, accessPointIds, nullable boothClass |
| PlaceDetails | description, nullable exhibitorId/imageAssetPath/openingHours, tags |
| ExhibitorProfile | id, name, industry, description, nullable logoAssetPath/websiteUrl |
| OpeningHours | opensAt, closesAt (LocalTime; cùng ngày, closesAt > opensAt); null nếu chưa có |
| PlaceCapabilities | searchable, selectable, favoritable, registrable, navigable |
| RegistrationConfig | registrationOpen, totalCapacity, initialAvailableSlots, nullable unavailableReason |

![Core class contracts](data-state-design/diagrams/class-diagram.png)

| PlaceType | PlaceSubtype |
|---|---|
| BOOTH | EXHIBITION_BOOTH |
| CONFERENCE | CONFERENCE_HALL, FORUM |
| MEETING | MEETING_ROOM, B2B_MEETING_AREA |
| DEMONSTRATION | LIVE_LAB, DEMO_AREA |
| FACILITY | ENTRANCE, EXIT, INFORMATION_DESK, REGISTRATION_DESK, RESTROOM, LOUNGE, DINING_AREA |

`BoothClass = STANDARD, PREMIUM, ISLAND` chỉ có với BOOTH; fixture giữ 131/64/1 của T07. Không tạo subclass Booth/Hall/Meeting. Capabilities không phụ thuộc enum hoặc màu; Facility không registrable và không có RegistrationConfig. `AvailabilityStatus = AVAILABLE, UNAVAILABLE, NOT_APPLICABLE`; `RegistrationStatus = NONE, REGISTERED, CANCELLED`. Application projection `MapVisualState = AVAILABLE, SELECTED, REGISTERED, UNAVAILABLE, NOT_APPLICABLE`; `MapDisplayMode = STATUS, ZONE`. Các enum schema khác xem T08.03/.09/.10. Kiểu ID String, số đếm int, world double, màu mã hex String, collection List/Set/Map; nullable rõ ràng, không dùng giá trị giả thay null. Dữ liệu doanh nghiệp và mô tả chỉ mock.

### Package contract

```text
com.latticespace.app/
  domain/model/{event,spatial,geometry,place,exhibitor,registration,navigation}/
  domain/repository/EventRepository.java
  domain/service/{RegistrationService,AvailabilityResolver,DiscoveryEngine,HitTestEngine,RoutingEngine,DijkstraSolver,AccessPointOptimizer,RouteAssembler}.java
  data/{dto,source,mapper,validator,repository}/
  application/{state,action,projection,viewmodel}/
  ui/{explore,personal,myplaces,event,about,map,sheet,adapter}/
  di/
```

T05 tên EventMap/MapPlace/RegistrationInfo/WalkwayGraph được chuẩn hóa thành EventData/Place/RegistrationConfig/NavigationGraph. `Place` ở spatial, các component PlaceDetails/Capabilities và enum phân loại ở place. Domain không import android.*, androidx.*, Gson hoặc UI resource. DTO khai báo ánh xạ tên enum tường minh; validation trước khi khởi tạo domain. UI không truyền DTO trực tiếp vào renderer.

## 3. Spatial Data & Geometry Models (T08.03)

CoordinateSystem: CARTESIAN_2D, TOP_LEFT, X RIGHT, Y DOWN, METER, SIMULATED, precision=2, width=163.5, height=102.15. WorldPoint `{x,y}` finite double; BoundingBox `{minX,minY,maxX,maxY}` dẫn xuất; không serialize bbox, area, centroid. `Geometry` interface; `PlaceGeometry` giới hạn Rectangle/Polygon/Point; `AreaGeometry` Rectangle/Polygon; `Polyline` dùng edge/connector/wall, không phải place.

| Kind | JSON fields | Domain invariant |
|---|---|---|
| RECTANGLE | x,y,width,height | finite, width/height >0 |
| POLYGON | outerRing: List<WorldPoint>, holes: List<List<WorldPoint>> | >=3 đỉnh khác nhau/ring, không self-intersect; tự đóng; hole nằm trong outer, không giao nhau; diện tích >0 |
| POINT | point: WorldPoint | finite; marker không có footprint |
| POLYLINE | points: List<WorldPoint> | >=2; edge dương; connector điểm entrance/exit có thể 0 |

Chuẩn hóa JSON không lặp đỉnh đầu cuối; mapper chuẩn hóa outer clockwise (Y-down) và hole ngược chiều, giữ hình học tương đương. Place polygon không có hole; zone, obstacle và walkable area có thể có hole. Fixture giữ thứ tự ring nguồn; Canvas fill EVEN_ODD hoặc path winding nhất quán. Không nối các vùng rời. Kiểm chứng containment, positive area, disjoint interior và geometry trước/sau export; snap 0.01m chỉ ở công cụ dữ liệu; epsilon 1e-6m. Không làm tròn từng phép tính route. Point marker ngoại lệ: connector zero chỉ khi entrance/exit trùng access node, không thêm edge giả.

`labelAnchor` và `focusAnchor` lưu explicit world point hợp lệ, không bắt buộc centroid; area/centroid/bbox cache theo geometry revision. Hit test inverse transform `w=(v-t)/s`, bbox broad phase rồi rect contains hoặc ray casting + point-on-segment; polygon holes loại phần nội thất lỗ. Điểm chính xác ưu tiên trước tolerance, tie theo ID ổn định (sau priority focus/route không được làm thay hit geometry). Tolerance 4dp đổi sang world `min(dpPx(4)/s,0.5m)` chỉ khi không exact hit, không qua vật cản, nhiều ứng viên mơ hồ không chọn tự động. Point marker 16dp, radius hit 24dp, ưu tiên 48dp touch; hỗ trợ danh sách/TalkBack. Nhãn/route không hit. Place ngoài filter không cho add mới. `HitTestEngine` nhận point, candidate IDs và tolerance world; trả hit ID hoặc empty/ambiguous; không mutate selection. Cache Android Path/RectF/Paint ở renderer, không ở domain. Wall centerline + thickness mô phỏng; footprint dẫn xuất từ Place, không lưu hai bản geometry; obstacle có type RESTRICTED_AREA/COLUMN/BARRIER/FIXTURE. Baseline hiện 1 restricted area, walls rỗng; không tự dựng tường/cửa thiếu dữ liệu.

## 4. Zone & Identifier Models (T08.04)

| Entity | ID prefix | Quan hệ |
|---|---|---|
| Event / FloorPlan | evt_ / flr_ | 1 sự kiện, 1 tầng |
| Place / Zone / ZoneRegion | plc_ / zone_ / zrg_ | Place có đúng một zone, zone nhiều region |
| Walkway / Wall / Obstacle | wlk_ / wal_ / obs_ | thuộc FloorPlan |
| AccessPoint / AccessConnector | ent_ / acc_ | place 1..* nếu navigable; connector unique |
| GraphNode / GraphEdge | nod_ / edg_ | edge tham chiếu 2 node |
| Label / Exhibitor | lbl_ / exh_ | label dẫn xuất hoặc author ID; exhibitor có 0..* place |

ASCII lowercase, prefix + >=4 digits (zone_a..zone_s ngoại lệ), ID ổn định toàn dataset, không tái sử dụng. Code A/B/C/D+3 digits, H/M/L/S+2 digits; unique, prefix phải trùng zone.code. Code/name/geometry không phải identity. T07 ID manifest snapshot giữ nguyên; fixture dùng ID T07 chính xác. Manifest T07 là guard baseline, chưa có migration/tombstone production; T10 quản lý generation key độc lập code, cấp ID mới monotonically, tombstone ID đã xóa, lưu revision + mapping explicit nếu migration. Không tự map theo tên/gần tọa độ. Khi ID mất hợp lệ sau dataset replacement, clear các state tham chiếu ID đó, invalidate active/draft route nếu chứa ID mất; P0 không hot reload dataset và không persist khách qua restart. `Zone(id,code,displayName,overviewColor)`, `ZoneRegion(id,zoneId,Polygon)`; vùng logic có nhiều region, không dùng vùng bbox để suy ra zone.

| Zone | Name | Color |
|---|---|---|
| A | Công nghệ | #DCE9EF |
| B | Giáo dục và nghiên cứu | #E4E8D9 |
| C | Sáng tạo và đổi mới | #E7E0F2 |
| D | Doanh nghiệp và công nghiệp | #F2E5D4 |
| H | Hội nghị | #F2E0D4 |
| M | Phòng họp | #E3DEF0 |
| L | Trình diễn | #DCEFF2 |
| S | Tiện ích và dịch vụ | #E8E2D6 |

Màu zone là classification, không semantic status. Đường bao zone không obstacle. Filter dựa ID, không geometry. LabelType HALL_LABEL/ZONE_LABEL/FACILITY_LABEL/PLACE_CODE_LABEL/PLACE_NAME_LABEL/WALKWAY_LABEL. Label candidates sinh từ immutable model, ID ổn định theo entity+role trong runtime, không yêu cầu ghi từng label trong JSON v1.

## 5. Availability & Registration Models (T08.05)

![Registration state machine](data-state-design/diagrams/registration-state-machine.png)

`VisitorState.registrationStatusById: Map<String,RegistrationStatus>` chỉ chứa REGISTERED/CANCELLED; không có key = NONE. Không lưu song song danh sách registered có thể sửa. Registrable config hợp lệ `0 ≤ initialAvailableSlots ≤ totalCapacity`; non-registrable config null; không có số suất với tiện ích. `remainingSlots = initialAvailableSlots - (status == REGISTERED ? 1 : 0)`; không clamp để che lỗi dữ liệu, REGISTERED đòi initialAvailableSlots >=1. `AvailabilityResolver` trả NOT_APPLICABLE nếu non-registrable, AVAILABLE nếu registrationOpen && remainingSlots>0, UNAVAILABLE nếu ngược lại. Lý do unavailable phải có khi đóng/hết suất, có fallback sinh từ trạng thái; ảnh/giờ thiếu không ảnh hưởng eligibility.

| Action | Guard | Atomic result |
|---|---|---|
| RequestRegister(id) | valid id, registrable, status != REGISTERED, AVAILABLE | mở dialog; state nghiệp vụ chưa đổi |
| ConfirmRegister(id, confirmationToken) | dialog còn hợp lệ, kiểm tra lại guard trên state mới nhất | REGISTERED; remove selected ID; giữ favorite/route/focus |
| RequestCancel(id) | status == REGISTERED | mở dialog |
| ConfirmCancel(id, confirmationToken) | guard đăng ký còn hiệu lực | CANCELLED; không tự add selection; giữ favorite/route |
| DismissConfirmation | token đúng | đóng dialog, không đổi nghiệp vụ |
| Duplicate register / cancel / closed / full / bad id | guard fail | feedback mã lỗi, không đổi dữ liệu |

Dialog token unique trong phiên, single pending confirmation, stale token bị bỏ qua; do not consume slot on open. Registration không yêu cầu chọn trước, không yêu cầu match filter; filter chỉ ngăn add Selection mới. Cho phép hủy khi địa điểm đóng hoặc hết suất; CANCELLED chi tiết vẫn hiện, đăng ký lại nếu mở và còn suất. Không lưu lịch sử nhiều lần/Pii/backend. `RegistrationService` pure domain nhận Place + current status + intent, trả result (status/typed error) không ghi state; ViewModel áp dụng kết quả cùng selectedIds. Errors INVALID_PLACE, NOT_REGISTRABLE, ALREADY_REGISTERED, REGISTRATION_CLOSED, NO_SLOTS, NOT_REGISTERED, STALE_CONFIRMATION. Derived lists chỉ active REGISTERED. T03 BR-05,14–24,45–47,64–71, T06 REG-01–22. Ví dụ initial=1: NONE/1/AVAILABLE → REGISTERED/0/UNAVAILABLE nhưng visual REGISTERED → CANCELLED/1/AVAILABLE; đóng vẫn UNAVAILABLE; double confirm không giảm lần hai.

## 6. Selection, Favorite & Focus State (T08.06)

![Selection state machine](data-state-design/diagrams/selection-state-machine.png)

VisitorState chứa `selectedIds: Set<String>` có iteration order insertion (immutable copy của LinkedHashSet), `favoriteIds` cùng quy ước, registrationStatusById. Derived list Selection theo insertion order; re-add cuối danh sách. Focus chỉ là `BottomSheetState.focusedPlaceId` nullable, không đồng nghĩa Selection. Tap/Search/Locate chỉ focus; tap lại hoặc vùng trống tắt focus, không xóa selected. Add chủ động qua dấu + trong sheet.

Guard AddSelection: valid id, selectable, matched applied filter/query, chưa selected, chưa REGISTERED; nếu registrable yêu cầu AVAILABLE. Facility có selectable true từ T07 nên được thêm làm điểm tham quan; không đăng ký, không số suất. Non-registrable khác nếu có capability tương tự. Đây là quyết định xử lý xung đột BR-06/11 cũ: giữ màu NOT_APPLICABLE của tiện ích, thêm selected check/outline, filter SELECTED dựa membership. Không biến facility thành AVAILABLE. Unavailable registrable bị loại khỏi selection nếu availability thay đổi; registered disjoint selected. Remove từ list luôn được phép dù ngoài filter; ClearAll có undo. Undo lưu snapshot ID bị xóa + token/revision của thao tác; chỉ phục hồi ID vẫn hợp lệ và đủ điều kiện nghiệp vụ, không thêm mục đã REGISTERED hoặc unavailable. Các ID ngoài filter trước khi clear có thể phục hồi như lựa chọn cũ; không coi là chọn mới. Không ghi đè các thay đổi sau clear; merge vào vị trí cũ theo thứ tự tương đối, bỏ ID đã được người dùng sửa sau đó. Hết hạn snackbar 5000ms (accessibility timeout). Undo favorite tương tự, không làm đổi reg/route. Favorite toggles mọi favoritable kể cả unavailable/facility, tim overlay độc lập; order lưu để sort theo lần lưu, không đồng bộ server. Remove/clear không tự thay focus; focus ngoài filter có notice và outline tạm, không đổi điều kiện lọc. Focus sau locate dùng viewport command; không tự add. T06 BS/FAV, T07 capabilities; xem [bảng đồng bộ](data-state-design/cross-document-sync.md).

## 7. Search, Filter & Discovery State (T08.07)

`DiscoveryState(queryText, appliedQuery, appliedFilters, draftFilters?)`. queryText hiển thị ngay, appliedQuery cập nhật sau debounce 200ms theo revision; clear query apply ngay và invalidate pending. `FilterCriteria(zoneIds, types, statuses)` immutable sets; statuses `AVAILABLE, SELECTED, REGISTERED, UNAVAILABLE` (không có favorite hoặc NOT_APPLICABLE chip). Kết quả `DiscoveryResult(matchedIds, rankedIds)` derive, count = size. Không filter structural objects. Khi query không rỗng chỉ searchable; query rỗng không hạn chế searchable flag của map. `normalize`: trim, collapse Unicode whitespace, lowercase Locale.ROOT, NFD bỏ combining marks, đ→d. Search substring code/displayName/shortName; rank exact code > prefix code > exact display > prefix display > display/short substring > code substring; tie code rồi ID. Query rỗng thứ tự code/ID; không fuzzy/auto selection.

```
match = queryMatches && (zones.empty || zoneId in zones)
        && (types.empty || type in types)
        && (statuses.empty || any status matches)
```

Status predicate: REGISTERED theo registration; SELECTED theo selectedIds; UNAVAILABLE theo primary visual UNAVAILABLE (không bắt registered hết suất vào chip này); AVAILABLE theo primary visual AVAILABLE. Facility selected có thể match SELECTED nhưng base visual NOT_APPLICABLE. Normal booth selected không match AVAILABLE dù còn suất. OR trong group, AND giữa group/query. Không tạo `filtered` flag lưu trên Place. `OpenFilter` clone applied→draft; `EditDraft`/`ClearDraft` chỉ đổi draft count; `ApplyFilter` commit atomic; `DismissFilter` discard. `ClearAppliedFilters` giữ query; `ClearQuery` giữ filters; clear all explicit xóa cả hai. Quick Zone Selector dùng đúng appliedFilters.zoneIds: chọn một chip thay nhóm bằng singleton, Tất cả clear nhóm, multi-select qua sheet phản ánh chip tương ứng. Quick selector không hoạt động xuyên modal, mở sheet luôn lấy applied mới; không tự zoom/reset. Empty state rõ, dim alpha=.28; keep selection cũ, active route không dim, focus explicit được outline. Filter count tính lại khi registration/selection thay đổi, không theo map display mode hay pan. Draft count dùng appliedQuery + current VisitorState; UI ghi rõ draft. Map mode giữ nguyên matched IDs; `SetMapDisplayMode` không mutate filters/VisitorState/RouteState.

## 8. Viewport & Presentation State (T08.08)

`MapViewportState(relativeZoom: double, worldCenter: WorldPoint)` lưu committed; z∈[0.8,8], initial 1, center world midpoint. Không lưu pixel offset qua rotation. `ViewportController` giữ transient pixel transform + gesture/animation generation, commit khi end/leave/rotation, không publish toàn EventUiState mỗi frame; stale animation callback bị bỏ. `sFit=min((Vw-2p)/W,(Vh-2p)/H)`, p=16dp→px; s=sFit*z; t=C-s*worldCenter. Pan clamp từng trục: large axis [L+V-Ws,L], small axis center. Pinch neo C0/C1; double tap 2×, step 1.25, zoom 150ms, focus 300ms, reset 350ms. Reset chỉ viewport. Rotation giữ relativeZoom/worldCenter trong layout mới, clamp; không continuous refit khi sheet drag. Explicit focus/fit route/reset dùng vùng khả dụng; không đảo geometry. Nếu viewport chưa đo được, defer command đến layout hợp lệ, không chia 0.

`MapDisplayMode` mặc định STATUS; `MapPresentationState(displayMode, pureMap)` thuộc EventUiState. LOD derived từ relativeZoom và renderer giữ previous LOD để hysteresis ±10%: LOD0 <1.5, LOD1 <2.5, LOD2 <4, LOD3 còn lại. Khi fit/reset/recreate, initial LOD xác định từ zoom, không persist per-frame. Screen-space labels: priority focus/route > selected > registered > entrance/facility > zone > ordinary > walkway; hall ưu tiên overview; full→short→code→geometry; gap 4dp, Plus Jakarta Sans; không rotate labels. STATUS LOD0 zone overview underlay; LOD1–3 neutral `#E8E2D6`35%, dashed #94A3B8 1dp, labels navy 14sp 600; ZONE mode fill theo zone, semantic border/icon giữ trạng thái. Base visual REGISTERED > UNAVAILABLE > SELECTED > AVAILABLE; non-registrable NOT_APPLICABLE + selected overlay nếu có. Favorite heart, Focus dashed, active route blue #2563EB, filter dim 28%. Không dùng màu làm tín hiệu duy nhất. Các token T06/T07 giữ nguyên.

`BottomSheetState(context, height, tab, focusedPlaceId?, previousContext?)`, enums Context NONE/PLACE_EXPLORER/FILTER/LEGEND/ROUTE_PLANNER/ROUTE_OVERVIEW; Height HIDDEN/MINI/COLLAPSED/EXPANDED; Tab INFO/SELECTED; previousContext là snapshot UI nhẹ, không chứa bản sao visitor/route. Chỉ 1 sheet, MINI derive từ selected count/active route khi không có context, không lưu thêm danh sách. HIDDEN nếu không có dữ liệu hoặc Pure Map; COLLAPSED max30%, EXPANDED max60% portrait, responsive theo T06 (landscape end-aligned max45% width/480dp). Pure Map ẩn controls/selector/mini, giữ route, filter và state; tap place thoát Pure Map mở preview; Back thu gọn rồi đóng/restore context hợp lệ, sau đó exit Pure Map. Không mở sheet đè toàn map, tab không swipe; focus/locate giữ chiều cao/tab hợp lệ. Rotation không reload event/visitor, ViewModel activity scope; transient Android dialog/snackbar khôi phục hoặc dismiss an toàn, không thực thi action tự động. MyPlaces UI search/sort/tab là presentation local, không duplicate visitor list; khi locate/chỉ đường quay Explore dispatch ID.

## 9. Navigation & Route Models (T08.09)

![Route state machine](data-state-design/diagrams/route-state-machine.png)

| Class | Contract |
|---|---|
| GraphNode | id, WorldPoint point, Set<NodeRole> |
| GraphEdge | id, fromNodeId, toNodeId, WalkwayType, Polyline geometry, double weight, bidirectional=true |
| AccessPoint | id, placeId, WorldPoint point, accessNodeId, connectorId, Polyline connector, length |
| NavigationGraph | immutable nodesById, edgesById, accessPointsById, derived adjacency list (two directed traversals per edge) |
| RouteDraft | nullable originId, orderedStopIds; empty allowed until calculate |
| RouteRequest | originId, immutable orderedStopIds, requestRevision(long), datasetRevision |
| RouteLeg | fromPlaceId/toPlaceId, fromAccessId/toAccessId, orderedEdgeIds (direction derivable from traversal), polyline, distance |
| RouteResult | request, chosenAccessIds in order origin+stops, legs, continuous polyline, totalDistance, estimated=true |
| RouteState | draft, activeRoute: RouteResult?, status, error?, requestRevision |

NodeRole JUNCTION/CORNER/ACCESS/ENTRANCE/EXIT; WalkwayType MAIN_WALKWAY/SECONDARY_WALKWAY/INTERNAL_WALKWAY. Edge weight = sum Euclidean segment lengths, finite >0, bidirectional, no self-loop, no duplicate physical edge; graph connected baseline. Access connector starts door point, ends node, length >=0; zero only coincident markers. Door boundary valid, no cross interior/wall/restricted; clearance 0.3m except door approach. No runtime Boolean geometry. Adjacency built once; pure Java DijkstraSolver uses PriorityQueue, stale entries ignored, previousEdge for reconstruction, deterministic equal-cost tie order stable ID. Dijkstra returns NO_PATH if unreachable. `AccessPointOptimizer` DP for user-fixed origin/stops: `D(a,b)=c(a)+dG(node(a),node(b))+c(b)`, `DP[0,a]=0`, `DP[i,a]=min_b(DP[i-1,b]+D(b,a))`. Same intermediate access on arrival/departure; connector may retrace; no teleport, no TSP. Cache per source node per request. RouteAssembler reverse polyline when traversed reverse, preserve revisits and intermediate anchors, remove consecutive duplicates only, verify distance=sum legs; no smoothing. Zero-length valid leg only when distinct place IDs share exact access and connector length 0; no fake path or duplicate origin. Display distance simulated, no ETA, not emergency.

Validate origin explicit navigable place/entrance, >=1 distinct stop, no origin duplicate; routes from selected list require >=2 for multi-stop shortcut. Order insertion/manual reorder, no filter/registration gate. Draft edits increment revision, cancel running future if possible; result on main thread only if requestRevision AND datasetRevision current. CALCULATING retains previous active; SUCCESS replaces active atomically and issues fit route; NO_PATH/ERROR retain previous active and editable draft. End confirmation clears active and invalidates running request, keeps visitor; editing/cancel draft not destructive to active. Stale result internal ignore. Error codes ORIGIN_REQUIRED, DESTINATION_REQUIRED, INVALID_PLACE, ORIGIN_IS_DESTINATION, DUPLICATE_STOP, NOT_NAVIGABLE, NO_ACCESS_POINT, NO_PATH, INVALID_GRAPH, STALE_REQUEST. No partial route; error may identify failing leg when determinable. `RouteStatus = IDLE,CALCULATING,SUCCESS,NO_PATH,ERROR`. Target ≤100ms single and ≤300ms 10 stops off UI thread, not benchmarked. Full graph preserved by fixture; Java route engine implemented later.

## 10. Centralized State & State Transitions (T08.10)

![State architecture](data-state-design/diagrams/state-architecture.png)

`EventUiState(loadStatus, eventData?, visitor, discovery, viewport, presentation, sheet, route, pendingConfirmation?, feedback?, revision)`; `LoadStatus=LOADING,READY,ERROR`. READY requires validated eventData; initial empty selection/favorite/registration, applied/draft empty/null, mode STATUS, pure=false, viewport fit, no focus/route; if no valid eventData reject data actions. `EventViewModel` exposes `LiveData<EventUiState>` from private `MutableLiveData`; `dispatch(UiAction)` serialized main thread; no independent MutableLiveData per widget as source of truth. Reducer pure for synchronous actions; services pure; effect dispatcher executes load/route work in ExecutorService. Every valid action creates immutable next snapshot sharing unchanged substate and dataset; rejected action can publish feedback only. One logical business transition = one coherent snapshot; projection memoized by dependencies. No per-frame publication or heavy graph work on UI thread. `MapRenderState` derived from eventData + visitor/discovery/route/presentation/focus + transient viewport/LOD, read-only; list adapters use ID + DiffUtil; UI invalidates only when projection/viewport changed. UI feedback `UiFeedback(id,code,placeId?,undoToken?)` one-shot with consumption ack; do not replay confirmation after rotation; command `ViewportCommand(id,kind,placeId?,routeRevision?)` one-shot generation checked at renderer. No hidden state in adapter or fragment.

![Registration action flow](data-state-design/diagrams/state-transition-diagram.png)

| Action | State changed | Invariants |
|---|---|---|
| LoadRequested/LoadSucceeded/LoadFailed | load, dataset on valid result | no partial; stale load ignored |
| TapPlace/Locate/ClearFocus | sheet; explicit viewport command for locate | no selection side effect |
| AddSelection/RemoveSelection/ClearSelection/UndoSelection | visitor.selectedIds | ordered, unique, guards; no capacity change |
| ToggleFavorite/UndoFavorite | visitor.favoriteIds | no other business mutation |
| Request/Confirm/DismissRegistration or Cancellation | pending dialog, visitor on valid confirm | atomic slot formula; registered not selected |
| UpdateQuery/CommitQuery/ClearQuery | discovery | debounce revision; keep applied filters |
| OpenFilter/EditDraft/ClearDraft/ApplyFilter/DismissFilter/ClearAppliedFilters | discovery/sheet | draft independent; count derive |
| SetQuickZoneFilter | discovery.appliedFilters.zoneIds | retain query/type/status; no viewport reset |
| SetMapDisplayMode/TogglePureMap | presentation/sheet | business and route unchanged |
| CommitViewport/ResetViewport/Locate | viewport or command | no business mutation |
| SetSheetHeight/SetSheetTab/ShowLegend/DismissContext | sheet | one container; valid restore |
| EditRouteDraft/CalculateRoute/RouteCompleted/RouteFailed/EndRoute | route | revision guard, keep active on error |
| ConsumeFeedback/ConsumeViewportCommand | effect ack | idempotent, no replay |

Domain invariants: valid ID references; no duplicate selection/favorite/stop; REGISTERED disjoint selected; registration config only registrable; capacity bounds; immutable dataset; query/filter only affect projection; no partial route; stale callbacks cannot override newer state. Invalid action ID produces typed feedback, no exception in UI. Errors load IO/JSON_PARSE/SCHEMA_VERSION/INVALID_DATA/INTEGRITY_MISMATCH, retry available; no silent fallback to random geometry. Activity recreation retains ViewModel across config; process death/new launch starts guest session P0, no promise persist. OnCleared cancels work, closes owned executor if scope owns it. No PII. Runtime target 60 FPS, no idle invalidation; measurement later.

## 11. JSON Schema & Data Validation (T08.11)

Local asset layout at T10: `app/src/main/assets/data/` with five files. At T08, [fixtures](data-state-design/fixtures/) are design-only, not runtime assets. [JSON Schema](data-state-design/json-schema/) Draft 2020-12, one root schema per file, local `$defs`, no network resolution. Each file repeats schemaVersion `1.0.0`, datasetId, revision; manifest includes hashes for four payload files plus baseline/source hashes, counts. Validate manifest and payload bytes, check strict UTF-8 JSON, duplicate keys/nonfinite/unknown field rejection, supported schema version, matching revision and ID. JSON Schema validates types/enums/required/pattern/range/conditionals; custom validator handles cross-file joins, capacity relations, date order, geometry, IDs and graph topology. Offline Gson mapper uses explicit DTO conversion, not reflection into immutable domain and not Gson as validator; runtime Java validator mirrors contract without adding mandatory heavy JSON-schema dependency. Unknown versions fail with clear message, do not guess. Optional nullable fields explicit null in files; boothClass omitted outside BOOTH. Asset path local relative, no traversal/absolute URI for images; website optional HTTPS external only on user action; fixture null. No network required.

| File | Content |
|---|---|
| event.json | Event metadata, simulated dates/venue, mock=true |
| floor-plan.json | CoordinateSystem, boundary, zones, regions, places, walkways, obstacles, walls, walkableArea |
| place-details.json | Exactly one details record per place, optional exhibitor, registration config only registrable |
| navigation-graph.json | floorId, nodes, edges, accessPoints |
| dataset-manifest.json | Schema version, revision, hashes, counts, DESIGN_FIXTURE (T08) / RUNTIME_MOCK (T10) |

Fixture business data intentionally synthetic (dates 01–03/12/2026, capacity 10/60/12/20 per type, deterministic open/full/one-slot cases by numeric ID, placeholder text and null assets). These are test values, not final T10 event content. No registration/favorite/selection seed in static files. T10 tạo dataset nghiệp vụ đã kiểm chứng với manifest status RUNTIME_MOCK; repository runtime chỉ chấp nhận RUNTIME_MOCK, không tự động nạp DESIGN_FIXTURE. ID and geometry retained exactly apart from representation normalization. `build_fixture.py` and `verify_design.py` reproduce fixture and validation from baseline path. Schema `$id` uses reserved `.example` namespace, no remote lookup. Validation errors are blocking, report field path, ID, error code. Structural validation, semantics, geometry/graph checks, state reference checks, then publish. [Validation report](data-state-design/validation-report.md), [log](data-state-design/validation-log.txt), [JSON](data-state-design/validation.json).

## 12. Final Data Design & Documentation (T08.12)

### Acceptance & traceability

The following are implementation acceptance cases, **not** executed Android tests.

| ID | Criterion / expected behavior | Task |
|---|---|---|
| T08-AC01 | Load 5 valid files; 226 unique places, 8 zones/18 regions, no ID duplicate or broken join; fail invalid dataset, retry | T10 |
| T08-AC02 | Defensive copy: mutation of input collections or UI getters cannot mutate EventData or state | T10/T11 |
| T08-AC03 | Facility no registration config/slots, selection capability supports route; neutral fill + check | T10/T11/T12 |
| T08-AC04 | Register once with one slot → 0; duplicate no-op; cancel once → 1; double cancel no-op; re-register if available; closed cancel allowed | T11/registration |
| T08-AC05 | Register removes selected ID atomically, others unchanged; cancel no auto select; favorite and active route unchanged | T11 |
| T08-AC06 | Tap/Search/Locate focus only; Add explicit; Remove via sheet sync; Clear/undo preserves guards and new changes | T11/T18 |
| T08-AC07 | Accent/đ/whitespace search, ranking code exact > prefix, OR/AND and empty count; 200ms debounce stale guard | Discovery implementation |
| T08-AC08 | Draft filters do not dim until apply; dismiss restores applied; quick chip updates zone group only; selection outside results retained | Discovery implementation |
| T08-AC09 | Mode STATUS/ZONE switches projection only, LOD/zone labels/status icon clear; dim 28%; active route unchanged | T12/UI |
| T08-AC10 | Rectangle/L polygon/point/hole data, inverse transform, edge/tolerance no wrong target; clamp/reset and rotation stable | T12/T14/gesture |
| T08-AC11 | Route graph valid, connector zero only marker, Dijkstra vs oracle, DP vs exhaustive fixed order; exact path/length, no wall crossing | Routing implementation |
| T08-AC12 | Draft edit while calculating, old result ignored, fail keep active, success atomically replace/fit, end invalidates in-flight | Routing/T11 |
| T08-AC13 | Rotate/fragment recreation preserves visitor/query/draft/mode/viewport/route, no repeat confirm | UI/testing |
| T08-AC14 | One Canvas, cached geometry, no idle redraw, profile reference device; no heavy work main thread | T12/T27 |
| T08-AC15 | Invalid schema/unknown version, hash mismatch, missing IDs, NaN, nonfinite/range, invalid topology → typed error and no partial load | T10 |
| T08-AC16 | No network, no PII, missing asset placeholder, screen reader & insets per T06 | UI/testing |

### Verification & handoff

Design fixture checks cover conversion, schema, identity, references, geometry/graph and sample reference state rules. Scope and actual results in validation report. Python tools do not establish Android build/JUnit/Espresso/performance success. Full T07 topology/clearance, physical wall detail and source rights remain T07 limitations; no new physical claims. [Cross-document sync](data-state-design/cross-document-sync.md) identifies T03/T05/T06 amendments; files upstream not overwritten. [Implementation handoff](data-state-design/implementation-handoff.md) assigns model/repository to T10 and state to T11; T09 only setup, T14 coordinate transform. Diagram sources DOT and SVG alongside PNG. No Git/Trello write made automatically.

### References

- [T03 Product Scope](../planning/03-product-scope.md), [T05 Architecture](05-architecture.md), [T06 UI/UX](../design/design-specification.md), [T07 Map Design](07-map-design.md).
- T07 `map-design/spatial-candidate.json`, `id-manifest-snapshot.json`, `validation-report.md`; ZIP baseline checked 28/11/2026.
- JSON Schema Draft 2020-12: https://json-schema.org/draft/2020-12/schema (schema dialect).
