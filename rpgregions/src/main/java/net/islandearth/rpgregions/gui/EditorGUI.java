package net.islandearth.rpgregions.gui;

import com.github.stefvanschie.inventoryframework.Gui;
import com.github.stefvanschie.inventoryframework.GuiItem;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import net.islandearth.rpgregions.utils.ItemStackBuilder;
import net.islandearth.rpgregions.utils.XMaterial;
import net.wesjd.anvilgui.AnvilGUI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.Arrays;

public class EditorGUI extends RPGRegionsGUI {

    private final Gui gui;
    private static final ItemStack SET_COOLDOWN_ITEM = new ItemStackBuilder(XMaterial.NETHER_STAR.parseMaterial(true))
            .withName(ChatColor.GREEN + "Set teleport cooldown")
            .withLore(Arrays.asList(ChatColor.WHITE + "Set the cooldown for teleportation", ChatColor.GRAY + "int, ticks"))
            .build();
    private static final ItemStack SET_NAME_ITEM = new ItemStackBuilder(XMaterial.NAME_TAG.parseMaterial(true))
            .withName(ChatColor.GREEN + "Set name")
            .withLore(Arrays.asList(ChatColor.WHITE + "Set the display name of the region", ChatColor.GRAY + "string"))
            .build();
    private static final ItemStack SET_LOCATION_ITEM = new ItemStackBuilder(XMaterial.ENDER_PEARL.parseMaterial(true))
            .withName(ChatColor.GREEN + "Set teleport location")
            .withLore(Arrays.asList(ChatColor.WHITE + "Set the teleport location to your current location", ChatColor.GRAY + "location"))
            .build();
    private static final ItemStack EXIT_ITEM = new ItemStackBuilder(XMaterial.BARRIER.parseMaterial(true))
            .withName(ChatColor.RED + "Exit and save")
            .build();

    public EditorGUI(RPGRegions plugin, Player player, ConfiguredRegion region) {
        super(plugin, player);
        this.gui = new Gui(plugin, 1, region.getCustomName());
        gui.setOnGlobalClick(click -> click.setCancelled(true));

        StaticPane pane = new StaticPane(0, 0, 9, 1);
        pane.addItem(new GuiItem(SET_NAME_ITEM, event -> new AnvilGUI.Builder()
                .onComplete((responder, text) -> {
                    region.setCustomName(text);
                    player.sendMessage(ChatColor.GREEN + "Region display name has been set.");
                    Bukkit.getScheduler().runTaskLater(plugin, this::open, 20L);
                    return AnvilGUI.Response.close();
                })
                .preventClose()
                .text(region.getCustomName())
                .item(new ItemStack(Material.NAME_TAG))
                .title("Set display name")  // only works in 1.14+
                .plugin(plugin)
                .open(player)), 0, 0);
        pane.addItem(new GuiItem(SET_LOCATION_ITEM, event -> {
            region.setLocation(player.getLocation());
            player.sendMessage(ChatColor.GREEN + "Region teleport location has been set.");
            this.open();
        }), 1, 0);
        pane.addItem(new GuiItem(SET_COOLDOWN_ITEM, event -> new AnvilGUI.Builder()
                .onComplete((responder, text) -> {
                    try {
                        int cooldown = Integer.parseInt(text);
                        region.setTeleportCooldown(cooldown);
                        player.sendMessage(ChatColor.GREEN + "Region teleport cooldown has been set.");
                        Bukkit.getScheduler().runTaskLater(plugin, this::open, 20L);
                        return AnvilGUI.Response.close();
                    } catch (NumberFormatException e) {
                        return AnvilGUI.Response.text("Please provide a number");
                    }
                })
                .preventClose()
                .text("" + region.getTeleportCooldown())
                .item(new ItemStack(Material.NAME_TAG))
                .title("Set teleport cooldown")  // only works in 1.14+
                .plugin(plugin)
                .open(player)), 2, 0);
        Material toggleTeleportMaterial = region.isTeleportable() ? XMaterial.GREEN_WOOL.parseMaterial(true) : XMaterial.RED_WOOL.parseMaterial(true);
        ItemStack toggleTeleport = new ItemStackBuilder(toggleTeleportMaterial)
                .withName(ChatColor.GREEN + "Toggle teleport")
                .withLore(Arrays.asList(ChatColor.WHITE + "Toggle whether this region can be teleported to", ChatColor.GRAY + "boolean"))
                .build();
        pane.addItem(new GuiItem(toggleTeleport, event -> {
            region.setTeleportable(!region.isTeleportable());
            player.closeInventory();
            new EditorGUI(plugin, player, region).open();
            player.sendMessage(ChatColor.GREEN + "Region teleporting has been toggled");
        }), 3, 0);
        Material toggleDiscoverableMaterial = region.isDiscoverable() ? XMaterial.GREEN_WOOL.parseMaterial(true) : XMaterial.RED_WOOL.parseMaterial(true);
        ItemStack toggleDiscoverable = new ItemStackBuilder(toggleDiscoverableMaterial)
                .withName(ChatColor.GREEN + "Toggle discoverable")
                .withLore(Arrays.asList(ChatColor.WHITE + "Toggle whether this region can be discovered", ChatColor.GRAY + "boolean"))
                .build();
        pane.addItem(new GuiItem(toggleDiscoverable, event -> {
            region.setDiscoverable(!region.isDiscoverable());
            player.closeInventory();
            new EditorGUI(plugin, player, region).open();
            player.sendMessage(ChatColor.GREEN + "Region discovering has been toggled");
        }), 4, 0);
        Material toggleHiddenMaterial = region.isHidden() ? XMaterial.GREEN_WOOL.parseMaterial(true) : XMaterial.RED_WOOL.parseMaterial(true);
        ItemStack toggleHidden = new ItemStackBuilder(toggleHiddenMaterial)
                .withName(ChatColor.GREEN + "Toggle hidden")
                .withLore(Arrays.asList(ChatColor.WHITE + "Toggle whether this region is hidden", ChatColor.GRAY + "boolean"))
                .build();
        pane.addItem(new GuiItem(toggleHidden, event -> {
            region.setHidden(!region.isHidden());
            player.closeInventory();
            new EditorGUI(plugin, player, region).open();
            player.sendMessage(ChatColor.GREEN + "Region visibility has been toggled");
        }), 5, 0);
        pane.addItem(new GuiItem(EXIT_ITEM, event -> {
            player.closeInventory();
            try {
                player.sendMessage(ChatColor.GREEN + "Saving data...");
                long startTime = System.currentTimeMillis();
                region.save(plugin);
                long endTime = System.currentTimeMillis();
                long totalTime = endTime - startTime;
                player.sendMessage(ChatColor.GREEN + "Done! (" + totalTime + "ms)");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }), 8, 0);
        gui.addPane(pane);
    }

    @Override
    public void open() {
        gui.show(getPlayer());
    }
}
