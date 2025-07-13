package quickrecipesmenu.menu.entries.show;

import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.input.InputEvent;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.util.GameBlackboard;
import necesse.engine.window.GameWindow;
import necesse.engine.window.WindowManager;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.GameBackground;
import necesse.gfx.forms.components.FormContentBox;
import necesse.gfx.gameTooltips.GameTooltipManager;
import necesse.gfx.gameTooltips.ListGameTooltips;
import necesse.gfx.gameTooltips.TooltipLocation;
import necesse.inventory.item.Item;

import java.awt.*;

public class ShowItemComponent extends FormContentBox {
    public boolean isHovering;
    public int itemID;

    public ShowItemComponent(int x, int y, int itemID) {
        super(x, y, 32, 32);
        this.itemID = itemID;
    }

    @Override
    public void draw(TickManager tickManager, PlayerMob perspective, Rectangle renderBox) {
        Item item = ItemRegistry.getItem(itemID);

        if (isHovering) {
            GameWindow window = WindowManager.getWindow();
            if (!window.isKeyDown(-100) && !window.isKeyDown(-99)) {
                ListGameTooltips tooltips = new ListGameTooltips(item.getDefaultItem(perspective, 1).getTooltip(perspective, new GameBlackboard()));
                GameTooltipManager.addTooltip(tooltips, GameBackground.getItemTooltipBackground(), TooltipLocation.FORM_FOCUS);
            }
        }
        item.getDefaultItem(perspective, 1).draw(perspective, this.getX(), this.getY());
    }

    @Override
    public void handleInputEvent(InputEvent event, TickManager tickManager, PlayerMob perspective) {
        super.handleInputEvent(event, tickManager, perspective);
        isHovering = this.isMouseOver(event);
    }
}
