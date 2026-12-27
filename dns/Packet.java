package za.co.alphadogrsa.spotifyvpn;
import java.util.Arrays;

// The only routed destination is the synthetic resolver 10.111.0.2/32.
final class Packet {
    static int u(byte[] p,int i){return (p[i]&255)*256+(p[i+1]&255);}
    static void put(byte[] p,int i,int x){p[i]=(byte)(x>>8);p[i+1]=(byte)x;}
    static int sum(byte[] p,int off,int end,int s){
        for(int i=off;i<end;i+=2)s+=((p[i]&255)<<8)+(i+1<end?p[i+1]&255:0);
        while(s>65535)s=(s&65535)+(s>>>16);
        return 65535-s;
    }
    static boolean query(byte[] p,int n){
        return n>=45&&n<=p.length&&p[0]==69&&p[9]==17&&(u(p,6)&0x3fff)==0&&
            u(p,2)==n&&u(p,16)==0x0a6f&&u(p,18)==2&&u(p,22)==53&&u(p,24)==n-20
            &&(p[30]&128)==0&&u(p,32)==1;
    }
    static byte[] reply(byte[] q,byte[] answer){
        if(answer.length<12||answer.length>4068||u(q,28)!=u(answer,0)||(answer[2]&128)==0)
            throw new IllegalArgumentException();
        int n=28+answer.length;
        byte[] r=new byte[n];
        r[0]=69;r[8]=64;r[9]=17;put(r,2,n);
        System.arraycopy(q,16,r,12,4);System.arraycopy(q,12,r,16,4);
        put(r,10,sum(r,0,20,0));put(r,20,53);put(r,22,u(q,20));put(r,24,n-20);
        System.arraycopy(answer,0,r,28,answer.length);
        int c=sum(r,12,n,17+n-20);put(r,26,c==0?65535:c);
        return r;
    }
}
