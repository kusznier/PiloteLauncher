"""Bundle a verified revision of the owner's dashboard and an isolated demo."""
import hashlib
import pathlib
import sys
import urllib.request

revision = "f3006538c55f90ef8aa1b933703304be6eefd0a7"
source = f"https://raw.githubusercontent.com/kusznier/Pilote_camper_web_interface/{revision}/index.html"
data = (pathlib.Path(sys.argv[1]).read_bytes() if len(sys.argv)>1
        else urllib.request.urlopen(source, timeout=30).read())
if hashlib.sha256(data).hexdigest() != "261cc7aeb06869ac894f8cc5df461df507434207ab4203abbbf76c7c689f9b00":
    raise ValueError("Unexpected panel version")
css = pathlib.Path("tablet.css").read_bytes()
data = data.replace(b"</head>", b"<style>" + css + b"</style></head>")
clock = b'<div id="current-time"'
assert data.count(clock) == 1
data = data.replace(clock, pathlib.Path("wifi.html").read_bytes() + clock)
# Suspend DOM updates, leaving controller keepalives and stale data checks intact.
assert data.count(b"  function render() {") == 1
data = data.replace(b"  function render() {", b"""
  var piloteIdle=false, piloteDirty=false;
  window.piloteSaver=function(idle){
    piloteIdle=idle;
    if(!idle && piloteDirty){piloteDirty=false;render();}
  };
  function render() {
    if(piloteIdle){piloteDirty=true;return;}""")
data = data.replace(b"function queueRender() {", b"function queueRender() { if(piloteIdle){piloteDirty=true;return;}")
data = data.replace(b"var now=new Date();document.getElementById('current-time')",b"var now=new Date();if(!piloteIdle)document.getElementById('current-time')")
assets = pathlib.Path("build/assets")
assets.mkdir(parents=True, exist_ok=True)
demo = data.decode().replace("<head>", """<head>
<meta http-equiv="Content-Security-Policy" content="default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src data:; connect-src 'none'; form-action 'none'">""")
a = demo.index("  function connect() {")
b = demo.index("  function toggleDemo", a)
demo = demo[:a] + "  function connect() {toast('Offline demo');}\n" + demo[b:]
demo = demo.replace("new WebSocket(state.url)", "null")
demo = demo.replace('data-action="connect">Connect (live mode)', 'disabled>Offline demo')
demo = demo.replace('data-action="disconnect"', 'disabled').replace('id="auto-connect"', 'disabled id="auto-connect"')
assert "new WebSocket" not in demo and "state.mode='live'" not in demo

import json
rows = [line.split("|") for line in pathlib.Path("translations.txt").read_text().splitlines()]
script = pathlib.Path("translate.js").read_text()
for i, lang in enumerate(("en", "pl", "fr")):
    labels = {row[0]:row[i] for row in rows}
    local = script.replace("LANG_CODE",lang).replace("DICTIONARY",json.dumps(labels,ensure_ascii=False))
    confirm = ["Enable physical camper controls?\\n\\nThe buttons can turn the pump, lighting, or AUX on or off.",
               "Włączyć sterowanie kamperem?\\n\\nPrzyciski mogą włączyć lub wyłączyć pompę, światła i AUX.",
               "Activer les commandes réelles ?\\n\\nLes boutons permettent d’allumer ou de couper la pompe, l’éclairage et AUX."]
    for name,html in (("panel",data.decode()),("demo",demo)):
        assert confirm[0] in html
        result = html.replace(confirm[0],confirm[i]).replace("</body>","<script>"+local+"</script></body>")
        (assets/f"{name}-{lang}.html").write_text(result,encoding="utf-8")
        # Browser edition does not have the Android network callback.
        start=result.index('<svg id="wifi"')
        result=result[:start]+result[result.index("</svg>",start)+6:]
        target=pathlib.Path("build/browser")
        target.mkdir(exist_ok=True)
        (target/f"{name}-{lang}.html").write_text(result,encoding="utf-8")
