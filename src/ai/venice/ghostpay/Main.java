package ai.venice.ghostpay;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.os.*;
import android.widget.*;
import java.util.*;
public class Main extends Activity {
  private TextView log;
  @Override protected void onCreate(Bundle b){
    super.onCreate(b);
    log=new TextView(this); setContentView(log);
    new Thread(()->scan()).start();
  }
  private void log(String s){ runOnUiThread(()->log.append(s+"\n")); }
  private void scan(){
    PackageManager pm=getPackageManager();
    List<ApplicationInfo> apps=pm.getInstalledApplications(0);
    log("=== GHOSTPAY SUPREME 5.0 ===");
    for(ApplicationInfo ai:apps){
      String pkg=ai.packageName;
      List<String> keys=Seed.chaves(pkg);
      if(keys.isEmpty()) continue;
      log("\nAPP: "+pm.getApplicationLabel(ai)+" ("+pkg+")");
      log("→ tem BILLING: "+SubscriptionInspector.billing(this,pkg));
      Object[] r=SubscriptionInspector.inspect(this,pkg,keys);
      Status st=(Status)r[0];
      @SuppressWarnings("unchecked") List<String> found=(List<String>)r[1];
      log("→ status: "+st+" | chaves encontradas: "+found);
      if(Root.ok()){
        log("→ aplicando patch...");
        List<String> pl=PrefsPatcher.patch(this,pkg,keys);
        for(String l:pl) log("   "+l);
      }else log("→ sem root para patch");
    }
    log("\n=== FIM ===");
  }
}
