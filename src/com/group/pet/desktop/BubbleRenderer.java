package com.group.pet.desktop;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * 气泡绘制器：自动把过长的台词折行，并限制在画布宽度内，
 * 避免之前长句子在窗口右侧被直接裁掉。
 */
final class BubbleRenderer {

    private static final int MAX_LINES = 4;
    private static final int PADDING_X = 10;
    private static final int PADDING_Y = 5;
    private static final int MARGIN = 4;

    private static final Color BACKGROUND = new Color(255, 253, 248, 244);
    private static final Color BORDER = new Color(0xA6, 0x26, 0x2B, 220);
    private static final Color TAIL = new Color(0xA6, 0x26, 0x2B, 200);
    private static final Color TEXT = new Color(0x3A, 0x2A, 0x1A);

    private BubbleRenderer() {
    }

    static void paint(Graphics2D g2, String text, int width) {
        if (text == null || text.isEmpty()) {
            return;
        }
        g2.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        FontMetrics fm = g2.getFontMetrics();
        int lineHeight = fm.getHeight();
        int maxTextWidth = Math.max(40, width - (MARGIN + PADDING_X) * 2);

        List<String> lines = wrap(text, fm, maxTextWidth);
        if (lines.size() > MAX_LINES) {
            lines = new ArrayList<>(lines.subList(0, MAX_LINES));
            String last = lines.get(MAX_LINES - 1);
            while (!last.isEmpty() && fm.stringWidth(last + "…") > maxTextWidth) {
                last = last.substring(0, last.length() - 1);
            }
            lines.set(MAX_LINES - 1, last + "…");
        }

        int textWidth = 0;
        for (String line : lines) {
            textWidth = Math.max(textWidth, fm.stringWidth(line));
        }
        int boxWidth = Math.min(width - MARGIN * 2, textWidth + PADDING_X * 2);
        int boxHeight = lines.size() * lineHeight + PADDING_Y * 2;
        int boxX = Math.max(MARGIN, (width - boxWidth) / 2);
        int boxY = 2;

        // 底部小三角尾巴，让气泡像从麒麟身上冒出来的
        int tailX = boxX + boxWidth / 2;
        int tailY = boxY + boxHeight;
        java.awt.Polygon tailShape = new java.awt.Polygon();
        tailShape.addPoint(tailX - 6, tailY - 1);
        tailShape.addPoint(tailX + 6, tailY - 1);
        tailShape.addPoint(tailX, tailY + 8);

        RoundRectangle2D box = new RoundRectangle2D.Float(boxX, boxY, boxWidth, boxHeight, 14, 14);
        g2.setColor(BACKGROUND);
        g2.fill(box);
        g2.fill(tailShape);
        g2.setColor(BORDER);
        g2.draw(box);
        g2.setColor(TAIL);
        g2.drawLine(tailX - 5, tailY - 1, tailX + 5, tailY - 1);

        g2.setColor(TEXT);
        int baseline = boxY + PADDING_Y + fm.getAscent();
        for (int i = 0; i < lines.size(); i++) {
            g2.drawString(lines.get(i), boxX + PADDING_X, baseline + i * lineHeight);
        }
    }

    /** 按显示宽度折行：中文逐字可断，英文单词和数字尽量保持完整 */
    private static List<String> wrap(String text, FontMetrics fm, int maxWidth) {
        List<String> lines = new ArrayList<>();
        String[] paragraphs = text.split("\n", -1);
        for (String paragraph : paragraphs) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            StringBuilder current = new StringBuilder();
            int currentWidth = 0;
            int i = 0;
            while (i < paragraph.length()) {
                int j = i + 1;
                if (isWordChar(paragraph.charAt(i))) {
                    while (j < paragraph.length() && isWordChar(paragraph.charAt(j))) {
                        j++;
                    }
                }
                String token = paragraph.substring(i, j);
                int tokenWidth = fm.stringWidth(token);
                if (currentWidth > 0 && currentWidth + tokenWidth > maxWidth) {
                    lines.add(current.toString());
                    current.setLength(0);
                    currentWidth = 0;
                }
                if (tokenWidth > maxWidth) {
                    // 单个很长的英文串也放不下时，退化为逐字符折行
                    for (int k = 0; k < token.length(); k++) {
                        String ch = token.substring(k, k + 1);
                        int charWidth = fm.stringWidth(ch);
                        if (currentWidth > 0 && currentWidth + charWidth > maxWidth) {
                            lines.add(current.toString());
                            current.setLength(0);
                            currentWidth = 0;
                        }
                        current.append(ch);
                        currentWidth += charWidth;
                    }
                } else {
                    current.append(token);
                    currentWidth += tokenWidth;
                }
                i = j;
            }
            if (current.length() > 0) {
                lines.add(current.toString());
            }
        }
        if (lines.isEmpty()) {
            lines.add("");
        }
        return lines;
    }

    private static boolean isWordChar(char ch) {
        return (ch >= '0' && ch <= '9')
                || (ch >= 'A' && ch <= 'Z')
                || (ch >= 'a' && ch <= 'z')
                || ch == '.' || ch == '%' || ch == '+' || ch == '-' || ch == '/';
    }
}
