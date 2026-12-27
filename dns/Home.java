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
    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);refresh();launch.requestFocus();}
    public void onCreate(Bundle state){
        super.onCreate(state);

        ScrollView scroll=new ScrollView(this); scroll.setBackgroundColor(0xff0c171d);
        column=new LinearLayout(this); column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(56),dp(28),dp(56),dp(34)); scroll.addView(column);
        label("ALPHADOG RSA     /     TV     1.3.2.1",13,0xff71f4c4);
        label("Spotify+ TV",32,Color.WHITE).setTypeface(Typeface.DEFAULT_BOLD);
        launch=action("Continue to Spotify+",()->open(new Intent().setClassName(this,"com.spotify.tv.android.SpotifyTVActivity")));
        status=label("",16,0xffc3d7df);
        enable=action("Enable ad blocker  •  Start on boot",()->{
            new AlertDialog.Builder(this).setTitle("Use AdGuard DNS on this TV?")
                .setMessage("This local VPN sends system DNS queries to AdGuard over HTTPS. It starts again after reboot until disabled. It uses the TV’s VPN slot. Streaming ads and apps with their own DNS can bypass filtering.")
                .setNegativeButton("Cancel",null).setPositiveButton("Continue",(d,w)->requestVpn()).show();
        });
        disable=action("Turn off filtering and auto-start",()->{
            Boot.save(this,false); stopService(new Intent(this,Filter.class));refresh();
        });
        label("Only DNS goes through the local VPN. Music and video use your normal connection.",14,0xffb0c1c8);
        action("Spotify+ ad controls",()->info("Spotify+ settings","Open Settings → Spotify+ TV → Mute detected ads. Hush helper setup is unavailable in this preview."));
        setContentView(scroll); launch.requestFocus();
    }
    void requestVpn(){
        try{
            if(!Filter.running && Boot.busy(this)){
                info("Another VPN is active","Disconnect it first if you want to use AdGuard filtering.");return;
            }
            Intent ask=android.net.VpnService.prepare(this);
            if(ask!=null)startActivityForResult(ask,42);else startFilter();
        }catch(RuntimeException e){info("VPN unavailable","Check your TV's VPN settings and device restrictions.");}
    }
    protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        if(code==42 && result==RESULT_OK)startFilter();
    }
    void startFilter(){
        if(!Boot.save(this,true)||!Boot.start(this))info("Unable to start","Check VPN permission and try again.");
        refresh();
    }
    public void onResume(){super.onResume();timer.removeCallbacks(tick);tick.run();}
    public void onPause(){timer.removeCallbacks(tick);super.onPause();}
    void refresh(){
        boolean wanted=Boot.enabled(this);
        String message=(!wanted?"Ad blocker off    /    Auto-start off":
            (Filter.running?Filter.state:"Filtering paused • Select Enable to retry")+"    /    Auto-start on");
        if(!message.contentEquals(status.getText()))status.setText(message);
        String caption=(wanted&&!Filter.running?"Retry ad blocker":"Enable ad blocker  •  Start on boot");
        if(!caption.contentEquals(enable.getText()))enable.setText(caption);
        enable.setVisibility(Filter.running&&wanted?View.GONE:View.VISIBLE);
        disable.setVisibility(wanted?View.VISIBLE:View.GONE);
    }
    void info(String title,String body){
        if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("OK",null).show();
    }
    void open(Intent i){
        try{startActivity(i);}catch(RuntimeException e){info("Could not open","Check your TV's app permissions and installer settings.");}
    }
}
