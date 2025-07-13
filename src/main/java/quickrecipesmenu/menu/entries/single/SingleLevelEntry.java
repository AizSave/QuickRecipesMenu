package quickrecipesmenu.menu.entries.single;

import necesse.engine.journal.JournalEntry;
import necesse.engine.registries.JournalRegistry;
import necesse.entity.mobs.hostile.witches.EvilWitchStartMob;
import necesse.gfx.forms.components.FormContentBox;
import necesse.gfx.forms.components.FormLabel;
import necesse.gfx.forms.components.localComponents.FormLocalLabel;
import necesse.gfx.gameFont.FontOptions;
import necesse.inventory.item.Item;
import quickrecipesmenu.menu.MenuContainerForm;
import quickrecipesmenu.menu.entries.MenuEntry;
import quickrecipesmenu.menu.entries.show.ShowItemComponent;
import quickrecipesmenu.menu.entries.show.ShowLevelComponent;
import quickrecipesmenu.menu.lists.CustomFormMobList;
import quickrecipesmenu.menu.lists.FormItemList;

import java.awt.*;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class SingleLevelEntry extends MenuEntry {
    public static int journalEntryID;

    public SingleLevelEntry() {
        super(journalEntryID == -1 ? "unknownitem" : "entry." + JournalRegistry.getJournalEntryStringID(journalEntryID));
    }

    @Override
    public void updateContent(MenuContainerForm<?> mainForm, FormContentBox form) {
        if (journalEntryID != -1) {
            FormContentBox levelContent = form.addComponent(new FormContentBox(0, 0, form.getWidth(), form.getHeight()));

            JournalEntry journalEntry = JournalRegistry.getJournalEntry(journalEntryID);

            int currentY = 6;

            levelContent.addComponent(new ShowLevelComponent(4, 8, journalEntryID));
            levelContent.addComponent(new FormLabel(
                    journalEntry.getLocalization().translate(),
                    new FontOptions(32), -1, 46, currentY
            ));
            currentY += 48;

            ArrayList<JournalEntry.MobJournalData> friendlyMobs = new ArrayList<>();
            ArrayList<JournalEntry.MobJournalData> hostileMobs = new ArrayList<>();
            ArrayList<JournalEntry.MobJournalData> bosses = new ArrayList<>();

            for (JournalEntry.MobJournalData mobData : journalEntry.mobsData) {
                if (mobData.mob.isBoss()) {
                    bosses.add(mobData);
                } else if (mobData.mob.isHostile || mobData.mob instanceof EvilWitchStartMob) {
                    hostileMobs.add(mobData);
                } else {
                    friendlyMobs.add(mobData);
                }
            }

            if (!friendlyMobs.isEmpty()) {
                levelContent.addComponent(new FormLocalLabel(
                        "ui", "friendlymobs",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(friendlyMobs.size() / 19F);
                int height = 16 * 2 + rows * 36;
                CustomFormMobList mobList;
                levelContent.addComponent(mobList = new CustomFormMobList(mainForm, 0, currentY, form.getWidth(), height));
                mobList.setMobs(friendlyMobs.stream().map(i -> i.mob).collect(Collectors.toList()));

                currentY += height + 20;
            }

            if (!hostileMobs.isEmpty()) {
                levelContent.addComponent(new FormLocalLabel(
                        "ui", "hostilemobs",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(hostileMobs.size() / 19F);
                int height = 16 * 2 + rows * 36;
                CustomFormMobList mobList;
                levelContent.addComponent(mobList = new CustomFormMobList(mainForm, 0, currentY, form.getWidth(), height));
                mobList.setMobs(hostileMobs.stream().map(i -> i.mob).collect(Collectors.toList()));

                currentY += height + 20;
            }

            if (!bosses.isEmpty()) {
                levelContent.addComponent(new FormLocalLabel(
                        "ui", "bosses",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(bosses.size() / 19F);
                int height = 16 * 2 + rows * 36;
                CustomFormMobList mobList;
                levelContent.addComponent(mobList = new CustomFormMobList(mainForm, 0, currentY, form.getWidth(), height));
                mobList.setMobs(bosses.stream().map(i -> i.mob).collect(Collectors.toList()));

                currentY += height + 20;
            }

            ArrayList<Item> lootItems = new ArrayList<>();
            if (journalEntry.biomeLoot != null) {
                for (Item item : journalEntry.biomeLoot.getItems()) {
                    lootItems.add(item);
                }
            }

            if (!lootItems.isEmpty()) {

                levelContent.addComponent(new FormLocalLabel(
                        "ui", "loot",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(lootItems.size() / 19F);
                int height = 16 * 2 + rows * 36;
                FormItemList itemList;
                levelContent.addComponent(itemList = new FormItemList(mainForm, 0, currentY, form.getWidth(), height));
                itemList.setItems(lootItems);

                currentY += height + 20;
            }

            ArrayList<Item> treasures = new ArrayList<>();
            if (journalEntry.treasuresData != null) {
                for (Item item : journalEntry.treasuresData.getItems()) {
                    treasures.add(item);
                }
            }

            if (!treasures.isEmpty()) {

                levelContent.addComponent(new FormLocalLabel(
                        "ui", "treasures",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(treasures.size() / 19F);
                int height = 16 * 2 + rows * 36;
                FormItemList itemList;
                levelContent.addComponent(itemList = new FormItemList(mainForm, 0, currentY, form.getWidth(), height));
                itemList.setItems(treasures);

                currentY += height + 20;
            }

            ArrayList<Item> friendlyMobsLoot = new ArrayList<>();
            ArrayList<Item> hostileMobsLoot = new ArrayList<>();
            ArrayList<Item> bossesLoot = new ArrayList<>();

            for (JournalEntry.MobJournalData friendlyMob : friendlyMobs) {
                for (Item item : friendlyMob.itemDrops.getItems()) {
                    if(!friendlyMobsLoot.contains(item)) friendlyMobsLoot.add(item);
                }
            }

            for (JournalEntry.MobJournalData hostileMob : hostileMobs) {
                for (Item item : hostileMob.itemDrops.getItems()) {
                    if(!hostileMobsLoot.contains(item)) hostileMobsLoot.add(item);
                }
            }

            for (JournalEntry.MobJournalData boss : bosses) {
                for (Item item : boss.itemDrops.getItems()) {
                    if(!bossesLoot.contains(item)) bossesLoot.add(item);
                }
            }

            if (!friendlyMobsLoot.isEmpty()) {

                levelContent.addComponent(new FormLocalLabel(
                        "ui", "friendlymobsloot",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(friendlyMobsLoot.size() / 19F);
                int height = 16 * 2 + rows * 36;
                FormItemList itemList;
                levelContent.addComponent(itemList = new FormItemList(mainForm, 0, currentY, form.getWidth(), height));
                itemList.setItems(friendlyMobsLoot);

                currentY += height + 20;
            }

            if (!hostileMobsLoot.isEmpty()) {

                levelContent.addComponent(new FormLocalLabel(
                        "ui", "hostilemobsloot",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(hostileMobsLoot.size() / 19F);
                int height = 16 * 2 + rows * 36;
                FormItemList itemList;
                levelContent.addComponent(itemList = new FormItemList(mainForm, 0, currentY, form.getWidth(), height));
                itemList.setItems(hostileMobsLoot);

                currentY += height + 20;
            }


            if (!bossesLoot.isEmpty()) {

                levelContent.addComponent(new FormLocalLabel(
                        "ui", "bossesloot",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(bossesLoot.size() / 19F);
                int height = 16 * 2 + rows * 36;
                FormItemList itemList;
                levelContent.addComponent(itemList = new FormItemList(mainForm, 0, currentY, form.getWidth(), height));
                itemList.setItems(bossesLoot);

                currentY += height + 20;
            }

            levelContent.setContentBox(new Rectangle(0, 0, form.getWidth(), currentY));
        }
    }

    public static void showLevel(MenuContainerForm<?> mainForm, int journalEntryID) {
        SingleLevelEntry.journalEntryID = journalEntryID;
        MenuContainerForm.actualEntry = new SingleLevelEntry();
        MenuContainerForm.mainForm.updateContent();
        mainForm.updateEntries();
    }
}
