package za.co.alphadogrsa.spotifyvpn;
import java.util.Arrays;
public class Check {
    public static void main(String[] args){
        byte[] q=new byte[47];
        q[0]=69;q[9]=17;q[12]=10;q[15]=1;q[16]=10;q[17]=111;q[19]=2;
        Packet.put(q,2,47);Packet.put(q,20,52000);Packet.put(q,22,53);Packet.put(q,24,27);
        Packet.put(q,28,1234);Packet.put(q,32,1);q[40]=1;q[41]=97;q[44]=1;q[46]=1;
        assert Packet.query(q,47);
        for(int i=0;i<47;i++)assert !Packet.query(q,i);
        for(int i:new int[]{0,3,7,9,17,19,23,25,33}){
            q[i]^=1;assert !Packet.query(q,47);q[i]^=1;
        }
        byte[] a=Arrays.copyOfRange(q,28,47);a[2]=(byte)129;
        for(int n:new int[]{19,20,512,4068}){
            byte[] r=Packet.reply(q,Arrays.copyOf(a,n));
            assert Packet.u(r,22)==52000&&Packet.u(r,20)==53;
            assert r[13]==111&&r[15]==2&&r[19]==1;
            assert Packet.sum(r,0,20,0)==0&&Packet.sum(r,12,r.length,17+n+8)==0;
        }
        a[0]++;
        try{Packet.reply(q,a);throw new AssertionError();}catch(IllegalArgumentException ok){}
        System.out.println("DNS packet validation, ports, address reversal and checksums passed");
    }
}
