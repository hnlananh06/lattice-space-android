# Lattice Space – Exhibition Map Design

## 1. Document information

| Thuộc tính | Nội dung |
|---|---|
| Project | Lattice Space |
| Task | T07 – Exhibition Map Design |
| Epic / Priority | 02 – System Design / P0 |
| Version | 1.0.0 |
| Ngày | 28/11/2026 |
| Trạng thái | Đặc tả và baseline thiết kế đã duyệt; kiểm chứng triển khai ở các task phát triển |
| Dependencies | T03 – Product Scope; T06 – UI/UX & Brand Design; kế thừa T04/T05 |
| Blocks | T08 – Data Model & Mock Dataset; T12 – Canvas / Map Rendering |
| Deliverable | `docs/architecture/07-map-design.md`, `map-design/`, `tools/map-digitizer/` |
| Trello | [T07 – Exhibition Map Design](https://trello.com/c/RuJGkxCo/7-t07-exhibition-map-design) |

## 2. Mục tiêu và phạm vi

Thiết kế mặt bằng một tầng cho ứng dụng Android Lattice Space, phục vụ khách tham quan hội nghị và triển lãm: nhận diện không gian, tìm/lọc, lựa chọn, đăng ký mẫu, yêu thích và lập tuyến đi bộ mô phỏng. Mọi địa điểm được vẽ bằng một `SpatialMapView` sử dụng Android Canvas; ảnh minh họa trong tài liệu không phải ảnh nền thay thế dữ liệu hình học. Dữ liệu chạy offline, không GPS, không tài khoản, không backend. Không hỗ trợ điều hướng thoát hiểm hoặc lộ trình xe lăn chuyên biệt.

- Phạm vi đề thi: 50–250 đối tượng; hướng đến tiêu chí 150–250. Mục tiêu dự án 220–240; baseline đã duyệt gồm **226 địa điểm tương tác** kể cả tiện ích.
- Tất cả dữ liệu địa điểm, tên, mã và thông tin nghiệp vụ là mock, không phải danh sách đơn vị tham dự thực tế.
- Hành lang, đường bao, phân khu, tường, vật cản, nhãn và nút/cạnh đồ thị không tính thêm vào số địa điểm.
- T07 xác định hình học, phân khu, nhãn, điểm tiếp cận và đồ thị; T08 chuẩn hóa schema Java/JSON và hoàn thiện dữ liệu nghiệp vụ. Trạng thái khách thuộc ViewModel, không ghi vào dữ liệu hình học bất biến.

## 3. Source analysis & digitization (T07.01–02)

Nguồn tham chiếu bố cục: **analytica Vietnam 2025 – Floor Plan**, phiên bản 26/02/2025, trang 1, sự kiện 02–04/04/2025. [PDF nguồn](https://www.analyticavietnam.com.vn/assets/document/analyticavietnam_20250226_floorplan.pdf).

SHA-256 của PDF được người dùng cung cấp: `18cbb06021e3f7a21dd21b83fd0d78a0b2a3704fff3afafd0bf6ce9ef0f7f0c0`.

### 3.1 Reference-based Adaptive Floor Plan

Giữ đường bao, tỷ lệ tổng thể, các dãy khối, hành lang chính, vị trí tương đối của những vùng chức năng lớn, hai lối vào cạnh dưới và lối ra cạnh trái. Phần chi tiết được thiết kế lại để đáp ứng nghiệp vụ mock. Không sao chép danh sách nhà triển lãm, logo hay mã gian hàng nguồn.

| Vùng tham chiếu | Bố trí trong Lattice Space |
|---|---|
| Dãy gian hàng trái, giữa và dưới | Các vùng A/B/C/D với dãy, cụm và module thích ứng |
| Academic Conference phía trên bên phải | H02–H04; H01 và H05 là forum tại các vùng chức năng |
| B2B Meeting Area | M01–M10; bổ sung M11–M12 tại vùng chức năng bên phải |
| Private Lunch / VIP Lounge | S03–S05 |
| Innovative Zone / Live Lab | L01–L04 |
| Main Entrance (hai lối ở dưới) / Exit (trái) | S07/S08/S09 |
| Vùng xám bên phải | Vùng hạn chế trong mô hình mock |

### 3.2 Quy trình số hóa

1. Kiểm tra PDF bằng PyMuPDF và render trang để đối chiếu trực quan.
2. Đánh dấu macro trên lưới tham chiếu, chuẩn hóa tọa độ bằng một hệ số đồng nhất. Baseline dùng lưới 1448 × 1024, bounds (205,133)–(1295,814), không phải phép trích CAD chính xác.
3. Dùng Python sinh module, đường bao phân khu, hành lang, access connector và graph; Shapely kiểm chứng topology. Inkscape phục vụ hiệu chỉnh trực quan khi cần.
4. Xuất JSON, SVG/PNG từ cùng hình học; đọc lại JSON và kiểm tra trước khi phát hành.

Công cụ tái tạo nằm trong [`tools/map-digitizer`](../../tools/map-digitizer/README.md). Không cần PDF gốc để chạy lại baseline đã đánh dấu; có thể đối chiếu hash qua biến `LATTICE_SOURCE_PDF`. Chỉ công bố PDF hoặc bản vẽ dẫn xuất khi quyền tái sử dụng đã được xác minh; không đưa PDF nguồn vào gói. Bản vẽ này là mô phỏng giáo dục, không phải sơ đồ chính thức của ban tổ chức.

## 4. Spatial classification & zoning (T07.03–04)

### 4.1 Phân loại không gian

| PlaceType | Subtype chính | Đăng ký mẫu | Số lượng |
|---|---|---|---:|
| `BOOTH` | EXHIBITION_BOOTH | Theo capability và availability | 196 |
| `CONFERENCE` | CONFERENCE_HALL, FORUM | Có điều kiện | 5 |
| `MEETING` | MEETING_ROOM; hỗ trợ B2B_MEETING_AREA | Có điều kiện | 12 |
| `DEMONSTRATION` | LIVE_LAB, DEMO_AREA | Có điều kiện | 4 |
| `FACILITY` | ENTRANCE, EXIT, INFORMATION_DESK, REGISTRATION_DESK, RESTROOM, LOUNGE, DINING_AREA | Không | 9 |
| | **Tổng** | | **226** |

Mỗi place có một type, một subtype và một primary zone. Capabilities `searchable`, `selectable`, `favoritable`, `registrable`, `navigable` độc lập với geometry và trạng thái nghiệp vụ. Facility có thể lưu yêu thích, định vị, lựa chọn và chỉ đường nếu phù hợp; không đăng ký, không giả số suất. Availability và Registration không thay đổi khả năng tiếp cận vật lý.

Các thành phần cấu trúc `MAP_BOUNDARY`, `ZONE`, `PAVILION`, `WALKWAY`, `WALL`, `OBSTACLE`, `LABEL`, `GRAPH_NODE`, `GRAPH_EDGE` không phải place. Lối vào/lối ra dạng place liên kết nút graph nhưng chỉ được đếm một lần.

### 4.2 Hybrid zoning – Functional & Thematic

| Zone ID | Mã | Tên | Số địa điểm | Overview color |
|---|---|---|---:|---|
| `zone_a` | A | Công nghệ | 51 | `#DCE9EF` |
| `zone_b` | B | Giáo dục và nghiên cứu | 65 | `#E4E8D9` |
| `zone_c` | C | Sáng tạo và đổi mới | 46 | `#E7E0F2` |
| `zone_d` | D | Doanh nghiệp và công nghiệp | 34 | `#F2E5D4` |
| `zone_h` | H | Hội nghị | 5 | `#F2E0D4` |
| `zone_m` | M | Phòng họp | 12 | `#E3DEF0` |
| `zone_l` | L | Trình diễn | 4 | `#DCEFF2` |
| `zone_s` | S | Tiện ích và dịch vụ | 9 | `#E8E2D6` |

8 zone logic, 18 spatial zone region. Một zone có thể gồm nhiều vùng rời (đặc biệt S). Vùng A–D theo cấu trúc dãy lớn; vùng chức năng được loại trừ khỏi vùng triển lãm bao quanh. Region là polygon có thể có lỗ; T08 phải biểu diễn đúng outer ring và inner rings hoặc chia thành polygon đơn giản tương đương. Không bỏ lỗ hoặc nối vùng rời bằng đường bao bao trùm khu khác.

Đường bao zone không phải vật cản. Zone filter dựa vào `zoneId`, không tính lại từ vị trí chạm. Mọi place nằm trong vùng được phân bổ; các vùng không chồng phần nội thất trái quy tắc.

![Bản đồ phân khu theo màu và mã](map-design/spatial-zones.png)

*Hình 1. Tám phân khu và mã địa điểm; bảng màu phân khu chỉ có ý nghĩa phân loại không gian.*

## 5. World Coordinate System (T07.05)

| Thuộc tính | Giá trị |
|---|---|
| Coordinate system | Cartesian 2D, TOP_LEFT, X phải, Y xuống |
| Đơn vị | 1 World Unit = 1 mét mô phỏng |
| World bounds | [0, 163.50] × [0, 102.15] |
| Uniform scale từ lưới tham chiếu | 0.15 m/px tham chiếu |
| Domain / Canvas | `double` / `float` |
| Export | Tọa độ 2 chữ số thập phân; snap 0.01 m |
| Geometry epsilon | 0.000001 m; không phải touch tolerance |
| Viewport | Pixel cục bộ của Custom View |
| Screen | Pixel thiết bị; dp cho kích thước UI, sp cho văn bản |

Kích thước 163.50 × 102.15m là giá trị mô phỏng của baseline, không phải kích thước đo đạc hoặc diện tích SECC. Không dùng giá trị mô phỏng để tuyên bố khoảng cách thật.

![Hệ trục tọa độ](map-design/coordinate-system.png)

*Hình 2. World bounds và hướng trục của mặt bằng.*

### 5.1 Transformation

- Reference → World: `xw = (xr - x0) * k`, `yw = (yr - y0) * k`; k đồng nhất hai trục.
- World → Viewport: `v = s*w + t`; nghịch đảo `w = (v-t)/s`.
- `sFit = min((Vw-2p)/W, (Vh-2p)/H)` với p = 16dp đổi sang px; chỉ tính khi viewport hợp lệ. `s = sFit*z`, z ∈ [0.8, 8]. Fit baseline ổn định theo bố cục viewport; sheet kéo không liên tục tính lại fit. Căn giữa ban đầu.
- Pan clamp theo từng trục: nếu map lớn hơn viewport, `L+V-W*s <= tx <= L`; nếu nhỏ hơn, căn giữa `L+(V-W*s)/2`. Tương tự Y. Khi focus/fit route/reset, sử dụng vùng nhìn khả dụng không bị che; không thay đổi geometry.
- Pinch: `w = (C0-t0)/s0`, `s1=clamp(s0*f)`, `t1=C1-s1*w`, sau đó clamp. Clamp có thể giới hạn giữ điểm neo ở biên.
- Rotation thiết bị giữ world center và relative zoom; tính fit theo layout mới, phục hồi tâm và clamp. Không xoay mặt bằng bằng gesture.

| Viewport token | Giá trị |
|---|---|
| Min / initial / max relative zoom | 0.8 / 1 / 8 |
| Zoom step / double tap | 1.25 / 2 |
| Fit padding | 16dp |
| Reset / focus / zoom animation | 350 / 300 / 150ms |
| Rotation gesture | false |

Reset chỉ thay viewport; không đổi query, filter, selection, registration, favorite, route hoặc mode. Pan/zoom không mutate world geometry. Hit-test dùng inverse transform với scale hữu hạn dương.

## 6. Geometry Design (T07.06)

Hybrid Geometry Model – Rectangle-first, hỗ trợ `RECTANGLE`, `POLYGON`, `POLYLINE`, `POINT`.

| Geometry | Dữ liệu | Vai trò |
|---|---|---|
| Rectangle | x, y, width, height | Booth, hall, meeting, facility |
| Polygon | Vertices; inner ring cho cấu trúc vùng nếu có | Hình bất quy tắc, vùng, vật cản |
| Polyline | Danh sách điểm | Tường, centerline, cạnh, tuyến |
| Point | x, y | Tiện ích dạng marker, nút, cửa |

Place polygon đơn giản, tự đóng, thứ tự đỉnh chuẩn hóa clockwise trong hệ Y-down; cấu trúc vùng có lỗ phải giữ hướng vòng hoặc fill rule đúng. Không sử dụng hình học 3D, đường cong CAD hoặc seat-level interaction.

### 6.1 Module và diện tích

Modular Geometry + Area Budget: Linear Row, Cluster Block, Island, Custom Block; module Standard/Premium/Island điều chỉnh theo vùng khả dụng, không ép tất cả gian hàng cùng kích thước. Baseline có 131 Standard, 64 Premium, 1 Island; A045 là island 6×6m, A046 là polygon chữ L. Nhãn Standard/Premium của baseline phân theo diện tích (ngưỡng 27m²), không phải chuẩn kích thước gian hàng thực tế. Tổng footprint 8023.09m²; walkable area 5674.90m² (đều mô phỏng). Không thêm đối tượng chỉ để tăng số lượng.

![Mặt bằng chi tiết với mã địa điểm](map-design/final-floor-plan.png)

*Hình 3. Mặt bằng baseline ở chế độ trạng thái; các place đăng ký được dùng màu khả dụng minh họa, tiện ích trung tính. Đây không phải ảnh chụp ứng dụng đang chạy.*

### 6.2 Spatial attributes

- `geometry` là dữ liệu gốc; bounding box, centroid, area tính trước/cache. Bounding box phục vụ culling và broad-phase, không phải hitbox chính xác.
- Label/Focus Anchor: Rectangle dùng tâm; polygon dùng interior point (Shapely representative point hoặc manual anchor); Point dùng anchor marker và offset screen-space. Không bắt buộc centroid nằm trong polygon lõm.
- Entrance Point nằm tại cửa/cạnh tiếp cận, khác centroid. Một place có thể có nhiều access point; liên kết graph bằng connector. Không dùng đường thẳng xuyên nội thất.
- Cho phép chung đường biên; cấm chồng nội thất giữa place, cấm place chắn vùng di chuyển hợp lệ hoặc vượt vùng phân bổ. Zone chứa place là hợp lệ. Geometry chuẩn hóa trước và sau export.

### 6.3 Hit-testing

1. Nhận tap local px (overlay tiêu thụ touch trước); inverse transform sang world.
2. Broad-phase: bounding box mở rộng phù hợp tolerance; narrow-phase: point-in-rectangle hoặc ray casting + point-on-segment; marker tính khoảng cách screen-space.
3. Exact Hit trước tolerance. Cạnh chung phân xử theo render order cố định rồi ID; không chọn ngẫu nhiên hoặc chọn xuyên vật cản. Chạm chính xác place ngoài filter không chọn xuyên sang place khác.
4. Chỉ khi không có exact hit: xét đối tượng gần biên trong `min(4dp đổi px / s, 0.5m)`; bỏ qua trường hợp mơ hồ. Không bắt chạm hành lang trống thành place ở xa.
5. Marker icon 16dp, vùng chạm mục tiêu 48dp (radius 24dp); ưu tiên marker thực sự hiển thị, tránh hitbox tranh chấp. Search/sheet/TalkBack hỗ trợ tiếp cận khi không thể tách marker.
6. LOD/nhãn/filter không thay geometry. Filter dim 28%, không thêm lựa chọn ngoài filter; giữ selection cũ và cho phép remove. Tap focus không đồng nghĩa add selection.

### 6.4 Rendering & performance

Cache `Path`, `RectF`, `Paint`, typeface, text metrics, bounding box. Một Canvas với lớp background, structure, zone, place geometry, labels/icons, route, focus. Vùng hành lang được bảo toàn màu trắng; zone fill không tô lên place semantic fill. Culling theo viewport; không tạo Path/list geometry trong mỗi `onDraw`; không invalidate liên tục khi idle. Ưu tiên kiểm chứng trên 226 và tối đa 250 đối tượng. Không cần Quadtree ban đầu; chỉ bổ sung khi profiling có căn cứ.

## 7. Walkways & Accessibility (T07.07)

Hierarchical Walkway Network + Walkable Area Model, hai chiều, một mạng công cộng liên thông. Chiều rộng linh hoạt theo bố cục, giá trị module định hướng: main 5–6m, secondary 3–4m, internal 1.8–2.5m. Baseline 17 hành lang core (main 5–5.4m, secondary 3.6–4m); access channel nội bộ dùng bề rộng danh nghĩa 1.8m. Các giá trị không phải tiêu chuẩn xây dựng. Bề rộng hữu dụng sau clipping cần kiểm chứng riêng, không suy ra chỉ từ buffer danh nghĩa.

![Hành lang và vùng đi bộ](map-design/walkways.png)

*Hình 4. Mạng hành lang và vùng đi bộ sinh từ baseline.*

- Walkway là vùng Rectangle/Polygon; Walkable Area là hợp các vùng đi bộ hợp lệ sau khi cắt footprint/vật cản; Centerline là Polyline nền tảng sinh graph bán tự động. Không coi toàn bộ khoảng trắng là đường đi.
- `Walkable = (Boundary ∩ PublicCirculation) − (Occupied ∪ Obstacles)`; public circulation gồm core corridors và access channels đã thiết kế. Android đọc graph đã kiểm chứng, không chạy Boolean geometry nặng trong runtime.
- Obstacle: WALL, COLUMN, BARRIER, RESTRICTED_AREA, FIXTURE và PLACE_FOOTPRINT; footprint dẫn xuất từ place. Tường/cửa có chiều dày hoặc bề rộng mô phỏng riêng khi mô hình hóa chi tiết; stroke Canvas không phải độ dày vật lý.
- Clearance buffer 0.3m; không đi xuyên tường, footprint, vùng hạn chế. Ngoại lệ chỉ tại cửa hợp lệ của chính địa điểm. Entrance/Exit marker trên biên có thể trùng Access Node, connector dài 0; không tạo graph edge 0.
- Mọi địa điểm `navigable` phải có Access Node và connector hợp lệ; mạng công cộng liên thông. Không nối giả qua tường; nếu thiếu đường hợp lệ thì báo NOT_NAVIGABLE/NO_PATH. Trạng thái đăng ký và Filter không sửa graph.
- Khả năng tiếp cận UI theo T06: TalkBack, ExploreByTouchHelper, font scale, tương phản, vùng chạm và thao tác qua danh sách; không cam kết khả năng tiếp cận công trình thật.

## 8. Spatial Labels & Identifiers (T07.08)

Stable Identifier System + Semantic Place Codes + Adaptive Spatial Labels. Internal ID immutable, chữ thường ASCII/digits/underscore, không phụ thuộc tên/mã/tọa độ/thứ tự danh sách, không tái sử dụng ID đã xóa. Cấp bằng manifest ổn định; guard của công cụ phát hiện lệch baseline khi tái sinh. Migration và tombstone cần triển khai khi thay đổi topology.

| Entity | Convention | Ví dụ |
|---|---|---|
| Event / Floor | `evt_`, `flr_` | evt_0001, flr_0001 |
| Place | `plc_` | plc_0012 |
| Zone / Region | `zone_`, `zrg_` | zone_a, zrg_0001 |
| Walkway / Wall / Obstacle | `wlk_`, `wal_`, `obs_` | wlk_0001, wal_0001, obs_0001 |
| Entrance / Connector | `ent_`, `acc_` | ent_0001, acc_0001 |
| Node / Edge / Label | `nod_`, `edg_`, `lbl_` | nod_0001, edg_0001, lbl_0001 |

Mã place: A/B/C/D + 3 chữ số, H/M/L/S + 2 chữ số; duy nhất trong dataset; tên và code có thể đổi qua revision nhưng không đổi Internal ID. Mixed Semantic Naming: thương hiệu mock tiếng Anh hoặc tiếng Việt theo chủ đề, tên chức năng tiếng Việt; template deterministic, seed cố định nếu có randomization. `displayName`, `shortName`, `code` tách biệt. Không dùng logo/tên doanh nghiệp thật như thông tin tham dự chính thức.

### 8.1 Search normalization và ranking

Trim, chuẩn hóa whitespace, lowercase Locale.ROOT, Unicode NFD bỏ combining marks, đ/Đ → d; tìm substring trên code/displayName/shortName. Ưu tiên exact code → prefix code → exact name → prefix name → name/short name substring → code substring. Tie-break code rồi ID ổn định. Query AND với các nhóm filter; OR trong mỗi nhóm. Debounce 200ms, cache trường đã chuẩn hóa. Search result định vị/focus/mở preview, không tự thêm selection.

### 8.2 Label rendering

| Nhãn | Size / weight |
|---|---|
| Hall | 16sp / 700 |
| Zone | 14sp / 600 |
| Place code | 12sp / 600 |
| Place name | 12sp / 500 |
| Facility | 11sp / 500 |
| Walkway | 10sp / 400 |

Plus Jakarta Sans cho Android; nhãn screen-space, nằm ngang, padding 4dp, collision gap 4dp. Culling ứng viên, đo text đã cache, kiểm tra vùng chứa, ưu tiên Focus/Route → Selected → Registered → Entrance/Facility → Zone → Ordinary Place → Walkway; hall ưu tiên khi phù hợp overview. Fallback full name → short name → code → geometry. Không giảm font bất hợp lý hoặc thay hitbox để nhét nhãn. Icon/label không là place mới.

## 9. Adaptive Zone Visualization – cập nhật đã duyệt

Map-first + Contextual UI theo T06. Bản đồ nhận diện phân khu bằng đường bao, mã, tên và màu theo ngữ cảnh; hai chế độ tô màu, mặc định **Theo trạng thái** (`STATUS`), chế độ **Theo phân khu** (`ZONE`). Cả hai cùng đọc một geometry/graph/VisitorState, không thay đổi nghiệp vụ.

![Tổng quan phân khu LOD 0](map-design/zone-overview.png)

*Hình 5. Tổng quan ưu tiên màu và nhãn phân khu; chi tiết place được giản lược theo LOD.*

### 9.1 LOD và quy tắc màu

| LOD | Relative zoom | Nội dung |
|---|---|---|
| 0 | 0.8–<1.5× | Đường bao, màu nhẹ phân khu, nhãn chính; giảm chi tiết place thường; duy trì dấu hiệu selected/registered/unavailable/focus/route |
| 1 | 1.5–<2.5× | Mã địa điểm nếu đủ chỗ |
| 2 | 2.5–<4× | Mã, icon trạng thái, tên ngắn nếu đủ chỗ |
| 3 | 4–8× | Tên đầy đủ nếu đủ chỗ, fallback theo kích thước |

Hysteresis ±10% quanh ngưỡng chuyển LOD. LOD 0 ưu tiên phân khu kể cả trong STATUS: underlay theo màu zone, geometry thông thường không cạnh tranh với nhãn lớn; trạng thái quan trọng vẫn có dấu hiệu màu/viền/icon. LOD 1–3 trong STATUS: tất cả zone có nền trung tính `#E8E2D6` alpha 35%, viền nét đứt `#94A3B8` 1dp, nhãn navy. Trong ZONE, dùng `overviewColor` của zone cho fill place/zone ở mọi LOD; trạng thái giữ semantic border, icon/hình dạng (selected check, registered tick/ticket, unavailable ban, facility icon), thông tin đầy đủ trong sheet/legend. Đảm bảo người dùng biết mode hiện tại; không diễn giải zone hue như trạng thái. Đặc biệt S dùng màu trung tính cùng họ facility nhưng chỉ có ý nghĩa ở chế độ phân khu.

| Semantic state | Fill | Foreground/border |
|---|---|---|
| AVAILABLE | `#E3F1E9` | `#246044` |
| SELECTED | `#DFE8F5` | `#14213D` |
| REGISTERED | `#F8EDCB` | `#795B10` |
| UNAVAILABLE | `#E5E7EB` | `#475569` |
| NOT_APPLICABLE | `#E8E2D6` | `#334155` |
| FAVORITED (overlay only) | `#FCE7ED` | `#9D174D` |
| CANCELLED (detail only) | `#FBE8E5` | `#991B1B` |

Fill precedence REGISTERED > UNAVAILABLE > SELECTED > AVAILABLE; facility uses NOT_APPLICABLE. Favorite độc lập, focus dashed navy, route blue `#2563EB`, không chỉ dùng màu để phân biệt. Route 3dp, halo trắng 5dp, origin navy, destination gold. Walkway trắng, wall slate `#334155` 1.5dp, label walkway `#64748B` 10sp/400. Màu phân khu không ghi đè trạng thái trong STATUS.

### 9.2 Quick Zone Selector & map mode control

![Quick Zone Selector, khu A được làm nổi bật](map-design/zone-focus.png)

*Hình 6. Minh họa chọn khu A trên geometry baseline; các địa điểm khác giảm độ nổi bật. Đây là bản vẽ thiết kế, không phải giao diện Android đã chạy.*

Quick Zone Selector dưới Floating Search Bar: cuộn ngang, `Tất cả`, A/B/C/D/H/M/L/S; mã và mô tả accessibility tiếng Việt, hiển thị tên đầy đủ và số kết quả trong summary. Khi chọn một chip, áp dụng nhóm zone của **cùng Applied Filter** (không tạo nguồn state lọc thứ hai); `Tất cả` chỉ xóa nhóm zone, giữ query/type/status. Filter Sheet vẫn hỗ trợ multi-select zone OR; khi nhiều zone được áp dụng, phản ánh chip tương ứng, không làm mất các nhóm khác. Quick selector cập nhật nhóm zone ngay, filter sheet có draft độc lập và Apply/Discard theo T06; mở sheet lấy applied mới nhất, không dùng draft cũ. Dim place không khớp 28%, không dim đường đi đang hoạt động hoặc làm mất thông tin selection đã lưu. Không tự reset zoom/pan, không tự đăng ký hoặc thêm selection. Pure Map ẩn selector; back/rotation giữ mode và applied filters.

Mode control đặt trong Legend/Map Controls, không thêm nút nổi riêng. Khi đổi STATUS/ZONE chỉ thay projection/render style. `DiscoveryState` giữ query/applied/draft và `MapDisplayMode` thuộc UI state dùng chung; `MapRenderState` chứa mode, LOD, zone data và tập kết quả. Dùng UDF action `SetMapDisplayMode`, `SetQuickZoneFilter`; trạng thái nghiệp vụ bất biến qua hai action. Các nhãn/màu đang áp dụng được giải thích trong Legend.

## 10. Navigation Graph Foundation (T07.09)

Weighted Undirected Spatial Graph + Adjacency List + Dijkstra + Layered Dynamic Programming. Baseline **222 nodes, 253 edges, 230 access points**. Graph độc lập Android Framework và Canvas.

![Đồ thị và tuyến mẫu](map-design/navigation-graph.png)

*Hình 7. Node, edge, access connector và tuyến mẫu trên chính geometry baseline.*

### 10.1 Graph model

`GraphNode` gồm id, x/y và roles (JUNCTION, CORNER, ACCESS, ENTRANCE, EXIT); một nút có thể có nhiều role. `GraphEdge` gồm id, from/to, type, polyline, positive finite weight, bidirectional. Mỗi cạnh lưu một lần trong JSON, hai hướng trong adjacency list. `AccessPoint` có id, placeId, entrancePoint, accessNodeId, connectorId, connector geometry; có thể có nhiều cửa cho một place. Access Connector lưu riêng, được tính vào lộ trình như đoạn đầu/cuối; không dùng làm đường tắt xuyên nội thất.

Sinh graph bán tự động từ centerline, chia tại giao điểm và projection tiếp cận. Snap grid 0.01m; ngưỡng snap node 0.05m chỉ hợp nhất cùng vị trí logic sau khi kiểm tra không xuyên vật cản. Không tự nối các nút gần nhau qua tường. Cạnh chứa polyline; trọng số là tổng độ dài Euclid của từng đoạn, không làm tròn khi tính. Không ưu tiên hành lang bằng trọng số tùy ý. Không self-loop vô nghĩa, duplicate edge hoặc reference lỗi. Cho phép cạnh song song nếu biểu diễn đường đi vật lý khác nhau hợp lệ.

### 10.2 Dijkstra và access optimization

Domain pure Java, adjacency list + HashMap + PriorityQueue; lưu previous node và previous edge, bỏ queue entry lỗi thời. Với cạnh u→v, relax `dist[v] = min(dist[v], dist[u] + weight)`; không truy cập View trong engine. Nếu không có đường trả NO_PATH.

Với access a,b, `D(a,b)=connectorLength(a)+dG(node(a),node(b))+connectorLength(b)`. Điểm xuất phát do người dùng chọn (entrance hoặc place có access), không GPS, không mặc định. Điểm dừng duy nhất, không trùng nguồn. Giữ thứ tự người dùng, hỗ trợ reorder thủ công, không TSP. Tối ưu chuỗi access bằng DP:

```
DP[0,a] = 0 for each valid origin access a
DP[i,a] = min_b(DP[i-1,b] + D(b,a))
```

Truy vết chuỗi access và từng đoạn Dijkstra; điểm đến trung gian và điểm xuất phát đoạn tiếp theo là cùng cửa, chi phí connector được tính cả chiều đến/rời nếu cần. Tối ưu toàn bộ chuỗi access cho thứ tự đã chọn, không dịch chuyển giữa cửa và không mô hình hóa đường đi trong phòng. Cache kết quả Dijkstra cùng source trong request; tie-break ID ổn định. Không trả partial success.

### 10.3 Route assembly và state

- `RouteRequest` origin/orderedStopIds/revision; `RouteResult` chosenAccessPoints, legs, polyline, totalDistance, estimated=true; `RouteLeg` from/to, access IDs, edge IDs, distance, geometry. Ghép cạnh theo hướng, đảo polyline khi duyệt ngược; loại điểm liên tiếp trùng, giữ đoạn quay lại và stop anchor. Không làm mượt thay đổi đường đi.
- Đích là cửa hợp lệ, không phải tâm place. Hiển thị “Khoảng cách ước tính theo mặt bằng mô phỏng”; không hiển thị thời gian đi bộ thật.
- Draft Route độc lập Active Route. Tính bằng ExecutorService, revision guard; thành công thay route atomically và fit toàn tuyến, lỗi giữ route cũ. End route có xác nhận, không xóa Selection/Favorite/Registration. Không có GPS, tracking tiến độ hoặc tự ghé điểm dừng.

| Lỗi | Xử lý |
|---|---|
| ORIGIN_REQUIRED / DESTINATION_REQUIRED | Yêu cầu chọn nguồn/đích |
| INVALID_PLACE / INVALID_GRAPH | Lỗi dữ liệu rõ ràng |
| ORIGIN_IS_DESTINATION / DUPLICATE_STOP | Không cho thêm mục không hợp lệ |
| NOT_NAVIGABLE / NO_ACCESS_POINT / NO_PATH | Thông báo lý do, cho chỉnh draft |
| STALE_REQUEST | Bỏ qua nội bộ, không ghi đè state mới |

Performance targets (chưa benchmark): single-stop ≤100ms, multi-stop 10 điểm ≤300ms trên thiết bị tham chiếu; không chạy thuật toán trên UI thread; Canvas 60 FPS mục tiêu trên thiết bị tham chiếu. Cache graph/adjacency, geometry Path sau tính tuyến; không tính lại vì filter hoặc gesture.

## 11. Spatial Validation & Final Map (T07.10)

Multi-stage pipeline: Source/Layout → Geometry → Accessibility → Graph → Dataset → Visual → Export & Re-validation. Zero Blocking Error; WARNING phải được xem xét; INFO phục vụ thống kê. Không công nhận kiểm thử chưa thực thi là PASS.

| Nhóm | Tiêu chí |
|---|---|
| Source/Layout | Đúng phiên bản, đối chiếu trực quan macro, giữ tỷ lệ và vị trí tương đối |
| Geometry | Finite, valid, positive dimensions/area, containment, no interior overlap, anchor đúng, precision sau export |
| Walkway | Vùng đi bộ hợp lệ, clearance 0.3m, không xuyên footprint/vật cản, cửa và connector đúng |
| Graph | ID/references, edge endpoint, positive finite weight, polyline length, two-way, connected, reachability |
| Dataset | 220–240 place, đúng code/zone/type, ID ổn định, facility no registration |
| Routing | Dijkstra đối chiếu đáp án, DP so với exhaustive, liên tục, đúng distance, NO_PATH, stale request |
| Visual | Nhãn phân khu, LOD, collision, semantic vs zone mode, contrast; UI thực tế kiểm thử khi triển khai |
| Export | Đọc lại JSON, kiểm chứng hình học và graph; PNG/SVG sinh từ cùng geometry |

### 11.1 Kết quả đã thực hiện trên baseline

| Chỉ số | Kết quả |
|---|---:|
| Place / logical zone / spatial region | 226 / 8 / 18 |
| Graph node / edge / access point | 222 / 253 / 230 |
| Địa điểm navigable có thể tiếp cận | 226/226 |
| Graph node liên thông | 222/222 |
| Kiểm chứng tự động từ JSON | 24/24 PASS |
| Tuyến S07 → A012 → H02 → M04 → L02 | 327.86 m mô phỏng |

Dijkstra khớp Bellman–Ford từ một nguồn mẫu; DP khớp duyệt tổ hợp cửa của tuyến mẫu. Đây là kiểm chứng Python/Shapely, không phải JUnit/Android benchmark. Chi tiết thực thi và các giới hạn: [Validation report](map-design/validation-report.md), [JSON](map-design/validation.json), [log](map-design/validation-log.txt).

### 11.2 Điều kiện kiểm thử triển khai

| ID | Acceptance criteria (chưa phải kết quả thực thi Android) |
|---|---|
| T07-AC01 | Một Canvas vẽ đầy đủ 226 place, 8 zone và hành lang; không tạo View riêng cho từng place |
| T07-AC02 | Forward/inverse, pinch centroid, pan clamp, reset, rotation giữ tâm/zoom đúng |
| T07-AC03 | Hit-test Rectangle/Polygon/Point chính xác; boundary/tolerance không chọn xuyên vật cản hoặc place bị lọc |
| T07-AC04 | Quick Zone Selector và Filter Sheet đồng bộ, OR/AND và dim 28%; không làm mất dữ liệu đã chọn |
| T07-AC05 | Hai map mode, LOD/hysteresis, nhãn rõ, trạng thái được nhận diện bằng màu/viền/icon; không thay VisitorState hoặc RouteState |
| T07-AC06 | Search dấu/không dấu, đ/Đ, exact code priority, short name; focus không tự add selection |
| T07-AC07 | Graph valid, single/multi-stop, access connector, DP tối ưu cùng thứ tự, NO_PATH rõ, route liên tục |
| T07-AC08 | Draft/active, request revision, background routing, không mất tuyến cũ khi lỗi |
| T07-AC09 | Geometry/cache/culling, không idle redraw, performance targets đo trên thiết bị tham chiếu |
| T07-AC10 | Portrait/landscape, font scale, TalkBack, vùng chạm và insets theo T06 |
| T07-AC11 | Kiểm tra bề rộng hữu dụng, tường/cửa chi tiết nếu bổ sung; kiểm lại clearance, graph, export và ID |

## 12. Handoff & deliverable

| Tệp | Vai trò |
|---|---|
| [final-floor-plan.png](map-design/final-floor-plan.png) / [SVG](map-design/final-floor-plan.svg) | Mặt bằng trạng thái, mã địa điểm |
| [spatial-zones.png](map-design/spatial-zones.png) / [SVG](map-design/spatial-zones.svg) | Chế độ phân khu |
| [zone-overview.png](map-design/zone-overview.png) / [SVG](map-design/zone-overview.svg) | Tổng quan phân khu LOD 0 |
| [zone-focus.png](map-design/zone-focus.png) / [SVG](map-design/zone-focus.svg) | Quick Zone Selector và dim |
| [coordinate-system.png](map-design/coordinate-system.png) / [SVG](map-design/coordinate-system.svg) | World bounds |
| [walkways.png](map-design/walkways.png) / [SVG](map-design/walkways.svg) | Hành lang/vùng đi bộ |
| [navigation-graph.png](map-design/navigation-graph.png) / [SVG](map-design/navigation-graph.svg) | Graph và tuyến mẫu |
| [spatial-candidate.json](map-design/spatial-candidate.json) | Baseline hình học; tên tệp giữ tương thích công cụ; không phải schema nghiệp vụ T08 |
| [id-manifest-snapshot.json](map-design/id-manifest-snapshot.json) | Baseline ID và guard tái sinh |
| [sample-route.json](map-design/sample-route.json) | Route sample |
| [validation-report.md](map-design/validation-report.md) | Kiểm chứng và giới hạn |
| [Map digitizer](../../tools/map-digitizer/README.md) | Tái tạo dữ liệu/ảnh và kiểm chứng |

T08 nhận baseline 226 place, 8 zone/18 region, bốn geometry primitives, polygon holes cho region, access point/connector và graph. Chuẩn hóa DTO/schema Java, business mock, immutable state, ID lifecycle, `overviewColor`, `MapDisplayMode`, field Search và capability. T12 dùng geometry để render, không dùng PNG làm bản đồ nền. Đồng bộ scope T03, architecture T05, design T06 với Map-first và Adaptive Zone Visualization; xem [bảng đồng bộ](map-design/cross-document-sync.md).

Nguồn: đề thi giữa kỳ CNTN2024 (chủ đề 4); T03 Product Scope, T04 Technology Stack, T05 Architecture, T06 Design Specification; [analytica Vietnam 2025 – Floor Plan](https://www.analyticavietnam.com.vn/assets/document/analyticavietnam_20250226_floorplan.pdf). Bản đồ giáo dục mô phỏng, không đại diện sự kiện thật.
