package com.group.pet;

import com.group.pet.desktop.DesktopPetWindow;
import com.group.pet.desktop.SingleInstance;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * 程序入口：启动桌面宠物。
 * 启动前先抢单实例锁，防止桌面上出现多个桌宠。
 */
public class Main {

    public static void main(String[] args) {
        final SingleInstance instance = new SingleInstance();
        if (!instance.tryAcquire()) {
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    JOptionPane.showMessageDialog(null,
                            "麒麟已经在桌面上运行啦，不要重复启动。",
                            "提示",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            });
            return;
        }

        // 进程退出时兜底释放锁；正常退出路径会先由窗口自己保存并 System.exit
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                instance.release();
            }
        }));

        System.out.println("萌宠养成记启动中……神兽麒麟已现身，右键可操作，左键可拖动。");
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    new DesktopPetWindow().setVisible(true);
                } catch (RuntimeException | Error e) {
                    instance.release();
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                            "桌宠启动失败：" + e.getMessage(),
                            "错误",
                            JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            }
        });
    }
}
