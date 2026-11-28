from pathlib import Path
from collections import Counter, defaultdict, deque
import json, math, heapq, hashlib, itertools
from shapely.geometry import box, Point, LineString, Polygon, mapping
from shapely.ops import unary_union
from shapely import __version__ as shapely_version
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from matplotlib.patches import Polygon as Patch
ROOT=Path(__file__).resolve().parents[2]/"docs/architecture/map-design"
ROOT.mkdir(parents=True,exist_ok=True)
# Coordinates manually traced on the displayed source page (1448 x 1024 reference grid).
# Uniform simulated scale, not a surveyed scale.
S=.15; X0=205; Y0=133
W,H=163.5,102.15
P=lambda x,y:(round((x-X0)*S,2),round((y-Y0)*S,2))
B=lambda x1,y1,x2,y2:box(*P(x1,y1),*P(x2,y2))
L=lambda *pts:LineString([P(*p) for p in pts])
outer=box(0,0,W,H)
restricted=Polygon([P(1260,133),P(1295,133),P(1295,804),P(1166,804),P(1166,303),P(1260,303)])
# Source macro blocks; micro subdivisions are invented. Columns facing left or right aisle.
places=[]; blocks=[]; seq=Counter(); access=[]; lines=[]; walkways=[]
def line(a,b,kind,width):
    g=L(a,b); lines.append((g,kind)); walkways.append((g.buffer(width/2,cap_style=2),kind,width))
# Primary east-west axes and secondary north-south aisles; extra upper strip and entrance spurs.
for y,x1,x2,k,w in [(176,215,725,'SECONDARY_WALKWAY',3.6),(289,248,1245,'MAIN_WALKWAY',5),(464,205,1153,'MAIN_WALKWAY',5.4),(621,248,1153,'SECONDARY_WALKWAY',4),(761,248,1153,'MAIN_WALKWAY',5)]: line((x1,y),(x2,y),k,w)
for x in [248,333,408,500,638,725,811,895,1040,1124]:
    start=176 if x<=725 else (145 if x in [1040,1124] else 289)
    line((x,start),(x,761),'SECONDARY_WALKWAY',3.6)
# Right perimeter narrow aisle endpoints beyond last vertical aisle are not routed south.
for x in [500,1040]:line((x,761),(x,814),'MAIN_WALKWAY',5)
# Additional connections from main corridor endpoints to edge strip access at x=248.
# Every block uses a side facing a pre-existing aisle or horizontal corridor.
def add(z,t,sub,g,ap_specs,name=None,block=None):
    seq[z]+=1; i=len(places)+1; code=f'{z}{seq[z]:03d}' if z in 'ABCD' else f'{z}{seq[z]:02d}'
    pid=f'plc_{i:04d}'; p=g.representative_point();
    names={'A':'Nexa Technology','B':'Nova Research','C':'Forma Innovation','D':'Vertex Industry'}
    display=name or f'{names[z]} {seq[z]:02d}'
    if display.startswith('Quầy đăng ký'):sub='REGISTRATION_DESK'
    if display.startswith('Khu tiếp khách'):sub='LOUNGE'
    geom={'type':'POINT','x':g.x,'y':g.y} if g.geom_type=='Point' else {'type':'RECTANGLE','x':g.bounds[0],'y':g.bounds[1],'width':round(g.bounds[2]-g.bounds[0],2),'height':round(g.bounds[3]-g.bounds[1],2)}
    item={'id':pid,'code':code,'zoneId':'zone_'+z.lower(),'type':t,'subtype':sub,'displayName':display,'shortName':(f'{names[z].split()[0]} {seq[z]:02d}' if t=='BOOTH' else display),'geometry':geom,'labelAnchor':[p.x,p.y],'focusAnchor':[p.x,p.y],'capabilities':{'searchable':True,'selectable':True,'favoritable':True,'registrable':t!='FACILITY','navigable':True},'accessPoints':[]}
    for start,end in ap_specs:
        a={'id':f'ent_{len(access)+1:04d}','placeId':pid,'point':start,'nodePoint':end,'connector':[start,end]}; access.append(a); item['accessPoints'].append(a['id'])
    places.append((item,g,block)); return item

def block(z,rect,cols,rows,axis,targets,typ='BOOTH',sub='EXHIBITION_BOOTH',names=None):
    if typ=='BOOTH' and rows>1: rows=max(1,round(rows*.60))
    x1,y1,x2,y2=rect; bid=f'zrg_{len(blocks)+1:04d}'; blocks.append((bid,z,B(*rect)))
    for r in range(rows):
      for c in range(cols):
        a=x1+(x2-x1)*c/cols; b=x1+(x2-x1)*(c+1)/cols; d=y1+(y2-y1)*r/rows; e=y1+(y2-y1)*(r+1)/rows
        g=B(a,d,b,e); gx1,gy1,gx2,gy2=g.bounds; cx=round((gx1+gx2)/2,2); cy=round((gy1+gy2)/2,2)
        if axis=='x':
            side=0 if c==0 else 1
            if cols==1:side=0
            tx=P(targets[side],Y0)[0]; sx=gx1 if tx<gx1 else gx2
            aps=[((sx,cy),(tx,cy))]
        else:
            ty=P(X0,targets[0])[1]; sy=gy1 if ty<gy1 else gy2
            aps=[((cx,sy),(cx,ty))]
        # Large stand-alone halls may have two different door positions to same aisle.
        if typ=='CONFERENCE' and gx2-gx1>8 and axis=='y':
            aps=[((round(gx1+(gx2-gx1)*f,2),sy),(round(gx1+(gx2-gx1)*f,2),ty)) for f in (.3,.7)]
        add(z,typ,sub,g,aps,names[r*cols+c] if names else None,bid)
# Top strip: public support and mock booth blocks; access south onto the upper cross aisle.
block('S',(205,133,262,161),2,1,'y',[176], 'FACILITY','INFORMATION_DESK',['Quầy thông tin 01','Quầy đăng ký 01'])
for rect,n,z in [((272,133,394,161),5,'A'),((422,133,483,161),3,'A'),((516,133,625,161),4,'B'),((652,133,710,161),2,'B')]:block(z,rect,n,1,'y',[176])
# Top-left clusters: source forum, start-up and pavilion footprints.
for z,rect,c,r,t in [('A',(205,190,233,272),1,4,[248]),('A',(262,190,319,272),2,4,[248,333]),('A',(422,190,483,272),2,4,[408,500]),('B',(516,190,625,272),2,4,[500,638]),('B',(652,190,710,272),2,4,[638,725])]:block(z,rect,c,r,'x',t)
block('H',(347,190,394,272),1,1,'x',[333],'CONFERENCE','FORUM',['Diễn đàn công nghệ'])
block('H',(741,133,1025,272),3,1,'y',[289],'CONFERENCE','CONFERENCE_HALL',['Hội trường trung tâm','Hội trường khoa học','Hội trường đổi mới'])
block('M',(1054,133,1110,272),2,5,'x',[1040,1124],'MEETING','MEETING_ROOM',[f'Phòng họp {i:02d}' for i in range(1,11)])
block('S',(1138,133,1260,272),1,2,'x',[1124],'FACILITY','DINING_AREA',['Khu ăn uống','Khu tiếp khách'])
# Middle bands retain source longitudinal columns and open gaps.
for z,rect,c,r,t in [('A',(205,307,233,445),1,6,[248]),('A',(262,307,319,445),2,6,[248,333]),('A',(347,307,394,445),1,5,[333]),('B',(422,307,483,445),2,6,[408,500]),('B',(516,307,625,445),2,6,[500,638]),('B',(652,307,710,445),2,6,[638,725]),('C',(741,307,797,445),2,6,[725,811]),('C',(825,307,881,445),2,6,[811,895]),('D',(1054,307,1110,445),2,6,[1040,1124]),('D',(1138,307,1166,445),1,6,[1124])]:block(z,rect,c,r,'x',t)
block('S',(918,307,1016,360),1,1,'x',[895],'FACILITY','LOUNGE',['Khu nghỉ VIP'])
block('L',(908,389,1025,445),2,1,'x',[895,1040],'DEMONSTRATION','DEMO_AREA',['Trình diễn AI','Trình diễn đo lường'])
# Lower-middle clusters, source demo/forum area on right.
for z,rect,c,r,t in [('A',(205,483,233,607),1,5,[248]),('A',(262,483,319,607),2,5,[248,333]),('B',(347,483,394,607),1,4,[333]),('B',(422,483,483,607),2,5,[408,500]),('B',(516,483,625,607),2,5,[500,638]),('C',(652,483,710,607),2,5,[638,725]),('C',(741,483,797,607),2,5,[725,811]),('C',(825,483,881,607),2,5,[811,895]),('D',(1138,483,1166,607),1,5,[1124])]:block(z,rect,c,r,t and 'x',t)
block('L',(908,483,1025,532),2,1,'x',[895,1040],'DEMONSTRATION','LIVE_LAB',['Live Lab 01','Live Lab 02'])
block('M',(908,557,966,607),1,2,'x',[895],'MEETING','MEETING_ROOM',['Phòng họp 11','Phòng họp 12'])
block('S',(994,557,1025,607),1,1,'x',[1040],'FACILITY','RESTROOM',['Nhà vệ sinh 01'])
block('D',(1054,483,1110,512),2,1,'x',[1040,1124])
block('H',(1054,541,1110,607),1,1,'x',[1124],'CONFERENCE','FORUM',['Diễn đàn thiết kế'])
# Bottom bands and strip (counts adjustable before approval).
for z,rect,c,r,t in [('A',(205,635,233,744),1,4,[248]),('A',(262,635,319,744),1,3,[248]),('B',(347,635,394,744),1,3,[333]),('B',(422,635,483,744),1,3,[500]),('B',(516,635,625,744),2,3,[500,638]),('C',(652,635,710,744),1,3,[638]),('C',(741,635,797,744),2,4,[725,811]),('C',(825,635,881,744),2,4,[811,895]),('D',(908,635,966,744),1,4,[895]),('D',(994,635,1025,744),1,4,[1040]),('D',(1054,635,1110,744),2,3,[1040,1124]),('D',(1138,635,1166,744),1,4,[1124])]:block(z,rect,c,r,'x',t)
for z,rect,n in [('A',(262,778,441,804),5),('B',(526,778,710,804),5),('C',(741,778,797,804),2),('D',(825,778,1008,804),5),('D',(1092,778,1138,804),2)]:block(z,rect,n,1,'y',[761])
for x,y,name,sub in [(500,814,'Lối vào 01','ENTRANCE'),(1040,814,'Lối vào 02','ENTRANCE'),(205,464,'Lối ra','EXIT')]:
    p=P(x,y); add('S','FACILITY',sub,Point(p),[(p,p)],name)
print('initial count',len(places),Counter(p[0]['type'] for p in places),seq)
# Add one island and one custom L-shaped mock booth in a lower-left source block.
# Each remains within its original allocation; no change to the macro footprint or count.
for index,(item,g,bid) in enumerate(places):
    if item['type']=='BOOTH':
        item['boothClass']='STANDARD' if g.area<=27 else 'PREMIUM'
    if item['code'] not in ('A045','A046'):continue
    x1,y1,x2,y2=g.bounds; cx=round((x1+x2)/2,2);cy=round((y1+y2)/2,2)
    a=next(a for a in access if a['id']==item['accessPoints'][0]); left=a['nodePoint'][0]
    if item['code']=='A045':
        g=box(round(cx-3,2),round(cy-3,2),round(cx+3,2),round(cy+3,2))
        a['point']=(g.bounds[0],cy);a['connector']=[a['point'],a['nodePoint']];a['nodePoint']=(left,cy);a['connector']=[a['point'],a['nodePoint']]
        right=P(333,Y0)[0]; new={'id':f'ent_{len(access)+1:04d}','placeId':item['id'],'point':(g.bounds[2],cy),'nodePoint':(right,cy),'connector':[(g.bounds[2],cy),(right,cy)]};access.append(new);item['accessPoints'].append(new['id']);item['boothClass']='ISLAND'
        item['geometry']={'type':'RECTANGLE','x':g.bounds[0],'y':g.bounds[1],'width':6.,'height':6.}
    else:
        g=Polygon([(x1,y1),(round(x2-2,2),y1),(round(x2-2,2),round(y1+2,2)),(x2,round(y1+2,2)),(x2,y2),(x1,y2)])
        item['geometry']={'type':'POLYGON','vertices':[{'x':x,'y':y} for x,y in list(g.exterior.coords)[:-1]]};item['boothClass']='PREMIUM'
    p=g.representative_point();item['labelAnchor']=[p.x,p.y];item['focusAnchor']=[p.x,p.y];places[index]=(item,g,bid)
# Build graph from centerlines; insert nodes at all access projections.
# Coordinates snapped before noding; each line is straight horizontal/vertical.
base=unary_union([g for g,k in lines]); parts=list(base.geoms) if hasattr(base,'geoms') else [base]
node_ids={}; nodes=[]; edges=[]
def node(p,role=None):
    p=tuple(round(v,2) for v in p)
    if p not in node_ids:
      nid=f'nod_{len(nodes)+1:04d}'; node_ids[p]=nid; nodes.append({'id':nid,'x':p[0],'y':p[1],'roles':[]})
    n=nodes[int(node_ids[p].split('_')[1])-1]
    if role and role not in n['roles']:n['roles'].append(role)
    return node_ids[p]
for a in access:
    a['nodePoint']=tuple(a['nodePoint']); assert base.distance(Point(a['nodePoint']))<1e-7, a
for part in parts:
    xy=list(part.coords)
    for p,q in zip(xy,xy[1:]):
      seg=LineString([p,q]); pts={tuple(p),tuple(q)}
      for a in access:
        ap=a['nodePoint']
        if seg.distance(Point(ap))<1e-7:pts.add(ap)
      ordered=sorted(pts,key=lambda p:seg.project(Point(p)))
      for a,b in zip(ordered,ordered[1:]):
        if a==b:continue
        geom=LineString([a,b]); kind=next(k for g,k in lines if g.distance(geom.interpolate(.5,normalized=True))<1e-7)
        edges.append({'id':f'edg_{len(edges)+1:04d}','fromNodeId':node(a),'toNodeId':node(b),'type':kind,'geometry':[a,b],'weight':geom.length,'bidirectional':True})
for a in access:
    a['accessNodeId']=node(a.pop('nodePoint'),'ACCESS'); a['connectorId']=f'acc_{int(a["id"].split("_")[1]):04d}'; a['length']=math.dist(*a['connector'])
    if a['length']==0:node(a['point'],'ENTRANCE' if a['placeId']!=places[-1][0]['id'] else 'EXIT')
adj=defaultdict(list)
for e in edges:
    adj[e['fromNodeId']].append((e['toNodeId'],e['weight'],e['id']));adj[e['toNodeId']].append((e['fromNodeId'],e['weight'],e['id']))
for n in nodes:
    if len(adj[n['id']])>2:n['roles'].append('JUNCTION')
    if not n['roles']:n['roles'].append('CORNER')
# Facility marker regions clipped within the boundary; zero-area point itself isn't an obstacle.
for item,g,b in places:
    if b is None:blocks.append((f'zrg_{len(blocks)+1:04d}','S',g.buffer(.4,cap_style=3).intersection(outer)))
# Macro zoning: thematic regions follow the source block bands, not individual booth footprints.
# Functional pockets carve out their own areas. Circulation remains independent.
from shapely import set_precision
zone_specs={
'A':[(205,133,408,464),(408,133,500,289),(205,464,333,761),(205,761,484,814)],
'B':[(500,133,725,289),(408,289,725,464),(333,464,638,761),(484,761,725,814)],
'C':[(725,289,895,464),(638,464,895,761),(725,761,811,814)],
'D':[(1040,289,1166,621),(895,621,1166,761),(811,761,1166,814)]}
functional={z:unary_union([g for _,k,g in blocks if k==z]).intersection(outer).difference(restricted) for z in 'HMLS'}
reserved=unary_union(list(functional.values()))
macro={z:unary_union([B(*r) for r in rs]+[g for _,k,g in blocks if k==z]).intersection(outer).difference(restricted).difference(reserved) for z,rs in zone_specs.items()}
macro.update(functional)
# The same stable Place/Node/Edge IDs are kept; zone-region IDs are a new review baseline.
blocks=[]
for z in 'ABCDHMLS':
    g=set_precision(macro[z],.01)
    for part in ([g] if g.geom_type=='Polygon' else g.geoms):
        if part.geom_type=='Polygon' and part.area>0:blocks.append((f'zrg_{len(blocks)+1:04d}',z,part))
footprints=[g for _,g,_ in places if g.geom_type!='Point']; occupied=unary_union(footprints)
# Core corridors are explicit. Connector channels are bounded by the footprint/outer boundary.
core=unary_union([g for g,k,w in walkways]).intersection(outer).difference(restricted)
channels=[]
for a in access:
    if a['length']>0:channels.append(LineString(a['connector']).buffer(.9,cap_style=2))
walkable=unary_union([core,*channels]).intersection(outer).difference(unary_union([occupied,restricted]))
# Round numeric geometry output, without rounding computed distances.
def coords(obj):
    if isinstance(obj,(list,tuple)):return [coords(x) for x in obj]
    if isinstance(obj,float):return round(obj,2)
    return obj

def geo(g):
    m=mapping(g);return {'type':m['type'],'coordinates':coords(m['coordinates'])}
def canonical_ring(ring):
    """Comparison only: ignore cyclic start, retain every directed vertex."""
    if not isinstance(ring, list) or len(ring) < 4 or ring[0] != ring[-1]:
        raise ValueError('Expected a closed polygon ring')
    vertices = tuple(tuple(point) for point in ring[:-1])
    if any(len(point) != 2 for point in vertices):
        raise ValueError('Expected 2D vertices')
    # Do not reverse, sort individual vertices, simplify, snap, or round.
    return min(vertices[i:] + vertices[:i] for i in range(len(vertices)))


def manifest_comparison_value(manifest):
    """Normalize only region Polygon ring starts, without mutating inputs.

    Outer/hole positions, winding, coordinates, vertex/hole counts and all
    non-geometry metadata/IDs/references remain strict. A cyclic rotation
    represents exactly the same directed boundary, preserving topology.
    """
    result = dict(manifest)
    result['regions'] = {}
    for region_id, (zone_id, geometry) in manifest['regions'].items():
        if geometry['type'] == 'Polygon':
            if not geometry['coordinates']:
                raise ValueError('Polygon must have an outer ring')
            geometry = {**geometry, 'coordinates': [
                canonical_ring(ring) for ring in geometry['coordinates']]}
        result['regions'][region_id] = [zone_id, geometry]
    return result


def manifests_equal(expected, candidate):
    try:
        return manifest_comparison_value(expected) == manifest_comparison_value(candidate)
    except (KeyError, TypeError, ValueError, IndexError):
        return False


for item,g,b in places:
    item['labelAnchor']=coords(item['labelAnchor']);item['focusAnchor']=coords(item['focusAnchor'])
# Export draft spatial design, not final Android business schema.
source_hash='18cbb06021e3f7a21dd21b83fd0d78a0b2a3704fff3afafd0bf6ce9ef0f7f0c0'
source_path=__import__('os').environ.get('LATTICE_SOURCE_PDF')
if source_path:
    assert hashlib.sha256(Path(source_path).read_bytes()).hexdigest()==source_hash, 'Unexpected reference PDF'
obj={'status':'DESIGN_BASELINE','zones':[{'id':'zone_'+z.lower(),'code':z,'displayName':n} for z,n in zip('ABCDHMLS',['Khu công nghệ','Khu giáo dục và nghiên cứu','Khu sáng tạo và đổi mới','Khu doanh nghiệp và công nghiệp','Khu hội nghị','Khu phòng họp','Khu trình diễn','Khu tiện ích và dịch vụ'])],'source':{'file':'analyticavietnam_20250226_floorplan.pdf','sha256':source_hash,'referenceGrid':[1448,1024],'referenceBounds':[205,133,1295,814],'simulatedMetresPerReferencePixel':S},'coordinateSystem':{'type':'CARTESIAN_2D','origin':'TOP_LEFT','xDirection':'RIGHT','yDirection':'DOWN','unit':'METER','scaleMode':'SIMULATED','precision':2,'width':W,'height':H},'boundary':geo(outer),'restrictedAreas':[{'id':'obs_0001','geometry':geo(restricted)}],'zoneRegions':[{'id':bid,'zoneId':'zone_'+z.lower(),'geometry':geo(g)} for bid,z,g in blocks],'places':[item for item,g,b in places],'walkways':[{'id':f'wlk_{i+1:04d}','type':k,'width':w,'geometry':geo(g.intersection(outer).difference(restricted))} for i,(g,k,w) in enumerate(walkways)],'walkableArea':geo(walkable),'nodes':nodes,'edges':edges,'accessPoints':access}
manifest_path=ROOT/'id-manifest-snapshot.json'
manifest={'status':'BASELINE_ONLY','places':{p['code']:p['id'] for p,g,b in places},'nodes':{f'{n["x"]:.2f},{n["y"]:.2f}':n['id'] for n in nodes},'edges':{e['id']:[e['fromNodeId'],e['toNodeId'],e['geometry']] for e in edges},'accessPoints':{a['id']:[a['placeId'],a['point'],a['accessNodeId']] for a in access},'regions':{r['id']:[r['zoneId'],r['geometry']] for r in obj['zoneRegions']}}
manifest=json.loads(json.dumps(manifest))
if manifest_path.exists():
    assert manifests_equal(json.loads(manifest_path.read_text()), manifest), 'Baseline ID drift; explicit migration required'
manifest_path.write_text(json.dumps(manifest,indent=2))
palette=dict(zip('ABCDHMLS',['#DCE9EF','#E4E8D9','#E7E0F2','#F2E5D4','#F2E0D4','#E3DEF0','#DCEFF2','#E8E2D6']))
for z in obj['zones']: z['overviewColor']=palette[z['code']]
obj['visualization']={'defaultMode':'STATUS','modes':['STATUS','ZONE'],'zoneNeutralFill':'#E8E2D6','zoneNeutralAlpha':0.35,'unmatchedAlpha':0.28,'lodThresholds':[1.5,2.5,4.0],'hysteresis':0.10}
(ROOT/'spatial-candidate.json').write_text(json.dumps(obj,ensure_ascii=False,indent=2,allow_nan=False))
# Re-read emitted data; validation geometry is reconstructed from the actual exported bytes.
from shapely.geometry import shape
j=json.loads((ROOT/'spatial-candidate.json').read_text()); tests=[]
def test(name,condition,detail=''):
    tests.append({'name':name,'pass':bool(condition),'detail':detail});print('PASS' if condition else 'FAIL',name,detail)
def read_place(p):
    g=p['geometry'];return Point(g['x'],g['y']) if g['type']=='POINT' else Polygon([(v['x'],v['y']) for v in g['vertices']]) if g['type']=='POLYGON' else box(g['x'],g['y'],round(g['x']+g['width'],2),round(g['y']+g['height'],2))
pg={p['id']:read_place(p) for p in j['places']}; regions=defaultdict(list)
for r in j['zoneRegions']:regions[r['zoneId']].append(shape(r['geometry']))
polys=[g for g in pg.values() if g.geom_type!='Point']; occ=unary_union(polys); rr=shape(j['restrictedAreas'][0]['geometry']); wa=shape(j['walkableArea']); bound=shape(j['boundary'])
eps=1e-7
allids=[a['id'] for group in ['places','nodes','edges','accessPoints','zoneRegions','walkways','restrictedAreas'] for a in j[group]]+[a['connectorId'] for a in j['accessPoints']]
test('Place count 220-240',220<=len(pg)<=240,str(len(pg)))
test('Unique internal IDs',len(allids)==len(set(allids)))
test('Unique place codes',len(set(p['code'] for p in j['places']))==len(pg))
test('Finite valid positive area footprints',all(g.is_valid and (g.geom_type=='Point' or g.area>0) and all(math.isfinite(x) for x in g.bounds) for g in pg.values()))
test('All places in boundary and outside restricted area',all(bound.covers(g) and g.intersection(rr).area<eps for g in pg.values()))
conflicts=[(i,k) for (i,g),(k,h) in itertools.combinations(pg.items(),2) if g.intersection(h).area>eps or (g.geom_type=='Point' and h.covers(g)) or (h.geom_type=='Point' and g.covers(h))]
test('No place overlap',not conflicts,str(conflicts[:4]))
test('Zone containment',all(any(r.buffer(eps).covers(pg[p['id']]) for r in regions[p['zoneId']]) for p in j['places']))
reglist=[(r['zoneId'],shape(r['geometry'])) for r in j['zoneRegions']]
test('No zone region interior overlap',all(g.intersection(h).area<eps for (_,g),(_,h) in itertools.combinations(reglist,2)))
test('Zone regions valid, inside boundary and outside restricted area',all(g.is_valid and bound.buffer(eps).covers(g) and g.intersection(rr).area<eps for _,g in reglist))
test('Eight explicit zones with valid region references',len(j['zones'])==8 and set(regions)=={z['id'] for z in j['zones']})
test('Label and focus anchors valid',all(pg[p['id']].buffer(eps).covers(Point(p[k])) for p in j['places'] for k in ['labelAnchor','focusAnchor']))
test('Walkable area valid',wa.is_valid and bound.buffer(eps).covers(wa))
test('Walkable area excludes occupied and restricted',wa.intersection(occ).area<eps and wa.intersection(rr).area<eps, str((wa.intersection(occ).area,wa.intersection(rr).area)))
nodepos={n['id']:(n['x'],n['y']) for n in j['nodes']}
adj=defaultdict(list)
for e in j['edges']:
    adj[e['fromNodeId']].append((e['toNodeId'],e['weight'],e['id']));adj[e['toNodeId']].append((e['fromNodeId'],e['weight'],e['id']))
test('Edge endpoint and weight integrity',all(tuple(e['geometry'][0])==nodepos[e['fromNodeId']] and tuple(e['geometry'][-1])==nodepos[e['toNodeId']] and e['weight']>0 and math.isclose(e['weight'],LineString(e['geometry']).length) and e['fromNodeId']!=e['toNodeId'] for e in j['edges']))
test('Undirected positive edges',all(e['bidirectional'] and e['weight']>0 and math.isfinite(e['weight']) for e in j['edges']))
test('Edge geometries unique',len({tuple(sorted([tuple(e['geometry'][0]),tuple(e['geometry'][-1])])) for e in j['edges']})==len(j['edges']))
bad_edges=[e['id'] for e in j['edges'] if not wa.buffer(eps).covers(LineString(e['geometry'])) or LineString(e['geometry']).distance(occ)<.3-eps or LineString(e['geometry']).distance(rr)<.3-eps]
test('Edges in walkable area with 0.3m footprint clearance',not bad_edges,str(bad_edges[:10]))
badacc=[]
for a in j['accessPoints']:
    p=pg[a['placeId']]; start=Point(a['point']); end=Point(nodepos[a['accessNodeId']]); connector=LineString(a['connector']) if a['length']>0 else start
    others=unary_union([g for id,g in pg.items() if id!=a['placeId'] and g.geom_type!='Point'])
    if not (p.boundary.buffer(eps).covers(start) if p.geom_type!='Point' else p.equals(start)):badacc.append((a['id'],'boundary'))
    if not end.equals(Point(a['connector'][-1])) or not wa.buffer(eps).covers(connector):badacc.append((a['id'],'walkable'))
    if connector.distance(others)<.3-eps or connector.distance(rr)<.3-eps:badacc.append((a['id'],'obstacle'))
    if a['length']>0 and connector.intersection(p).length>eps:badacc.append((a['id'],'cross own place'))
test('Access connectors valid with own door exception',not badacc,str(badacc[:10]))
seen=set();q=deque([nodes[0]['id']]);seen.add(q[0])
while q:
  for v,w,e in adj[q.popleft()]:
    if v not in seen:seen.add(v);q.append(v)
test('All graph nodes connected',len(seen)==len(nodes),f'{len(seen)}/{len(nodes)}')
access_by_id={a['id']:a for a in j['accessPoints']}
test('All navigable places reachable',all(p['accessPoints'] and all(access_by_id[a]['accessNodeId'] in seen and access_by_id[a]['placeId']==p['id'] for a in p['accessPoints']) for p in j['places']),f'{len(pg)}/{len(pg)}')
test('Facility registration disabled',all(not p['capabilities']['registrable'] for p in j['places'] if p['type']=='FACILITY'))
# Dijkstra cached by source; exact DP using same door at consecutive legs.
def dijkstra(s):
    d={s:0.}; prev={}; q=[(0.,s)]
    while q:
      v,u=heapq.heappop(q)
      if v!=d[u]:continue
      for t,w,e in adj[u]:
        nv=v+w
        if nv<d.get(t,math.inf):d[t]=nv;prev[t]=(u,e);heapq.heappush(q,(nv,t))
    return d,prev
cache={}
def cost(a,b):
    n=a['accessNodeId'];
    if n not in cache:cache[n]=dijkstra(n)
    return a['length']+cache[n][0].get(b['accessNodeId'],math.inf)+b['length']
bycode={p['code']:p for p in j['places']}
origin=next(p for p in j['places'] if p['subtype']=='ENTRANCE'); stops=[bycode['A012'],bycode['H02'],bycode['M04'],bycode['L02']]
sets=[[access_by_id[x] for x in p['accessPoints']] for p in [origin,*stops]]
dp={a['id']:(0.,[a]) for a in sets[0]}
for group in sets[1:]:
    nxt={}
    for b in group:
      nxt[b['id']]=min(((v+cost(path[-1],b),path+[b]) for v,path in dp.values()),key=lambda k:(k[0],[a['id'] for a in k[1]]))
    dp=nxt
value,chosen=min(dp.values(),key=lambda k:(k[0],[a['id'] for a in k[1]]))
brute=min(sum(cost(a,b) for a,b in zip(combo,combo[1:])) for combo in itertools.product(*sets))
test('DP matches exhaustive access-point combinations',math.isclose(value,brute),f'{value:.2f}m')
edge_by_id={e['id']:e for e in j['edges']}; route=[]; legs=[]
for a,b in zip(chosen,chosen[1:]):
    n,m=a['accessNodeId'],b['accessNodeId']; d,prev=cache[n]; order=[]; u=m
    while u!=n:
      v,eid=prev[u];order.append((v,u,eid));u=v
    pts=[tuple(p) for p in a['connector']];
    for v,u,eid in reversed(order):
      e=edge_by_id[eid]; xy=e['geometry'] if e['fromNodeId']==v else list(reversed(e['geometry']));assert tuple(xy[0])==pts[-1];pts+=list(map(tuple,xy[1:]))
    pts+=list(map(tuple,list(reversed(b['connector']))[1:])); pts=[p for i,p in enumerate(pts) if i==0 or p!=pts[i-1]]
    if route:assert route[-1]==pts[0];route+=pts[1:]
    else:route=pts
    legs.append({'from':a['placeId'],'to':b['placeId'],'fromAccessId':a['id'],'toAccessId':b['id'],'distance':cost(a,b),'polyline':pts})
test('Sample route geometry continuous and matches distance',math.isclose(LineString(route).length,value) and wa.buffer(eps).covers(LineString(route)),f'{value:.2f}m')
# Independent shortest-path baseline on the exported undirected graph using scipy if available; here use Bellman-Ford on one sample origin.
start=chosen[0]['accessNodeId']; baseline={n:math.inf for n in nodepos};baseline[start]=0.
for _ in range(len(nodepos)-1):
    changed=False
    for u,arcs in adj.items():
      for v,w,e in arcs:
        if baseline[u]+w<baseline[v]:baseline[v]=baseline[u]+w;changed=True
    if not changed:break
actual,_=dijkstra(start)
test('Dijkstra agrees with Bellman-Ford for every node from sample origin',all(math.isclose(actual[n],baseline[n]) for n in nodepos))
(ROOT/'sample-route.json').write_text(json.dumps({'origin':origin['code'],'stops':[p['code'] for p in stops],'distanceEstimated':True,'totalDistance':value,'legs':legs},indent=2))
report={'status':'PASS_AUTOMATED_BASELINE' if all(t['pass'] for t in tests) else 'FAIL','shapely':shapely_version,'tests':tests,'counts':dict(Counter(p['type'] for p in j['places'])),'zones':dict(seq),'nodes':len(nodes),'edges':len(edges),'accessPoints':len(access),'worldSize':[W,H],'walkableArea':wa.area,'footprintArea':occ.area,'sampleDistance':value,'warnings':['Source layout manually traced and adapted; no survey calibration or automatic exact overlay comparison.','Module widths and aisle widths are indicative; cropped corridor geometry may narrow locally.','No real accessibility/fire-safety certification.','No Android runtime tests.','Source reuse rights not verified; internal design baseline.','Booth classes describe this adaptive baseline; 27 m2 is an area-based classification, not a fixed module dimension. ID guard detects baseline drift, but migration/tombstones are not implemented.','Boundary walls and real door widths are not modeled separately; perimeter entry/exit markers are simulated.']}
(ROOT/'validation.json').write_text(json.dumps(report,indent=2,ensure_ascii=False));print(report['status'])
# Draw review images from exported JSON.
plt.rcParams.update({'font.family':'DejaVu Sans','font.size':9})
colors=palette
zone_names={'A':'CÔNG NGHỆ','B':'GIÁO DỤC & NGHIÊN CỨU','C':'SÁNG TẠO & ĐỔI MỚI','D':'DOANH NGHIỆP & CÔNG NGHIỆP','H':'HỘI NGHỊ','M':'PHÒNG HỌP','L':'TRÌNH DIỄN','S':'TIỆN ÍCH & DỊCH VỤ'}
zone_strokes={'A':'#32667d','B':'#526845','C':'#715899','D':'#92652f','H':'#9c7418','M':'#43658c','L':'#347780','S':'#75654d'}
def patch(ax,g,fc,ec='none',lw=.5,alpha=1):
  from matplotlib.path import Path as MPath
  from matplotlib.patches import PathPatch
  from shapely.geometry.polygon import orient
  if g.geom_type=='Polygon':
    g=orient(g,sign=1.0)
    vv=[];cc=[]
    for ring in [g.exterior,*g.interiors]:
      xy=list(ring.coords);vv.extend(xy);cc.extend([MPath.MOVETO]+[MPath.LINETO]*(len(xy)-2)+[MPath.CLOSEPOLY])
    ax.add_patch(PathPatch(MPath(vv,cc),facecolor=fc,edgecolor=ec,lw=lw,alpha=alpha))
  elif hasattr(g,'geoms'):
    for sub in g.geoms:patch(ax,sub,fc,ec,lw,alpha)
for mode,title in [('final-floor-plan','MẶT BẰNG · CHẾ ĐỘ TRẠNG THÁI'),('spatial-zones','MẶT BẰNG · CHẾ ĐỘ PHÂN KHU'),('zone-overview','TỔNG QUAN PHÂN KHU · LOD 0'),('zone-focus','KHÁM PHÁ THEO PHÂN KHU · KHU A'),('navigation-graph','ĐỒ THỊ & TUYẾN MẪU'),('walkways','HÀNH LANG & VÙNG ĐI BỘ'),('coordinate-system','HỆ TỌA ĐỘ WORLD SPACE')]:
  fig,ax=plt.subplots(figsize=(17,11),facecolor='#faf9f6');ax.set_facecolor('#faf9f6');ax.set_aspect('equal');ax.set_xlim(-4,W+4);ax.set_ylim(H+6,-4);ax.axis('off')
  patch(ax,bound,'#ffffff','#14213d',1.2);patch(ax,rr,'#e5e7eb','#64748b',.7)
  if mode in ('walkways','navigation-graph'):patch(ax,wa,'#dfe8f5')
  for r in j['zoneRegions']:
    z=r['zoneId'][-1].upper();patch(ax,shape(r['geometry']),colors[z] if mode in ('spatial-zones','zone-overview','zone-focus') else '#e8e2d6', 'none',0,(.8 if z=='A' else .28) if mode=='zone-focus' else .8 if mode in ('spatial-zones','zone-overview') else .35)
  if mode in ('final-floor-plan','spatial-zones','zone-overview','zone-focus'):patch(ax,wa,'#ffffff',alpha=.9)
  for p in j['places']:
    g=pg[p['id']];z=p['zoneId'][-1].upper()
    if g.geom_type=='Point':
      ax.scatter(*g.coords[0],s=70,c='#c9a227',edgecolor='#14213d',zorder=6);ax.annotate(p['code']+' · '+p['displayName'],g.coords[0],xytext=(7,-12) if g.x==0 else (0,-12),textcoords='offset points',ha='left' if g.x==0 else 'center',color='#14213d',fontsize=7,zorder=7);continue
    fill=colors[z] if mode in ('spatial-zones','zone-overview','zone-focus') else '#e8e2d6' if p['type']=='FACILITY' else '#e3f1e9'
    patch(ax,g,fill,'#64748b',.42,(.28 if z!='A' else 1) if mode=='zone-focus' else .65 if mode in ('navigation-graph','walkways') else 1)
    if mode in ('final-floor-plan','spatial-zones') or (mode=='zone-focus' and z=='A'):
      x,y=p['labelAnchor']; ax.text(x,y,p['code'],ha='center',va='center',fontsize=5.5 if p['type']=='BOOTH' else 7,color='#14213d',weight='medium')
      if mode=='final-floor-plan' and (g.bounds[2]-g.bounds[0])>=12 and g.area>60 and p['type']!='BOOTH':ax.text(x,y+2.2,p['displayName'],ha='center',va='center',fontsize=6,color='#334155')
  if mode in ('final-floor-plan','spatial-zones','zone-overview','zone-focus'):
    from matplotlib.patches import Patch as LegendPatch
    # Draw region outlines above footprints; label in reserved public space, or use short functional tags.
    for r in j['zoneRegions']:
      z=r['zoneId'][-1].upper(); g=shape(r['geometry'])
      for ring in [g.exterior,*g.interiors]:
        x,y=ring.xy;ax.plot(x,y,color=zone_strokes[z] if mode in ('spatial-zones','zone-overview','zone-focus') else '#64748b',lw=2 if mode=='zone-focus' and z=='A' else 1.4 if mode in ('spatial-zones','zone-overview','zone-focus') else 1.05,ls=(0,(4,2)),alpha=.28 if mode=='zone-focus' and z!='A' else 1,zorder=4)
    def label(z,xy,txt=None,fs=8):
      ax.text(*P(*xy),txt or ('KHU '+z+' · '+zone_names[z]),ha='center',va='center',fontsize=fs,alpha=.45 if mode=='zone-focus' and z!='A' else 1,weight='bold',color=zone_strokes[z] if mode in ('spatial-zones','zone-overview','zone-focus') else '#14213d',zorder=10,bbox=dict(boxstyle='round,pad=.27',fc='white',ec=zone_strokes[z] if mode in ('spatial-zones','zone-overview','zone-focus') else '#94a3b8',lw=.7,alpha=.98))
    for z,xy,t in [('A',(305,289),'KHU A · CÔNG NGHỆ'),('B',(570,289),'KHU B · GIÁO DỤC & NGHIÊN CỨU'),('C',(770,464),'KHU C · SÁNG TẠO & ĐỔI MỚI'),('D',(1034,761),'KHU D · DOANH NGHIỆP & CÔNG NGHIỆP')]:label(z,xy,t,8)
    label('H',(883,145),'KHU H · HỘI NGHỊ',8);label('M',(1082,289),'KHU M · PHÒNG HỌP',7)
    label('L',(966,400),'KHU L · TRÌNH DIỄN',7);label('L',(966,494),'L · LIVE LAB',7)
    label('H',(370,200),'H',7);label('H',(1082,551),'H',7)
    label('M',(937,545),'M · PHÒNG HỌP',6)
    for xy in [(233,136),(967,316),(1009,567)]:label('S',xy,'S',7)
    label('S',(1199,145),'KHU S · DỊCH VỤ',7)
    handles=[LegendPatch(facecolor=colors[z] if mode in ('spatial-zones','zone-overview','zone-focus') else '#e8e2d6',edgecolor=zone_strokes[z] if mode in ('spatial-zones','zone-overview','zone-focus') else '#94a3b8',label=z+' · '+n) for z,n in zip('ABCDHMLS',['Công nghệ','Giáo dục & nghiên cứu','Sáng tạo & đổi mới','Doanh nghiệp','Hội nghị','Phòng họp','Trình diễn','Dịch vụ'])]
    ax.legend(handles=handles,loc='upper center',bbox_to_anchor=(.5,-.035),ncol=4,frameon=False,fontsize=9,columnspacing=1.5)
  if mode=='navigation-graph':
    for e in j['edges']:
      x,y=zip(*e['geometry']);ax.plot(x,y,color='#64748b',lw=.7,zorder=3)
    for a in j['accessPoints']:
      x,y=zip(*a['connector']);ax.plot(x,y,color='#c9a227',lw=.55,zorder=4)
    ax.scatter([n['x'] for n in nodes],[n['y'] for n in nodes],s=4,c='#14213d',zorder=5)
    x,y=zip(*route);ax.plot(x,y,color='white',lw=4,zorder=6);ax.plot(x,y,color='#2563eb',lw=2.3,zorder=7)
    for i,a in enumerate(chosen):ax.scatter(*a['point'],s=48,c='#14213d' if i==0 else '#c9a227',edgecolor='#14213d',zorder=8);ax.annotate(str(i),a['point'],ha='center',va='center',fontsize=7,color='white' if i==0 else '#14213d',zorder=9)
  if mode=='coordinate-system':
    ax.annotate('',xy=(W,0),xytext=(0,0),arrowprops={'arrowstyle':'->','color':'#14213d','lw':2});ax.annotate('',xy=(0,H),xytext=(0,0),arrowprops={'arrowstyle':'->','color':'#14213d','lw':2});ax.text(W,-1,'X',ha='right',weight='bold');ax.text(-1,H,'Y',ha='right',weight='bold');ax.text(W/2,-1,f'{W} m',ha='center');ax.text(-2,H/2,f'{H} m',rotation=90,va='center');ax.text(0,-1,'(0,0)',ha='left')
  ax.text(W-7,H*.6,'VÙNG\nHẠN CHẾ',ha='center',va='center',fontsize=10,color='#475569',weight='bold',rotation=90)
  fig.text(.055,.95,'LATTICE SPACE',color='#14213d',fontsize=25,weight='bold');fig.text(.055,.915,title+'  /  T07.10 · BASELINE THIẾT KẾ',color='#795b10',fontsize=14,weight='medium');fig.text(.055,.035,'226 địa điểm · 8 phân khu · 1 tầng · Đơn vị mét mô phỏng · Không phải sơ đồ sự kiện chính thức',color='#334155',fontsize=10);fig.text(.945,.035,'28/11/2026',ha='right',color='#64748b',fontsize=9);fig.subplots_adjust(left=.035,right=.965,top=.89,bottom=.13)
  if mode=='zone-focus':
    fig.subplots_adjust(top=.79)
    fig.text(.055,.865,'Tìm kiếm địa điểm  ·  Bộ lọc',fontsize=11,color='#334155',bbox=dict(boxstyle='round,pad=.6',fc='white',ec='#94a3b8'))
    for i,z in enumerate(['Tất cả','A','B','C','D','H','M','L','S']):
      fig.text(.055+i*.065,.815,z,ha='left',fontsize=10,weight='bold' if z=='A' else 'normal',color='white' if z=='A' else '#14213d',bbox=dict(boxstyle='round,pad=.45',fc='#14213d' if z=='A' else 'white',ec='#94a3b8'))
    fig.text(.73,.815,'Khu A · Công nghệ · 51 kết quả',fontsize=10,weight='bold',color='#14213d')
  fig.savefig(ROOT/(mode+'.png'),dpi=180);fig.savefig(ROOT/(mode+'.svg'));plt.close(fig)
