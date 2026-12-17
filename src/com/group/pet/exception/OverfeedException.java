package com.group.pet.exception;

/**
 * 喂食过饱异常：饱食度已经满了还继续喂时抛出。
 */
public class OverfeedException extends PetGameException {

    private static final long serialVersionUID = 1L;

    public OverfeedException(String petName) {
        super(petName + "的胃已经被塞满了，再喂会坏掉的！");
    }
}
