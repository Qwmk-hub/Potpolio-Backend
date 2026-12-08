package com.sungcheol.potpolio.content;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import org.apache.pdfbox.Loader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PdfCompressionService {
    private static final Logger log = LoggerFactory.getLogger(PdfCompressionService.class);
    private final String command;
    private final Duration timeout;
    private final Semaphore slot = new Semaphore(1);

    @Autowired
    public PdfCompressionService(@Value("${PDF_GHOSTSCRIPT_COMMAND:gs}") String command) {
        this(command, Duration.ofSeconds(20));
    }

    PdfCompressionService(String command, Duration timeout) {
        this.command = command;
        this.timeout = timeout;
    }

    // Called only after StorageService has validated the original PDF.
    public byte[] compress(byte[] original) {
        if (!slot.tryAcquire()) {
            log.warn("PDF compression busy; storing original");
            return original;
        }
        Path directory = null;
        Process process = null;
        try {
            int pages;
            try (var document = Loader.loadPDF(original)) {
                // Rewriting a signed document invalidates its signature. Keep forms too.
                if (!document.getSignatureDictionaries().isEmpty()
                        || document.getDocumentCatalog().getAcroForm() != null) return original;
                pages = document.getNumberOfPages();
            }
            directory = Files.createTempDirectory("portfolio-pdf-");
            Path input = directory.resolve("input.pdf");
            Path output = directory.resolve("output.pdf");
            Files.write(input, original);
            var builder = new ProcessBuilder(command, "-dSAFER", "-dBATCH", "-dNOPAUSE", "-dQUIET",
                    "-sDEVICE=pdfwrite", "-dPDFSETTINGS=/ebook", "-dAutoRotatePages=/None",
                    "-sOutputFile=" + output, "-f", input.toString());
            builder.directory(directory.toFile());
            builder.environment().put("TMPDIR", directory.toString());
            builder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            builder.redirectError(ProcessBuilder.Redirect.DISCARD);
            process = builder.start();
            process.getOutputStream().close();
            long deadline = System.nanoTime() + timeout.toNanos();
            while (!process.waitFor(100, TimeUnit.MILLISECONDS)) {
                if (System.nanoTime() >= deadline || (Files.exists(output) && Files.size(output) > StorageService.MAX_BYTES)) {
                    log.warn("PDF compression exceeded time or output limit; storing original");
                    return original;
                }
            }
            if (process.exitValue() != 0 || !Files.isRegularFile(output)) {
                log.warn("PDF compression failed; storing original");
                return original;
            }
            long size = Files.size(output);
            if (size == 0 || size >= original.length) return original;
            byte[] compressed = Files.readAllBytes(output);
            try (var document = Loader.loadPDF(compressed)) {
                if (document.isEncrypted() || document.getNumberOfPages() != pages) {
                    log.warn("PDF compression changed page count or encryption; storing original");
                    return original;
                }
            }
            log.info("PDF compressed: {} -> {} bytes", original.length, compressed.length);
            return compressed;
        } catch (IOException exception) {
            log.warn("PDF compression unavailable or output invalid; storing original ({})", exception.getClass().getSimpleName());
            return original;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return original;
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
                try { process.waitFor(2, TimeUnit.SECONDS); }
                catch (InterruptedException exception) { Thread.currentThread().interrupt(); }
            }
            if (directory != null) {
                try (var paths = Files.walk(directory)) {
                    for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
                } catch (IOException exception) { log.warn("Could not remove PDF compression temporary files"); }
            }
            slot.release();
        }
    }
}
