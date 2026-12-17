package com.group.pet.model;

import java.io.Serializable;

/**
 * 宠物抽象基类：封装所有宠物共有的属性和行为。
 * 实现 Serializable 表示对象可以被序列化成文件（存档功能）。
 */
public abstract class Pet implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;          // 名字
    private int hp = 100;         // 生命值 0~100
    private int fullness = 80;    // 饱食度 0~100
    private int mood = 80;        // 心情值 0~100
    private int level = 1;        // 等级
    private int exp = 0;          // 经验
    private int days = 1;         // 存活天数

    protected Pet(String name) {
        this.name = name;
    }

    /** 叫声：不同宠物叫声不同，强制子类重写 */
    public abstract String playSound();

    /** 玩耍时的专属文案钩子，子类可重写 */
    public String onPlay() {
        return name + "开心地蹭了蹭你。";
    }

    /** 当前状态：由数值自动计算 */
    public PetState currentState() {
        return PetState.of(hp, fullness);
    }

    public boolean isDead() {
        return currentState() == PetState.DEAD;
    }

    /** 升级阈值：等级越高，升级所需经验越多 */
    public int expTarget() {
        return level * 100;
    }

    /** 生成宠物档案文本（不直接打印，由控制台或界面层决定怎么展示） */
    public String describe() {
        return "------------------------------\n"
                + "名字：" + name + "（" + petType() + "）\n"
                + "状态：" + currentState() + "\n"
                + "生命：" + hp + "    饱食：" + fullness + "    心情：" + mood + "\n"
                + "等级：" + level + "    经验：" + exp + "/" + expTarget() + "\n"
                + "存活天数：" + days + "\n"
                + "------------------------------";
    }

    /** 类型中文名，由子类提供 */
    protected abstract String petType();

    /* ---------- 公共 getter / setter，数值统一夹在 0~100 ---------- */
    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getFullness() { return fullness; }
    public int getMood() { return mood; }
    public int getLevel() { return level; }
    public int getExp() { return exp; }
    public int getDays() { return days; }

    public void setHp(int hp) { this.hp = clamp(hp); }
    public void setFullness(int fullness) { this.fullness = clamp(fullness); }
    public void setMood(int mood) { this.mood = clamp(mood); }
    public void setDays(int days) { this.days = Math.max(1, days); }

    /**
     * 增加经验并处理连续升级。
     *
     * @return 本次一共升了几级，交给业务层拼接提示文案
     */
    public int addExp(int value) {
        if (value <= 0) {
            return 0;
        }
        this.exp += value;
        int gainedLevels = 0;
        while (this.exp >= expTarget()) {
            this.exp -= expTarget();
            this.level++;
            gainedLevels++;
            setHp(hp + 10);
            setFullness(fullness + 10);
            setMood(mood + 10);
        }
        return gainedLevels;
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }
}
