package com.sungcheol.potpolio.content;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Base64;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
class StorageServiceTest {
    StorageService storage=new StorageService(new StorageProperties("https://abcdefghijklmnopqrst.supabase.co","sb_secret_test","test-images"));
    @Test void acceptsRealPngAndRejectsDisguisedAndOversizedFiles() {
        byte[] png=Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jhP8AAAAASUVORK5CYII=");
        assertEquals("image/png",storage.detectType(png));
        assertThrows(ContentException.class,()->storage.detectType("<svg onload='alert(1)'/>".getBytes()));
        assertThrows(ContentException.class,()->storage.detectType(new byte[StorageService.MAX_BYTES+1]));
        assertThrows(ContentException.class,()->storage.detectType(new byte[]{(byte)0xff,(byte)0xd8,(byte)0xff,1}));
    }

    @Test void acceptsRealPdfAndRejectsDisguisedOrEmptyDocuments() throws Exception {
        try (var document = new PDDocument(); var output = new ByteArrayOutputStream()) {
            document.addPage(new PDPage()); document.save(output);
            assertEquals("application/pdf", storage.detectType(output.toByteArray()));
        }
        assertThrows(ContentException.class, () -> storage.detectType("%PDF-1.7\nThis is not a PDF\n%%EOF".getBytes(StandardCharsets.US_ASCII)));
        assertThrows(ContentException.class, () -> storage.detectType("<html>fake PDF</html>".getBytes(StandardCharsets.US_ASCII)));
        try (var document = new PDDocument(); var output = new ByteArrayOutputStream()) {
            document.save(output);
            assertThrows(ContentException.class, () -> storage.detectType(output.toByteArray()));
        }
    }

    @Test void rejectsPasswordProtectedPdf() throws Exception {
        try (var document = new PDDocument(); var output = new ByteArrayOutputStream()) {
            document.addPage(new PDPage());
            document.protect(new StandardProtectionPolicy("owner", "reader", new AccessPermission()));
            document.save(output);
            assertThrows(ContentException.class, () -> storage.detectType(output.toByteArray()));
        }
    }
}
