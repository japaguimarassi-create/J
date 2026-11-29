package br.com.japa.dbzur.core.dragon;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class DragonBallLedgerTest {
    @Test
    void onlyOneCollectionIsAcceptedForEachBallAndCycle() {
        DragonBallLedger ledger = new DragonBallLedger();
        UUID collector = UUID.randomUUID();
        ResourceLocation dimension = new ResourceLocation("minecraft", "overworld");

        for (int id = 1; id <= 7; id++) {
            assertTrue(ledger.register(id, dimension, new BlockPos(id, 64, id)));
            assertTrue(ledger.collect(id, collector));
            assertFalse(ledger.collect(id, collector));
        }

        assertTrue(ledger.isComplete());
        assertTrue(ledger.beginNextCycle());
        assertEquals(1L, ledger.cycle());
        assertTrue(ledger.snapshot().isEmpty());
        assertFalse(ledger.isComplete());
    }

    @Test
    void savedLedgerRestoresLocationsAndCollectorIdentity() {
        DragonBallLedger ledger = new DragonBallLedger();
        UUID collector = UUID.randomUUID();
        ResourceLocation dimension = new ResourceLocation("minecraft", "the_nether");
        BlockPos position = new BlockPos(-120, 38, 256);

        assertTrue(ledger.register(3, dimension, position));
        assertTrue(ledger.collect(3, collector));

        DragonBallLedger restored = DragonBallLedger.load(ledger.save(new CompoundTag()));
        DragonBallLedger.BallRecord record = restored.getBall(3);

        assertNotNull(record);
        assertEquals(0L, restored.cycle());
        assertEquals(dimension, record.dimension());
        assertEquals(position, record.position());
        assertTrue(record.collected());
        assertEquals(collector, record.collector());
    }

    @Test
    void invalidAndDuplicateIdsAreRejected() {
        DragonBallLedger ledger = new DragonBallLedger();
        ResourceLocation dimension = new ResourceLocation("minecraft", "overworld");
        BlockPos position = BlockPos.ZERO;

        assertFalse(ledger.register(0, dimension, position));
        assertFalse(ledger.register(8, dimension, position));
        assertFalse(ledger.register(1, null, position));
        assertTrue(ledger.register(1, dimension, position));
        assertFalse(ledger.register(1, dimension, new BlockPos(1, 2, 3)));
        assertNull(ledger.getBall(2));
    }
}
