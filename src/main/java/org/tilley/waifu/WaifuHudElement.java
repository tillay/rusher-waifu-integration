package org.tilley.waifu;

import net.minecraft.client.Minecraft;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.ResizeableHudElement;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.graphic.TextureGraphic;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.StringSetting;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;

public class WaifuHudElement extends ResizeableHudElement {
    private TextureGraphic graphic;
    private int imageWidth, imageHeight;
    private String lastLoadedPath = null;
    private javax.swing.JFileChooser activeChooser;
    private double smartScale;

    private final StringSetting waifuPath = new StringSetting("path", "unset");
    private final BooleanSetting chooseButton = new BooleanSetting("Choose file...", true);
    private final BooleanSetting cancelButton = new BooleanSetting("Cancel...", false);
    private final BooleanSetting resetButton = new BooleanSetting("Reset Position", true);

    public WaifuHudElement() {
        super("CustomImage");
        this.setDescription("Display any image (waifu) on your computer as a HUD element");
        this.registerSettings(chooseButton, cancelButton, resetButton, waifuPath);
        cancelButton.setHidden(true);
        waifuPath.setHidden(true);

        if (waifuPath.getValue().equals("unset")) {
            chooseButton.setDescription("Please choose an image file by clicking this button!");
        } else {
            chooseButton.setDescription("Current file: " + waifuPath.getValue());
        }

        this.chooseButton.onChange((isTrue) -> {
            if (isTrue) return;

            new Thread(() -> {
                chooseButton.setValue(true);
                chooseButton.setHidden(true);
                cancelButton.setHidden(false);
                activeChooser = new javax.swing.JFileChooser();
                activeChooser.setFileFilter(
                        new javax.swing.filechooser.FileNameExtensionFilter("Images", "png", "jpg", "jpeg")
                );

                if (activeChooser.showOpenDialog(null) == javax.swing.JFileChooser.APPROVE_OPTION) {
                    File file = activeChooser.getSelectedFile();
                    waifuPath.setValue(file.getAbsolutePath());
                    chooseButton.setDescription("Current file: " + file.getAbsolutePath());
                }

                activeChooser = null;
                chooseButton.setHidden(false);
                cancelButton.setHidden(true);
            }).start();

        });


        this.cancelButton.onChange((isTrue) -> {
            if (!isTrue) return;
            if (activeChooser != null) {
                activeChooser.cancelSelection();
                chooseButton.setHidden(false);
                cancelButton.setHidden(true);
            }
            cancelButton.setHidden(true);
            cancelButton.setValue(false);
        });

        this.resetButton.onChange((isTrue) -> {
            if (isTrue) return;
            cancelButton.setValue(true);
            double offset = Minecraft.getInstance().getWindow().getHeight() / 40d;
            this.setStartX(offset);
            this.setStartY(offset);
            String prevPath = waifuPath.getValue();
            smartScale = calcSmartScale();
            this.reset();
            waifuPath.setValue(prevPath);
            resetButton.setValue(true);
        });

    }

    private TextureGraphic loadImageFile(File file) {
        try {

            if (waifuPath.getValue().equals("unset")) {
                imageWidth = 1200;
                imageHeight = 675;
                this.setX(Minecraft.getInstance().getWindow().getWidth() / 4d);
                this.setY(Minecraft.getInstance().getWindow().getHeight() / 4d);
                return new TextureGraphic("default_waifu.jpg", imageWidth, imageHeight);
            }

            try (FileInputStream fileStream = new FileInputStream(file)) {
                byte[] data = fileStream.readAllBytes();
                BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(data));
                imageWidth = image.getWidth();
                imageHeight = image.getHeight();
                return new TextureGraphic(new java.io.ByteArrayInputStream(data), imageWidth, imageHeight);
            }

        } catch (Exception e) {
            if (!waifuPath.getValue().equals("unset")) {
                String errorMsg = "Failed to load image " + file + ". Perhaps it is corrupted?";
                RusherHackAPI.getNotificationManager().send(NotificationType.ERROR, errorMsg);
                waifuPath.setValue("unset");
            } else {
                this.getLogger().error("Something went terribly wrong while trying to load default image");
            }
            return null;
        }

    }


    @Override
    public void renderContent(RenderContext ctx, double mx, double my) {
        String path = waifuPath.getValue();
        File file = new File(path);
        if (!path.equals(lastLoadedPath)) {
            graphic = loadImageFile(file);
            lastLoadedPath = path;
            smartScale = calcSmartScale();
        }


        if (graphic != null) {
            this.getRenderer().drawGraphicRectangle(graphic, 0, 0, getWidth(), getHeight());
        }
    }

    private double calcSmartScale() {
        double smartWidth = Minecraft.getInstance().getWindow().getWidth() / (imageWidth * 8d);
        double smartHeight = Minecraft.getInstance().getWindow().getHeight() / (imageHeight * 8d);
        return Math.min(smartWidth, smartHeight);
    }

    @Override
    public double getWidth() {
        return imageWidth * smartScale;
    }

    @Override
    public double getHeight() {
        return imageHeight * smartScale;
    }

}