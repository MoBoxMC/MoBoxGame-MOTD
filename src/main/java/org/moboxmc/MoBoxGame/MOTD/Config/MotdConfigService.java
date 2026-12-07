package org.moboxmc.MoBoxGame.MOTD.Config;

import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigException;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigService;
import org.moboxmc.MoBoxGame.Lib.Config.YamlConfig;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * MOTD 插件自己的配置服务。
 *
 * 使用插件类加载器释放内置模板，确保 config.yml 与 messages.yml 来自本插件 JAR；
 * YAML 解析能力仍使用共享 Lib 提供的公共 Config 接口。
 */
public final class MotdConfigService implements ConfigService {
    private static final String CONFIG_RESOURCE = "moboxgame/motd/config.yml";
    private static final String MESSAGES_RESOURCE = "moboxgame/motd/messages.yml";

    private final Path dataDirectory;
    private YamlConfig config;
    private YamlConfig messages;
    private Path messagesPath;

    public MotdConfigService(Path dataDirectory) {
        if (dataDirectory == null) {
            throw new ConfigException("数据目录不能为空");
        }
        this.dataDirectory = dataDirectory.toAbsolutePath().normalize();
        Path configPath = this.dataDirectory.resolve("config.yml");
        copyIfMissing(configPath,CONFIG_RESOURCE);
        this.config = new YamlConfig(configPath);
        loadMessages();
    }

    private void loadMessages() {
        String messagesFile = config.getString("messages.file","messages.yml");
        this.messagesPath = resolve(messagesFile);
        copyIfMissing(messagesPath,MESSAGES_RESOURCE);
        this.messages = new YamlConfig(messagesPath);
    }

    private Path resolve(String fileName) {
        String safeName = fileName == null || fileName.trim().isEmpty() ? "messages.yml" : fileName.trim();
        Path result = dataDirectory.resolve(safeName).normalize();
        if (!result.startsWith(dataDirectory)) {
            throw new ConfigException("消息文件必须位于插件数据目录内：" + safeName);
        }
        return result;
    }

    private void copyIfMissing(Path target, String resourcePath) {
        if (Files.exists(target)) {
            return;
        }
        Path parent = target.toAbsolutePath().normalize().getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new ConfigException("创建配置目录失败：" + parent,e);
            }
        }
        InputStream input = null;
        try {
            input = MotdConfigService.class.getClassLoader().getResourceAsStream(resourcePath);
            if (input == null) {
                throw new ConfigException("找不到内置模板：" + resourcePath);
            }
            Files.copy(input,target,StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ConfigException("释放配置模板失败：" + target,e);
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException ignored) {
                    //关闭失败不覆盖原始异常
                }
            }
        }
    }

    @Override
    public Path getDataDirectory() {
        return dataDirectory;
    }

    @Override
    public Config getConfig() {
        return config;
    }

    @Override
    public Config getMessages() {
        return messages;
    }

    @Override
    public void reload() {
        config.reload();
        String messagesFile = config.getString("messages.file","messages.yml");
        Path nextMessages = resolve(messagesFile);
        if (!nextMessages.equals(messagesPath)) {
            copyIfMissing(nextMessages,MESSAGES_RESOURCE);
            messagesPath = nextMessages;
            messages = new YamlConfig(nextMessages);
        } else {
            messages.reload();
        }
    }
}