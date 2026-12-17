package com.group.pet.desktop;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * 桌宠形象绘制器（多帧版）：
 * 加载四帧透明 PNG（待机、进食、玩耍、睡觉），
 * 按窗口给定的帧和动画参数绘制对应图片。
 *
 * 图片只在第一次使用时读入并缓存，之后不重复读文件。
 */
public final class PetPainter {

    private static final int CANVAS = 200;
    /** 脚底锚点放在画布底边，避免 200px 高的图片被裁掉头顶 */
    private static final int BOTTOM_ANCHOR = CANVAS;
    /** 待机帧的自然闭眼版本：与待机帧同姿势，仅眼睛闭合，用于眨眼 */
    private static final String BLINK_PATH = "/com/group/pet/assets/qilin-blink.png";
    /** 被鼠标拎起时的三种随机反应：生气、委屈哭泣、开心 */
    private static final String[] LIFT_PATHS = {
            "/com/group/pet/assets/qilin-lift-1.png",
            "/com/group/pet/assets/qilin-lift-2.png",
            "/com/group/pet/assets/qilin-lift-3.png"
    };

    private static final Map<PetFrame, BufferedImage> IMAGES = new EnumMap<>(PetFrame.class);
    private static BufferedImage blinkImage;
    private static BufferedImage[] liftImages;

    private PetPainter() {
    }

    private static synchronized BufferedImage getImage(PetFrame frame) {
        BufferedImage cached = IMAGES.get(frame);
        if (cached != null) {
            return cached;
        }
        String path = frame.resourcePath();
        BufferedImage image = loadByPath(path);
        if (image == null) {
            return fallback(frame);
        }
        IMAGES.put(frame, image);
        return image;
    }

    /** 按资源路径读取一张透明 PNG，失败返回 null */
    private static BufferedImage loadByPath(String path) {
        try (InputStream in = PetPainter.class.getResourceAsStream(path)) {
            if (in == null) {
                System.err.println("找不到形象资源：" + path);
                return null;
            }
            BufferedImage image = ImageIO.read(in);
            if (image == null) {
                System.err.println("形象资源解码失败：" + path);
                return null;
            }
            return image;
        } catch (IOException e) {
            System.err.println("形象资源读取失败：" + path + "（" + e.getMessage() + "）");
            return null;
        }
    }

    /** 自然闭眼帧：加载失败时退回普通待机帧，眨眼仍可由旧逻辑兜底 */
    private static synchronized BufferedImage getBlinkImage() {
        if (blinkImage != null) {
            return blinkImage;
        }
        blinkImage = loadByPath(BLINK_PATH);
        return blinkImage;
    }

    /** 拎起反应帧：加载失败时退回待机帧，保证画布不空白 */
    private static synchronized BufferedImage getLiftImage(int index) {
        if (liftImages == null) {
            liftImages = new BufferedImage[LIFT_PATHS.length];
        }
        int safe = index;
        if (safe < 0 || safe >= LIFT_PATHS.length) {
            safe = 0;
        }
        if (liftImages[safe] != null) {
            return liftImages[safe];
        }
        BufferedImage img = loadByPath(LIFT_PATHS[safe]);
        if (img == null) {
            return getImage(PetFrame.IDLE);
        }
        liftImages[safe] = img;
        return img;
    }

    /** 拎起反应的数量，供窗口层随机取下标 */
    public static int liftCount() {
        return LIFT_PATHS.length;
    }

    /** 资源缺失时退回待机帧，保证画布不会变成空白 */
    private static BufferedImage fallback(PetFrame frame) {
        if (frame == PetFrame.IDLE) {
            return null;
        }
        return getImage(PetFrame.IDLE);
    }

    /** 待机帧，用于托盘图标等场景 */
    public static BufferedImage rawImage() {
        return getImage(PetFrame.IDLE);
    }

    public static void paint(Graphics2D g, int width, int height, PetFrame frame,
                             double bounce, double sx, double sy) {
        paint(g, width, height, frame, bounce, sx, sy, false);
    }

    /**
     * @param eyesClosed 为 true 且当前是待机帧时，绘制自然闭眼帧，表现真实眨眼
     */
    public static void paint(Graphics2D g, int width, int height, PetFrame frame,
                             double bounce, double sx, double sy, boolean eyesClosed) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        float scale = Math.min(width / (float) CANVAS, height / (float) CANVAS);
        g.scale(scale, scale);

        // 以脚底为锚点做呼吸/回弹形变，底部不漂移
        g.translate(0, bounce);
        g.translate(CANVAS / 2, BOTTOM_ANCHOR);
        g.scale(sx, sy);
        g.translate(-CANVAS / 2, -BOTTOM_ANCHOR);

        PetFrame effective = frame == null ? PetFrame.IDLE : frame;
        BufferedImage img = getImage(effective);
        if (eyesClosed && effective == PetFrame.IDLE) {
            BufferedImage closed = getBlinkImage();
            if (closed != null) {
                img = closed;
            }
        }
        if (img == null) {
            return;
        }
        int x = (CANVAS - img.getWidth()) / 2;
        int y = BOTTOM_ANCHOR - img.getHeight();
        g.drawImage(img, x, y, null);
    }

    /**
     * 绘制被拎起时的反应帧：素材本身已表现悬空姿态，
     * 不再叠加旋转、拉伸形变，只做画布缩放与底部锚定。
     */
    public static void paintLifted(Graphics2D g, int width, int height, int liftIndex) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        float scale = Math.min(width / (float) CANVAS, height / (float) CANVAS);
        g.scale(scale, scale);

        BufferedImage img = getLiftImage(liftIndex);
        if (img == null) {
            return;
        }
        int x = (CANVAS - img.getWidth()) / 2;
        int y = BOTTOM_ANCHOR - img.getHeight();
        g.drawImage(img, x, y, null);
    }
}
