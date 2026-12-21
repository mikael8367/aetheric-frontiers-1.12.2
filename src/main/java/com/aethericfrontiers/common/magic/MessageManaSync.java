package com.aethericfrontiers.common.magic;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Clientbound status packet. Reflection keeps client-only classes out of dedicated-server loading. */
public final class MessageManaSync implements IMessage, IMessageHandler<MessageManaSync, IMessage> {
    private int mana;
    private int capacity;
    private int experience;
    private long unlockedMask;

    public MessageManaSync() {}
    public MessageManaSync(int mana, int capacity, int experience, long unlockedMask) {
        this.mana = Math.max(0, mana);
        this.capacity = Math.max(0, capacity);
        this.experience = Math.max(0, experience);
        this.unlockedMask = unlockedMask;
    }

    @Override public void fromBytes(ByteBuf buf) {
        mana = Math.max(0, buf.readInt());
        capacity = Math.max(0, buf.readInt());
        experience = Math.max(0, buf.readInt());
        unlockedMask = buf.readLong();
    }

    @Override public void toBytes(ByteBuf buf) {
        buf.writeInt(mana);
        buf.writeInt(capacity);
        buf.writeInt(experience);
        buf.writeLong(unlockedMask);
    }

    int getMana() { return mana; }
    int getCapacity() { return capacity; }
    int getExperience() { return experience; }
    long getUnlockedMask() { return unlockedMask; }

    @Override public IMessage onMessage(MessageManaSync message, MessageContext context) {
        if (context.side.isClient()) {
            try {
                Class<?> sync = Class.forName("com.aethericfrontiers.client.MagicClientSync");
                sync.getMethod("apply", int.class, int.class, int.class, long.class)
                        .invoke(null, message.mana, message.capacity, message.experience, message.unlockedMask);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Could not apply the client mana update", exception);
            }
        }
        return null;
    }
}
