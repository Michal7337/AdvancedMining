package win.codingboulder.advancedmining.integrations;

import com.sk89q.worldedit.util.Location;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

public class WorldGuardIntegration {

    public static boolean canBreakBlock(Player player, @NonNull Block block) {

        LocalPlayer localPlayer = WorldGuardPlugin.inst().wrapPlayer(player);
        boolean canBypass = WorldGuard.getInstance().getPlatform().getSessionManager().hasBypass(localPlayer, localPlayer.getWorld());

        Location loc = new Location(localPlayer.getExtent(), block.getX(), block.getY(), block.getZ());
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();

        boolean canBreak = query.testState(loc, localPlayer, Flags.BLOCK_BREAK);
        boolean canBuild = query.testState(loc, localPlayer, Flags.BUILD);

        return canBypass || canBreak || canBuild;

    }

    public static boolean canPlaceBlock(Player player, @NonNull Block block) {

        LocalPlayer localPlayer = WorldGuardPlugin.inst().wrapPlayer(player);
        boolean canBypass = WorldGuard.getInstance().getPlatform().getSessionManager().hasBypass(localPlayer, localPlayer.getWorld());

        Location loc = new Location(localPlayer.getExtent(), block.getX(), block.getY(), block.getZ());
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();

        boolean canPlace = query.testState(loc, localPlayer, Flags.BLOCK_PLACE);
        boolean canBuild = query.testState(loc, localPlayer, Flags.BUILD);

        return canBypass || canPlace || canBuild;

    }

}
