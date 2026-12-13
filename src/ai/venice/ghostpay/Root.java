package ai.venice.ghostpay;
public class Root {
  private static Boolean c;
  public static boolean ok(){
    if (c != null) return c;
    try {
      Process p = Runtime.getRuntime().exec(new String[]{"su","-c","id"});
      java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()));
      String l = r.readLine(); p.waitFor();
      c = l != null && l.contains("uid=0");
    } catch (Exception e){ c = false; }
    return c;
  }
  public static String sh(String cmd){
    StringBuilder b = new StringBuilder();
    try {
      Process p = Runtime.getRuntime().exec(new String[]{"su","-c",cmd});
      java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()));
      String l;
      while ((l = r.readLine()) != null) b.append(l).append('\n');
      p.waitFor();
    } catch (Exception e){}
    return b.toString();
  }
}
