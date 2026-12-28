import unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
class StartupContract(unittest.TestCase):
 def test_mandatory_check_precedes_player(self):
  s=(ROOT/'Home.java').read_text()
  self.assertIn('updates.check(false)',s)
  self.assertIn('if(!updateCleared',s)
  self.assertIn('requiredCheckPassed',s)
  self.assertIn('new ProgressBar',s)
  self.assertIn('alphadog-rsa-logo-v2.webp',s)
  self.assertNotIn('Continue to Spotify+',s)
 def test_native_settings_replaces_welcome_controls(self):
  s=(ROOT.parent/'player/assets/spotifyplus-settings.js').read_text()
  for item in ['DNS filtering','Check for updates','Stop filtering and exit']:self.assertIn(item,s)
  self.assertNotIn('Graphic equalizer',s)
  h=(ROOT.parent/'player/src/dev/aurora/tvpatch/Hooks.java').read_text()
  for forbidden in ['AudioDsp','GraphicEqView','showAudio','HushIntegration']:self.assertNotIn(forbidden,h)
 def test_malformed_metadata_not_accepted(self):
  s=(ROOT/'Updater.java').read_text()
  self.assertIn('UpdatePolicy.validTag(tag)',s)
  self.assertIn('home.requiredCheckPassed()',s)
if __name__=='__main__':unittest.main()
