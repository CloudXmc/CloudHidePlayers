package com.cloudxmc.hideplayers.lib;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;

/** 唯一的状态协议适配点；纯 Bukkit API 无法省略 players 字段。 */
public final class PaperPingAdapter {
    private PaperPingAdapter() { }

    public static void checkAvailable() {
        // 直接链接官方类型；不使用反射拼装接口，也不打包服务器已有依赖。
        PaperServerListPingEvent.getHandlerList();
        MiniMessage.miniMessage();
    }

    public static void hidePlayers(PaperServerListPingEvent event) {
        // 请求独占数据，必须在本次事件返回前同步修改，禁止异步保留 event。
        event.setHidePlayers(true);
    }
}
