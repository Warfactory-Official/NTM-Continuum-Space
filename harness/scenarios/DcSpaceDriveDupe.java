import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.golem.harness.api.Client;
import dev.golem.harness.api.Expect;
import dev.golem.harness.api.Scenario;

/**
 * Discord report B follow-up: the VAB's drive slots hold ghost copies like the mass storage type slot, so vanilla's
 * double-click collect could take them. A survival player double-clicks with a navigation drive on the cursor; the
 * drive count must stay one. Drives stack to one, so only a drive made to stack by command (26.1 and 1.21.1) can show
 * whether the slots themselves refuse pickup.
 */
public final class DcSpaceDriveDupe implements Scenario {

    private static final int Y = 100;
    private static final int VAB_X = 3000, VAB_Y = Y + 3, VAB_Z = 3012;
    private static final int FIRST_DRIVE = 17;
    // refuses a drive, so the first click keeps it on the cursor, as the mass storage input did
    private static final int FUSELAGE = 1;

    @Override
    public void run(Client c) throws Exception {
        c.waitInWorld(120_000L);
        c.cmd("gamemode creative");
        c.cmd("execute in minecraft:overworld run tp @s " + VAB_X + " " + (Y + 1) + " " + (VAB_Z - 12));
        c.waitTicks(20);
        c.markLog();
        c.cmd("fill " + (VAB_X - 8) + " " + Y + " " + (VAB_Z - 8) + " " + (VAB_X + 8) + " " + Y + " " + (VAB_Z + 8)
                + " minecraft:stone");
        c.cmd("ntmrocket place vab " + VAB_X + " " + VAB_Y + " " + VAB_Z);
        c.waitTicks(5);
        Expect.block(c, VAB_X, VAB_Y, VAB_Z, "ntmspace:machine_rocket_assembly");
        c.cmd("gamemode survival");
        c.cmd("effect give @s minecraft:resistance 1000 255 true");

        int plain = run(c, "ntmspace:hard_drive_full_mun", "00-drive");
        Expect.that(plain == 1, "a navigation drive was duplicated: 1 -> " + plain);

        if (!c.node().startsWith("1.20.1")) {
            int stacking = run(c, "ntmspace:hard_drive_full_mun[minecraft:max_stack_size=4]", "01-drive-stacking");
            System.out.println("[DcSpaceDriveDupe] command-made stacking drive: 1 -> " + stacking);
            Expect.that(stacking == 1, "the drive slots gave up their copies: 1 -> " + stacking);
        }
        Expect.logCleanSinceMark(c, "(?i)exception.*(ntmspace|rocket|menu)");
    }

    /** Sets both layer-0 drive slots from the cursor and double-clicks on them and on the emptied player slot. */
    private static int run(Client c, String give, String shot) {
        c.cmd("clear");
        c.cmd("give @s " + give + " 1");
        c.waitTicks(3);
        c.teleport(VAB_X + 2.5, VAB_Y + 1, VAB_Z + 3.5);
        c.waitTicks(5);
        c.hotbar(9);
        c.lookAt(VAB_X + 2, VAB_Y, VAB_Z + 1);
        c.waitTicks(2);
        c.use(2);
        c.waitScreen("RocketAssembly", 5000);
        int from = playerSlot(c);
        c.clickSlot(from);
        for (int slot = FIRST_DRIVE; slot < FIRST_DRIVE + 2; slot++) {
            c.clickSlot(slot);
            c.waitTicks(2);
            for (int i = 0; i < 3; i++) {
                c.doubleClickSlot(slot);
                c.waitTicks(3);
                c.doubleClickSlot(from);
                c.waitTicks(3);
                c.doubleClickSlot(FUSELAGE);
                c.waitTicks(3);
                c.clickSlot(slot);
                c.waitTicks(2);
            }
        }
        c.screenshot(shot);
        c.clickSlot(from);
        c.key("escape");
        c.waitTicks(5);
        int n = 0;
        for (JsonElement e : c.inventory().getAsJsonArray("slots")) {
            JsonObject s = e.getAsJsonObject();
            if (s.get("id").getAsString().startsWith("ntmspace:hard_drive")) n += s.get("count").getAsInt();
        }
        System.out.println("[DcSpaceDriveDupe] " + shot + ": drives after " + n);
        return n;
    }

    private static int playerSlot(Client c) {
        for (JsonElement e : c.screen().getAsJsonArray("slots")) {
            JsonObject s = e.getAsJsonObject();
            if (s.get("player_inventory").getAsBoolean() && !s.get("empty").getAsBoolean()
                    && s.get("id").getAsString().startsWith("ntmspace:hard_drive")) return s.get("index").getAsInt();
        }
        throw new AssertionError("no drive in the player inventory");
    }
}
