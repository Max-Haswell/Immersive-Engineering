package org.objectweb.asm;

/**
 * Compile-time stub of ASM's Type helper.
 * Only getInternalName is used by the mod; at runtime the real ASM
 * provides this class.
 */
public class Type
{
    public static String getInternalName(Class<?> c)
    {
        return c.getName().replace('.', '/');
    }
}
