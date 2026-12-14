(function(){
  var lang='LANG_CODE', dict=DICTIONARY;
  document.documentElement.lang=lang;
  if(lang==='en')return;
  function t(s){
    var key=s.trim();
    if(Object.prototype.hasOwnProperty.call(dict,key))return s.replace(key,dict[key]);
    if(/^(Discharging|Charging|Solar Scheiber|WARNING: low voltage|IBS SOC may)/.test(s))
      return s.replace(/Discharging|Charging|WARNING: low voltage|IBS SOC may be inaccurate|\(only 1 of 2 batteries measured\)/g,function(k){return dict[k]||k;});
    if(/^Status:/.test(s))return s.replace('Status:',lang==='pl'?'Stan:':'État :').replace('Last event:',lang==='pl'?'Ostatnie zdarzenie:':'Dernier événement :').replace('Messages:',lang==='pl'?'Wiadomości:':'Messages :');
    if(/^Inside:/.test(s))return s.replace('Inside',dict.Inside);
    if(/^(Confirmed:|No confirmation:|Scheiber rejected command:|Unable to open WebSocket:)/.test(s))
      return s.replace('Confirmed:',lang==='pl'?'Potwierdzono:':'Confirmé :').replace('No confirmation:',lang==='pl'?'Brak potwierdzenia:':'Sans confirmation :').replace('Check the physical device.',lang==='pl'?'Sprawdź urządzenie.':'Vérifiez l’appareil.').replace('Scheiber rejected command:',lang==='pl'?'Scheiber odrzucił polecenie:':'Commande refusée par Scheiber :').replace('Unable to open WebSocket:',lang==='pl'?'Błąd WebSocket:':'Erreur WebSocket :').replace(/Lights|Water pump|Pump/g,function(k){return dict[k];});
    return s;
  }
  function visit(n){
    if(n.nodeType===3){var s=t(n.nodeValue);if(s!==n.nodeValue)n.nodeValue=s;return;}
    if(n.nodeType!==1||/^(SCRIPT|STYLE|INPUT|TEXTAREA)$/.test(n.nodeName))return;
    if(n.hasAttribute('aria-label'))n.setAttribute('aria-label',t(n.getAttribute('aria-label')));
    for(var c=n.firstChild;c;c=c.nextSibling)visit(c);
  }
  visit(document.body);
  new MutationObserver(function(records){
    records.forEach(function(r){
      if(r.type==='characterData')visit(r.target);
      for(var i=0;i<r.addedNodes.length;i++)visit(r.addedNodes[i]);
    });
  }).observe(document.body,{subtree:true,childList:true,characterData:true});
})();
