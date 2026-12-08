package com.sungcheol.potpolio.content;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.Random;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.digitalsignature.PDSignature;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class PdfCompressionServiceTest {
    @TempDir Path temporary;

    byte[] pdf(int pages) throws Exception {
        try (var document = new PDDocument(); var output = new ByteArrayOutputStream()) {
            for (int i = 0; i < pages; i++) document.addPage(new PDPage());
            document.save(output);
            return output.toByteArray();
        }
    }

    byte[] paddedPdf() throws Exception {
        byte[] small = pdf(1);
        byte[] padded = Arrays.copyOf(small, small.length + 8192);
        Arrays.fill(padded, small.length, padded.length, (byte)'\n');
        return padded;
    }

    String quote(Path path) { return "'" + path.toString().replace("'", "'\"'\"'") + "'"; }

    PdfCompressionService fake(String action, Duration timeout) throws Exception {
        Path script = temporary.resolve("fake-gs");
        Files.writeString(script, "#!/bin/sh\n"
                + "for arg in \"$@\"; do case \"$arg\" in -sOutputFile=*) out=${arg#-sOutputFile=};; esac; done\n"
                + "printf '%s' \"$out\" > " + quote(temporary.resolve("output-path")) + "\n"
                + "printf '%s' \"$$\" > " + quote(temporary.resolve("pid")) + "\n" + action + "\n");
        assertTrue(script.toFile().setExecutable(true));
        return new PdfCompressionService(script.toString(), timeout);
    }

    PdfCompressionService returning(byte[] bytes) throws Exception {
        Path result = temporary.resolve("result.pdf");
        Files.write(result, bytes);
        return fake("cp " + quote(result) + " \"$out\"", Duration.ofSeconds(3));
    }

    void assertCleanedUp() throws Exception {
        Path output = Path.of(Files.readString(temporary.resolve("output-path")));
        assertFalse(Files.exists(output.getParent()), "Temporary PDF directory should be removed");
    }

    @Test void acceptsSmallerValidPdfAndRemovesTemporaryFiles() throws Exception {
        byte[] small = pdf(1);
        assertArrayEquals(small, returning(small).compress(paddedPdf()));
        assertCleanedUp();
    }

    @Test void keepsOriginalIfOutputIsLargerOrEmpty() throws Exception {
        byte[] original = pdf(1);
        assertSame(original, returning(paddedPdf()).compress(original));
        assertSame(original, returning(new byte[0]).compress(original));
        assertCleanedUp();
    }

    @Test void keepsOriginalIfOutputIsCorruptOrPagesAreMissing() throws Exception {
        byte[] original = paddedPdf();
        assertSame(original, returning("not a PDF".getBytes()).compress(original));
        assertSame(original, returning(pdf(2)).compress(original));
        assertCleanedUp();
    }

    @Test void keepsOriginalIfCommandIsMissingOrExitsWithFailure() throws Exception {
        byte[] original = pdf(1);
        assertSame(original, new PdfCompressionService(temporary.resolve("missing-gs").toString()).compress(original));
        assertSame(original, fake("exit 1", Duration.ofSeconds(3)).compress(original));
        assertCleanedUp();
    }

    @Test void killsTimedOutProcessAndCleansUp() throws Exception {
        byte[] original = pdf(1);
        var compressor = fake("exec sleep 10", Duration.ofSeconds(2));
        assertTimeoutPreemptively(Duration.ofSeconds(6), () -> assertSame(original, compressor.compress(original)));
        long pid = Long.parseLong(Files.readString(temporary.resolve("pid")));
        assertFalse(ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false));
        assertCleanedUp();
    }

    @Test void stopsCompressionWhenOutputExceedsTheFileLimit() throws Exception {
        byte[] original = pdf(1);
        var compressor = fake("dd if=/dev/zero of=\"$out\" bs=1048576 count=6 2>/dev/null\nexec sleep 10", Duration.ofSeconds(8));
        assertTimeoutPreemptively(Duration.ofSeconds(6), () -> assertSame(original, compressor.compress(original)));
        long pid = Long.parseLong(Files.readString(temporary.resolve("pid")));
        assertFalse(ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false));
        assertCleanedUp();
    }

    @Test void preservesFormsAndSignedDocumentsWithoutStartingGhostscript() throws Exception {
        try (var document = new PDDocument(); var output = new ByteArrayOutputStream()) {
            document.addPage(new PDPage());
            document.getDocumentCatalog().setAcroForm(new PDAcroForm(document));
            document.save(output);
            byte[] form = output.toByteArray();
            var compressor = fake("exit 1", Duration.ofSeconds(3));
            assertSame(form, compressor.compress(form));
            assertFalse(Files.exists(temporary.resolve("output-path")));
        }
        try (var document = new PDDocument(); var output = new ByteArrayOutputStream()) {
            document.addPage(new PDPage());
            document.addSignature(new PDSignature());
            document.save(output);
            byte[] signed = output.toByteArray();
            try (var loaded = Loader.loadPDF(signed)) { assertFalse(loaded.getSignatureDictionaries().isEmpty()); }
            assertSame(signed, fake("exit 1", Duration.ofSeconds(3)).compress(signed));
            assertFalse(Files.exists(temporary.resolve("output-path")));
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "PDF_TEST_GHOSTSCRIPT", matches = ".+")
    void realGhostscriptReducesImagePdfAndPreservesTextAndPages() throws Exception {
        byte[] original;
        try (var document = new PDDocument(); var output = new ByteArrayOutputStream()) {
            var page = new PDPage(PDRectangle.A4); document.addPage(page);
            var image = new BufferedImage(900, 1200, BufferedImage.TYPE_INT_RGB);
            var random = new Random(42);
            for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) image.setRGB(x, y, random.nextInt(0x1000000));
            try (var content = new PDPageContentStream(document, page)) {
                content.drawImage(LosslessFactory.createFromImage(document, image), 0, 0, 300, 400);
                content.beginText(); content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.newLineAtOffset(30, 500); content.showText("PDF compression verification"); content.endText();
            }
            document.save(output); original = output.toByteArray();
        }
        byte[] compressed = new PdfCompressionService(System.getenv("PDF_TEST_GHOSTSCRIPT")).compress(original);
        assertTrue(original.length <= StorageService.MAX_BYTES);
        assertTrue(compressed.length < original.length / 2, "Expected image-heavy fixture to shrink by at least 50%");
        try (var document = Loader.loadPDF(compressed)) {
            assertEquals(1, document.getNumberOfPages());
            assertTrue(new PDFTextStripper().getText(document).contains("PDF compression verification"));
        }
        System.out.printf("Ghostscript smoke test: %,d -> %,d bytes%n", original.length, compressed.length);
    }
}
