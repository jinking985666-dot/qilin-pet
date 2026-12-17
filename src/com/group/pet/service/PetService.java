package com.group.pet.service;

import com.group.pet.exception.OverfeedException;
import com.group.pet.exception.PetDeadException;
import com.group.pet.exception.PetTiredException;
import com.group.pet.model.Pet;

/**
 * 宠物业务接口：规定「养成一个宠物」必须提供哪些操作。
 * 界面层（桌宠窗口、控制台）只依赖这个接口，
 * 不关心具体规则怎么实现——这就是面向接口编程。
 */
public interface PetService {

    /** 喂食：饱食度 +20、经验 +5；过饱抛 OverfeedException，已死亡抛 PetDeadException */
    String feed() throws OverfeedException, PetDeadException;

    /** 玩耍：心情 +15、经验 +20、饱食度 -10；没精神抛 PetTiredException，已死亡抛 PetDeadException */
    String play() throws PetTiredException, PetDeadException;

    /** 休息：生命 +15、心情 -5；已死亡抛 PetDeadException */
    String rest() throws PetDeadException;

    /** 推进一天：自然消耗，饥饿掉血；生命归零抛 PetDeadException */
    String passDay() throws PetDeadException;

    /** 取当前宠物（用于展示状态） */
    Pet getPet();
}
