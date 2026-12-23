import dev.golem.harness.api.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;

/**
 * Reinhardt's HBM NeoforgePort worlds with space content, joined with NTM: Space after the import (env
 * {@code REINHARDT_FIXTURES}, the fixture worlds): the factory (machines, their menus, tanks, the RBMK, mass storage,
 * multiblocks whole, saved data, NTM: Space's traits and stations) and the terrain world, whose ten bodies and orbit move
 * to NTM: Space. 1.21.1 NeoForge only. {@code REINHARDT_FIXTURES} must name copies with commands allowed (teleports).
 */
@Runs(on = "1.21.1-neoforge", tags = "import")
public class ReinhardtSpaceWorld implements Scenario {
    public void run(Client c) throws Exception {
        Path saves = Path.of("versions/1.21.1-neoforge/runs/harness/saves");
        Path fixtures = fixtures();

        String done = join(c, saves, fixtures, "factory");
        Expect.that(done.contains("multiblock cells blocked 0"), "every multiblock rebuilt whole: " + done);
        Expect.that(done.contains("satellites converted"), "satellites converted: " + done);
        Expect.that(c.blockEntity(8, -60, 0).toString().contains("minecraft:iron"), "the electric furnace keeps its iron");
        String tank = c.blockEntity(16, -60, 11).toString();
        Expect.that(tank.contains("hbm:hotoil"), "tank B holds the hot oil it received: " + tank);
        String refinery = c.blockEntity(40, -60, 11).toString();
        Expect.that(refinery.contains("hbm:heavyoil") || refinery.contains("hbm:naphtha"), "the refinery keeps its cracked oil: " + refinery);
        Expect.that(c.blockEntity(31, -60, 26).toString().contains("hbm:rbmk_fuel_ueu"), "the fuel channel keeps its used rod");
        Path factory = saves.resolve("reinhardt_factory");
        String solar = text(factory.resolve("data/ntmspace_solar_system.dat"));
        Expect.that(solar.contains("atmosphere") && solar.contains("hbm:oxygen") && solar.contains("dyson") && solar.contains("invasion"),
                "the bodies' air, the Dyson swarms and Duna's invasion are NTM: Space's traits");
        Expect.that(text(factory.resolve("data/ntmspace_stations.dat")).contains("ORBIT"), "the stations are NTM: Space's");
        String mass = c.blockEntity(12, -60, 40).toString();
        Expect.that(mass.contains("stack"), "the mass storage keeps its count: " + mass);
        c.teleport(16.5, -59, 8.5);
        c.waitTicks(10);
        Fixtures.interact(c, 16, -60, 11);
        c.waitTicks(10);
        Expect.that(c.screen().get("open").getAsBoolean(), "the tank's menu opens: " + c.screen());
        c.screenshot("reinhardt-factory-tank");
        c.key("escape");
        c.teleport(20.5, -54, -4.5);
        c.lookAt(20, -60, 12);
        c.waitTicks(20);
        c.screenshot("reinhardt-factory");

        done = join(c, saves, fixtures, "terrain");
        Expect.that(done.contains("bodies moved to NTM: Space 11"), "the ten bodies and the orbit moved: " + done);
        Path world = saves.resolve("reinhardt_terrain");
        Expect.that(Files.isDirectory(world.resolve("dimensions/ntmspace/mun/region")) && !Files.exists(world.resolve("dimensions/reinhardtshbm")),
                "the bodies are NTM: Space's folders");
        c.screenshot("reinhardt-terrain");

        c.leaveWorld(60000);
        c.joinWorld("harness", 180000);
        c.waitInWorld(180000);
    }

    /** A compressed NBT file's bytes as text, enough to look for the names in it. */
    private static String text(Path file) throws IOException {
        try (InputStream in = new GZIPInputStream(Files.newInputStream(file))) {
            return new String(in.readAllBytes(), StandardCharsets.ISO_8859_1);
        }
    }

    private static String join(Client c, Path saves, Path fixtures, String kind) throws Exception {
        c.leaveWorld(60000);
        String name = "reinhardt_" + kind;
        try (Stream<Path> old = Files.list(saves)) {
            for (Path p : old.filter(p -> p.getFileName().toString().startsWith(name)).toList()) delete(p);
        }
        copy(fixtures.resolve(name + "_pristine"), saves.resolve(name));
        int before = c.log(20000, "Reinhardt import done").size();
        c.joinWorld(name, 300000);
        c.waitInWorld(300000);
        c.waitTicks(60);
        for (int i = 0; i < 180 && c.log(20000, "Reinhardt import done").size() == before; i++) c.waitTicks(10);
        List<String> done = c.log(20000, "Reinhardt import done");
        Expect.that(done.size() == before + 1, name + " was imported once on this join");
        System.out.println(done.get(done.size() - 1));
        return done.get(done.size() - 1);
    }

    private static Path fixtures() {
        String env = System.getenv("REINHARDT_FIXTURES");
        if (env != null && !env.isEmpty()) return Path.of(env);
        for (String up : List.of("../.port-import/fixtures", "../../../.port-import/fixtures")) {
            Path p = Path.of(up);
            if (Files.isDirectory(p)) return p;
        }
        throw new IllegalStateException("set REINHARDT_FIXTURES to the fixture worlds");
    }

    private static void copy(Path from, Path to) throws IOException {
        try (Stream<Path> files = Files.walk(from)) {
            for (Path p : files.toList()) {
                if (p.getFileName().toString().equals("session.lock")) continue;
                Path target = to.resolve(from.relativize(p).toString());
                if (Files.isDirectory(p)) Files.createDirectories(target);
                else Files.copy(p, target);
            }
        }
    }

    private static void delete(Path root) throws IOException {
        try (Stream<Path> files = Files.walk(root)) {
            for (Path p : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(p);
        }
    }
}
