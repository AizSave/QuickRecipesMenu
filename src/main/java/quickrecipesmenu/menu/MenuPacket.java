package quickrecipesmenu.menu;

import necesse.engine.network.NetworkPacket;
import necesse.engine.network.Packet;
import necesse.engine.network.packet.PacketOpenContainer;
import necesse.engine.network.server.Server;
import necesse.engine.network.server.ServerClient;
import necesse.engine.registries.ContainerRegistry;
import quickrecipesmenu.QuickRecipesMenu;

public class MenuPacket extends Packet {
    public MenuPacket(byte[] data) {
        super(data);
    }

    public MenuPacket() {
    }

    public void processServer(NetworkPacket packet, Server server, ServerClient client) {
        if (client.checkHasRequestedSelf() && !client.isDead()) {
            client.checkSpawned();
            PacketOpenContainer p = new PacketOpenContainer(QuickRecipesMenu.MENU_CONTAINER);
            ContainerRegistry.openAndSendContainer(client, p);
        }
    }
}