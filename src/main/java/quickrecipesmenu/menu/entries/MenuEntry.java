package quickrecipesmenu.menu.entries;

import necesse.engine.localization.Localization;
import necesse.engine.network.client.Client;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.registries.JournalRegistry;
import necesse.engine.registries.MobRegistry;
import necesse.gfx.forms.components.FormContentBox;
import quickrecipesmenu.menu.MenuContainerForm;

import java.util.Objects;

abstract public class MenuEntry {
    public Client client;
    public String name;

    public MenuEntry(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        if(name.contains(".")) {
            String[] strings = name.split("\\.");
            if(Objects.equals(strings[0], "item")) {
                return ItemRegistry.getDisplayName(ItemRegistry.getItemID(strings[1]));
            } else if(Objects.equals(strings[0], "mob")) {
                return MobRegistry.getDisplayName(MobRegistry.getMobID(strings[1]));
            } else if(Objects.equals(strings[0], "entry")) {
                return JournalRegistry.getJournalEntry(strings[1]).getLocalization().translate();
            }
            return Localization.translate(strings[0], strings[1]);
        } else {
            return Localization.translate("ui", name);
        }
    }

    abstract public void updateContent(MenuContainerForm<?> mainForm, FormContentBox form);
}
