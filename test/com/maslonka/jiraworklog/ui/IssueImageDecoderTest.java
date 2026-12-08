package com.maslonka.jiraworklog.ui;

import org.junit.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import static org.junit.Assert.*;

public class IssueImageDecoderTest {
    @Test
    public void scalesLargeOriginalToFitTheInlinePreview() throws Exception {
        var image = new BufferedImage(2400, 1200, BufferedImage.TYPE_INT_RGB);
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        var icon = IssueImageDecoder.decode(bytes.toByteArray(), 480, 320);
        assertNotNull(icon);
        assertEquals(480, icon.getIconWidth());
        assertEquals(240, icon.getIconHeight());
    }
}
