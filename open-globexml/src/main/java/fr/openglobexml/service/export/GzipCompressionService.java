package fr.openglobexml.service.export;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

/**
 * Compresses generated GIR XML content into the GZIP format expected by the DGFiP portal.
 */
public class GzipCompressionService {

    public byte[] compressUtf8(String content) {
        if (content == null) {
            throw new IllegalArgumentException("Le contenu a compresser est obligatoire.");
        }
        return compress(content.getBytes(StandardCharsets.UTF_8));
    }

    public byte[] compress(byte[] content) {
        if (content == null) {
            throw new IllegalArgumentException("Le contenu a compresser est obligatoire.");
        }

        try (ByteArrayOutputStream output = new ByteArrayOutputStream();
                GZIPOutputStream gzipOutput = new GZIPOutputStream(output)) {
            gzipOutput.write(content);
            gzipOutput.finish();
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Impossible de compresser le fichier XML GIR au format GZIP.", exception);
        }
    }
}
