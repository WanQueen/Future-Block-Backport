package com.futureblockbackport;

final class Variant {

    final int meta;
    final String texture;
    final String top;

    Variant(int meta, String texture) {
        this(meta, texture, null);
    }

    Variant(int meta, String texture, String top) {
        this.meta = meta;
        this.texture = texture;
        this.top = top;
    }

    String path(String dir) {
        return dir + "/" + texture;
    }

    String topPath(String dir) {
        return top == null ? null : dir + "/" + top;
    }

    String desc(String dir) {
        return FutureBlockBackport.MODID + "." + dir + "." + texture + ".desc";
    }
}
