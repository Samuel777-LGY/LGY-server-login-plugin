package com.example.lgylogin;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// 模组主类注解，MODID是模组唯一标识符
@Mod(LGYLoginMod.MODID)
public class LGYLoginMod {
    // 定义模组ID
    public static final String MODID = "lgylogin";
    // 日志记录器
    private static final Logger LOGGER = LogManager.getLogger();

    // 构造函数
    public LGYLoginMod() {
        // 注册事件监听
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("LGY Login Plugin initialized!");
    }

    // 监听玩家登录事件
    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        // 获取登录的玩家
        var player = event.getPlayer();
        // 记录玩家登录信息
        LOGGER.info("Player logged in: {}", player.getGameProfile().getName());

        // 在这里添加登录验证逻辑
        // 例如：检查玩家是否在白名单中，验证玩家身份等

        // 登录成功消息
        player.sendMessage(net.minecraft.network.chat.Component.literal("欢迎回来，" + player.getGameProfile().getName() + "！"), player.getUUID());
    }

    // 监听玩家登出事件
    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        // 获取登出的玩家
        var player = event.getPlayer();
        // 记录玩家登出信息
        LOGGER.info("Player logged out: {}", player.getGameProfile().getName());
    }
}