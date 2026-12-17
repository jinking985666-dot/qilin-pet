package com.group.pet.service;

import com.group.pet.exception.OverfeedException;
import com.group.pet.exception.PetDeadException;
import com.group.pet.exception.PetTiredException;
import com.group.pet.model.Pet;

/**
 * 业务实现类：所有数值规则集中在这里，
 * 桌宠窗口和控制台菜单共用同一套规则，保证两边行为一致。
 */
public class PetServiceImpl implements PetService {

    private final Pet pet;

    public PetServiceImpl(Pet pet) {
        this.pet = pet;
    }

    @Override
    public String feed() throws OverfeedException, PetDeadException {
        ensureAlive();
        if (pet.getFullness() >= 100) {
            throw new OverfeedException(pet.getName());
        }
        pet.setFullness(pet.getFullness() + 20);
        StringBuilder message = new StringBuilder("咔嚓咔嚓，真好吃！饱食度 " + pet.getFullness());
        appendLevelUp(message, pet.addExp(5));
        return message.toString();
    }

    @Override
    public String play() throws PetTiredException, PetDeadException {
        ensureAlive();
        if (pet.getMood() < 20) {
            throw new PetTiredException(pet.getName());
        }
        pet.setMood(pet.getMood() + 15);
        pet.setFullness(pet.getFullness() - 10);
        StringBuilder message = new StringBuilder(pet.onPlay() + " 心情 " + pet.getMood());
        appendLevelUp(message, pet.addExp(20));
        return message.toString();
    }

    @Override
    public String rest() throws PetDeadException {
        ensureAlive();
        pet.setHp(pet.getHp() + 15);
        pet.setMood(pet.getMood() - 5);
        return "小憩了一会儿，精神好多了，生命值 " + pet.getHp();
    }

    @Override
    public String passDay() throws PetDeadException {
        ensureAlive();
        pet.setDays(pet.getDays() + 1);
        pet.setFullness(pet.getFullness() - 5);
        pet.setMood(pet.getMood() - 3);

        StringBuilder info = new StringBuilder("第 " + pet.getDays() + " 天：");
        if (pet.getFullness() < 20) {
            pet.setHp(pet.getHp() - 8);
            info.append("因为饥饿，生命值 -8。");
        } else {
            info.append("平安度过一天。");
        }

        if (pet.isDead()) {
            throw new PetDeadException(pet.getName());
        }
        return info.toString();
    }

    @Override
    public Pet getPet() {
        return pet;
    }

    /** 死亡检查放在每个互动开头，避免界面层各写一遍 */
    private void ensureAlive() throws PetDeadException {
        if (pet.isDead()) {
            throw new PetDeadException(pet.getName());
        }
    }

    private void appendLevelUp(StringBuilder message, int gainedLevels) {
        if (gainedLevels > 0) {
            message.append(" 升级到 ").append(pet.getLevel()).append(" 级！");
        }
    }
}
