package quickrecipesmenu.menu.lists;

import necesse.engine.Settings;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.input.InputEvent;
import necesse.engine.input.controller.ControllerInput;
import necesse.engine.network.client.Client;
import necesse.gfx.forms.components.lists.FormIngredientRecipeList;
import necesse.gfx.gameTexture.GameTexture;
import necesse.gfx.ui.HoverStateTextures;
import necesse.inventory.recipe.Recipe;
import quickrecipesmenu.menu.MenuContainerForm;
import quickrecipesmenu.menu.entries.single.SingleItemEntry;

import java.awt.*;

public class CustomFormIngredientRecipeList extends FormIngredientRecipeList {
    public MenuContainerForm<?> mainForm;

    public CustomFormIngredientRecipeList(MenuContainerForm<?> mainForm, int x, int y, int width, int height, Client client) {
        super(x, y, width, height, client);
        this.mainForm = mainForm;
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

    @Override
    public void onRecipeClicked(Recipe recipe, InputEvent event) {
        SingleItemEntry.showItem(mainForm, recipe.resultID);
        playTickSound();
        ControllerInput.submitNextRefreshFocusEvent();
    }
}
