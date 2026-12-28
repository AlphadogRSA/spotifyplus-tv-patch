import unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
class UpdateContract(unittest.TestCase):
    def test_distinct_migration_package(self):
        patch=(ROOT/'patch.py').read_text()
        self.assertIn("new='za.co.alphadogrsa.spotifyplus'",patch)
        self.assertIn("versionName: 1.3.4",patch)
        self.assertIn("2340207",patch)
    def test_startup_update_check_gates_player(self):
        home=(ROOT/'Home.java').read_text()
        self.assertIn("updates.check(false)",home)
        self.assertIn("if(candidate==null)check(true)",(ROOT/"Updater.java").read_text())
        self.assertIn("if(!updateCleared||!Filter.running",home)
    def test_update_uses_physical_network_when_available(self):
        updater=(ROOT/'Updater.java').read_text()
        self.assertIn("openUpdateConnection(url)",updater)
        self.assertIn("NET_CAPABILITY_NOT_VPN",updater)
        self.assertIn("NET_CAPABILITY_VALIDATED",updater)
        self.assertIn("network.openConnection(url)",updater)
    def test_dns_recovery_preserves_enablement(self):
        updater=(ROOT/'Updater.java').read_text()
        self.assertIn("if(!Filter.running||!Boot.enabled(home))",updater)
        self.assertIn("Filter.stop(home)",updater)
        self.assertIn("finally{restoreOwnFilter();}",updater)
        self.assertIn("Boot.start(home)",updater)
        self.assertNotIn("Boot.save(home,false)",updater)
    def test_update_installer_uses_private_uri(self):
        patch=(ROOT/'patch.py').read_text()
        self.assertIn("REQUEST_INSTALL_PACKAGES",patch)
        self.assertIn("UpdateFiles",patch)
        self.assertIn("grantUriPermissions",patch)
        self.assertIn("a+'exported':'false'",patch)
if __name__=='__main__': unittest.main()


