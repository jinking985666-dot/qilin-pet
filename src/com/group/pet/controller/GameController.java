package com.group.pet.controller;

import java.util.Scanner;

import com.group.pet.exception.PetDeadException;
import com.group.pet.exception.PetGameException;
import com.group.pet.service.PetService;

/**
 * 控制台游戏控制器：
 * 负责打印菜单、读取键盘输入、调用业务层，
 * 用 while 循环让菜单反复出现直到用户选择退出。
 */
public class GameController {

    private final PetService service;
    private final Scanner scanner;

    public GameController(PetService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("===== 麒麟养成记（控制台版）=====");
        boolean running = true;

        while (running) {
            printMenu();
            int choice = readChoice();
            try {
                switch (choice) {
                    case 1:
                        System.out.println(service.feed());
                        break;
                    case 2:
                        System.out.println(service.play());
                        break;
                    case 3:
                        System.out.println(service.rest());
                        break;
                    case 4:
                        System.out.println(service.passDay());
                        break;
                    case 5:
                        System.out.println(service.getPet().describe());
                        break;
                    case 0:
                        running = false;
                        System.out.println("再见，麒麟会等你回来的。");
                        break;
                    default:
                        System.out.println("没有这个选项，请重新输入。");
                }
            } catch (PetDeadException e) {
                System.out.println("[异常] " + e.getMessage());
                running = false; // 宠物死亡，游戏结束
            } catch (PetGameException e) {
                // 过饱、没精神等「操作被拒绝」的异常都走这里，游戏继续
                System.out.println("[异常] " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("---------- 菜单 ----------");
        System.out.println("1. 喂食");
        System.out.println("2. 玩耍");
        System.out.println("3. 休息");
        System.out.println("4. 推进一天");
        System.out.println("5. 查看状态");
        System.out.println("0. 退出");
        System.out.print("请选择：");
    }

    /** 读取输入，输入不是数字时返回 -1；读到文件结尾时按退出处理，避免崩溃 */
    private int readChoice() {
        if (!scanner.hasNextLine()) {
            return 0;
        }
        String line = scanner.nextLine();
        try {
            return Integer.parseInt(line.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
