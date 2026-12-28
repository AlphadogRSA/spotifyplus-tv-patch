package za.co.alphadogrsa.spotifyvpn;
import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

public final class UpdateFiles extends ContentProvider {
    static File apk(Context c){return new File(c.getCacheDir(),"spotifyplus-update.apk");}
    static Uri uri(Context c){return Uri.parse("content://"+c.getPackageName()+".updates/latest.apk");}
    private File resolve(Uri u){
        if(!uri(getContext()).equals(u))throw new IllegalArgumentException("Unknown update file");
        return apk(getContext());
    }
    public boolean onCreate(){return true;}
    public String getType(Uri u){resolve(u);return "application/vnd.android.package-archive";}
    public Cursor query(Uri u,String[] columns,String selection,String[] args,String order){
        File f=resolve(u);if(columns==null)columns=new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE};
        MatrixCursor result=new MatrixCursor(columns);Object[] values=new Object[columns.length];
        for(int i=0;i<columns.length;i++){
            if(OpenableColumns.DISPLAY_NAME.equals(columns[i]))values[i]="SpotifyPlus-TV.apk";
            else if(OpenableColumns.SIZE.equals(columns[i]))values[i]=f.length();
        }
        if(f.isFile())result.addRow(values);return result;
    }
    public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{
        if(!"r".equals(mode))throw new FileNotFoundException("Read only");
        return ParcelFileDescriptor.open(resolve(u),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
    public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
}
