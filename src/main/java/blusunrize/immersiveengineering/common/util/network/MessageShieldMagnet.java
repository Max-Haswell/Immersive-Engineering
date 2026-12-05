package blusunrize.immersiveengineering.common.util.network;

import io.netty.buffer.ByteBuf;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;

/** A request without client-supplied inventory indices or item data. */
public final class MessageShieldMagnet implements IMessage
{
	@Override public void fromBytes(ByteBuf buffer) {}
	@Override public void toBytes(ByteBuf buffer) {}
	public static final class Handler implements IMessageHandler<MessageShieldMagnet, IMessage>
	{
		@Override public IMessage onMessage(MessageShieldMagnet message, MessageContext context)
		{
			if (context.side == Side.SERVER && context.getServerHandler() != null && context.getServerHandler().playerEntity != null)
				ShieldMagnetHandler.request(context.getServerHandler().playerEntity.getUniqueID());
			return null;
		}
	}
}
