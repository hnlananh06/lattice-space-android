# T08 – Design validation report

## Actual execution

**36/36 checks passed** on the normalized T07 design fixture. Python/jsonschema 4.26.0/Shapely 2.1.2; not Android runtime validation.

Baseline SHA-256: `bb3ab98115c8e86fe7c4af281d013a741532a1a71d8bac6a917c717d445fa2c2`.

| Metric | Value |
|---|---:|
| places | 226 |
| zones | 8 |
| zoneRegions | 18 |
| walkways | 17 |
| nodes | 222 |
| edges | 253 |
| accessPoints | 230 |
| AVAILABLE (synthetic fixture) | 171 |
| FULL (synthetic fixture) | 19 |
| ONE_SLOT (synthetic fixture) | 14 |
| CLOSED (synthetic fixture) | 13 |

| Check | Actual result |
|---|---|
| Schema event | PASS |
| Schema floor-plan | PASS |
| Schema place-details | PASS |
| Schema navigation-graph | PASS |
| Schema dataset-manifest | PASS |
| Baseline SHA-256 matches | PASS |
| Manifest payload hashes | PASS |
| Shared dataset/version/revision | PASS |
| Counts and type distribution | PASS |
| Unique global IDs and codes | PASS |
| Exact place conversion preserves source fields | PASS |
| Exact zone and region conversion | PASS |
| Exact other spatial conversion | PASS |
| Exact graph conversion | PASS |
| Type/subtype and zone code | PASS |
| Business join exactly one per place | PASS |
| Registration capability/config consistency | PASS |
| Capacity invariants and reason | PASS |
| Fixture covers open, full, closed, one slot | PASS |
| Access reverse references | PASS |
| Geometry validity and anchors | PASS |
| Preserve non-overlap of footprints | PASS |
| Preserve zone containment | PASS |
| Edge endpoint, positive length, walkable | PASS |
| Connector endpoints, length, zero marker exception | PASS |
| Graph connected | PASS |
| Reject unknown field | PASS |
| Reject bad date | PASS |
| Reject bad subtype | PASS |
| Reject facility registrable | PASS |
| Reject negative edge weight | PASS |
| Reject missing required detail | PASS |
| Reference rule: register once, duplicate no change | PASS |
| Reference rule: cancel once, re-register | PASS |
| Reference rule: closed/full/facility reject registration; cancel closed | PASS |
| Reference rule: normalization | PASS |

## Limitations

- Tests execute structural schema checks, exact normalization, reference/count/capacity checks, selected geometry and graph invariants, and small Python examples of registration/search rules. They do not test Java implementation, full state reducer, device rendering, gesture, route algorithm performance, Dijkstra/DP against oracle, or physical accessibility.
- T07 source-derived geometry preserved; rights to publish derivative data remain unverified. Detailed wall/corridor/door modeling remains a T07 limitation.
- Fixture event dates, exhibitor details, capacities and closed/full cases are synthetic validation inputs, not final runtime content. T10 builds RUNTIME_MOCK, T11 implements state.
- Upstream T03/T05/T06 files were read, not overwritten; cross-document-sync.md lists required synchronization.
- No commit, push, Trello move or Android build was performed.

Reproduce from repository root using commands in [tools/data-design](../../../tools/data-design/README.md).
