package net.jackcooper.shapeShifterCurseAddon.client.tutorial;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.jackcooper.shapeShifterCurseAddon.network.ChannelPackets;
import net.jackcooper.shapeShifterCurseAddon.tutorial.SpellTutorialManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.text.Text;
import net.onixary.shapeShifterCurseFabric.networking.BytePayload;

import java.util.UUID;

/** 等待世界、加载遮罩与其它界面就绪；断线即丢弃本连接的待播请求。 */
public final class SpellTutorialClient {
    private record Offer(ClientPlayNetworkHandler connection,UUID nonce,UUID world,boolean automatic) {}
    private static Offer pending;
    private static int delay;
    private SpellTutorialClient() {}
    public static void register() {
        ChannelPackets.registerClientReceiver(SpellTutorialManager.OFFER,(client,handler,buf,sender)->{
            if(buf.readableBytes()!=36)return;
            UUID nonce=buf.readUuid(),world=buf.readUuid();boolean automatic=buf.readBoolean();
            int[] glyphs={buf.readUnsignedByte(),buf.readUnsignedByte(),buf.readUnsignedByte()};
            for(int glyph:glyphs)if(glyph>=18)return;
            client.execute(()->{pending=new Offer(handler,nonce,world,automatic);delay=automatic?60:0;});
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->{pending=null;delay=0;});
        ClientTickEvents.END_CLIENT_TICK.register(client->{
            if(pending==null)return;
            if(client.getNetworkHandler()!=pending.connection){pending=null;return;}
            if(client.world==null||client.player==null||!client.player.isAlive()||client.getOverlay()!=null||client.currentScreen!=null)return;
            if(delay>0){delay--;return;}
            Offer shown=pending;pending=null;
            Runnable acknowledge=()->{
                // 客户端必须先注册 C2S 载荷类型，否则 canSend 恒为 false、回执永远发不出去
                BytePayload.registerC2S(SpellTutorialManager.ACTION);
                if(!valid(client,shown)||!ClientPlayNetworking.canSend(SpellTutorialManager.ACTION))return;
                var ack=PacketByteBufs.create();ack.writeByte(1);ack.writeUuid(shown.nonce);
                ChannelPackets.sendToServer(SpellTutorialManager.ACTION,ack);
            };
            if(shown.automatic){
                client.setScreen(new ConfirmScreen(confirmed->{
                    client.setScreen(null);
                    if(confirmed&&valid(client,shown))SpellTutorialWeb.open(client,acknowledge);
                    else acknowledge.run(); // 取消或关闭也视为已看过，避免每次进世界重复弹
                },Text.translatable("tutorial.ssc_addon.web.title"),Text.translatable("tutorial.ssc_addon.web.body"),
                        FormTutorialScreen.text("web.prompt.confirm"),FormTutorialScreen.text("web.prompt.cancel")));
            }else SpellTutorialWeb.open(client,acknowledge);
        });
    }
    private static boolean valid(MinecraftClient client,Offer offer){
        return client.getNetworkHandler()==offer.connection&&client.world!=null&&client.player!=null&&client.player.isAlive();
    }
    public static void replay() {
        MinecraftClient client=MinecraftClient.getInstance();
        BytePayload.registerC2S(SpellTutorialManager.ACTION);
        if(client.player==null||!ClientPlayNetworking.canSend(SpellTutorialManager.ACTION))return;
        client.player.closeHandledScreen();
        var packet=PacketByteBufs.create();packet.writeByte(0);ChannelPackets.sendToServer(SpellTutorialManager.ACTION,packet);
    }
}
