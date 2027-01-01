import com.google.gson.JsonObject;
import dev.golem.harness.api.Client;
import dev.golem.harness.api.Expect;
import dev.golem.harness.api.Fixtures;
import dev.golem.harness.api.Scenario;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;

/** Compare smooth stone at noon, sunset and under a roof with each renderer's native light map. */
public final class SpaceLightmapParity implements Scenario {

    private static final int Y = 200;
    private static final String[] BODIES = {"minmus", "duna", "moho", "mun"};
    private static final double TOLERANCE = 0.02;

    private record Lighting(double[] noon, double[] sunset, double shade) {}

    private static final Lighting MODERN = new Lighting(
            new double[]{156.750, 157.309, 156.750, 156.750},
            new double[]{91.580, 92.100, 91.580, 91.580}, 107.893);
    private static final Lighting V1_21_11 = new Lighting(
            new double[]{154.913, 155.445, 154.913, 154.913},
            new double[]{96.545, 96.989, 96.545, 96.545}, 108.657);
    private static final Lighting LEGACY = new Lighting(
            new double[]{155.977, 155.977, 155.977, 155.977},
            new double[]{113.567, 113.567, 113.567, 113.567}, 111.327);

    @Override
    public void run(Client c) throws Exception {
        c.waitInWorld(120_000L);
        c.cmd("gamemode creative");
        c.cmd("effect give @s minecraft:resistance 1000 255 true");
        c.query("ntmspace_sky", jsonOf("pin_ticks", 13_600));
        String hideGui = null;
        try {
            hideGui = c.setOption("hide_gui", "true");
            Lighting baseline = c.node().startsWith("26.") ? MODERN
                    : c.node().startsWith("1.21.11-") ? V1_21_11 : LEGACY;
            StringBuilder log = new StringBuilder();
            List<String> failures = new ArrayList<>();
            for (int b = 0; b < BODIES.length; b++) {
                String body = BODIES[b];
                double noon = Double.NaN;
                c.cmd("ntmspace tp " + body);
                c.waitTicks(40);
                Expect.equal("ntmspace:" + body, c.status().get("dimension").getAsString(), "dimension after tp " + body);
                c.teleport(0.5, Y + 1, 0.5);
                c.waitTicks(10);
                Fixtures.platform(c, 0, Y, 0, 12, "minecraft:smooth_stone");
                boolean roof = body.equals("mun");
                if (roof) c.cmd("fill 2 " + (Y + 3) + " -5 12 " + (Y + 3) + " 5 minecraft:stone");
                c.cmd("gamemode spectator");
                // the light engine and the chunk meshes settle (the first body's terrain is still lighting the platform)
                c.waitTicks(100);
                for (String phase : new String[] {"noon", "sunset"}) {
                    c.cmd("ntmspace skytime " + phase);
                    c.teleport(-4.5, Y + 6, 0.5);
                    c.look(0, 90);
                    c.waitTicks(30);
                    JsonObject sky = c.query("ntmspace_sky", new JsonObject());
                    double angle = sky.getAsJsonObject("astro").get("solar_angle").getAsDouble();
                    double target = phase.equals("noon") ? 0 : 0.245;
                    Expect.that(Math.abs(Math.IEEEremainder(angle - target, 1)) < 0.005,
                            body + " " + phase + " solar angle " + angle);
                    double luma = meanLuma(c.screenshot(body + "-" + phase + "-ground"));
                    String line = String.format(Locale.ROOT, "lightmap-luma %s %s-%s ground=%.3f", c.node(), body, phase, luma);
                    System.out.println(line);
                    log.append(line).append(System.lineSeparator());
                    boolean atNoon = phase.equals("noon");
                    double expected = atNoon ? baseline.noon[b] : baseline.sunset[b];
                    check(failures, body + " " + phase + " ground", luma, expected);
                    if (atNoon) {
                        noon = luma;
                    } else if (luma >= noon) {
                        failures.add(body + " sunset ground " + luma + " not darker than noon " + noon);
                    }
                    if (roof && phase.equals("noon")) {
                        c.teleport(3.5, Y + 1.0, 0.5); // eye 1.62 above the floor, under the roof
                        c.lookAt(7.5, Y + 1.0, 0.5);
                        c.waitTicks(30);
                        double shade = meanLuma(c.screenshot("mun-noon-shade"));
                        log.append(String.format(Locale.ROOT, "lightmap-luma %s mun-noon-shade=%.3f%n", c.node(), shade));
                        if (shade >= noon) failures.add("mun shade " + shade + " not darker than its ground " + noon);
                        check(failures, "mun noon shade", shade, baseline.shade);
                    }
                }
                c.cmd("gamemode creative");
                if (roof) c.cmd("fill 2 " + (Y + 3) + " -5 12 " + (Y + 3) + " 5 minecraft:air");
            }
            Files.writeString(c.screenshotDir().resolve("lightmap-luma.txt"), log.toString());
            Expect.that(failures.isEmpty(), "lit ground on " + c.node() + ": " + failures + System.lineSeparator() + log);
        } finally {
            c.cmd("gamemode creative");
            if (hideGui != null) c.setOption("hide_gui", hideGui);
            c.query("ntmspace_sky", jsonOf("pin_ticks", -1));
            c.cmd("execute in minecraft:overworld run tp @s 0.5 101 0.5");
        }
    }

    private static JsonObject jsonOf(String key, int value) {
        JsonObject o = new JsonObject();
        o.addProperty(key, value);
        return o;
    }

    private static void check(List<String> failures, String what, double luma, double expected) {
        if (Math.abs(luma / expected - 1.0) > TOLERANCE) {
            failures.add(what + " " + luma + ", expected " + expected + " +-" + TOLERANCE * 100 + " %");
        }
    }

    /** Mean Rec. 601 luma (0..255) of the centre half (both axes) of a screenshot. */
    static double meanLuma(Path png) throws IOException {
        BufferedImage image = ImageIO.read(png.toFile());
        int w = image.getWidth(), h = image.getHeight();
        double sum = 0;
        long n = 0;
        for (int y = h / 4; y < h * 3 / 4; y++) {
            for (int x = w / 4; x < w * 3 / 4; x++) {
                int rgb = image.getRGB(x, y);
                sum += 0.299 * ((rgb >> 16) & 255) + 0.587 * ((rgb >> 8) & 255) + 0.114 * (rgb & 255);
                n++;
            }
        }
        return sum / n;
    }
}
