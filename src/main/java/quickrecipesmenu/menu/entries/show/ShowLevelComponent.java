package quickrecipesmenu.menu.entries.show;

import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.input.InputEvent;
import necesse.engine.journal.JournalEntry;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.registries.JournalRegistry;
import necesse.engine.util.LevelIdentifier;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.forms.components.FormContentBox;
import necesse.gfx.gameTexture.GameTexture;
import necesse.inventory.item.Item;
import quickrecipesmenu.menu.lists.FormLevelList;

import java.awt.*;
import java.util.Objects;

public class ShowLevelComponent extends FormContentBox {
    public int journalEntryID;

    public ShowLevelComponent(int x, int y, int journalEntryID) {
        super(x, y, 32, 32);
        this.journalEntryID = journalEntryID;
    }

    @Override
    public void draw(TickManager tickManager, PlayerMob perspective, Rectangle renderBox) {
        JournalEntry journalEntry = JournalRegistry.getJournalEntry(journalEntryID);

        if(Objects.equals(journalEntry.getStringID(), "plainssurface")) {
            GameTexture.fromFile("biomes/plains").initDraw().draw(4, 4);
            return;
        }

        if (journalEntry.incursionBiome != null) {
            journalEntry.incursionBiome.getTabletSprite().initDraw().draw(2, 2);
        } else if (journalEntry.biome != null) {
            if (journalEntry.levelIdentifier == LevelIdentifier.SURFACE_IDENTIFIER) {
                GameTexture.fromFile(FormLevelList.otherLevelTextures.getOrDefault(journalEntry.getStringID(), "biomes/" + journalEntry.biome.getStringID())).initDraw().draw(2, 2);
            } else {
                GameTexture.fromFile("biomes/" + journalEntry.biome.getStringID()).initDraw().draw(2, 2);
                if (journalEntry.levelIdentifier == LevelIdentifier.CAVE_IDENTIFIER) {
                    Item item = ItemRegistry.getItem("ladderdown");
                    item.getItemSprite(item.getDefaultItem(perspective, 1), perspective).initDraw().draw(10, 8);
                } else if (journalEntry.levelIdentifier == LevelIdentifier.DEEP_CAVE_IDENTIFIER) {
                    Item item = ItemRegistry.getItem("deepladderdown");
                    item.getItemSprite(item.getDefaultItem(perspective, 1), perspective).initDraw().draw(10, 8);
                }
            }
        }
    }

    @Override
    public void handleInputEvent(InputEvent event, TickManager tickManager, PlayerMob perspective) {
        super.handleInputEvent(event, tickManager, perspective);
    }
}
