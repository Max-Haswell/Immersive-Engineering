package blusunrize.immersiveengineering.common.util.compat.haswellnexus;

import net.minecraft.item.ItemStack;

/** A read-only diagnostic; a zero count is not proof that dynamic handlers are synchronized. */
public final class NexusAuditCounts {
    private final NexusStackMapping mapping;
    private int matches, unsafe;
    public NexusAuditCounts(NexusStackMapping mapping){if(mapping==null)throw new IllegalArgumentException();this.mapping=mapping;}
    public void inspect(ItemStack stack){
        if(mapping.isSource(stack)) {matches++;if(mapping.replacement(stack)==null)unsafe++;}
    }
    public int matches(){return matches;}
    public int unsafe(){return unsafe;}
}
