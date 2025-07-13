package quickrecipesmenu.menu.entries.list;

import necesse.engine.journal.JournalEntry;
import necesse.engine.localization.message.LocalMessage;
import necesse.engine.registries.JournalRegistry;
import necesse.engine.registries.MobRegistry;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.hostile.witches.EvilWitchMob;
import necesse.entity.mobs.hostile.witches.EvilWitchStartMob;
import necesse.gfx.forms.components.*;
import necesse.gfx.forms.components.localComponents.FormLocalLabel;
import necesse.gfx.forms.presets.containerComponent.item.RecipeBookContainerForm;
import necesse.gfx.gameFont.FontOptions;
import quickrecipesmenu.QuickRecipesMenu;
import quickrecipesmenu.menu.MenuContainerForm;
import quickrecipesmenu.menu.entries.MenuEntry;
import quickrecipesmenu.menu.lists.CustomFormMobList;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MobsEntry extends MenuEntry {
    public FormTextInput searchFilter;
    public FormContentBox mobsContent;

    public ArrayList<Integer> mobIDs = new ArrayList<>();

    public MobsEntry() {
        super("mobs");
    }

    public void updateFilter(MenuContainerForm<?> mainForm, FormContentBox form) {
        mobsContent.clearComponents();

        if(mobIDs.isEmpty()) {
            for (JournalEntry journalEntry : QuickRecipesMenu.journalEntriesByProgression()) {
                for (JournalEntry.MobJournalData mobData : journalEntry.mobsData) {
                    int mobID = mobData.mob.getID();
                    if (!mobIDs.contains(mobID)) {
                        mobIDs.add(mobID);
                    }
                }

            }
        }

        Stream<Mob> mobs = mobIDs.stream().map(m -> MobRegistry.getMob(m, null));

        String searchText = this.searchFilter.getText().toLowerCase();

        List<Mob> mobsList = mobs.filter((mob) -> correctName(mob, searchText)).collect(Collectors.toList());
        List<Mob> friendlyMobs = mobsList.stream().filter(m -> !m.isBoss() && !m.isHostile && !(m instanceof EvilWitchStartMob)).collect(Collectors.toList());
        List<Mob> hostileMobs = mobsList.stream().filter(m -> !m.isBoss() && (m.isHostile || m instanceof EvilWitchStartMob)).collect(Collectors.toList());
        List<Mob> bosses = mobsList.stream().filter(Mob::isBoss).collect(Collectors.toList());

        int currentY = 0;

        if(!friendlyMobs.isEmpty()) {
            mobsContent.addComponent(new FormLocalLabel(
                    "ui", "friendlymobs",
                    new FontOptions(18), -1, 0, currentY
            ));

            currentY += 20;

            int rows = (int) Math.ceil(friendlyMobs.size() / 19F);
            int height = 16 * 2 + rows * 36;
            CustomFormMobList friendlyMobsList;
            mobsContent.addComponent(friendlyMobsList = new CustomFormMobList(mainForm, 0, currentY, form.getWidth(), height));
            friendlyMobsList.setMobs(friendlyMobs);

            currentY += height + 20;
        }

        if(!hostileMobs.isEmpty()) {
            mobsContent.addComponent(new FormLocalLabel(
                    "ui", "hostilemobs",
                    new FontOptions(18), -1, 0, currentY
            ));

            currentY += 20;

            int rows = (int) Math.ceil(hostileMobs.size() / 19F);
            int height = 16 * 2 + rows * 36;
            CustomFormMobList hostileMobsList;
            mobsContent.addComponent(hostileMobsList = new CustomFormMobList(mainForm, 0, currentY, form.getWidth(), height));
            hostileMobsList.setMobs(hostileMobs);

            currentY += height + 20;
        }

        if(!bosses.isEmpty()) {
            mobsContent.addComponent(new FormLocalLabel(
                    "ui", "bosses",
                    new FontOptions(18), -1, 0, currentY
            ));

            currentY += 20;

            int rows = (int) Math.ceil(bosses.size() / 19F);
            int height = 16 * 2 + rows * 36;
            CustomFormMobList bossesList;
            mobsContent.addComponent(bossesList = new CustomFormMobList(mainForm, 0, currentY, form.getWidth(), height));
            bossesList.setMobs(bosses);

            currentY += height + 20;
        }

        if(currentY == 0) {
            mobsContent.addComponent(new FormLocalLabel(
                    "ui", "nomobs",
                    new FontOptions(18), -1, 0, currentY
            ));

            currentY += 20;
        }

        mobsContent.setContentBox(new Rectangle(0, 0, form.getWidth(), currentY));
    }

    public boolean correctName(Mob mob, String searchText) {
        return mob.getStringID().contains(searchText) || mob.getDisplayName().contains(searchText);
    }

    @Override
    public void updateContent(MenuContainerForm<?> mainForm, FormContentBox form) {
        mobsContent = form.addComponent(new FormContentBox(0, 0, form.getWidth(), form.getHeight() - 40));

        this.searchFilter = form.addComponent(new FormTextInput(0, form.getHeight() - 40, FormInputSize.SIZE_32_TO_40, form.getWidth(), 50));
        this.searchFilter.placeHolder = new LocalMessage("ui", "searchtip");
        this.searchFilter.rightClickToClear = true;
        this.searchFilter.onChange((event) -> {
            this.updateFilter(mainForm, form);
        });

        updateFilter(mainForm, form);
    }
}
