package io.canvasmc.canvas.util;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Arrays;
import java.util.Comparator;
import net.minecraft.world.entity.Entity;

/**
 * Sorts entities by distance without calling a comparator per comparison. The distance goes into the upper bits of a
 * long and the list position into the lower 16, then one insertion pass over the exact values settles close calls.
 */
public final class QuartzDistanceSort {

    private static final int INDEX_BITS = 16;

    private QuartzDistanceSort() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T extends Entity> void sort(final ObjectArrayList<T> list, final Entity from) {
        final int size = list.size();
        if (size < 2) {
            return;
        }
        if (size > 1 << INDEX_BITS) {
            list.unstableSort(Comparator.comparingDouble(from::distanceToSqr));
            return;
        }
        final Object[] elements = ((ObjectArrayList)list).elements();
        final double[] distances = new double[size];
        final long[] keys = new long[size];
        for (int i = 0; i < size; ++i) {
            final double distance = from.distanceToSqr((Entity)elements[i]);
            distances[i] = distance;
            keys[i] = Double.doubleToRawLongBits(distance) & -1L << INDEX_BITS | i;
        }
        Arrays.sort(keys);
        final Object[] source = Arrays.copyOf(elements, size, Object[].class);
        final int mask = (1 << INDEX_BITS) - 1;
        for (int i = 1; i < size; ++i) {
            final long key = keys[i];
            final double distance = distances[(int)key & mask];
            int j = i - 1;
            while (j >= 0 && distances[(int)keys[j] & mask] > distance) {
                keys[j + 1] = keys[j];
                --j;
            }
            keys[j + 1] = key;
        }
        for (int i = 0; i < size; ++i) {
            elements[i] = source[(int)keys[i] & mask];
        }
    }
}
