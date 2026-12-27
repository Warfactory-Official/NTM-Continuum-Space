import com.google.gson.JsonObject;
import dev.golem.harness.api.Client;
import dev.golem.harness.api.Expect;
import dev.golem.harness.api.Runs;
import dev.golem.harness.api.Scenario;

@Runs(tags = "weather")
public final class WeatherCycle implements Scenario {
    @Override
    public void run(Client c) throws Exception {
        c.useFlatWorld();
        c.waitInWorld(120_000L);
        c.cmd("execute in minecraft:overworld run tp @s 0.5 100 0.5");
        c.cmd("gamemode spectator");
        c.cmd("gamerule doWeatherCycle false");
        try {
            c.cmd("ntmspace weather clear 1");
            c.waitTicks(140);
            check(c, false);
            c.cmd("ntmspace weather thunder 1");
            c.waitTicks(140);
            check(c, true);
            c.cmd("gamerule doWeatherCycle true");
            c.waitTicks(140);
            check(c, false);
        } finally {
            c.cmd("gamerule doWeatherCycle true");
            c.cmd("weather clear");
        }
    }

    private static void check(Client c, boolean wet) throws Exception {
        var sky = c.query("ntmspace_sky", new JsonObject());
        for (String field : new String[]{"rain", "thunder"}) {
            float value = sky.get(field).getAsFloat();
            Expect.that(wet ? value > 0.9F : value == 0, field + " was " + value + ", expected wet=" + wet);
        }
    }
}
