package de.pixelpetertv.blockmopchestrandomizer.net;

import de.pixelpetertv.blockmopchestrandomizer.BlockMopChestRandomizer;
import de.pixelpetertv.blockmopchestrandomizer.config.RandomizerConfig;
import de.pixelpetertv.blockmopchestrandomizer.state.RandomizerState;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class Payloads {

    public static final Identifier OPEN_MENU_S2C_ID   = Identifier.of(BlockMopChestRandomizer.MODID, "open_menu_s2c");
    public static final Identifier OPEN_FILTER_S2C_ID = Identifier.of(BlockMopChestRandomizer.MODID, "open_filter_s2c");
    public static final Identifier SET_STATE_C2S_ID   = Identifier.of(BlockMopChestRandomizer.MODID, "set_state_c2s");
    public static final Identifier SET_CONFIG_C2S_ID  = Identifier.of(BlockMopChestRandomizer.MODID, "set_config_c2s");

    private static boolean TYPES_REGISTERED = false;

    private Payloads() {}

    // ---------------------------------------------------------------------
    // SNAPSHOTS (kleine Datentransfer-Records)
    // ---------------------------------------------------------------------

    public record RandomizerStateSnapshot(
            boolean enabled,
            boolean blockDrops,
            boolean mobDrops,
            boolean chestLoot,
            RandomizerState.ChestMode chestMode
    ) {
        public static final PacketCodec<PacketByteBuf, RandomizerStateSnapshot> CODEC = PacketCodec.of(
                (s, buf) -> {
                    buf.writeBoolean(s.enabled());
                    buf.writeBoolean(s.blockDrops());
                    buf.writeBoolean(s.mobDrops());
                    buf.writeBoolean(s.chestLoot());
                    buf.writeInt(s.chestMode().ordinal());
                },
                buf -> new RandomizerStateSnapshot(
                        buf.readBoolean(),
                        buf.readBoolean(),
                        buf.readBoolean(),
                        buf.readBoolean(),
                        enumFallback(RandomizerState.ChestMode.class, buf.readInt())
                )
        );
    }

    public record RandomizerConfigSnapshot(
            RandomizerConfig.FilterMode itemMode,
            List<String> itemFilter,
            RandomizerConfig.FilterMode lootMode,
            List<String> lootFilter,
            boolean chestOnly
    ) {
        public static final PacketCodec<PacketByteBuf, RandomizerConfigSnapshot> CODEC = PacketCodec.of(
                (c, buf) -> {
                    buf.writeInt(c.itemMode().ordinal());
                    writeStringList(buf, c.itemFilter());
                    buf.writeInt(c.lootMode().ordinal());
                    writeStringList(buf, c.lootFilter());
                    buf.writeBoolean(c.chestOnly());
                },
                buf -> new RandomizerConfigSnapshot(
                        enumFallback(RandomizerConfig.FilterMode.class, buf.readInt()),
                        readStringList(buf),
                        enumFallback(RandomizerConfig.FilterMode.class, buf.readInt()),
                        readStringList(buf),
                        buf.readBoolean()
                )
        );
    }

    // ---------------------------------------------------------------------
    // PAYLOADS
    // ---------------------------------------------------------------------

    public record OpenMenuS2C(RandomizerStateSnapshot state, RandomizerConfigSnapshot config) implements CustomPayload {
        public static final CustomPayload.Id<OpenMenuS2C> ID = new CustomPayload.Id<>(OPEN_MENU_S2C_ID);

        public static final PacketCodec<PacketByteBuf, OpenMenuS2C> CODEC = PacketCodec.of(
                (p, buf) -> {
                    RandomizerStateSnapshot.CODEC.encode(buf, p.state());
                    RandomizerConfigSnapshot.CODEC.encode(buf, p.config());
                },
                buf -> new OpenMenuS2C(
                        RandomizerStateSnapshot.CODEC.decode(buf),
                        RandomizerConfigSnapshot.CODEC.decode(buf)
                )
        );

        @Override public Id<? extends CustomPayload> getId() { return ID; }

        public static OpenMenuS2C from(RandomizerState st, RandomizerConfig cfg) {
            var stateSnap = new RandomizerStateSnapshot(
                    st.isEnabled(),
                    st.isBlockDropsEnabled(),
                    st.isMobDropsEnabled(),
                    st.isChestLootEnabled(),
                    st.getChestMode()
            );

            var cfgSnap = new RandomizerConfigSnapshot(
                    cfg.getItemFilterMode(),
                    new ArrayList<>(cfg.getItemFilter()),
                    cfg.getLootTableFilterMode(),
                    new ArrayList<>(cfg.getLootTableFilter()),
                    cfg.isChestOnly()
            );

            return new OpenMenuS2C(stateSnap, cfgSnap);
        }
    }

    public record OpenFilterMenuS2C(RandomizerConfigSnapshot config) implements CustomPayload {
        public static final CustomPayload.Id<OpenFilterMenuS2C> ID = new CustomPayload.Id<>(OPEN_FILTER_S2C_ID);

        public static final PacketCodec<PacketByteBuf, OpenFilterMenuS2C> CODEC = PacketCodec.of(
                (p, buf) -> RandomizerConfigSnapshot.CODEC.encode(buf, p.config()),
                buf -> new OpenFilterMenuS2C(RandomizerConfigSnapshot.CODEC.decode(buf))
        );

        @Override public Id<? extends CustomPayload> getId() { return ID; }

        public static OpenFilterMenuS2C from(RandomizerConfig cfg) {
            var snap = new RandomizerConfigSnapshot(
                    cfg.getItemFilterMode(),
                    new ArrayList<>(cfg.getItemFilter()),
                    cfg.getLootTableFilterMode(),
                    new ArrayList<>(cfg.getLootTableFilter()),
                    cfg.isChestOnly()
            );
            return new OpenFilterMenuS2C(snap);
        }
    }

    public record SetStateC2S(
            boolean enabled,
            boolean blockDrops,
            boolean mobDrops,
            boolean chestLoot,
            RandomizerState.ChestMode chestMode,
            boolean reset
    ) implements CustomPayload {

        public static final CustomPayload.Id<SetStateC2S> ID = new CustomPayload.Id<>(SET_STATE_C2S_ID);

        public static final PacketCodec<PacketByteBuf, SetStateC2S> CODEC = PacketCodec.of(
                (p, buf) -> {
                    buf.writeBoolean(p.enabled());
                    buf.writeBoolean(p.blockDrops());
                    buf.writeBoolean(p.mobDrops());
                    buf.writeBoolean(p.chestLoot());
                    buf.writeInt(p.chestMode().ordinal());
                    buf.writeBoolean(p.reset());
                },
                buf -> new SetStateC2S(
                        buf.readBoolean(),
                        buf.readBoolean(),
                        buf.readBoolean(),
                        buf.readBoolean(),
                        enumFallback(RandomizerState.ChestMode.class, buf.readInt()),
                        buf.readBoolean()
                )
        );

        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public record SetConfigC2S(
            RandomizerConfig.FilterMode itemMode,
            List<String> itemFilter,
            RandomizerConfig.FilterMode lootMode,
            List<String> lootFilter,
            boolean chestOnly
    ) implements CustomPayload {

        public static final CustomPayload.Id<SetConfigC2S> ID = new CustomPayload.Id<>(SET_CONFIG_C2S_ID);

        public static final PacketCodec<PacketByteBuf, SetConfigC2S> CODEC = PacketCodec.of(
                (p, buf) -> {
                    buf.writeInt(p.itemMode().ordinal());
                    writeStringList(buf, p.itemFilter());
                    buf.writeInt(p.lootMode().ordinal());
                    writeStringList(buf, p.lootFilter());
                    buf.writeBoolean(p.chestOnly());
                },
                buf -> new SetConfigC2S(
                        enumFallback(RandomizerConfig.FilterMode.class, buf.readInt()),
                        readStringList(buf),
                        enumFallback(RandomizerConfig.FilterMode.class, buf.readInt()),
                        readStringList(buf),
                        buf.readBoolean()
                )
        );

        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    // ---------------------------------------------------------------------
    // Registrierung
    // ---------------------------------------------------------------------

    public static void registerCommon() {
        registerPayloadTypes();
    }

    public static void registerPayloadTypes() {
        if (TYPES_REGISTERED) return;
        TYPES_REGISTERED = true;

        PayloadTypeRegistry.playS2C().register(OpenMenuS2C.ID, OpenMenuS2C.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenFilterMenuS2C.ID, OpenFilterMenuS2C.CODEC);

        PayloadTypeRegistry.playC2S().register(SetStateC2S.ID, SetStateC2S.CODEC);
        PayloadTypeRegistry.playC2S().register(SetConfigC2S.ID, SetConfigC2S.CODEC);
    }

    public static void registerServerReceivers() {
        registerPayloadTypes();

        ServerPlayNetworking.registerGlobalReceiver(SetStateC2S.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            MinecraftServer server = context.server();

            server.execute(() -> {
                ServerWorld world = resolveServerWorld(player);
                if (world == null) return;

                RandomizerState state = RandomizerState.get(world);

                state.setEnabled(payload.enabled());
                state.setBlockDrops(payload.blockDrops());
                state.setMobDrops(payload.mobDrops());
                state.setChestLoot(payload.chestLoot());
                state.setChestMode(payload.chestMode());

                if (payload.reset()) state.resetMappings();
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(SetConfigC2S.ID, (payload, context) -> {
            MinecraftServer server = context.server();
            server.execute(() -> {
                RandomizerConfig cfg = RandomizerConfig.get();

                cfg.setItemMode(payload.itemMode());
                cfg.setItemFilter(new ArrayList<>(payload.itemFilter()));
                cfg.setLootMode(payload.lootMode());
                cfg.setLootFilter(new ArrayList<>(payload.lootFilter()));
                cfg.setChestOnly(payload.chestOnly());

                RandomizerConfig.save();
            });
        });
    }

    // ---------------------------------------------------------------------
    // S2C Sender
    // ---------------------------------------------------------------------

    public static void sendOpenMenu(ServerPlayerEntity player) {
        ServerWorld world = resolveServerWorld(player);
        if (world == null) return;

        RandomizerState state = RandomizerState.get(world);
        RandomizerConfig cfg = RandomizerConfig.get();

        ServerPlayNetworking.send(player, OpenMenuS2C.from(state, cfg));
    }

    public static void sendOpenFilterMenu(ServerPlayerEntity player) {
        RandomizerConfig cfg = RandomizerConfig.get();
        ServerPlayNetworking.send(player, OpenFilterMenuS2C.from(cfg));
    }

    // ---------------------------------------------------------------------
    // World resolve (mapping-safe)
    // ---------------------------------------------------------------------

    private static ServerWorld resolveServerWorld(ServerPlayerEntity player) {
        try {
            Method m = player.getClass().getMethod("getServerWorld");
            Object r = m.invoke(player);
            if (r instanceof ServerWorld sw) return sw;
        } catch (Throwable ignored) {}

        try {
            Method m = player.getClass().getMethod("getWorld");
            Object r = m.invoke(player);
            if (r instanceof ServerWorld sw) return sw;
        } catch (Throwable ignored) {}

        try {
            Field f = player.getClass().getDeclaredField("world");
            f.setAccessible(true);
            Object r = f.get(player);
            if (r instanceof ServerWorld sw) return sw;
        } catch (Throwable ignored) {}

        return null;
    }

    // ---------------------------------------------------------------------
    // Buf helpers
    // ---------------------------------------------------------------------

    private static void writeStringList(PacketByteBuf buf, List<String> list) {
        buf.writeInt(list.size());
        for (String s : list) buf.writeString(s);
    }

    private static List<String> readStringList(PacketByteBuf buf) {
        int n = buf.readInt();
        List<String> out = new ArrayList<>(Math.max(0, n));
        for (int i = 0; i < n; i++) out.add(buf.readString());
        return out;
    }

    private static <E extends Enum<E>> E enumFallback(Class<E> cls, int ordinal) {
        E[] vals = cls.getEnumConstants();
        if (vals == null || vals.length == 0) return null;
        if (ordinal < 0 || ordinal >= vals.length) return vals[0];
        return vals[ordinal];
    }
}
