package dev.alas.privateresourcemanager.tagsys;

import androidx.annotation.NonNull;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class Tag {

    private final String tag;
    private final long index;
    private final long HASH_SEED = 0x9E3779B97F4A7C15L;
    public Tag(String tag) {
        if (tag == null || tag.isEmpty()) {
            throw new IllegalArgumentException("tag must not be null or empty");
        }

        this.tag = tag.toLowerCase(Locale.ROOT);
        this.index = tagToIndex();
    }

    private static void validateTag(@NonNull String tag) {
        for (int i = 0; i < tag.length(); i++) {
            char c = tag.charAt(i);

            // 允许 ASCII 可见字符：
            // 33 ~ 126，包括大小写字母、数字、英文符号
            // 不包含空格、中文、换行、制表符等
            if (c < 33 || c > 126) {
                throw new IllegalArgumentException(
                        "invalid tag character: '" + c + "'"
                );
            }
        }
    }
    public long index() {
        validateTag(tag);
        byte[] data = tag.getBytes(StandardCharsets.UTF_8);
        return index;
    }

    public String tag() {
        return tag;
    }

    private long tagToIndex() {
        validateTag(tag);

        byte[] data = tag.getBytes(StandardCharsets.UTF_8);
        return murmurHash64(data);
    }

    private static long murmurHash64(@NonNull byte[] data) {
        final int length = data.length;
        final int numBlocks = length >> 3;

        long h1 = -7046029254386353131L;
        long h2 = -7046029254386353131L;

        final long c1 = 0x87c37b91114253d5L;
        final long c2 = 0x4cf5ad432745937fL;

        for (int i = 0; i < numBlocks; i++) {
            int index = i << 3;

            long k1 = getLittleEndianLong(data, index);

            k1 *= c1;
            k1 = Long.rotateLeft(k1, 31);
            k1 *= c2;
            h1 ^= k1;

            h1 = Long.rotateLeft(h1, 27);
            h1 += h2;
            h1 = h1 * 5 + 0x52dce729;
        }

        long k1 = 0;
        int tailStart = numBlocks << 3;

        switch (length & 7) {
            case 7:
                k1 ^= ((long) data[tailStart + 6] & 0xff) << 48;
            case 6:
                k1 ^= ((long) data[tailStart + 5] & 0xff) << 40;
            case 5:
                k1 ^= ((long) data[tailStart + 4] & 0xff) << 32;
            case 4:
                k1 ^= ((long) data[tailStart + 3] & 0xff) << 24;
            case 3:
                k1 ^= ((long) data[tailStart + 2] & 0xff) << 16;
            case 2:
                k1 ^= ((long) data[tailStart + 1] & 0xff) << 8;
            case 1:
                k1 ^= ((long) data[tailStart] & 0xff);

                k1 *= c1;
                k1 = Long.rotateLeft(k1, 31);
                k1 *= c2;
                h1 ^= k1;
        }

        h1 ^= length;
        h2 ^= length;

        h1 += h2;
        h2 += h1;

        h1 = fmix64(h1);
        h2 = fmix64(h2);

        h1 += h2;

        return h1;
    }
    private static long getLittleEndianLong(byte[] data, int index) {
        return ((long) data[index] & 0xff)
                | (((long) data[index + 1] & 0xff) << 8)
                | (((long) data[index + 2] & 0xff) << 16)
                | (((long) data[index + 3] & 0xff) << 24)
                | (((long) data[index + 4] & 0xff) << 32)
                | (((long) data[index + 5] & 0xff) << 40)
                | (((long) data[index + 6] & 0xff) << 48)
                | (((long) data[index + 7] & 0xff) << 56);
    }

    private static long fmix64(long k) {
        k ^= k >>> 33;
        k *= 0xff51afd7ed558ccdL;
        k ^= k >>> 33;
        k *= 0xc4ceb9fe1a85ec53L;
        k ^= k >>> 33;
        return k;
    }
}
