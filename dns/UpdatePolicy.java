package za.co.alphadogrsa.spotifyvpn;
public final class UpdatePolicy {
    static final String PACKAGE="za.co.alphadogrsa.spotifyplus";
    static final String PREFIX="https://github.com/AlphadogRSA/spotifyplus-tv-patch/releases/download/";
    static final long MAX_BYTES=150L*1024*1024;
    static boolean validTag(String tag){return tag!=null&&tag.matches("v[0-9]{1,6}(\\.[0-9]{1,6}){2,3}");}
    static boolean newer(String tag,String installed){
        if(!validTag(tag)||installed==null||!installed.matches("[0-9]{1,6}(\\.[0-9]{1,6}){2,3}"))return false;
        String[] a=tag.substring(1).split("\\."), b=installed.split("\\.");
        for(int i=0;i<4;i++){
            int x=i<a.length?Integer.parseInt(a[i]):0,y=i<b.length?Integer.parseInt(b[i]):0;
            if(x!=y)return x>y;
        }
        return false;
    }
    static boolean validAsset(String tag,String name,String url,String digest,long bytes){
        return validTag(tag)&&"SpotifyPlus-TV.apk".equals(name)
            &&(PREFIX+tag+"/SpotifyPlus-TV.apk").equals(url)
            &&digest!=null&&digest.matches("sha256:[a-f0-9]{64}")&&bytes>0&&bytes<=MAX_BYTES;
    }
}

