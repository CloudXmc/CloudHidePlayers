package com.cloudxmc.hideplayers;

import com.cloudxmc.hideplayers.config.ConfigurationManager;
import com.cloudxmc.hideplayers.lib.PaperPingAdapter;
import com.cloudxmc.hideplayers.listener.PingListener;
import com.cloudxmc.hideplayers.util.TaskHandleVerification;
import com.cloudxmc.hideplayers.util.TextUtil;
import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import com.destroystokyo.paper.network.StatusClient;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.concurrent.Executors;
import net.kyori.adventure.text.Component;

/** 使用真实 API 事件和 YAML 解析器；不把本地检查冒充 Folia 真服测试。 */
public final class VerificationTest {
    private static final Component MOTD = Component.text("CloudXmc verification");
    private static final StatusClient CLIENT = new StatusClient() {
        public InetSocketAddress getAddress() { return new InetSocketAddress("127.0.0.1", 25565); }
        public int getProtocolVersion() { return 774; }
        public InetSocketAddress getVirtualHost() { return getAddress(); }
    };

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory(Path.of("build"), "verification-");
        for (String resource : new String[]{"config.yml", "messages.yml"}) {
            try (var input = VerificationTest.class.getClassLoader().getResourceAsStream(resource)) {
                if (input == null) throw new AssertionError(resource);
                Files.copy(input, directory.resolve(resource), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        ConfigurationManager configuration = new ConfigurationManager(directory);
        check(configuration.reload(), "initial configuration");
        PingListener listener = new PingListener(configuration);
        PaperServerListPingEvent event = event();
        event.getListedPlayers().add(new PaperServerListPingEvent.ListedPlayerInfo("PrivateName", UUID.randomUUID()));
        listener.onServerListPing(event);
        check(event.shouldHidePlayers(), "player field must be omitted by server");
        check(event.getNumPlayers() == -1 && event.getMaxPlayers() == -1, "API hidden count semantics");
        check(event.motd().equals(MOTD) && !event.isCancelled(), "MOTD and availability preserved");
        event.setHidePlayers(false);
        check(event.getNumPlayers() == 37 && event.getMaxPlayers() == 100, "underlying counts unchanged");
        check(event.getListedPlayers().size() == 1, "no player iteration or profile mutation");

        // 大量独立 ping 并发共享同一设置快照，不共享请求对象。
        try (var executor = Executors.newFixedThreadPool(8)) {
            var futures = new java.util.ArrayList<java.util.concurrent.Future<?>>();
            for (int i = 0; i < 2_000; i++) futures.add(executor.submit(() -> {
                PaperServerListPingEvent ownEvent = event();
                listener.onServerListPing(ownEvent);
                check(ownEvent.shouldHidePlayers(), "parallel hidden response");
            }));
            for (var future : futures) future.get();
        }
        Files.writeString(directory.resolve("config.yml"), "enabled: false\n");
        check(configuration.reload(), "disabled configuration");
        PaperServerListPingEvent disabled = event();
        listener.onServerListPing(disabled);
        check(!disabled.shouldHidePlayers() && disabled.getNumPlayers() == 37, "disabled mode untouched");
        disabled.setHidePlayers(true);
        listener.onServerListPing(disabled);
        check(disabled.shouldHidePlayers(), "disabled plugin preserves others' hidden flag");

        Files.writeString(directory.resolve("config.yml"), "enabled: true\n");
        String messages = Files.readString(directory.resolve("messages.yml"));
        Files.writeString(directory.resolve("messages.yml"), messages.replace("<red>你没有使用此指令的权限。</red>", "<red>缺少结束标签"));
        expectFailure(configuration);
        check(!configuration.current().enabled(), "invalid message must not partially publish enabled=true");
        Files.writeString(directory.resolve("messages.yml"), messages);
        Files.writeString(directory.resolve("config.yml"), "enabled: 'true'\n");
        expectFailure(configuration);
        check(!configuration.current().enabled(), "wrong type preserves snapshot");
        Files.writeString(directory.resolve("config.yml"), "enabled: true\n");
        configuration.close();
        check(!configuration.reload() && !configuration.current().enabled(), "no publish after disable");
        check(TextUtil.cloudGradient("<red>literal") != null, "preset gradient");
        PaperPingAdapter.checkAvailable();
        TaskHandleVerification.run();
        System.out.println("PASS: status privacy, preserved MOTD/counts, 2000 concurrent pings, reload rollback, disable guard, task cleanup races.");
    }

    private static PaperServerListPingEvent event() {
        return new PaperServerListPingEvent(CLIENT, MOTD, 37, 100, "Folia", 774, null);
    }

    private static void expectFailure(ConfigurationManager configuration) throws Exception {
        boolean failed = false;
        try { configuration.reload(); } catch (Exception expected) { failed = true; }
        check(failed, "invalid configuration rejected");
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
