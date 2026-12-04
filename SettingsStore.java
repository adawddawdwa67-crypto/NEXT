package nextech.gui;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public final class SettingsStore {

    private static final Logger LOG = LoggerFactory.getLogger("nextechgui");
    private static final String FILE_NAME = "nextechgui.properties";

    private SettingsStore() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    public static TriggerSettings load() {
        Path f = file();
        if (!Files.isRegularFile(f)) {
            return TriggerSettings.defaults();
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
        } catch (IOException | IllegalArgumentException e) {
            LOG.warn("Could not read {}, using defaults", f, e);
            return TriggerSettings.defaults();
        }
        return TriggerSettings.fromProperties(p);
    }

    public static void save(TriggerSettings settings) {
        Path f = file();
        Path tmp = f.resolveSibling(FILE_NAME + ".tmp");
        try (OutputStream out = Files.newOutputStream(tmp)) {
            settings.toProperties().store(out, "NexTech GUI settings");
        } catch (IOException e) {
            LOG.warn("Could not write {}", tmp, e);
            return;
        }
        try {
            Files.move(tmp, f, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            LOG.warn("Could not replace {}", f, e);
        }
    }
}
