package com.avito.qa.dto;

public record AdvertisementRequest(
    Integer sellerID,
    String name,
    Integer price,
    StatisticsResponse statistics
) {}
