package net.islandearth.rpgregions.gui;

import com.github.stefvanschie.inventoryframework.gui.GuiItem;
import com.github.stefvanschie.inventoryframework.gui.type.ChestGui;
import com.github.stefvanschie.inventoryframework.pane.OutlinePane;
import com.github.stefvanschie.inventoryframework.pane.Pane;
import com.github.stefvanschie.inventoryframework.pane.StaticPane;
import net.islandearth.rpgregions.RPGRegions;
import net.islandearth.rpgregions.chat.RPGRegionsConversationPrefix;
import net.islandearth.rpgregions.chat.RPGRegionsStringPrompt;
import net.islandearth.rpgregions.effects.RegionEffectRegistry;
import net.islandearth.rpgregions.managers.data.region.ConfiguredRegion;
import net.islandearth.rpgregions.requirements.RegionRequirementRegistry;
import net.islandearth.rpgregions.rewards.RegionRewardRegistry;
import net.islandearth.rpgregions.utils.ItemStackBuilder;
import net.islandearth.rpgregions.utils.XSound;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.conversations.Conversation;
import org.bukkit.conversations.ConversationFactory;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;

public class RegionCreateGUI extends RPGRegionsGUI {

    private final RPGRegions plugin;
    private final Player player;
    private final ConfiguredRegion region;
    private ChestGui gui;

    public RegionCreateGUI(RPGRegions plugin, Player player, ConfiguredRegion region) {
        super(plugin, player);
        this.plugin = plugin;
        this.player = player;
        this.region = region;
    }

    @Override
    public void render() {
        this.gui = new ChestGui(6, region.getId());
        gui.setOnGlobalClick(click -> click.setCancelled(true));

        OutlinePane oPane = new OutlinePane(0, 1, 9, 1, Pane.Priority.HIGHEST);
        oPane.setRepeat(true);
        oPane.addItem(new GuiItem(new ItemStackBuilder(Material.GRAY_STAINED_GLASS_PANE)
                .withName(" ")
                .addFlags(ItemFlag.HIDE_ATTRIBUTES)
                .build()));
        gui.addPane(oPane);

        StaticPane questInfo = new StaticPane(4, 0, 1, 1, Pane.Priority.HIGH);
        ItemStack questInfoItem = new ItemStackBuilder(Material.TOTEM_OF_UNDYING)
                .withName("&6" + region.getCustomName())
                .withLore("&7" + region.getDiscoveredLore(), "&e&lClick &7to save the region.")
                .build();
        questInfo.addItem(new GuiItem(questInfoItem, event -> {
            region.save(plugin);
            player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GENERIC, 1f, 1f);
        }),0, 0);
        gui.addPane(questInfo);

        StaticPane displayName = new StaticPane(0, 2, 1, 1, Pane.Priority.HIGH);
        ItemStack displayNameItem = new ItemStackBuilder(Material.PAPER)
                .withName("&6Set region display name &7- &6" + region.getCustomName())
                .withLore("&7Your region can be renamed at any time.", "&e&lClick &7to rename the region.")
                .build();
        displayName.addItem(new GuiItem(displayNameItem, event -> {
            ConversationFactory factory = new ConversationFactory(plugin)
                    .withModality(true)
                    .withPrefix(new RPGRegionsConversationPrefix())
                    .withFirstPrompt(new RPGRegionsStringPrompt("What display name should this region have?"))
                    .withEscapeSequence("quit")
                    .withLocalEcho(true)
                    .withTimeout(60);
            Conversation conversation = factory.buildConversation(player);
            conversation.begin();
            conversation.addConversationAbandonedListener(abandonedEvent -> {
                region.setCustomName((String) abandonedEvent.getContext().getSessionData("input"));
                open();
            });
            player.closeInventory();
        }),0, 0);
        gui.addPane(displayName);

        /*StaticPane description = new StaticPane(0, 3, 1, 1, Pane.Priority.HIGH);
        ItemStack descriptionItem = new ItemStackBuilder(Material.PAPER)
                .withName("&6Set region description &7- &6" + region.getDiscoveredLore())
                .withLore("&7What description the region should have.", "&e&lClick &7to set the region description.")
                .build();
        description.addItem(new GuiItem(descriptionItem, event -> {
            ConversationFactory factory = new ConversationFactory(plugin)
                    .withModality(true)
                    .withPrefix(new RPGRegionsConversationPrefix())
                    .withFirstPrompt(new RPGRegionsStringPrompt("What description should this region have?"))
                    .withEscapeSequence("quit")
                    .withLocalEcho(true)
                    .withTimeout(60);
            Conversation conversation = factory.buildConversation(player);
            conversation.begin();
            conversation.addConversationAbandonedListener(abandonedEvent -> {
                region.setDescription((String) abandonedEvent.getContext().getSessionData("input"));
                open();
            });
            player.closeInventory();
        }),0, 0);
        gui.addPane(description);*/

        StaticPane delete = new StaticPane(0, 3, 1, 1, Pane.Priority.HIGH);
        ItemStack deleteItem = new ItemStackBuilder(Material.REDSTONE)
                .withName("&c&lDelete Region")
                .withLore(" ", "&cThis action cannot be undone.", " ", "&c&lShift-Click &7to delete the region.")
                .build();
        delete.addItem(new GuiItem(deleteItem, event -> {
            if (event.getClick() == ClickType.SHIFT_LEFT) {
                //TODO chat delete
            }
            player.closeInventory();
        }),0, 0);
        gui.addPane(delete);

        StaticPane requirements = new StaticPane(4, 2, 1, 1, Pane.Priority.HIGH);
        ItemStack requirementsItem = new ItemStackBuilder(Material.COMPARATOR)
                .withName("&6Requirements")
                .withLore("&7Requirements before a region can", "&7be entered by a player", "&e&lClick &7to edit region requirements.")
                .build();
        requirements.addItem(new GuiItem(requirementsItem, event -> {
            player.playSound(player.getLocation(), Sound.BLOCK_COMPARATOR_CLICK, 1f, 1f);
            ItemStack editRequirements = new ItemStackBuilder(Material.WRITABLE_BOOK)
                    .withName("&6Edit requirements")
                    .build();
            ItemStack addObjectives = new ItemStackBuilder(Material.WRITABLE_BOOK)
                    .withName("&6Add requirements")
                    .build();
            GuiItem editRequirementGuiItem = new GuiItem(editRequirements, click -> {
                new EditRegionElementGUI(plugin, player, region, plugin.getManagers().getRegistry(RegionRequirementRegistry.class)).open();
                XSound.ITEM_BOOK_PAGE_TURN.play(player, 1f, 1f);
            });
            GuiItem addRequirementGuiItem = new GuiItem(addObjectives, click -> {
                new AddRegionElementGUI(plugin, player, region, plugin.getManagers().getRegistry(RegionRequirementRegistry.class)).open();
                XSound.ITEM_BOOK_PAGE_TURN.play(player, 1f, 1f);
            });
            new QueryGUI(plugin, player, Arrays.asList(addRequirementGuiItem, editRequirementGuiItem)).open();
        }),0, 0);
        gui.addPane(requirements);

        StaticPane effects = new StaticPane(6, 2, 1, 1, Pane.Priority.HIGH);
        ItemStack effectsItem = new ItemStackBuilder(Material.WRITABLE_BOOK)
                .withName("&6Effects")
                .withLore("&7Effects that are present within a region.", "&e&lClick &7to edit region effects.")
                .build();
        effects.addItem(new GuiItem(effectsItem, event -> {
            XSound.ITEM_BOOK_PAGE_TURN.play(player);
            ItemStack editEffects = new ItemStackBuilder(Material.WRITABLE_BOOK)
                    .withName("&6Edit effects")
                    .build();
            ItemStack addEffects = new ItemStackBuilder(Material.WRITABLE_BOOK)
                    .withName("&6Add effects")
                    .build();
            GuiItem editEffectGuiItem = new GuiItem(editEffects, click -> {
                new EditRegionElementGUI(plugin, player, region, plugin.getManagers().getRegistry(RegionEffectRegistry.class)).open();
                XSound.ITEM_BOOK_PAGE_TURN.play(player);
            });
            GuiItem addEffectGuiItem = new GuiItem(addEffects, click -> {
                new AddRegionElementGUI(plugin, player, region, plugin.getManagers().getRegistry(RegionEffectRegistry.class)).open();
                XSound.ITEM_BOOK_PAGE_TURN.play(player);
            });
            new QueryGUI(plugin, player, Arrays.asList(addEffectGuiItem, editEffectGuiItem)).open();
        }),0, 0);
        gui.addPane(effects);

        StaticPane hidden = new StaticPane(6, 3, 1, 1, Pane.Priority.HIGH);
        ItemStack hiddenItem = new ItemStackBuilder(Material.ORANGE_BANNER)
                .withName("&6Toggle hidden region &7- &6" + region.isHidden())
                .withLore("&7A hidden region does", "&7not appear in GUIs.", "&c&lShift-Click &7to toggle hidden region.")
                .build();
        hidden.addItem(new GuiItem(hiddenItem, event -> {
            if (event.getClick() == ClickType.SHIFT_LEFT) {
                region.setHidden(!region.isHidden());
                player.playSound(player.getLocation(), Sound.BLOCK_TRIPWIRE_CLICK_ON, 1f, 1f);
                open();
            }
        }),0, 0);
        gui.addPane(hidden);

        StaticPane discoverable = new StaticPane(6, 4, 1, 1, Pane.Priority.HIGH);
        ItemStack discoverableItem = new ItemStackBuilder(Material.GREEN_BANNER)
                .withName("&6Toggle discoverable &7- &6" + region.isDiscoverable())
                .withLore("&7Whether this region can be discovered.", "&c&lShift-Click &7to toggle discoverable.")
                .build();
        discoverable.addItem(new GuiItem(discoverableItem, event -> {
            if (event.getClick() == ClickType.SHIFT_LEFT) {
                region.setDiscoverable(!region.isDiscoverable());
                player.playSound(player.getLocation(), Sound.BLOCK_TRIPWIRE_CLICK_ON, 1f, 1f);
                open();
            }
        }),0, 0);
        gui.addPane(discoverable);

        StaticPane teleportable = new StaticPane(6, 5, 1, 1, Pane.Priority.HIGH);
        ItemStack teleportableItem = new ItemStackBuilder(Material.RED_BANNER)
                .withName("&6Toggle teleportable &7- &6" + region.isTeleportable())
                .withLore("&7Whether this region can be teleported to.", "&c&lShift-Click &7to toggle teleportable.")
                .build();
        teleportable.addItem(new GuiItem(teleportableItem, event -> {
            if (event.getClick() == ClickType.SHIFT_LEFT) {
                region.setTeleportable(!region.isTeleportable());
                player.playSound(player.getLocation(), Sound.BLOCK_TRIPWIRE_CLICK_ON, 1f, 1f);
                open();
            }
        }),0, 0);
        gui.addPane(teleportable);

        StaticPane rewards = new StaticPane(8, 2, 1, 1, Pane.Priority.HIGH);
        ItemStack rewardsItem = new ItemStackBuilder(Material.CHEST)
                .withName("&6Rewards")
                .withLore("&7Rewards are granted upon region discovery", "&e&lClick &7to edit region rewards.")
                .build();
        rewards.addItem(new GuiItem(rewardsItem, event -> {
            player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1f, 1f);
            ItemStack editRewards = new ItemStackBuilder(Material.WRITABLE_BOOK)
                    .withName("&6Edit rewards")
                    .build();
            ItemStack addRewards = new ItemStackBuilder(Material.WRITABLE_BOOK)
                    .withName("&6Add rewards")
                    .build();
            GuiItem editRewardGuiItem = new GuiItem(editRewards, click -> {
                new EditRegionElementGUI(plugin, player, region, plugin.getManagers().getRegistry(RegionRewardRegistry.class)).open();
                XSound.ITEM_BOOK_PAGE_TURN.play(player);
            });
            GuiItem addRewardGuiItem = new GuiItem(addRewards, click -> {
                new AddRegionElementGUI(plugin, player, region, plugin.getManagers().getRegistry(RegionRewardRegistry.class)).open();
                XSound.ITEM_BOOK_PAGE_TURN.play(player);
            });
            new QueryGUI(plugin, player, Arrays.asList(addRewardGuiItem, editRewardGuiItem)).open();
        }),0, 0);
        gui.addPane(rewards);
        gui.update();
    }

    @Override
    public ChestGui getGui() {
        return gui;
    }
}
