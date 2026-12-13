package ai.venice.ghostpay;
import android.content.Context;
import android.content.pm.PackageManager;
import java.util.*;
public class SubscriptionInspector {
  public static boolean billing(Context c, String p){
    try {
      String[] s = c.getPackageManager().getPackageInfo(p, PackageManager.GET_PERMISSIONS).requestedPermissions;
      if (s == null) return false;
      for (String x : s) if ("com.android.vending.BILLING".equals(x)) return true;
    } catch (Exception e){}
    return false;
  }
  public static Object[] inspect(Context c, String p, List<String> keys){
    List<String> found = new ArrayList<>();
    if (!Root.ok()) return new Object[]{Status.UNKNOWN, found};
    String d = Root.sh("cat /data/data/" + p + "/shared_prefs/*.xml 2>/dev/null");
    if (d.trim().isEmpty()) return new Object[]{Status.UNKNOWN, found};
    boolean f = false, t = false;
    for (String k : keys){
      java.util.regex.Matcher m = java.util.regex.Pattern
        .compile("name=\"" + k + "\" value=\"(true|false)\"").matcher(d);
      while (m.find()){
        found.add(k);
        if ("false".equals(m.group(1))) f = true; else t = true;
      }
    }
    if (found.isEmpty()) return new Object[]{Status.UNKNOWN, found};
    return new Object[]{ f ? Status.NOT_SUBSCRIBED : (t ? Status.SUBSCRIBED : Status.UNKNOWN), found };
  }
}
