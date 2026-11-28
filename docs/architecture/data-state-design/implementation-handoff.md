# T08 Implementation Handoff

Goal: triển khai đúng đặc tả `../08-data-state-design.md` khi task tương ứng được phép bắt đầu. Java + XML + Android Views, Material Components, AndroidX ViewModel + LiveData, Gson, JUnit4/Espresso. Chưa có code Android trong T08. Thực thi theo dependency Trello; không tự commit/push/move task. Nhánh thực tế theo yêu cầu người dùng là main.

| Task | Files/area | Contract / test first |
|---|---|---|
| T09 | `app/build.gradle`, `app/src/main`, packages, `AGENTS.md` nếu duyệt | Setup JDK/SDK/AGP đã chốt phiên bản; clone/build/run; không cài dependency chưa cần |
| T10.1 | `domain/model/{event,spatial,geometry,place,exhibitor,registration,navigation}` | `EventData`, immutable model constructors/getters; test defensive copy, enum type/subtype, finite coords, null/slot bounds |
| T10.2 | `app/src/main/assets/data`, `data/{dto,source,mapper,validator,repository}` | `EventRepository.load(): EventData` hoặc typed error; map 5 files schema v1; fixture phải được chuyển thành RUNTIME_MOCK sau review nội dung; test valid/invalid join, hashes, missing/bad files, duplicate IDs, bad geometry |
| T11.1 | `application/state`, `application/action`, `application/viewmodel`, `domain/service/RegistrationService`, `AvailabilityResolver` | `EventViewModel.dispatch(UiAction)`, `LiveData<EventUiState>`; `RegistrationService` pure transition; test register once, duplicate, cancel closed/full, re-register, selection removed atomically, favorite unchanged |
| T11.2 | `DiscoveryEngine`, application projection | `DiscoveryResult` derived from query/filter/visitor; test accent/đ, OR/AND, draft vs apply, quick zone preserve other groups, facility selected overlay |
| T14 | `ui/map/ViewportController`, pure coordinate helpers | world→view/inverse, finite scale, pan clamp, centroid anchoring, fit/recreate; JUnit test round-trip and bounds, instrument gesture later |
| T12 and later UI | `ui/map/SpatialMapView`, renderer, bottom sheet controllers, adapters | one Canvas; route overlay, LOD, semantic vs zone mode, no idle redraw; instrument touch and rotation |
| Routing task | `domain/service/{RoutingEngine,DijkstraSolver,AccessPointOptimizer,RouteAssembler}` + RouteState | `RouteRequest → RouteResult/error`; oracle vs shortest path, DP vs exhaustive, same access at intermediate stop, no path and stale revision; off UI thread |

## Implementation order for each unit

- Write failing JUnit4 tests for the exact invariant / expected behavior in T08-AC01–16; run and record observed failure (not merely anticipated).
- Implement the smallest pure Java contract and keep Android dependencies out of domain; rerun tests. Once T09 build environment exists, use `./gradlew :app:testDebugUnitTest` (actual module/variant may be verified then).
- Add integration/instrumentation after repository/state/UI are connected; `./gradlew :app:connectedDebugAndroidTest` only with real device/emulator; record device/build and results. Test fixture copy/mutation, malformed JSON, invalid ID, unavailable slot, cancel while closed, stale request and rotation.
- Review changed files against T08 and T03/T06/T07 mapping; do not reinterpret spec silently; rerun affected tests/build. Obtain user approval before commit/push/transition.

## Review focus

1. Dataset integrity: never publish partial or mismatched revision, reject design-only manifest in runtime.
2. Boundary hit: holes, near-wall ambiguity, marker zero connector, transformations with sheet/rotation.
3. State race: stale confirmation and route/search callbacks, duplicate dispatch, undo after intervening action.
4. Discovery vs selection: outside filter retained, no new add, facility selected overlay, clear zone retains other filters.
5. Lifecycle: view recreated does not recreate VisitorState, no duplicate confirmation, no stale viewport animation, no UI-thread routing.

Commands above are implementation targets, not results from T08; no Gradle build or device run has been performed here.
