package za.co.alphadogrsa.spotifyvpn;
import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.provider.Settings;
import android.widget.Button;
import java.io.*;
import java.net.*;
import javax.net.ssl.HttpsURLConnection;
import java.security.MessageDigest;
import java.util.Arrays;
import org.json.*;

final class Updater {
    static final String API="https://api.github.com/repos/AlphadogRSA/spotifyplus-tv-patch/releases/latest";
    final Home home;
    final Button button;
    private Candidate candidate;
    private boolean busy;
    private boolean restartOwnFilter;
    private static final class Candidate {
        final String tag, url, sha; final long size;
        Candidate(String t,String u,String s,long z){tag=t;url=u;sha=s;size=z;}
    }
    Updater(Home h,Button b){home=h;button=b;}
    private boolean active(){return !home.isFinishing()&&!home.isDestroyed();}
    private void finish(String text){busy=false;if(active()){button.setEnabled(true);button.setText(text);}}
    void click(){if(busy)return;if(candidate==null)check(true);else download();}
    void check(boolean manual){
        if(busy||!active())return;
        busy=true;candidate=null;home.checking();button.setText("Checking for updates…");button.setEnabled(false);
        new Thread(()->{
            try{
                PackageInfo installed=home.getPackageManager().getPackageInfo(home.getPackageName(),0);
                JSONObject json;
                try{json=metadata();}
                catch(UnknownHostException e){
                    suspendOwnFilterForRetry();
                    json=metadata();
                }
                String tag=json.getString("tag_name");
                if(!UpdatePolicy.validTag(tag)||json.optBoolean("draft",true)||json.optBoolean("prerelease",true))throw new IOException("Not a production release");
                Candidate found=null;
                if(UpdatePolicy.newer(tag,installed.versionName)){
                    JSONArray assets=json.getJSONArray("assets");
                    for(int i=0;i<assets.length();i++){
                        JSONObject a=assets.getJSONObject(i);
                        if(UpdatePolicy.validAsset(tag,a.optString("name"),a.optString("browser_download_url"),
                                a.optString("digest"),a.optLong("size"))){
                            if(found!=null)throw new IOException("Duplicate APK");
                            found=new Candidate(tag,a.getString("browser_download_url"),a.getString("digest").substring(7),a.getLong("size"));
                        }
                    }
                    if(found==null)throw new IOException("No verified production APK");
                }
                android.util.Log.i("SpotifyPlusUpdate","Production release checked: "+tag+"; updateRequired="+(found!=null));
                Candidate next=found;
                home.runOnUiThread(()->{
                    candidate=next;
                    finish(next==null?"Check for updates":"Install Spotify+ "+next.tag.substring(1)+" update");
                    if(active()){if(next==null)home.requiredCheckPassed();else home.updateRequired(next.tag.substring(1));}
                });
            }catch(Exception e){android.util.Log.w("SpotifyPlusUpdate","Update check failed: "+e.getClass().getSimpleName());home.runOnUiThread(()->{finish("Check for updates");if(active())home.updateProblem("Could not check for updates. Check your connection and retry.",false);});}
            finally{restoreOwnFilter();}
        },"spotifyplus-update-check").start();
    }
    void download(){
        Candidate next=candidate;if(next==null||busy||!active())return;
        if(!home.getPackageManager().canRequestPackageInstalls()){
            home.info("Allow app installation","Android requires permission to install Spotify+ updates. Enable Install unknown apps for Spotify+ in Settings, then return and select the update again.");
            try{home.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+home.getPackageName())));}
            catch(RuntimeException ignored){}
            return;
        }
        busy=true;home.downloading();button.setEnabled(false);button.setText("Downloading and verifying update…");
        new Thread(()->{
            File target=UpdateFiles.apk(home), tmp=new File(home.getCacheDir(),"spotifyplus-update.part");
            try{
                if(!target.isFile()||target.length()!=next.size||!next.sha.equals(digest(target))){
                    if(tmp.exists()&&!tmp.delete())throw new IOException("Temporary file unavailable");
                    HttpsURLConnection c;
                    try{c=connection(next.url,true);}
                    catch(UnknownHostException e){suspendOwnFilterForRetry();c=connection(next.url,true);}
                    try(InputStream src=c.getInputStream();OutputStream dst=new FileOutputStream(tmp)){
                        byte[] buffer=new byte[32768];long total=0;int count;
                        while((count=src.read(buffer))!=-1){
                            total+=count;if(total>next.size||total>UpdatePolicy.MAX_BYTES)throw new IOException("APK too large");
                            dst.write(buffer,0,count);
                        }
                        if(total!=next.size)throw new IOException("Incomplete APK");
                    }finally{c.disconnect();}
                    if(!next.sha.equals(digest(tmp)))throw new IOException("Checksum mismatch");
                    verifyIdentity(tmp,next);
                    if(target.exists()&&!target.delete())throw new IOException("Cannot replace cached APK");
                    if(!tmp.renameTo(target))throw new IOException("Cannot store verified APK");
                }
                verifyIdentity(target,next);
                home.runOnUiThread(()->{
                    finish("Install Spotify+ "+next.tag.substring(1)+" update");
                    if(!active())return;
                    home.updateRequired(next.tag.substring(1));
                    try{
                        Uri u=UpdateFiles.uri(home);
                        Intent i=new Intent(Intent.ACTION_VIEW).setDataAndType(u,"application/vnd.android.package-archive");
                        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        home.startActivity(i);
                    }catch(RuntimeException e){home.info("Installer unavailable","Open Android's install unknown apps settings and retry.");}
                });
            }catch(Exception e){
                tmp.delete();target.delete();
                home.runOnUiThread(()->{finish("Install Spotify+ "+next.tag.substring(1)+" update");if(active())home.updateProblem("The update could not be verified. The installed app is unchanged. Retry or exit.",true);});
            }finally{restoreOwnFilter();}
        },"spotifyplus-update-download").start();
    }
    private void verifyIdentity(File apk,Candidate next)throws Exception{
        PackageManager pm=home.getPackageManager();
        PackageInfo current=pm.getPackageInfo(home.getPackageName(),PackageManager.GET_SIGNING_CERTIFICATES);
        PackageInfo incoming=pm.getPackageArchiveInfo(apk.getAbsolutePath(),PackageManager.GET_SIGNING_CERTIFICATES);
        if(incoming==null||!UpdatePolicy.PACKAGE.equals(current.packageName)||!current.packageName.equals(incoming.packageName)
                ||incoming.getLongVersionCode()<=current.getLongVersionCode()
                ||!next.tag.substring(1).equals(incoming.versionName)||current.signingInfo==null||incoming.signingInfo==null
                ||!Arrays.equals(current.signingInfo.getApkContentsSigners(),incoming.signingInfo.getApkContentsSigners()))
            throw new IOException("Package or signing certificate mismatch");
    }
    private JSONObject metadata()throws Exception{
        HttpsURLConnection c=connection(API,false);
        try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buf=new byte[8192];int n;
            while((n=in.read(buf))!=-1){if(out.size()+n>1024*1024)throw new IOException("Metadata too large");out.write(buf,0,n);}
            return new JSONObject(out.toString("UTF-8"));
        }finally{c.disconnect();}
    }
    private HttpsURLConnection connection(String address,boolean download)throws Exception{
        URL url=new URL(address);
        for(int redirect=0;redirect<=5;redirect++){
            String host=url.getHost();
            boolean allowed=download?("github.com".equals(host)||"release-assets.githubusercontent.com".equals(host)
                    ||"objects.githubusercontent.com".equals(host)||"github-releases.githubusercontent.com".equals(host)):
                    "api.github.com".equals(host);
            if(!"https".equals(url.getProtocol())||!allowed||url.getUserInfo()!=null||(url.getPort()!=-1&&url.getPort()!=443))throw new IOException("Unexpected URL");
            HttpsURLConnection c=openUpdateConnection(url);
            c.setInstanceFollowRedirects(false);c.setConnectTimeout(10000);c.setReadTimeout(15000);
            c.setRequestProperty("User-Agent","SpotifyPlus-TV-update");
            if(!download)c.setRequestProperty("Accept","application/vnd.github+json");
            int status=c.getResponseCode();
            if(status==200)return c;
            String next=c.getHeaderField("Location");c.disconnect();
            if(!download||status<300||status>=400||next==null)throw new IOException("HTTP "+status);
            url=new URL(url,next);
        }
        throw new IOException("Too many redirects");
    }
    private void suspendOwnFilterForRetry()throws IOException,InterruptedException{
        if(!Filter.running||!Boot.enabled(home))throw new UnknownHostException("No usable update network");
        restartOwnFilter=true;
        Filter.stop(home);
        long deadline=android.os.SystemClock.elapsedRealtime()+6000;
        while(Boot.busy(home)&&android.os.SystemClock.elapsedRealtime()<deadline)Thread.sleep(200);
        if(Boot.busy(home))throw new IOException("Local DNS transport still closing");
        Thread.sleep(1000);
        android.util.Log.i("SpotifyPlusUpdate","Retrying update network after local DNS recovery");
    }
    private void restoreOwnFilter(){
        if(!restartOwnFilter)return;
        restartOwnFilter=false;
        if(Boot.enabled(home)&&!Filter.running)home.runOnUiThread(()->{if(Boot.enabled(home)&&!Filter.running)Boot.start(home);});
    }
    // Update traffic must remain reachable even while local DNS is restarting.
    private HttpsURLConnection openUpdateConnection(URL url)throws IOException{
        ConnectivityManager cm=(ConnectivityManager)home.getSystemService(Context.CONNECTIVITY_SERVICE);
        Network fallback=null;
        if(cm!=null){
            for(Network network:cm.getAllNetworks()){
                NetworkCapabilities cap=cm.getNetworkCapabilities(network);
                if(cap!=null&&cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        &&cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)){
                    if(cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
                        return (HttpsURLConnection)network.openConnection(url);
                    if(fallback==null)fallback=network;
                }
            }
        }
        if(fallback!=null)return (HttpsURLConnection)fallback.openConnection(url);
        return (HttpsURLConnection)url.openConnection();
    }
    private static String digest(File f)throws Exception{
        MessageDigest sha=MessageDigest.getInstance("SHA-256");
        try(InputStream in=new FileInputStream(f)){
            byte[] b=new byte[32768];int n;while((n=in.read(b))!=-1)sha.update(b,0,n);
        }
        StringBuilder out=new StringBuilder();
        for(byte b:sha.digest())out.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
        return out.toString();
    }
}

