package win.codingboulder.advancedmining.integrations;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import win.codingboulder.advancedmining.PlayerStats;

public class PlaceholderAPIIntegration extends PlaceholderExpansion {

    @Override
    public @NotNull String getIdentifier() {
        return "advancedmining";
    }

    @Override
    public @NotNull String getAuthor() {
        return "CodingBoulder";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String params) {

        if (player == null) return null;

        String identifier = params.toLowerCase();

        switch (identifier) {

            case "tool_mining_speed" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).miningSpeed());

            } case "tool_mining_fortune" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).miningFortune());

            } case "tool_mining_spread" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).miningSpread());

            } case "tool_breaking_power" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).breakingPower());

            } case "tool_min_xp_drop_bonus" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).minXpDropBonus());

            } case "tool_max_xp_drop_bonus" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).maxXpDropBonus());

            } case "tool_fortune_level" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).fortuneLevel());

            } case "tool_has_telekinesis" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).hasTelekinesis());

            } case "tool_has_silk_touch" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).hasSilkTouch());

            } case "tool_drop_max_amount_bonus" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).dropMaxAmountBonus());

            } case "tool_drop_min_amount_bonus" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).dropMinAmountBonus());

            } case "tool_drop_chance_bonus" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).dropChanceBonus());

            } case "tool_drop_rolls_bonus" -> {

                return String.valueOf(new PlayerStats(null).addStatsFromItem(player.getInventory().getItemInMainHand()).dropRollsBonus());

            } case "player_mining_speed" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().miningSpeed());

            } case "player_mining_fortune" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().miningFortune());

            } case "player_mining_spread" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().miningSpread());

            } case "player_breaking_power" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().breakingPower());

            } case "player_min_xp_drop_bonus" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().minXpDropBonus());

            } case "player_max_xp_drop_bonus" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().maxXpDropBonus());

            } case "player_fortune_level" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().fortuneLevel());

            } case "player_has_telekinesis" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().hasTelekinesis());

            } case "player_has_silk_touch" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().hasSilkTouch());

            } case "player_drop_max_amount_bonus" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().dropMaxAmountBonus());

            } case "player_drop_min_amount_bonus" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().dropMinAmountBonus());

            } case "player_drop_chance_bonus" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().dropChanceBonus());

            } case "player_drop_rolls_bonus" -> {

                return String.valueOf(new PlayerStats(player).calculateStats().dropRollsBonus());

            }

            default -> {
                return null;
            }

        }

    }

}
