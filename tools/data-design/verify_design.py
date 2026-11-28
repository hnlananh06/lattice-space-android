"""Checks design fixtures, geometry conversion and reference state rules (not Android tests)."""
import argparse, copy, hashlib, json, math, unicodedata, itertools, heapq
from pathlib import Path
from collections import Counter, defaultdict, deque
from jsonschema import Draft202012Validator, FormatChecker
from shapely.geometry import Polygon, Point, LineString, box, shape
from build_fixture import geom, line, pt, TYPES
ROOT=Path(__file__).resolve().parents[2]/'docs/architecture/data-state-design'
load=lambda p:json.loads(p.read_text())
sha=lambda p:hashlib.sha256(p.read_bytes()).hexdigest()
def coords(p):return (p['x'],p['y'])
def geometry(g):
    t=g['type']
    if t=='RECTANGLE':return box(g['x'],g['y'],g['x']+g['width'],g['y']+g['height'])
    if t=='POINT':return Point(coords(g['point']))
    if t=='POLYGON':return Polygon([coords(p) for p in g['outerRing']],[[coords(p) for p in h] for h in g['holes']])
    return LineString([coords(p) for p in g['points']])
def dist(g):return sum(math.dist(coords(a),coords(b)) for a,b in zip(g['points'],g['points'][1:]))
def normalize(s):return ' '.join(''.join(c for c in unicodedata.normalize('NFD',s.lower().replace('đ','d')) if not unicodedata.category(c).startswith('M')).split())
def remaining(config,status):return config['initialAvailableSlots']-int(status=='REGISTERED')
def avail(config,status):return 'NOT_APPLICABLE' if config is None else 'AVAILABLE' if config['registrationOpen'] and remaining(config,status)>0 else 'UNAVAILABLE'
def transition(config,status,action):
    if action=='register' and status in ('NONE','CANCELLED') and avail(config,status)=='AVAILABLE':return 'REGISTERED'
    if action=='cancel' and status=='REGISTERED' and config is not None:return 'CANCELLED'
    return status

def main():
    ap=argparse.ArgumentParser();ap.add_argument('baseline',type=Path);a=ap.parse_args();base=load(a.baseline)
    keys=['event','floor-plan','place-details','navigation-graph','dataset-manifest']; f={k:load(ROOT/'fixtures'/f'{k}.json') for k in keys}; schemas={k:load(ROOT/'json-schema'/f'{k}.schema.json') for k in keys}
    floor=f['floor-plan'];graph=f['navigation-graph'];biz=f['place-details'];manifest=f['dataset-manifest']; places={p['id']:p for p in floor['places']};zones={z['id']:z for z in floor['zones']};nodes={n['id']:n for n in graph['nodes']};access={p['id']:p for p in graph['accessPoints']};details={d['placeId']:d for d in biz['details']};exhibitors={e['id']:e for e in biz['exhibitors']}
    checks=[]
    def check(name,fn):
        try: assert fn(); checks.append((name,True,''))
        except Exception as e:checks.append((name,False,str(e)))
    def valid(k,v):return Draft202012Validator(schemas[k],format_checker=FormatChecker()).is_valid(v)
    for k in keys:check('Schema '+k,lambda k=k:valid(k,f[k]))
    check('Baseline SHA-256 matches',lambda:sha(a.baseline)==manifest['baselineSha256'])
    check('Manifest payload hashes',lambda:all(sha(ROOT/'fixtures'/k)==v for k,v in manifest['fileSha256'].items()))
    check('Shared dataset/version/revision',lambda:all((x['datasetId'],x['schemaVersion'],x['revision'])==('evt_0001','1.0.0','1.0.0') for x in f.values()) and graph['floorId']==floor['id'] and f['event']['id']==manifest['datasetId'])
    check('Counts and type distribution',lambda:manifest['counts']=={'places':226,'zones':8,'zoneRegions':18,'walkways':17,'nodes':222,'edges':253,'accessPoints':230} and Counter(p['type'] for p in places.values())=={'BOOTH':196,'CONFERENCE':5,'MEETING':12,'DEMONSTRATION':4,'FACILITY':9})
    ids=[x['id'] for k in ['places','zones','zoneRegions','walkways','obstacles','walls'] for x in floor[k]]+[x['id'] for k in ['nodes','edges','accessPoints'] for x in graph[k]]+[x['connectorId'] for x in access.values()]+list(exhibitors)+[floor['id'],f['event']['id']]
    check('Unique global IDs and codes',lambda:len(ids)==len(set(ids)) and len(places)==len(floor['places'])==len(set(p['code'] for p in places.values())))
    check('Exact place conversion preserves source fields',lambda:all({**p,'geometry':geom(p['geometry']),'labelAnchor':pt(p['labelAnchor']),'focusAnchor':pt(p['focusAnchor']),'accessPointIds':p['accessPoints']}=={**places[p['id']],'accessPoints':p['accessPoints']} for p in base['places']))
    check('Exact zone and region conversion',lambda:floor['zones']==base['zones'] and floor['zoneRegions']==[{**r,'geometry':geom(r['geometry'])} for r in base['zoneRegions']] and sum(len(r['geometry']['holes'])>0 for r in floor['zoneRegions'])==2)
    check('Exact other spatial conversion',lambda:floor['coordinateSystem']==base['coordinateSystem'] and floor['boundary']==geom(base['boundary']) and floor['walkableArea']==geom(base['walkableArea']) and floor['walkways']==[{**r,'geometry':geom(r['geometry'])} for r in base['walkways']] and floor['obstacles']==[{**o,'type':'RESTRICTED_AREA','geometry':geom(o['geometry'])} for o in base['restrictedAreas']])
    check('Exact graph conversion',lambda:graph['nodes']==[{'id':n['id'],'point':pt(n),'roles':n['roles']} for n in base['nodes']] and graph['edges']==[{**e,'geometry':line(e['geometry'])} for e in base['edges']] and graph['accessPoints']==[{**p,'point':pt(p['point']),'connector':line(p['connector'])} for p in base['accessPoints']])
    check('Type/subtype and zone code',lambda:all(p['subtype'] in TYPES[p['type']] and p['zoneId'] in zones and p['code'][0]==zones[p['zoneId']]['code'] for p in places.values()))
    check('Business join exactly one per place',lambda:set(details)==set(places) and len(details)==len(biz['details']) and len(exhibitors)==len(biz['exhibitors']) and all(d['exhibitorId'] is None or d['exhibitorId'] in exhibitors for d in details.values()))
    check('Registration capability/config consistency',lambda:all((details[p['id']]['registrationConfig'] is not None)==p['capabilities']['registrable'] and (p['type']!='FACILITY' or details[p['id']]['registrationConfig'] is None) for p in places.values()))
    configs=[d['registrationConfig'] for d in details.values() if d['registrationConfig'] is not None]
    check('Capacity invariants and reason',lambda:len(configs)==217 and all(0<=c['initialAvailableSlots']<=c['totalCapacity'] and ((not c['registrationOpen'] or c['initialAvailableSlots']==0)==bool(c['unavailableReason'])) for c in configs))
    check('Fixture covers open, full, closed, one slot',lambda:all(any(pred(c) for c in configs) for pred in [lambda c:c['registrationOpen'] and c['initialAvailableSlots']>1,lambda c:c['registrationOpen'] and c['initialAvailableSlots']==0,lambda c:not c['registrationOpen'],lambda c:c['registrationOpen'] and c['initialAvailableSlots']==1]))
    check('Access reverse references',lambda:all(p['capabilities']['navigable'] and p['accessPointIds'] and set(p['accessPointIds'])=={a['id'] for a in access.values() if a['placeId']==p['id']} for p in places.values()) and all(a['placeId'] in places and a['accessNodeId'] in nodes for a in access.values()))
    boundary=geometry(floor['boundary']);walk=geometry(floor['walkableArea']);g={p['id']:geometry(p['geometry']) for p in places.values()};regions={r['id']:geometry(r['geometry']) for r in floor['zoneRegions']}
    check('Geometry validity and anchors',lambda:all(s.is_valid and boundary.covers(s) and s.buffer(1e-6).covers(Point(coords(places[i]['labelAnchor']))) and s.buffer(1e-6).covers(Point(coords(places[i]['focusAnchor']))) for i,s in g.items()) and all(s.is_valid and boundary.covers(s) for s in regions.values()) and walk.is_valid)
    check('Preserve non-overlap of footprints',lambda:all(a.intersection(b).area<=1e-6 for a,b in itertools.combinations(g.values(),2)))
    check('Preserve zone containment',lambda:all(any(regions[r['id']].buffer(1e-6).covers(g[p['id']]) for r in floor['zoneRegions'] if r['zoneId']==p['zoneId']) for p in places.values()))
    check('Edge endpoint, positive length, walkable',lambda:all(e['fromNodeId']!=e['toNodeId'] and e['fromNodeId'] in nodes and e['toNodeId'] in nodes and e['geometry']['points'][0]==nodes[e['fromNodeId']]['point'] and e['geometry']['points'][-1]==nodes[e['toNodeId']]['point'] and e['weight']>0 and math.isclose(e['weight'],dist(e['geometry']),abs_tol=1e-6) and walk.buffer(1e-6).covers(geometry(e['geometry'])) for e in graph['edges']))
    check('Connector endpoints, length, zero marker exception',lambda:all(a['connector']['points'][0]==a['point'] and a['connector']['points'][-1]==nodes[a['accessNodeId']]['point'] and math.isclose(a['length'],dist(a['connector']),abs_tol=1e-6) and (a['length']>0 or places[a['placeId']]['subtype'] in ('ENTRANCE','EXIT')) and g[a['placeId']].boundary.buffer(1e-6).covers(Point(coords(a['point']))) if g[a['placeId']].geom_type!='Point' else a['point']==places[a['placeId']]['geometry']['point'] and a['length']==0 and a['point']==nodes[a['accessNodeId']]['point'] for a in access.values()))
    adj=defaultdict(list)
    for e in graph['edges']:
        adj[e['fromNodeId']].append((e['toNodeId'],e['weight']));adj[e['toNodeId']].append((e['fromNodeId'],e['weight']))
    seen={next(iter(nodes))};q=deque(seen)
    while q:
        for n,w in adj[q.popleft()]:
            if n not in seen:seen.add(n);q.append(n)
    check('Graph connected',lambda:seen==set(nodes))
    # Validate negative schema cases (test the validator, not Java code).
    for name,k,mut in [('unknown field','event',lambda x:x.update({'unexpected':1})),('bad date','event',lambda x:x.update({'startDate':'2026-02-30'})),('bad subtype','floor-plan',lambda x:x['places'][0].update({'subtype':'FORUM'})),('facility registrable','floor-plan',lambda x:x['places'][0]['capabilities'].update({'registrable':True})),('negative edge weight','navigation-graph',lambda x:x['edges'][0].update({'weight':-1})),('missing required detail','place-details',lambda x:x['details'][0].pop('description'))]:
        v=copy.deepcopy(f[k]);mut(v);check('Reject '+name,lambda k=k,v=v:not valid(k,v))
    c={'registrationOpen':True,'totalCapacity':1,'initialAvailableSlots':1}; closed={**c,'registrationOpen':False}
    check('Reference rule: register once, duplicate no change',lambda:transition(c,'NONE','register')=='REGISTERED' and transition(c,'REGISTERED','register')=='REGISTERED' and remaining(c,'REGISTERED')==0)
    check('Reference rule: cancel once, re-register',lambda:transition(c,'REGISTERED','cancel')=='CANCELLED' and transition(c,'CANCELLED','cancel')=='CANCELLED' and remaining(c,'CANCELLED')==1 and transition(c,'CANCELLED','register')=='REGISTERED')
    check('Reference rule: closed/full/facility reject registration; cancel closed',lambda:transition(closed,'NONE','register')=='NONE' and transition({**c,'initialAvailableSlots':0},'NONE','register')=='NONE' and transition(None,'NONE','register')=='NONE' and transition(closed,'REGISTERED','cancel')=='CANCELLED')
    check('Reference rule: normalization',lambda:normalize('  ĐIỆN   TỬ  ')== 'dien tu' and normalize('A001')=='a001')
    result={'scope':'Python design fixture and reference rules only; no Java/Android runtime test','checks':[{'name':n,'pass':p,'detail':d} for n,p,d in checks],'passed':sum(p for _,p,_ in checks),'total':len(checks)}
    (ROOT/'validation.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n')
    for n,p,d in checks:print(('PASS' if p else 'FAIL')+' '+n+(' '+d if d else ''))
    print(f"{result['passed']}/{result['total']} passed")
    if result['passed']!=result['total']:raise SystemExit(1)
if __name__=='__main__':main()
