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
            if(!enabled(c)||Filter.running||busy(c)||VpnService.prepare(c)!=null)return false;
            return c.startForegroundService(new Intent(c,Filter.class))!=null;
        }catch(RuntimeException e){return false;}
    }
    public void onReceive(Context c,Intent i){
        if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())||Intent.ACTION_MY_PACKAGE_REPLACED.equals(i.getAction()))start(c);
    }
}
