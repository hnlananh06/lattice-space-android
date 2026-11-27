"""T08 design-only fixture and schemas; never mutate the T07 baseline."""
import argparse, json, hashlib, copy, re
from pathlib import Path
from collections import Counter
from jsonschema import Draft202012Validator, FormatChecker

ROOT=Path(__file__).resolve().parents[2]
OUT=ROOT/'docs/architecture/data-state-design'
SCHEMA=OUT/'json-schema'; FIX=OUT/'fixtures'
D={}
def obj(props, required=None): return {'type':'object','properties':props,'required':list(props) if required is None else required,'additionalProperties':False}
def arr(item,minimum=0,unique=False): return {'type':'array','items':item,'minItems':minimum,**({'uniqueItems':True} if unique else {})}
def ref(name): return {'$ref':'#/$defs/'+name}
def enum(*v): return {'type':'string','enum':list(v)}
def ident(prefix): return {'type':'string','pattern':'^'+prefix+r'_[0-9]{4,}$'}
def nullable(s): return {'anyOf':[s,{'type':'null'}]}
S={'type':'string','minLength':1,'pattern':r'\S'}; N={'type':'number'}; POS={'type':'number','exclusiveMinimum':0}; NONNEG={'type':'number','minimum':0}; I={'type':'integer','minimum':0}; B={'type':'boolean'}; Z={'type':'string','pattern':'^zone_[a-z]+$'}; P=ident('plc'); A=ident('ent'); ND=ident('nod')
TYPES={'BOOTH':['EXHIBITION_BOOTH'],'CONFERENCE':['CONFERENCE_HALL','FORUM'],'MEETING':['MEETING_ROOM','B2B_MEETING_AREA'],'DEMONSTRATION':['LIVE_LAB','DEMO_AREA'],'FACILITY':['ENTRANCE','EXIT','INFORMATION_DESK','REGISTRATION_DESK','RESTROOM','LOUNGE','DINING_AREA']}
D['point']=obj({'x':N,'y':N})
D['rectangle']=obj({'type':{'const':'RECTANGLE'},'x':N,'y':N,'width':POS,'height':POS})
D['polygon']=obj({'type':{'const':'POLYGON'},'outerRing':arr(ref('point'),3,True),'holes':arr(arr(ref('point'),3,True))})
D['pointGeometry']=obj({'type':{'const':'POINT'},'point':ref('point')})
D['polyline']=obj({'type':{'const':'POLYLINE'},'points':arr(ref('point'),2)})
D['area']={'oneOf':[ref('rectangle'),ref('polygon')]}
D['placeGeometry']={'oneOf':[ref('rectangle'),ref('polygon'),ref('pointGeometry')]}
D['capabilities']=obj({k:B for k in ['searchable','selectable','favoritable','registrable','navigable']})
D['place']=obj({'id':P,'code':{'type':'string','pattern':'^([ABCD][0-9]{3}|[HMLS][0-9]{2})$'},'type':enum(*TYPES),'subtype':enum(*[s for ss in TYPES.values() for s in ss]),'zoneId':Z,'displayName':S,'shortName':S,'geometry':ref('placeGeometry'),'labelAnchor':ref('point'),'focusAnchor':ref('point'),'capabilities':ref('capabilities'),'accessPointIds':arr(A,unique=True),'boothClass':enum('STANDARD','PREMIUM','ISLAND')}, required=['id','code','type','subtype','zoneId','displayName','shortName','geometry','labelAnchor','focusAnchor','capabilities','accessPointIds'])
D['place']['allOf']=[{'if':{'properties':{'type':{'const':t}}},'then':{'properties':{'subtype':enum(*ss)}}} for t,ss in TYPES.items()]+[{'if':{'properties':{'type':{'const':'BOOTH'}}},'then':{'required':['boothClass']},'else':{'not':{'required':['boothClass']}}},{'if':{'properties':{'type':{'const':'FACILITY'}}},'then':{'properties':{'capabilities':{'properties':{'registrable':{'const':False}}}}}},{'if':{'properties':{'capabilities':{'properties':{'navigable':{'const':True}}}}},'then':{'properties':{'accessPointIds':{'minItems':1}}}}]
D['zone']=obj({'id':Z,'code':enum('A','B','C','D','H','M','L','S'),'displayName':S,'overviewColor':{'type':'string','pattern':'^#[0-9A-Fa-f]{6}$'}})
D['region']=obj({'id':ident('zrg'),'zoneId':Z,'geometry':ref('polygon')})
D['walkway']=obj({'id':ident('wlk'),'type':enum('MAIN_WALKWAY','SECONDARY_WALKWAY','INTERNAL_WALKWAY'),'width':POS,'geometry':ref('area')})
D['obstacle']=obj({'id':ident('obs'),'type':enum('RESTRICTED_AREA','COLUMN','BARRIER','FIXTURE'),'geometry':ref('area')})
D['wall']=obj({'id':ident('wal'),'centerline':ref('polyline'),'thickness':POS})
D['registration']=obj({'registrationOpen':B,'totalCapacity':I,'initialAvailableSlots':I,'unavailableReason':nullable(S)})
D['openingHours']=obj({'opensAt':{'type':'string','pattern':'^([01][0-9]|2[0-3]):[0-5][0-9]$'},'closesAt':{'type':'string','pattern':'^([01][0-9]|2[0-3]):[0-5][0-9]$'}})
D['details']=obj({'placeId':P,'description':S,'exhibitorId':nullable(ident('exh')),'imageAssetPath':nullable(S),'tags':arr(S,unique=True),'openingHours':nullable(ref('openingHours')),'registrationConfig':nullable(ref('registration'))})
D['exhibitor']=obj({'id':ident('exh'),'name':S,'industry':S,'description':S,'logoAssetPath':nullable(S),'websiteUrl':nullable({'type':'string','format':'uri'})})
D['node']=obj({'id':ND,'point':ref('point'),'roles':arr(enum('JUNCTION','CORNER','ACCESS','ENTRANCE','EXIT'),1,True)})
D['edge']=obj({'id':ident('edg'),'fromNodeId':ND,'toNodeId':ND,'type':enum('MAIN_WALKWAY','SECONDARY_WALKWAY','INTERNAL_WALKWAY'),'geometry':ref('polyline'),'weight':POS,'bidirectional':{'const':True}})
D['access']=obj({'id':A,'placeId':P,'point':ref('point'),'accessNodeId':ND,'connectorId':ident('acc'),'connector':ref('polyline'),'length':NONNEG})
D['coordinateSystem']=obj({'type':{'const':'CARTESIAN_2D'},'origin':{'const':'TOP_LEFT'},'xDirection':{'const':'RIGHT'},'yDirection':{'const':'DOWN'},'unit':{'const':'METER'},'scaleMode':{'const':'SIMULATED'},'precision':{'const':2},'width':POS,'height':POS})
VER={'const':'1.0.0'}; SHA={'type':'string','pattern':'^[a-f0-9]{64}$'}; COMMON={'schemaVersion':VER,'datasetId':ident('evt'),'revision':{'type':'string','pattern':'^[0-9]+\\.[0-9]+\\.[0-9]+$'}}
D['event']=obj({**COMMON,'id':ident('evt'),'name':S,'description':S,'organizerName':S,'venueName':S,'venueAddress':S,'startDate':{'type':'string','format':'date'},'endDate':{'type':'string','format':'date'},'timeZoneId':S,'bannerAssetPath':nullable(S),'websiteUrl':nullable({'type':'string','format':'uri'}),'mock':{'const':True}})
D['floor-plan']=obj({**COMMON,'id':ident('flr'),'coordinateSystem':ref('coordinateSystem'),'boundary':ref('polygon'),'zones':arr(ref('zone'),1),'zoneRegions':arr(ref('region'),1),'places':{**arr(ref('place'),150),'maxItems':250},'walkways':arr(ref('walkway'),1),'obstacles':arr(ref('obstacle')),'walls':arr(ref('wall')),'walkableArea':ref('polygon')})
D['place-details']=obj({**COMMON,'details':arr(ref('details'),150),'exhibitors':arr(ref('exhibitor'))})
D['navigation-graph']=obj({**COMMON,'floorId':ident('flr'),'nodes':arr(ref('node'),1),'edges':arr(ref('edge'),1),'accessPoints':arr(ref('access'),1)})
D['dataset-manifest']=obj({**COMMON,'status':enum('DESIGN_FIXTURE','RUNTIME_MOCK'),'baselineSha256':SHA,'sourcePdfSha256':SHA,'counts':obj({k:I for k in ['places','zones','zoneRegions','walkways','nodes','edges','accessPoints']}),'fileSha256':obj({f+'.json':SHA for f in ['event','floor-plan','place-details','navigation-graph']})})

def pt(v): return {'x':v['x'],'y':v['y']} if isinstance(v,dict) else {'x':v[0],'y':v[1]}
def ring(v):
    out=[pt(p) for p in v]
    if out[0]==out[-1]:out.pop()
    return out
# Keep ring order exactly as baseline; orientation is normalized at mapper, not by altering points.
def geom(g):
    t=g['type'].upper()
    if t=='RECTANGLE':return dict(g)
    if t=='POINT':return {'type':t,'point':pt(g)}
    if t=='POLYGON':
        rings=g.get('coordinates') or [g['vertices']]
        return {'type':t,'outerRing':ring(rings[0]),'holes':[ring(r) for r in rings[1:]]}
    raise ValueError(t)
def line(v):return {'type':'POLYLINE','points':[pt(p) for p in v]}
def sha(b):return hashlib.sha256(b).hexdigest()
def write(p,x):p.write_text(json.dumps(x,ensure_ascii=False,indent=2,allow_nan=False)+'\n',encoding='utf-8')

def main():
    ap=argparse.ArgumentParser();ap.add_argument('baseline',type=Path);args=ap.parse_args(); raw=args.baseline.read_bytes(); b=json.loads(raw)
    common={'schemaVersion':'1.0.0','datasetId':'evt_0001','revision':'1.0.0'}
    event={**common,'id':'evt_0001','name':'Lattice Space – Triển lãm mô phỏng','description':'Sự kiện giáo dục giả lập; không phải sự kiện thật.','organizerName':'Lattice Space (mô phỏng)','venueName':'Không gian triển lãm mô phỏng','venueAddress':'Mặt bằng một tầng giả lập','startDate':'2026-12-01','endDate':'2026-12-03','timeZoneId':'Asia/Ho_Chi_Minh','bannerAssetPath':None,'websiteUrl':None,'mock':True}
    places=[];details=[];exh=[]
    for p in b['places']:
        q=copy.deepcopy(p);q['geometry']=geom(p['geometry']);q['labelAnchor']=pt(p['labelAnchor']);q['focusAnchor']=pt(p['focusAnchor']);q['accessPointIds']=q.pop('accessPoints');places.append(q)
        k=int(p['id'].split('_')[1]); reg=None; exhibitor=None
        if p['capabilities']['registrable']:
            cap={'BOOTH':10,'CONFERENCE':60,'MEETING':12,'DEMONSTRATION':20}[p['type']]; slots=0 if k%11==0 else 1 if k%13==0 else cap; opened=k%17!=0
            reg={'registrationOpen':opened,'totalCapacity':cap,'initialAvailableSlots':slots,'unavailableReason':'Đóng đăng ký mẫu' if not opened else 'Hết suất mẫu' if slots==0 else None}
        if p['type']=='BOOTH':
            exhibitor='exh_'+p['id'].split('_')[1];exh.append({'id':exhibitor,'name':p['displayName'],'industry':p['zoneId'],'description':'Hồ sơ đơn vị giả lập phục vụ kiểm chứng thiết kế.','logoAssetPath':None,'websiteUrl':None})
        details.append({'placeId':p['id'],'description':p['displayName']+' — dữ liệu minh họa T08.','exhibitorId':exhibitor,'imageAssetPath':None,'tags':[p['type']],'openingHours':None,'registrationConfig':reg})
    floor={**common,'id':'flr_0001','coordinateSystem':b['coordinateSystem'],'boundary':geom(b['boundary']),'zones':b['zones'],'zoneRegions':[{**r,'geometry':geom(r['geometry'])} for r in b['zoneRegions']],'places':places,'walkways':[{**w,'geometry':geom(w['geometry'])} for w in b['walkways']],'obstacles':[{**o,'type':'RESTRICTED_AREA','geometry':geom(o['geometry'])} for o in b['restrictedAreas']],'walls':[],'walkableArea':geom(b['walkableArea'])}
    graph={**common,'floorId':'flr_0001','nodes':[{'id':n['id'],'point':pt(n),'roles':n['roles']} for n in b['nodes']],'edges':[{**e,'geometry':line(e['geometry'])} for e in b['edges']],'accessPoints':[{**a,'point':pt(a['point']),'connector':line(a['connector'])} for a in b['accessPoints']]}
    files={'event':event,'floor-plan':floor,'place-details':{**common,'details':details,'exhibitors':exh},'navigation-graph':graph}
    SCHEMA.mkdir(parents=True,exist_ok=True); FIX.mkdir(parents=True,exist_ok=True)
    for k,v in files.items():write(FIX/(k+'.json'),v)
    counts={k:len((floor if k in floor else graph)[k]) for k in ['places','zones','zoneRegions','walkways','nodes','edges','accessPoints']}
    files['dataset-manifest']={**common,'status':'DESIGN_FIXTURE','baselineSha256':sha(raw),'sourcePdfSha256':b['source']['sha256'],'counts':counts,'fileSha256':{k+'.json':sha((FIX/(k+'.json')).read_bytes()) for k in files}}
    write(FIX/'dataset-manifest.json',files['dataset-manifest'])
    for k,v in files.items():
        schema={'$schema':'https://json-schema.org/draft/2020-12/schema','$id':'https://lattice-space.example/schema/1.0.0/'+k+'.schema.json','title':k,'$ref':'#/$defs/'+k,'$defs':D}
        Draft202012Validator.check_schema(schema); Draft202012Validator(schema,format_checker=FormatChecker()).validate(v);write(SCHEMA/(k+'.schema.json'),schema)
    print('Schema and design fixture generated:',counts,'baseline SHA256',sha(raw))
if __name__=='__main__':main()
