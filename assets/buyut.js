// Lays the channel's own player over the whole screen. ne: 0 only that, 1 play/pause, 2 jump by sn seconds. Answer: "v|..." video, "i" foreign frame, "" nothing yet
(function(ne,sn){
 var W=innerWidth,H=innerHeight,i,k=window.__kap,imp=function(e,o){for(var p in o)e.style.setProperty(p,o[p],"important");};
 function alan(e){var r=e.getBoundingClientRect();return r.width*r.height;}
 function icVideo(f){try{return f.contentDocument&&f.contentDocument.querySelector("video");}catch(e){return null;}}
 function enBuyuk(l,sart){var b=null,a=0;for(var j=0;j<l.length;j++){var s=alan(l[j]);if(s>a&&sart(l[j])){a=s;b=l[j];}}return b;}
 // a cookie question must be answered by the person before the player starts
 function soru(){var l=document.querySelectorAll('[id*=consent i],[class*=consent i],[id*=cookie i],[class*=cookie i],[id*=cerez i],[class*=cerez i],[id*=onetrust i],[id*=efilli i],[class*=efilli i],[class*=cmp i]');
  for(var j=0;j<l.length;j++){var c=getComputedStyle(l[j]);if(c.position==="fixed"&&c.visibility!=="hidden"&&c.display!=="none"&&+c.opacity>.1&&c.pointerEvents!=="none"&&alan(l[j])>W*H*.05)return true;}return false;}
 if(k&&!document.contains(k.kap))k=window.__kap=null;
 function gor(e){var r=e.getBoundingClientRect(),c=getComputedStyle(e);return r.width>=W*.3&&r.height>=100&&c.visibility!=="hidden";}
 // the ad frame was taken for the player and the real video came later
 if(k&&k.f&&!icVideo(k.f)){var gv=enBuyuk(document.querySelectorAll("video"),function(e){return (e.currentSrc||e.src)&&(k.kap.contains(e)||gor(e));});if(gv){if(k.kap.contains(gv)){k.f=null;k.ic=gv;}else k=window.__kap=null;}}
 // the play button of the page: it lies on a large picture in player shape
 function oynatDugmesi(){var l=document.querySelectorAll('button,[role=button],[class*=play i],[class*=oynat i],[id*=play i]'),b=null,en=0;
  for(var j=0;j<l.length;j++){var e=l[j],r=e.getBoundingClientRect(),c=getComputedStyle(e),t=(e.getAttribute("aria-label")||"")+" "+(e.title||"")+" "+(typeof e.className==="string"?e.className:"")+" "+e.id+" "+(e.textContent.length<40?e.textContent:"");
   if(!/play|oynat/i.test(t)||/display|playlist|autoplay|fragman|canl/i.test(t)||r.width<20||r.height<20||c.visibility==="hidden"||c.display==="none")continue;
   var a=e.closest("a[href]");if(a&&!/^(#|javascript)/i.test(a.getAttribute("href")))continue;
   for(var p=e,n=0;p&&n<6;p=p.parentElement,n++){var q=p.getBoundingClientRect(),o=q.width/q.height;if(q.width>=W*.35&&q.height>=150&&o>1.2&&o<2.6){var kart=[].some.call(p.querySelectorAll('a[href]'),function(z){return !/^(#|javascript)/i.test(z.getAttribute('href'))&&alan(z)>q.width*q.height*.4;});if(kart)break;var s=q.width*q.height;if(s>en){en=s;b=e;}break;}}}
  return b;}
 function bas(e){var r=e.getBoundingClientRect();if(r.top<0||r.bottom>H){e.scrollIntoView({block:"center"});r=e.getBoundingClientRect();}return "b|"+((r.left+r.right)/2/W).toFixed(4)+"|"+((r.top+r.bottom)/2/H).toFixed(4);}
 if(!k){var dg=oynatDugmesi(),oy=enBuyuk(document.querySelectorAll("video"),function(e){return !e.paused&&e.readyState>1&&gor(e);});if(dg&&!oy&&(window.__bas=(window.__bas||0)+1)<24)return soru()?"c":bas(dg);}
 if(!k){
  var v=enBuyuk(document.querySelectorAll("video"),function(e){var r=e.getBoundingClientRect();return r.width>=W*.3&&r.height>=100;}),f=null,kap;
  if(!v)f=enBuyuk(document.querySelectorAll("iframe"),function(e){var r=e.getBoundingClientRect(),o=r.width/r.height;return r.width>=W*.35&&o>1.2&&o<2.5&&!/ads|doubleclick|syndication|consent/i.test((e.src||"")+e.id+e.name);});
  if(!v&&!f)return soru()?"c":"";
  kap=v||f;var a0=alan(kap);
  while(kap.parentElement&&kap.parentElement!==document.body){var a1=alan(kap.parentElement);if(a1>a0*1.3||(a1>0&&a1<a0*.5))break;kap=kap.parentElement;}
  k=window.__kap={kap:kap,ic:v||f,f:f};
 }
 // nothing around the player may clip or cover it
 for(var e=k.kap;e&&e!==document.body;e=e.parentElement){
  var p=e.parentElement;if(!p)break;
  if(e!==k.kap)imp(e,{transform:"none",filter:"none",perspective:"none",contain:"none","will-change":"auto","backdrop-filter":"none","clip-path":"none",overflow:"visible","z-index":"2147483646",opacity:"1"});
  for(i=0;i<p.children.length;i++){var c=p.children[i];if(c===e||/^(SCRIPT|STYLE|LINK)$/.test(c.tagName))continue;
   var izin=/consent|cookie|cerez|cmp|kvkk|onetrust|efilli/i.test(c.id+" "+c.className)||(c.textContent.length<9000&&/(çerez|cookie|kişisel veri)/i.test(c.textContent)&&/(kabul|onay|izin ver|accept)/i.test(c.textContent)&&getComputedStyle(c).position==="fixed");
   if(izin)continue;if(c.style.visibility!=="hidden")imp(c,{visibility:"hidden"});}
 }
 imp(document.documentElement,{overflow:"hidden",background:"#000"});imp(document.body,{overflow:"hidden",background:"#000",transform:"none"});
 imp(k.kap,{position:"fixed",left:"0",top:"0",right:"0",bottom:"0",width:"100%",height:"100%","max-width":"none","max-height":"none","min-width":"0","min-height":"0",margin:"0",padding:"0",transform:"none","z-index":"2147483646",background:"#000",visibility:"visible"});
 for(e=k.ic;e&&e!==k.kap;e=e.parentElement)imp(e,{width:"100%",height:"100%","max-width":"none","max-height":"none",padding:"0",margin:"0"});
 if(k.ic.tagName==="VIDEO")imp(k.ic,{"object-fit":"contain"});
 if(!k.haber||k.w!==W||k.h!==H){k.haber=1;k.w=W;k.h=H;try{dispatchEvent(new Event("resize"));}catch(e){}}
 var vid=k.f?icVideo(k.f):null;
 if(!k.f){var l=k.kap.querySelectorAll("video");vid=k.ic;for(i=0;i<l.length;i++)if(!l[i].paused&&l[i].readyState>1&&alan(l[i])>0)vid=l[i];}
 if(!vid)return soru()?"c":"i";
 if(vid.paused&&!vid.currentTime&&ne===0&&soru())return "c";
 if(ne===3){if(vid.paused&&vid.currentSrc){var s0=vid.play();if(s0&&s0.catch)s0.catch(function(){});}ne=0;}
 var uzun=vid.duration>600||vid.duration===Infinity;
 if(uzun&&!k.ses){k.ses=1;vid.muted=false;}
 if(ne===1){if(vid.readyState===0&&!vid.currentSrc)return "i";if(vid.paused){var s=vid.play();if(s&&s.catch)s.catch(function(){});}else vid.pause();}
 if(ne===2&&uzun&&isFinite(vid.duration))vid.currentTime=Math.max(0,Math.min(vid.duration-2,vid.currentTime+sn));
 // once it runs, what lies hidden around it is taken out, so that a TV has the memory for the film
 if(!k.bos&&!vid.paused&&vid.currentTime>2){k.bos=1;var g=document.querySelectorAll("iframe");for(i=0;i<g.length;i++)if(!k.kap.contains(g[i])&&!/consent|cmp|cookie/i.test(g[i].id+g[i].name+g[i].src))g[i].remove();}
 return "v|"+(vid.paused?1:0)+"|"+(uzun?1:0)+"|"+Math.floor(vid.currentTime||0)+"|"+(isFinite(vid.duration)?Math.floor(vid.duration):0);
})
