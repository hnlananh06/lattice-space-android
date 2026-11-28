# Data Dictionary – T08

Các bảng JSON dưới đây sinh từ schema v1.0.0. `required` chỉ nói field phải hiện diện; nullable được biểu diễn bằng null. Quan hệ và bất biến liên tệp xem tài liệu chính. Kiểu Java: string → String, number → double, integer → int, boolean → boolean, array → immutable List/Set; date/time map LocalDate/LocalTime, enum theo tên. DTO tách domain.

## point

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `x` | `number` | Yes | See schema / invariants |
| `y` | `number` | Yes | See schema / invariants |

## rectangle

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `type` | `'RECTANGLE'` | Yes | See schema / invariants |
| `x` | `number` | Yes | See schema / invariants |
| `y` | `number` | Yes | See schema / invariants |
| `width` | `number` | Yes | exclusiveMinimum=0 |
| `height` | `number` | Yes | exclusiveMinimum=0 |

## polygon

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `type` | `'POLYGON'` | Yes | See schema / invariants |
| `outerRing` | `List<point>` | Yes | minItems=3, uniqueItems=True |
| `holes` | `List<List<point>>` | Yes | minItems=0 |

## pointGeometry

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `type` | `'POINT'` | Yes | See schema / invariants |
| `point` | `point` | Yes | See schema / invariants |

## polyline

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `type` | `'POLYLINE'` | Yes | See schema / invariants |
| `points` | `List<point>` | Yes | minItems=2 |

## capabilities

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `searchable` | `boolean` | Yes | See schema / invariants |
| `selectable` | `boolean` | Yes | See schema / invariants |
| `favoritable` | `boolean` | Yes | See schema / invariants |
| `registrable` | `boolean` | Yes | See schema / invariants |
| `navigable` | `boolean` | Yes | See schema / invariants |

## place

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `id` | `string` | Yes | pattern=^plc_[0-9]{4,}$ |
| `code` | `string` | Yes | pattern=^([ABCD][0-9]{3}\|[HMLS][0-9]{2})$ |
| `type` | `BOOTH / CONFERENCE / MEETING / DEMONSTRATION / FACILITY` | Yes | See schema / invariants |
| `subtype` | `EXHIBITION_BOOTH / CONFERENCE_HALL / FORUM / MEETING_ROOM / B2B_MEETING_AREA / LIVE_LAB / DEMO_AREA / ENTRANCE / EXIT / INFORMATION_DESK / REGISTRATION_DESK / RESTROOM / LOUNGE / DINING_AREA` | Yes | See schema / invariants |
| `zoneId` | `string` | Yes | pattern=^zone_[a-z]+$ |
| `displayName` | `string` | Yes | pattern=\S, minLength=1 |
| `shortName` | `string` | Yes | pattern=\S, minLength=1 |
| `geometry` | `placeGeometry` | Yes | See schema / invariants |
| `labelAnchor` | `point` | Yes | See schema / invariants |
| `focusAnchor` | `point` | Yes | See schema / invariants |
| `capabilities` | `capabilities` | Yes | See schema / invariants |
| `accessPointIds` | `List<string>` | Yes | minItems=0, uniqueItems=True |
| `boothClass` | `STANDARD / PREMIUM / ISLAND` | No | See schema / invariants |

## zone

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `id` | `string` | Yes | pattern=^zone_[a-z]+$ |
| `code` | `A / B / C / D / H / M / L / S` | Yes | See schema / invariants |
| `displayName` | `string` | Yes | pattern=\S, minLength=1 |
| `overviewColor` | `string` | Yes | pattern=^#[0-9A-Fa-f]{6}$ |

## region

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `id` | `string` | Yes | pattern=^zrg_[0-9]{4,}$ |
| `zoneId` | `string` | Yes | pattern=^zone_[a-z]+$ |
| `geometry` | `polygon` | Yes | See schema / invariants |

## walkway

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `id` | `string` | Yes | pattern=^wlk_[0-9]{4,}$ |
| `type` | `MAIN_WALKWAY / SECONDARY_WALKWAY / INTERNAL_WALKWAY` | Yes | See schema / invariants |
| `width` | `number` | Yes | exclusiveMinimum=0 |
| `geometry` | `area` | Yes | See schema / invariants |

## obstacle

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `id` | `string` | Yes | pattern=^obs_[0-9]{4,}$ |
| `type` | `RESTRICTED_AREA / COLUMN / BARRIER / FIXTURE` | Yes | See schema / invariants |
| `geometry` | `area` | Yes | See schema / invariants |

## wall

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `id` | `string` | Yes | pattern=^wal_[0-9]{4,}$ |
| `centerline` | `polyline` | Yes | See schema / invariants |
| `thickness` | `number` | Yes | exclusiveMinimum=0 |

## registration

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `registrationOpen` | `boolean` | Yes | See schema / invariants |
| `totalCapacity` | `integer` | Yes | minimum=0 |
| `initialAvailableSlots` | `integer` | Yes | minimum=0 |
| `unavailableReason` | `string / null` | Yes | See schema / invariants |

## openingHours

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `opensAt` | `string` | Yes | pattern=^([01][0-9]\|2[0-3]):[0-5][0-9]$ |
| `closesAt` | `string` | Yes | pattern=^([01][0-9]\|2[0-3]):[0-5][0-9]$ |

## details

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `placeId` | `string` | Yes | pattern=^plc_[0-9]{4,}$ |
| `description` | `string` | Yes | pattern=\S, minLength=1 |
| `exhibitorId` | `string / null` | Yes | See schema / invariants |
| `imageAssetPath` | `string / null` | Yes | See schema / invariants |
| `tags` | `List<string>` | Yes | minItems=0, uniqueItems=True |
| `openingHours` | `openingHours / null` | Yes | See schema / invariants |
| `registrationConfig` | `registration / null` | Yes | See schema / invariants |

## exhibitor

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `id` | `string` | Yes | pattern=^exh_[0-9]{4,}$ |
| `name` | `string` | Yes | pattern=\S, minLength=1 |
| `industry` | `string` | Yes | pattern=\S, minLength=1 |
| `description` | `string` | Yes | pattern=\S, minLength=1 |
| `logoAssetPath` | `string / null` | Yes | See schema / invariants |
| `websiteUrl` | `string / null` | Yes | See schema / invariants |

## node

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `id` | `string` | Yes | pattern=^nod_[0-9]{4,}$ |
| `point` | `point` | Yes | See schema / invariants |
| `roles` | `List<JUNCTION / CORNER / ACCESS / ENTRANCE / EXIT>` | Yes | minItems=1, uniqueItems=True |

## edge

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `id` | `string` | Yes | pattern=^edg_[0-9]{4,}$ |
| `fromNodeId` | `string` | Yes | pattern=^nod_[0-9]{4,}$ |
| `toNodeId` | `string` | Yes | pattern=^nod_[0-9]{4,}$ |
| `type` | `MAIN_WALKWAY / SECONDARY_WALKWAY / INTERNAL_WALKWAY` | Yes | See schema / invariants |
| `geometry` | `polyline` | Yes | See schema / invariants |
| `weight` | `number` | Yes | exclusiveMinimum=0 |
| `bidirectional` | `True` | Yes | See schema / invariants |

## access

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `id` | `string` | Yes | pattern=^ent_[0-9]{4,}$ |
| `placeId` | `string` | Yes | pattern=^plc_[0-9]{4,}$ |
| `point` | `point` | Yes | See schema / invariants |
| `accessNodeId` | `string` | Yes | pattern=^nod_[0-9]{4,}$ |
| `connectorId` | `string` | Yes | pattern=^acc_[0-9]{4,}$ |
| `connector` | `polyline` | Yes | See schema / invariants |
| `length` | `number` | Yes | minimum=0 |

## coordinateSystem

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `type` | `'CARTESIAN_2D'` | Yes | See schema / invariants |
| `origin` | `'TOP_LEFT'` | Yes | See schema / invariants |
| `xDirection` | `'RIGHT'` | Yes | See schema / invariants |
| `yDirection` | `'DOWN'` | Yes | See schema / invariants |
| `unit` | `'METER'` | Yes | See schema / invariants |
| `scaleMode` | `'SIMULATED'` | Yes | See schema / invariants |
| `precision` | `2` | Yes | See schema / invariants |
| `width` | `number` | Yes | exclusiveMinimum=0 |
| `height` | `number` | Yes | exclusiveMinimum=0 |

## event

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `schemaVersion` | `'1.0.0'` | Yes | See schema / invariants |
| `datasetId` | `string` | Yes | pattern=^evt_[0-9]{4,}$ |
| `revision` | `string` | Yes | pattern=^[0-9]+\.[0-9]+\.[0-9]+$ |
| `id` | `string` | Yes | pattern=^evt_[0-9]{4,}$ |
| `name` | `string` | Yes | pattern=\S, minLength=1 |
| `description` | `string` | Yes | pattern=\S, minLength=1 |
| `organizerName` | `string` | Yes | pattern=\S, minLength=1 |
| `venueName` | `string` | Yes | pattern=\S, minLength=1 |
| `venueAddress` | `string` | Yes | pattern=\S, minLength=1 |
| `startDate` | `string` | Yes | format=date |
| `endDate` | `string` | Yes | format=date |
| `timeZoneId` | `string` | Yes | pattern=\S, minLength=1 |
| `bannerAssetPath` | `string / null` | Yes | See schema / invariants |
| `websiteUrl` | `string / null` | Yes | See schema / invariants |
| `mock` | `True` | Yes | See schema / invariants |

## floor-plan

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `schemaVersion` | `'1.0.0'` | Yes | See schema / invariants |
| `datasetId` | `string` | Yes | pattern=^evt_[0-9]{4,}$ |
| `revision` | `string` | Yes | pattern=^[0-9]+\.[0-9]+\.[0-9]+$ |
| `id` | `string` | Yes | pattern=^flr_[0-9]{4,}$ |
| `coordinateSystem` | `coordinateSystem` | Yes | See schema / invariants |
| `boundary` | `polygon` | Yes | See schema / invariants |
| `zones` | `List<zone>` | Yes | minItems=1 |
| `zoneRegions` | `List<region>` | Yes | minItems=1 |
| `places` | `List<place>` | Yes | minItems=150, maxItems=250 |
| `walkways` | `List<walkway>` | Yes | minItems=1 |
| `obstacles` | `List<obstacle>` | Yes | minItems=0 |
| `walls` | `List<wall>` | Yes | minItems=0 |
| `walkableArea` | `polygon` | Yes | See schema / invariants |

## place-details

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `schemaVersion` | `'1.0.0'` | Yes | See schema / invariants |
| `datasetId` | `string` | Yes | pattern=^evt_[0-9]{4,}$ |
| `revision` | `string` | Yes | pattern=^[0-9]+\.[0-9]+\.[0-9]+$ |
| `details` | `List<details>` | Yes | minItems=150 |
| `exhibitors` | `List<exhibitor>` | Yes | minItems=0 |

## navigation-graph

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `schemaVersion` | `'1.0.0'` | Yes | See schema / invariants |
| `datasetId` | `string` | Yes | pattern=^evt_[0-9]{4,}$ |
| `revision` | `string` | Yes | pattern=^[0-9]+\.[0-9]+\.[0-9]+$ |
| `floorId` | `string` | Yes | pattern=^flr_[0-9]{4,}$ |
| `nodes` | `List<node>` | Yes | minItems=1 |
| `edges` | `List<edge>` | Yes | minItems=1 |
| `accessPoints` | `List<access>` | Yes | minItems=1 |

## dataset-manifest

| Field | JSON type / domain mapping | Required | Constraints |
|---|---|:---:|---|
| `schemaVersion` | `'1.0.0'` | Yes | See schema / invariants |
| `datasetId` | `string` | Yes | pattern=^evt_[0-9]{4,}$ |
| `revision` | `string` | Yes | pattern=^[0-9]+\.[0-9]+\.[0-9]+$ |
| `status` | `DESIGN_FIXTURE / RUNTIME_MOCK` | Yes | See schema / invariants |
| `baselineSha256` | `string` | Yes | pattern=^[a-f0-9]{64}$ |
| `sourcePdfSha256` | `string` | Yes | pattern=^[a-f0-9]{64}$ |
| `counts` | `object` | Yes | See schema / invariants |
| `fileSha256` | `object` | Yes | See schema / invariants |

## Application state (not serialized to static assets)

| State / field | Java type | Initial / invariant |
|---|---|---|
| EventUiState.loadStatus | LoadStatus | LOADING |
| EventUiState.eventData | EventData? | null until validated |
| EventUiState.revision | long | monotonic per snapshot |
| EventUiState.pendingConfirmation | PendingConfirmation? | token, kind, placeId; one at a time |
| EventUiState.feedback | UiFeedback? | effect id, typed code, optional placeId/undo token |
| VisitorState.selectedIds | Set<String> (insertion order) | empty, unique, disjoint registered |
| VisitorState.favoriteIds | Set<String> (insertion order) | empty, unique |
| VisitorState.registrationStatusById | Map<String,RegistrationStatus> | empty, NONE implicit; CANCELLED retained |
| DiscoveryState.queryText/appliedQuery | String | empty; debounce 200ms |
| DiscoveryState.appliedFilters | FilterCriteria | empty groups |
| DiscoveryState.draftFilters | FilterCriteria? | null until open |
| FilterCriteria.zoneIds/types/statuses | Set<String>/Set<PlaceType>/Set<FilterStatus> | empty means no restriction |
| MapViewportState.relativeZoom | double | 1, [0.8,8] |
| MapViewportState.worldCenter | WorldPoint | floor midpoint, finite |
| MapPresentationState.displayMode | MapDisplayMode | STATUS |
| MapPresentationState.pureMap | boolean | false |
| BottomSheetState.context/height/tab | SheetContext/SheetHeight/SheetTab | NONE/HIDDEN/INFO |
| BottomSheetState.focusedPlaceId | String? | null |
| BottomSheetState.previousContext | SheetContextSnapshot? | null; UI only |
| RouteState.draft | RouteDraft | no origin, no stops |
| RouteState.activeRoute | RouteResult? | null |
| RouteState.status/error | RouteStatus/RouteError? | IDLE/null |
| RouteState.requestRevision | long | 0, monotonic |
| RouteDraft.originId/orderedStopIds | String?/List<String> | explicit origin, stops distinct |
| RouteRequest.originId/orderedStopIds/requestRevision/datasetRevision | String/List<String>/long/String | immutable valid request |
| RouteLeg.fromPlaceId/toPlaceId/fromAccessId/toAccessId | String | valid refs |
| RouteLeg.orderedEdgeIds/polyline/distance | List<String>/Polyline/double | direction derived, finite distance |
| RouteResult.request/chosenAccessIds/legs/polyline/totalDistance/estimated | RouteRequest/List<String>/List<RouteLeg>/Polyline/double/boolean | complete path, estimated=true |
| MapRenderState | read-only projection | derived visual state, matched IDs, favorite, focus, route, mode, LOD |
| DiscoveryResult.matchedIds/rankedIds | Set<String>/List<String> | unique, count derived |
| Remaining slots / availability / registeredIds | int?/AvailabilityStatus/Set<String> | derived, no separate mutable copy |
