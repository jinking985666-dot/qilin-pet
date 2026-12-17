package com.group.pet.controller;

import java.io.IOException;
import java.util.Scanner;

import com.group.pet.model.Pet;
import com.group.pet.model.Qilin;
import com.group.pet.service.PetService;
import com.group.pet.service.PetServiceImpl;
import com.group.pet.storage.SaveManager;

/**
 * 控制台版入口：
 * 有存档就接着养，没有存档就领养（命名）一只麒麟，再进入菜单循环。
 * 与桌宠版共用 SaveManager 和 PetService。
 */
public class ConsoleMain {

    public static void main(String[] args) {
        SaveManager saveManager = new SaveManager(SaveManager.DEFAULT_SAVE_PATH);
        Scanner scanner = new Scanner(System.in);

        Pet pet = loadPet(saveManager);
        if (pet == null) {
            System.out.print("给你的麒麟起个名字：");
            String name = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            if (name.isEmpty()) {
                name = "小麒";
            }
            pet = new Qilin(name);
        } else {
            System.out.println("已读取存档，继续陪伴 " + pet.getName());
        }

        PetService service = new PetServiceImpl(pet);
        new GameController(service, scanner).start();
        scanner.close();

        if (pet.isDead()) {
            try {
                saveManager.delete();
                System.out.println("存档已清除，下次可以重新领养。");
            } catch (IOException e) {
                System.out.println("清除存档失败：" + e.getMessage());
            }
        } else {
            try {
                saveManager.save(pet);
                System.out.println("已自动存档。");
            } catch (IOException e) {
                System.out.println("存档失败：" + e.getMessage());
            }
        }
    }

    private static Pet loadPet(SaveManager saveManager) {
        if (!saveManager.hasSave()) {
            return null;
        }
        try {
            Pet loaded = saveManager.load();
            if (loaded == null) {
                return null;
            }
            if (loaded.isDead()) {
                System.out.println("存档里的麒麟已经离开了，重新领养一只吧。");
                saveManager.delete();
                return null;
            }
            return loaded;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("读档失败，将重新领养：" + e.getMessage());
            return null;
        }
    }
}
