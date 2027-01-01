import com.google.gson.JsonObject;
import dev.golem.harness.api.Client;
import dev.golem.harness.api.Expect;
import dev.golem.harness.api.Scenario;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/** Kerbin from the Mun at noon. Coplanar depth tests leave bright triangles inside the crescent. */
public final class PlanetShadows implements Scenario {
    @Override
    public void run(Client c) throws Exception {
        c.waitInWorld(120_000L);
        String gui = c.setOption("hide_gui", "true");
        String fov = c.setOption("fov", "70");
        JsonObject pin = new JsonObject();
        try {
            c.cmd("gamemode spectator");
            c.cmd("execute in ntmspace:mun run tp @s 0.5 180 0.5");
            c.waitTicks(50);
            pin.addProperty("pin_ticks", 13600);
            c.query("ntmspace_sky", pin);
            c.cmd("ntmspace skytime noon");
            c.waitTicks(20);
            for (int i = -2; i <= 2; i++) {
                c.look(-90 + i * 0.4, -30);
                c.waitTicks(5);
                BufferedImage frame = ImageIO.read(c.screenshot("kerbin-" + (i + 2)).toFile());
                int h = frame.getHeight();
                int x = frame.getWidth() / 2 - h * 32 / 720;
                int y = h / 2;
                int bright = 0;
                int gaps = 0;
                for (int dx = -h / 14; dx <= h / 14; dx++) {
                    for (int dy = 0; dy < h / 36; dy++) {
                        if (green(frame, x + dx, y - h / 16 + dy) > 60) bright++;
                    }
                    for (int dy = h / 24; dy < h / 8; dy++) {
                        if (green(frame, x + dx, y + dy) > 30) gaps++;
                    }
                }
                System.out.println("Kerbin view " + i + " lit pixels " + bright + " shadow gaps " + gaps);
                Expect.that(bright > h * h / 1500, "Kerbin's lit rim is visible");
                Expect.that(gaps == 0, "Kerbin's shadow covers the surface at view " + i);
            }
        } finally {
            pin.addProperty("pin_ticks", -1);
            c.query("ntmspace_sky", pin);
            c.setOption("hide_gui", gui);
            c.setOption("fov", fov);
            c.cmd("execute in minecraft:overworld run tp @s 0.5 120 0.5");
            c.cmd("gamemode creative");
        }
    }

    private static int green(BufferedImage frame, int x, int y) {
        return frame.getRGB(x, y) >> 8 & 255;
    }
}
