package com.katanacombat.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import org.lwjgl.glfw.GLFW;

/** Запускает настоящую игру и снимает катану и ножны. */
public class KatanaClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        // серверы сборки рисуют без видеокарты: маленькая дальность прорисовки, чтобы мир успел загрузиться
        context.runOnClient(client -> {
            client.options.renderDistance().set(3);
            client.options.simulationDistance().set(5);
        });
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            world.getServer().runCommand("time set noon");
            look(context, world, 0, 10);

            // катана на панели, но не в руке: на поясе катана в ножнах. Камера сбоку-сзади
            world.getServer().runCommand("item replace entity @a hotbar.1 with katana_combat:samurai_katana");
            look(context, world, 50, 10);
            shot(context, "1_worn_side", CameraType.THIRD_PERSON_BACK);

            // достаём клавишей R: проверяется и клавиша, и сетевой пакет
            look(context, world, 0, 10);
            world.getServer().runCommand("item replace entity @a hotbar.0 with katana_combat:samurai_katana");
            context.waitTicks(10);
            context.getInput().pressKey(GLFW.GLFW_KEY_R);
            context.waitTicks(20);
            shot(context, "2_drawn_first", CameraType.FIRST_PERSON);
            look(context, world, 50, 10);
            shot(context, "3_drawn_side", CameraType.THIRD_PERSON_BACK);
            look(context, world, -45, 10);
            shot(context, "4_drawn_front", CameraType.THIRD_PERSON_FRONT);

            // удар левой кнопкой: след должен быть только сейчас
            look(context, world, 0, 10);
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
            context.waitTicks(20);
            context.getInput().pressKey(options -> options.keyAttack);
            context.waitTicks(3);
            context.takeScreenshot("5_slash");
            context.waitTicks(40);

            // меню кузницы правой кнопкой
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
            look(context, world, 0, 45);
            world.getServer().runCommand("execute at @p run setblock ~ ~ ~1 katana_combat:basic_forge");
            context.waitTicks(20);
            context.getInput().pressKey(options -> options.keyUse);
            context.waitTicks(30);
            context.takeScreenshot("6_forge_menu");

            // босс и его катана. NoAI, чтобы стоял лицом к камере
            context.runOnClient(client -> client.setScreen(null));
            look(context, world, 180, 5);
            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
            world.getServer().runCommand("execute at @p run summon katana_combat:fallen_samurai ~ ~ ~-4 {NoAI:1b,Rotation:[0f,0f]}");
            context.waitTicks(60);
            context.takeScreenshot("7_boss");
            world.getServer().runCommand("execute at @p run tp @e[type=katana_combat:fallen_samurai] ~-1 ~ ~-4 -55 0");
            context.waitTicks(30);
            context.takeScreenshot("8_boss_side");
            world.getServer().runCommand("kill @e[type=katana_combat:fallen_samurai]");
            world.getServer().runCommand("item replace entity @a hotbar.0 with katana_combat:fallen_katana[katana_combat:drawn=true]");
            context.waitTicks(30);
            context.takeScreenshot("9_fallen_katana");
        }
    }

    private static void look(ClientGameTestContext context, TestSingleplayerContext world, int yaw, int pitch) {
        world.getServer().runCommand("execute as @a at @s run tp @s ~ ~ ~ " + yaw + " " + pitch);
        context.waitTicks(10);
    }

    private static void shot(ClientGameTestContext context, String name, CameraType camera) {
        context.runOnClient(client -> client.options.setCameraType(camera));
        context.waitTicks(40);
        context.takeScreenshot(name);
    }
}
