package za.co.alphadogrsa.spotifyvpn;
import android.content.*;
import android.net.*;

public final class Boot extends BroadcastReceiver {
    static boolean enabled(Context c){return c.getSharedPreferences("vpn",0).getBoolean("enabled",false);}
    static boolean save(Context c,boolean enabled){
        return c.getSharedPreferences("vpn",0).edit().putBoolean("enabled",enabled).commit();
    }
    static boolean busy(Context c){
        ConnectivityManager cm=c.getSystemService(ConnectivityManager.class);
        for(Network n:cm.getAllNetworks()){
            NetworkCapabilities cap=cm.getNetworkCapabilities(n);
            if(cap!=null&&cap.hasTransport(NetworkCapabilities.TRANSPORT_VPN))return true;
        }
        return false;
    }
    static boolean start(Context c){
        try{
            android.util.Log.i("DeckBoot","enabled="+enabled(c)+" running="+Filter.running+" busy="+busy(c));
            if(!enabled(c)||Filter.running||busy(c))return false;
            if(VpnService.prepare(c)!=null){android.util.Log.i("DeckBoot","needs consent");return false;}
            return c.startForegroundService(new Intent(c,Filter.class))!=null;
        }catch(RuntimeException e){android.util.Log.e("DeckBoot","Start failed",e);return false;}
    }
    public void onReceive(Context c,Intent i){
        android.util.Log.i("DeckBoot","boot received");if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())||Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction()))start(c);
    }
}
