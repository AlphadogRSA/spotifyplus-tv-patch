const { chromium } = require('playwright');
const fs = require('node:fs');
const assert = require('node:assert/strict');
const path = require('node:path');
(async()=>{
 const browser=await chromium.launch();
 try{
  const page=await browser.newPage({viewport:{width:1280,height:720}});
  await page.route('**/*',r=>r.abort());
  await page.setContent('<div data-testid="top-menu"><button data-testid="top-menu--settings">Settings</button></div><div data-testid="profile-menu"><div class="profile-menu-item"><button class="list-button list-button--focused native-settings-example"><span>Account</span><p class="profile-menu-item__subtitle">Account</p></button></div></div>');
  await page.evaluate(()=>{window.calls=[];window.SpotifyPlusSettings={action:a=>calls.push(a),focus(){}}});
  const script=fs.readFileSync(path.join(__dirname,'../assets/spotifyplus-settings.js'),'utf8');
  await page.evaluate(({script})=>(0,eval)('('+script+')')({theme:1,blurArtwork:true,motion:true,hideUpgrade:true,muteAds:true,dnsStatus:'AdGuard active · Auto-start on',updateStatus:'Check now',stopStatus:'Stop DNS and exit',sleep:'Off',version:'1.3.4'}),{script});
  const section=page.locator('#sptv-native-settings');
  assert.equal(await section.locator('button').count(),10);
  for(const action of ['dns','updates','stopDns']){
    const row=section.locator('[data-sptv-action="'+action+'"]');
    assert.ok(await row.isVisible());
    assert.ok((await row.getAttribute('class')).includes('list-button'));
    assert.ok(await row.locator('p.profile-menu-item__subtitle').isVisible());
    await row.click();
  }
  assert.deepEqual(await page.evaluate(()=>window.calls),['dns','updates','stopDns']);
  assert.equal(await section.locator('[data-sptv-action="audio"],[data-sptv-action="hush"],[data-sptv-action="hushSetup"]').count(),0);
  assert.equal(await section.locator('[data-sptv-action="dns"] p').textContent(),'AdGuard active · Auto-start on');
  await section.locator('[data-sptv-action="theme"]').focus();
  await page.keyboard.press('ArrowDown');
  assert.equal(await page.evaluate(()=>document.activeElement.dataset.sptvAction),'blur');
  console.log('Native Settings controls, style, action routing, and removed EQ/Hush passed');
 }finally{await browser.close();}
})().catch(e=>{console.error(e);process.exitCode=1});
