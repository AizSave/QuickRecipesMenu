package quickrecipesmenu.ui;

import necesse.entity.mobs.PlayerMob;
import necesse.gfx.forms.components.FormCustomButton;
import quickrecipesmenu.QuickRecipesMenu;

import java.awt.*;

public class RecipesUIFormButton extends FormCustomButton {

    public RecipesUIFormButton(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    @Override
    public void draw(Color color, int x, int y, PlayerMob playerMob) {
        QuickRecipesMenu.QUICK_RECIPES_BOOK.initDraw().brightness(isHovering() ? 0.9F : 1).draw( 2, 2);
    }
}
