"""Original v1.3.0.9 extension dex is isolated; refuse mixed or unexpected input."""
import struct, sys, zipfile
from pathlib import Path
def definitions(d):
 def u(i):return struct.unpack_from('<I',d,i)[0]
 def text(index):
  off=u(u(60)+4*index)
  while d[off]&128:off+=1
  off+=1
  return d[off:d.index(b'\0',off)].decode('utf8','replace')
 types=[text(u(u(68)+4*i)) for i in range(u(64))]
 return [types[u(u(100)+32*i)] for i in range(u(96))]
if sys.argv[1]=='--verify':
 with zipfile.ZipFile(sys.argv[2]) as z:
  all_defs=[cls for n in z.namelist() if n.startswith('classes') and n.endswith('.dex') for cls in definitions(z.read(n))]
  for name in ['Ldev/aurora/tvpatch/Hooks;','Ldev/aurora/tvpatch/NativeSettings;','Lza/co/alphadogrsa/spotifyvpn/SettingsBridge;']:
   assert all_defs.count(name)==1,name
  assert not any(c.startswith(('Ldev/aurora/tvpatch/AudioDsp','Ldev/aurora/tvpatch/GraphicEq','Ldev/aurora/tvpatch/HushIntegration','Ldev/aurora/tvpatch/hush/')) for c in all_defs)
  assert 'assets/alphadog-rsa-logo-v2.webp' in z.namelist()
  assert 'assets/spotifyplus-settings.js' in z.namelist()
 print('Native settings, logo and removed EQ/Hush class definitions verified')
else:
 p=Path(sys.argv[1]);defs=definitions(p.read_bytes())
 assert len(defs)==65 and all(c.startswith('Ldev/aurora/tvpatch/') for c in defs),'Input extension DEX was not isolated'
 assert 'Ldev/aurora/tvpatch/Hooks;' in defs
 p.unlink()
 print('Removed verified old extension DEX (65 classes); preserved original player DEX files')
