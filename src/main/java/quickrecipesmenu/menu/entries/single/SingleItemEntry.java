package quickrecipesmenu.menu.entries.single;

import necesse.engine.journal.JournalEntry;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.registries.JournalRegistry;
import necesse.engine.registries.MobRegistry;
import necesse.gfx.forms.components.FormContentBox;
import necesse.gfx.forms.components.FormLabel;
import necesse.gfx.forms.components.localComponents.FormLocalLabel;
import necesse.gfx.gameFont.FontOptions;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.Item;
import necesse.inventory.recipe.Ingredient;
import necesse.inventory.recipe.Recipe;
import necesse.inventory.recipe.Recipes;
import quickrecipesmenu.QuickRecipesMenu;
import quickrecipesmenu.menu.entries.MenuEntry;
import quickrecipesmenu.menu.entries.show.ShowItemComponent;
import quickrecipesmenu.menu.lists.CustomFormIngredientRecipeList;
import quickrecipesmenu.menu.lists.FormItemList;
import quickrecipesmenu.menu.lists.FormLevelList;
import quickrecipesmenu.menu.lists.CustomFormMobList;
import quickrecipesmenu.menu.MenuContainerForm;

import java.awt.*;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class SingleItemEntry extends MenuEntry {
    private static final Map<Integer, List<Integer>> itemDroppedByMobs = new HashMap<>();
    private static final Map<Integer, List<Integer>> itemFoundInJournal = new HashMap<>();

    public static int itemID = -1;

    public SingleItemEntry() {
        super(itemID == -1 ? "unknownitem" : "item." + ItemRegistry.getItemStringID(itemID));
    }

    @Override
    public void updateContent(MenuContainerForm<?> mainForm, FormContentBox form) {
        if (itemID != -1) {
            FormContentBox itemContent = form.addComponent(new FormContentBox(0, 0, form.getWidth(), form.getHeight()));

            Item item = ItemRegistry.getItem(itemID);

            int currentY = 6;

            itemContent.addComponent(new ShowItemComponent(4, 8, itemID));
            itemContent.addComponent(new FormLabel(
                    item.getDisplayName(new InventoryItem(item)),
                    new FontOptions(32), -1, 46, currentY
            ));
            currentY += 48;

            List<Recipe> recipes = Recipes.getRecipesFromResultAndIngredient(itemID);
            if (!recipes.isEmpty()) {
                itemContent.addComponent(new FormLocalLabel(
                        "ui", "crafting",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(recipes.size() / 19F);
                int height = 16 * 2 + rows * 36;
                CustomFormIngredientRecipeList ingredientRecipeList;
                itemContent.addComponent(ingredientRecipeList = new CustomFormIngredientRecipeList(mainForm, 0, currentY, form.getWidth(), height, client));
                ingredientRecipeList.setRecipes(recipes);

                currentY += height + 20;

                List<Item> ingredients = new ArrayList<>();
                List<Recipe> craftThisItem = recipes.stream().filter(recipe -> recipe.resultID == itemID).collect(Collectors.toList());
                for (Recipe recipe : craftThisItem) {
                    if(recipe.tech != null && recipe.tech.itemStringID != null) {
                        String techID = recipe.tech.itemStringID;
                        if(techID.equals("workstation")) {
                            techID = "workstationduo";
                        } else if(techID.equals("demonicworkstation")) {
                            techID = "demonicworkstationduo";
                        }
                        Item techItem = ItemRegistry.getItem(techID);
                        if(techItem != null && !ingredients.contains(techItem)) {
                            ingredients.add(techItem);
                        }
                    }
                }
                for (Recipe recipe : craftThisItem) {
                    for (Ingredient ingredient : recipe.ingredients) {
                        if(ingredient.isGlobalIngredient()) {
                            for (Integer registeredItemID : ingredient.getGlobalIngredient().getRegisteredItemIDs()) {
                                Item globalIngredient = ItemRegistry.getItem(registeredItemID);
                                if (!ingredients.contains(globalIngredient)) {
                                    ingredients.add(globalIngredient);
                                }

                            }
                        } else if(!ingredients.contains(ingredient.getDisplayItem(i -> true))) {
                            ingredients.add(ingredient.getDisplayItem(i -> true));
                        }
                    }
                }
                if(!ingredients.isEmpty()) {
                    itemContent.addComponent(new FormLocalLabel(
                            "ui", "ingredients",
                            new FontOptions(18), -1, 0, currentY
                    ));

                    currentY += 20;

                    rows = (int) Math.ceil(ingredients.size() / 19F);
                    height = 16 * 2 + rows * 36;
                    FormItemList ingredientsList;
                    itemContent.addComponent(ingredientsList = new FormItemList(mainForm, 0, currentY, form.getWidth(), height));
                    ingredientsList.setItems(ingredients);

                    currentY += height + 20;

                }
            }

            List<Integer> mobs = itemDroppedByMobs.get(itemID);
            List<Integer> journal = itemFoundInJournal.get(itemID);
            boolean findMobs = mobs == null;
            boolean findJournal = journal == null;
            if (findMobs || findJournal) {
                if (findMobs) mobs = new ArrayList<>();
                if (findJournal) journal = new ArrayList<>();
                for (JournalEntry journalEntry : QuickRecipesMenu.journalEntriesByProgression()) {
                    if (findMobs) {
                        for (JournalEntry.MobJournalData mobData : journalEntry.mobsData) {
                            int mobID = mobData.mob.getID();
                            if (!mobs.contains(mobID)) {
                                boolean dropsItem = StreamSupport.stream(mobData.itemDrops.getItems().spliterator(), false).anyMatch(mobItem -> mobItem.getID() == itemID);
                                if (dropsItem) {
                                    mobs.add(mobID);
                                }
                            }
                        }
                    }

                    if (findJournal)
                        if ((journalEntry.biomeLoot != null && StreamSupport.stream(journalEntry.biomeLoot.getItems().spliterator(), false).anyMatch(mobItem -> mobItem.getID() == itemID)) || (journalEntry.treasuresData != null && StreamSupport.stream(journalEntry.treasuresData.getItems().spliterator(), false).anyMatch(mobItem -> mobItem.getID() == itemID))) {
                            journal.add(journalEntry.getID());
                        }
                }
                if (findMobs) itemDroppedByMobs.put(itemID, mobs);
                if (findJournal) itemFoundInJournal.put(itemID, journal);
            }

            if (!mobs.isEmpty()) {
                itemContent.addComponent(new FormLocalLabel(
                        "ui", "droppedby",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(mobs.size() / 19F);
                int height = 16 * 2 + rows * 36;
                CustomFormMobList mobList;
                itemContent.addComponent(mobList = new CustomFormMobList(mainForm, 0, currentY, form.getWidth(), height));
                mobList.setMobs(mobs.stream().map(i -> MobRegistry.getMob(i, null)).collect(Collectors.toList()));

                currentY += height + 20;
            }

            if (!journal.isEmpty()) {
                itemContent.addComponent(new FormLocalLabel(
                        "ui", "foundin",
                        new FontOptions(18), -1, 0, currentY
                ));

                currentY += 20;

                int rows = (int) Math.ceil(journal.size() / 19F);
                int height = 16 * 2 + rows * 36;
                FormLevelList levelList;
                itemContent.addComponent(levelList = new FormLevelList(mainForm,0, currentY, form.getWidth(), height) {
                });
                levelList.setLevels(journal.stream().map(JournalRegistry::getJournalEntry).collect(Collectors.toList()));

                currentY += height + 20;
            }


            itemContent.setContentBox(new Rectangle(0, 0, form.getWidth(), currentY));
        }
    }

    public static void showItem(MenuContainerForm<?> mainForm, int itemID) {
        SingleItemEntry.itemID = itemID;
        MenuContainerForm.actualEntry = new SingleItemEntry();
        MenuContainerForm.mainForm.updateContent();
        mainForm.updateEntries();
    }
}
