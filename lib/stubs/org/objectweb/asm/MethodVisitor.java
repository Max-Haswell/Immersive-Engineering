package org.objectweb.asm;

/**
 * Compile-time stub of ASM's MethodVisitor.
 * Only the visit methods used by the mod are modelled; at runtime the
 * real ASM provides this class.
 */
public class MethodVisitor
{
    public MethodVisitor()
    {
    }

    public void visitCode()
    {
    }

    public void visitVarInsn(int opcode, int var)
    {
    }

    public void visitMethodInsn(int opcode, String owner, String name, String desc, boolean isInterface)
    {
    }

    public void visitInsn(int opcode)
    {
    }

    public void visitMaxs(int maxStack, int maxLocals)
    {
    }

    public void visitEnd()
    {
    }
}
