package za.co.alphadogrsa.spotifyvpn;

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
    LinearLayout column;
    TextView status;
    Button launch;
    Button enable, disable;
    boolean requesting;
    Updater updates;
    long startDeadline;
    final android.os.Handler timer=new android.os.Handler(android.os.Looper.getMainLooper());
    final Runnable tick=new Runnable(){public void run(){refresh();timer.postDelayed(this,1000);}};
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
    @Override protected void onNewIntent(Intent i){
        super.onNewIntent(i);
        refresh();
        if(!Filter.running)requestVpn();
    }
    public void onCreate(Bundle state){
        super.onCreate(state);
        if(state!=null)requesting=state.getBoolean("requesting",false);

        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(0xff0c171d);
        column=new LinearLayout(this); column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(56),dp(28),dp(56),dp(34)); scroll.addView(column);
        label("ALPHADOG RSA     /     TV     1.3.3",13,0xff71f4c4);
        label("Spotify+",32,Color.WHITE).setTypeface(Typeface.DEFAULT_BOLD);
        launch=action("Continue to Spotify+",()->{
            if(Filter.running)open(new Intent().setClassName(this,"com.spotify.tv.android.SpotifyTVActivity"));
            else requestVpn();
        });
        launch.setEnabled(false);
        status=label("",16,0xffc3d7df);
        label("DNS filtering is required before continuing. System DNS queries go to AdGuard over HTTPS. Android asks for VPN permission once. Music and video use your normal connection. In-stream ads may bypass filtering.",14,0xffb0c1c8);
        enable=action("Retry DNS setup",this::requestVpn);
        disable=action("Stop filtering and exit",()->{
            Boot.save(this,false);
            Filter.stop(this);
            finish();
        });
        action("Spotify+ ad controls",()->info("Spotify+ settings","Open Settings → Spotify+ TV → Mute detected ads. Hush helper setup is unavailable in this build."));
        Button update=action("Check for updates",()->updates.click());
        updates=new Updater(this,update);
        setContentView(scroll);
        refresh();
        if(state==null){timer.post(()->{if(!isFinishing()&&!isDestroyed())requestVpn();});updates.check(false);}
    }
    void requestVpn(){
        if(requesting || startDeadline>android.os.SystemClock.elapsedRealtime() || isFinishing() || isDestroyed())return;
        if(Filter.running){refresh();return;}
        try{
            if(Boot.busy(this)){
                info("Another VPN is active","Disconnect it first to start DNS filtering. You may exit instead.");return;
            }
            Intent ask=android.net.VpnService.prepare(this);
            if(ask!=null){
                requesting=true;
                refresh();
                startActivityForResult(ask,42);
            }else startFilter();
        }catch(RuntimeException e){
            requesting=false;
            refresh();
            info("VPN unavailable","Check your TV's VPN settings and device restrictions.");
        }
    }
    protected void onSaveInstanceState(Bundle state){
        super.onSaveInstanceState(state);
        state.putBoolean("requesting",requesting);
    }
    protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(code!=42)return;
        requesting=false;
        if(result==RESULT_OK)startFilter();
        else {
            Boot.save(this,false);
            refresh();
        }
    }
    void startFilter(){
        if(Filter.running){refresh();return;}
        if(!Boot.save(this,true)||!Boot.start(this)){
            startDeadline=0;
            info("Unable to start","Check VPN permission and try again.");
        }else startDeadline=android.os.SystemClock.elapsedRealtime()+15000;
        refresh();
    }
    public void onResume(){super.onResume();timer.removeCallbacks(tick);tick.run();}
    public void onPause(){timer.removeCallbacks(tick);super.onPause();}
    void refresh(){
        boolean wanted=Boot.enabled(this);
        boolean active=Filter.running&&wanted;
        if(active)startDeadline=0;
        boolean pending=requesting || startDeadline>android.os.SystemClock.elapsedRealtime();
        String message=active?Filter.state+"    /    Auto-start on":
            requesting?"Approve Android's VPN permission to continue":
            pending?"Starting DNS filtering…":
            "DNS filtering required    /    Select Retry DNS setup";
        if(!message.contentEquals(status.getText()))status.setText(message);
        boolean wasEnabled=launch.isEnabled();
        launch.setEnabled(active);
        enable.setEnabled(!pending);
        enable.setVisibility(active?View.GONE:View.VISIBLE);
        disable.setText(wanted?"Stop filtering and exit":"Exit Spotify+");
        if(active&&!wasEnabled)launch.requestFocus();
        else if(!active&&!pending&&!enable.hasFocus()&&!disable.hasFocus())enable.requestFocus();
    }
    void info(String title,String body){
        if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("OK",null).show();
    }
    void open(Intent i){
        try{startActivity(i);}catch(RuntimeException e){info("Could not open","Check your TV's app permissions and installer settings.");}
    }
}

