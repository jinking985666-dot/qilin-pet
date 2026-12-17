package com.group.pet.exception;

/**
 * 宠物死亡异常：生命值归零、宠物无法继续养成时抛出。
 */
public class PetDeadException extends PetGameException {

    private static final long serialVersionUID = 1L;

    public PetDeadException(String petName) {
        super(petName + "的生命值归零……它化作一道祥云离开了。");
    }
}
