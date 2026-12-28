import re
import unittest
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
class LaunchContract(unittest.TestCase):
    def test_first_launch_requests_android_permission_without_extra_tap(self):
        home = (ROOT / "Home.java").read_text()
        create = home.split("public void onCreate(Bundle state)",1)[1].split("void requestVpn()",1)[0]
        self.assertIn("timer.post", create)
        self.assertIn("requestVpn()", create)
    def test_launch_gate_and_retry_are_explicit(self):
        home = (ROOT / "Home.java").read_text()
        self.assertIn("launch.setEnabled(active)", home)
        self.assertIn("if(Filter.running)", home)
        self.assertIn("Stop filtering and exit", home)
    def test_stop_closes_tun_before_requesting_service_stop(self):
        home = (ROOT / "Home.java").read_text()
        filter_src = (ROOT / "Filter.java").read_text()
        self.assertIn("Filter.stop(this)", home)
        self.assertIn("closeTransport();stopSelf();", filter_src)
        self.assertIn("if(tun!=null)tun.close()", filter_src)
    def test_launcher_brand(self):
        self.assertIn("app.set(a+'label','Spotify+')", (ROOT / "patch.py").read_text())
if __name__ == "__main__": unittest.main()
