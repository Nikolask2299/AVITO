package com.avito.qa.utils;

import java.util.Random;

public class DataGenerator {
    private static final Random rand = new Random();

    public static Integer randomSellerId() {
        return rand.nextInt(888889) + 111111;
    }

    public static String randomAdvertName() {
        byte[] array = new byte[20];
        for (int i = 0; i < 20; i++) {
            array[i] = (byte) rand.nextInt(256);
        }

        return new String(array);
    }

    public static Integer randomStat(){
        return rand.nextInt(10000000);
    }

    public static Integer randomAdvertPrice() {
        return rand.nextInt(10000000);
    }
}
