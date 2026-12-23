package com.katanacombat.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;

/** Запускает настоящую игру и снимает катану и ножны. */
public class KatanaClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            world.getServer().runCommand("time set noon");

            // катана на панели, но не в руке: на поясе катана в ножнах
            world.getServer().runCommand("item replace entity @a hotbar.1 with katana_combat:samurai_katana");
            shot(context, "worn", CameraType.THIRD_PERSON_BACK);

            // обнажённая катана в руке: на поясе пустые ножны
            world.getServer().runCommand("item replace entity @a hotbar.0 with katana_combat:samurai_katana[katana_combat:drawn=true]");
            shot(context, "drawn_back", CameraType.THIRD_PERSON_BACK);
            shot(context, "drawn_front", CameraType.THIRD_PERSON_FRONT);
            shot(context, "drawn_first", CameraType.FIRST_PERSON);
        }
    }

    private static void shot(ClientGameTestContext context, String name, CameraType camera) {
        context.runOnClient(client -> client.options.setCameraType(camera));
        context.waitTicks(40);
        context.takeScreenshot(name);
    }
}
