package quickrecipesmenu.menu.lists;

import necesse.engine.Settings;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.input.InputEvent;
import necesse.engine.input.controller.ControllerEvent;
import necesse.engine.input.controller.ControllerInput;
import necesse.engine.localization.message.GameMessage;
import necesse.engine.localization.message.StaticMessage;
import necesse.engine.window.GameWindow;
import necesse.engine.window.WindowManager;
import necesse.entity.mobs.Mob;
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
import quickrecipesmenu.menu.MenuContainerForm;
import quickrecipesmenu.menu.entries.single.SingleItemEntry;
import quickrecipesmenu.menu.entries.single.SingleMobEntry;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.stream.Collectors;

public class CustomFormMobList extends FormGeneralGridList<CustomFormMobList.MobGrid> {
    public MenuContainerForm<?> mainForm;

    public CustomFormMobList(MenuContainerForm<?> mainForm, int x, int y, int width, int height) {
        super(x, y, width, height, 36, 36);
        this.mainForm = mainForm;
    }

    public void setMobs(Collection<Mob> journalEntries) {
        this.elements = new ArrayList<>();
        if (journalEntries != null) {
            this.elements.addAll(journalEntries.stream().map(MobGrid::new).collect(Collectors.toList()));
        }

        this.limitMaxScroll();
    }

    public void onMobClicked(Mob mob, InputEvent event) {
        SingleMobEntry.showMob(mainForm, mob.getID());
        playTickSound();
        ControllerInput.submitNextRefreshFocusEvent();
    }

    public void addTooltips(Mob mob, ListGameTooltips tooltips) {
    }

    public GameMessage getEmptyMessage() {
        return new StaticMessage("Nothing");
    }

    public class MobGrid extends FormListGridElement<CustomFormMobList> {
        public final Mob mob;

        public MobGrid(Mob mob) {
            this.mob = mob;
        }

        protected void draw(CustomFormMobList parent, TickManager tickManager, PlayerMob perspective, int elementIndex) {
            Color color = Settings.UI.activeElementColor;
            if (this.isMouseOver(parent)) {
                color = Settings.UI.highlightElementColor;
                GameWindow window = WindowManager.getWindow();
                if (!window.isKeyDown(-100) && !window.isKeyDown(-99)) {
                    ListGameTooltips tooltips = new ListGameTooltips(new StringTooltips(mob.getDisplayName(), GameColor.ITEM_NORMAL));
                    CustomFormMobList.this.addTooltips(this.mob, tooltips);
                    GameTooltipManager.addTooltip(tooltips, GameBackground.getItemTooltipBackground(), TooltipLocation.FORM_FOCUS);
                }
            }

            GameTexture slotTexture = this.isMouseOver(parent) ? Settings.UI.inventoryslot_small.highlighted : Settings.UI.inventoryslot_small.active;
            slotTexture.initDraw().color(color).draw(2, 2);
            GameTexture.fromFile("mobs/icons/" + mob.getStringID()).initDraw().draw(2, 2);
        }

        protected void onClick(CustomFormMobList parent, int elementIndex, InputEvent event, PlayerMob perspective) {
            CustomFormMobList.this.onMobClicked(this.mob, event);
        }

        protected void onControllerEvent(CustomFormMobList parent, int elementIndex, ControllerEvent event, TickManager tickManager, PlayerMob perspective) {
            if (event.getState() == ControllerInput.MENU_SELECT) {
                CustomFormMobList.this.onMobClicked(this.mob, InputEvent.ControllerButtonEvent(event, tickManager));
                event.use();
            }
        }
    }

    @Override
    protected void drawScrollButtons(TickManager tickManager) {
        HoverStateTextures buttonTextures = Settings.UI.button_navigate_vertical;
        if(this.isHoveringTop) {
            GameTexture topTexture = buttonTextures.highlighted;
            Color topColor = Settings.UI.highlightElementColor;
            topTexture.initDraw().color(topColor).draw(this.getX() + this.width / 2 - topTexture.getWidth() / 2, this.getY() + 3);
        }
        if(this.isHoveringBot) {
            GameTexture botTexture = buttonTextures.highlighted;
            Color botColor = Settings.UI.highlightElementColor;
            botTexture.initDraw().color(botColor).mirrorY().draw(this.getX() + this.width / 2 - botTexture.getWidth() / 2, this.getY() + this.height - 3 - botTexture.getHeight());
        }
    }
}
