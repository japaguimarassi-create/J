package ai.venice.ghostpay;
import android.content.Context;
import java.io.*;
import java.util.*;
public class PrefsPatcher {
  public static List<String> patch(Context c, String p, List<String> keys){
    List<String> log = new ArrayList<>();
    if (!Root.ok()){ log.add("sem root"); return log; }
    if (keys.isEmpty()){ log.add("sem chave mapeada"); return log; }
    String dir = "/data/data/" + p + "/shared_prefs";
    File bd = new File(c.getFilesDir(), "backup/" + p); bd.mkdirs();
    for (String f : Root.sh("ls " + dir + " 2>/dev/null").split("\n")){
      f = f.trim();
      if (!f.endsWith(".xml")) continue;
      String path = dir + "/" + f;
      String orig = Root.sh("cat '" + path + "'");
      boolean hit = false;
      for (String k : keys) if (orig.contains("name=\"" + k + "\"")) hit = true;
      if (!hit) continue;
      try {
        FileOutputStream o = new FileOutputStream(new File(bd, f));
        o.write(orig.getBytes()); o.close();
      } catch (Exception e){ log.add("backup falhou: "+f); }
      String novo = orig;
      for (String k : keys){
        novo = novo.replaceAll("name=\""+k+"\" value=\"false\"", "name=\""+k+"\" value=\"true\"");
      }
      if (novo.equals(orig)){ log.add(f+": sem alteração"); continue; }
      Root.sh("echo '"+novo+"' > '"+path+"'");
      log.add(f+": PATCHADO");
    }
    return log;
  }
}
