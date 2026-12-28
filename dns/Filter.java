package za.co.alphadogrsa.spotifyvpn;

import android.app.*;
import android.content.Intent;
import android.net.*;
import android.os.*;
import android.system.OsConstants;
import java.io.*;
import java.net.URL;
import java.util.Arrays;
import java.util.concurrent.*;
import javax.net.ssl.HttpsURLConnection;

public final class Filter extends VpnService {
    private static volatile Filter instance;
    static volatile boolean running;
    static volatile String state="Starting";
    private volatile boolean closed;
    private ParcelFileDescriptor tun;
    private final ThreadPoolExecutor workers=new ThreadPoolExecutor(4,4,20,TimeUnit.SECONDS,
        new ArrayBlockingQueue<Runnable>(32),new ThreadPoolExecutor.DiscardPolicy());
    private final Handler main=new Handler(Looper.getMainLooper());
    private long firstFailure;
    private FileOutputStream output;

    @Override public void onCreate(){super.onCreate();instance=this;}
    // Android binds to a running VPN; stopService alone can leave it alive until the TUN closes.
    static void stop(android.content.Context c){
        Filter service=instance;
        if(service!=null)service.stopFiltering();
        else c.stopService(new Intent(c,Filter.class));
    }
    private void stopFiltering(){closeTransport();stopSelf();}
    @Override public int onStartCommand(Intent i,int flags,int id){
        if(closed){stopSelf();return START_NOT_STICKY;}
        if(running)return START_STICKY;
        try{
            NotificationManager nm=getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel("filter","AdGuard DNS",NotificationManager.IMPORTANCE_LOW));
            PendingIntent ui=PendingIntent.getActivity(this,0,new Intent(this,Home.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            startForeground(405,new Notification.Builder(this,"filter")
                .setSmallIcon(android.R.drawable.ic_lock_lock).setContentTitle("Spotify+ • DNS filtering")
                .setContentText("Open Spotify+ to manage DNS filtering").setOngoing(true).setContentIntent(ui).build());
            if(!Boot.enabled(this)||Boot.busy(this)||prepare(this)!=null)throw new IllegalStateException();
            tun=new Builder().setSession("Spotify+ • AdGuard DNS").setMtu(4096)
                .addAddress("10.111.0.1",32).addDnsServer("10.111.0.2").addRoute("10.111.0.2",32)
                .allowFamily(OsConstants.AF_INET6).setBlocking(true).setConfigureIntent(ui).establish();
            if(tun==null)throw new IllegalStateException();
            output=new FileOutputStream(tun.getFileDescriptor());
            FileInputStream input=new FileInputStream(tun.getFileDescriptor());
            state="VPN active • Waiting for DNS";running=true;
            new Thread(()->pump(input),"DNS reader").start();
            return START_STICKY;
        }catch(Exception failure){android.util.Log.e("DeckBoot","VPN unavailable",failure);stopFiltering();return START_NOT_STICKY;}
    }
    private void pump(FileInputStream input){
        try{
            byte[] buf=new byte[4096];
            while(!closed){
                int n=input.read(buf);
                if(n<0)break;
                if(!Packet.query(buf,n))continue;
                byte[] q=Arrays.copyOf(buf,n);
                workers.execute(()->resolve(q));
            }
        }catch(IOException ignored){}finally{if(!closed)main.post(this::stopFiltering);}
    }
    private Network upstream(){
        ConnectivityManager cm=getSystemService(ConnectivityManager.class);
        for(Network network:cm.getAllNetworks()){
            NetworkCapabilities cap=cm.getNetworkCapabilities(network);
            if(cap!=null&&cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                &&cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                &&cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))return network;
        }
        return null;
    }
    private void resolve(byte[] q){
        HttpsURLConnection c=null;
        try{
            Network network=upstream();
            if(network==null){report(false);return;}
            // Bind HTTPS and its bootstrap lookup to the physical network, avoiding resolver recursion.
            c=(HttpsURLConnection)network.openConnection(new URL("https://dns.adguard-dns.com/dns-query"));
            c.setConnectTimeout(3500);c.setReadTimeout(3500);c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);c.setDoOutput(true);c.setRequestMethod("POST");
            c.setRequestProperty("Content-Type","application/dns-message");
            c.setRequestProperty("Accept","application/dns-message");
            c.setFixedLengthStreamingMode(q.length-28);
            try(OutputStream os=c.getOutputStream()){os.write(q,28,q.length-28);}
            if(c.getResponseCode()!=200||!"application/dns-message".equalsIgnoreCase(c.getContentType()))throw new IOException();
            byte[] answer=new byte[4069];int len=0;
            try(InputStream in=c.getInputStream()){
                while(len<answer.length){
                    int n=in.read(answer,len,answer.length-len);if(n<0)break;len+=n;
                }
            }
            byte[] reply=Packet.reply(q,Arrays.copyOf(answer,len));
            synchronized(this){if(closed)return;output.write(reply);}
            report(true);
        }catch(Exception e){report(false);}finally{if(c!=null)c.disconnect();}
    }
    private synchronized void report(boolean ok){
        if(closed)return;
        if(ok){state="AdGuard DNS active";firstFailure=0;return;}
        state="Waiting for network or AdGuard";
        if(firstFailure==0){
            firstFailure=SystemClock.elapsedRealtime();
            final long start=firstFailure;
            main.postDelayed(()->{
                synchronized(Filter.this){
                    if(!closed&&firstFailure==start&&upstream()!=null)stopFiltering();
                    else if(firstFailure==start)firstFailure=0;
                }
            },30000);
        }
    }
    @Override public void onRevoke(){
        android.util.Log.i("DeckBoot","revoked");
        Boot.save(this,false);
        main.post(this::stopFiltering);
    }
    private void closeTransport(){
        if(closed)return;
        closed=true;running=false;
        android.util.Log.i("DeckBoot","closing DNS transport");
        main.removeCallbacksAndMessages(null);workers.shutdownNow();
        try{if(tun!=null)tun.close();}catch(IOException ignored){}
        tun=null;
        stopForeground(true);
    }
    @Override public void onDestroy(){
        closeTransport();
        if(instance==this)instance=null;
        super.onDestroy();
    }
}
