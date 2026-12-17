package com.group.pet.desktop;

/**
 * 桌宠形象帧：每帧对应一张透明 PNG 资源。
 * 用枚举代替散落在各处的字符串，避免写错状态名。
 */
public enum PetFrame {
    IDLE("/com/group/pet/assets/qilin.png"),
    EAT("/com/group/pet/assets/qilin-eat.png"),
    PLAY("/com/group/pet/assets/qilin-play.png"),
    SLEEP("/com/group/pet/assets/qilin-sleep.png");

    private final String resourcePath;

    PetFrame(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    public String resourcePath() {
        return resourcePath;
    }
}
