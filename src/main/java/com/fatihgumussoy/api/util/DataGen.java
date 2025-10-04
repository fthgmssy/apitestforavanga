package com.fatihgumussoy.api.util;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class DataGen {

    public static String isoNowZ(){
        return DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                .withZone(ZoneOffset.UTC)
                .format(Instant.now());
    }

    public static String isoNow(){ return isoNowZ(); }

    public static int randomId(){
        return ThreadLocalRandom.current().nextInt(100000, 999999);
    }

    public static String randomTitle(){ return "Book-" + randomId(); }

    public static String randomName(){ return "Name-" + randomId(); }

    private DataGen(){}
}
