package com.baeldung.springai.agent;

import java.util.List;

record Offers(List<Offer> offers) {
    record Offer(
        String sharkName,
        boolean interested,
        Integer investment,
        Integer equityPercentage,
        String comment
    ) {}
}