import com.google.gson.JsonObject;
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
 * A world DE beta.15's server wrote with the DE: Space beta.5 jar, copied in as {@code despace_beta5} from
 * {@code DESPACE_WORLD_5}: a chest of fuses, Create motors and DE items at (1060, 64, 1000), placed motors at
 * (1070|1072, 64, 1000), uranium ore and a steel block at (1050|1051, 64, 1000), and a chest on the Mun at (8, 70, 8).
 * 1.21.1 NeoForge only.
 */
@Runs(on = "1.21.1-neoforge", env = "DESPACE_WORLD_5", tags = "import")
public class DeSpaceBeta5World implements Scenario {
    public void run(Client c) throws Exception {
        c.leaveWorld(60000);
        Path saves = Path.of("versions/1.21.1-neoforge/runs/harness/saves");
        Path world = saves.resolve("despace_beta5");
        if (Files.exists(world)) delete(world);
        copy(Path.of(System.getenv("DESPACE_WORLD_5")), world);
        int before = c.log(20000, "DE import done").size();
        c.markLog();
        c.joinWorld("despace_beta5", 600000);
        c.waitInWorld(600000);
        c.waitTicks(100);
        // the live phase finishes over a few server ticks after the join
        for (int i = 0; i < 120 && c.log(20000, "DE import done").size() == before; i++) c.waitTicks(10);
        List<String> done = c.log(20000, "DE import done");
        Expect.that(done.size() == before + 1, "this join imported the world once");
        String summary = done.get(done.size() - 1);
        System.out.println(summary);
        Expect.that(summary.contains("dimensions moved 11"), "DE: Space's bodies moved: " + summary);
        Expect.logCleanSinceMark(c, "/(ERROR|WARN)[]].*(Failed to load|Skipping BlockEntity|Unknown structure|invalid item|Tried to load)");

        c.cmd("gamemode creative");
        c.cmd("tp @s 1060 66 1002");
        c.waitTicks(40);
        Expect.that(c.block(1050, 64, 1000).toString().contains("hbm:ore_uranium"), "the ore stays: " + c.block(1050, 64, 1000));
        Expect.that(c.block(1051, 64, 1000).toString().contains("hbm:block_steel"), "the steel block stays");
        Expect.that(c.block(1070, 64, 1000).toString().contains("minecraft:air"), "the Create motor is gone from the world");
        Expect.that(c.block(1072, 64, 1000).toString().contains("minecraft:air"), "the desh Create motor is gone from the world");
        String chest = nbt(c, 1060, 64, 1000);
        Expect.that(chest.contains("\"hbm:unstable_timer\": 42"), "the running fuse keeps its tick count: " + chest);
        Expect.that(chest.contains("hbm:ingot_steel") && chest.contains("hbm:ore_uranium"), "the DE items stay: " + chest);
        Expect.that(!chest.contains("create_motor"), "motor stacks left the chest: " + chest);

        c.cmd("execute in ntmspace:mun run tp @s 8.5 72 8.5");
        c.waitTicks(60);
        Expect.equal("ntmspace:mun", c.status().get("dimension").getAsString(), "DE: Space's Mun is NTM: Space's");
        String mun = nbt(c, 8, 70, 8);
        Expect.that(mun.contains("\"hbm:unstable_timer\": 42"), "the Mun's chest moved with its fuse: " + mun);
        Expect.that(!mun.contains("create_motor"), "its stacks converted: " + mun);

        String leftovers = gunzipped(world.resolve("data/hbm_de_leftovers.dat"));
        for (String parked : List.of("hbm:create_motor", "hbm:create_motor_desh"))
            Expect.that(leftovers.contains(parked), parked + " is parked, not deleted");
        c.cmd("execute in minecraft:overworld run tp @s 0 -50 0");
        c.leaveWorld(60000);
        c.joinWorld("harness", 180000);
        c.waitInWorld(180000);
    }

    private static String nbt(Client c, int x, int y, int z) {
        JsonObject be = c.blockEntity(x, y, z);
        return be.has("nbt") ? be.get("nbt").getAsString() : "";
    }

    private static String gunzipped(Path file) throws IOException {
        try (InputStream in = new GZIPInputStream(Files.newInputStream(file))) {
            return new String(in.readAllBytes(), StandardCharsets.ISO_8859_1);
        }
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
