package top.time_blog.spying;

import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.checkerframework.checker.lock.qual.Holding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public final class Spying extends JavaPlugin implements Listener {
    private static final Logger log = LogManager.getLogger(Spying.class);
    private final HashMap<UUID, List<UUID>> SpyingMap = new HashMap<>(); // 创建字典 存储被隐身玩家
    @Override
    public void onEnable() {
        // Plugin startup logic
        log.info("Spying Run!");
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getScheduler().runTaskTimer(this, () -> {

            for (UUID uuid : SpyingMap.keySet()) {
                Player user = getServer().getPlayer(uuid);
                if (user != null && user.isOnline()) {
                    user.sendActionBar("§f\uD83D\uDC41§a目前处于视奸模式§f\uD83D\uDC41");
                }
            }


        }, 0L, 40L);
        this.getLifecycleManager().registerEventHandler(
                LifecycleEvents.COMMANDS,
                event -> {
                    var reg = event.registrar();
                    reg.register(
                            Commands.literal("spying")
                                    .requires(sender -> sender.getSender().hasPermission("spying.use"))
                                    .executes(ctx -> {
                                        var sender = ctx.getSource().getSender();
                                        if (!(sender instanceof Player player)) {
                                            sender.sendMessage("§c该命令需要以玩家身份执行");
                                            return 0;
                                        }

                                        if (SpyingMap.containsKey(player.getUniqueId())) {

                                            List<UUID> EffectivePlayer = SpyingMap.get(player.getUniqueId());

                                            for (UUID uuid : EffectivePlayer) {
                                                Player onUser = getServer().getPlayer(uuid);
                                                if (onUser != null && !onUser.equals(player)) {
                                                    onUser.showPlayer(this, player);
                                                }
                                            }
                                            SpyingMap.remove(player.getUniqueId());
                                            player.sendMessage("§c你已取消视奸模式");
                                            getServer().broadcastMessage("§e" + player.getName() + "加入了游戏");
                                        }else {
                                            extracted(player, true);
                                        }
                                        return 1;
                                    })
                                    .build()

                    );
        });

    }

    private void extracted(Player player, boolean msg) {

        List<UUID> onlinePlayer = new ArrayList<>();

        for (Player p : getServer().getOnlinePlayers()) {
            onlinePlayer.add(p.getUniqueId());
        }

        SpyingMap.put(player.getUniqueId(), onlinePlayer);

        if (onlinePlayer.size() > 1) {
            for (UUID uuid : onlinePlayer) {
                Player onUser = getServer().getPlayer(uuid);
                if (onUser != null && !onUser.equals(player)) {
                    onUser.hidePlayer(this, player);
                }
            }
        }

        log.info("{}进入了隐身模式", player.getName());
        if (msg){
            getServer().broadcastMessage("§e" + player.getName() + "退出了游戏");
        }
        player.sendMessage("§a你已进入视奸模式");
    }


    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player joined = event.getPlayer();
        // 如果这个玩家是隐身状态
        if (SpyingMap.containsKey(joined.getUniqueId())) {
            event.joinMessage(null);
            joined.sendActionBar("§a目前处于视奸模式");
            extracted(joined, false);
        }
        for (UUID uuid : SpyingMap.keySet()) {
            Player vanished = getServer().getPlayer(uuid);
            if (vanished != null && vanished.isOnline()) {
                joined.hidePlayer(this, vanished);
                List<UUID> EffectivePlayer = SpyingMap.get(uuid);
                if (!EffectivePlayer.contains(joined.getUniqueId())) {
                    EffectivePlayer.add(joined.getUniqueId());
                }
            }
        }
    }
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (SpyingMap.containsKey(event.getPlayer().getUniqueId())) {
            event.quitMessage(null);
        }
    }



    @Override
    public void onDisable() {

        for (UUID uuid : new ArrayList<>(SpyingMap.keySet())) {

            Player vanished = getServer().getPlayer(uuid);
            if (vanished != null) {

                List<UUID> viewers = SpyingMap.get(uuid);

                for (UUID viewerUUID : viewers) {
                    Player viewer = getServer().getPlayer(viewerUUID);
                    if (viewer != null) {
                        viewer.showPlayer(this, vanished);
                    }
                }
            }
        }

        SpyingMap.clear();
        log.info("Spying Stop");
    }

}
