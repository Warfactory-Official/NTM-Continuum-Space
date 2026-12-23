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
 * A superflat world DE beta.16's server wrote with the DE: Space 0.1.0-beta.6-hotfix jar, copied in as
 * {@code despace_beta6} from {@code DESPACE_WORLD_6}: a chest and a shaft brick at (4|6, -60, 4), on the Mun a chest, a
 * separator and a baited pedestal at (8..10, 70, 8), and a chest on Duna at (8, 90, 8). 1.21.1 NeoForge only.
 */
@Runs(on = "1.21.1-neoforge", env = "DESPACE_WORLD_6", tags = "import")
public class DeSpaceBeta6World implements Scenario {
    public void run(Client c) throws Exception {
        c.leaveWorld(60000);
        Path world = Path.of("versions/1.21.1-neoforge/runs/harness/saves").resolve("despace_beta6");
        if (Files.exists(world)) delete(world);
        copy(Path.of(System.getenv("DESPACE_WORLD_6")), world);
        int before = c.log(20000, "DE import done").size();
        c.markLog();
        c.joinWorld("despace_beta6", 600000);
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
        c.cmd("tp @s 4 -58 6");
        c.waitTicks(40);
        String chest = nbt(c, 4, -60, 4);
        Expect.that(chest.contains("hbm:nugget_raw_titanium") && chest.contains("hbm:singularity_standard") && !chest.contains("plate_fuel"),
                "the overworld chest converts: " + chest);
        Expect.that(c.block(6, -60, 4).toString().contains("shaft=true"), "the shaft brick: " + c.block(6, -60, 4));

        c.cmd("execute in ntmspace:mun run tp @s 8.5 72 6.5");
        c.waitTicks(60);
        Expect.equal("ntmspace:mun", c.status().get("dimension").getAsString(), "DE: Space's Mun is NTM: Space's");
        String mun = nbt(c, 8, 70, 8);
        Expect.that(mun.contains("hbm:nugget_raw_titanium") && mun.contains("hbm:singularity_bhole"), "the Mun's chest converts: " + mun);
        Expect.that(nbt(c, 9, 70, 8).contains("p: \"highest\""), "the Mun separator's priority: " + nbt(c, 9, 70, 8));
        Expect.that(nbt(c, 10, 70, 8).contains("trapped: 1b"), "the Mun pedestal: " + nbt(c, 10, 70, 8));

        c.cmd("execute in ntmspace:duna run tp @s 8.5 92 6.5");
        c.waitTicks(60);
        String duna = nbt(c, 8, 90, 8);
        Expect.that(duna.contains("hbm:nugget_raw_aluminium") && !duna.contains("counter_resonant"), "Duna's chest converts: " + duna);

        String leftovers = gunzipped(world.resolve("data/hbm_de_leftovers.dat"));
        for (String parked : List.of("hbm:plate_fuel_mox", "hbm:singularity_counter_resonant"))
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
