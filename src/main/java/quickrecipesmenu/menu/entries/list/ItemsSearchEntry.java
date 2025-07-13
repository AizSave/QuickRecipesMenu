package quickrecipesmenu.menu.entries.list;

import necesse.engine.localization.Localization;
import necesse.engine.localization.message.GameMessage;
import necesse.engine.localization.message.LocalMessage;
import necesse.engine.modLoader.LoadedMod;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.util.GameBlackboard;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.forms.components.*;
import necesse.gfx.forms.components.lists.FormGeneralGridList;
import necesse.gfx.gameTooltips.GameTooltips;
import necesse.gfx.gameTooltips.StringTooltips;
import necesse.gfx.ui.ButtonColor;
import necesse.gfx.ui.ButtonTexture;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.Item;
import necesse.inventory.item.ItemSearchTester;
import necesse.inventory.item.armorItem.ArmorItem;
import necesse.inventory.item.miscItem.VinylItem;
import necesse.inventory.item.placeableItem.StonePlaceableItem;
import necesse.inventory.item.placeableItem.consumableItem.ConsumableItem;
import necesse.inventory.item.placeableItem.objectItem.ObjectItem;
import necesse.inventory.item.placeableItem.tileItem.TileItem;
import quickrecipesmenu.QuickRecipesMenu;
import quickrecipesmenu.menu.MenuContainerForm;
import quickrecipesmenu.menu.entries.MenuEntry;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

abstract public class ItemsSearchEntry extends MenuEntry {

    public FormTextInput searchFilter;
    public FormTextInput searchModFilter;
    public FormGeneralGridList<?> itemsList;

    public static ItemsFilterButton[] baseItemsFilterButtons = new ItemsFilterButton[]{
            new ItemsFilterButton("all", QuickRecipesMenu.ALL_ITEMS_FILTER),
            new ItemsFilterButton("mat", QuickRecipesMenu.MAT_ITEMS_FILTER),
            new ItemsFilterButton("weapon-melee", QuickRecipesMenu.MELEE_WEAPONS_FILTER),
            new ItemsFilterButton("weapon-range", QuickRecipesMenu.RANGE_WEAPONS_FILTER),
            new ItemsFilterButton("weapon-magic", QuickRecipesMenu.MAGIC_WEAPONS_FILTER),
            new ItemsFilterButton("weapon-summon", QuickRecipesMenu.SUMMON_WEAPONS_FILTER),
            new ItemsFilterButton("weapon-other", QuickRecipesMenu.OTHER_WEAPONS_FILTER),
            new ItemsFilterButton("tool", QuickRecipesMenu.TOOL_ITEMS_FILTER),
            new ItemsFilterButton("armor", QuickRecipesMenu.ARMOR_ITEMS_FILTER),
            new ItemsFilterButton("cosmetic", QuickRecipesMenu.COSMETIC_ITEMS_FILTER),
            new ItemsFilterButton("trinket", QuickRecipesMenu.TRINKET_ITEMS_FILTER),
            new ItemsFilterButton("mount", QuickRecipesMenu.MOUNT_ITEMS_FILTER),
            new ItemsFilterButton("arrow", QuickRecipesMenu.ARROW_ITEMS_FILTER),
            new ItemsFilterButton("bullet", QuickRecipesMenu.BULLET_ITEMS_FILTER),
            new ItemsFilterButton("seed", QuickRecipesMenu.SEED_ITEMS_FILTER),
            new ItemsFilterButton("bait", QuickRecipesMenu.BAIT_ITEMS_FILTER),
            new ItemsFilterButton("food", QuickRecipesMenu.FOOD_ITEMS_FILTER),
            new ItemsFilterButton("consumable", QuickRecipesMenu.CONSUMABLE_ITEMS_FILTER),
            new ItemsFilterButton("quest", QuickRecipesMenu.QUEST_ITEMS_FILTER),
            new ItemsFilterButton("misc", QuickRecipesMenu.MISC_ITEMS_FILTER),
            new ItemsFilterButton("object", QuickRecipesMenu.OBJECT_ITEMS_FILTER),
            new ItemsFilterButton("tile", QuickRecipesMenu.TILE_ITEMS_FILTER),
            new ItemsFilterButton("vinyl", QuickRecipesMenu.VINYL_ITEMS_FILTER)
    };
    public static Map<String, FormContentIconButton> itemsFilterButtons = new HashMap<>();

    public static String selectedButtonFilter = "all";

    public ItemsSearchEntry(String name) {
        super(name);
    }

    @Override
    public void updateContent(MenuContainerForm<?> mainForm, FormContentBox form) {
        form.addComponent(this.itemsList = getItemsList(mainForm, form, 0, 4, form.getWidth() - 105, form.getHeight() - 74));

        this.searchFilter = form.addComponent(new FormTextInput(0, form.getHeight() - 74, FormInputSize.SIZE_32_TO_40, form.getWidth() - 105, 50));
        this.searchFilter.placeHolder = new LocalMessage("ui", "searchtip");
        this.searchFilter.rightClickToClear = true;
        this.searchFilter.onChange((event) -> {
            this.updateFilter();
        });
        this.searchModFilter = form.addComponent(new FormTextInput(0, form.getHeight() - 40, FormInputSize.SIZE_32_TO_40, form.getWidth() - 105, 50));
        this.searchModFilter.placeHolder = new LocalMessage("ui", "searchmodtip");
        this.searchModFilter.rightClickToClear = true;
        this.searchModFilter.onChange((event) -> {
            this.updateFilter();
        });

        FormFlow iconFlow = new FormFlow(0);
        AtomicInteger inColumn = new AtomicInteger();
        AtomicInteger column = new AtomicInteger();
        Arrays.stream(baseItemsFilterButtons).forEach(itemFilterButton -> {
            int actualColumn = column.get();
            int actualInRow = inColumn.get();
            if (inColumn.get() >= 12) {
                actualColumn += 1;
                column.set(actualColumn);
                actualInRow = 1;
                inColumn.set(actualInRow);
                iconFlow.next(-iconFlow.next());
            } else {
                actualInRow += 1;
                inColumn.set(actualInRow);
            }

            itemsFilterButtons.put(itemFilterButton.id, (FormContentIconButton) form.addComponent(
                    new FormContentIconButton(
                            form.getWidth() - 90 + actualColumn * 40,
                            iconFlow.next(32 + 2) + 10,
                            FormInputSize.SIZE_32,
                            ButtonColor.BASE, itemFilterButton.icon, new GameMessage[0]
                    ) {
                        public GameTooltips getTooltips(PlayerMob perspective) {
                            return new StringTooltips(Localization.translate("ui", itemFilterButton.id + "itemsfilter"));
                        }
                    }).onClicked(button -> {
                itemsFilterButtons.get(selectedButtonFilter).color = ButtonColor.BASE;
                selectedButtonFilter = itemFilterButton.id;
                itemsFilterButtons.get(selectedButtonFilter).color = ButtonColor.GREEN;
                this.updateFilter();
            }));

        });

        itemsFilterButtons.get(selectedButtonFilter).color = ButtonColor.GREEN;

        updateFilter();
    }

    abstract public void updateFilter();

    public boolean incorrectType(Item item) {
        if (Objects.equals(selectedButtonFilter, "all")) {
            return false;
        }
        if (item instanceof StonePlaceableItem) {
            return !Objects.equals(selectedButtonFilter, "mat");
        } else if (Objects.equals(selectedButtonFilter, "tool") || selectedButtonFilter.startsWith("weapon-")) {
            return QuickRecipesMenu.isNotRequiredToolType(selectedButtonFilter, item);
        } else if (Objects.equals(selectedButtonFilter, "armor") || Objects.equals(selectedButtonFilter, "cosmetic")) {
            if (!(item instanceof ArmorItem)) {
                return true;
            }
            return QuickRecipesMenu.isCosmetic((ArmorItem) item, new InventoryItem(item)) != Objects.equals(selectedButtonFilter, "cosmetic");
        } else if (Arrays.asList(QuickRecipesMenu.miscSeparatedItems).contains(selectedButtonFilter)) {
            if (item.type != Item.Type.MISC) {
                return true;
            }
            if (item instanceof ConsumableItem) {
                return !Objects.equals(selectedButtonFilter, "consumable");
            } else if (item instanceof ObjectItem) {
                return !Objects.equals(selectedButtonFilter, "object");
            } else if (item instanceof TileItem) {
                return !Objects.equals(selectedButtonFilter, "tile");
            } else if (item instanceof VinylItem) {
                return !Objects.equals(selectedButtonFilter, "vinyl");
            } else {
                return !Objects.equals(selectedButtonFilter, "misc");
            }
        } else {
            return item.type != Item.Type.valueOf(selectedButtonFilter.toUpperCase());
        }
    }

    public boolean incorrectName(Item item, ItemSearchTester tester) {
        return !tester.matches(item. getDefaultItem(client.getPlayer(), 1), client.getPlayer(), new GameBlackboard());
    }

    public boolean incorrectMod(Item item, String searchModText) {
        LoadedMod mod = ItemRegistry.getItemMod(item.getID());
        if(mod == null) {
            return !"vanilla".contains(searchModText);
        } else {
            return !mod.id.contains(searchModText);
        }
    }

    abstract public FormGeneralGridList<?> getItemsList(MenuContainerForm<?> mainForm, FormContentBox form, int x, int y, int width, int height);

    public static class ItemsFilterButton {
        String id;
        ButtonTexture icon;

        public ItemsFilterButton(String id, ButtonTexture icon) {
            this.id = id;
            this.icon = icon;
        }
    }

}
