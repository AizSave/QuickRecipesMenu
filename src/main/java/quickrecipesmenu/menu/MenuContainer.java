package quickrecipesmenu.menu;

import necesse.engine.network.NetworkClient;
import necesse.inventory.container.Container;

public class MenuContainer extends Container {
    public MenuContainer(NetworkClient client, int uniqueSeed) {
        super(client, uniqueSeed);
    }
}