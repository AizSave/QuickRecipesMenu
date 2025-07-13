package quickrecipesmenu.ui;

import necesse.engine.GlobalData;
import necesse.engine.network.client.Client;
import necesse.engine.state.MainGame;
import necesse.gfx.forms.Form;
import necesse.gfx.forms.MainGameFormManager;
import quickrecipesmenu.ModChecking;
import quickrecipesmenu.menu.MenuPacket;

public class RecipesUIManager {
    public static Form recipesUIForm = null;

    public static void setup(MainGameFormManager mainGameFormManager) {
        recipesUIForm = mainGameFormManager.addComponent(new Form("recipesbookui", 68, 68));
        updatePosition(mainGameFormManager);
        recipesUIForm.addComponent(
                new RecipesUIFormButton(0, 0, recipesUIForm.getWidth(), recipesUIForm.getHeight())
                        .onClicked(c -> {
                            Client client = ((MainGame) GlobalData.getCurrentState()).getClient();
                            client.network.sendPacket(new MenuPacket());
                        })
        );
    }

    public static void updatePosition(MainGameFormManager mainGameFormManager) {
        recipesUIForm.setPosition(
                mainGameFormManager.crafting.getX() + mainGameFormManager.crafting.getWidth() + 11 + ((ModChecking.checkRPGClasses() || ModChecking.checkRPGMod()) ? 11 + 6 : 0),
                mainGameFormManager.crafting.getY() + mainGameFormManager.crafting.getHeight() - recipesUIForm.getHeight() - (ModChecking.checkRPGMod() ? 11 + 68 : 0)
        );
    }
}
