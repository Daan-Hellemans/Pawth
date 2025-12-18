package be.kdg.integration3.pawth.util;

import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

@Component("adHelper")
public class AdHelper {

    public int randomH() {
        return ThreadLocalRandom.current().nextInt(0, 16);
    }

    public int randomV() {
        return ThreadLocalRandom.current().nextInt(0, 16);
    }

}