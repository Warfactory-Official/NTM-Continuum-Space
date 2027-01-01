import com.google.gson.JsonObject;
import dev.golem.harness.api.Client;
import dev.golem.harness.api.Expect;
import dev.golem.harness.api.Fixtures;
import dev.golem.harness.api.Scenario;

/**
 * HBM GitHub issue 305: ducts of a planet's own groundwater drew no arm to the groundwater pumps. Both pumps on Ike
 * (bromine), Tekto (CCL) and Earth (water) feed a barrel through ducts laid by hand, and the ducts show their arms.
 */
public final class Gh305PumpDucts implements Scenario {

    private static final int X = 400, Y = 56, Z = 400, G = Y + 5;

    @Override
    public void run(Client c) throws Exception {
        c.useFlatWorld();
        c.waitInWorld(180_000L);
        c.markLog();
        c.cmd("gamemode creative");
        body(c, "ntmspace:ike", "ntmspace:bromine");
        body(c, "ntmspace:tekto", "ntmspace:ccl");
        body(c, "minecraft:overworld", "minecraft:water");
        c.cmd("execute in minecraft:overworld run tp @s 0.5 101 0.5");
        Expect.logCleanSinceMark(c, "/(ERROR|FATAL)[]]|NullPointer|ClassCast|IllegalState");
        System.out.println("[Gh305] PASS on " + c.node());
    }

    private static void body(Client c, String dimension, String fluid) {
        c.cmd("execute in " + dimension + " run tp @s " + X + ".5 " + (G + 1) + " " + (Z + 5) + ".5");
        c.waitTicks(100);
        Expect.equal(dimension, c.status().get("dimension").getAsString(), "dimension");
        // Seal the sides against Tekto's flowing liquid and the roof against falling sand.
        c.cmd("fill " + (X - 8) + " " + (G - 1) + " " + (Z - 8) + " " + (X + 10) + " " + (G + 9) + " " + (Z + 10) + " minecraft:glass outline");
        c.cmd("fill " + (X - 7) + " " + G + " " + (Z - 7) + " " + (X + 9) + " " + (G + 8) + " " + (Z + 9) + " minecraft:air");
        c.cmd("fill " + (X - 7) + " " + Y + " " + (Z - 7) + " " + (X + 9) + " " + (G - 1) + " " + (Z + 9) + " minecraft:dirt");
        c.waitTicks(20);
        for (String pump : new String[] {"electric", "steam"}) pump(c, pump, fluid, dimension.substring(dimension.indexOf(':') + 1));
    }

    private static void pump(Client c, String kind, String fluid, String body) {
        String label = body + " " + kind;
        c.cmd("fill " + (X - 7) + " " + G + " " + (Z - 7) + " " + (X + 9) + " " + (G + 8) + " " + (Z + 9) + " minecraft:air");
        c.waitTicks(10);
        // placed as a player does: setblock leaves out the cells the ducts connect to
        Fixtures.giveOnly(c, "hbm:machine_pump_" + kind, 1);
        c.teleport(X + 0.5, G, Z + 4.5);
        c.waitTicks(3);
        c.lookAt(X + 0.5, G - 0.02, Z + 1.5);
        c.waitTicks(1);
        c.use(1);
        c.waitTicks(10);
        Expect.block(c, X, G, Z, "hbm:machine_pump_" + kind);
        for (int z = Z; z <= Z + 1; z++) {
            Fixtures.giveOnly(c, "hbm:fluid_duct_neo", 1);
            aim(c, z, G - 0.02);
            c.use(1);
            c.waitTicks(4);
            Fixtures.giveOnly(c, identifier(c, fluid), 1);
            aim(c, z, G + 0.5);
            c.use(1);
            c.waitTicks(4);
        }
        c.cmd("setblock " + (X + 2) + " " + G + " " + (Z + 2) + " hbm:barrel_tcalloy{tank:0,tank_type:\"" + fluid + "\",mode:0s}");
        for (int i = 0; i < 4; i++) {
            c.cmd("data merge block " + X + " " + G + " " + Z + (kind.equals("steam")
                    ? " {steam:1000,steam_type:\"hbm:steam\",lps:0}" : " {power:10000L}"));
            c.waitTicks(15);
        }
        c.hotbar(9);
        c.teleport(X + 5.5, G + 2.5, Z + 4.5);
        c.waitTicks(3);
        c.lookAt(X + 2.0, G + 0.5, Z + 0.5);
        c.waitTicks(10);
        c.screenshot(body + "-" + kind);
        String pump = nbt(c, X, Z), barrel = nbt(c, X + 2, Z + 2);
        JsonObject duct = c.block(X + 2, G, Z);
        System.out.println("[Gh305] " + label + " duct " + duct + "\n  pump " + pump + "\n  barrel " + barrel);
        Expect.that(pump.contains("\"" + fluid + "\""), label + " lifts " + fluid + ": " + pump);
        Expect.that(barrel.matches(".*[{,]tank:[1-9][0-9]*.*"), label + " fills the barrel: " + barrel);
        Expect.matches(".*\"?west\"?[:=]\"?true.*", duct.toString().replace(" ", ""), label + " duct arm to the pump");
        Expect.matches(".*\"?west\"?[:=]\"?false.*", c.block(X + 2, G, Z + 1).toString().replace(" ", ""),
                label + " duct beside the port keeps no arm");
    }

    private static String nbt(Client c, int x, int z) {
        JsonObject be = c.blockEntity(x, G, z);
        return be.has("nbt") && !be.get("nbt").isJsonNull() ? be.get("nbt").getAsString().replaceAll("\\s+", "") : "";
    }

    private static void aim(Client c, int z, double y) {
        c.teleport(X + 4.5, G, z + 0.5);
        c.waitTicks(3);
        c.lookAt(X + 2.5, y, z + 0.5);
        c.waitTicks(1);
    }

    private static String identifier(Client c, String fluid) {
        return c.node().startsWith("1.20.") ? "hbm:fluid_identifier{\"hbm:fluid\":\"" + fluid + "\"}"
                : "hbm:fluid_identifier[hbm:fluid=\"" + fluid + "\"]";
    }
}
