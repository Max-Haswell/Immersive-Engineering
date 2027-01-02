package blusunrize.immersiveengineering.api;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class DirectionalChunkCoords extends ChunkCoordinates
{
	public ForgeDirection direction;

	public DirectionalChunkCoords(ChunkCoordinates chunkCoordinates)
	{
		this(chunkCoordinates, ForgeDirection.UNKNOWN);
	}

	public DirectionalChunkCoords(ChunkCoordinates chunkCoordinates, ForgeDirection direction)
	{
		this(chunkCoordinates.posX, chunkCoordinates.posY, chunkCoordinates.posZ, ForgeDirection.UNKNOWN);
	}

	public DirectionalChunkCoords(int x, int y, int z, ForgeDirection direction)
	{
		super(x, y, z);
		this.direction = direction;
	}

	public String toString()
	{
		return "DirectionalChunkCoords{x=" + this.posX + ", y=" + this.posY + ", z=" + this.posZ + ", direction=" + this.direction.toString() + "}";
	}

	@Override
	public int hashCode()
	{
		final int prime = 31;
		int result = 1;
		result = prime * result + ((direction == null) ? 0 : direction.hashCode());
		result = prime * result + posX;
		result = prime * result + posY;
		result = prime * result + posZ;
		return result;
	}

	@Override
	public boolean equals(Object obj)
	{
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DirectionalChunkCoords other = (DirectionalChunkCoords) obj;
		if (direction != other.direction)
			return false;
		if (posX != other.posX)
			return false;
		if (posY != other.posY)
			return false;
		if (posZ != other.posZ)
			return false;
		return true;
	}

	public TileEntity getTile(World world)
	{
		return world.getTileEntity(posX, posY, posZ);
	}
}
