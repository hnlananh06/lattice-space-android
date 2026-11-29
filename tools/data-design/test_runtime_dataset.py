from pathlib import Path
import tempfile,subprocess,json,hashlib,sys,unittest,copy
from jsonschema import Draft202012Validator,FormatChecker
ROOT=Path(__file__).resolve().parents[2];SCRIPT=ROOT/'tools/data-design/build_runtime_dataset.py';DESIGN=ROOT/'docs/architecture/data-state-design'
LAYOUT=json.loads((ROOT/'tools/data-design/runtime-layout-v1.0.4.json').read_text())
def revised_floor():
 value=json.loads((DESIGN/'fixtures/floor-plan.json').read_text())
 for group in ('places','zoneRegions'):
  for item in value[group]:item.update(copy.deepcopy(LAYOUT[group].get(item['id'],{})))
 value['zoneRegions'].extend(copy.deepcopy(LAYOUT.get('addedZoneRegions',[])))
 return value
class RuntimeDatasetTest(unittest.TestCase):
 def test_generation_contract_and_determinism(self):
  before={str(p):hashlib.sha256(p.read_bytes()).hexdigest() for p in DESIGN.rglob('*') if p.is_file()}
  with tempfile.TemporaryDirectory() as d:
   output=Path(d)/'runtime'
   subprocess.run([sys.executable,str(SCRIPT),'--output',str(output)],check=True,capture_output=True)
   first={p.name:p.read_bytes() for p in output.iterdir()};self.assertEqual(len(first),5)
   for p in output.glob('*.json'):
    schema=json.loads((DESIGN/'json-schema'/(p.stem+'.schema.json')).read_text());Draft202012Validator(schema,format_checker=FormatChecker()).validate(json.loads(p.read_text()))
   manifest=json.loads(first['dataset-manifest.json']);self.assertEqual(manifest['status'],'RUNTIME_MOCK')
   for n,h in manifest['fileSha256'].items():self.assertEqual(hashlib.sha256(first[n]).hexdigest(),h)
   floor=json.loads(first['floor-plan.json']);original=revised_floor()
   for k in original:
    if k!='revision':self.assertEqual(floor[k],original[k])
   graph=json.loads(first['navigation-graph.json']);oldGraph=json.loads((DESIGN/'fixtures/navigation-graph.json').read_text())
   for k in oldGraph:
    if k!='revision':self.assertEqual(graph[k],oldGraph[k])
   details=json.loads(first['place-details.json']);configs=[d['registrationConfig'] for d in details['details'] if d['registrationConfig'] is not None]
   self.assertEqual(len(floor['places']),226);self.assertEqual(len(configs),217);self.assertTrue(any(c['registrationOpen'] and c['initialAvailableSlots']==1 for c in configs));self.assertTrue(any(c['initialAvailableSlots']==0 for c in configs));self.assertTrue(any(not c['registrationOpen'] for c in configs));self.assertTrue(details['exhibitors'])
   subprocess.run([sys.executable,str(SCRIPT),'--output',str(output)],check=True,capture_output=True);self.assertEqual(first,{p.name:p.read_bytes() for p in output.iterdir()})
  self.assertEqual(before,{str(p):hashlib.sha256(p.read_bytes()).hexdigest() for p in DESIGN.rglob('*') if p.is_file()})
 def test_spatial_shapes_and_ids_match_baseline_plus_authorized_delta(self):
  from shapely.geometry import Polygon,Point,box,shape,LineString
  baseline=json.loads((ROOT/'docs/architecture/map-design/spatial-candidate.json').read_text())
  floor=json.loads((ROOT/'app/src/main/assets/data/floor-plan.json').read_text());graph=json.loads((ROOT/'app/src/main/assets/data/navigation-graph.json').read_text())
  def geom(g):
   if g['type']=='RECTANGLE':return box(g['x'],g['y'],g['x']+g['width'],g['y']+g['height'])
   if g['type']=='POINT':return Point(g['point']['x'],g['point']['y'])
   if g['type']=='POLYGON':return Polygon([(p['x'],p['y']) for p in g['outerRing']],[[(p['x'],p['y']) for p in h] for h in g['holes']])
   return LineString([(p['x'],p['y']) for p in g['points']])
  def original_geom(g):
   if g['type']=='RECTANGLE':return geom(g)
   if g['type']=='POINT':return Point(g['x'],g['y'])
   if g['type']=='POLYGON':return Polygon([(p['x'],p['y']) for p in g['vertices']])
   return shape(g)
  originals={p['id']:p for p in baseline['places']}
  self.assertEqual(set(originals),{p['id'] for p in floor['places']})
  footprints=[]
  for p in floor['places']:
   old=originals[p['id']];g=geom(p['geometry']);self.assertTrue(g.is_valid);self.assertTrue(g.equals(original_geom(old['geometry'])),p['id'])
   if p['geometry']['type']!='POINT':footprints.append(g)
  self.assertTrue(all(a.intersection(b).area<1e-8 for i,a in enumerate(footprints) for b in footprints[i+1:]))
  regions={p['id']:p for p in baseline['zoneRegions']}
  expected_regions={p['id']:p for p in revised_floor()['zoneRegions']}
  for r in floor['zoneRegions']:
   g=geom(r['geometry']);old=geom(expected_regions[r['id']]['geometry']);self.assertTrue(g.is_valid and g.equals(old),r['id']);self.assertEqual(len(g.interiors),len(old.interiors))
  def open_ring(points):
   values=[(p['x'],p['y']) if isinstance(p,dict) else tuple(p) for p in points]
   return values[:-1] if values[0]==values[-1] else values
  def same_directed_ring(a,b):
   a,b=open_ring(a),open_ring(b);return len(a)==len(b) and any(a==b[i:]+b[:i] for i in range(len(b)))
  for region in floor['zoneRegions']:
   expected=expected_regions[region['id']]['geometry'];old=[expected['outerRing']]+expected['holes'];g=region['geometry']
   self.assertTrue(same_directed_ring(old[0],g['outerRing']))
   self.assertEqual(len(old)-1,len(g['holes']))
   for a,b in zip(old[1:],g['holes']):self.assertTrue(same_directed_ring(a,b))
  original_ids=json.loads((ROOT/'docs/architecture/map-design/id-manifest-snapshot.json').read_text())['places']
  old_code_by_id={v:k for k,v in original_ids.items()}
  revised_ids=dict(original_ids)
  for pid,delta in LAYOUT['places'].items():revised_ids.pop(old_code_by_id[pid])
  for pid,delta in LAYOUT['places'].items():revised_ids[delta['code']]=pid
  self.assertEqual({p['code']:p['id'] for p in floor['places']},revised_ids)
  for name in ['edges','accessPoints']:
   originals={p['id']:p for p in baseline[name]};self.assertEqual(set(originals),{p['id'] for p in graph[name]})
   for value in graph[name]:
    old=originals[value['id']]
    for key in ['fromNodeId','toNodeId','type','weight','bidirectional'] if name=='edges' else ['placeId','accessNodeId','connectorId','length']:self.assertEqual(value[key],old[key])
    key='geometry' if name=='edges' else 'connector';self.assertEqual([(p['x'],p['y']) for p in value[key]['points']],[tuple(p) for p in old[key]])
  nodes={n['id']:n for n in baseline['nodes']}
  for node in graph['nodes']:self.assertEqual(node['point'],{'x':nodes[node['id']]['x'],'y':nodes[node['id']]['y']});self.assertEqual(node['roles'],nodes[node['id']]['roles'])
  defs=json.loads((DESIGN/'json-schema/event.schema.json').read_text())['$defs']
  self.assertTrue(all(json.loads(p.read_text())['$defs']==defs for p in (DESIGN/'json-schema').glob('*.json')))
  self.assertEqual(len(graph['nodes']),222);self.assertEqual(len(graph['edges']),253);self.assertEqual(len(graph['accessPoints']),230)
 def test_revised_partition_covers_free_floor_without_cross_zone_overlap(self):
  from shapely.geometry import Polygon,box
  from shapely.ops import unary_union
  floor=json.loads((ROOT/'app/src/main/assets/data/floor-plan.json').read_text())
  def geom(g):
   if g['type']=='RECTANGLE':return box(g['x'],g['y'],g['x']+g['width'],g['y']+g['height'])
   return Polygon([(p['x'],p['y']) for p in g['outerRing']], [[(p['x'],p['y']) for p in h] for h in g['holes']])
  zones={z['id']:unary_union([geom(r['geometry']) for r in floor['zoneRegions'] if r['zoneId']==z['id']]) for z in floor['zones']}
  area=geom(floor['boundary']);restricted=unary_union([geom(o['geometry']) for o in floor['obstacles']]);coverage=unary_union(list(zones.values()))
  self.assertLess(area.difference(coverage.union(restricted)).area,1e-7,'Unassigned white floor')
  self.assertLess(coverage.difference(area).area,1e-7)
  self.assertLess(coverage.intersection(restricted).area,1e-7)
  for i,a in enumerate(zones.values()):
   self.assertTrue(a.is_valid)
   for b in list(zones.values())[i+1:]:self.assertLess(a.intersection(b).area,1e-7)
  for p in floor['places']:
   if p['geometry']['type']=='RECTANGLE':self.assertLess(geom(p['geometry']).difference(zones[p['zoneId']]).area,1e-7,p['id'])
 def test_h_block_and_main_m_d_boundary_are_rectilinear(self):
  from shapely.geometry import Polygon,box,LineString
  from shapely.ops import unary_union
  f=json.loads((ROOT/'app/src/main/assets/data/floor-plan.json').read_text())
  def zone(z):return unary_union([Polygon([(p['x'],p['y']) for p in r['geometry']['outerRing']], [[(p['x'],p['y']) for p in h] for h in r['geometry']['holes']]) for r in f['zoneRegions'] if r['zoneId']==z])
  self.assertTrue(zone('zone_h').equals(box(78,0,125.25,23.4)))
  shared=zone('zone_m').boundary.intersection(zone('zone_d').boundary).intersection(box(125.25,0,163.5,30))
  self.assertTrue(shared.equals(LineString([(125.25,23.4),(158.25,23.4)])),shared.wkt)
 def test_generator_refuses_protected_output(self):
  r=subprocess.run([sys.executable,str(SCRIPT),'--output',str(DESIGN/'fixtures')],capture_output=True,text=True)
  self.assertNotEqual(r.returncode,0);self.assertIn('only app/src/main/assets/data',r.stderr)
if __name__=='__main__':unittest.main(verbosity=2)
