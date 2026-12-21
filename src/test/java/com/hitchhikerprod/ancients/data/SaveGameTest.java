package com.hitchhikerprod.ancients.data;

import javafx.util.Pair;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SaveGameTest {
    @Test
    void rotateRoundTrip() {
        final RandomGenerator rand = RandomGeneratorFactory.getDefault().create();
        final int[] randomInts = Random.from(rand).ints(0, 20).limit(25).toArray();
        int index = 0;
        for (SaveGame.Facing f : SaveGame.Facing.values()) {
            final Pair<Integer, Integer> rotated = SaveGame.rotate(f, randomInts[index], randomInts[index + 1]);
            final Pair<Integer, Integer> unrotated = SaveGame.unrotate(f, rotated.getKey(), rotated.getValue());
            assertEquals(randomInts[index], unrotated.getKey());
            assertEquals(randomInts[index + 1], unrotated.getValue());
            index += 2;
        }
    }
}
