package com.group.pet.model;

/**
 * 宠物状态枚举：把「正常/饥饿/虚弱/死亡」四种状态集中管理，
 * 避免在代码里到处写魔法数字。
 */
public enum PetState {
    NORMAL("正常"),
    HUNGRY("饥饿"),
    WEAK("虚弱"),
    DEAD("死亡");

    private final String label;

    PetState(String label) {
        this.label = label;
    }

    /** 面向用户的中文名称 */
    public String label() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }

    /** 根据当前数值自动判定状态 */
    public static PetState of(int hp, int fullness) {
        if (hp <= 0) return DEAD;
        if (hp < 30) return WEAK;
        if (fullness < 20) return HUNGRY;
        return NORMAL;
    }
}
