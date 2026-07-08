import java.awt.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

public class LetterTemplateGenerator {

    public static class LetterArtifact {
        public final String nomorSurat;
        public final String fileName;
        public final Path localPath;

        public LetterArtifact(String nomorSurat, String fileName, Path localPath) {
            this.nomorSurat = nomorSurat;
            this.fileName = fileName;
            this.localPath = localPath;
        }
    }

    public static LetterArtifact generate(ResultSet rs) throws SQLException, IOException {
        int requestId = rs.getInt("id");
        String jenis = safe(rs.getString("jenis_surat"));
        String nik = safe(rs.getString("nik"));
        String nama = safe(rs.getString("nama"));
        String ttl = join(safe(rs.getString("tempat_lahir")), safe(rs.getString("tanggal_lahir")));
        String alamat = safe(rs.getString("alamat"));
        String agama = safe(rs.getString("agama"));
        String pekerjaan = safe(rs.getString("pekerjaan"));
        String noKk = safe(rs.getString("no_kk"));
        String hubungan = safe(rs.getString("status_hubungan"));
        String keperluan = safe(rs.getString("keperluan"));

        String kode = codeFor(jenis);
        String nowDate = new SimpleDateFormat("dd MMMM yyyy").format(new Date());
        String nomorSurat = String.format("%03d/%s/RT/%s", requestId, kode, new SimpleDateFormat("MM-yyyy").format(new Date()));
        String title = jenis.toUpperCase();

        Path dir = Paths.get("temp", "generated_letters");
        Files.createDirectories(dir);
        String fileName = "surat_" + requestId + "_" + sanitize(jenis) + ".pdf";
        Path output = dir.resolve(fileName);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream content = new PDPageContentStream(document, page);

            float margin = 56f;
            float y = page.getMediaBox().getHeight() - margin;
            float width = page.getMediaBox().getWidth() - (margin * 2);

            y = drawCentered(content, PDType1Font.HELVETICA_BOLD, 15, y, page, "RUKUN TETANGGA");
            y = drawCentered(content, PDType1Font.HELVETICA, 10, y - 2, page, "Surat Keterangan Resmi Warga");
            y -= 12;
            drawLine(content, margin, y, page.getMediaBox().getWidth() - margin);
            y -= 22;
            y = drawCentered(content, PDType1Font.HELVETICA_BOLD, 14, y, page, title);
            y = drawCentered(content, PDType1Font.HELVETICA, 11, y - 4, page, "Nomor: " + nomorSurat);
            y -= 24;

            y = drawParagraph(content, "Yang bertanda tangan di bawah ini, Ketua RT setempat, menerangkan bahwa:", margin, y, width, PDType1Font.HELVETICA, 11, 16);
            y -= 10;
            y = drawField(content, "Nama", nama, margin, y);
            y = drawField(content, "NIK", nik, margin, y);
            y = drawField(content, "Tempat/Tgl Lahir", ttl, margin, y);
            y = drawField(content, "Alamat", alamat, margin, y);
            y = drawField(content, "Agama", agama, margin, y);
            y = drawField(content, "Pekerjaan", pekerjaan, margin, y);
            y = drawField(content, "No. KK", noKk, margin, y);
            y = drawField(content, "Status Hubungan", hubungan, margin, y);
            y -= 8;

            String body = bodyFor(jenis, alamat, pekerjaan, keperluan);
            y = drawParagraph(content, body, margin, y, width, PDType1Font.HELVETICA, 11, 16);
            y -= 14;
            y = drawParagraph(content,
                    "Surat ini dibuat berdasarkan data warga yang tersimpan pada administrasi RT dan dipergunakan sebagaimana mestinya.",
                    margin, y, width, PDType1Font.HELVETICA, 11, 16);

            y -= 50;
            float signX = page.getMediaBox().getWidth() - margin - 200;
            drawText(content, PDType1Font.HELVETICA, 11, signX, y, "Jakarta, " + nowDate, Color.BLACK);
            drawText(content, PDType1Font.HELVETICA, 11, signX, y - 18, "Ketua RT", Color.BLACK);
            drawText(content, PDType1Font.HELVETICA_BOLD, 11, signX, y - 84, "(__________________)", Color.BLACK);

            content.close();
            document.save(output.toFile());
        }

        return new LetterArtifact(nomorSurat, fileName, output);
    }

    private static float drawField(PDPageContentStream content, String label, String value, float x, float y) throws IOException {
        drawText(content, PDType1Font.HELVETICA_BOLD, 11, x, y, label, Color.BLACK);
        drawText(content, PDType1Font.HELVETICA, 11, x + 120, y, ": " + value, Color.BLACK);
        return y - 18;
    }

    private static float drawParagraph(PDPageContentStream content, String text, float x, float y, float width,
                                       PDFont font, int fontSize, float leading) throws IOException {
        List<String> lines = wrap(text, font, fontSize, width);
        for (String line : lines) {
            drawText(content, font, fontSize, x, y, line, Color.BLACK);
            y -= leading;
        }
        return y;
    }

    private static float drawCentered(PDPageContentStream content, PDFont font, int fontSize, float y, PDPage page, String text) throws IOException {
        float textWidth = font.getStringWidth(text) / 1000f * fontSize;
        float x = (page.getMediaBox().getWidth() - textWidth) / 2f;
        drawText(content, font, fontSize, x, y, text, Color.BLACK);
        return y - (fontSize + 2);
    }

    private static void drawLine(PDPageContentStream content, float startX, float y, float endX) throws IOException {
        content.setStrokingColor(Color.BLACK);
        content.moveTo(startX, y);
        content.lineTo(endX, y);
        content.stroke();
    }

    private static void drawText(PDPageContentStream content, PDFont font, int fontSize, float x, float y, String text, Color color) throws IOException {
        content.beginText();
        content.setFont(font, fontSize);
        content.setNonStrokingColor(color);
        content.newLineAtOffset(x, y);
        content.showText(text);
        content.endText();
    }

    private static List<String> wrap(String text, PDFont font, int fontSize, float maxWidth) throws IOException {
        List<String> lines = new ArrayList<>();
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            String test = line.length() == 0 ? word : line + " " + word;
            float size = font.getStringWidth(test) / 1000f * fontSize;
            if (size > maxWidth && line.length() > 0) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                if (line.length() > 0) line.append(' ');
                line.append(word);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines;
    }

    private static String bodyFor(String jenis, String alamat, String pekerjaan, String keperluan) {
        if ("Surat Keterangan Tidak Mampu".equalsIgnoreCase(jenis)) {
            return "Bahwa nama tersebut di atas adalah benar warga kami dan berdasarkan keterangan lingkungan setempat termasuk warga yang membutuhkan keterangan tidak mampu untuk keperluan " + keperluan + ".";
        }
        if ("Surat Domisili".equalsIgnoreCase(jenis)) {
            return "Bahwa nama tersebut di atas benar berdomisili di alamat " + alamat + " dan surat ini dibuat untuk keperluan " + keperluan + ".";
        }
        if ("Surat Keterangan Usaha".equalsIgnoreCase(jenis)) {
            return "Bahwa nama tersebut di atas merupakan warga kami yang menjalankan kegiatan usaha atau pekerjaan " + pekerjaan + " dan surat ini dipergunakan untuk keperluan " + keperluan + ".";
        }
        return "Bahwa nama tersebut di atas adalah benar warga kami dan surat pengantar ini dibuat untuk keperluan " + keperluan + ".";
    }

    private static String codeFor(String jenis) {
        if ("Surat Domisili".equalsIgnoreCase(jenis)) return "DOM";
        if ("Surat Keterangan Tidak Mampu".equalsIgnoreCase(jenis)) return "SKTM";
        if ("Surat Keterangan Usaha".equalsIgnoreCase(jenis)) return "SKU";
        return "SPRT";
    }

    private static String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private static String join(String a, String b) {
        if ("-".equals(a)) return b;
        if ("-".equals(b)) return a;
        return a + ", " + b;
    }

    private static String sanitize(String value) {
        return value.toLowerCase().replaceAll("[^a-z0-9]+", "_");
    }
}
