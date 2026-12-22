import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.golem.harness.api.Client;
import dev.golem.harness.api.Expect;
import dev.golem.harness.api.Fixtures;
import dev.golem.harness.api.Scenario;

/**
 * HBM's anti-satellite platform over the Mun: held, it shows its red orbit line (asat-held); launched, the client's sky
 * holds it at 100 km and a red point passes overhead in some of the asat-sky shots, in none of the asat-gone ones. The
 * inventory opens with the platform in it (asat-inventory).
 */
public final class X5911Asat implements Scenario {

    private static final int Y = 200;
    private static final int FREQ = 5911;

    @Override
    public void run(Client c) throws Exception {
        c.waitInWorld(120_000L);
        c.markLog();
        c.cmd("gamemode creative");
        c.cmd("ntmwar invasion stop mun");
        c.cmd("ntmspace tp mun");
        c.waitTicks(40);
        c.teleport(0.5, Y + 1, 0.5);
        c.waitTicks(10);
        Fixtures.platform(c, 0, Y, 0, 4, "minecraft:smooth_stone");
        c.cmd("ntmspace skytime night");
        Fixtures.giveOnly(c, "hbm:satellite_asat", 1);
        c.setOption("hide_gui", "true");
        c.look(0, -60);
        c.waitTicks(10);
        c.screenshot("asat-held");
        c.setOption("hide_gui", "false");
        c.key("e");
        c.waitTicks(10);
        c.screenshot("asat-inventory");
        c.key("escape");
        c.waitTicks(5);

        Expect.that(!inSky(c), "no platform on " + FREQ + " before the launch");
        c.cmd("ntmsatellites orbit " + FREQ);
        c.waitTicks(20);
        c.cmd("clear");
        Expect.that(inSky(c), "the client's sky holds the platform on " + FREQ);
        lap(c, "asat-sky");
        c.cmd("ntmsatellites descend " + FREQ);
        c.waitTicks(20);
        Expect.that(!inSky(c), "a platform brought down leaves the client's sky");
        lap(c, "asat-gone");
        Expect.logCleanSinceMark(c, "(?i)(exception|error).*(ntmspace|golem|hbm)");
    }

    private static boolean inSky(Client c) throws Exception {
        for (JsonElement e : c.query("ntmspace_sky", new JsonObject()).getAsJsonArray("satellites")) {
            JsonObject sat = e.getAsJsonObject();
            if (sat.get("freq").getAsInt() == FREQ && sat.get("type").getAsString().equals("asat")
                    && Math.abs(sat.get("altitude").getAsFloat() - 100F) < 1e-3) return true;
        }
        return false;
    }

    /** The platform laps the sky in 30 seconds: straight up, one shot every two seconds catches its pass. */
    private static void lap(Client c, String name) throws Exception {
        c.setOption("hide_gui", "true");
        c.look(0, -90);
        c.waitTicks(5);
        for (int i = 0; i < 16; i++) {
            c.screenshot(name + "-" + i);
            c.waitTicks(40);
        }
        c.setOption("hide_gui", "false");
    }
}
