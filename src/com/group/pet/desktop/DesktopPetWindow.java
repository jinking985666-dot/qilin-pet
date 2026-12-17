package com.group.pet.desktop;

import java.awt.AWTException;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MenuItem;
import java.awt.Point;
import java.awt.PopupMenu;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Random;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import com.group.pet.exception.PetGameException;
import com.group.pet.model.Pet;
import com.group.pet.model.PetState;
import com.group.pet.model.Qilin;
import com.group.pet.service.PetService;
import com.group.pet.service.PetServiceImpl;
import com.group.pet.storage.SaveManager;

/**
 * 桌面宠物主窗口：
 * 无边框透明置顶，可拖动；右键角色化菜单；多帧动作切换；
 * 状态面板跟随；系统托盘；启动自动读档、退出自动存档。
 */
public class DesktopPetWindow extends JWindow {

    private static final int SIZE = 200;
    private static final long serialVersionUID = 1L;
    private static final int ACTION_TICKS = 30;
    private static final int BUBBLE_TICKS = 40;

    private final SaveManager saveManager = new SaveManager(SaveManager.DEFAULT_SAVE_PATH);
    private final Pet pet;
    private final PetService service;
    private final PetCanvas canvas = new PetCanvas();
    private final StatusPanel panel = new StatusPanel();
    private final Random random = new Random();

    private Timer timer;
    private TrayIcon trayIcon;
    private JMenuItem sleepMenuItem;
    private boolean panelVisible = true;
    private boolean shuttingDown;

    // 动画与状态
    private int tick;
    private int squashTick = -1;
    private PetFrame frame = PetFrame.IDLE;
    private int actionUntilTick = -1;
    private String bubbleText;
    private int bubbleUntilTick = -1;

    // 碎碎念与睡眠
    private boolean sleeping;
    private int nextIdleTick = 600;
    private int nextSleepTick = 400;

    // 眨眼微动
    private int nextBlinkTick = 80;
    private int blinkUntilTick = -1;

    // 轻量屏幕漫游：仅水平方向小范围移动
    private boolean roaming;
    private int roamTargetX;
    private int roamDir;
    private int nextRoamTick = 500;

    // 被拎起：本次拎起随机选中的反应帧下标
    private boolean beingDragged;
    private int liftIndex;

    public DesktopPetWindow() {
        setBackground(new Color(0, 0, 0, 0));
        setAlwaysOnTop(true);

        pet = loadPet();
        service = new PetServiceImpl(pet);

        canvas.setPreferredSize(new Dimension(SIZE, SIZE));
        setContentPane(canvas);

        JPopupMenu menu = buildMenu();
        installDrag(menu);

        pack();
        locateAtBottomRight();
        installTray();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                shutdown();
            }
        });

        panel.refresh(pet);
        panel.follow(getX(), getY());
        panel.setVisible(panelVisible);

        if (pet.currentState() == PetState.DEAD) {
            showBubble("小麒已经离开了……");
        } else {
            showBubble(PetLines.greeting(java.time.LocalTime.now().getHour()));
        }

        // 50ms 一帧的动画定时器（保存引用，退出时可以停止）
        timer = new Timer(50, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tick++;
                finishActionIfNeeded();
                driveBlink();
                driveRoam();
                driveIdleTalk();
                canvas.repaint();
            }
        });
        timer.start();
    }

    /* ---------- 存档 ---------- */

    private Pet loadPet() {
        if (saveManager.hasSave()) {
            try {
                Pet loaded = saveManager.load();
                if (loaded != null) {
                    if (loaded.currentState() == PetState.DEAD) {
                        System.out.println("存档里的麒麟已经离开，重新领养一只。");
                        saveManager.delete();
                    } else {
                        System.out.println("已读取存档，继续陪伴 " + loaded.getName());
                        return loaded;
                    }
                }
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("读档失败，重新领养：" + e.getMessage());
            }
        }
        return new Qilin("小麒");
    }

    private void saveGame(boolean notify) {
        try {
            saveManager.save(pet);
            if (notify) {
                showBubble("已存档，下次接着养");
            }
        } catch (IOException e) {
            System.err.println("存档失败：" + e.getMessage());
            if (notify) {
                showBubble("存档失败：" + e.getMessage());
            }
        }
    }

    /** 统一的退出入口：停定时器、存档、移除托盘、关闭所有窗口，最后结束进程 */
    private void shutdown() {
        if (shuttingDown) {
            return;
        }
        shuttingDown = true;
        if (timer != null) {
            timer.stop();
        }
        saveGame(false);
        if (trayIcon != null) {
            SystemTray.getSystemTray().remove(trayIcon);
            trayIcon = null;
        }
        panel.dispose();
        dispose();
        System.exit(0);
    }

    /* ---------- 菜单 ---------- */

    private JPopupMenu buildMenu() {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem feed = new JMenuItem("🍚 喂食");
        JMenuItem play = new JMenuItem("☁️ 玩耍");
        JMenuItem rest = new JMenuItem("💤 休息");
        JMenuItem status = new JMenuItem("📜 查看状态");
        JMenuItem save = new JMenuItem("💾 立即存档");
        JMenuItem sleep = new JMenuItem("🌙 睡觉");
        sleepMenuItem = sleep;
        JMenuItem togglePanel = new JMenuItem("📊 隐藏状态面板");
        JMenuItem hide = new JMenuItem("🪟 最小化到托盘");
        JMenuItem exit = new JMenuItem("❌ 退出");

        feed.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doFeed(); }
        });
        play.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doPlay(); }
        });
        rest.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { doRest(); }
        });
        status.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.out.println(pet.describe());
                showBubble("我现在状态：" + pet.currentState()
                        + "，等级 " + pet.getLevel() + "，存活 " + pet.getDays() + " 天");
            }
        });
        save.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { saveGame(true); }
        });
        sleep.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { toggleSleep(); }
        });
        togglePanel.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                panelVisible = !panelVisible;
                panel.setVisible(panelVisible && isVisible());
                togglePanel.setText(panelVisible ? "📊 隐藏状态面板" : "📊 显示状态面板");
            }
        });
        hide.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { hideToTray(); }
        });
        exit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { shutdown(); }
        });

        menu.add(feed);
        menu.add(play);
        menu.add(rest);
        menu.add(status);
        menu.add(save);
        menu.add(sleep);
        menu.add(togglePanel);
        menu.addSeparator();
        menu.add(hide);
        menu.add(exit);
        return menu;
    }

    /* ---------- 互动：业务层 + 动作帧 + 面板刷新 ---------- */

    private void doFeed() {
        if (blockedBySleep()) {
            return;
        }
        try {
            String msg = service.feed();
            startAction(PetFrame.EAT);
            showBubble(msg);
        } catch (PetGameException e) {
            showBubble(e.getMessage());
        }
        panel.refresh(pet);
    }

    private void doPlay() {
        if (blockedBySleep()) {
            return;
        }
        try {
            String msg = service.play();
            startAction(PetFrame.PLAY);
            showBubble(msg);
        } catch (PetGameException e) {
            // 没精神等被拒绝的情况不播放动作帧，只提示
            showBubble(e.getMessage());
        }
        panel.refresh(pet);
    }

    private void doRest() {
        if (blockedBySleep()) {
            return;
        }
        try {
            String msg = service.rest();
            frame = PetFrame.IDLE;
            actionUntilTick = -1;
            kickSquash();
            showBubble(msg);
        } catch (PetGameException e) {
            showBubble(e.getMessage());
        }
        panel.refresh(pet);
    }

    /** 睡觉时拦下喂食/玩耍/休息，避免动作帧和睡觉帧互相覆盖 */
    private boolean blockedBySleep() {
        if (sleeping) {
            showBubble("小麒正在睡觉，先叫醒它吧。");
            return true;
        }
        return false;
    }

    private void startAction(PetFrame actionFrame) {
        frame = actionFrame;
        actionUntilTick = tick + ACTION_TICKS;
        kickSquash();
    }

    /** 动作帧播放结束：回到睡觉帧或待机帧 */
    private void finishActionIfNeeded() {
        if (actionUntilTick > 0 && tick >= actionUntilTick) {
            frame = sleeping ? PetFrame.SLEEP : PetFrame.IDLE;
            actionUntilTick = -1;
        }
    }

    private void kickSquash() {
        squashTick = tick;
    }

    private void showBubble(String text) {
        if (text == null) {
            return;
        }
        bubbleText = text;
        // 文案越长，气泡停留时间略长一些
        int duration = BUBBLE_TICKS + Math.min(30, text.length() / 3);
        bubbleUntilTick = tick + duration;
    }

    /* ---------- 碎碎念与睡觉 ---------- */

    private void driveIdleTalk() {
        if (pet.currentState() == PetState.DEAD || actionUntilTick > 0) {
            return;
        }
        if (sleeping) {
            if (tick >= nextSleepTick) {
                showBubble(PetLines.sleepTalk());
                nextSleepTick = tick + 500 + random.nextInt(300);
            }
            return;
        }
        if (tick >= nextIdleTick) {
            showBubble(PetLines.idleTalk(pet.getFullness(), pet.getMood()));
            // 下一次间隔 30~60 秒（600~1200 帧）
            nextIdleTick = tick + 600 + random.nextInt(600);
        }
    }

    /** 眨眼：每隔 2~6 秒闭眼 3 帧（约 150ms），只在待机帧生效 */
    private void driveBlink() {
        if (frame != PetFrame.IDLE || sleeping || beingDragged) {
            return;
        }
        if (blinkUntilTick > 0) {
            if (tick >= blinkUntilTick) {
                blinkUntilTick = -1;
                nextBlinkTick = tick + 40 + random.nextInt(80);
            }
            return;
        }
        if (tick >= nextBlinkTick) {
            blinkUntilTick = tick + 3;
        }
    }

    /**
     * 轻量漫游：只在水平方向小范围左右挪动，垂直位置不变；
     * 每帧挪 2 像素，配合 paintComponent 里的爬行摆动表现移动感。
     */
    private void driveRoam() {
        if (sleeping || beingDragged || actionUntilTick > 0 || !isVisible()) {
            return;
        }
        if (roaming) {
            int x = getX();
            if (x == roamTargetX) {
                roaming = false;
                roamDir = 0;
                nextRoamTick = tick + 400 + random.nextInt(600);
                return;
            }
            int nx = stepToward(x, roamTargetX, 2);
            roamDir = nx > x ? 1 : -1;
            setLocation(nx, getY());
            panel.follow(nx, getY());
            return;
        }
        if (tick >= nextRoamTick) {
            Rectangle screen = getGraphicsConfiguration().getBounds();
            int margin = 30;
            int minX = screen.x + margin;
            int maxX = screen.x + screen.width - SIZE - margin;
            // 仅在当前位置左右 60~140px 内选一个目标点
            int range = 60 + random.nextInt(81);
            int sign = random.nextBoolean() ? 1 : -1;
            roamTargetX = clamp(getX() + sign * range, minX, maxX);
            // 目标被边界夹回原位时，本次不漫游，重新计时
            if (roamTargetX != getX()) {
                roaming = true;
            } else {
                nextRoamTick = tick + 200 + random.nextInt(300);
            }
        }
    }

    private int stepToward(int current, int target, int maxStep) {
        if (current == target) {
            return current;
        }
        int diff = target - current;
        if (Math.abs(diff) <= maxStep) {
            return target;
        }
        return current + (diff > 0 ? maxStep : -maxStep);
    }

    private int clamp(int value, int min, int max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    private void toggleSleep() {
        if (pet.currentState() == PetState.DEAD) {
            showBubble("小麒已经离开了……");
            return;
        }
        sleeping = !sleeping;
        actionUntilTick = -1;
        kickSquash();
        if (sleeping) {
            frame = PetFrame.SLEEP;
            showBubble("小麒睡啦，晚安……");
            nextSleepTick = tick + 300;
        } else {
            frame = PetFrame.IDLE;
            showBubble("睡醒啦，精神百倍！");
            nextIdleTick = tick + 600;
        }
        if (sleepMenuItem != null) {
            sleepMenuItem.setText(sleeping ? "☀️ 醒来" : "🌙 睡觉");
        }
    }

    /** 左键单击（没发生拖动）：睡觉时叫醒，醒着时蹦跳回嘴 */
    private void handleClick() {
        if (pet.currentState() == PetState.DEAD) {
            showBubble("小麒已经离开了……");
            return;
        }
        if (sleeping) {
            toggleSleep();
            return;
        }
        kickSquash();
        showBubble(PetLines.clickTalk());
    }

    /* ---------- 呼吸与回弹 ---------- */

    private double breath() {
        return Math.sin(tick / 20.0) * 0.02;
    }

    private double squashAmp() {
        if (squashTick < 0) {
            return 0;
        }
        int d = tick - squashTick;
        if (d > 8) {
            squashTick = -1;
            return 0;
        }
        if (d < 3) {
            return 0.12 * (3 - d) / 3.0;
        }
        return -0.06 * (8 - d) / 5.0;
    }

    /* ---------- 拖拽与托盘显隐 ---------- */

    private void hideToTray() {
        if (timer != null) {
            timer.stop();
        }
        panel.setVisible(false);
        setVisible(false);
    }

    private void showFromTray() {
        setVisible(true);
        panel.setVisible(panelVisible);
        panel.follow(getX(), getY());
        setAlwaysOnTop(true);
        if (timer != null && !timer.isRunning()) {
            timer.start();
        }
    }

    private void installDrag(JPopupMenu menu) {
        MouseAdapter drag = new MouseAdapter() {
            private Point pressPoint;
            private boolean moved;

            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    menu.show(canvas, e.getX(), e.getY());
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    pressPoint = e.getPoint();
                    moved = false;
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                beingDragged = false;
                if (e.isPopupTrigger()) {
                    menu.show(canvas, e.getX(), e.getY());
                } else if (SwingUtilities.isLeftMouseButton(e) && !moved) {
                    handleClick();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (pressPoint == null || !SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                // 位移超过 4 像素才算拖动，避免手抖误判
                if (Math.abs(e.getX() - pressPoint.x) > 4
                        || Math.abs(e.getY() - pressPoint.y) > 4) {
                    moved = true;
                    // 仅在刚进入拎起状态时随机选一次反应，整次拖动保持不变
                    if (!beingDragged) {
                        liftIndex = random.nextInt(PetPainter.liftCount());
                    }
                    beingDragged = true;
                }
                if (!moved) {
                    return;
                }
                Point windowPoint = getLocation();
                int nx = windowPoint.x + e.getX() - pressPoint.x;
                int ny = windowPoint.y + e.getY() - pressPoint.y;
                setLocation(nx, ny);
                panel.follow(nx, ny);
            }
        };
        canvas.addMouseListener(drag);
        canvas.addMouseMotionListener(drag);
    }

    private void locateAtBottomRight() {
        Rectangle screen = getGraphicsConfiguration().getBounds();
        int x = screen.x + screen.width - SIZE - 40;
        int y = screen.y + screen.height - SIZE - 60;
        setLocation(x, y);
    }

    /* ---------- 系统托盘 ---------- */

    private void installTray() {
        if (!SystemTray.isSupported()) {
            return;
        }
        PopupMenu trayMenu = new PopupMenu();
        MenuItem show = new MenuItem("显示麒麟");
        MenuItem quit = new MenuItem("退出");
        show.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showFromTray();
            }
        });
        quit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                shutdown();
            }
        });
        trayMenu.add(show);
        trayMenu.add(quit);

        BufferedImage icon = PetPainter.rawImage();
        if (icon == null) {
            System.err.println("缺少待机形象资源，跳过系统托盘注册。");
            return;
        }
        trayIcon = new TrayIcon(icon, "麒麟桌宠", trayMenu);
        trayIcon.setImageAutoSize(true);
        trayIcon.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showFromTray();
            }
        });
        try {
            SystemTray.getSystemTray().add(trayIcon);
        } catch (AWTException e) {
            trayIcon = null;
            System.err.println("系统托盘注册失败：" + e.getMessage());
        }
    }

    /* ---------- 画布 ---------- */

    private class PetCanvas extends JComponent {
        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            double weak = weakFactor();

            if (beingDragged) {
                // 被拎起：直接绘制本次拎起随机选中的反应帧（生气/委屈/开心）
                PetPainter.paintLifted(g2, getWidth(), getHeight(), liftIndex);
            } else {
                double amp = squashAmp();
                double sy = 1 + breath() - amp - 0.05 * weak;
                double sx = 1 - breath() * 0.6 + amp * 0.8;
                double bounce = amp * 12;

                if (roaming) {
                    // 爬行挪动：朝移动方向轻微前倾，配合节奏性小幅起伏、左右摇摆
                    double rhythm = Math.abs(Math.sin(tick / 5.0));
                    double angle = roamDir * 0.05 + Math.sin(tick / 6.0) * 0.03;
                    g2.rotate(angle, getWidth() / 2.0, getHeight() / 2.0);
                    bounce = rhythm * 3;
                    sx = 1 + rhythm * 0.03;
                    sy = 1 - rhythm * 0.04;
                }

                // 眨眼：直接绘制与待机帧同姿势的自然闭眼帧，不再手绘覆盖
                boolean eyesClosed = blinkUntilTick > 0 && frame == PetFrame.IDLE;
                PetPainter.paint(g2, getWidth(), getHeight(), frame, bounce, sx, sy, eyesClosed);
            }

            // 状态差：盖一层半透明冷色，整体发蔫
            if (weak > 0 && !beingDragged) {
                g2.setColor(new Color(90, 100, 125, (int) Math.round(38 * weak)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }

            if (bubbleText != null && tick < bubbleUntilTick) {
                BubbleRenderer.paint(g2, bubbleText, getWidth());
            }
            g2.dispose();
        }

        /** 两项指标低于阈值即开始发蔫，两项以上达到最明显 */
        private double weakFactor() {
            int hits = 0;
            if (pet.getFullness() < 30) {
                hits++;
            }
            if (pet.getMood() < 30) {
                hits++;
            }
            if (pet.getHp() < 40) {
                hits++;
            }
            return Math.min(1.0, hits / 2.0);
        }
    }
}
