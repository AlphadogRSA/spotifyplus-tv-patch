package za.co.alphadogrsa.spotifydns;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.Arrays;

public class Home extends Activity {
    static final String PLAYER="com.spotify.tv.android", HOST="dns.adguard-dns.com";
    static final String MODE="private_dns_mode", SERVER="private_dns_specifier";
    static final String GRANT="adb shell pm grant za.co.alphadogrsa.spotifydns android.permission.WRITE_SECURE_SETTINGS";
    LinearLayout column;
    TextView status;
    Button launch;
    SharedPreferences saved;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    TextView label(String value,int size,int color){
        TextView t=new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setPadding(0,dp(4),0,dp(5)); column.addView(t); return t;
    }
    Button action(String value,Runnable r){
        Button b=new Button(this); b.setText(value); b.setAllCaps(false);
        b.setGravity(Gravity.CENTER_VERTICAL); b.setPadding(dp(20),0,dp(20),0);
        b.setTextSize(17);
        b.setOnFocusChangeListener((v,f)->paint(b,f)); paint(b,false);
        b.setOnClickListener(v->r.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(50));
        p.topMargin=dp(6); column.addView(b,p); return b;
    }
    void paint(Button b,boolean f){
        GradientDrawable d=new GradientDrawable(); d.setCornerRadius(dp(12));
        d.setColor(f?0xff71f4c4:0xff203239); b.setBackground(d);
        b.setTextColor(f?0xff07201b:0xfff3faf8);
    }
    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);refresh();launch.requestFocus();}
    public void onCreate(Bundle state){
        super.onCreate(state);
        saved=getSharedPreferences("original",0);
        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(0xff0c171d);
        column=new LinearLayout(this); column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(56),dp(28),dp(56),dp(34)); scroll.addView(column);
        label("ALPHADOG RSA     /     TV     1.3.1.0",13,0xff71f4c4);
        label("Spotify+ TV",32,Color.WHITE).setTypeface(Typeface.DEFAULT_BOLD);
        launch=action("Continue to Spotify+",()->open(new Intent().setClassName(this,"com.spotify.tv.android.SpotifyTVActivity")));
        status=label("",16,0xffc3d7df);
        action("Enable ad blocker  •  AdGuard DNS",()->confirm("Enable filtering?",
            "This sends TV-wide DNS requests to "+HOST+". It filters some ad and tracker domains. In-stream ads can remain. If internet access fails, return here and restore DNS.",true));
        action("Disable filtering  •  Restore previous DNS",()->confirm("Restore DNS?","This replaces the current TV DNS settings with the saved values.",false));
        action("Spotify+ ad controls",()->info("Spotify+ settings","In Spotify+ open Settings → Spotify+ TV → Mute detected ads. Hush helper setup is unavailable in this preview."));
        action("DNS permission setup",()->info("One-time setup","From an authorised ADB computer connected to this TV, run:\n\n"+GRANT+"\n\nThis grants Spotify+ DNS permission to change protected settings. Disable debugging after setup."));
        setContentView(scroll); launch.requestFocus();
    }
    public void onResume(){super.onResume();refresh();}
    void refresh(){
        String mode=read(MODE);
        status.setText(("hostname".equals(mode)&&HOST.equals(read(SERVER))?"Ad blocker configured    /    ":"")+"Private DNS    /    "+("hostname".equals(mode)?read(SERVER):mode==null?"System default":mode)
            +(saved.contains("backup")?"    •    Backup available":""));
    }
    void info(String title,String body){
        if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("OK",null).show();
    }
    void open(Intent i){
        try{startActivity(i);}catch(RuntimeException e){info("Could not open","Check your TV's app permissions and installer settings.");}
    }
    String read(String k){return Settings.Global.getString(getContentResolver(),k);}
    boolean set(String k,String value){
        try{return Settings.Global.putString(getContentResolver(),k,value)&&java.util.Objects.equals(value,read(k));}
        catch(RuntimeException e){return false;}
    }
    void confirm(String title,String body,boolean enable){
        if(!enable&&!saved.contains("backup")){info("No backup","No DNS change has been saved on this TV.");return;}
        if(checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS")!=PackageManager.PERMISSION_GRANTED){
            info("ADB permission required",GRANT);return;
        }
        new AlertDialog.Builder(this).setTitle(title).setMessage(body)
        .setNegativeButton("Cancel",null).setPositiveButton("Confirm",(d,w)->applyDns(enable)).show();
    }
    void applyDns(boolean enable){
        String oldMode=read(MODE),oldHost=read(SERVER);
        if(enable&&!saved.contains("backup")&&!saved.edit().putBoolean("backup",true)
            .putString(MODE,oldMode).putString(SERVER,oldHost).commit()){
            info("Stopped","Could not save original DNS.");return;
        }
        if(set(SERVER,enable?HOST:saved.getString(SERVER,null))&&set(MODE,enable?"hostname":saved.getString(MODE,null))){
            if(!enable)saved.edit().clear().commit();
            info("Settings saved","Test internet access and playback now.");
        }else{
            boolean rolled=set(SERVER,oldHost)&set(MODE,oldMode);
            info("DNS change failed",rolled?"Previous settings restored.":"Check the TV network settings. The backup is retained.");
        }
        refresh();
    }
}
