package bengkel;
import java.awt.Desktop;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class PengingatWhatsApp implements Pengingat {
    @Override public void kirim(String nomor, String pesan) throws Exception {
        String n = nomor.replaceAll("\\D", "");
        if (n.startsWith("0")) n = "62" + n.substring(1);
        Desktop.getDesktop().browse(URI.create("https://wa.me/" + n + "?text="
                + URLEncoder.encode(pesan, StandardCharsets.UTF_8)));
    }
}
