// Runs step by step inside the channel's own list page: choose the season, press "show more" until nothing new comes.
(function(no,S){
 var i,d=window.__dr;if(!d||d.no!==no)d=window.__dr={no:no,son:-1,bos:0,tur:0,sec:false};
 var v=document.querySelectorAll("video,audio");for(i=0;i<v.length;i++)try{v[i].pause();}catch(e){}
 if(document.readyState==="loading")return null;
 d.tur++;
 if(S>0&&!d.sec){
  var s=document.querySelectorAll("select"),k=null,n=-1;
  for(i=0;i<s.length&&!k;i++)for(var j=0;j<s[i].options.length;j++)if(new RegExp("^\\s*"+S+"\\s*\\.\\s*sezon","i").test(s[i].options[j].text)){k=s[i];n=j;}
  if(k){d.sec=true;if(k.selectedIndex!==n){k.selectedIndex=n;k.dispatchEvent(new Event("input",{bubbles:true}));k.dispatchEvent(new Event("change",{bubbles:true}));return null;}}
  else if(d.tur<12)return null;else d.sec=true;
 }
 var a=document.querySelectorAll(S<0?'a[href*="/tanitim/"]':'a[href*="/tum_bolumler/"]'),h={},c=0,o="";
 for(i=0;i<a.length;i++){var u=a[i].getAttribute("href");if(S>0&&u.indexOf("-sezon-"+S+"-")<0)continue;if(!h[u]){h[u]=1;c++;}o+=a[i].outerHTML;}
 var b=document.querySelectorAll("button,a,[role=button]"),dugme=null;
 for(i=0;i<b.length;i++)if(/^\s*daha fazla g[öo]ster\s*$/i.test(b[i].textContent)&&b[i].offsetParent!==null&&!b[i].disabled)dugme=b[i];
 if(c>d.son){d.son=c;d.bos=0;if(dugme&&c)dugme.click();return null;}
 d.bos++;
 if(d.bos===4&&dugme&&c)dugme.click();
 return d.bos>=(c?(dugme?9:3):14)?o:null;
})
