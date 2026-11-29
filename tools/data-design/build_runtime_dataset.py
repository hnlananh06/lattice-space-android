#!/usr/bin/env python3
"""Build reviewed runtime data from verified T08 sources and an owner-approved layout revision.

No randomness, clock, baseline generation or design-source writes. Existing accepted
place/zone names are retained except the explicit reviewed layout delta. All organizations and business content are fictional.
"""
import argparse
import copy
import hashlib
import json
from pathlib import Path
import tempfile
import os

ROOT = Path(__file__).resolve().parents[2]
DESIGN = ROOT / 'docs/architecture/data-state-design/fixtures'
BASELINE = ROOT / 'docs/architecture/map-design/spatial-candidate.json'
NAMES = ('event', 'floor-plan', 'place-details', 'navigation-graph')
LAYOUT = ROOT / 'tools/data-design/runtime-layout-v1.0.4.json'
REVISION = '1.0.4'


def digest(data):
    return hashlib.sha256(data).hexdigest()


def generate(output):
    output = output.resolve()
    if output.is_relative_to(ROOT) and output != ROOT / 'app/src/main/assets/data':
        raise ValueError('Inside repository, only app/src/main/assets/data is writable')
    manifest = json.loads((DESIGN / 'dataset-manifest.json').read_text())
    if manifest['status'] != 'DESIGN_FIXTURE' or digest(BASELINE.read_bytes()) != manifest['baselineSha256']:
        raise ValueError('Unverified design baseline/provenance')
    source = {}
    for name in NAMES:
        raw = (DESIGN / (name + '.json')).read_bytes()
        if digest(raw) != manifest['fileSha256'][name + '.json']:
            raise ValueError('Design fixture payload hash mismatch: ' + name)
        source[name] = json.loads(raw)
        source[name]['revision'] = REVISION
    # Explicit owner-authorized delta; historical fixtures/IDs/physical footprints stay intact.
    layout = json.loads(LAYOUT.read_text())
    if layout['revision'] != REVISION:
        raise ValueError('Layout revision mismatch')
    for group in ('places', 'zoneRegions'):
        pending = dict(layout[group])
        for value in source['floor-plan'][group]:
            value.update(pending.pop(value['id'], {}))
        if pending:
            raise ValueError('Layout references unknown stable IDs')
    existing_region_ids = {r['id'] for r in source['floor-plan']['zoneRegions']}
    for region in layout.get('addedZoneRegions', []):
        if region['id'] in existing_region_ids:
            raise ValueError('Duplicate added region ID')
        existing_region_ids.add(region['id'])
        source['floor-plan']['zoneRegions'].append(copy.deepcopy(region))
    event = source['event']
    event.update(name='Lattice Space — Triển lãm kết nối giả lập 2026',
                 description='Sự kiện và mọi đơn vị trưng bày đều là dữ liệu mô phỏng phục vụ đồ án; không đại diện tổ chức hoặc sự kiện có thật.',
                 organizerName='Nhóm tổ chức giả lập Lattice Space',
                 venueName='Không gian triển lãm mô phỏng Lattice Space',
                 venueAddress='Địa điểm giả lập trong đồ án, không phải địa chỉ thực tế',
                 startDate='2026-12-01', endDate='2026-12-03', timeZoneId='Asia/Ho_Chi_Minh',
                 bannerAssetPath=None, websiteUrl=None, mock=True)
    business = source['place-details']
    business['exhibitors'] = [dict(id=f'exh_{i:04d}', name=f'Nhóm trưng bày giả lập {zone}',
                                  industry=industry, description='Đơn vị mô phỏng phục vụ đồ án; không phải doanh nghiệp có thật.',
                                  logoAssetPath=None, websiteUrl=None)
                               for i, (zone, industry) in enumerate(zip('ABCD', ('Công nghệ', 'Giáo dục và nghiên cứu', 'Sáng tạo', 'Doanh nghiệp')), 1)]
    places = {p['id']: p for p in source['floor-plan']['places']}
    capacities = {'BOOTH': 10, 'CONFERENCE': 60, 'MEETING': 12, 'DEMONSTRATION': 20}
    for detail in business['details']:
        place = places[detail['placeId']]
        detail.update(description=f"{place['displayName']} — không gian tham quan giả lập thuộc phân khu {place['code'][0]}. Nội dung chỉ phục vụ kiểm thử đồ án.",
                      exhibitorId=f"exh_{'ABCD'.index(place['code'][0])+1:04d}" if place['type'] == 'BOOTH' else None,
                      imageAssetPath=None, tags=[place['type'], place['code'][0], 'MÔ_PHỎNG'],
                      openingHours=None if place['type'] == 'FACILITY' else {'opensAt': '09:00', 'closesAt': '17:00'})
        if not place['capabilities']['registrable']:
            detail['registrationConfig'] = None
            continue
        n = int(place['id'].split('_')[1])
        capacity = capacities[place['type']]
        opened = n % 17 != 0
        slots = 0 if opened and n % 19 == 0 else 1 if n % 13 == 0 else capacity
        detail['registrationConfig'] = dict(registrationOpen=opened, totalCapacity=capacity,
                                             initialAvailableSlots=slots,
                                             unavailableReason='Đăng ký mô phỏng đã đóng.' if not opened else 'Hết suất mô phỏng.' if slots == 0 else None)
    payload = {name + '.json': (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + '\n').encode('utf-8')
               for name, value in source.items()}
    manifest = copy.deepcopy(manifest)
    manifest['counts']['zoneRegions'] = len(source['floor-plan']['zoneRegions'])
    manifest.update(status='RUNTIME_MOCK', revision=REVISION,
                    fileSha256={name: digest(value) for name, value in payload.items()})
    payload['dataset-manifest.json'] = (json.dumps(manifest, ensure_ascii=False, indent=2, allow_nan=False) + '\n').encode('utf-8')
    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix='.runtime-mock-', dir=output.parent) as staging:
        for name, raw in payload.items():
            (Path(staging) / name).write_bytes(raw)
        output.mkdir(exist_ok=True)
        # Publish manifest last; a mixed/incomplete generation cannot pass hashes.
        for name in (*[n + '.json' for n in NAMES], 'dataset-manifest.json'):
            os.replace(Path(staging) / name, output / name)
    return manifest


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--output', type=Path, default=ROOT / 'app/src/main/assets/data')
    result = generate(parser.parse_args().output)
    print(json.dumps({'status': result['status'], 'revision': result['revision'], 'counts': result['counts']}, ensure_ascii=False))
