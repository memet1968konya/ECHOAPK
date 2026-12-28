from http.server import ThreadingHTTPServer,SimpleHTTPRequestHandler
from urllib.parse import urlparse,parse_qs
import json,time,base64,os
class Mock(SimpleHTTPRequestHandler):
 def do_GET(self):
  p=urlparse(self.path)
  if p.path=='/get.php' and not os.path.exists("reject") and parse_qs(p.query).get("type")==["m3u_plus"]:
   lines=["#EXTM3U"]
   for group in ["TR - Genel","TR - Haber","TR - Spor","DE - Belgesel"]:
    for n,name in enumerate(["ECHO TV","Haber","Spor","Belgesel","Müzik"]):
     lines.extend([f'#EXTINF:-1 group-title="{group}",{name}',f'http://10.0.2.2:8080/live/demo/demo/{n}.m3u8?test=ok'])
   lines.extend(['#EXTINF:-1 group-title="Sinema",Film 1','http://10.0.2.2:8080/movie/demo/demo/1.mp4?test=ok'])
   raw=chr(10).join(lines).encode()
   self.send_response(200);self.send_header("Content-Length",str(len(raw)));self.end_headers();self.wfile.write(raw);return
  if p.path=="/get.php" or (p.path.startswith(("/live/","/movie/")) and not p.path.endswith(".ts") and p.query!="test=ok"):
   self.send_error(401);return
  if p.path=='/player_api.php': 
   k=parse_qs(p.query).get('action',[''])[0]
   if not k and os.path.exists("reject"):
    self.send_error(401);return
   body={'user_info' :{'auth':1}}
   if k.endswith('_categories'):body=[dict(category_id=str(i),category_name=n,channel_count=9) for i,n in enumerate(['TR - Genel','TR - Haber','TR - Spor','DE - Belgesel','AT - Müzik','FR - Sinema','ES - Çocuk','GB - World'])]
   if k=='get_live_streams':body=[dict(stream_id=i+1,name=n) for i,n in enumerate(['ECHO TV','Haber','Spor','Belgesel','Müzik','Sinema','Çocuk','Dünya','Radyo'])]
   if k=='get_vod_streams':body=[dict(stream_id=i+1,name='Film '+str(i+1),stream_icon='',cover='/poster.png') for i in range(12)]
   if k=='get_short_epg':
    now=int(time.time())-1100
    body={'epg_listings':[dict(title=base64.b64encode(name.encode()).decode(),start_timestamp=now+1800*i,stop_timestamp=now+1800*(i+1)) for i,name in enumerate(['Günün Spor Haberleri','Maç Özeti','Spor Gündemi','Haberler'])]}
   raw=json.dumps(body).encode()
   self.send_response(200);self.send_header('Content-Type','application/json');self.send_header('Content-Length',str(len(raw)));self.end_headers();self.wfile.write(raw);return
  if p.path.startswith('/movie/'):self.path='/film.mp4'
  if p.path.startswith('/live/'):
   if p.path.endswith('.m3u8'):self.path='/test.m3u8'
   elif p.path.split('/')[-1].startswith('part'):self.path='/'+p.path.split('/')[-1]
   else:self.path='/part00.ts'
  return super().do_GET()
ThreadingHTTPServer(('127.0.0.1',8080),Mock).serve_forever()
