package com.avito.qa.dto;

public record AdvertisementResponse(
    String createdAt,
    String id,
    String name,
    Integer price,
    Integer sellerId,
    StatisticsResponse statistics
){}
