package in.awais.awix;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;

public final class Upi {
    public static boolean validId(String id) {
        return id.matches("[A-Za-z0-9._\\-]{2,}@[A-Za-z][A-Za-z0-9.\\-]+");
    }

    public static boolean validAmount(String amount) {
        return !amount.isEmpty() && amount.matches("\\d{1,7}(\\.\\d{1,2})?") && Double.parseDouble(amount) > 0.0d;
    }

    private static String enc(String s) {
        try {
            return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            throw new AssertionError(e);
        }
    }

    public static String link(String id, String name, String amount) {
        String base = "upi://pay?pa=" + enc(id).replace("%40", "@") + "&pn=" + enc(name) + "&cu=INR";
        return amount.isEmpty() ? base : base + "&am=" + amount;
    }

    public static BitMatrix matrix(String content, int size) throws WriterException {
        HashMap<EncodeHintType, Integer> hints = new HashMap<>();
        hints.put(EncodeHintType.MARGIN, 2);
        return new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints);
    }
}
