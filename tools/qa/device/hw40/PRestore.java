import android.os.IBinder;
import android.os.Parcel;
import java.io.*;
import java.util.*;

/** HW-40 PC-side recovery, independent of VoltCap: talks to the handheld's own root service (PServerBinder) exactly as RootShell does.
 *  Modes: id | snap | restore <origFile>. restore writes ONLY whitelisted limit files, ONLY the values saved in origFile, max before min,
 *  then reads every file back and exits 0 only when all match. Never writes anything else. */
public class PRestore {
    static final String C = "/sys/devices/system/cpu/cpufreq/", G = "/sys/class/kgsl/kgsl-3d0/";
    static final List<String> ORDER = Arrays.asList(
        C + "policy0/scaling_max_freq", C + "policy6/scaling_max_freq", G + "max_pwrlevel",
        C + "policy0/scaling_min_freq", C + "policy6/scaling_min_freq", G + "min_pwrlevel");
    /** (D511 / D512 session) msm_performance's per-CPU caps. restore always writes "no cap" (2147483647) for CPUs 0-7 -
     *  never a value from a file, never 0 (a 0 here IS a cap at the lowest step, D511). After boot it reads "cpu:0" (unset);
     *  both mean no cap. */
    static final String MSM = "/sys/kernel/msm_performance/parameters/cpu_max_freq";
    static final String NO_CAP = "0:2147483647 1:2147483647 2:2147483647 3:2147483647 4:2147483647 5:2147483647 6:2147483647 7:2147483647";

    static String root(String cmd) throws Exception {
        IBinder b = (IBinder) Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, "PServerBinder");
        if (b == null) throw new Exception("PServerBinder not found");
        Parcel d = Parcel.obtain(), r = Parcel.obtain();
        try {
            d.writeStringArray(new String[]{cmd, "1"});
            if (!b.transact(0, d, r, 0)) throw new Exception("transact refused");
            byte[] o = r.createByteArray();
            return o == null ? "" : new String(o, "UTF-8").trim();
        } finally { d.recycle(); r.recycle(); }
    }

    static Map<String, String> snap() throws Exception {
        Map<String, String> m = new LinkedHashMap<>();
        for (String f : ORDER) m.put(f, root("cat " + f).trim());
        m.put(MSM, root("cat " + MSM).trim());
        return m;
    }

    public static void main(String[] a) throws Exception {
        String mode = a.length > 0 ? a[0] : "";
        if (mode.equals("id")) { System.out.println("root id: " + root("id")); return; }
        if (mode.equals("snap")) { for (Map.Entry<String, String> e : snap().entrySet()) System.out.println(e.getKey() + "=" + e.getValue()); return; }
        if (!mode.equals("restore") || a.length < 2) { System.err.println("usage: id | snap | restore <origFile>"); System.exit(2); }
        Map<String, String> want = new LinkedHashMap<>();
        BufferedReader rd = new BufferedReader(new FileReader(a[1]));
        for (String l; (l = rd.readLine()) != null; ) {
            l = l.trim(); if (l.isEmpty() || l.startsWith("#")) continue;
            int i = l.indexOf('='); String f = l.substring(0, i), v = l.substring(i + 1);
            if (!ORDER.contains(f) || !v.matches("[0-9]{1,8}")) { System.err.println("REFUSED line: " + l); System.exit(3); }
            want.put(f, v);
        }
        if (!want.keySet().containsAll(ORDER)) { System.err.println("REFUSED: originals file incomplete"); System.exit(3); }
        root("echo '" + NO_CAP + "' > " + MSM);
        for (String f : ORDER) root("echo " + want.get(f) + " > " + f);
        Map<String, String> got = snap(); boolean ok = true;
        for (String f : ORDER) { boolean m = want.get(f).equals(got.get(f)); ok &= m; System.out.println((m ? "OK   " : "DIFF ") + f + " want=" + want.get(f) + " got=" + got.get(f)); }
        boolean mm = NO_CAP.equals(got.get(MSM).replaceAll("\\s+", " ").trim()); ok &= mm;
        System.out.println((mm ? "OK   " : "DIFF ") + MSM + " want=no cap got=" + got.get(MSM));
        System.out.println(ok ? "RESTORED" : "RESTORE FAILED");
        System.exit(ok ? 0 : 1);
    }
}
