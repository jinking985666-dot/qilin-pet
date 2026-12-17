package com.group.pet.desktop;

import java.io.File;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * 单实例锁：在系统临时目录里对固定文件加排他锁。
 * 同一台电脑上第二个程序启动时拿不到锁，直接判定为重复启动。
 * 相比占用固定端口，文件锁不会和别的软件抢端口；进程退出后锁自动释放。
 */
public class SingleInstance {

    private static final String LOCK_FILE_NAME = "qilin-pet.lock";

    private FileChannel channel;
    private FileLock lock;

    /**
     * 尝试获取唯一运行资格。
     *
     * @return true 表示可以启动；false 表示已有一个桌宠在运行
     */
    public boolean tryAcquire() {
        if (lock != null) {
            return true;
        }
        try {
            Path lockPath = new File(System.getProperty("java.io.tmpdir"), LOCK_FILE_NAME).toPath();
            channel = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            try {
                lock = channel.tryLock();
            } catch (OverlappingFileLockException e) {
                lock = null;
            }
            if (lock == null) {
                closeChannel();
                return false;
            }
            return true;
        } catch (IOException e) {
            // 锁文件创建失败时不阻止启动，避免误伤正常使用
            closeChannel();
            System.err.println("无法创建单实例锁，继续启动：" + e.getMessage());
            return true;
        }
    }

    /** 释放锁；System.exit 时操作系统也会自动释放，这里给需要主动清理的场景使用 */
    public void release() {
        if (lock != null) {
            try {
                lock.release();
            } catch (IOException ignored) {
                // 释放失败不影响程序退出
            }
            lock = null;
        }
        closeChannel();
    }

    private void closeChannel() {
        if (channel != null) {
            try {
                channel.close();
            } catch (IOException ignored) {
                // 关闭失败不影响后续启动判断
            }
            channel = null;
        }
    }
}
