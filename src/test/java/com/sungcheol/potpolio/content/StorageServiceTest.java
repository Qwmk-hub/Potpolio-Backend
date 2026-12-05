package com.sungcheol.potpolio.content;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Base64;
class StorageServiceTest {
    StorageService storage=new StorageService(new StorageProperties("https://abcdefghijklmnopqrst.supabase.co","sb_secret_test","test-images"));
    @Test void acceptsRealPngAndRejectsDisguisedAndOversizedFiles() {
        byte[] png=Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jhP8AAAAASUVORK5CYII=");
        assertEquals("image/png",storage.detectType(png));
        assertThrows(ContentException.class,()->storage.detectType("<svg onload='alert(1)'/>".getBytes()));
        assertThrows(ContentException.class,()->storage.detectType(new byte[StorageService.MAX_BYTES+1]));
        assertThrows(ContentException.class,()->storage.detectType(new byte[]{(byte)0xff,(byte)0xd8,(byte)0xff,1}));
    }
}
