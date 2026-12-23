import com.google.gson.JsonObject;
import dev.golem.harness.api.Client;
import dev.golem.harness.api.Expect;
import dev.golem.harness.api.Runs;
import dev.golem.harness.api.Scenario;

/**
 * NTM: Space issue 13: planets are 320 tall from y 0. Run once on a build with 256-tall planets (saves a Duna marker in
 * world gh13_tall), then on the 320 build: the old chunks keep their blocks, take sky light above y 256 and build to 319.
 */
@Runs(manual = "runs twice: on a build with 256-tall planets, then on this one")
public class Gh13TallPlanets implements Scenario {

    private static final String WORLD = "gh13_tall";

    @Override
    public void run(Client c) throws Exception {
        c.useWorld(WORLD, "flat");
        c.cmd("execute in ntmspace:duna run tp @s 0.5 250 0.5");
        c.waitTicks(100);
        Expect.that(c.status().get("dimension").getAsString().equals("ntmspace:duna"), "player is on Duna");

        if (!c.block(0, 255, 0).get("block").getAsString().equals("minecraft:gold_block")) {
            c.cmd("setblock 0 255 0 minecraft:gold_block");
            c.cmd("setblock 0 254 0 minecraft:glass");
            c.waitTicks(10);
            Expect.block(c, 0, 255, 0, "minecraft:gold_block");
            c.cmd("setblock 0 300 0 minecraft:diamond_block");
            c.waitTicks(10);
            boolean tall = c.block(0, 300, 0).get("block").getAsString().equals("minecraft:diamond_block");
            Expect.that(!tall, "the first run needs the 256-tall build");
            c.cmd("save-all flush");
            c.waitTicks(40);
            c.leaveWorld(60_000L);
            System.out.println("[Gh13] marker saved in a 256-tall world; rerun on the 320 build");
            return;
        }

        c.markLog();
        Expect.block(c, 0, 254, 0, "minecraft:glass");
        Expect.that(!c.block(8, 40, 8).get("block").getAsString().equals("minecraft:air"), "old terrain kept at y 40");

        JsonObject high = query(c, 4, 290, 4, true);
        System.out.println("[Gh13] server light at y 290 above old chunk: " + high.get("light") + ", y 260: "
                + query(c, 4, 260, 4, true).get("light"));
        Expect.that(high.get("light").getAsInt() == 15, "sky light 15 at y 290 over an old chunk");
        Expect.that(query(c, 4, 290, 4, false).get("light").getAsInt() == 15, "client sky light 15 at y 290");

        c.cmd("setblock 0 300 0 minecraft:diamond_block");
        c.cmd("setblock 6 319 6 minecraft:emerald_block");
        c.waitTicks(30);
        Expect.block(c, 0, 300, 0, "minecraft:diamond_block");
        Expect.block(c, 6, 319, 6, "minecraft:emerald_block");
        Expect.that(query(c, 0, 301, 0, true).get("light").getAsInt() == 15, "sky light 15 on top of the y 300 block");

        c.cmd("fill 2 295 2 5 295 5 minecraft:glass");
        c.teleport(3.5, 296, 3.5);
        c.lookAt(0.5, 300.5, 0.5);
        c.waitTicks(40);
        c.screenshot("01-blocks-above-256");
        Expect.logCleanSinceMark(c, "(?i)(exception|\\[ERROR\\]|wrong size|heightmap).*");
        System.out.println("[Gh13] PASS");
    }

    private static JsonObject query(Client c, int x, int y, int z, boolean server) {
        JsonObject params = new JsonObject();
        params.addProperty("x", x);
        params.addProperty("y", y);
        params.addProperty("z", z);
        params.addProperty("server", server);
        return c.query("block", params);
    }
}
