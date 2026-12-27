"use strict";
function $(i){return document.getElementById(i);}
function yap(t,x,c){var e=document.createElement(t);if(x)e.textContent=x;if(c)e.className=c;return e;}
function oku(k,v){try{return JSON.parse(localStorage.getItem(k))||v;}catch(e){return v;}}
function yaz(k,v){try{localStorage.setItem(k,JSON.stringify(v));}catch(e){}}
var bekleyen={},sayac=0;
function geldi(n,ok){var f=bekleyen[n];delete bekleyen[n];if(f)f(ok?Kopru.al(n):null);}
function getir(u){return new Promise(function(c){var n=++sayac;bekleyen[n]=c;Kopru.getir(n,u);});}
function topla(u,s,once){return new Promise(function(c){var n=++sayac;bekleyen[n]=c;Kopru.topla(n,u,s,!!once);});}
var GUN=864e5,kat=oku("katalog",{}),izle=oku("izleme",{}),favori=oku("favori",{}),videolar=null,klasor="",gor="ana",onceki="ana",tur="d",sekme="hepsi",aranan="",gorunen=[],acik=null,odak=null,son=null,yukleniyor=0,cizSaat=0;
var S={dizi:'<rect x="3" y="7" width="18" height="12" rx="2"/><path d="M8 3l4 4 4-4M9 22h6M10.5 10.5v5l4-2.5z"/>',
prog:'<rect x="9" y="3" width="6" height="11" rx="3"/><path d="M5.5 11a6.5 6.5 0 0 0 13 0M12 17.5V21M8.5 21h7"/>',
video:'<path d="M3 7a2 2 0 0 1 2-2h4l2 2.5h8a2 2 0 0 1 2 2V17a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><path d="M10.5 10.7v5l4-2.5z"/>',
kalp:'<path d="M12 20.5S3.5 15.5 3.5 9.3A4.6 4.6 0 0 1 12 6.8a4.6 4.6 0 0 1 8.5 2.5c0 6.2-8.5 11.2-8.5 11.2z"/>',
saat:'<circle cx="12" cy="12" r="8.5"/><path d="M12 7.5V12l3 2"/>',arti:'<rect x="4" y="4" width="16" height="16" rx="3"/><path d="M12 8.5v7M8.5 12h7"/>',
oynat:'<path d="M7 4.5v15l12-7.5z"/>',dis:'<path d="M14 4h6v6M20 4l-9 9M18 14v5a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V7a1 1 0 0 1 1-1h5"/>'};
function simge(a){var d=yap("div");d.innerHTML='<svg viewBox="0 0 24 24" aria-hidden="true">'+S[a]+"</svg>";return d.firstChild;}
function dugme(ad,s,f,c){var b=yap("button","",c);if(s)b.appendChild(simge(s));b.appendChild(yap("span",ad));b.onclick=function(){sec(b,true);f(b);};return b;}
function resim(e,r){e.style.backgroundImage=r?"url("+JSON.stringify(r)+")":"";}
function adi(x){return x.ad||guzel(x.s);}

// ---------- catalogue
function ekle(l){var y=false;l.forEach(function(o){var e=kat[o.id],g=o.gk;delete o.gk;if(!e){o.g=Date.now();kat[o.id]=o;y=true;}else{if(!e.ad&&o.ad){e.ad=o.ad;y=true;}if(!e.r&&o.r){e.r=o.r;y=true;}if(g&&e.t!==o.t){e.t=o.t;y=true;}e.u=o.u;}});return y;}
function katalogYenile(){
 var z=oku("zaman3",{});
 Object.keys(KANAL).forEach(function(k){
  if(Date.now()-(z[k]||0)<6*36e5)return;var gorulen={},iyi=0,acikIs=0;
  function al(yol,derin){if(gorulen[yol])return;gorulen[yol]=1;yukleniyor++;acikIs++;
   (/arsivdeki/.test(yol)?topla(KANAL[k].kok+yol,-1).then(function(h){return h||getir(KANAL[k].kok+yol);}):getir(KANAL[k].kok+yol)).then(function(h){yukleniyor--;acikIs--;if(h){var l=listeOku(k,yol,h);iyi+=l.length;if(derin)dahaListe(k,yol,h).forEach(function(y){al(y,false);});if(ekle(l))yaz("katalog",kat);}
    if(!acikIs&&iyi){z=oku("zaman3",{});z[k]=Date.now();yaz("zaman3",z);}cizSonra();});}
  KANAL[k].liste.forEach(function(y){al(y,true);});});}
function cizSonra(){clearTimeout(cizSaat);cizSaat=setTimeout(function(){if(gor==="ana")anaCiz();else if(gor==="liste"&&tur!=="v")listeCiz();},250);}
function hepsi(){return Object.keys(kat).map(function(k){return kat[k];}).filter(function(x){return !x.yok;});}
// "new" is what came later than the first filling of that channel
var ilkler={};function yeniMi(x){return x.g&&x.g-ilkler[x.k]>GUN;}
function ilkBul(){ilkler={};Object.keys(kat).forEach(function(i){var x=kat[i];if(x.g&&!(ilkler[x.k]<x.g))ilkler[x.k]=x.g;});}

// ---------- top bar
var MENU3=[["d","Diziler"],["p","Programlar"],["v","Videolarım"]];
function menuCiz(){var m=$("menu"),i=odak&&m.contains(odak)?[].indexOf.call(m.children,odak):-1;m.textContent="";
 m.appendChild(dugme("Ana sayfa","",function(){git();},gor==="ana"?"sec":""));
 MENU3.forEach(function(t){m.appendChild(dugme(t[1],"",function(){listeAc(t[0],"hepsi");},gor==="liste"&&tur===t[0]?"sec":""));});
 var a=yap("input");a.id="ara";a.type="text";a.placeholder="Dizi, program ara";a.setAttribute("aria-label",a.placeholder);a.value=aranan;
 a.oninput=function(){aranan=a.value;if(gor!=="liste"||tur==="v"){if(tur==="v")tur="d";sekme="hepsi";gor="liste";document.body.setAttribute("data-g",gor);}$("izgara").scrollTop=0;listeCiz();};
 a.onclick=function(){sec(a);a.focus();Kopru.klavye();};a.onkeydown=function(e){if(e.keyCode===13){a.blur();ilkKart();}};m.appendChild(a);if(i>=0)sec(m.children[i],true);}
function goster(g){gor=g;document.body.setAttribute("data-g",g);menuCiz();}
function git(){aranan="";goster("ana");odak=null;anaCiz();}
function ilkKart(){sec(document.querySelector("#izgara button")||$("katlar").querySelector(".sec")||$("katlar").firstChild);}

// ---------- home
function anaCiz(){
 var h=hepsi(),k=$("kartlar"),i=odak&&k.contains(odak)?[].indexOf.call(k.children,odak):-1,d=h.filter(function(x){return x.t!=="p";}).length,n=[d,h.length-d];k.textContent="";
 ["dizi","prog","video"].forEach(function(t,j){var b=yap("button","","kart");b.appendChild(simge(t));b.appendChild(yap("b",MENU3[j][1]));
  b.appendChild(yap("span",j<2?(n[j]?n[j]+(j?" program":" dizi"):yukleniyor?"Alınıyor...":"Liste alınamadı"):"USB ve cihaz"));b.onclick=function(){listeAc(MENU3[j][0],"hepsi");};k.appendChild(b);});
 var z=$("hizli");if(z.children.length<2)[["Favoriler","kalp","fav"],["Son izlenenler","saat","son"],["Son eklenenler","arti","yeni"],["Güncelleme","dis","guncelle"]].forEach(function(t){z.appendChild(dugme(t[0],t[1],function(){if(t[2]==="guncelle"){Kopru.guncelle();}else{listeAc("d",t[2]);}}));});
 var o=Object.keys(izle).filter(function(q){return kat[q]&&!kat[q].yok;}).sort(function(a,b){return izle[b].t-izle[a].t;})[0],b=$("kaldigin");b.hidden=!o;b.textContent="";
 if(o){var x=kat[o];b.appendChild(yap("small","Son izlediğiniz"));b.appendChild(yap("b",adi(x)+"  ·  "+izle[o].ad));b.onclick=function(){sec(b,true);detay(x);};}
 if(i>=0)sec(k.children[i],true);else if(!odak||!document.contains(odak))sec(k.firstChild,true);}

// ---------- list
var KATLAR=[["hepsi","Tümü"],["fav","Favoriler"],["son","Son izlenenler"],["yeni","Son eklenenler"],["atv","atv"],["show","Show TV"],["now","NOW (Fox)"],["kanald","Kanal D"]];
// favourites and history hold series and programmes together
function secim(s){return hepsi().filter(function(x){return s==="fav"?favori[x.id]:s==="son"?izle[x.id]:s==="yeni"?yeniMi(x):(x.t==="p"?"p":"d")===tur&&(s==="hepsi"||x.k===s);});}
function listeAc(t,s){tur=t;sekme=s;klasor="";aranan="";son=null;odak=null;goster("liste");$("izgara").scrollTop=0;listeCiz();if(t==="v"&&(!videolar||videolar==="izin"))videoAl();}
function kategoriler(l,secili,f){var k=$("katlar"),y=k.scrollTop,i=odak&&k.contains(odak)?[].indexOf.call(k.children,odak):-1;k.textContent="";
 l.forEach(function(c){var b=dugme(c[1],"",function(){f(c[0]);},c[0]===secili&&!aranan?"sec":"");b.appendChild(yap("small",c[2]));k.appendChild(b);});k.scrollTop=y;if(i>=0)sec(k.children[Math.min(i,l.length-1)],true);}
function listeCiz(){if(tur==="v")return videoCiz();ilkBul();
 kategoriler(KATLAR.map(function(c){return [c[0],c[1],secim(c[0]).length];}),sekme,function(s){sekme=s;aranan="";$("ara").value="";$("izgara").scrollTop=0;listeCiz();});
 var q=sade(aranan);gorunen=q?hepsi().filter(function(x){return sade(adi(x)+" "+x.s).indexOf(q)>=0;}):secim(sekme);
 gorunen.sort(q?function(){return 0;}:sekme==="son"?function(a,b){return izle[b.id].t-izle[a.id].t;}:sekme==="fav"?function(a,b){return favori[b.id]-favori[a.id];}:function(a,b){return Math.abs((a.g||0)-(b.g||0))>GUN?b.g-a.g:0;});
 izgaraCiz(gorunen.map(function(x){var b=yap("button","","k"),u=yap("u");b.x=x;b.id2=x.id;b.appendChild(u);b.appendChild(yap("i",KANAL[x.k].ad));b.appendChild(yap("span",adi(x)));if(favori[x.id]){var e=yap("em");e.appendChild(simge("kalp"));b.appendChild(e);}b.onclick=function(){sec(b,true);detay(x);};return b;}),
  q?"Bu isimde bir dizi veya program bulunamadı.":sekme==="fav"?"Bir dizinin sayfasında Favorilere ekle düğmesine basın, burada görünür.":sekme==="son"?"Açtığınız diziler burada görünür.":sekme==="yeni"?"Kanallar yeni bir dizi veya program ekleyince burada görünür.":yukleniyor?"Diziler kanalların sitelerinden alınıyor...":"Liste alınamadı. İnternet bağlantısını kontrol edip uygulamayı yeniden açın.");}
function izgaraCiz(l,bos,ek){var g=$("izgara"),y=g.scrollTop,id=odak&&odak.id2||son,s=yap("div","","sira"),ayni=null;g.className=tur==="v"&&!aranan?"video":"";
 l.forEach(function(b){s.appendChild(b);if(b.id2===id)ayni=b;});g.textContent="";g.appendChild(s);
 if(!l.length){var d=yap("div",bos,"bos");if(ek)d.appendChild(ek);g.appendChild(d);}
 g.scrollTop=y;if(!odak||!document.contains(odak))sec(ayni||s.firstChild||(ek&&l.length===0?ek:null)||$("katlar").querySelector(".sec")||$("katlar").firstChild,!ayni);tembel();}
// pictures only for what is near the screen, so that a TV with little memory keeps up
var is=0,kuyruk=[];
function tembel(){var h=innerHeight;kuyruk=[];if(gor!=="liste"||hafif)return;[].forEach.call(document.querySelectorAll(".k"),function(b){var r=b.getBoundingClientRect(),yakin=r.bottom>-h&&r.top<h*2;
  if(b.v){if(yakin&&!b.v.istendi)kuyruk.push(b);return;}
  if(yakin!==!!b.dolu){b.dolu=yakin;resim(b.firstChild,yakin?b.x.r:"");}if(r.bottom>0&&r.top<h*1.4&&eskimis(b.x))kuyruk.push(b);});isle();}
function eskimis(x){return !x.b&&Date.now()-(x.z||0)>7*GUN;}
function isle(){while(is<3&&kuyruk.length)(function(b){var x=b.x,v=b.v;
  if(v){if(v.istendi)return;v.istendi=1;is++;kopru("kucuk",v.p).then(function(r){is--;if(r){v.r=r;resim(b.firstChild,r);b.firstChild.textContent="";}isle();});return;}
  if(!eskimis(x))return;x.b=1;is++;bilgiAl(x).then(function(){is--;delete x.b;if(x.yok)cizSonra();else{b.querySelector("span").textContent=adi(x);if(b.dolu)resim(b.firstChild,x.r);if(acik===x)kunye(x);}isle();});})(kuyruk.shift());}
function bilgiAl(x){return getir(x.u).then(function(h){if(!h){x.z=Date.now()-7*GUN+6e5;return;}var s=sayfaOku(x,h);x.z=Date.now();x.yok=!s.gecerli;x.ad=x.ad||s.ad;x.r=x.k==="atv"&&x.r||s.r||x.r;x.h=s.r||x.r;x.o=s.o;saklaSonra();});}
var saklaSaat=0;function saklaSonra(){clearTimeout(saklaSaat);saklaSaat=setTimeout(function(){yaz("katalog",JSON.parse(JSON.stringify(kat,function(k,v){return k==="b"?undefined:v;})));},800);}

// ---------- own videos
function kopru(ne,a){return new Promise(function(c){var n=++sayac;bekleyen[n]=c;Kopru[ne](n,a||"");});}
function videoAl(){videolar="bekle";videoCiz();kopru("videolar").then(function(j){try{videolar=j==="izin"?"izin":JSON.parse(j)||[];}catch(e){videolar=[];}if(tur==="v"&&gor==="liste"){if(odak&&!$("menu").contains(odak))odak=null;videoCiz();}});}
function sure(s){s=Math.round(s/1000);var h=Math.floor(s/3600),d=Math.floor(s/60)%60,n=s%60;return (h?h+":"+(d<10?"0":""):"")+d+":"+(n<10?"0":"")+n;}
function videoCiz(){var l=Array.isArray(videolar)?videolar:[],kl={};l.forEach(function(v){kl[v.k]=(kl[v.k]||0)+1;});
 kategoriler([["","Tümü",l.length]].concat(Object.keys(kl).sort().map(function(k){return [k,k,kl[k]];})),klasor,function(k){klasor=k;$("izgara").scrollTop=0;videoCiz();});
 izgaraCiz(l.filter(function(v){return !klasor||v.k===klasor;}).map(function(v){var b=yap("button","","k"),u=yap("u");b.v=v;b.id2=v.p;if(v.r)resim(u,v.r);else u.appendChild(simge("video"));b.appendChild(u);if(v.d)b.appendChild(yap("i",sure(v.d)));b.appendChild(yap("span",v.a));b.onclick=function(){sec(b,true);Kopru.oynat(v.p);};return b;}),
  videolar==="bekle"?"Videolar aranıyor...":videolar==="izin"?"Kendi videolarınızı gösterebilmek için dosya izni gerekiyor.":"Video bulunamadı. USB belleği takıp yeniden arayın.",videolar==="bekle"?null:dugme(videolar==="izin"?"İzin ver":"Yeniden ara","",videoAl));}

// ---------- one title: seasons, then episodes
function kunye(x){$("dad").textContent=adi(x);$("ozet").textContent=x.o||"";resim($("dafis"),x.r);resim($("arka"),x.h||x.r);var e=$("etiket");e.textContent="";[KANAL[x.k].ad,x.t==="p"?"Program":"Dizi"].concat(izle[x.id]?["Son izlenen: "+izle[x.id].ad]:[]).forEach(function(t){e.appendChild(yap("span",t));});}
function favCiz(b,x){var f=!!favori[x.id];b.className=(f?"favori":"")+(odak===b?" odak":"");b.lastChild.textContent=f?"Favorilerden çıkar":"Favorilere ekle";}
function detay(x){acik=x;onceki=gor;son=x.id;goster("detay");$("detay").scrollTop=0;kunye(x);$("dalt").textContent="Bölümler alınıyor...";$("sezonlar").textContent=$("bolumler").textContent="";
 var d=$("dugmeler"),iz=dugme("İzle","oynat",function(){});iz.id="izle";d.textContent="";d.appendChild(iz);
 var f=dugme("","kalp",function(){if(favori[x.id])delete favori[x.id];else favori[x.id]=Date.now();yaz("favori",favori);favCiz(f,x);});d.appendChild(f);favCiz(f,x);
 d.appendChild(dugme("Kanalın sayfası","dis",function(){Kopru.ac(x.u,adi(x),true);}));sec(iz);
 if(eskimis(x)){x.b=1;bilgiAl(x).then(function(){delete x.b;if(acik===x)kunye(x);});}
 function yok(t){$("dalt").textContent=t;iz.lastChild.textContent="Kanalda aç";iz.onclick=function(){sec(iz,true);Kopru.ac(x.u,adi(x),true);};}
 var u=x.k==="show"?x.u:x.k==="now"?KANAL.now.kok+"/"+x.s+"/bolumler":x.u+"/bolumler";
 getir(u).then(function(h){if(acik!==x)return;if(!h)return yok("Bölüm listesi alınamadı. Kanalın sayfasından açabilirsiniz.");
  $("dalt").textContent="";var l=bolumOku(x,h),gr=[];
  if(x.k==="kanald"){var n=sezonOku(h);if(n>1)for(var i=n;i>0;i--)(function(i){gr.push({ad:i+". Sezon",al:function(){return kanaldSezon(x,i,n);}});})(i);else gr.push({ad:"Bölümler",l:l});}
  else if(x.k==="show"){var en=showSezonlar(h,l);if(l.length){if(!en)gr.push({ad:"Bölümler",al:function(){return showSezon(x,l,0,0);}});for(var j=en;j>0;j--)(function(j){gr.push({ad:j+". Sezon",al:function(){return showSezon(x,l,j,en);}});})(j);}}
  else{var en=l.length?l[0].n:0,B=50;for(var s=Math.floor((en-1)/B);en&&s>=0;s--)gr.push({ad:"Bölüm "+(s*B+1)+"–"+Math.min(en,(s+1)*B),l:aralik(x,Math.min(en,(s+1)*B),s*B+1)});}
  if(!gr.length||(gr[0].l&&!gr[0].l.length))return yok("Bu sayfada bölüm listesi bulunamadı. Kanalın sayfasından açabilirsiniz.");
  izleKur(x,gr,iz);gruplar(x,gr);});}
// one press: the last watched episode, else the first of a series, the newest of a programme
function izleKur(x,gr,iz){var w=izle[x.id],p=x.t==="p",g=gr[p?0:gr.length-1];
 function ata(b){iz.lastChild.textContent=(p?"Son bölümü izle":"İzle: "+(b.z>1?b.z+". Sezon ":"")+(b.ad||b.n+". Bölüm"));iz.onclick=function(){sec(iz,true);oynat(x,b);};}
 function uc(l){var n=l.filter(function(b){return b.n&&!b.ad;});if(!n.length)n=l;return p?n[0]:n[n.length-1];}
 if(w&&w.l&&w.l.length){var u=w.u||w.l[w.l.length-1];iz.lastChild.textContent="İzle: "+w.ad;iz.onclick=function(){sec(iz,true);oynat(x,{u:u,ad:w.ad,z:0});};return;}
 if(g.l)return ata(uc(g.l));
 iz.lastChild.textContent=p?"Son bölümü izle":"1. bölümden başla";iz.onclick=function(){sec(iz,true);$("dalt").textContent="İlk bölüm aranıyor, birkaç saniye sürebilir...";iz.onclick=function(){};g.al().then(function(l){if(acik!==x)return;$("dalt").textContent=l.length?"":"Bölüm bulunamadı. Aşağıdan bir sezon seçin.";if(l.length){g.l=l;ata(uc(l));oynat(x,uc(l));}else izleKur(x,gr,iz);});};}
function bolumAdi(b){return (b.z?b.z+". Sezon ":"")+(b.ad||b.n+". Bölüm");}
function oynat(x,b){var o=izle[x.id]||(izle[x.id]={l:[]}),ad=bolumAdi(b);o.t=Date.now();o.ad=ad;o.u=b.u;if(o.l.indexOf(b.u)<0)o.l.push(b.u);yaz("izleme",izle);kunye(x);
 $("izle").lastChild.textContent="İzle: "+ad;$("izle").onclick=function(){sec($("izle"),true);oynat(x,b);};
 [].forEach.call($("bolumler").children,function(e){if(e.u===b.u)e.classList.add("izlendi");});Kopru.ac(b.u,adi(x)+"  ·  "+ad,false);}
function aralik(x,a,b){var o=[];for(;a>=b;a--)o.push({n:a,z:0,u:KANAL[x.k].kok+"/"+x.s+(x.k==="atv"?"/"+a+"-bolum/izle":"/bolum/"+a)});return o;}
function kanaldSezon(x,i,n){var hepsi={},ara=function(p){return getir(x.u+"/bolumler?activeSeasonNumber="+i+"&seasonCount="+n+(p>1?"&page="+p:"")).then(function(h){var y=0;if(h)bolumOku(x,h).forEach(function(b){if(!hepsi[b.u]){hepsi[b.u]=b;y++;}});
  if(h&&y&&p<4&&/[?&](amp;)?page=2/.test(h))return ara(p+1);return Object.keys(hepsi).map(function(k){return hepsi[k];}).sort(function(a,b){return b.n-a.n;});});};return ara(1);}
// Show loads its seasons bit by bit, so the page itself is read; finished seasons are kept
function showSezon(x,ilk,s,en){var c=x.sz&&x.sz[s];if(c)return Promise.resolve(c);
 return topla(ilk[0].u,s,true).then(function(h){var l=h?bolumOku(x,h):[];if(s)l=l.filter(function(b){return b.z===s;});
  if(l.length&&s&&s<en){(x.sz=x.sz||{})[s]=l;saklaSonra();}
  return l.length?l:ilk.filter(function(b){return !s||b.z===s;});});}
function gruplar(x,gr,secili){var s=$("sezonlar");s.textContent="";gr.forEach(function(g,i){var b=yap("button",g.ad);b.onclick=function(){grupAc(x,gr,i,b);sec(b);};s.appendChild(b);});
 var i=0;if(secili)gr.forEach(function(g,j){if(g.ad===secili)i=j;});grupAc(x,gr,i,s.children[i]);}
function grupAc(x,gr,i,b){[].forEach.call($("sezonlar").children,function(e){e.classList.remove("sec");});b.classList.add("sec");var g=gr[i],k=$("bolumler");
 if(!g.l){k.textContent="Bölümler alınıyor, birkaç saniye sürebilir...";g.al().then(function(l){if(l.length)g.l=l;if(acik===x&&b.classList.contains("sec")){if(l.length)bolumCiz(x,gr,l);else{k.textContent="";$("dalt").textContent="Bu sezonun bölümleri alınamadı. Kanalın sayfasından açabilirsiniz.";}}});return;}bolumCiz(x,gr,g.l);}
function bolumCiz(x,gr,l){var k=$("bolumler"),w=izle[x.id]||{};k.textContent="";
 l.forEach(function(b){var e=yap("button",b.ad||b.n+". Bölüm",(w.l||[]).indexOf(b.u)>=0?"izlendi":"");e.u=b.u;e.onclick=function(){sec(e,true);oynat(x,b);};k.appendChild(e);});
 if(odak&&!document.contains(odak))sec(k.firstChild);}

// ---------- remote control
function sec(e,sessiz){if(!e)return;if(odak)odak.classList.remove("odak");odak=e;e.classList.add("odak");
 var a=document.activeElement;if(a&&a!==e&&a.blur&&a!==document.body)a.blur();if(sessiz)return;
 var g=$("izgara");if(e.id2&&g.contains(e)){var adim=e.offsetHeight+2*parseFloat(getComputedStyle(e).marginTop),n=Math.round((e.offsetTop-e.parentNode.offsetTop)/adim)*adim;if(n<g.scrollTop-2||n+adim>g.scrollTop+g.clientHeight+2)g.scrollTop=n;}
 else if($("dust").contains(e))$("detay").scrollTop=0;
 else e.scrollIntoView({block:"nearest",inline:"nearest"});}
function geri(){if(gor==="detay"){acik=null;goster(onceki);odak=null;if(onceki==="ana")anaCiz(),sec($("kaldigin").hidden?$("kartlar").firstChild:$("kaldigin"),true);else listeCiz();}
 else if(gor==="liste"){if(aranan){aranan="";$("ara").value="";odak=null;son=null;$("izgara").scrollTop=0;listeCiz();}else{var i=tur==="v"?2:tur==="p"?1:0;git();sec($("kartlar").children[i],true);}}
 else Kopru.kapat();}
function tus(y){
 if(y==="ara"){if(gor==="detay")geri();$("ara").click();return;}
 if(y==="tamam"){if(odak&&odak.id==="ara"&&odak===document.activeElement){odak.blur();ilkKart();}else if(odak)odak.click();return;}
 var kutu=$(gor);if(!odak||!document.contains(odak)||!(kutu.contains(odak)||(gor!=="detay"&&$("menu").contains(odak)))){sec(kutu.querySelector("button"));return;}
 if(gor==="liste"&&y==="sag"&&$("katlar").contains(odak)){var k0=[].filter.call(document.querySelectorAll(".k"),function(b){return b.id2===son&&b.getBoundingClientRect().top>0;})[0]||document.querySelector("#izgara button");if(k0)sec(k0);return;}
 if(gor==="liste"&&y==="asagi"&&$("menu").contains(odak)){ilkKart();return;}
 var r=odak.getBoundingClientRect(),cx=(r.left+r.right)/2,cy=(r.top+r.bottom)/2,en=1e9,iyi=null,yat=y==="sol"||y==="sag";
 [].forEach.call(document.querySelectorAll("#"+gor+" button"+(gor==="detay"?"":",#menu button,#menu input")),function(e){if(e===odak)return;var q=e.getBoundingClientRect();if(!q.width)return;var dx=(q.left+q.right)/2-cx,dy=(q.top+q.bottom)/2-cy,m;
  if(yat){if((y==="sol"?dx>=-2:dx<=2)||q.bottom<r.top+4||q.top>r.bottom-4)return;m=Math.abs(dx)+Math.abs(dy)*2;}
  else{if(y==="asagi"?q.top<r.bottom-6:q.bottom>r.top+6)return;m=Math.abs(dy)*20+Math.abs(dx);}
  if(gor==="liste"&&!yat&&$("katlar").contains(odak)&&$("izgara").contains(e))return;if(gor==="liste"&&!yat&&$("izgara").contains(odak)&&$("katlar").contains(e))return;
  if(m<en){en=m;iyi=e;}});
 if(gor==="liste"&&odak.id2){son=odak.id2;
  if(y==="sol"&&(!iyi||!iyi.id2)){sec($("katlar").querySelector(".sec")||$("katlar").firstChild);return;}
  // the bar stays in place while the posters scroll beneath it
  if(y==="yukari"&&$("izgara").scrollTop>2&&!(iyi&&iyi.id2)){$("izgara").scrollTop=0;return tus(y);}}
 sec(iyi);}
// while a channel's page is open the pictures are given back
var hafif=false;function hafifle(a){hafif=a;if(a){[].forEach.call(document.querySelectorAll(".k"),function(b){if(b.x){b.dolu=false;resim(b.firstChild,"");}});resim($("arka"),"");}else{if(acik)resim($("arka"),acik.h||acik.r);tembel();}}
function dondu(){katalogYenile();}
document.addEventListener("keydown",function(e){var t={37:"sol",39:"sag",38:"yukari",40:"asagi",13:"tamam"}[e.keyCode];if(t&&e.target.id!=="ara"){e.preventDefault();tus(t);}});
var ks=0;$("izgara").addEventListener("scroll",function(){clearTimeout(ks);ks=setTimeout(tembel,100);});
katalogYenile();git();
