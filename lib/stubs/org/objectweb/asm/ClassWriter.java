package org.objectweb.asm;

/**
 * Compile-time stub of ASM's ClassWriter.
 * Only the members used by the mod are modelled; at runtime the real
 * ASM provides this class.
 */
public class ClassWriter extends MethodVisitor
{
    public static final int COMPUTE_MAXS = 0x0002;

    public ClassWriter(int flags)
    {
        super();
    }

    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces)
    {
    }

    public void visitSource(String source, String debug)
    {
    }

    public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions)
    {
        return new MethodVisitor();
    }

    public void visitEnd()
    {
    }

    public byte[] toByteArray()
    {
        return new byte[0];
    }
}
