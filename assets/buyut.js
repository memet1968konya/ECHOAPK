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
 return "v|"+(vid.paused?1:0)+"|"+(uzun?1:0)+"|"+Math.floor(vid.currentTime||0)+"|"+(isFinite(vid.duration)?Math.floor(vid.duration):0);
})
