package com.group.pet.exception;

/**
 * 宠物没精神异常：心情值过低时拒绝玩耍。
 */
public class PetTiredException extends PetGameException {

    private static final long serialVersionUID = 1L;

    public PetTiredException(String petName) {
        super(petName + "今天没精神，让它先休息一会儿吧。");
    }
}
