import unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
class LaunchContract(unittest.TestCase):
 def test_first_launch_checks_update_before_dns(self):
  home=(ROOT/"Home.java").read_text()
  self.assertIn("updates.check(false)",home)
  self.assertIn("void requiredCheckPassed()",home)
  self.assertIn("updateCleared=true",home)
  self.assertIn("if(!updateCleared",home)
 def test_player_launch_gate(self):
  home=(ROOT/"Home.java").read_text()
  self.assertIn("if(!updateCleared||!Filter.running||!Boot.enabled(this)",home)
  self.assertIn("void launchPlayer()",home)
  self.assertIn("dnsProblem",home)
 def test_stop_closes_tun_before_requesting_service_stop(self):
  bridge=(ROOT/"SettingsBridge.java").read_text()
  filter_src=(ROOT/"Filter.java").read_text() if (ROOT/"Filter.java").exists() else ""
  self.assertIn("Filter.stop(a)",bridge)
  self.assertIn("closeTransport();stopSelf();",filter_src)
  self.assertIn("if(tun!=null)tun.close()",filter_src)
 def test_launcher_brand(self):
  self.assertIn("app.set(a+'label','Spotify+')",(ROOT/"patch.py").read_text())
if __name__=="__main__": unittest.main()
