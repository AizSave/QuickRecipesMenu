package quickrecipesmenu.menu.entries.single;

import necesse.engine.journal.JournalEntry;
import necesse.engine.localization.Localization;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.registries.JournalRegistry;
import necesse.engine.registries.MobRegistry;
import necesse.entity.mobs.GameDamage;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.ai.behaviourTree.AINode;
import necesse.entity.mobs.ai.behaviourTree.trees.CollisionPlayerChaserWandererAI;
import necesse.gfx.forms.components.FormContentBox;
import necesse.gfx.forms.components.FormLabel;
import necesse.gfx.forms.components.localComponents.FormLocalLabel;
import necesse.gfx.gameFont.FontOptions;
import necesse.inventory.item.Item;
import quickrecipesmenu.QuickRecipesMenu;
import quickrecipesmenu.menu.MenuContainerForm;
import quickrecipesmenu.menu.entries.MenuEntry;
import quickrecipesmenu.menu.entries.show.ShowMobComponent;
import quickrecipesmenu.menu.lists.FormItemList;
import quickrecipesmenu.menu.lists.FormLevelList;

import java.awt.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class SingleMobEntry extends MenuEntry {
    private static final Map<Integer, java.util.List<Integer>> mobsLoot = new HashMap<>();
    private static final Map<Integer, java.util.List<Integer>> mobFoundInJournal = new HashMap<>();

    public static int mobID;

    public SingleMobEntry() {
        super(mobID == -1 ? "unknownmob" : "mob." + MobRegistry.getMobStringID(mobID));
    }

    public static MobLabelData[] mobLabelDataList = new MobLabelData[] {
            new MobLabelData("health") {
                @Override
                public String getDisplayData(Mob mob) {
                    return String.valueOf(mob.getMaxHealth());
                }
            },
            new MobLabelData("armor") {
                @Override
                public String getDisplayData(Mob mob) {
                    return String.valueOf(mob.getArmor());
                }
            },
            new MobLabelData("speed") {
                @Override
                public String getDisplayData(Mob mob) {
                    try {
                        Field soeedField = Mob.class.getDeclaredField("speed");
                        soeedField.setAccessible(true);
                        return String.valueOf(soeedField.getFloat(mob));
                    } catch (NoSuchFieldException | IllegalAccessException e) {
                        return null;
                    }
                }
            },
            new MobLabelData("damage") {
                @Override
                public String getDisplayData(Mob mob) {
                    if(!mob.isHostile) return null;
                    if(mob.ai == null) return null;
                    AINode<?> aiNode = mob.ai.tree;
                    if(aiNode instanceof CollisionPlayerChaserWandererAI) {
                        CollisionPlayerChaserWandererAI<?> hostileAiNode = (CollisionPlayerChaserWandererAI<?>) aiNode;
                        if(hostileAiNode.collisionPlayerChaserAI == null) return null;
                        return String.valueOf(hostileAiNode.collisionPlayerChaserAI.damage);
                    }
                    return null;
                }
            },
            new MobLabelData("knockback") {
                @Override
                public String getDisplayData(Mob mob) {
                    if(!mob.isHostile) return null;
                    if(mob.ai == null) return null;
                    AINode<?> aiNode = mob.ai.tree;
                    if(aiNode instanceof CollisionPlayerChaserWandererAI) {
                        CollisionPlayerChaserWandererAI<?> hostileAiNode = (CollisionPlayerChaserWandererAI<?>) aiNode;
                        if(hostileAiNode.collisionPlayerChaserAI == null) return null;
                        return String.valueOf(hostileAiNode.collisionPlayerChaserAI.knockback);
                    }
                    return null;
                }
            },
            new MobLabelData("collisiondamage") {
                @Override
                public String getDisplayData(Mob mob) {
                    GameDamage gameDamage = mob.getCollisionDamage(null);
                    return gameDamage == null ? null : String.valueOf(gameDamage.damage);
                }
            },
            new MobLabelData("collisionknockback") {
                @Override
                public String getDisplayData(Mob mob) {
                    GameDamage gameDamage = mob.getCollisionDamage(null);
                    return gameDamage == null ? null : String.valueOf(gameDamage.damage);
                }
            }
    };

    @Override
    public void updateContent(MenuContainerForm<?> mainForm, FormContentBox form) {
        if (mobID != -1) {
            FormContentBox mobContent = form.addComponent(new FormContentBox(0, 0, form.getWidth(), form.getHeight()));

            Mob mob = MobRegistry.getMob(mobID, null);

            int currentY = 6;

            mobContent.addComponent(new ShowMobComponent(4, 8, mobID));
            mobContent.addComponent(new FormLabel(
                    mob.getDisplayName(),
                    new FontOptions(32), -1, 46, currentY
            ));

            currentY += 48;

            for (MobLabelData mobLabelData : mobLabelDataList) {
                currentY = mobLabelData.display(mobContent, mob, currentY);
            }

            currentY += 20;

            List<Integer> loot = mobsLoot.get(mobID);
            List<Integer> journal = mobFoundInJournal.get(mobID);
            boolean findLoot = loot == null;
            boolean findJournal = journal == null;
            if (findLoot || findJournal) {
                if (findLoot) loot = new ArrayList<>();
                if (findJournal) journal = new ArrayList<>();

                for (JournalEntry journalEntry : QuickRecipesMenu.journalEntriesByProgression()) {
                    if ((journalEntry.mobsData != null)) {
                        JournalEntry.MobJournalData mobData = journalEntry.mobsData.stream().filter(m -> m.mob.getID() == mobID).findAny().orElse(null);
                        if(mobData != null) {
                            if (findLoot) {
                                for (Item item : mobData.itemDrops.getItems()) {
                                    if(!loot.contains(item.getID())) loot.add(item.getID());
                                }
                            }
                            if (findJournal)journal.add(journalEntry.getID());
                        }
                    }
                }

                if (findLoot) mobsLoot.put(mobID, loot);
                if (findJournal) mobFoundInJournal.put(mobID, journal);
            }

            if (!loot.isEmpty()) {

                mobContent.addComponent(new FormLocalLabel(
                        "ui", "loot",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(loot.size() / 19F);
                int height = 16 * 2 + rows * 36;
                FormItemList itemList;
                mobContent.addComponent(itemList = new FormItemList(mainForm, 0, currentY, form.getWidth(), height));
                itemList.setItems(loot.stream().map(ItemRegistry::getItem).collect(Collectors.toList()));

                currentY += height + 20;
            }

            if (!journal.isEmpty()) {
                mobContent.addComponent(new FormLocalLabel(
                        "ui", "foundin",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(journal.size() / 19F);
                int height = 16 * 2 + rows * 36;
                FormLevelList levelList;
                mobContent.addComponent(levelList = new FormLevelList(mainForm,0, currentY, form.getWidth(), height) {
                });
                levelList.setLevels(journal.stream().map(JournalRegistry::getJournalEntry).collect(Collectors.toList()));

                currentY += height + 20;
            }

            mobContent.setContentBox(new Rectangle(0, 0, form.getWidth(), currentY));
        }
    }

    public static void showMob(MenuContainerForm<?> mainForm, int mobID) {
        SingleMobEntry.mobID = mobID;
        MenuContainerForm.actualEntry = new SingleMobEntry();
        MenuContainerForm.mainForm.updateContent();
        mainForm.updateEntries();
    }

    abstract public static class MobLabelData {
        private final String name;

        public MobLabelData(String name) {
            this.name = name;
        }

        public int display(FormContentBox mobContent, Mob mob, int currentY) {
            String displayData = getDisplayData(mob);
            if(displayData != null) {
                mobContent.addComponent(new FormLabel(
                        Localization.translate("ui", name) + ": " + getDisplayData(mob),
                        new FontOptions(16), -1, 4, currentY
                ));
                currentY += 18;
            }

            return currentY;
        }

        abstract public String getDisplayData(Mob mob);
    }
}
