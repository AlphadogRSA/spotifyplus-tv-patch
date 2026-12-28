package za.co.alphadogrsa.spotifyvpn;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.io.InputStream;

/** Branded, mandatory startup gate. Player options live in its native Settings. */
public final class Home extends Activity {
    LinearLayout column;
    TextView status;
    ProgressBar progress;
    Button update, retry, exit;
    Updater updates;
    boolean requesting, updateCleared, launched, startingDns;
    long startDeadline;
    final android.os.Handler timer=new android.os.Handler(android.os.Looper.getMainLooper());
    final Runnable tick=new Runnable(){public void run(){refreshDns();if(!isFinishing())timer.postDelayed(this,500);}};
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    TextView label(String value,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        t.setGravity(Gravity.CENTER);t.setPadding(0,dp(6),0,dp(6));
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        column.addView(t,new LinearLayout.LayoutParams(-1,-2));return t;
    }
    Button action(String value,Runnable r){
        Button b=new Button(this); b.setText(value); b.setAllCaps(false);b.setTextSize(17);
        b.setGravity(Gravity.CENTER);b.setOnFocusChangeListener((v,f)->paint(b,f));paint(b,false);
        b.setOnClickListener(v->r.run());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(320),dp(52));p.topMargin=dp(8);p.gravity=Gravity.CENTER_HORIZONTAL;
        column.addView(b,p);return b;
    }
    void paint(Button b,boolean f){
        GradientDrawable d=new GradientDrawable();d.setCornerRadius(dp(26));
        d.setColor(f?0xff1ed760:0xff282828);b.setBackground(d);b.setTextColor(f?0xff07140c:Color.WHITE);
    }
    @Override protected void onNewIntent(Intent i){
        super.onNewIntent(i);
        if(!launched&&!updateCleared&&!requesting)updates.check(false);
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        if(state!=null)requesting=state.getBoolean("requesting",false);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xff0b0b0b);
        column=new LinearLayout(this);column.setOrientation(LinearLayout.VERTICAL);column.setGravity(Gravity.CENTER);
        column.setPadding(dp(40),dp(28),dp(40),dp(28));scroll.addView(column,new ScrollView.LayoutParams(-1,-1));
        ImageView logo=new ImageView(this);logo.setContentDescription("AlphaDog RSA wolf logo");logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try(InputStream input=getAssets().open("alphadog-rsa-logo-v2.webp")){logo.setImageBitmap(BitmapFactory.decodeStream(input));}
        catch(Exception ignored){logo.setVisibility(View.GONE);}
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(140),dp(140));lp.gravity=Gravity.CENTER_HORIZONTAL;column.addView(logo,lp);
        label("Spotify+",32,Color.WHITE,true);
        label("ALPHADOG RSA  ·  TV  1.3.4",13,0xffa5a5a5,false);
        progress=new ProgressBar(this);progress.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(0xff1ed760));
        LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(dp(34),dp(34));pp.gravity=Gravity.CENTER_HORIZONTAL;pp.topMargin=dp(15);column.addView(progress,pp);
        status=label("Checking for updates…",18,0xffe6e6e6,false);
        update=action("Install update",()->updates.click());
        retry=action("Retry",()->{if(updateCleared)requestVpn();else updates.check(true);});
        exit=action("Exit",this::finishAndRemoveTask);
        update.setVisibility(View.GONE);retry.setVisibility(View.GONE);exit.setVisibility(View.GONE);
        updates=new Updater(this,update);setContentView(scroll);
        updates.check(false);
    }
    void checking(){if(launched||isFinishing())return;updateCleared=false;status.setText("Checking for updates…");progress.setVisibility(View.VISIBLE);update.setVisibility(View.GONE);retry.setVisibility(View.GONE);exit.setVisibility(View.GONE);}
    void updateRequired(String version){
        if(launched||isFinishing())return;
        updateCleared=false;status.setText("Spotify+ "+version+" is available. Install the required update to continue.");
        progress.setVisibility(View.GONE);update.setVisibility(View.VISIBLE);retry.setVisibility(View.GONE);exit.setVisibility(View.VISIBLE);update.requestFocus();
    }
    void updateProblem(String message,boolean hasCandidate){
        if(launched||isFinishing())return;updateCleared=false;status.setText(message);progress.setVisibility(View.GONE);
        update.setVisibility(hasCandidate?View.VISIBLE:View.GONE);retry.setVisibility(hasCandidate?View.GONE:View.VISIBLE);exit.setVisibility(View.VISIBLE);
        if(hasCandidate)update.requestFocus();else retry.requestFocus();
    }
    void downloading(){status.setText("Downloading and verifying the required update…");progress.setVisibility(View.VISIBLE);retry.setVisibility(View.GONE);}
    void requiredCheckPassed(){
        if(launched||isFinishing())return;
        android.util.Log.i("SpotifyPlusUpdate","Mandatory startup check passed");updateCleared=true;update.setVisibility(View.GONE);retry.setVisibility(View.GONE);exit.setVisibility(View.GONE);progress.setVisibility(View.VISIBLE);
        status.setText("Preparing Spotify+…");requestVpn();
    }
    void requestVpn(){
        if(!updateCleared||requesting||startingDns||launched||isFinishing()||isDestroyed())return;
        if(Filter.running&&Boot.enabled(this)){launchPlayer();return;}
        progress.setVisibility(View.VISIBLE);retry.setVisibility(View.GONE);exit.setVisibility(View.GONE);
        try{
            if(Boot.busy(this)){dnsProblem("Another VPN is active. Disconnect it, then retry.");return;}
            Intent ask=android.net.VpnService.prepare(this);
            if(ask!=null){requesting=true;status.setText("Approve Android’s DNS permission to continue.");startActivityForResult(ask,42);}
            else startFilter();
        }catch(RuntimeException e){requesting=false;dnsProblem("DNS setup is unavailable. Check your TV settings and retry.");}
    }
    void startFilter(){
        if(!updateCleared||launched)return;
        if(Filter.running&&Boot.enabled(this)){launchPlayer();return;}
        if(!Boot.save(this,true)||!Boot.start(this)){dnsProblem("DNS filtering could not start. Retry setup.");return;}
        startingDns=true;startDeadline=android.os.SystemClock.elapsedRealtime()+15000;status.setText("Starting DNS filtering…");
    }
    void refreshDns(){
        if(!updateCleared||requesting||launched||isFinishing())return;
        if(Filter.running&&Boot.enabled(this)){launchPlayer();return;}
        if(startingDns&&android.os.SystemClock.elapsedRealtime()>=startDeadline)dnsProblem("DNS filtering could not start. Retry setup.");
    }
    void dnsProblem(String message){
        startingDns=false;startDeadline=0;status.setText(message);progress.setVisibility(View.GONE);retry.setVisibility(View.VISIBLE);exit.setVisibility(View.VISIBLE);retry.requestFocus();
    }
    void launchPlayer(){
        if(!updateCleared||!Filter.running||!Boot.enabled(this)||launched||isFinishing()||isDestroyed())return;
        launched=true;
        android.util.Log.i("SpotifyPlusUpdate","Starting player after update and DNS gates");
        try{startActivity(new Intent().setClassName(this,"com.spotify.tv.android.SpotifyTVActivity"));finish();}
        catch(RuntimeException e){launched=false;dnsProblem("Could not open Spotify+. Retry or check your TV permissions.");}
    }
    @Override protected void onSaveInstanceState(Bundle state){super.onSaveInstanceState(state);state.putBoolean("requesting",requesting);}
    @Override protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);if(code!=42)return;requesting=false;
        if(result==RESULT_OK){if(updateCleared)startFilter();}
        else{Boot.save(this,false);if(updateCleared)dnsProblem("DNS permission was declined. Retry setup or exit.");}
    }
    @Override public void onResume(){super.onResume();timer.removeCallbacks(tick);tick.run();}
    @Override public void onPause(){timer.removeCallbacks(tick);super.onPause();}
    void info(String title,String body){if(!isFinishing()&&!isDestroyed())new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("OK",null).show();}
}
