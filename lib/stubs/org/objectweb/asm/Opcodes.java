package org.objectweb.asm;

/**
 * Compile-time stub of ASM's Opcodes constant holder.
 * Only the constants used by the mod are modelled; at runtime the real
 * ASM bundled with FML provides this class.
 */
public interface Opcodes
{
    int V1_6 = 50;
    int ACC_PUBLIC = 0x0001;
    int ACC_PRIVATE = 0x0002;
    int ACC_PROTECTED = 0x0004;
    int ACC_STATIC = 0x0008;
    int ACC_FINAL = 0x0010;
    int ACC_SUPER = 0x0020;
    int ACC_SYNTHETIC = 0x1000;
    int ALOAD = 0x19;
    int INVOKESPECIAL = 0xb7;
    int RETURN = 0xb1;
}
