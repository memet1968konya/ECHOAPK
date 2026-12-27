"use strict";
// What is read from each channel's own pages.
var KANAL={
 atv:{ad:"atv",kok:"https://www.atv.com.tr",liste:["/diziler","/eski-diziler","/programlar"],tek:true},
 show:{ad:"Show TV",kok:"https://www.showtv.com.tr",liste:["/diziler","/diziler/arsivdeki-diziler","/programlar","/programlar/arsivdeki-programlar"],desen:/^\/(dizi|programlar)\/tanitim\/([^\/]+)\/\d+$/},
 now:{ad:"NOW (Fox)",kok:"https://www.nowtv.com.tr",liste:["/diziler","/dizi-arsivi","/program-izle","/program-arsivi"],desen:/^\/()([A-Za-z0-9-]+)\/izle$/},
 kanald:{ad:"Kanal D",kok:"https://www.kanald.com.tr",liste:["/diziler","/diziler/arsiv","/programlar"],tek:true}
};
var MENU=/^(diziler?|programlar?|eski-.*|canli-.*|yayin-.*|haber.*|kunye|iletisim|reyting.*|frekans.*|video.*|galeri.*|arsiv|arama|ara|uye.*|giris|kvkk.*|gizlilik.*|kullanim.*|cerez.*|hakk.*|bize-.*|sitemap.*|rss|reklam.*|oyuncular|fragman.*|bolumler|son-.*|retro-d|kariyer|veri-.*|aydinlatma.*|uygulama.*|mobil.*|kurumsal.*|site-.*|yarisma.*|basvuru.*|.*uygulamasinda|index.*|default.*)$/i;
function duz(s){return (s||"").toLocaleLowerCase("tr").normalize("NFD").replace(/[\u0300-\u036f]/g,"").replace(/ı/g,"i");}
function sade(s){return duz(s).replace(/[^a-z0-9]/g,"");}
function belge(h){return new DOMParser().parseFromString(h,"text/html");}
function tamAdres(u,k){try{return new URL(u,k);}catch(e){return null;}}
function resimAdr(u,k){var a=u&&tamAdres(u,k);return a&&/^https?:$/.test(a.protocol)&&!/\.svg($|\?)/i.test(a.pathname)?a.href.replace(/^http:/,"https:"):"";}
function meta(d,n){var m=d.querySelector('meta[property="'+n+'"],meta[name="'+n+'"]');return m?(m.getAttribute("content")||"").trim():"";}
// The page writes the name in many ways: the one that matches the address is the right one.
function isim(slug,adaylar){
 for(var i=0;i<adaylar.length;i++){var p=(adaylar[i]||"").replace(/\s+/g," ").split(/\s[|\-–]\s|\||:|\n/);p.unshift(adaylar[i]||"");
  for(var j=0;j<p.length;j++){var t=p[j].replace(/takip et|detaylar|\bizle\b/ig,"").trim();if(t&&sade(t)===sade(slug))return t;}}
 return "";}
function guzel(s){return s.split("-").filter(Boolean).map(function(x){return x.charAt(0).toUpperCase()+x.slice(1);}).join(" ");}
function resimBul(a,kok){var g=a.querySelector("img");if(!g)return "";var u=g.getAttribute("data-src")||g.getAttribute("data-original")||g.getAttribute("data-lazy")||g.getAttribute("src")||"";return /^data:/.test(u)?"":resimAdr(u,kok);}
function listeOku(kod,yol,html){
 var K=KANAL[kod],d=belge(html),out={},tur=/program/.test(yol)?"p":"d";
 [].forEach.call(d.querySelectorAll("a[href]"),function(a){
  var u=tamAdres(a.getAttribute("href"),K.kok+yol);if(!u||u.host.replace(/^www\./,"")!==K.kok.replace("https://www.",""))return;
  var y=u.pathname.replace(/\/$/,""),slug,m,t=tur;
  if(K.tek){m=/^\/([a-z0-9-]+)$/.exec(y);if(!m||MENU.test(m[1]))return;slug=m[1];}
  else{m=K.desen.exec(y);if(!m)return;slug=m[2];if(m[1])t=m[1]==="programlar"?"p":"d";}
  var id=kod+":"+slug,o=out[id]||(out[id]={id:id,k:kod,u:K.kok+y,s:slug,t:t,ad:"",r:""}),g=a.querySelector("img");
  o.ad=o.ad||isim(slug,[a.textContent,a.getAttribute("title"),g&&g.getAttribute("alt")]);o.r=o.r||resimBul(a,K.kok);if(g)o.gk=1;
 });
 return Object.keys(out).map(function(x){return out[x];});}
// further list pages that the site itself links
function dahaListe(kod,yol,html){
 var K=KANAL[kod],o={},ds=belge(html).querySelectorAll("a[href]"),son=0;
 [].forEach.call(ds,function(a){var u=tamAdres(a.getAttribute("href"),K.kok+yol);if(!u||u.origin!==K.kok)return;
  if(kod==="show"&&/^\/(diziler|programlar)\/[a-z-]+$/.test(u.pathname))o[u.pathname]=1;
  var m=/[?&]page=(\d+)/.exec(u.search);if(m&&u.pathname===yol)son=Math.max(son,+m[1]);});
 for(var i=2;i<=Math.min(son,20);i++)o[yol+"?page="+i+"&orderby=Order%20desc,%20IxName%20asc"]=1;
 return Object.keys(o);}
function sayfaOku(x,html){
 var d=belge(html),K=KANAL[x.k],h=d.querySelector("h1"),r=resimAdr(meta(d,"og:image")||meta(d,"twitter:image"),K.kok);
 if(!r)[].some.call(d.querySelectorAll("img[alt]"),function(g){if(sade(g.getAttribute("alt")).indexOf(sade(x.s))===0){r=resimAdr(g.getAttribute("data-src")||g.getAttribute("src"),K.kok);}return !!r;});
 return {ad:isim(x.s,[h&&h.textContent,meta(d,"og:title"),d.title]),r:r,o:(meta(d,"og:description")||meta(d,"description")).replace(/\s+/g," "),
  gecerli:!K.tek||html.indexOf("/"+x.s+"/bolumler")>=0};}
function bolumOku(x,html){
 var K=KANAL[x.k],o={},s=x.s.replace(/[.*+?^${}()|[\]\\]/g,"\\$&"),d=belge(html),
 re={atv:new RegExp("^/"+s+"/(\\d+)-bolum/izle$"),now:new RegExp("^/"+s+"/bolum/(\\d+)$","i"),kanald:new RegExp("^/"+s+"/bolumler/(.+)$"),show:new RegExp("^/(?:dizi|programlar)/tum_bolumler/"+s+"-(?:sezon-(\\d+)-)?bolum-(\\d+)")}[x.k];
 [].forEach.call(d.querySelectorAll("a[href]"),function(a){var u=tamAdres(a.getAttribute("href"),K.kok);if(!u||u.origin!==K.kok)return;var m=re.exec(u.pathname.replace(/\/$/,""));if(!m)return;
  var n,z=0;if(x.k==="show"){z=+(m[1]||0);n=+m[2];}else if(x.k==="kanald"){var q=/(\d+)-bolum/.exec(m[1])||/(\d+)\.?\s*Bölüm/i.exec(a.textContent);if(!q){if(!o[u.href])o[u.href]={n:0,z:0,u:u.href,ad:a.textContent.replace(/\s+/g," ").trim().slice(0,40)||guzel(m[1])};return;}n=+q[1];}else n=+m[1];
  var oz=/^[^\wçğıöşüÇĞİÖŞÜ]*(özel bölüm)/i.exec(a.textContent);
  o[u.href]={n:n,z:z,u:u.href,ad:oz?"Özel Bölüm":""};});
 return Object.keys(o).map(function(k){return o[k];}).sort(function(a,b){return b.n-a.n;});}
function sezonOku(html){var m,e=0,r=/seasonCount=(\d+)/g;while((m=r.exec(html)))e=Math.max(e,+m[1]);return Math.min(e,60);}
function showSezonlar(html,l){var e=0;[].forEach.call(belge(html).querySelectorAll("option"),function(o){var m=/^\s*(\d+)\s*\.\s*sezon/i.exec(o.textContent);if(m)e=Math.max(e,+m[1]);});l.forEach(function(b){e=Math.max(e,b.z);});return Math.min(e,60);}
