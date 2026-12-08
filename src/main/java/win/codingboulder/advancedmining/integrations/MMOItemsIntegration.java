package win.codingboulder.advancedmining.integrations;

import io.lumine.mythic.lib.api.item.NBTItem;
import io.lumine.mythic.lib.api.player.MMOPlayerData;
import io.lumine.mythic.lib.api.stat.StatMap;
import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.item.mmoitem.VolatileMMOItem;
import net.Indyuce.mmoitems.api.player.PlayerData;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.inventory.EquippedItem;
import net.Indyuce.mmoitems.manager.StatManager;
import net.Indyuce.mmoitems.stat.data.StringListData;
import net.Indyuce.mmoitems.stat.type.BooleanStat;
import net.Indyuce.mmoitems.stat.type.DoubleStat;
import net.Indyuce.mmoitems.stat.type.StringListStat;
import net.Indyuce.mmoitems.stat.type.StringStat;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import win.codingboulder.advancedmining.PlayerStats;

import java.util.function.BiConsumer;

public class MMOItemsIntegration {

    public static StringStat toolTypeStat;
    public static BooleanStat telekinesisStat, silkTouchStat, durabilityStat, canBreakExclusiveStat;
    public static StringListStat canBreakStat;

    public static void initialise() {

        StatManager statManager = MMOItems.plugin.getStats();

        toolTypeStat = new StringStat("ADVANCEDMINING_TOOL_TYPE", Material.STONE_PICKAXE, "Tool Type", new String[]{"Tool Type stat from AdvancedMining", "Sets the type of tool an item is (e.g. pickaxe, shovel)"}, new String[]{"tool"});
        statManager.register(toolTypeStat);

        statManager.register(new DoubleStat("ADVANCEDMINING_MINING_SPEED", Material.DIAMOND_PICKAXE, "Mining Speed", new String[]{"Mining Speed stat from AdvancedMining"}));
        statManager.register(new DoubleStat("ADVANCEDMINING_BREAKING_POWER", Material.NETHERITE_PICKAXE, "Breaking Power", new String[]{"Breaking Power stat from AdvancedMining"}));
        statManager.register(new DoubleStat("ADVANCEDMINING_MINING_FORTUNE", Material.LAPIS_LAZULI, "Mining Fortune", new String[]{"Mining Fortune stat from AdvancedMining"}));
        statManager.register(new DoubleStat("ADVANCEDMINING_MINING_SPREAD", Material.GOLDEN_PICKAXE, "Mining Spread", new String[]{"Mining Spread stat from AdvancedMining"}));
        statManager.register(new DoubleStat("ADVANCEDMINING_FORTUNE_LEVEL", Material.ENCHANTING_TABLE, "Fortune Level", new String[]{"Fortune Level stat from AdvancedMining"}));

        statManager.register(new DoubleStat("ADVANCEDMINING_MIN_XP_DROP_BONUS", Material.EXPERIENCE_BOTTLE, "Min XP Drop Bonus", new String[]{"Min XP Drop Bonus stat from AdvancedMining"}));
        statManager.register(new DoubleStat("ADVANCEDMINING_MAX_XP_DROP_BONUS", Material.EXPERIENCE_BOTTLE, "Max XP Drop Bonus", new String[]{"Max XP Drop Bonus stat from AdvancedMining"}));

        statManager.register(new DoubleStat("ADVANCEDMINING_DROP_MIN_AMOUNT_BONUS", Material.DIAMOND, "Min Drop Amount Bonus", new String[]{"Min Drop Amount Bonus stat from AdvancedMining"}));
        statManager.register(new DoubleStat("ADVANCEDMINING_DROP_MAX_AMOUNT_BONUS", Material.DIAMOND, "Max Drop Amount Bonus", new String[]{"Max Drop Amount Bonus stat from AdvancedMining"}));
        statManager.register(new DoubleStat("ADVANCEDMINING_DROP_CHANCE_BONUS", Material.LAPIS_BLOCK, "Drop Chance Bonus", new String[]{"Drop Chance Bonus stat from AdvancedMining"}));
        statManager.register(new DoubleStat("ADVANCEDMINING_DROP_ROLLS_BONUS", Material.NETHER_STAR, "Drop Rolls Bonus", new String[]{"Drop Rolls Bonus stat from AdvancedMining"}));

        telekinesisStat = new BooleanStat("ADVANCEDMINING_HAS_TELEKINESIS", Material.REDSTONE, "Has Telekinesis", new String[]{"Has Telekinesis Stat from AdvancedMining", "If the player has it, block drops go directly to their inventory"}, new String[]{"all"});
        silkTouchStat = new BooleanStat("ADVANCEDMINING_HAS_SILK_TOUCH", Material.GOLD_BLOCK, "Has Silk Touch", new String[]{"Has Silk Touch Stat from AdvancedMining", "If the player has it, block drops that require silk touch are rolled"}, new String[]{"all"});
        durabilityStat = new BooleanStat("ADVANCEDMINING_USES_DURABILITY", Material.ANVIL, "Uses Durability", new String[]{"Uses Durability Stat from AdvancedMining", "If the tool has it, breaking blocks uses its durability"}, new String[]{"tool"});

        canBreakExclusiveStat = new BooleanStat("ADVANCEDMINING_TOOL_CAN_BREAK_EXCLUSIVE", Material.REDSTONE_TORCH, "Tool Can Break Exclusive", new String[]{"Tool Can Break Exclusive Stat from AdvancedMining", "If the tool has it, it can break only the blocks in the CanBreak list"}, new String[]{"tool"});
        canBreakStat = new StringListStat("ADVANCEDMINING_CAN_BREAK", Material.MAP, "Can Break", new String[]{"Can Break stat from AdvancedMining", "Allows the player to break Custom Blocks that require CanBreak", "If a tool has CanBreakExclusive, it will only be able to mine the blocks in this list"}, new String[]{"all"});

        statManager.register(telekinesisStat);
        statManager.register(silkTouchStat);
        statManager.register(durabilityStat);
        statManager.register(canBreakExclusiveStat);
        statManager.register(canBreakStat);

        PlayerStats.statModifiers().putLast("mmoitems_stat_modifier", statModifier);

    }

    public static BiConsumer<Player, PlayerStats> statModifier = (player, playerStats) -> {

        StatMap statMap = MMOPlayerData.get(player.getUniqueId()).getStatMap();

        playerStats.setMiningSpeed(playerStats.miningSpeed() + (float) statMap.getStat("ADVANCEDMINING_MINING_SPEED"));
        playerStats.setBreakingPower(playerStats.breakingPower() + (int) statMap.getStat("ADVANCEDMINING_BREAKING_POWER"));
        playerStats.setMiningFortune(playerStats.miningFortune() + (float) statMap.getStat("ADVANCEDMINING_MINING_FORTUNE"));
        playerStats.setMiningSpread(playerStats.miningSpread() + (float) statMap.getStat("ADVANCEDMINING_MINING_SPREAD"));
        playerStats.setFortuneLevel(playerStats.fortuneLevel() + (int) statMap.getStat("ADVANCEDMINING_FORTUNE_LEVEL"));

        playerStats.setMinXpDropBonus(playerStats.minXpDropBonus() + (int) statMap.getStat("ADVANCEDMINING_MIN_XP_DROP_BONUS"));
        playerStats.setMaxXpDropBonus(playerStats.maxXpDropBonus() + (int) statMap.getStat("ADVANCEDMINING_MAX_XP_DROP_BONUS"));

        playerStats.setDropMinAmountBonus(playerStats.dropMinAmountBonus() + (int) statMap.getStat("ADVANCEDMINING_DROP_MIN_AMOUNT_BONUS"));
        playerStats.setDropMaxAmountBonus(playerStats.dropMaxAmountBonus() + (int) statMap.getStat("ADVANCEDMINING_DROP_MAX_AMOUNT_BONUS"));
        playerStats.setDropChanceBonus(playerStats.dropChanceBonus() + (float) statMap.getStat("ADVANCEDMINING_DROP_CHANCE_BONUS"));
        playerStats.setDropRollsBonus(playerStats.dropRollsBonus() + (int) statMap.getStat("ADVANCEDMINING_DROP_ROLLS_BONUS"));

        PlayerData playerData = PlayerData.get(player);
        RPGPlayer rpgPlayer = playerData.getRPG();

        for (EquippedItem item : playerData.getInventory().getEquipped()) {

            NBTItem nbtItem = item.getItem();

            if (!item.isPlacementLegal() || !rpgPlayer.canUse(nbtItem, false)) continue;

            if (nbtItem.hasTag(telekinesisStat.getNBTPath())) playerStats.setHasTelekinesis(nbtItem.getBoolean(telekinesisStat.getNBTPath()) || playerStats.hasTelekinesis());
            if (nbtItem.hasTag(silkTouchStat.getNBTPath())) playerStats.setHasSilkTouch(nbtItem.getBoolean(silkTouchStat.getNBTPath()) || playerStats.hasSilkTouch());

            VolatileMMOItem mmoItem = new VolatileMMOItem(nbtItem);
            if (mmoItem.hasData(canBreakStat) && mmoItem.getData(canBreakStat) instanceof StringListData listData) playerStats.canBreak().addAll(listData.getList());

        }

        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (mainHand.isEmpty()) return;

        NBTItem nbtItem = NBTItem.get(mainHand);
        if (!rpgPlayer.canUse(nbtItem, false)) return;

        if (nbtItem.hasTag(toolTypeStat.getNBTPath())) playerStats.setToolType(nbtItem.getString(toolTypeStat.getNBTPath()));
        if (nbtItem.hasTag(durabilityStat.getNBTPath())) playerStats.setToolUsesDurability(nbtItem.getBoolean(durabilityStat.getNBTPath()));
        if (nbtItem.hasTag(canBreakExclusiveStat.getNBTPath())) playerStats.setToolCanBreakExclusive(nbtItem.getBoolean(canBreakExclusiveStat.getNBTPath()));

    };

}
