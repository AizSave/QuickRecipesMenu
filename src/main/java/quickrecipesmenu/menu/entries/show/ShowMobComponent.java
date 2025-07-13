package quickrecipesmenu.menu.entries.show;

import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.input.InputEvent;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.registries.MobRegistry;
import necesse.engine.util.GameBlackboard;
import necesse.engine.window.GameWindow;
import necesse.engine.window.WindowManager;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.GameBackground;
import necesse.gfx.forms.components.FormContentBox;
import necesse.gfx.gameTexture.GameTexture;
import necesse.gfx.gameTooltips.GameTooltipManager;
import necesse.gfx.gameTooltips.ListGameTooltips;
import necesse.gfx.gameTooltips.TooltipLocation;
import necesse.inventory.item.Item;

import java.awt.*;

public class ShowMobComponent extends FormContentBox {
    public int mobID;

    public ShowMobComponent(int x, int y, int mobID) {
        super(x, y, 32, 32);
        this.mobID = mobID;
    }

    @Override
    public void draw(TickManager tickManager, PlayerMob perspective, Rectangle renderBox) {
        GameTexture.fromFile("mobs/icons/" + MobRegistry.getMobStringID(mobID)).initDraw().draw(this.getX(), this.getY());
    }
}
