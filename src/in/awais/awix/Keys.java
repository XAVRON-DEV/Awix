package in.awais.awix;

public final class Keys {
    public static String press(String cur, String key) {
        if (key.equals("C")) {
            return "";
        }
        if (key.equals("B")) {
            return cur.isEmpty() ? "" : cur.substring(0, cur.length() - 1);
        }
        String next = cur + key;
        if (next.startsWith(".")) {
            next = "0" + next;
        }
        next = next.replaceFirst("^0+(?=\\d)", "");
        return next.matches("\\d{1,7}(\\.\\d{0,2})?") ? next : cur;
    }
}
