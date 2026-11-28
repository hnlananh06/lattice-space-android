# T08 design fixture tooling

Python 3.10+; Graphviz `dot` for diagrams. Run in repository root with T07 baseline at `docs/architecture/map-design/spatial-candidate.json`.

```bash
python -m pip install -r tools/data-design/requirements.txt
python tools/data-design/build_fixture.py docs/architecture/map-design/spatial-candidate.json
python tools/data-design/verify_design.py docs/architecture/map-design/spatial-candidate.json
python tools/data-design/render_diagrams.py
```

`build_fixture.py` creates five JSON Schema v1.0.0 files and five illustrative JSON payloads in `docs/architecture/data-state-design/fixtures`. It does not modify the input. Manifest records SHA-256 of input bytes and four output payloads. `verify_design.py` validates structural schemas, cross references, counts, geometric conversion, basic graph invariants, and a few Python reference state rules; exits nonzero on failure. `render_diagrams.py` renders DOT/SVG/PNG. These are design tools, not app dependencies. Fixture status DESIGN_FIXTURE; do not ship as runtime assets. Check source reuse rights before public distribution. Geometry, ID and graph source are from T07; business attributes are deterministic mock values only.
