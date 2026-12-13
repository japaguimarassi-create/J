package ai.venice.ghostpay;
import android.content.*;
public class Receiver extends BroadcastReceiver {
  @Override public void onReceive(Context c,Intent i){
    if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())){
    }
  }
}
