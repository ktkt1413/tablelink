package com.tablelink.restaurant.common.redis;

public final class RedisKey {
    private static final String PREFIX = "tablelink:";

    private RedisKey() {
    }

    public static String seatAvailable(Long slotId) {
        return PREFIX + "seat:available:" + slotId;
    }

    public static String seatLock(Long slotId) {
        return PREFIX + "seat:lock:" + slotId;
    }
}
