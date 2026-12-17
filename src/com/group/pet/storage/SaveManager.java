package com.group.pet.storage;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import com.group.pet.model.Pet;

/**
 * 存档管理器：用对象序列化把宠物对象写入 save.dat，
 * 下次启动再从文件读回来，实现「退出接着养」。
 *
 * 对应课本 IO 章节：ObjectOutputStream / ObjectInputStream。
 * 写入时先写临时文件再原子替换，避免中途崩溃把旧存档写坏。
 */
public class SaveManager {

    public static final String DEFAULT_SAVE_PATH = "save.dat";

    private final Path saveFile;

    public SaveManager(String filePath) {
        this(Paths.get(filePath));
    }

    public SaveManager(Path saveFile) {
        this.saveFile = saveFile.toAbsolutePath();
    }

    /** 存档：把内存里的对象整体写进文件 */
    public void save(Pet pet) throws IOException {
        Path parent = saveFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path tempFile = saveFile.resolveSibling(saveFile.getFileName() + ".tmp");
        try {
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(tempFile))) {
                oos.writeObject(pet);
            }
            try {
                Files.move(tempFile, saveFile,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, saveFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    /** 读档：把文件还原成对象；没有存档时返回 null */
    public Pet load() throws IOException, ClassNotFoundException {
        if (!Files.exists(saveFile)) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(saveFile))) {
            Object data = ois.readObject();
            if (data instanceof Pet) {
                return (Pet) data;
            }
            throw new IOException("存档内容不是宠物对象");
        }
    }

    /** 删除存档（宠物死亡后重新开始时使用） */
    public void delete() throws IOException {
        Files.deleteIfExists(saveFile);
    }

    public boolean hasSave() {
        return Files.exists(saveFile);
    }
}
