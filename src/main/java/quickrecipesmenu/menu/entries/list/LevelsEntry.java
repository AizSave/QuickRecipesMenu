package quickrecipesmenu.menu.entries.list;

import necesse.engine.journal.JournalEntry;
import necesse.engine.registries.JournalRegistry;
import necesse.gfx.forms.components.FormContentBox;
import quickrecipesmenu.QuickRecipesMenu;
import quickrecipesmenu.menu.MenuContainerForm;
import quickrecipesmenu.menu.entries.MenuEntry;
import quickrecipesmenu.menu.lists.FormLevelList;

import java.util.ArrayList;
import java.util.List;

public class LevelsEntry extends MenuEntry {
    public FormLevelList levelsList;

    public LevelsEntry() {
        super("biomes");
    }

    @Override
    public void updateContent(MenuContainerForm<?> mainForm, FormContentBox form) {
        form.addComponent(this.levelsList = new FormLevelList(mainForm, 0, 4, form.getWidth(), form.getHeight() - 40));
        levelsList.setLevels(QuickRecipesMenu.journalEntriesByProgression());
    }
}
