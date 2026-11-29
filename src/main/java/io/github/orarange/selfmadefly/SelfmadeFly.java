package io.github.orarange.selfmadefly;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Abilities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

/**
 * サバイバルでも、クリエイティブと同じようにスペースを2回押して飛べるようにする。
 * G キー（設定の「操作」で変えられる）で、この機能のオン・オフを切り替える。
 * ゲーム（クライアント）の中だけで動く。サーバーに入れても何もしない（dist = CLIENT）。
 */
@Mod(value = SelfmadeFly.MOD_ID, dist = Dist.CLIENT)
public final class SelfmadeFly {
    public static final String MOD_ID = "selfmade_fly";

    /** 飛行のオン・オフ。LocalPlayerMixin（サーバーに送る「地面にいる」）からも読む */
    public static final FlightState STATE = new FlightState();

    /** 設定の「操作」に出る、この mod のキーのまとまり（名前は lang の key.category.selfmade_fly.main） */
    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    private static final KeyMapping TOGGLE = new KeyMapping(
            "key.selfmade_fly.toggle",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            CATEGORY);

    public SelfmadeFly(IEventBus modBus) {
        modBus.addListener(RegisterKeyMappingsEvent.class, event -> {
            event.registerCategory(CATEGORY);
            event.register(TOGGLE);
        });
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Pre.class, event -> tick());
    }

    /**
     * プレイヤーが動く前に、毎 tick 呼ばれる。
     * 「飛んでよい」の印は、サーバーが Player Abilities で送ってくる abilities.mayfly と同じものを使う
     * （NeoForge は代わりに属性を使うよう勧めているが、サーバーから送られてくる値と同じところを見るほうが分かりやすいため）。
     */
    @SuppressWarnings("deprecation")
    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            STATE.reset();
            // ワールドの外で押されたぶんは捨てる
            while (TOGGLE.consumeClick()) {
            }
            return;
        }

        while (TOGGLE.consumeClick()) {
            boolean on = STATE.toggle();
            player.displayClientMessage(Component.translatable(on ? "message.selfmade_fly.on" : "message.selfmade_fly.off"), true);
        }

        Abilities abilities = player.getAbilities();
        switch (STATE.tick(player.isCreative() || player.isSpectator(), abilities.mayfly)) {
            case GRANT -> abilities.mayfly = true;
            case REVOKE -> {
                abilities.mayfly = false;
                if (abilities.flying) {
                    abilities.flying = false;
                    // バニラが飛ぶのをやめたときと同じ知らせ（サーバーの「飛んでいる」は、もともと false のまま）
                    player.onUpdateAbilities();
                }
            }
            case NONE -> {
            }
        }
    }
}
