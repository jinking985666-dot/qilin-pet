package com.group.pet.model;

/**
 * 麒麟：中国古代神话神兽，设为作品的唯一宠物类型。
 * 性情仁厚，初始各项数值均衡且略高。
 */
public class Qilin extends Pet {

    public Qilin(String name) {
        super(name);
        setHp(100);
        setFullness(85);
        setMood(88);
    }

    @Override
    protected String petType() {
        return "麒麟";
    }

    @Override
    public String playSound() {
        return "呦——（清越如钟）";
    }

    @Override
    public String onPlay() {
        return getName() + "足下生云，绕着你轻快地转了一圈。";
    }
}
