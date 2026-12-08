package win.codingboulder.advancedmining.mechanics;

import net.kyori.adventure.sound.Sound;
import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageAbortEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import win.codingboulder.advancedmining.AdvancedMining;
import win.codingboulder.advancedmining.BlockDataStorage;
import win.codingboulder.advancedmining.CustomBlock;
import win.codingboulder.advancedmining.PlayerStats;
import win.codingboulder.advancedmining.api.CustomBlockBreakStartEvent;
import win.codingboulder.advancedmining.integrations.IntegrationManager;

import java.util.HashMap;
import java.util.LinkedHashMap;

public class MiningEvents implements Listener {

    public static HashMap<Player, LinkedHashMap<Block, MiningRunnable>> miningRunnables = new HashMap<>();

    @EventHandler
    public void onBlockBreakStart(@NotNull BlockDamageEvent event) {

        Player player = event.getPlayer();
        Block block = event.getBlock();

        if (!(player.getGameMode().equals(GameMode.SURVIVAL) || player.getGameMode().equals(GameMode.ADVENTURE))) return; // Return if the player is not in survival or adventure to not break stuff

        // Check if there is a default mapping for this material
        // If there is no default mapping or if a block is placed there normally set it normally
        CustomBlock customBlock = DefaultBlocks.getDefaultMapping(block.getType());
        if (customBlock == null) customBlock = CustomBlock.getCustomBlock(block);
        if (customBlock == null) return; // If the block isn't a custom block return

        event.setCancelled(true); // prevent breaking of the block if something were to go wrong with mining prevention

        if (customBlock.strength() == -1) return; // Return if the block is unbreakable

        // Set the Block Break Speed attribute to 0 to remove the client-side block breaking mechanics
        AttributeInstance attrib =  player.getAttribute(Attribute.BLOCK_BREAK_SPEED);
        assert attrib != null;
        attrib.setBaseValue(0d);
        attrib.getModifiers().forEach(attrib::removeModifier);

        // Check WorldGuard for break permission
        if (!IntegrationManager.playerCanBreakBlock(player, block)) {
            player.sendRichMessage("<red>You don't have permission to mine this block!");
            return;
        }

        // Get and calculate PlayerStats
        PlayerStats playerStats = new PlayerStats(player);
        playerStats.calculateStats();

        // Create the event and return if it was canceled
        CustomBlockBreakStartEvent breakStartEvent = new CustomBlockBreakStartEvent(player, block, customBlock, playerStats);
        if (!breakStartEvent.callEvent()) return;

        // If the event changed the CustomBlock to null, return
        customBlock = breakStartEvent.getCustomBlock();
        if (customBlock == null) return;

        // If the event changed PlayerStats to null, set them to a new empty instance
        playerStats = breakStartEvent.playerStats();
        if (playerStats == null) playerStats = new PlayerStats(player);

        //checks for tool and hardness
        if (customBlock.bestTool() != null && !customBlock.bestTool().isEmpty() && !customBlock.bestTool().equals(playerStats.toolType())) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (customBlock.hardness() > playerStats.breakingPower()) {
            if (!item.isEmpty()) player.sendRichMessage("<red>You need at least Breaking Power " + customBlock.hardness() + " to mine this!");
            return;
        }

        // Check CanBreak to see if the player/tool can mine the block
        if (playerStats.toolCanBreakExclusive() && !playerStats.toolCanBreak().contains(customBlock.id())) {
            player.sendRichMessage("<red>You can't mine this block with this tool!");
            return;
        }
        if (customBlock.requiresCanBreak() && !playerStats.canBreak().contains(customBlock.id())) {
            player.sendRichMessage("<red>You can't mine this block with this tool!");
            return;
        }

        if (miningRunnables.containsKey(player)) { // If the player was mining something

            LinkedHashMap<Block, MiningRunnable> playerRunnables = miningRunnables.get(player); // Get the blocks the player is mining

            if (playerRunnables.containsKey(block)) { //If the block was paused, unpause it

                MiningRunnable runnable = playerRunnables.get(block);
                if (!runnable.tool().equals(item)) { // If the tool changed

                    if (AdvancedMining.Config.allowToolSwapping) { // If tool swapping is enabled, get new stats and unpause the runnable

                        runnable.setTool(item);
                        if (AdvancedMining.Config.allowStatChangingDuringBlockBreak) runnable.setPlayerStats(playerStats);
                        runnable.unpauseMining();

                    } else { // If the tool changed, crate a new runnable

                        runnable.stopMining();

                        MiningRunnable newRunnable = new MiningRunnable(block, customBlock, player, playerStats);
                        newRunnable.scheduleRunnable(item, true);
                        playerRunnables.putLast(block, newRunnable);

                        // If the amount of broken blocks is above the limit, remove the oldest one
                        if (playerRunnables.size() > AdvancedMining.Config.simultaneousBrokenBlocksLimit) {
                            MiningRunnable miningRunnable = playerRunnables.firstEntry().getValue();
                            miningRunnable.stopMining();
                            playerRunnables.remove(playerRunnables.firstEntry().getKey());
                        }

                    }

                } else runnable.unpauseMining(); // If the tool didn't change, unpause the runnable

            } else { //Else create a new runnable

                MiningRunnable runnable = new MiningRunnable(block, customBlock, player, playerStats);
                runnable.scheduleRunnable(item, true);
                playerRunnables.putLast(block, runnable);

                //If the amount of broken blocks is above the limit, remove the oldest one
                if (playerRunnables.size() > AdvancedMining.Config.simultaneousBrokenBlocksLimit) {
                    MiningRunnable miningRunnable = playerRunnables.firstEntry().getValue();
                    miningRunnable.stopMining();
                    playerRunnables.remove(playerRunnables.firstEntry().getKey());
                }

            }

        } else { // If the player wasn't mining anything, create a new list and a new runnable

            miningRunnables.put(player, new LinkedHashMap<>());

            MiningRunnable runnable = new MiningRunnable(block, customBlock, player, playerStats);
            runnable.scheduleRunnable(item, true);
            miningRunnables.get(player).putLast(block, runnable);

        }

    }

    @EventHandler
    public void onBlockBreakAbort(@NotNull BlockDamageAbortEvent event) {

        Player player = event.getPlayer();
        Block block = event.getBlock();

        if (AdvancedMining.Config.breakVanillaBlocks) {
            AttributeInstance attrib = player.getAttribute(Attribute.BLOCK_BREAK_SPEED);
            assert attrib != null;
            attrib.setBaseValue(1d);
        }

        LinkedHashMap<Block, MiningRunnable> playerRunnables = miningRunnables.get(player);
        if (playerRunnables == null) return;
        MiningRunnable runnable = playerRunnables.get(block);
        if (runnable == null) return;

        if (AdvancedMining.Config.allowBreakingMultipleBlocks) {
            runnable.pauseMining();
        } else {
            runnable.stopMining();
            playerRunnables.remove(block);
        }

    }

    @EventHandler
    public void onBlockPlace(@NotNull BlockPlaceEvent event) {

        if (!IntegrationManager.playerCanPlaceBlock(event.getPlayer(), event.getBlock())) return; // Check WorldGuard for place permission

        ItemStack itemStack = event.getItemInHand();
        Block block = event.getBlock();
        String placedBlock = itemStack.getPersistentDataContainer().get(AdvancedMining.PLACED_BLOCK_KEY, PersistentDataType.STRING);
        if (placedBlock == null) return;
        CustomBlock.setCustomBlock(block, placedBlock);

        CustomBlock customBlock = CustomBlock.loadedBlocks().get(placedBlock);
        if (customBlock == null) return;

        if (customBlock.placeSound() != null) block.getWorld().playSound(Sound.sound(customBlock.placeSound(), Sound.Source.BLOCK, 16, 1), block.getX(), block.getY(), block.getZ());

        IntegrationManager.onBlockPlace(event.getPlayer(), block, customBlock);

    }

    @EventHandler
    public void onBlockBreak(@NonNull BlockBreakEvent event) {

        Player player = event.getPlayer();
        Block block = event.getBlock();

        if (!player.getGameMode().equals(GameMode.CREATIVE)) return;

        CustomBlock customBlock = CustomBlock.getCustomBlock(block);
        if (customBlock == null) return;

        ItemDisplay display = CustomBlock.getDisplayEntity(block);
        if (display != null) display.remove();
        BlockDataStorage.editDataContainer(block, pdc -> pdc.remove(CustomBlock.blockIdKey));

    }

    @EventHandler
    public void onPlayerLeave(@NotNull PlayerQuitEvent event) {

        Player player = event.getPlayer();

        if (miningRunnables.containsKey(player)) miningRunnables.get(player).forEach((block, miningRunnable) -> miningRunnable.stopMining());
        miningRunnables.remove(player);

    }

}
