package salad.waxedeggs;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Coordinates of waxed eggs in this dimension. No block or item registry additions. */
public final class WaxData extends SavedData {
    private static final Codec<WaxData> CODEC = Codec.LONG.listOf().fieldOf("waxed").codec()
        .xmap(WaxData::new, d -> {
            var sorted = new ArrayList<>(d.positions);
            sorted.sort(Long::compare);
            return sorted;
        });
    // This data contains only packed positions, not version-dependent encoded game objects.
    private static final SavedDataType<WaxData> TYPE = new SavedDataType<>(
        Identifier.parse("salad_waxed_eggs:positions"), WaxData::new, CODEC,
        DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    private final Set<Long> positions;

    private WaxData() { positions = new HashSet<>(); }
    private WaxData(List<Long> positions) { this.positions = new HashSet<>(positions); }
    public static WaxData of(ServerLevel level) { return level.getDataStorage().computeIfAbsent(TYPE); }
    public static WaxData existing(ServerLevel level) { return level.getDataStorage().get(TYPE); }
    public boolean has(BlockPos pos) { return positions.contains(pos.asLong()); }
    public boolean wax(BlockPos pos) {
        if (!positions.add(pos.asLong())) return false;
        setDirty();
        return true;
    }
    public boolean scrape(BlockPos pos) {
        if (!positions.remove(pos.asLong())) return false;
        setDirty();
        return true;
    }
}
