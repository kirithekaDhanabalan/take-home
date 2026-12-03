package com.gigworker.finance.karate;

import com.intuit.karate.junit5.Karate;

class KarateTest {

    @Karate.Test
    Karate runFeatures() {
        return Karate.run("classpath:features").relativeTo(getClass());
    }
}
