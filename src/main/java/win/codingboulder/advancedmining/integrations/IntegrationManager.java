package win.codingboulder.advancedmining.integrations;

import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import win.codingboulder.advancedmining.AdvancedMining;

import java.util.logging.Logger;

import static win.codingboulder.advancedmining.AdvancedMining.Config;

public class IntegrationManager {

    private static boolean isInitialised;

    private static boolean placeholderAPIenabled;
    private static boolean MMOItemsEnabled;
    private static boolean itemsAdderEnabled;
    private static boolean executableEventsEnabled;
    private static boolean worldGuardEnabled;

    public static void checkIntegrations() {

        PluginManager pluginManager = Bukkit.getPluginManager();
        Logger logger = AdvancedMining.getInstance().getLogger();

        if (Config.enablePlaceholderAPIIntegration) {
            if (pluginManager.isPluginEnabled("PlaceholderAPI")) {
                placeholderAPIenabled = true;
                logger.info("PlaceholderAPI integration enabled");
            } else {
                logger.warning("PlaceholderAPI integration is enabled but PlaceholderAPI is missing / not loaded! Something might break!");
            }
        }

        if (Config.enableExecutableItemsIntegration) {
            if (pluginManager.isPluginEnabled("ExecutableItems")) {
                executableEventsEnabled = true;
                logger.info("ExecutableItems integration enabled");
            } else {
                logger.warning("ExecutableItems integration is enabled but ExecutableItems is missing / not loaded! Something might break!");
            }
        }

        if (Config.enableItemsAdderIntegration) {
            if (pluginManager.isPluginEnabled("ItemsAdder")) {
                itemsAdderEnabled = true;
                logger.info("ItemsAdder integration enabled");
            } else {
                logger.warning("ItemsAdder integration is enabled but ItemsAdder is missing / not loaded! Something might break!");
            }
        }

        if (Config.enableMMOItemsIntegration) {
            if (pluginManager.isPluginEnabled("MMOItems")) {
                MMOItemsEnabled = true;
                logger.info("MMOItems integration enabled");
            } else {
                logger.warning("MMOItems integration is enabled but MMOItems is missing / not loaded! Something might break!");
            }
        }

        if (Config.enableWorldGuardIntegration) {
            if (pluginManager.isPluginEnabled("WorldGuard")) {
                worldGuardEnabled = true;
                logger.info("WorldGuard integration enabled");
            } else {
                logger.warning("WorldGuard integration is enabled but WorldGuard is missing / not loaded! Something might break!");
            }
        }

    }

    public static void initialiseIntegrations() {

        if (isInitialised) return;

        if (placeholderAPIenabled) new PlaceholderAPIIntegration().register();

        isInitialised = true;

    }

    public static boolean playerCanBreakBlock(Player player, Block block) {

        if (worldGuardEnabled) return WorldGuardIntegration.canBreakBlock(player, block);
        else return true;

    }

    public static boolean playerCanPlaceBlock(Player player, Block block) {

        if (worldGuardEnabled) return WorldGuardIntegration.canPlaceBlock(player, block);
        else return true;

    }

    public static boolean isInitialised() {
        return isInitialised;
    }

    public static boolean placeholderAPIenabled() {
        return placeholderAPIenabled;
    }

    public static void setPlaceholderAPIenabled(boolean placeholderAPIenabled) {
        if (isInitialised) throw new IllegalStateException("Cannot change integration enable status after they have been initialised!");
        IntegrationManager.placeholderAPIenabled = placeholderAPIenabled;
    }

    public static boolean MMOItemsEnabled() {
        return MMOItemsEnabled;
    }

    public static void setMMOItemsEnabled(boolean MMOItemsEnabled) {
        if (isInitialised) throw new IllegalStateException("Cannot change integration enable status after they have been initialised!");
        IntegrationManager.MMOItemsEnabled = MMOItemsEnabled;
    }

    public static boolean itemsAdderEnabled() {
        return itemsAdderEnabled;
    }

    public static void setItemsAdderEnabled(boolean itemsAdderEnabled) {
        if (isInitialised) throw new IllegalStateException("Cannot change integration enable status after they have been initialised!");
        IntegrationManager.itemsAdderEnabled = itemsAdderEnabled;
    }

    public static boolean executableEventsEnabled() {
        return executableEventsEnabled;
    }

    public static void setExecutableEventsEnabled(boolean executableEventsEnabled) {
        if (isInitialised) throw new IllegalStateException("Cannot change integration enable status after they have been initialised!");
        IntegrationManager.executableEventsEnabled = executableEventsEnabled;
    }

    public static boolean worldGuardEnabled() {
        return worldGuardEnabled;
    }

    public static void setWorldGuardEnabled(boolean worldGuardEnabled) {
        if (isInitialised) throw new IllegalStateException("Cannot change integration enable status after they have been initialised!");
        IntegrationManager.worldGuardEnabled = worldGuardEnabled;
    }

}
