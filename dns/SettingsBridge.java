package za.co.alphadogrsa.spotifyvpn;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;

/** Fixed native player-settings actions, called only by the trusted player bridge. */
public final class SettingsBridge {
    private SettingsBridge(){}
    public static String dnsStatus(Context c){
        return Filter.running&&Boot.enabled(c)?"AdGuard active · Auto-start on":"DNS setup required";
    }
    public static void openStartup(Activity a){
        a.startActivity(new Intent(a,Home.class));
    }
    public static void dns(Activity a){
        new AlertDialog.Builder(a).setTitle("DNS filtering").setMessage(dnsStatus(a)+"\n\nSystem DNS lookups use AdGuard over HTTPS. Music and video use your normal connection. Android permits one active VPN at a time.")
            .setPositiveButton("Retry setup",(d,w)->openStartup(a)).setNegativeButton("Close",null).show();
    }
    public static void stop(Activity a){
        new AlertDialog.Builder(a).setTitle("Stop filtering and exit?").setMessage("DNS filtering and automatic startup will stop until Spotify+ is opened again.")
            .setPositiveButton("Stop and exit",(d,w)->{Boot.save(a,false);Filter.stop(a);a.finishAndRemoveTask();}).setNegativeButton("Cancel",null).show();
    }
}
