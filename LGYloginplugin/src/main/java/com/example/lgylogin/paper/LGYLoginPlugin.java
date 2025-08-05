package com.example.lgylogin.paper;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import java.util.HashSet;
import java.util.Set;
import com.example.lgylogin.paper.UserDataManager;

public class LGYLoginPlugin extends JavaPlugin implements Listener {

    // 存储已登录的玩家
    private final Set<String> loggedInPlayers = new HashSet<>();
    // 存储已通知过的玩家（确保提示只显示一次）
    private final Set<String> notifiedPlayers = new HashSet<>();
    // 服务器名称
    private final String SERVER_NAME = "LGY";
    // 用户数据管理器
    private UserDataManager userDataManager;

    @Override
    public void onEnable() {
        // 初始化用户数据管理器
        userDataManager = new UserDataManager(this);
        // 注册事件监听器
        getServer().getPluginManager().registerEvents(this, this);
        // 记录插件启用信息
        getLogger().info("LGY Login Plugin enabled!");
    }

    @Override
    public void onDisable() {
        // 记录插件禁用信息
        getLogger().info("LGY Login Plugin disabled!");
        // 清空登录玩家集合和通知玩家集合
        loggedInPlayers.clear();
        notifiedPlayers.clear();
    }

    // 监听玩家加入事件
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // 获取加入的玩家
        var player = event.getPlayer();
        String playerName = player.getName();
        // 记录玩家登录信息
        getLogger().info(String.format("Player joined: %s", playerName));

        // 检查玩家是否是首次加入（这里简化处理，实际可以通过配置文件或数据库判断）
        boolean isNewPlayer = !player.hasPlayedBefore();

        // 检查玩家是否已收到过提示
        if (!notifiedPlayers.contains(playerName)) {
            if (isNewPlayer) {
                // 新玩家提示注册
                player.sendMessage(ChatColor.YELLOW + "欢迎来到" + SERVER_NAME + "服务器！");
                player.sendMessage(ChatColor.YELLOW + "请输入 /register <密码> 进行注册");
                player.sendMessage(ChatColor.YELLOW + "注册后输入 /login <密码> 登录");
            } else {
                // 老玩家提示登录
                player.sendMessage(ChatColor.YELLOW + "欢迎回来！请输入 /login <密码> 登录");
            }
            // 标记为已通知
            notifiedPlayers.add(playerName);
        }

        // 默认玩家未登录
        loggedInPlayers.remove(playerName);
    }

    // 监听玩家退出事件
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        // 获取退出的玩家
        var player = event.getPlayer();
        String playerName = player.getName();
        // 记录玩家退出信息
        getLogger().info(String.format("Player quit: %s", playerName));
        // 移除登录状态
        loggedInPlayers.remove(playerName);
    }

    // 监听玩家移动事件 - 未登录玩家限制移动，但允许转头和跳跃
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        var player = event.getPlayer();
        if (!loggedInPlayers.contains(player.getName())) {
            // 获取移动前后的位置和姿态
            var from = event.getFrom();
            var to = event.getTo();

            // 检查是否只有姿态变化(转头)
            boolean isOnlyRotation = from.getX() == to.getX() && from.getY() == to.getY() && from.getZ() == to.getZ();

            // 检查是否是小幅度垂直移动(跳跃)
            boolean isJump = Math.abs(to.getY() - from.getY()) < 0.5 && from.getX() == to.getX() && from.getZ() == to.getZ();

            // 如果不是转头或跳跃，则取消移动
            if (!isOnlyRotation && !isJump) {
                event.setCancelled(true);
                // 减少提示次数，只在尝试移动时提示一次
                if (!notifiedPlayers.contains(player.getName() + "_move")) {
                    player.sendMessage(ChatColor.RED + "请先登录才能移动！");
                    notifiedPlayers.add(player.getName() + "_move");
                }
            }
        }
    }

    // 监听方块破坏事件 - 未登录玩家限制破坏方块
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        var player = event.getPlayer();
        if (!loggedInPlayers.contains(player.getName())) {
            event.setCancelled(true);
            // 减少提示次数，只在尝试破坏方块时提示一次
            if (!notifiedPlayers.contains(player.getName() + "_break")) {
                player.sendMessage(ChatColor.RED + "请先登录才能破坏方块！");
                notifiedPlayers.add(player.getName() + "_break");
            }
        }
    }

    // 监听方块放置事件 - 未登录玩家限制放置方块
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        var player = event.getPlayer();
        if (!loggedInPlayers.contains(player.getName())) {
            event.setCancelled(true);
            // 减少提示次数，只在尝试放置方块时提示一次
            if (!notifiedPlayers.contains(player.getName() + "_place")) {
                player.sendMessage(ChatColor.RED + "请先登录才能放置方块！");
                notifiedPlayers.add(player.getName() + "_place");
            }
        }
    }

    // 监听物品栏打开事件 - 未登录玩家限制打开物品栏
    @EventHandler
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (event.getPlayer() instanceof org.bukkit.entity.Player player) {
            if (!loggedInPlayers.contains(player.getName())) {
                event.setCancelled(true);
                player.sendMessage(ChatColor.RED + "请先登录才能打开物品栏！");
            }
        }
    }

    // 监听PvP事件 - 未登录玩家限制PvP (虽然服务器禁止PvP，但仍做限制)
    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof org.bukkit.entity.Player player) {
            if (!loggedInPlayers.contains(player.getName())) {
                event.setCancelled(true);
                player.sendMessage(ChatColor.RED + "请先登录才能进行交互！");
            }
        }
    }

    // 监听红石事件 - 未登录玩家限制使用红石
    @EventHandler
    public void onBlockRedstone(BlockRedstoneEvent event) {
        // 获取触发红石事件的玩家
        // 注意：直接获取触发玩家比较复杂，这里采用一种简化的方法
        // 检查区块内最近的未登录玩家
        for (org.bukkit.entity.Player player : event.getBlock().getWorld().getPlayers()) {
            if (player.getLocation().distance(event.getBlock().getLocation()) < 5) {
                if (!loggedInPlayers.contains(player.getName())) {
                    event.setNewCurrent(0);
                    // 减少提示次数，只提示一次
                    if (!notifiedPlayers.contains(player.getName() + "_redstone")) {
                        player.sendMessage(ChatColor.RED + "请先登录才能使用红石！");
                        notifiedPlayers.add(player.getName() + "_redstone");
                    }
                    break;
                }
            }
        }
    }

    // 命令处理
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof org.bukkit.entity.Player player)) {
            sender.sendMessage("只有玩家可以执行此命令！");
            return true;
        }

        String playerName = player.getName();

        // 注册命令
        if (cmd.getName().equalsIgnoreCase("register")) {
            if (args.length < 1) {
                player.sendMessage(ChatColor.RED + "用法: /register <密码>");
                return true;
            }

            String password = args[0];
            // 检查用户是否已注册
            if (userDataManager.isRegistered(playerName)) {
                player.sendMessage(ChatColor.RED + "该账号已注册，请直接登录！");
                return true;
            }

            // 注册新用户
            if (userDataManager.registerUser(playerName, password)) {
                getLogger().info(String.format("Player %s registered successfully", playerName));
                player.sendMessage(ChatColor.GREEN + "注册成功！请输入 /login <密码> 登录");
            } else {
                player.sendMessage(ChatColor.RED + "注册失败，请稍后再试！");
            }
            return true;
        }

        // 登录命令
        if (cmd.getName().equalsIgnoreCase("login")) {
            if (args.length < 1) {
                player.sendMessage(ChatColor.RED + "用法: /login <密码>");
                return true;
            }

            String password = args[0];
            // 验证密码
            if (userDataManager.verifyPassword(playerName, password)) {
                loggedInPlayers.add(playerName);
                getLogger().info(String.format("Player %s logged in successfully", playerName));

                // 发送欢迎消息
                player.sendMessage(ChatColor.GREEN + "欢迎回来 " + playerName + "！您已成功登录 LGY 服务器");
                player.sendMessage(ChatColor.GREEN + "⭐ LGY 服务器规则 ⭐");
                player.sendMessage(ChatColor.GREEN + "1. 禁止 PvP 与恶意破坏行为");
                player.sendMessage(ChatColor.GREEN + "2. 禁止外挂、作弊与利用漏洞");
                player.sendMessage(ChatColor.GREEN + "3. 禁止恶意刷屏与广告宣传");
                player.sendMessage(ChatColor.GREEN + "4. 禁止偷窃他人财物");
                player.sendMessage(ChatColor.GREEN + "💬 社区交流 💬");
                player.sendMessage(ChatColor.GREEN + "欢迎加入官方 QQ 群：745712192");
                player.sendMessage(ChatColor.YELLOW + "💡 提示：未登录时可以转头和跳跃，但不能移动或操作方块及使用红石");
            } else {
                player.sendMessage(ChatColor.RED + "密码错误，请重试！");
            }
            return true;
        }

        // 登出命令
        if (cmd.getName().equalsIgnoreCase("logout")) {
            if (loggedInPlayers.contains(playerName)) {
                loggedInPlayers.remove(playerName);
                getLogger().info(String.format("Player %s logged out successfully", playerName));
                player.sendMessage(ChatColor.GREEN + "您已成功登出 LGY 服务器");
            } else {
                player.sendMessage(ChatColor.RED + "您尚未登录，无需登出！");
            }
            return true;
        }

        return false;
    }
}