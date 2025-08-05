package com.example.lgylogin.paper;

import org.bukkit.plugin.java.JavaPlugin;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserDataManager {
    private final Map<String, String> userCredentials = new HashMap<>();
    private final JavaPlugin plugin;
    private final File dataFile;
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    public UserDataManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "userdata.dat");
        // 确保数据文件夹存在
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        // 加载已保存的数据
        loadUserData();
    }

    // 检查用户是否已注册
    public boolean isRegistered(String username) {
        return userCredentials.containsKey(username.toLowerCase());
    }

    // 注册新用户
    public boolean registerUser(String username, String password) {
        if (isRegistered(username)) {
            return false;
        }

        try {
            // 生成盐值
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[16];
            random.nextBytes(salt);

            // 加密密码
            String hashedPassword = hashPassword(password, salt);
            String saltString = Base64.getEncoder().encodeToString(salt);

            // 存储用户名、加密后的密码和盐值
            userCredentials.put(username.toLowerCase(), hashedPassword + ":" + saltString);

            // 保存数据
            saveUserData();
            return true;
        } catch (Exception e) {
            plugin.getLogger().severe("注册用户失败: " + e.getMessage());
            return false;
        }
    }

    // 验证用户密码
    public boolean verifyPassword(String username, String password) {
        if (!isRegistered(username)) {
            return false;
        }

        try {
            String storedData = userCredentials.get(username.toLowerCase());
            String[] parts = storedData.split(":");
            String hashedPassword = parts[0];
            byte[] salt = Base64.getDecoder().decode(parts[1]);

            String testHash = hashPassword(password, salt);
            return hashedPassword.equals(testHash);
        } catch (Exception e) {
            plugin.getLogger().severe("验证密码失败: " + e.getMessage());
            return false;
        }
    }

    // 加密密码
    private String hashPassword(String password, byte[] salt) throws NoSuchAlgorithmException, java.security.spec.InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
        byte[] hash = factory.generateSecret(spec).getEncoded();
        return Base64.getEncoder().encodeToString(hash);
    }

    // 加载用户数据
    private void loadUserData() {
        if (!dataFile.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":", 2);
                if (parts.length == 2) {
                    userCredentials.put(parts[0], parts[1]);
                }
            }
        } catch (IOException e) {
            plugin.getLogger().severe("加载用户数据失败: " + e.getMessage());
        }
    }

    // 保存用户数据
    private void saveUserData() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFile))) {
            for (Map.Entry<String, String> entry : userCredentials.entrySet()) {
                writer.write(entry.getKey() + ":" + entry.getValue());
                writer.newLine();
            }
        } catch (IOException e) {
            plugin.getLogger().severe("保存用户数据失败: " + e.getMessage());
        }
    }
}