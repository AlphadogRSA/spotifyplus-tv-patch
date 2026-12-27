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
new='za.co.alphadogrsa.spotifydns'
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
app.set(a+'debuggable','false')
app.set(a+'allowBackup','false')
app.set(a+'label','Spotify+ DNS')
player=next(x for x in app.findall('activity') if x.get(a+'name')==old+'.SpotifyTVActivity')
for node in list(app):
    for intent in node.findall('intent-filter'):
        if any('LAUNCHER' in x.get(a+'name','') for x in intent.findall('category')):
            node.remove(intent)
home=ET.SubElement(app,'activity',{a+'name':new+'.Home',a+'exported':'true',a+'launchMode':'singleTask',a+'screenOrientation':'landscape',a+'theme':'@android:style/Theme.Material.NoActionBar.Fullscreen'})
f=ET.SubElement(home,'intent-filter')
ET.SubElement(f,'action',{a+'name':'android.intent.action.MAIN'})
for cat in ['LAUNCHER','LEANBACK_LAUNCHER']:ET.SubElement(f,'category',{a+'name':'android.intent.category.'+cat})
root.insert(0,ET.Element('uses-permission',{a+'name':'android.permission.WRITE_SECURE_SETTINGS'}))
tree.write(p,encoding='utf-8',xml_declaration=True)
y=Path('decoded/apktool.yml')
s=y.read_text()
s=re.sub(r'(?m)^  versionName: .*','  versionName: 1.3.1.0',s)
s=re.sub(r'(?m)^  versionCode: .*',"  versionCode: '2340201'",s)
if 'renameManifestPackage:' in s:s=re.sub(r'(?m)^  renameManifestPackage: .*','  renameManifestPackage: '+new,s)
else:s=s.replace('packageInfo:', 'packageInfo:\n  renameManifestPackage: '+new)
y.write_text(s)
