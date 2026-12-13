package ai.venice.ghostpay;
import java.util.*;
public class Seed {
  static final Map<String,String[]> DB = new HashMap<>();
  static final Map<String,String[]> ALT = new HashMap<>();
  static {
    DB.put("com.spotify.music", new String[]{"is_premium","isPremium","premium"});
    ALT.put("com.spotify.music", new String[]{"org.oxycblt.auxio","com.simplemobiletools.musicplayer"});
    DB.put("com.google.android.youtube", new String[]{"is_premium","premium"});
    ALT.put("com.google.android.youtube", new String[]{"org.schabi.newpipe","app.revanced.android.youtube"});
    DB.put("com.netflix.mediaclient", new String[]{"is_premium","subscribed"});
    ALT.put("com.netflix.mediaclient", new String[]{"org.jellyfin.mobile","org.videolan.vlc"});
    DB.put("com.google.android.apps.photos", new String[]{"is_premium","backup_enabled"});
    ALT.put("com.google.android.apps.photos", new String[]{"app.alextran.immich","org.fossify.gallery"});
    DB.put("com.dropbox.android", new String[]{"is_premium","plus"});
    ALT.put("com.dropbox.android", new String[]{"com.nextcloud.client","com.seafile.seafile"});
    DB.put("com.duolingo", new String[]{"is_premium","plus_active"});
    ALT.put("com.duolingo", new String[]{"com.ankidroid","org.lichess"});
    DB.put("com.adobe.reader", new String[]{"is_premium","premium"});
    ALT.put("com.adobe.reader", new String[]{"com.foobnix.pro.pdf.reader"});
    DB.put("com.canva.editor", new String[]{"isPro","subscription","is_premium"});
    ALT.put("com.canva.editor", new String[]{"org.pixite.pixaki"});
    DB.put("com.evernote", new String[]{"is_premium","premium"});
    ALT.put("com.evernote", new String[]{"md.obsidian","com.anytype"});
    DB.put("com.audible.application", new String[]{"is_premium","subscribed"});
    ALT.put("com.audible.application", new String[]{"de.danoeh.antennapod"});
  }
  public static List<String> chaves(String p){
    String[] k = DB.get(p);
    return k == null ? new ArrayList<String>() : Arrays.asList(k);
  }
  public static String[] alts(String p){ return ALT.get(p); }
}
