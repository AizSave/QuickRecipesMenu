package quickrecipesmenu.menu;

import necesse.engine.Settings;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.network.client.Client;
import necesse.engine.window.GameWindow;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.GameResources;
import necesse.gfx.forms.Form;
import necesse.gfx.forms.components.FormBreakLine;
import necesse.gfx.forms.components.FormComponentList;
import necesse.gfx.forms.components.FormContentBox;
import necesse.gfx.forms.components.FormTextButton;
import necesse.gfx.forms.components.localComponents.FormLocalTextButton;
import necesse.gfx.forms.presets.containerComponent.ContainerFormSwitcher;
import necesse.gfx.gameFont.FontManager;
import necesse.gfx.gameFont.FontOptions;
import necesse.gfx.shader.FormShader;
import quickrecipesmenu.menu.entries.MenuEntry;
import quickrecipesmenu.menu.entries.list.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

public class MenuContainerForm<T extends MenuContainer> extends ContainerFormSwitcher<T> {
    public Client client;

    private final Form principalForm;

    public static final MenuEntry[] menuEntries = new MenuEntry[]{
            new ItemsEntry(),
            new RecipesEntry(),
            new MobsEntry(),
            new LevelsEntry()
    };

    public static MenuEntry actualEntry = menuEntries[0];
    public FormContentBox entries;
    public FormContentBox entryContent;

    public static MenuContainerForm<? extends MenuContainer> mainForm;

    public MenuContainerForm(Client client, final T container) {
        super(client, container);
        mainForm = this;

        this.client = client;

        FormComponentList formComponents = this.addComponent(new FormComponentList());
        this.principalForm = formComponents.addComponent(new Form(925, 500));

        entries = this.principalForm.addComponent(new FormContentBox(0, 10, 190, this.principalForm.getHeight() - 75));

        FormBreakLine middleVerticalLine = this.principalForm.addComponent(new FormBreakLine(FormBreakLine.ALIGN_BEGINNING, entries.getWidth() + 10, entries.getY(), this.principalForm.getHeight() - 55, false));
        middleVerticalLine.color = Settings.UI.activeTextColor;

        entryContent = this.principalForm.addComponent(new FormContentBox(entries.getWidth() + 20, 10, 925 - entries.getWidth() - 20, this.principalForm.getHeight() - 60));

        this.principalForm.addComponent(new FormLocalTextButton("ui", "closebutton", 4, this.principalForm.getHeight() - 40, this.principalForm.getWidth() - 8)).onClicked((e) -> client.closeContainer(true));
        this.makeCurrent(formComponents);

        updateEntries();

        updateContent();
    }

    public void updateEntries() {
        entries.clearComponents();

        ArrayList<MenuEntry> showEntries = Arrays.stream(menuEntries).collect(Collectors.toCollection(ArrayList::new));
        if(showEntries.stream().noneMatch(entry -> Objects.equals(entry.name, actualEntry.name))) {
            showEntries.add(actualEntry);
        }

        for (int i = 0; i < showEntries.size(); i++) {
            MenuEntry menuEntry = showEntries.get(i);
            entries.addComponent((new FormTextButton(menuEntry.getDisplayName(), 6, 6 + i * 36, 190 - 12) {
                @Override
                public void draw(TickManager tickManager, PlayerMob perspective, Rectangle renderBox) {
                    Rectangle contentRect = this.size.getContentRectangle(this.getWidth());
                    FormShader.FormShaderState textState = GameResources.formShader.startState(new Point(this.getX(), this.getY()), new Rectangle(contentRect.x, contentRect.y, contentRect.width, contentRect.height));

                    try {
                        FontOptions fontOptions = this.size.getFontOptions().color(this.getTextColor());
                        if (!Objects.equals(actualEntry.name, menuEntry.name)) {
                            if (this.isHovering()) {
                                fontOptions.alpha(204);
                            } else {
                                fontOptions.alpha(153);
                            }
                        }
                        String drawText = this.getDrawText();
                        int drawX = this.getWidth() / 2 - FontManager.bit.getWidthCeil(drawText, fontOptions) / 2;
                        FontManager.bit.drawString((float) drawX, (float) (this.size.fontDrawOffset), drawText, fontOptions);
                    } finally {
                        textState.end();
                    }

                    if (this.isHovering()) {
                        this.addTooltips(perspective);
                    }
                }
            }).onClicked((e) -> {
                actualEntry = menuEntry;
                updateContent();
            }));
        }

        entries.setContentBox(new Rectangle(entries.getX(), entries.getY(), entries.getWidth(), 12 + showEntries.size() * 36));
    }

    public void updateContent() {
        entryContent.clearComponents();
        actualEntry.client = client;
        actualEntry.updateContent(this, entryContent);
    }

    public void onWindowResized(GameWindow window) {
        super.onWindowResized(window);
        this.principalForm.setPosMiddle(window.getHudWidth() / 2, window.getHudHeight() / 2);
    }

    public boolean shouldOpenInventory() {
        return false;
    }

    public boolean shouldShowToolbar() {
        return false;
    }

}
