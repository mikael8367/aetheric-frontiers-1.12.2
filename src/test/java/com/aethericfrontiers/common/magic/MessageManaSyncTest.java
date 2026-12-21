package com.aethericfrontiers.common.magic;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MessageManaSyncTest {
    @Test
    public void packetRoundTripsAllMagicProgressionFields() {
        long unlockedMask = (1L << 0) | (1L << 14) | (1L << 62);
        MessageManaSync original = new MessageManaSync(73, 120, 359, unlockedMask);
        ByteBuf bytes = Unpooled.buffer();
        try {
            original.toBytes(bytes);
            MessageManaSync decoded = new MessageManaSync();
            decoded.fromBytes(bytes);

            assertEquals(73, decoded.getMana());
            assertEquals(120, decoded.getCapacity());
            assertEquals(359, decoded.getExperience());
            assertEquals(unlockedMask, decoded.getUnlockedMask());
        } finally {
            bytes.release();
        }
    }
}
