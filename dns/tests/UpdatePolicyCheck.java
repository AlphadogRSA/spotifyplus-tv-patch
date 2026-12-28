package za.co.alphadogrsa.spotifyvpn;
public final class UpdatePolicyCheck {
    static void check(boolean v){if(!v)throw new AssertionError();}
    public static void main(String[] args){
        check(UpdatePolicy.newer("v1.3.3.1","1.3.3"));
        check(UpdatePolicy.newer("v1.4.0","1.3.3"));
        check(!UpdatePolicy.newer("v1.3.3.0","1.3.3"));
        check(!UpdatePolicy.newer("v1.3.2.2","1.3.3"));
        check(!UpdatePolicy.newer("v1.3.4-beta","1.3.3"));
        check(!UpdatePolicy.newer("vpn-v1.4.0","1.3.3"));
        String tag="v1.3.4", sha="sha256:"+"a".repeat(64);
        String url=UpdatePolicy.PREFIX+tag+"/SpotifyPlus-TV.apk";
        check(UpdatePolicy.validAsset(tag,"SpotifyPlus-TV.apk",url,sha,6200000));
        check(!UpdatePolicy.validAsset(tag,"SpotifyPlus-TV.apk","https://example.net/SpotifyPlus-TV.apk",sha,6200000));
        check(!UpdatePolicy.validAsset(tag,"SpotifyPlus-TV.apk",url,"sha256:ab",6200000));
        check(!UpdatePolicy.validAsset(tag,"SpotifyPlus-TV.apk",url,sha,UpdatePolicy.MAX_BYTES+1));
        check(!UpdatePolicy.validAsset(tag,"Other.apk",url,sha,6200000));
        System.out.println("Update policy tests passed");
    }
}
