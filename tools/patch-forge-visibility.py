#!/usr/bin/env python3
"""
Widen selected protected/private members of Minecraft 1.7.10 classes in
lib/forge-bin.jar to public, producing lib/forge-bin-public.jar.

The mod accesses a handful of non-public Minecraft members directly
(mainModel, timer, textureOffsetX/Y, FontRenderer fields/methods, Entity.fire).
At runtime Forge's coremod already makes these accessible, so widening them in
the compile classpath jar is purely a compile-time concern and changes no
behavior.
"""
import struct
import zipfile

PATCH = {
    "net/minecraft/client/model/ModelRenderer.class": {"textureOffsetX", "textureOffsetY"},
    "net/minecraft/client/renderer/entity/RendererLivingEntity.class": {"mainModel"},
    "net/minecraft/client/Minecraft.class": {"timer"},
    "net/minecraft/client/gui/FontRenderer.class": {"textColor", "colorCode", "resetStyles"},
    "net/minecraft/entity/Entity.class": {"fire"},
}

CONSTANT_SIZE = {2: 4, 3: 4, 4: 4, 5: 8, 6: 8, 7: 2, 8: 2, 9: 4, 10: 4,
                 11: 4, 12: 4, 15: 3, 16: 2, 18: 4}
ACC_PUBLIC = b"\x00\x01"


def patch_class(data, wanted):
    """Return class bytes with every matching field/method made public."""
    cp = struct.unpack(">H", data[8:10])[0]
    pos = 10
    utf8 = [None] * cp
    i = 1
    while i < cp:
        tag = data[pos]
        pos += 1
        if tag == 1:
            length = struct.unpack(">H", data[pos:pos + 2])[0]
            pos += 2
            utf8[i] = data[pos:pos + length].decode("utf-8", "replace")
            pos += length
        else:
            pos += CONSTANT_SIZE[tag]
            if tag in (5, 6):
                i += 1
        i += 1

    # skip this_class / super_class / interfaces
    pos += 6
    interface_count = struct.unpack(">H", data[pos:pos + 2])[0]
    pos += 2 + 2 * interface_count

    hits = []

    def walk(p):
        count = struct.unpack(">H", data[p:p + 2])[0]
        p += 2
        for _ in range(count):
            access, name_idx, desc_idx = struct.unpack(">HHH", data[p:p + 6])
            if utf8[name_idx] in wanted:
                hits.append(p)
            p += 6
            annotations = struct.unpack(">H", data[p:p + 2])[0]
            p += 2
            for _ in range(annotations):
                p += 2
                length = struct.unpack(">I", data[p:p + 4])[0]
                p += 4 + length
        return p

    p = walk(pos)  # fields
    p = walk(p)    # methods

    new_data = bytearray(data)
    for off in hits:
        new_data[off:off + 2] = ACC_PUBLIC
    return bytes(new_data), len(hits)


def main():
    src = "lib/forge-bin.jar"
    dst = "lib/forge-bin-public.jar"
    total = 0
    with zipfile.ZipFile(src) as zin, \
            zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            data = zin.read(item.filename)
            if item.filename in PATCH:
                data, count = patch_class(data, PATCH[item.filename])
                total += count
            zout.writestr(item, data)
    print(f"patched {total} members -> {dst}")


if __name__ == "__main__":
    main()
