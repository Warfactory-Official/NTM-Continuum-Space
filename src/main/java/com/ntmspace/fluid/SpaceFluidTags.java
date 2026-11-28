package com.ntmspace.fluid;

import com.hbm.blocks.fluid.ModWorldFluids;
import com.ntmspace.NtmSpace;
import dev.golem.core.dejson.Tags;
import dev.golem.core.fluid.WorldFluids;

/** Conventional token-fluid memberships and the water physics of Space's substituted Schrabidic acid. */
public final class SpaceFluidTags {
    static {
        WorldFluids.physicsTags(ModWorldFluids.SCHRABIDIC, WorldFluids.Physics.WATER);
        Tags.member("fluid", "c", "milk", NtmSpace.MOD_ID + ":milk");
        Tags.member("fluid", "c", "honey", NtmSpace.MOD_ID + ":honey");
    }

    private SpaceFluidTags() {}
}
