from pathlib import Path
import xml.etree.ElementTree as ET
import re
p=Path('decoded/AndroidManifest.xml')
tree=ET.parse(p)
root=tree.getroot()
ns='http://schemas.android.com/apk/res/android'
ET.register_namespace('android',ns)
a='{'+ns+'}'
app=root.find('application')
old='com.spotify.tv.android'
new='za.co.alphadogrsa.spotifyplus'
classes='za.co.alphadogrsa.spotifyvpn'
assert root.get('package')==old
for node in [app,*app]:
    for key in ['name','targetActivity','backupAgent']:
        val=node.get(a+key,'')
        if val.startswith('.'): node.set(a+key,old+val)
    for key in ['authorities','permission','readPermission','writePermission']:
        if a+key in node.attrib:node.set(a+key,node.get(a+key).replace(old,new))
for node in root:
    if node.get(a+'name','').startswith(old+'.'):node.set(a+'name',node.get(a+'name').replace(old,new))
for provider in list(app.findall('provider')):
    if 'hush' in provider.get(a+'authorities',''):app.remove(provider)
for perm in list(root.findall('uses-permission')):
    if perm.get(a+'name')=='android.permission.DUMP':root.remove(perm)
app.set(a+'debuggable','false')
app.set(a+'allowBackup','false')
app.set(a+'label','Spotify+')
player=next(x for x in app.findall('activity') if x.get(a+'name')==old+'.SpotifyTVActivity')
for node in list(app):
    for intent in node.findall('intent-filter'):
        if any('LAUNCHER' in x.get(a+'name','') for x in intent.findall('category')):
            node.remove(intent)
home=ET.SubElement(app,'activity',{a+'name':classes+'.Home',a+'exported':'true',a+'launchMode':'singleTask',a+'screenOrientation':'landscape',a+'theme':'@android:style/Theme.Material.NoActionBar.Fullscreen'})
f=ET.SubElement(home,'intent-filter')
ET.SubElement(f,'action',{a+'name':'android.intent.action.MAIN'})
for cat in ['LAUNCHER','LEANBACK_LAUNCHER']:ET.SubElement(f,'category',{a+'name':'android.intent.category.'+cat})
for perm in ['INTERNET','ACCESS_NETWORK_STATE','FOREGROUND_SERVICE','RECEIVE_BOOT_COMPLETED','REQUEST_INSTALL_PACKAGES']:
    permission='android.permission.'+perm
    if not any(x.get(a+'name')==permission for x in root.findall('uses-permission')):
        root.insert(0,ET.Element('uses-permission',{a+'name':permission}))
service=ET.SubElement(app,'service',{a+'name':classes+'.Filter',a+'exported':'false',a+'permission':'android.permission.BIND_VPN_SERVICE'})
ET.SubElement(ET.SubElement(service,'intent-filter'),'action',{a+'name':'android.net.VpnService'})
ET.SubElement(service,'meta-data',{a+'name':'android.net.VpnService.SUPPORTS_ALWAYS_ON',a+'value':'false'})
ET.SubElement(app,'provider',{a+'name':classes+'.UpdateFiles',a+'authorities':new+'.updates',a+'exported':'false',a+'grantUriPermissions':'true'})
receiver=ET.SubElement(app,'receiver',{a+'name':classes+'.Boot',a+'exported':'false'})
events=ET.SubElement(receiver,'intent-filter')
for action in ['BOOT_COMPLETED','MY_PACKAGE_REPLACED']:
    ET.SubElement(events,'action',{a+'name':'android.intent.action.'+action})
# The player's legacy startup receiver binds its media bridge without a player.
# Only the consent-gated DNS service should be started on a TV boot.
for existing in app.findall('receiver'):
    if existing.get(a+'name')==old+'.util.BootReceiver':
        app.remove(existing)
# Stop system media discovery from binding the inactive TV player's bridge at boot.
for existing in app.findall('service'):
    if existing.get(a+'name')==old+'.service.SpotifyMediaBrowseService':
        existing.set(a+'exported','false')
        existing.set(a+'enabled','false')
        for intent in existing.findall('intent-filter'):existing.remove(intent)
root.set("package",new)
app.set(a+"name","com.spotify.tv.android.SpotifyTVApplication")
player.set(a+"name","com.spotify.tv.android.SpotifyTVActivity")
print("Component classes:", [node.get(a+"name") for node in [app,*app]])
tree.write(p,encoding='utf-8',xml_declaration=True)
y=Path('decoded/apktool.yml')
s=y.read_text()
s=re.sub(r'(?m)^  versionName: .*','  versionName: 1.3.4',s)
s=re.sub(r'(?m)^  versionCode: .*',"  versionCode: '2340207'",s)
s=re.sub(r'(?m)^  renameManifestPackage: .*\n','',s)
y.write_text(s)


