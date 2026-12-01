package eurov2.generator;

import java.util.random.RandomGenerator;

/** Tirage uniforme d'une grille (Fisher-Yates partiel), indépendant de tout score. */
public final class UniformGridSampler {

    private UniformGridSampler() {}

    public static Grid sample(RandomGenerator random) {
        return Grid.of(pick(random, Grid.MAX_NUMBER, Grid.NUMBER_COUNT), pick(random, Grid.MAX_STAR, Grid.STAR_COUNT));
    }

    private static int[] pick(RandomGenerator random, int max, int count) {
        int[] pool = new int[max];
        for (int i = 0; i < max; i++) pool[i] = i + 1;
        for (int i = 0; i < count; i++) {
            int j = i + random.nextInt(max - i);
            int tmp = pool[i]; pool[i] = pool[j]; pool[j] = tmp;
        }
        int[] result = new int[count];
        System.arraycopy(pool, 0, result, 0, count);
        return result;
    }
}
