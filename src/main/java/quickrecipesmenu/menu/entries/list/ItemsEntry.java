package quickrecipesmenu.menu.entries.list;

import necesse.engine.input.InputEvent;
import necesse.engine.input.controller.ControllerInput;
import necesse.engine.registries.ItemRegistry;
import necesse.gfx.forms.components.FormContentBox;
import necesse.gfx.forms.components.lists.FormGeneralGridList;
import necesse.gfx.gameTooltips.ListGameTooltips;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.Item;
import necesse.inventory.item.ItemSearchTester;
import quickrecipesmenu.menu.MenuContainerForm;
import quickrecipesmenu.menu.entries.single.SingleItemEntry;
import quickrecipesmenu.menu.lists.FormItemList;

import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ItemsEntry extends ItemsSearchEntry {
    public ItemsEntry() {
        super("items");
    }

    @Override
    public void updateFilter() {
        Stream<Item> itemStream = ItemRegistry.streamItems();

        String searchText = this.searchFilter.getText().toLowerCase();
        String searchModText = this.searchModFilter.getText().toLowerCase();
        ItemSearchTester tester = ItemSearchTester.constructSearchTester(searchText);

        itemStream = itemStream.filter((item) -> {
            if (incorrectMod(item, searchModText) || incorrectType(item) || incorrectName(item, tester)) {
                return false;
            }
            return ItemRegistry.isObtainable(item.getID());
        });
        this.getItemsList().setItems(itemStream.collect(Collectors.toList()));
    }

    @Override
    public FormGeneralGridList<?> getItemsList(MenuContainerForm<?> mainForm, FormContentBox form, int x, int y, int width, int height) {
        return new FormItemList(mainForm, x, y, width, height);
    }

    public FormItemList getItemsList() {
        return (FormItemList) itemsList;
    }
}
