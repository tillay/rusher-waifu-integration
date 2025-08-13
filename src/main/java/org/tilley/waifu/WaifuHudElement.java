package org.tilley.waifu;

import org.rusherhack.client.api.feature.hud.ResizeableHudElement;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.TextureGraphic;
import org.rusherhack.core.setting.StringSetting;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

public class WaifuHudElement extends ResizeableHudElement {
    private TextureGraphic graphic;
    private InputStream imageStream;
    private int imageWidth, imageHeight;
    private final StringSetting waifuPath = new StringSetting("path", "/home/tilley/anya_pointing.png");
    private String lastPath;
    private long lastMod, lastLen;

    public WaifuHudElement() {
        super("WaifuHudElement");
        this.registerSettings(waifuPath);
        ensureLoaded();
    }

    private void load(File f) {
        try {
            if (imageStream != null) try { imageStream.close(); } catch (Exception ignored) {}
            BufferedImage img = ImageIO.read(f);
            imageWidth = img.getWidth();
            imageHeight = img.getHeight();
            imageStream = new FileInputStream(f);
            graphic = new TextureGraphic(imageStream, 200, (200/imageWidth) * imageHeight);
            lastPath = f.getAbsolutePath();
            lastMod = f.lastModified();
            lastLen = f.length();
        } catch (Exception e) { this.getLogger().error(e.toString()); }
    }

    private void ensureLoaded() {
        File f = new File(waifuPath.getValue());
        if (graphic == null || !f.getAbsolutePath().equals(lastPath) || f.lastModified() != lastMod || f.length() != lastLen) load(f);
    }

    @Override
    public void renderContent(RenderContext context, double mouseX, double mouseY) {
        ensureLoaded();
        if (graphic != null) this.getRenderer().drawGraphicRectangle(graphic, 0, 0, getWidth(), getHeight());
    }

    @Override
    public double getWidth() { return imageWidth; }

    @Override
    public double getHeight() { return imageHeight; }
}
