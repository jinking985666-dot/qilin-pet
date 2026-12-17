package com.group.pet.exception;

/**
 * 宠物游戏异常的统一父类：
 * 自定义异常继承 Exception，属于「受检异常」，
 * 编译器会强制要求调用处处理（try-catch 或继续抛出）。
 */
public class PetGameException extends Exception {

    private static final long serialVersionUID = 1L;

    public PetGameException(String message) {
        super(message);
    }
}
