# Lattice Space – UI/UX & Brand Design

## 1. Document Information

| Thuộc tính | Nội dung |
|---|---|
| Task | T06 – UI/UX & Brand Design |
| Epic | 02 – System Design |
| Priority | P0 |
| Version | 1.0.0 |
| Status | Đặc tả thiết kế đã duyệt (12/12 hạng mục); chưa phải kết quả triển khai Android |
| Dependencies | T03 v2.1.0, T04, T05 (kiến trúc) |
| Deliverables | `docs/design/design-specification.md`, `docs/design/brand-identity.png`, `docs/design/wireframes/` |
| Trello | https://trello.com/c/Y6dmOr6I/6-t06-ui-ux-brand-design |

## 2. Brand Identity – Đã chốt

| Thuộc tính | Giá trị |
|---|---|
| Brand Name | Lattice Space |
| Brand Style | Modern · Minimal · Premium |
| Design Language | Material Design 3 for Android Views |
| Theme | Navy & Gold |
| Shape Language | Sharp |
| Typography | Plus Jakarta Sans |
| Wordmark | LATTICE SPACE |
| Tagline | Bản đồ không gian triển lãm |

### 2.1. Logo & Wordmark

- Concept: kết hợp lưới không gian (Lattice), mặt bằng (Floor Plan) và điều hướng (Navigation).
- Biểu tượng hình học dạng khối đa giác mở, kết hợp các mảng nét gấp khúc và mũi tên vàng hướng lên phải. Giữ bố cục của bảng nhận diện đã duyệt.
- Wordmark hai dòng: LATTICE (đậm), SPACE (thoáng chữ); giữ nguyên kiểu trình bày trong bảng nhận diện. Tagline dùng ở phiên bản đầy đủ, không đưa vào app icon.
- Logo chính trên nền sáng: Navy + Gold; âm bản trên nền Navy: kem + Gold; đơn sắc: dùng một màu tương phản với nền. Phiên bản highlight trên nền vàng dùng theo bảng nhận diện, không thay thế màu chữ chức năng.
- Biểu tượng rút gọn sử dụng cho favicon, watermark, app icon và không gian hẹp.
- Hình khối phẳng, sắc nét, không thêm gradient hoặc bóng đổ vào biểu tượng vector chính thức.

![Bảng nhận diện Lattice Space đã duyệt](brand-identity.png)

Bảng nhận diện trên là tài liệu tham chiếu hình ảnh đã chốt. File PNG không phải logo vector hoặc bộ adaptive icon đã tách lớp; khi triển khai phải dựng lại hình học theo mẫu, dùng đúng mã HEX và font Plus Jakarta Sans đã chốt.

### 2.2. Android App Icon

| Thuộc tính | Đặc tả |
|---|---|
| Loại | Adaptive Icon |
| Background | `#14213D` |
| Foreground | Biểu tượng rút gọn; `#FAF9F6` và `#C9A227` |
| Kích thước layer | 108 × 108dp |
| Vùng an toàn thiết kế | Tâm 66 × 66dp; kiểm tra biểu tượng không bị cắt bởi các mask |
| Text / Tagline | Không |
| Monochrome | Một lớp hình đơn sắc cho themed icon trên Android hỗ trợ |
| Source / Android format | SVG gốc và Vector Drawable XML tương thích |
| Resource | `res/drawable/`, `res/mipmap-anydpi-v26/`; khai báo launcher icon trong manifest |

Kích thước 112, 72, 48, 36dp trên bảng nhận diện là mẫu xem thử, không phải danh sách kích thước layer cần xuất. Hình dạng ngoài do launcher/mask quyết định.

## 3. Design System – Đã chốt

### 3.1. Brand Colors

| Token | Hex | Vai trò |
|---|---|---|
| `brand_primary` | `#14213D` | Navy, hành động chính, tiêu đề, nhận diện |
| `brand_secondary` | `#334155` | Xanh xám, nội dung phụ |
| `brand_accent` | `#C9A227` | Gold, điểm nhấn thương hiệu |
| `brand_neutral` | `#E8E2D6` | Be trung tính, nền phụ, phân cách |
| `brand_background` | `#FAF9F6` | Nền trắng kem |

Quy tắc ánh xạ vào Material 3: primary = brand_primary; secondary = brand_secondary; tertiary = brand_accent; background = brand_background. Chữ trên Navy dùng kem hoặc trắng; chữ trên Gold dùng Navy; Gold không dùng làm chữ nhỏ trên nền sáng. Surface và các container sử dụng màu nền trung tính phù hợp; màu viền điều khiển thiết yếu phải đủ tương phản.

Dùng `colors.xml`, `themes.xml` và ColorStateList. Mục tiêu tương phản WCAG AA: chữ thường tối thiểu 4.5:1, thành phần đồ họa thiết yếu 3:1. Kiểm tra cả trạng thái enabled/selected/disabled trên nền thực tế; màu không phải dấu hiệu duy nhất.

### 3.2. Typography – Plus Jakarta Sans / Balanced

Dùng một font family cho tiêu đề, nội dung, nút và nhãn bản đồ; đóng gói cục bộ (offline). Weight: 400, 500, 600, 700. Cỡ chữ dùng `sp`, hỗ trợ font scale hệ thống.

| Token | Cỡ chữ | Weight | Vai trò |
|---|---:|---:|---|
| `text_display` | 32sp | 700 | Tiêu đề thương hiệu lớn |
| `text_headline` | 24sp | 600 | Tiêu đề màn hình |
| `text_title_large` | 20sp | 600 | Tiêu đề sheet / nhóm |
| `text_title_medium` | 16sp | 600 | Tên địa điểm |
| `text_body_large` | 16sp | 400 | Nội dung ưu tiên |
| `text_body_medium` | 14sp | 400 | Nội dung thông thường |
| `text_label` | 14sp | 500 | Nút, chip |
| `text_caption` | 12sp | 400 | Mã, thông tin phụ |

Canvas dùng Typeface được tải và cache; nhãn hiện theo mức zoom, không cố vẽ đủ 226 mã ở mức fit nếu gây chồng chữ. Nhãn phân khu và cấu trúc tổng thể luôn nhận biết được. Chi tiết đọc đầy đủ trong sheet/danh sách.

### 3.3. Spacing – Hybrid 4pt + 8pt

| Token | Giá trị | Sử dụng |
|---|---:|---|
| `spacing_xxs` | 4dp | Icon / nhãn nhỏ |
| `spacing_xs` | 8dp | Giữa thành phần |
| `spacing_sm` | 12dp | Padding card |
| `spacing_md` | 16dp | Padding màn hình |
| `spacing_lg` | 24dp | Nhóm nội dung |
| `spacing_xl` | 32dp | Section |
| `spacing_2xl` | 48dp | Khoảng cách lớn |

### 3.4. Shape – Sharp

| Token | Radius |
|---|---:|
| `shape_map_object` | 0dp (góc vuông, theo hình học mặt bằng) |
| `shape_small` | 4dp |
| `shape_button` | 4dp |
| `shape_card` | 8dp |
| `shape_bottom_sheet` | 12dp (góc trên) |
| `shape_filter_chip` | 4dp |

### 3.5. Elevation – Subtle

| Token | Giá trị | Sử dụng |
|---|---:|---|
| `elevation_none` | 0dp | Canvas |
| `elevation_low` | 1dp | Card |
| `elevation_medium` | 3dp | Toolbar, Search Bar |
| `elevation_high` | 6dp | Floating overlays chung; Map Controls dùng 1dp theo mục 10 |
| `elevation_overlay` | 8dp | Bottom Sheet |

Không áp dụng shadow riêng cho từng đối tượng Canvas.

### 3.6. Motion – Balanced

| Token | Giá trị |
|---|---:|
| `motion_feedback` | 150ms |
| `motion_filter` | 180ms |
| `motion_bottom_sheet` | 250ms |
| `motion_map_focus` | 300ms |
| `motion_reset_view` | 350ms |

Pan/pinch phản hồi trực tiếp theo ngón tay. Focus/Reset hủy khi gesture mới bắt đầu; tôn trọng cài đặt animation hệ thống. Thời lượng là mục tiêu thiết kế; chuyển động BottomSheetBehavior tuân theo hành vi framework nếu không có API tùy chỉnh an toàn.

### 3.7. Vùng chạm

Kích thước tối thiểu của vùng chạm điều khiển UI: 48 × 48dp. Đối tượng trên Canvas sử dụng zoom và hit-testing theo T05.

## 4. Asset System – Đã chốt

| Hạng mục | Nguồn chính thức | Quy chuẩn |
|---|---|---|
| UI Icons | [Material Symbols](https://fonts.google.com/icons) | Cùng một biến thể nét/hình dáng; Vector Drawable XML |
| Spatial / Facility Icons | [Pictogrammers – Material Design Icons](https://pictogrammers.com/library/mdi/) | Biểu tượng bản đồ và tiện ích; vector hoặc bitmap cache |
| Illustrations | [unDraw](https://undraw.co/illustrations) | Đổi màu chủ đạo thành `#14213D` trước khi tải SVG/PNG |
| Font | [Plus Jakarta Sans](https://fonts.google.com/specimen/Plus+Jakarta+Sans) | TTF/OTF cục bộ; kiểm tra đủ ký tự tiếng Việt |
| Brand Assets | Bảng nhận diện tại `brand-identity.png` | Dựng logo SVG và adaptive icon từ concept đã duyệt |

- Material Symbols: Apache 2.0; Pictogrammers MDI: Apache 2.0 đối với icon thông thường (kiểm tra ngoại lệ nếu có); unDraw: giấy phép riêng, không tái phân phối dưới dạng kho asset; Plus Jakarta Sans: SIL Open Font License. Kiểm tra điều khoản của từng file ở thời điểm tải và lưu bản license/notice tương ứng.
- SVG phải tương thích Vector Asset Studio; SVG phức tạp có thể xuất WebP/PNG phù hợp. Không tải hoặc giải mã ảnh trong `onDraw()`; cache tài nguyên theo T05.
- Chỉ đóng gói asset thực sự sử dụng; tên, hình ảnh địa điểm và dữ liệu đăng ký trong mockup là dữ liệu giả lập.

## 5. Map Visual Language – Đã chốt

### 5.1. Semantic Colors

| Trạng thái | Token | Fill | Foreground / Stroke | Ký hiệu |
|---|---|---|---|---|
| AVAILABLE | `map_available` | `#E3F1E9` | `#246044` | Khả dụng |
| SELECTED | `map_selected` | `#DFE8F5` | `#14213D` | Viền đậm, check |
| REGISTERED | `map_registered` | `#F8EDCB` | `#795B10` | Vé/check |
| UNAVAILABLE | `map_unavailable` | `#E5E7EB` | `#475569` | Khóa hoặc gạch chéo |
| NOT_APPLICABLE | `map_facility` | `#E8E2D6` | `#334155` | Icon tiện ích |
| FAVORITED | `status_favorite` | `#FCE7ED` | `#9D174D` | Tim; nền nhãn phụ nếu cần |
| CANCELLED | `status_cancelled` | `#FBE8E5` | `#991B1B` | Nhãn “Đã hủy đăng ký” trong chi tiết |

FAVORITED và CANCELLED không thay đổi fill nghiệp vụ của đối tượng. Màu hủy cũng dùng cho phản hồi lỗi phù hợp, không làm cho mọi đối tượng đã hủy mất trạng thái khả dụng.

### 5.2. Interaction Colors

| Token | Giá trị | Hiển thị |
|---|---|---|
| `map_focus` | `#14213D` | Viền ngoài nét đứt, không đổi fill |
| `map_route` | `#2563EB` | Đường tuyến, halo nền sáng |
| `map_route_start` | `#14213D` | Marker xuất phát |
| `map_route_destination` | `#C9A227` | Marker điểm đến |
| `map_route_destination_stroke` | `#795B10` | Viền marker điểm đến |
| `map_filtered_alpha` | 28% | Độ đục còn lại của đối tượng ngoài bộ lọc |

### 5.3. Quy tắc hiển thị trạng thái

- Màu nghiệp vụ chính: REGISTERED > UNAVAILABLE > SELECTED > AVAILABLE. Tiện ích NOT_APPLICABLE có fill riêng; không áp dụng đăng ký.
- FAVORITED thêm tim, FOCUSED thêm viền nét đứt; CANCELLED chỉ hiển thị ở chi tiết. Không trộn các trạng thái độc lập thành một enum giao diện duy nhất.
- Ngoài bộ lọc: giữ màu nghiệp vụ và làm mờ; không nhận thao tác chọn mới. Giữ lựa chọn và cho phép xóa từ Bottom Sheet. Thao tác focus không thay đổi selection.
- Loại địa điểm được nhận biết bằng hình học, nhãn và icon; STATUS giữ semantic fill, ZONE dùng màu phân khu với semantic border/icon theo mục 9.4.
- Tuyến, halo và marker/số thứ tự điểm dừng vẽ trên cùng Canvas, không ảnh hưởng hit-testing đối tượng. Đường dẫn theo graph hành lang hợp lệ.

## 6. Nguồn mặt bằng và Information Architecture (T06.01–02)

### 6.1. Nguồn mặt bằng

- Sự kiện tham chiếu: **analytica Vietnam 2025**, SECC, Thành phố Hồ Chí Minh, 02–04/04/2025.
- Nguồn: [Floor plan của analytica Vietnam 2025](https://www.analyticavietnam.com.vn/assets/document/analyticavietnam_20250226_floorplan.pdf).
- Một sự kiện, một mặt bằng. Hình học, mã địa điểm, loại không gian, lối vào, hành lang và điểm tiếp cận được xác định trong dataset T07. Dữ liệu nghiệp vụ đăng ký và yêu thích phục vụ trải nghiệm mô phỏng offline, không liên kết với hệ thống sự kiện thực tế.
- Đối tượng tương tác trên một Canvas theo giới hạn đề thi 50–250; mục tiêu rubric 150–250. Không tính tường, hành lang và nhãn trang trí là địa điểm tương tác. Baseline T07 đã chốt 226 địa điểm: 196 BOOTH, 5 CONFERENCE, 12 MEETING, 4 DEMONSTRATION, 9 FACILITY; 8 zone A/B/C/D/H/M/L/S và 18 region. Không dùng số đếm minh họa trong wireframe làm số liệu chính thức.
- Kiểm chứng tính chính xác của hình học, mã, phân loại, đường tiếp cận và quyền sử dụng mặt bằng/tài nguyên trước khi đưa vào repository công khai.

### 6.2. Information Architecture

Mô hình **Immersive Spatial Explorer – Map-first + Contextual UI**. Explore là màn hình mặc định; không có bottom navigation, màn hình Routes độc lập hoặc màn hình đăng nhập. Canvas full-bleed, toàn bộ công cụ là overlay. Personal Space được truy cập từ nút cá nhân ở góc trên phải.

```text
MainActivity / NavHostFragment
├── ExploreFragment (mặc định)
│   ├── SpatialMapView (một Custom Canvas)
│   ├── Floating Search Bar + Filter + Personal Space entry
│   ├── Map Controls
│   └── Single Context-aware Bottom Sheet
│       ├── Place Explorer: Thông tin | Đã chọn (N) +
│       ├── Search Results
│       ├── Filter
│       ├── Legend
│       ├── Route Planner
│       ├── Route Overview
│       └── Mini / Combined Mini Sheet
├── PersonalSpaceFragment
│   └── Inline Route Summary
├── MyPlacesFragment (Yêu thích | Đã đăng ký | Đã chọn)
├── EventInformationFragment
└── AboutFragment
```

Các Fragment dùng chung `EventViewModel` scope theo Activity. Quay lại Explore thông thường khôi phục ngữ cảnh hợp lệ; hành động Định vị hoặc Xem lộ trình chủ động điều chỉnh viewport.

### 6.3. Explore mặc định và khi xem địa điểm

| Explore mặc định | Quick Preview |
|---|---|
| <img src="wireframes/explore-idle.png" alt="Explore mặc định" width="320"> | <img src="wireframes/explore-portrait.png" alt="Explore và thông tin nhanh" width="320"> |

> Quy ước hình minh họa: bảng nhận diện ở mục 2 là ảnh gốc đã duyệt. Các PNG trong `wireframes/` được dựng lại từ bố cục và quy tắc đã duyệt trong T06, không phải ảnh chụp ứng dụng hoặc bản vẽ địa lý thực tế. Mặt bằng lưới, tên, số lượng, ảnh địa điểm, tuyến đường và biểu tượng trong mockup là dữ liệu minh họa. Font render minh họa là Noto Sans; font chính thức khi triển khai vẫn là Plus Jakarta Sans. Chỉ đặc tả chữ và token trong tài liệu này là chuẩn triển khai; ảnh không thay thế thông số dp/sp hay kiểm thử thiết bị.

## 7. Floating Search Bar (T06.03)

**Minimal Search**: thanh tìm kiếm nổi không logo, icon tìm kiếm bên trái, nút Filter tích hợp bên phải; nút Personal Space riêng màu Navy. Kết quả hiển thị trong Context-aware Bottom Sheet. Chạm kết quả để định vị, focus và mở Quick Preview, không tự chọn vào danh sách.

<img src="wireframes/search-results.png" alt="Floating Search và Search Results" width="360">

| Token | Giá trị |
|---|---|
| `search_height` | Tối thiểu 56dp |
| `search_margin` / `search_gap` | 16dp / 8dp |
| `search_radius` / `search_icon_size` | 4dp / 24dp |
| `search_text_size` | 14sp |
| `search_background` / `search_text` / `search_icon` | `#FFFFFF` / `#334155` / `#14213D` |
| `search_elevation` | 3dp |
| `search_debounce` | 200ms |
| `search_results_max_ratio` | 0.40 |
| `personal_entry_size` | 48 × 48dp |
| `personal_entry_background` / `filter_active` | `#14213D` / `#C9A227` |

| ID | Quy tắc |
|---|---|
| SEARCH-01 | Tìm theo `code`, `displayName`, `shortName` của địa điểm. |
| SEARCH-02 | Trim khoảng trắng, không phân biệt hoa/thường và dấu tiếng Việt (kể cả đ/Đ). |
| SEARCH-03 | Khớp chuỗi con; mã chính xác ưu tiên trước, sau đó bắt đầu bằng truy vấn. |
| SEARCH-04 | Debounce 200ms, kết hợp AND với bộ lọc đã áp dụng. |
| SEARCH-05 | Hiển thị số kết quả, làm mờ đối tượng không khớp ở 28% opacity. |
| SEARCH-06 | Không cho thêm lựa chọn mới đối với đối tượng ngoài kết quả. |
| SEARCH-07 | Giữ các lựa chọn cũ; báo ngoài kết quả và cho phép bỏ chọn. |
| SEARCH-08 | Dòng kết quả có icon loại, tên, mã/loại/khu, trạng thái nếu áp dụng và định vị. |
| SEARCH-09 | Chạm kết quả chỉ focus, định vị và mở thông tin, không tự thêm Selection. |
| SEARCH-10 | Empty State khi không có kết quả; có hành động xóa truy vấn. |
| SEARCH-11 | Xóa truy vấn giữ bộ lọc đang áp dụng; gõ không reset viewport. |
| SEARCH-12 | Không đổi Favorite, Registration, Route; giữ query khi xoay. |
| SEARCH-13 | RecyclerView + DiffUtil, giới hạn chiều cao và thích ứng IME. |

## 8. Filter System (T06.04)

Bộ lọc sử dụng Context-aware Bottom Sheet, **Apply Filter + Live Result Count**, Compact Summary. Nhóm lọc: loại không gian, khu vực, trạng thái (Khả dụng, Đã chọn, Đã đăng ký, Không khả dụng). Không có nhóm yêu thích. Các giá trị loại/khu lấy từ dataset; tiện ích thuộc nhóm loại không gian, không giả lập trạng thái đăng ký.

<img src="wireframes/filter.png" alt="Bộ lọc với số kết quả và nút Áp dụng" width="360">

| Token | Giá trị |
|---|---|
| `filter_chip_min_height` / `filter_touch_target` | 32dp / 48dp |
| `filter_chip_radius` / `filter_chip_gap` | 4dp / 8dp |
| `filter_group_gap` / `filter_padding` | 24dp / 16dp |
| `filter_sheet_radius` / `filter_sheet_max_ratio` | 12dp / 0.60 |
| `filter_title` / `filter_group_title` / `filter_chip_text` | 20sp 600 / 16sp 600 / 14sp 500 |
| `filter_background` / `filter_chip_selected` / `filter_chip_stroke` | `#FAF9F6` / `#DFE8F5` / `#14213D` |
| `filter_active` / `filter_transition` | `#C9A227` / 180ms |

| ID | Quy tắc |
|---|---|
| FILTER-01 | Mở từ nút Filter tích hợp trong Search Bar. |
| FILTER-02 | OR trong cùng nhóm, AND giữa các nhóm và truy vấn. |
| FILTER-03 | Nhóm không có điều kiện không giới hạn kết quả. |
| FILTER-04 | `draftFilters` độc lập `appliedFilters`. |
| FILTER-05 | Thay đổi draft chỉ cập nhật số kết quả dự kiến. |
| FILTER-06 | Áp dụng mới cập nhật trạng thái lọc Canvas một lần. |
| FILTER-07 | Back/đóng khi chưa áp dụng hủy draft. |
| FILTER-08 | Xóa tất cả trong panel chỉ xóa draft; áp dụng để ghi nhận. |
| FILTER-09 | Xóa nhanh bộ lọc đã áp dụng giữ nguyên search query. |
| FILTER-10 | Compact Summary chỉ xuất hiện khi có bộ lọc áp dụng. |
| FILTER-11 | Summary hiển thị số điều kiện/kết quả; chạm mở lại bộ lọc. |
| FILTER-12 | Ngoài kết quả dùng opacity 28%, không xóa khỏi dataset. |
| FILTER-13 | Không thêm Selection mới từ đối tượng ngoài kết quả. |
| FILTER-14 | Giữ Selection hiện có, ghi nhãn ngoài kết quả, cho phép bỏ chọn. |
| FILTER-15 | Không reset viewport hoặc thay đổi dữ liệu nghiệp vụ/graph. |
| FILTER-16 | Hiển thị phản hồi rõ khi không có kết quả. |
| FILTER-17 | Giữ applied và draft hợp lệ khi xoay. |
| FILTER-18 | Sheet hỗ trợ cuộn, kích thước chữ hệ thống và TalkBack. |
| FILTER-19 | Dùng dữ liệu local, không gọi API. |

## 9. Canvas & Level of Detail (T06.05)

Một Custom View Java `SpatialMapView` vẽ tất cả đối tượng. Data/model tách khỏi renderer; không tạo Android View cho từng gian hàng. World Space lưu geometry, Screen Space phục vụ vẽ nhãn và điều khiển.

### 9.1. Render Layers

| Lớp (dưới → trên) | Nội dung |
|---|---|
| 1 | Nền Canvas |
| 2 | Cấu trúc không gian, tường, hành lang |
| 3 | Phân khu |
| 4 | Geometry địa điểm + semantic fill/stroke |
| 5 | Nhãn, icon loại, trạng thái bổ sung |
| 6 | Route Overlay |
| 7 | Focus và tương tác |

### 9.2. Hybrid LOD

Zoom tương đối với fit mặc định 1×; min 0.8×, max 8×. Mức dưới đây là ngưỡng danh nghĩa; áp dụng hysteresis ±10% quanh mỗi ngưỡng và kiểm tra đủ không gian hiển thị.

| LOD | Relative Zoom | Nội dung |
|---|---|---|
| 0 | Dưới 1.5× | Tổng quan, geometry, phân khu và nhãn chính |
| 1 | 1.5× đến dưới 2.5× | Thêm mã địa điểm khi đủ chỗ |
| 2 | 2.5× đến dưới 4× | Icon, trạng thái, tên ngắn nếu vừa |
| 3 | Từ 4× | Tên đầy đủ nếu vừa, icon và trạng thái |

Ưu tiên Focus/Route → Selected → Registered → lối vào/tiện ích → phân khu → gian hàng thường. Tránh chồng nhãn; fallback tên đầy đủ → tên ngắn → mã → geometry. Không đổi hitbox theo LOD. Screen-space labels giữ kích thước chữ ổn định khi zoom.

| Token | Giá trị |
|---|---|
| `map_zoom_min` / `map_zoom_max` / `map_zoom_fit` | 0.8 / 8 / 1 |
| `map_lod_hysteresis` | 10% |
| `map_double_tap_zoom` | 2× |
| `map_hall_label` / `map_zone_label` | 16sp 700 / 14sp 600 |
| `map_name_label` / `map_code_label` | 12sp 500 / 12sp 600 |
| `map_facility_label` / `map_walkway_label` | 11sp 500 / 10sp 400 |
| `map_background` / `map_walkway` / `map_zone` / `map_wall` | `#FAF9F6` / `#FFFFFF` / `#E8E2D6` / `#334155` |
| `map_wall_stroke` / `map_place_stroke` / `map_selected_stroke` | 1.5dp / 1dp / 2dp |
| `map_focus_stroke` / `map_focus_dash` / `map_focus_dash_gap` | 2dp / 6dp / 4dp |
| `map_place_radius` / `map_label_padding` | 0dp / 4dp |
| `map_icon_size` / `map_label_collision_gap` / `map_fit_padding` | 16dp / 4dp / 16dp |
| `map_filtered_alpha` | 28% |
| `map_focus_duration` / `map_reset_duration` | 300ms / 350ms |

### 9.3. Tương tác và hiệu năng

| ID | Quy tắc |
|---|---|
| CANVAS-01 | Một Canvas, nhiều lớp logic, tách dữ liệu và vẽ. |
| CANVAS-02 | Pan một ngón tay, có giới hạn. |
| CANVAS-03 | Pinch quanh centroid, clamp zoom. |
| CANVAS-04 | Double tap zoom 2× quanh điểm chạm. |
| CANVAS-05 | Single tap hit-test bằng nghịch đảo transform. |
| CANVAS-06 | Không dùng long press hoặc rotate gesture. |
| CANVAS-07 | Focus độc lập Selection; giữ màu trạng thái. |
| CANVAS-08 | Hit-test đúng sau pan/zoom và gần biên. |
| CANVAS-09 | Fit/Reset giữ dữ liệu nghiệp vụ. |
| CANVAS-10 | LOD 4 mức, hysteresis ±10%. |
| CANVAS-11 | Nhãn/icon screen-space, kiểm tra đủ chỗ và va chạm. |
| CANVAS-12 | Ưu tiên nhãn tương tác, fallback theo mức chi tiết. |
| CANVAS-13 | Hitbox geometry không đổi theo LOD. |
| CANVAS-14 | Bounding box + viewport culling; không vẽ ngoài vùng nhìn cần thiết. |
| CANVAS-15 | Cache Paint, Path, Typeface và tài nguyên. |
| CANVAS-16 | Không cấp phát nặng, đọc file hoặc tính đường đi trong onDraw. |
| CANVAS-17 | Chỉ invalidate khi dữ liệu/viewport/animation thay đổi. |
| CANVAS-18 | Hardware acceleration; mục tiêu 60 FPS trên thiết bị tham chiếu, chưa đo. |
| CANVAS-19 | Viewport tạm thời xử lý cục bộ trong gesture, commit khi kết thúc. |
| CANVAS-20 | Hủy animation focus/reset khi gesture mới bắt đầu. |
| CANVAS-21 | Focus/Locate xét vùng bản đồ không bị overlay che. |
| CANVAS-22 | Không thay đổi graph khi lọc hoặc đổi LOD. |
| CANVAS-23 | Giữ trạng thái khi xoay; không redraw khi idle. |
| CANVAS-24 | Hỗ trợ giảm chuyển động và accessibility node ảo. |

Công thức tọa độ: `screen = world * scale + translation`; hit-test: `world = (screen - translation) / scale`. Khi pinch từ centroid `C0` sang `C1`, giữ `w = (C0 - t0) / s0`, tính `s1 = clamp(s0 * zoomFactor)`, `t1 = C1 - w * s1`, sau đó clamp pan.

### 9.4. Adaptive Zone Visualization — đồng bộ baseline T07/T08

`MapPresentationState.displayMode` mặc định `STATUS`. Cùng một geometry, VisitorState, DiscoveryState và RouteState được dùng cho hai mode; `SetMapDisplayMode` chỉ đổi projection, không đổi matched IDs, filter hoặc nghiệp vụ.

| Zone | A | B | C | D | H | M | L | S |
|---|---|---|---|---|---|---|---|---|
| Zone Overview Color | #DCE9EF | #E4E8D9 | #E7E0F2 | #F2E5D4 | #F2E0D4 | #E3DEF0 | #DCEFF2 | #E8E2D6 |

- STATUS tại LOD 0: Zone Overview Color và nhãn phân khu ưu tiên; vẫn giữ dấu hiệu selected/registered/unavailable/focus/route.
- STATUS tại LOD 1–3: Neutral Zone Underlay `#E8E2D6` alpha 35%, viền nét đứt `#94A3B8` 1dp, nhãn Navy 14sp/600; place dùng semantic fill hiện có.
- ZONE ở mọi LOD: fill place/zone theo overviewColor, giữ trạng thái bằng semantic border, icon/check/ticket/ban và thông tin sheet. Legend giải thích riêng màu zone và trạng thái; màu zone không thay brand palette.
- Quick Zone Selector nằm dưới Search Bar, cuộn ngang: Tất cả, A/B/C/D/H/M/L/S. Một chip cập nhật singleton `DiscoveryState.appliedFilters.zoneIds`; Tất cả chỉ xóa nhóm zone. Multi-select qua Filter Sheet dùng OR và phản ánh các chip tương ứng. Giữ query/type/status, không tạo filter state thứ hai, không reset viewport. Mở filter clone applied mới vào draft; chưa Apply thì draft không tác động Canvas. Quick selector không hoạt động xuyên modal.
- Control đổi STATUS/ZONE nằm trong Legend truy cập từ Map Controls; giữ bốn nhóm/năm nút đã duyệt, không thêm nút nổi. Legend Không gian hiển thị bảng màu zone và loại địa điểm; Trạng thái giải thích semantic border/icon trong ZONE.
- Ngoài kết quả giữ alpha 28%; Active Route không dim. Facility có capability selectable được Add để tham quan/lập tuyến, giữ fill NOT_APPLICABLE và selected overlay, không có đăng ký hoặc số suất. Filter SELECTED dựa membership, kể cả facility.
- Guard Add: ID hợp lệ, selectable, match applied query/filter, chưa selected/REGISTERED; registrable phải AVAILABLE. Remove luôn được phép từ list. Clear/Undo kiểm tra lại ID/guard/revision, không ghi đè thao tác mới, không phục hồi mục đã đăng ký hoặc không khả dụng.
- Confirm đăng ký kiểm tra lại điều kiện/token; cập nhật registration và remove Selection trong một snapshot. Favorite/Focus/Route độc lập; hủy không tự add lại. Draft/Active Route độc lập, chỉ publish tuyến hoàn chỉnh; lỗi giữ active cũ, requestRevision và datasetRevision chặn callback cũ.

## 10. Map Controls (T06.06)

Bốn nhóm, năm nút theo thứ tự: Fullscreen; Zoom In/Out (gộp nhóm); Legend; Reset. Không dùng menu trung gian hoặc chừa một cột bố cục riêng. Mặc định cạnh phải, chuyển ngang khi thiếu chiều cao.

| Token | Giá trị |
|---|---|
| `control_visual_size` / `control_icon_size` | 24dp / 16dp |
| `control_touch_target` / `control_touch_stride` | Tối thiểu 48dp / 48dp, không chồng lấn |
| `control_radius` / `control_end_margin` / `control_sheet_gap` | 4dp / 8dp / 12dp |
| `control_background` / `control_icon` / `control_border` | `#FFFFFF` / `#14213D` / `#E8E2D6` |
| `control_border_width` / `control_elevation` | 0.5dp / 1dp |
| `control_disabled_alpha` | 38% |
| `control_zoom_step` | 1.25× |
| `control_zoom_duration` / `control_fullscreen_duration` / `control_reset_duration` | 150ms / 250ms / 350ms |

<img src="wireframes/pure-map.png" alt="Pure Map Mode, giữ tuyến đường và nút thoát" width="360">

| ID | Quy tắc |
|---|---|
| CTRL-01 | Bốn nhóm điều khiển trực tiếp, năm nút. |
| CTRL-02 | Full-bleed Canvas + floating overlay, không chừa cột. |
| CTRL-03 | Pure Map Mode ẩn công cụ, search, Quick Zone Selector, personal và sheet; giữ tuyến và nút thoát. |
| CTRL-04 | Thoát Pure Map Mode khôi phục ngữ cảnh hợp lệ. |
| CTRL-05 | Chạm địa điểm trong Pure Map thoát Pure Map và mở Quick Preview; không tự thêm Selection. |
| CTRL-06 | Reset chỉ đặt lại viewport fit 1×, animate 350ms. |
| CTRL-07 | Zoom ± theo bước nhân/chia 1.25 quanh tâm vùng bản đồ khả dụng. |
| CTRL-08 | Tuân thủ min/max zoom và LOD. |
| CTRL-09 | Vô hiệu hóa nút zoom tại giới hạn tương ứng. |
| CTRL-10 | Vị trí động theo sheet, tránh search/insets. |
| CTRL-11 | Chuyển ngang khi chiều cao không đủ. |
| CTRL-12 | Không truyền sự kiện điều khiển xuyên xuống Canvas. |
| CTRL-13 | Legend mở Context-aware Bottom Sheet. |
| CTRL-14 | Vùng chạm 48dp không chồng nhau; giữ visual 24dp. |
| CTRL-15 | Nhãn TalkBack cho từng nút. |
| CTRL-16 | Tôn trọng thiết lập giảm chuyển động. |
| CTRL-17 | Không thay đổi Selection, Favorite, Registration, Route. |
| CTRL-18 | Thích ứng Portrait, Landscape và insets; Back đóng nội dung trước khi thoát Pure Map. |

## 11. Legend & Event Information (T06.07)

### 11.1. Legend – Tabbed Adaptive Grid

Mỗi phân mục một tab, nội dung dàn ngang. Chiều cao tự thích ứng, thông thường tối đa 40% vùng khả dụng; tiêu đề/tab cố định, nội dung cuộn. Portrait thường 2 cột; Landscape 3–4 cột nếu đủ chiều rộng thực tế, giảm số cột khi cần. Tab mặc định Trạng thái, tab Chỉ đường chỉ có khi tồn tại lộ trình.

| Trạng thái | Tương tác |
|---|---|
| <img src="wireframes/legend-status.png" alt="Legend trạng thái" width="310"> | <img src="wireframes/legend-interaction.png" alt="Legend tương tác" width="310"> |

| Không gian | Chỉ đường |
|---|---|
| <img src="wireframes/legend-space.png" alt="Legend không gian" width="310"> | <img src="wireframes/legend-route.png" alt="Legend chỉ đường" width="310"> |

Nội dung tab: Trạng thái (Khả dụng, Đã chọn, Đã đăng ký, Không khả dụng, Tiện ích); Tương tác (Đang xem, Yêu thích, Ngoài kết quả); Không gian (ký hiệu loại địa điểm thực tế trong dataset); Chỉ đường (tuyến, xuất phát, điểm đến, thứ tự điểm dừng). CANCELLED chỉ hiển thị trong chi tiết, không là màu nền Canvas.

| Token | Giá trị |
|---|---|
| `legend_max_height_ratio` | 0.40 |
| `legend_tab_height` / `legend_tab_text` | 48dp / 12sp 500 |
| `legend_indicator_height` / `legend_indicator_color` | 2dp / `#14213D` |
| `legend_swatch_size` / `legend_icon_size` / `legend_item_min_height` | 20dp / 18dp / 28dp |
| `legend_column_gap` / `legend_row_gap` | 8dp / 8dp |
| `legend_sheet_padding` / `legend_sheet_radius` | 16dp / 12dp |
| `legend_background` | `#FFFFFF` |
| `legend_tab_transition` / `legend_height_transition` / `legend_sheet_transition` | 150ms / 180ms / 250ms |

| ID | Quy tắc |
|---|---|
| LEG-01–05 | Mở từ Map Controls; tái sử dụng một sheet; mỗi nhóm một tab, adaptive grid; dynamic height tối đa 40% thông thường. |
| LEG-06–08 | Mặc định Trạng thái; Chỉ đường chỉ khi có Active Route (nếu mất route, về Trạng thái); ký hiệu theo dataset và ngữ cảnh. |
| LEG-09–11 | Cùng semantic tokens với Canvas; không chỉ dựa màu; không phải bộ lọc. |
| LEG-12–13 | Không thay viewport, Selection, Favorite, Registration, Route khi mở/chuyển/đóng. |
| LEG-14–16 | Lưu previous sheet context; khi đóng khôi phục nội dung, tab và expansion nếu hợp lệ; nếu không có nội dung, về mini/hidden theo trạng thái hiện tại. |
| LEG-17–19 | Chạm địa điểm khác chuyển sang thông tin mới; vùng trống tắt Focus nhưng giữ Legend; pan/zoom/reset không đóng Legend. |
| LEG-20–23 | Tiêu đề/tab cố định; một sheet; hỗ trợ Back, TalkBack, giảm chuyển động, offline và xoay màn hình. |

### 11.2. Event Information – Dedicated Screen

Truy cập Explore → Personal Space → Thông tin sự kiện. Standard Information: banner, tên, thời gian, địa điểm, giới thiệu, đơn vị tổ chức, loại không gian, website chính thức. Metadata local JSON; số liệu dẫn xuất từ dataset; link website mở bên ngoài. Không có nút riêng thường trực trên Canvas, không yêu cầu login và không làm mất Explore state.

<img src="wireframes/event-information.png" alt="Màn hình thông tin sự kiện" width="360">

Metadata, hình ảnh, tên đơn vị tổ chức và URL cần đối chiếu nguồn chính thức tại T07; không dùng giá trị minh họa trong ảnh như dữ liệu đã xác thực.

## 12. Bottom Sheet (T06.08)

**Single Context-aware Bottom Sheet + Dual-tab Selection + Progressive Disclosure.** Place Explorer có hai tab `Thông tin` và `Đã chọn (N)`; dấu `+` riêng cạnh tab Đã chọn. Focus (đang xem) khác Selection (đã chọn). Tại mọi thời điểm chỉ một sheet.

| Quick Preview – Chạm | Expanded Details – Kéo lên |
|---|---|
| <img src="wireframes/explore-portrait.png" alt="Thông tin nhanh" width="310"> | <img src="wireframes/bottom-sheet-expanded.png" alt="Thông tin chi tiết" width="310"> |

| Tab Đã chọn | Combined Mini Sheet (khi có lộ trình) |
|---|---|
| <img src="wireframes/selected-places.png" alt="Danh sách đã chọn" width="310"> | <img src="wireframes/combined-mini-sheet.png" alt="Thanh thu gọn lựa chọn và lộ trình" width="310"> |

| Trạng thái | Hành vi |
|---|---|
| HIDDEN | Không có nội dung hoặc dữ liệu cần Mini Sheet. |
| MINI | Thanh thu gọn theo nội dung; Đã chọn, Lộ trình hoặc cả hai. |
| COLLAPSED | Quick Preview, dynamic height tối đa 30% thông thường. |
| EXPANDED | Expanded Details, dynamic height tối đa 60% thông thường, nội dung cuộn. |

Thông tin nhanh: tên, mã, loại, trạng thái, Favorite, Chỉ đường và Đăng ký nếu áp dụng. Chi tiết bổ sung ảnh, mô tả, khu vực, đơn vị, giờ, số chỗ còn lại nếu có dữ liệu. Tiện ích không hiển thị nút đăng ký hoặc trường suất. Không tự điền dữ liệu chưa có.

| Token | Giá trị |
|---|---|
| `sheet_background` / `sheet_radius` / `sheet_elevation` | `#FFFFFF` / 12dp / 8dp |
| `sheet_padding` / `sheet_content_gap` | 16dp / 12dp |
| `sheet_handle_width` / `sheet_handle_height` / `sheet_handle_color` | 32dp / 4dp / `#94A3B8` |
| `sheet_tab_height` / `sheet_tab_indicator_height` / `sheet_tab_text` | 48dp / 2dp / 14sp 500 |
| `sheet_add_icon_size` / `sheet_touch_target` | 20dp / 48dp |
| `sheet_collapsed_max_ratio` / `sheet_expanded_max_ratio` | 0.30 / 0.60 |
| `sheet_list_item_min_height` / `sheet_action_button_height` | 56dp / 48dp |
| `sheet_transition_duration` / `sheet_tab_transition_duration` | 250ms / 150ms |

| ID | Quy tắc |
|---|---|
| BS-01–03 | Một sheet; hidden mặc định khi không có nội dung/lựa chọn/route; hai tab Place Explorer. |
| BS-04–06 | Chạm chỉ focus; địa điểm mới mở Quick Preview; kéo lên để xem chi tiết. |
| BS-07–09 | Add chủ động, không trùng; giữ tab và chiều cao; chỉ thêm đối tượng đủ điều kiện. |
| BS-10–12 | Đóng thông tin giữ Selection; tắt Focus không bỏ chọn; vùng trống, chạm lại đối tượng hoặc đóng Place Explorer tắt Focus. |
| BS-13–15 | Locate định vị giữ tab Đã chọn; Remove đồng bộ Canvas; Clear All xóa ngay + Snackbar Hoàn tác. |
| BS-16–17 | Mini Sheet khi còn dữ liệu và không có nội dung khác; ẩn trong Pure Map. |
| BS-18–19 | Tạo lộ trình nhiều điểm từ 2 lựa chọn; không tự tạo khi Add. |
| BS-20–23 | Không che hết bản đồ, hỗ trợ cuộn; tab cố định; hành động chính dễ truy cập. |
| BS-24–25 | Context restoration nếu hợp lệ; giữ trạng thái khi xoay. |
| BS-26–30 | Không touch-through; TalkBack/font scale/reduced motion/IME/insets; không tự đổi viewport khi chuyển tab hoặc đổi chiều cao. |
| BS-31 | Focus, Selection, Favorite, Registration và Route có ý nghĩa độc lập, tuân thủ ràng buộc nghiệp vụ. |

Vuốt lên mở rộng; vuốt xuống thu gọn, tiếp tục xuống đóng thông tin (về Mini nếu còn dữ liệu). Cuộn nội dung không tự đổi tab; chuyển tab bằng chạm, không vuốt ngang. Back thu gọn/đóng nội dung theo ngữ cảnh; nội dung tạm thời như Legend, Filter khôi phục previous context hợp lệ. Nút đóng, kéo handle và vùng bản đồ có xử lý gesture riêng. Dùng `BottomSheetBehavior` cho một container duy nhất.

## 13. Registration & Favorite Actions (T06.09)

**Contextual Actions + Synchronized State.** Icon yêu thích cạnh tên; Chỉ đường là hành động phụ, Đăng ký là hành động chính ở Quick Preview và Expanded Details. Yêu thích One-tap Toggle, tim viền khi chưa lưu, tim đầy màu `#9D174D` khi đã lưu. Icon Canvas hiển thị theo LOD, không thay semantic fill. Đăng ký và hủy đều dùng Material AlertDialog xác nhận. Snackbar phản hồi kèm hành động phù hợp; không tự chuyển màn hình hoặc thu gọn sheet sau thành công.

| Xác nhận đăng ký | Xác nhận hủy |
|---|---|
| <img src="wireframes/registration.png" alt="Material AlertDialog đăng ký" width="310"> | <img src="wireframes/cancel-registration.png" alt="Material AlertDialog hủy đăng ký" width="310"> |

| Trạng thái | Hành động đăng ký |
|---|---|
| Khả dụng / đã chọn | Đăng ký |
| REGISTERED | Hủy đăng ký |
| Hết chỗ / đóng đăng ký | Vô hiệu hóa, nêu lý do |
| CANCELLED | Đăng ký lại nếu đủ điều kiện |
| Tiện ích | Không hiển thị đăng ký |

Guest-first; không yêu cầu họ tên, email, số điện thoại. Đăng ký chỉ là mô phỏng trong phiên. `RegistrationStatus = NONE, REGISTERED, CANCELLED`; Availability độc lập (`AVAILABLE`, `UNAVAILABLE`, `NOT_APPLICABLE`). Nguồn sự thật `VisitorState.registrationStatusById: Map<String, RegistrationStatus>`; registeredIds dẫn xuất. Remaining slots = initial slots − 1 nếu REGISTERED, nếu không bằng initial slots. Đăng ký thành công cập nhật registration và loại địa điểm khỏi Selection một cách nguyên tử, không tự thêm lại khi hủy. Favorite/Route không đổi. Registered có thể là điểm dừng Route thông qua Route Planner.

| Token | Giá trị |
|---|---|
| `favorite_icon_size` / `favorite_touch_target` / `favorite_map_icon_size` | 24dp / 48dp / 12dp |
| `favorite_active_color` / `favorite_inactive_color` / `favorite_animation` | `#9D174D` / `#334155` / 150ms |
| `registration_button_height` / `registration_button_radius` / `registration_button_text_size` | 48dp / 4dp / 14sp |
| `registration_button_background` / `registration_button_text_color` | `#14213D` / `#FFFFFF` |
| `registered_status_color` / `cancel_registration_color` | `#795B10` / `#991B1B` |
| `dialog_corner_radius` / `dialog_padding` / `dialog_title_size` / `dialog_body_size` | 8dp / 24dp / 20sp / 14sp |
| `snackbar_background` / `snackbar_text_color` / `snackbar_action_color` | `#334155` / `#FFFFFF` / `#F8EDCB` |
| `snackbar_feedback_duration` / `snackbar_undo_duration` | 3500ms / 5000ms (tôn trọng accessibility timeout) |
| `disabled_button_alpha` | 38% |

| ID | Quy tắc |
|---|---|
| FAV-01–04 | One-tap Toggle, mọi địa điểm tương tác kể cả không khả dụng/tiện ích; không trùng, không đổi fill. |
| FAV-05–08 | Đồng bộ ngay Personal Space, không đổi Focus/Selection/Registration/Route; icon theo LOD; thao tác từ sheet và Personal Space. |
| FAV-09–11 | Giữ khi xoay, offline; bỏ yêu thích hỗ trợ Hoàn tác. |
| REG-01–03 | Đăng ký từng địa điểm, không login/PII; nút chỉ khi hỗ trợ đăng ký. |
| REG-04–06 | Kiểm tra điều kiện trước dialog và khi xác nhận, chống đăng ký trùng. |
| REG-07–09 | Giảm/trả đúng một chỗ, không âm hoặc vượt sức chứa ban đầu. |
| REG-10–13 | Đăng ký lại nếu đủ điều kiện; không tự chọn lại sau hủy; giữ Favorite và Route. |
| REG-14–18 | Giữ sheet/focus/expansion, đồng bộ Canvas/Personal Space, phản hồi lỗi, giữ khi xoay, mock/offline. |
| REG-19–22 | Material AlertDialog xác nhận đăng ký và hủy; đăng ký thành công loại khỏi Selection; không tự chuyển màn hình; Snackbar phản hồi. |

Snackbar đặt trên sheet, tránh che công cụ và hành động; thêm yêu thích/đăng ký có thể kèm Xem, bỏ yêu thích kèm Hoàn tác, hủy đăng ký thông báo kết quả. Hoàn tác phải kiểm tra trạng thái hiện hành, không phục hồi Selection trái ràng buộc hoặc vượt dữ liệu đã thay đổi.

## 14. Contextual Routing (T06.10)

**Map-first Routing + Multi-stop Route Planner** dùng Single Context-aware Bottom Sheet. Chỉ đường một điểm từ Thông tin; nhiều điểm từ Đã chọn (ít nhất 2); từ My Places định vị/chỉ đường dùng chung Route Planner. Điểm xuất phát chỉ là lối vào hoặc địa điểm hợp lệ, không chạm vị trí tùy ý và không tự suy ra vị trí hiện tại.

| Route Planner | Route Overview |
|---|---|
| <img src="wireframes/route-planner.png" alt="Thiết lập lộ trình nhiều điểm" width="310"> | <img src="wireframes/route-overview.png" alt="Lộ trình đang hoạt động" width="310"> |

<img src="wireframes/combined-mini-sheet.png" alt="Combined Mini Sheet truy cập lựa chọn và lộ trình" width="360">

Thứ tự mặc định theo thứ tự Selection, cho phép Drag & Drop kết hợp nút lên/xuống; thêm/xóa điểm dừng, không trùng và không trùng điểm xuất phát. Khi đã có Active Route, nút Chỉ đường cho chọn thêm vào lộ trình hoặc tạo mới. Chỉnh sửa draft không xóa tuyến đang hoạt động; cập nhật chỉ khi tính thành công. Kết thúc dùng Material AlertDialog xác nhận; không theo dõi đã ghé, không GPS hay Internet.

### 14.1. Navigation Graph và tính toán

NavigationGraph có 222 node, 253 edge trọng số dương và 230 access point theo T07. `DijkstraSolver` + PriorityQueue tính đường trên graph; `AccessPointOptimizer` dùng Layered Dynamic Programming tối ưu chuỗi cửa cho thứ tự điểm dừng cố định. `RoutingEngine` điều phối; `RouteAssembler` ghép edge/connector đúng hướng, giữ liên tục và kiểm tra tổng khoảng cách. Không đổi thứ tự người dùng, không đi xuyên vật cản, không công bố tuyến thiếu chặng. Hiển thị “Khoảng cách ước tính theo mặt bằng mô phỏng”; không hiển thị ETA hoặc khoảng cách đo đạc thật.

`RouteDraft(originId, orderedStopIds)` độc lập `RouteState.activeRoute: RouteResult?` (Active Route). Tính bằng ExecutorService, revision guard tránh kết quả cũ; trạng thái IDLE/CALCULATING/SUCCESS/NO_PATH/ERROR. Nếu thất bại giữ tuyến cũ, báo rõ; nếu thành công hiển thị Route Overlay và Fit Route trong vùng bản đồ không bị che, tuân thủ min/max zoom và pan bounds.

### 14.2. Route Overlay và Mini Sheet

Route vẽ trên geometry dưới Focus; line/marker/icon kích thước screen-space. Đường xanh có halo trắng, origin Navy, marker Gold đánh số, mũi tên hướng đi, ký hiệu cờ ở điểm cuối. Không thay màu nghiệp vụ địa điểm. Khi lọc, đăng ký/hủy, pan/zoom hoặc reset, giữ route. Pure Map giữ đường, ẩn mini. Combined Mini Sheet có hai vùng ngang khi Selection và Route cùng tồn tại, không tạo sheet thứ hai. Khi đang xem nội dung khác, mini tạm ẩn; khi đóng, hiển thị theo dữ liệu còn lại.

| Token | Giá trị |
|---|---|
| `route_line_color` / `route_line_width` | `#2563EB` / 3dp |
| `route_line_outline_color` / `route_line_outline_width` | `#FFFFFF` / 5dp |
| `route_origin_color` / `route_origin_size` | `#14213D` / 14dp |
| `route_stop_background` / `route_stop_border_color` / `route_stop_size` | `#C9A227` / `#795B10` / 20dp |
| `route_stop_text` / `route_direction_arrow_size` | 12sp 700 / 12dp |
| `route_list_item_min_height` / `route_touch_target` | 56dp / 48dp |
| `route_planner_max_height` / `route_overview_collapsed_max_height` / `route_overview_expanded_max_height` | 60% / 30% / 60% |
| `route_animation_duration` | 300ms |

| ID | Quy tắc |
|---|---|
| RT-01–04 | Single/multi-stop, chủ động chọn lối vào hoặc địa điểm có liên kết graph. |
| RT-05–09 | Không trùng stop/origin; thứ tự thêm mặc định; drag/drop + nút lên/xuống; thêm/xóa. |
| RT-10–12 | Selection độc lập Route; Registered được thêm vào route; khả năng tiếp cận quyết định tính hợp lệ, không phụ thuộc đăng ký. |
| RT-13–15 | Dijkstra + PriorityQueue và Layered DP tối ưu Access Point theo thứ tự cố định, không xuyên vật cản, thông báo no path. |
| RT-16–19 | Draft độc lập active; chỉ thay khi thành công; một active route; background calculation + revision guard. |
| RT-20–25 | Giữ route khi search/filter/reset/registration/rotation; kết thúc không xóa dữ liệu khác; Legend route theo active; không bịa khoảng cách. |
| RT-26–29 | Một sheet; Pure Map giữ tuyến; TalkBack/reduced motion; không GPS. |
| RT-30–36 | Combined Mini Sheet; thêm hoặc tạo mới theo ngữ cảnh; Fit Route khi thành công; xác nhận kết thúc; không theo dõi tiến độ; offline; không tự tối ưu thứ tự. |

## 15. Personal Space (T06.11)

**Personal Visitor Hub – Guest-first**, Compact Dashboard, Guest Header + Statistics. Không tài khoản, đăng nhập, ảnh cá nhân, hồ sơ hoặc thông tin liên hệ. Ba chỉ số Yêu thích/Đã đăng ký/Đã chọn dẫn xuất từ state, đồng thời mở đúng tab My Places. Inline Route Summary ngay Dashboard; xem route về Explore + Fit Route, chỉnh sửa tại Explore, kết thúc có xác nhận. Event Information riêng và Minimal About.

<img src="wireframes/personal-space.png" alt="Compact Dashboard Personal Space" width="360">

### 15.1. My Places – Shared Tabbed Screen

| Yêu thích | Đã đăng ký | Đã chọn |
|---|---|---|
| <img src="wireframes/my-places-favorite.png" alt="My Places yêu thích" width="250"> | <img src="wireframes/my-places-registered.png" alt="My Places đã đăng ký" width="250"> | <img src="wireframes/my-places-selected.png" alt="My Places đã chọn" width="250"> |

Compact Horizontal Card: icon, tên, mã/loại, trạng thái, hành động riêng theo tab; Định vị và Chỉ đường. Chạm nội dung mở Quick Preview trên Explore. Định vị focus và dịch viewport. Chỉ đường dùng Route Planner. Bỏ yêu thích hỗ trợ hoàn tác; hủy đăng ký xác nhận; bỏ chọn đồng bộ Canvas. Không có màn hình chi tiết địa điểm riêng. Search theo code/displayName/shortName (không dấu); Sort theo tên A–Z, mã hoặc thứ tự đã lưu. Sort chỉ tác động dữ liệu hiển thị, không đổi Selection order. Tab đăng ký chỉ hiển thị REGISTERED.

### 15.2. Empty State và Minimal About

| Empty State – Illustration + CTA | Minimal About |
|---|---|
| <img src="wireframes/empty-state.png" alt="Danh sách yêu thích rỗng" width="310"> | <img src="wireframes/about.png" alt="Về Lattice Space" width="310"> |

Danh sách rỗng có minh họa nhỏ, nội dung theo từng tab, nút Khám phá bản đồ. Search không có kết quả có hành động xóa query. Minh họa chính thức lấy unDraw theo Asset System; ảnh trên là wireframe. About chỉ logo, tên, tagline, phiên bản, giới thiệu và lưu ý mô phỏng đồ án; ghi nguồn tài nguyên, giấy phép và mã nguồn trong README/tài liệu dự án.

| Token | Giá trị |
|---|---|
| `personal_background` / `personal_header_background` / `personal_card_background` | `#FAF9F6` / `#14213D` / `#FFFFFF` |
| `personal_card_radius` / `personal_card_elevation` | 8dp / 1dp |
| `personal_screen_padding` / `personal_card_gap` / `personal_section_gap` | 16dp / 12dp / 24dp |
| `personal_avatar_size` / `personal_stat_text_size` / `personal_stat_label_size` / `personal_stat_icon_size` | 40dp / 24sp / 12sp / 20dp |
| `personal_tab_height` / `personal_tab_indicator_height` | 48dp / 2dp |
| `personal_item_icon_container` / `personal_item_icon_size` | 40dp / 20dp |
| `personal_item_title_size` / `personal_item_subtitle_size` / `personal_item_min_height` | 14sp 500 / 12sp / 64dp |
| `personal_touch_target` / `personal_empty_illustration_size` / `personal_transition` | 48dp / tối đa 120dp / 250ms |

| ID | Quy tắc |
|---|---|
| PS-01–06 | Guest-first; không PII; nút Personal Space trên Explore; Compact Dashboard; chỉ số dẫn xuất và truy cập danh sách. |
| PS-07–12 | Ba tab chung; các trạng thái độc lập có ràng buộc; chỉ đăng ký hiệu lực; bỏ yêu thích hoàn tác; hủy xác nhận; bỏ chọn đồng bộ. |
| PS-13–18 | Định vị về Explore, dùng chung Route Planner, không màn hình chi tiết riêng, inline route, sửa tại Explore, kết thúc xác nhận. |
| PS-19–23 | Search không dấu, sort tên/mã/thứ tự lưu, không đổi Selection gốc, card ngang, empty illustration + CTA. |
| PS-24–28 | Event Information riêng, About cơ bản; Back phục hồi Explore; chung EventUiState/ViewModel; không sao chép business state. |
| PS-29–34 | Giữ khi xoay, offline, TalkBack/font scale, Portrait/Landscape, dữ liệu trong phiên, không thu thập/gửi PII. |

## 16. Responsive Layout & High-fidelity UI (T06.12)

**Adaptive Map-first Layout + Full-bleed Canvas.** Dùng Window Size Classes kết hợp không gian cửa sổ thực tế (dp). Compact width dưới 600dp, Medium 600–839dp, Expanded từ 840dp; xét Compact Height dưới 480dp. Không khóa orientation. Không nhân bản Fragment/ViewModel hoặc business logic.

| Portrait | Landscape |
|---|---|
| <img src="wireframes/explore-portrait.png" alt="Portrait: full-width Bottom Sheet" width="300"> | <img src="wireframes/explore-landscape.png" alt="Landscape: End-aligned Bottom Sheet" width="600"> |

### 16.1. Bố cục thích ứng

| Thành phần | Portrait | Landscape |
|---|---|---|
| Canvas | Full-bleed | Full-bleed |
| Search/Personal | Cạnh trên, Personal bên phải | Cạnh trên, Search trái, Personal phải |
| Bottom Sheet | Full-width, bottom | End-aligned bottom overlay, tối đa 45% chiều rộng và 480dp; ưu tiên tối thiểu 280dp nếu đủ không gian |
| Map Controls | Dọc cạnh phải khi đủ chỗ | Dọc hoặc ngang trong vùng chưa bị che |
| Personal Space | Một cột | Hai cột nếu đủ chiều rộng |
| My Places | Một cột | Tăng số cột nếu thẻ đủ không gian |
| Event/About | Nội dung cuộn | Giới hạn chiều rộng đọc, không kéo dài dòng |

Nếu End-aligned không đủ chiều rộng (không thể giữ min width mong muốn và giới hạn 45%), dùng full-width fallback. Không chừa vùng cố định cho overlay. Năm điều khiển cần ít nhất 240dp theo một trục (48dp mỗi nút); không chồng vùng chạm.

### 16.2. Content-aware Adaptive Height

| Nội dung | Giới hạn thông thường |
|---|---|
| Mini | Theo nội dung |
| Quick Preview | 30% |
| Expanded Details | 60% |
| Search Results | 40% |
| Filter | 60% |
| Legend | 40% |
| Route Planner | 60% |
| Route Overview | 30% / 60% |

Tỷ lệ tính trên vùng khả dụng sau insets. Khi màn hình thấp, bố trí gọn và hỗ trợ cuộn trước; Quick Preview có thể vượt 30% ở mức tối thiểu cần thiết nhưng không vượt 60% trong bố cục full-width. End-aligned Landscape tính chiều cao theo vùng an toàn và giữ vùng bản đồ bên trái không bị che. Không giảm font/vùng chạm để ép vừa; giữ bản đồ có vùng tương tác. Mini/Combined Mini Sheet đo theo nội dung, không cố định tỷ lệ. Các nội dung Search/Filter/Legend giữ giới hạn thông thường, áp dụng thích ứng khi cần mà không che hết bản đồ.

### 16.3. Insets và khôi phục viewport

Dùng `WindowInsetsCompat` cho status/navigation bars, display cutout, IME và system gestures. Canvas có thể vẽ sau system bars; điều khiển nằm trong vùng an toàn. Search Results và Route Planner có cuộn khi mở bàn phím. Snackbar tránh điều khiển.

Giữ World-space Center `wc` và Relative Zoom `z`; không sao chép offset pixel cũ. Với `fitScaleNew` và tâm vùng khả dụng `cNew`:

```text
sNew = z * fitScaleNew
tNew = cNew - sNew * wc
```

Clamp theo pan/zoom bounds. Giữ Focus, Selection, Favorite, Registration, Search Query, Applied Filters, draft hợp lệ, Route Draft/Active Route, sheet mode, tab và expansion state về mặt ngữ nghĩa. Focus còn thấy khi điều kiện bố cục cho phép. `ExploreByTouchHelper` cho accessibility node ảo của Canvas, không tạo View từng đối tượng; cung cấp mô tả tên/mã/trạng thái và hành động, hỗ trợ TalkBack, font scale, giảm chuyển động.

### 16.4. Android Layout Resources

```text
res/
├── layout/
│   ├── fragment_explore.xml
│   ├── fragment_personal_space.xml
│   ├── fragment_my_places.xml
│   ├── fragment_event_information.xml
│   └── fragment_about.xml
├── layout-land/
│   ├── fragment_explore.xml
│   └── fragment_personal_space.xml
├── layout-w600dp/
│   └── fragment_personal_space.xml
├── values/ (colors, dimens, styles, themes)
└── values-land/ (dimens)
```

Resource qualifiers cho bố cục cơ bản, runtime cho vùng thực tế, insets, sheet và controls. Cùng ID tương ứng giữa các layout để View Binding hoạt động nhất quán.

| Token | Giá trị |
|---|---|
| `window_medium_width` / `window_expanded_width` / `window_compact_height_threshold` | 600dp / 840dp / 480dp |
| `landscape_sheet_max_width_ratio` / `landscape_sheet_preferred_min_width` / `landscape_sheet_max_width` | 0.45 / 280dp / 480dp |
| `map_controls_touch_stride` | Tối thiểu 48dp |
| `responsive_content_max_width` / `responsive_column_gap` | 720dp / 16dp |
| `responsive_screen_padding` / `responsive_large_screen_padding` | 16dp / 24dp |
| `responsive_layout_transition` / `viewport_restore_duration` | 250ms / 300ms nếu cần animation |

| ID | Quy tắc |
|---|---|
| RSP-01–05 | Portrait/Landscape, không khóa xoay, window size + runtime, full-bleed, không chừa cột controls. |
| RSP-06–10 | End-aligned Landscape, 45% max trong bố cục này, một sheet, còn map, content-aware height. |
| RSP-11–14 | Controls dọc/ngang, touch 48dp không overlap, WindowInsetsCompat, IME. |
| RSP-15–20 | Giữ nghiệp vụ, world center/relative zoom, tính viewport, giữ sheet/tab hợp lệ, không tự xóa focus/selection, không nhân bản VM/logic. |
| RSP-21–27 | Adaptive columns; font scale; không cắt hành động; TalkBack; ExploreByTouchHelper; reduced motion; Design System nhất quán. |

## 17. Kiến trúc trạng thái giao diện

MVVM + Layered Architecture + UDF, Java + XML/Android Views, Activity-scoped `EventViewModel`, LiveData, immutable state, Manual DI. Canvas nhận trạng thái render dẫn xuất, không tự quản lý bản sao nghiệp vụ. UI gửi action; ViewModel/domain xử lý rồi phát state mới. RecyclerView sử dụng DiffUtil; tính toán nặng trên ExecutorService, kết quả về main thread, revision guard. View Binding giải phóng theo lifecycle.

```text
EventUiState (loadStatus, eventData, revision, pendingConfirmation, feedback)
├── VisitorState
│   ├── selectedIds (Set có thứ tự thêm)
│   ├── favoriteIds (Set có thứ tự lưu)
│   └── registrationStatusById (NONE ngầm định)
├── DiscoveryState (queryText, appliedQuery, appliedFilters, draftFilters)
├── MapViewportState (relativeZoom, worldCenter)
├── MapPresentationState (displayMode: STATUS/ZONE, pureMap)
├── BottomSheetState (context, height, tab, focusedPlaceId, previousContext)
└── RouteState
    ├── draft: RouteDraft (originId, orderedStopIds)
    ├── activeRoute: RouteResult?
    ├── status (IDLE/CALCULATING/SUCCESS/NO_PATH/ERROR)
    ├── requestRevision
    └── error
```

State khôi phục khi configuration change trong phiên. Không cam kết lưu dữ liệu qua process death/khởi động lại. `MapRenderState` dẫn xuất semantic colors, filter alpha, focus, favorite, route. `registeredIds` dẫn xuất từ registrationStatusById; `selectedIds` không giao với `registeredIds`. Focus chỉ thuộc BottomSheetState; DiscoveryState không sở hữu Focus. Pixel transform/LOD tạm thời thuộc renderer/controller, không lưu bản sao business state. Undo và thay đổi trạng thái phải tuân thủ ràng buộc này. Không tự sửa route khi người dùng bỏ chọn, bỏ yêu thích, hủy đăng ký hay đổi bộ lọc.

## 18. Acceptance Checklist

Tiêu chí kiểm tra triển khai (chưa thực hiện kiểm thử Android):

- [ ] Portrait và Landscape hiển thị đầy đủ, Canvas không bị che hết.
- [ ] Map Controls có vùng chạm 48dp, không chồng lấn, không touch-through.
- [ ] Search tránh system bars/cutout; IME không che hành động quan trọng.
- [ ] Quick Preview, Expanded Details, Mini Sheet và context restoration đúng.
- [ ] Giữ Focus, Selection, Favorite, Registration khi xoay.
- [ ] Giữ search/filter, Route Draft/Active Route, tab và ngữ cảnh hợp lệ khi xoay.
- [ ] Hit-test chính xác sau pan/pinch/rotation, kiểm tra vùng sát biên.
- [ ] Filter/Search đúng số kết quả; empty state; không thêm lựa chọn ngoài kết quả.
- [ ] Legend đúng màu/ký hiệu, tab Chỉ đường theo Active Route.
- [ ] Đăng ký/hủy đúng một suất, chống lặp, đồng bộ Personal Space.
- [ ] Multi-stop đúng thứ tự, không xuyên vật cản, xử lý no path, fit route.
- [ ] Pure Map, reset viewport và zoom limit đúng, không xóa nghiệp vụ.
- [ ] Font scale lớn không cắt hành động; TalkBack và reduced motion hoạt động.
- [ ] Màu, typography, spacing nhất quán; dùng tài nguyên chính thức đã kiểm chứng.
- [ ] Không crash/ANR trong các ca kiểm thử; đo frame time, idle redraw và memory theo T05.

| Kích thước cửa sổ tham chiếu (dp) | Mục đích |
|---|---|
| 320 × 568 | Điện thoại nhỏ |
| 360 × 640 | Portrait |
| 412 × 915 | Điện thoại lớn |
| 640 × 360 | Landscape nhỏ |
| 915 × 412 | Landscape lớn |
| 600 × 960 | Tablet Portrait |
| 960 × 600 | Tablet Landscape |

Kiểm tra font scale 1.0, 1.3, 2.0; gesture navigation và ba nút; mở/đóng IME; xoay liên tục; 150–250 đối tượng khi dataset hợp lệ. Mục tiêu 60 FPS là mục tiêu thiết kế, không phải kết quả benchmark.

### 18.1. Wireframe còn cần cập nhật (ảnh chưa thay đổi ở T09.02)

Toàn bộ 24 PNG giữ nguyên byte; chưa tuyên bố hình ảnh đã đồng bộ baseline 226 hoặc state T08.

| Hình trong `wireframes/` | Phần cần cập nhật/đối chiếu khi sửa hình |
|---|---|
| `explore-idle.png`, `explore-portrait.png`, `explore-landscape.png` | Quick Zone Selector, mode, baseline 226 và Adaptive Zone Visualization theo LOD |
| `pure-map.png` | Ẩn selector/mode control, giữ Active Route; tap thoát Pure Map để focus |
| `search-results.png`, `filter.png` | Search ba trường, applied/draft cùng Quick Zone Selector và count dẫn xuất |
| `legend-status.png`, `legend-space.png`, `legend-interaction.png`, `legend-route.png` | Mode STATUS/ZONE, zone palette/neutral underlay, facility selected overlay và ký hiệu route |
| `bottom-sheet-expanded.png`, `selected-places.png`, `combined-mini-sheet.png`, `my-places-selected.png` | Facility selectable, Focus/Selection độc lập và atomic registration |
| `route-planner.png`, `route-overview.png` | Origin/stop unique, mô phỏng khoảng cách, active/draft và Access Point tối ưu theo thứ tự |
| `registration.png`, `cancel-registration.png`, `personal-space.png`, `my-places-registered.png`, `my-places-favorite.png` | Đối chiếu count, guard, Favorite/Registration độc lập theo dataset/state mới |
| `event-information.png`, `empty-state.png`, `about.png` | Đối chiếu metadata mock, số liệu dẫn xuất và nội dung minh họa; không dùng ảnh làm nguồn nghiệp vụ |

## 19. References

- [T02 Requirements](../planning/02-requirements.md), [T03 Product Scope](../planning/03-product-scope.md), [T04 Technology Stack](../planning/04-technology-stack.md), [T05 Architecture](../architecture/05-architecture.md), [T07 Map Design](../architecture/07-map-design.md), [T08 Data & State](../architecture/08-data-state-design.md) và đề thi giữa kỳ CNTN2024.
- T03/T05 cần đồng bộ các quyết định T06 đã duyệt: nguồn mặt bằng, Information Architecture năm Fragment, selection tường minh, single/combined sheet, origin chỉ lối vào hoặc địa điểm, responsive viewport. Tài liệu này không tự sửa các file task trước.
- [Material Design 3](https://m3.material.io/)
- [Window size classes](https://developer.android.com/develop/ui/compose/layouts/adaptive/use-window-size-classes) (tham khảo khái niệm kích thước cửa sổ; triển khai Java + Views).
- [Edge-to-edge với Views](https://developer.android.com/develop/ui/views/layout/edge-to-edge)
- [ExploreByTouchHelper](https://developer.android.com/reference/androidx/customview/widget/ExploreByTouchHelper)
- [Android adaptive icons](https://developer.android.com/develop/ui/views/launch/icon_design_adaptive)
- [Material Symbols](https://fonts.google.com/icons), [Pictogrammers MDI](https://pictogrammers.com/library/mdi/), [unDraw](https://undraw.co/illustrations), [unDraw license](https://undraw.co/license), [Plus Jakarta Sans](https://fonts.google.com/specimen/Plus+Jakarta+Sans).
- Bảng nhận diện đã duyệt: `brand-identity.png`.
- Hình minh họa màn hình: `wireframes/`.
