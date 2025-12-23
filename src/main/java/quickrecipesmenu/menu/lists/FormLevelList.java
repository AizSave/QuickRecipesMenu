package quickrecipesmenu.menu.lists;

import necesse.engine.Settings;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.input.InputEvent;
import necesse.engine.input.controller.ControllerEvent;
import necesse.engine.input.controller.ControllerInput;
import necesse.engine.journal.JournalEntry;
import necesse.engine.localization.message.GameMessage;
import necesse.engine.localization.message.StaticMessage;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.registries.JournalRegistry;
import necesse.engine.util.LevelIdentifier;
import necesse.engine.window.GameWindow;
import necesse.engine.window.WindowManager;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.GameBackground;
import necesse.gfx.GameColor;
import necesse.gfx.forms.components.lists.FormGeneralGridList;
import necesse.gfx.forms.components.lists.FormListGridElement;
import necesse.gfx.gameTexture.GameTexture;
import necesse.gfx.gameTooltips.GameTooltipManager;
import necesse.gfx.gameTooltips.ListGameTooltips;
import necesse.gfx.gameTooltips.StringTooltips;
import necesse.gfx.gameTooltips.TooltipLocation;
import necesse.gfx.ui.HoverStateTextures;
import necesse.inventory.item.Item;
import quickrecipesmenu.menu.MenuContainerForm;
import quickrecipesmenu.menu.entries.single.SingleLevelEntry;

import java.awt.*;
import java.util.*;
import java.util.stream.Collectors;

public class FormLevelList extends FormGeneralGridList<FormLevelList.JournalEntryGrid> {
    public MenuContainerForm<?> mainForm;

    public static Map<String, String> otherLevelTextures = new HashMap<>();

    static {
        otherLevelTextures.put("temple", "items/templeentrance");
    }

    public FormLevelList(MenuContainerForm<?> mainForm, int x, int y, int width, int height) {
        super(x, y, width, height, 36, 36);
        this.mainForm = mainForm;
    }

    public void setLevels(Collection<JournalEntry> journalEntries) {
        this.elements = new ArrayList<>();
        if (journalEntries != null) {
            this.elements.addAll(journalEntries.stream().map(JournalEntryGrid::new).collect(Collectors.toList()));
        }

        this.limitMaxScroll();
    }

    public void onLevelClicked(JournalEntry journalEntry, InputEvent event) {
        SingleLevelEntry.showLevel(mainForm, journalEntry.getID());
        playTickSound();
        ControllerInput.submitNextRefreshFocusEvent();
    }

    public void addTooltips(JournalEntry journalEntry, ListGameTooltips tooltips) {
    }

    public GameMessage getEmptyMessage() {
        return new StaticMessage("Nothing");
    }

    public class JournalEntryGrid extends FormListGridElement<FormLevelList> {
        public final JournalEntry journalEntry;

        public JournalEntryGrid(JournalEntry journalEntry) {
            this.journalEntry = journalEntry;
        }

        protected void draw(FormLevelList parent, TickManager tickManager, PlayerMob perspective, int elementIndex) {
            Color color = Settings.UI.activeElementColor;
            if (this.isMouseOver(parent)) {
                color = Settings.UI.highlightElementColor;
                GameWindow window = WindowManager.getWindow();
                if (!window.isKeyDown(-100) && !window.isKeyDown(-99)) {
                    ListGameTooltips tooltips = new ListGameTooltips(new StringTooltips(journalEntry.getLocalization().translate(), GameColor.ITEM_NORMAL));
                    FormLevelList.this.addTooltips(this.journalEntry, tooltips);
                    GameTooltipManager.addTooltip(tooltips, GameBackground.getItemTooltipBackground(), TooltipLocation.FORM_FOCUS);
                }
            }

            GameTexture slotTexture = this.isMouseOver(parent) ? Settings.UI.inventoryslot_small.highlighted : Settings.UI.inventoryslot_small.active;
            slotTexture.initDraw().color(color).draw(2, 2);

            if (Objects.equals(journalEntry.getStringID(), "plainssurface")) {
                GameTexture.fromFile("biomes/plains").initDraw().draw(2, 2);
                return;
            }

            if (journalEntry.incursionBiome != null) {
                journalEntry.incursionBiome.getTabletSprite().initDraw().draw(2, 2);
            } else if (journalEntry.biome != null) {
                if (journalEntry.levelIdentifier == LevelIdentifier.SURFACE_IDENTIFIER) {
                    GameTexture.fromFile(otherLevelTextures.getOrDefault(journalEntry.getStringID(), "biomes/" + journalEntry.biome.getStringID())).initDraw().draw(2, 2);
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

        protected void onClick(FormLevelList parent, int elementIndex, InputEvent event, PlayerMob perspective) {
            FormLevelList.this.onLevelClicked(this.journalEntry, event);
        }

        protected void onControllerEvent(FormLevelList parent, int elementIndex, ControllerEvent event, TickManager tickManager, PlayerMob perspective) {
            if (event.getState() == ControllerInput.MENU_SELECT) {
                FormLevelList.this.onLevelClicked(this.journalEntry, InputEvent.ControllerButtonEvent(event, tickManager));
                event.use();
            }
        }
    }

    @Override
    protected void drawScrollButtons(TickManager tickManager) {
        HoverStateTextures buttonTextures = Settings.UI.button_navigate_vertical;
        if (this.isHoveringTop) {
            GameTexture topTexture = buttonTextures.highlighted;
            Color topColor = Settings.UI.highlightElementColor;
            topTexture.initDraw().color(topColor).draw(this.getX() + this.width / 2 - topTexture.getWidth() / 2, this.getY() + 3);
        }
        if (this.isHoveringBot) {
            GameTexture botTexture = buttonTextures.highlighted;
            Color botColor = Settings.UI.highlightElementColor;
            botTexture.initDraw().color(botColor).mirrorY().draw(this.getX() + this.width / 2 - botTexture.getWidth() / 2, this.getY() + this.height - 3 - botTexture.getHeight());
        }
    }
}
