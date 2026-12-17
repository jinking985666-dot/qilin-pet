package com.group.pet.desktop;

import java.util.Random;

/**
 * 麒麟台词库（借鉴大肥鱼的「碎碎念」设计）：
 * 所有台词放在字符串数组里，用 Random 随机抽取，
 * 配合冷却计时，让宠物像活的一样偶尔自己说话。
 */
public final class PetLines {

    private static final Random RANDOM = new Random();

    private static final String[] GREETING_MORNING = {
        "主人早上好呀，今日也要元气满满！",
        "清晨的霞光真美，小麒给您请安啦。"
    };

    private static final String[] GREETING_NOON = {
        "中午好，记得按时吃饭哦。",
        "午安，忙了一上午，歇会儿吧。"
    };

    private static final String[] GREETING_AFTERNOON = {
        "下午好，忙了这么久，起来活动一下吧。",
        "午后的阳光暖洋洋的，小麒陪您慢慢忙。"
    };

    private static final String[] GREETING_EVENING = {
        "晚上好，今天辛苦啦。",
        "夜色降临，小麒陪您一起收尾。"
    };

    private static final String[] GREETING_NIGHT = {
        "夜深了，早点休息，别熬坏身体。",
        "这么晚还没睡呀，小麒陪您最后一会儿。"
    };

    private static final String[] IDLE_TALK = {
        "瑞兽踏云，祥瑞常伴左右。",
        "我头上的角，可是会带来好运的哦。",
        "主人专心做事的样子，真好看。",
        "悄悄说：我喜欢窗外的晚霞。",
        "伸个懒腰，呼——",
        "愿您今日所求，皆有回响。",
        "我不吵您，就安静待一会儿。",
        "麒麟现世，必有吉事发生。",
        "有点想念脚下的祥云了。",
        "主人要不要和小麒玩一会儿？"
    };

    // 状态联动台词：饿了 / 心情不好时主动表达需求
    private static final String[] HUNGRY_TALK = {
        "肚子咕咕叫了，什么时候开饭呀？",
        "好饿……再不吃东西，祥云都要散啦。",
        "主人，小麒的肚子在抗议了。",
        "闻到饭香了，可以喂我一点吗？"
    };

    private static final String[] BORED_TALK = {
        "好无聊，陪我玩一会儿嘛。",
        "主人好久没理我了，有点失落。",
        "想要一个抱抱，心情就会好起来。",
        "小麒蹲在原地等你很久啦。"
    };

    private static final String[] CLICK_TALK = {
        "咦？叫我有事吗？",
        "嘿嘿，我在呢。",
        "摸摸头，好舒服。",
        "您点一下，我就开心一下。",
        "小麒收到，随时待命！",
        "哇，被发现啦。"
    };

    private static final String[] SLEEP_TALK = {
        "呼……呼……",
        "Zzz……梦里有祥云。",
        "别吵，小麒在打盹呢。"
    };

    private PetLines() {
    }

    public static String greeting(int hour) {
        String[] pool;
        if (hour >= 5 && hour < 11) {
            pool = GREETING_MORNING;
        } else if (hour >= 11 && hour < 14) {
            pool = GREETING_NOON;
        } else if (hour >= 14 && hour < 18) {
            pool = GREETING_AFTERNOON;
        } else if (hour >= 18 && hour < 23) {
            pool = GREETING_EVENING;
        } else {
            pool = GREETING_NIGHT;
        }
        return pick(pool);
    }

    public static String idleTalk() {
        return pick(IDLE_TALK);
    }

    /**
     * 状态联动碎碎念：先看宠物是不是饿了、心情差，
     * 有明确需求时优先说对应台词，否则随机闲聊。
     */
    public static String idleTalk(int fullness, int mood) {
        if (fullness < 30) {
            return pick(HUNGRY_TALK);
        }
        if (mood < 30) {
            return pick(BORED_TALK);
        }
        return pick(IDLE_TALK);
    }

    public static String clickTalk() {
        return pick(CLICK_TALK);
    }

    public static String sleepTalk() {
        return pick(SLEEP_TALK);
    }

    private static String pick(String[] pool) {
        return pool[RANDOM.nextInt(pool.length)];
    }
}
