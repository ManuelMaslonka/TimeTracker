package com.maslonka.jiraworklog.ui;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import javax.swing.ImageIcon;
import java.io.ByteArrayInputStream;
import java.io.IOException;

final class IssueImageDecoder {
    private IssueImageDecoder() {}

    static ImageIcon decode(byte[] bytes, int maxWidth, int maxHeight) throws IOException {
        try (var stream = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) return null;
            var reader = readers.next();
            try {
                reader.setInput(stream);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || (long) width * height > 80_000_000) return null;
                int factor = Math.max(Math.ceilDiv(width, maxWidth), Math.ceilDiv(height, maxHeight));
                var params = reader.getDefaultReadParam();
                params.setSourceSubsampling(factor, factor, 0, 0);
                return new ImageIcon(reader.read(0, params));
            } finally {
                reader.dispose();
            }
        }
    }
}
