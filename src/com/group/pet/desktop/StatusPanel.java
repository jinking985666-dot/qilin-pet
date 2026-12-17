package com.group.pet.desktop;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.JWindow;

import com.group.pet.model.Pet;

/**
 * 状态面板：常驻小窗，实时显示生命、饱食、心情三条进度。
 * 独立透明窗口，位置跟随桌宠，可在右键菜单里开关。
 */
public class StatusPanel extends JWindow {

    private static final long serialVersionUID = 1L;
    private static final int WIDTH = 150;
    private static final int HEIGHT = 96;
    private static final int SCREEN_MARGIN = 4;

    private final BarCanvas canvas;

    public StatusPanel() {
        setBackground(new Color(0, 0, 0, 0));
        setAlwaysOnTop(true);
        canvas = new BarCanvas();
        canvas.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setContentPane(canvas);
        pack();
    }

    /** 数值变化后刷新 */
    public void refresh(Pet pet) {
        canvas.hp = pet.getHp();
        canvas.fullness = pet.getFullness();
        canvas.mood = pet.getMood();
        canvas.name = pet.getName();
        canvas.repaint();
    }

    /** 跟随桌宠窗口移动（放在桌宠左侧），并保证面板不会被拖出屏幕 */
    public void follow(int petX, int petY) {
        int x = petX - WIDTH - 6;
        int y = petY + 60;

        GraphicsConfiguration gc = getGraphicsConfiguration();
        if (gc == null) {
            gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration();
        }
        Rectangle screen = gc.getBounds();
        x = Math.max(screen.x + SCREEN_MARGIN,
                Math.min(x, screen.x + screen.width - WIDTH - SCREEN_MARGIN));
        y = Math.max(screen.y + SCREEN_MARGIN,
                Math.min(y, screen.y + screen.height - HEIGHT - SCREEN_MARGIN));
        setLocation(x, y);
    }

    private static class BarCanvas extends JComponent {
        private static final long serialVersionUID = 1L;
        private String name = "小麒";
        private int hp;
        private int fullness;
        private int mood;

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            RoundRectangle2D card = new RoundRectangle2D.Float(0, 0, WIDTH - 4, HEIGHT - 4, 14, 14);
            g2.setColor(new Color(255, 252, 245, 240));
            g2.fill(card);
            g2.setColor(new Color(0xA6, 0x26, 0x2B));
            g2.draw(card);

            g2.setFont(new Font("微软雅黑", Font.BOLD, 12));
            g2.setColor(new Color(0x3A, 0x2A, 0x1A));
            g2.drawString(name + "的状态", 12, 20);

            drawBar(g2, "生命", hp, 28, new Color(0xC0, 0x39, 0x2B));
            drawBar(g2, "饱食", fullness, 50, new Color(0xD9, 0x9A, 0x2E));
            drawBar(g2, "心情", mood, 72, new Color(0x4E, 0x7A, 0x59));
            g2.dispose();
        }

        private void drawBar(Graphics2D g2, String label, int value, int y, Color fill) {
            g2.setFont(new Font("微软雅黑", Font.PLAIN, 11));
            g2.setColor(new Color(0x3A, 0x2A, 0x1A));
            g2.drawString(label, 12, y + 10);

            int trackX = 42;
            int trackW = 92;
            RoundRectangle2D track = new RoundRectangle2D.Float(trackX, y, trackW, 10, 6, 6);
            g2.setColor(new Color(0xE8, 0xDD, 0xC8));
            g2.fill(track);

            int fillW = (int) (trackW * value / 100.0);
            if (fillW > 2) {
                RoundRectangle2D bar = new RoundRectangle2D.Float(trackX, y, fillW, 10, 6, 6);
                g2.setColor(fill);
                g2.fill(bar);
            }
        }
    }
}
