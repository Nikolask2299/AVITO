package com.avito.qa.tests;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.avito.qa.config.ApiConfig;
import com.avito.qa.dto.AdvertisementRequest;
import com.avito.qa.dto.AdvertisementResponse;
import com.avito.qa.dto.StatisticsResponse;
import com.avito.qa.utils.DataGenerator;

import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import static io.restassured.RestAssured.given;

@Epic("Тестирование API/1")
@Feature("sellerID/item")
public class TestAPI_1_seller_item_GetAllAdvertSeller {

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Получение всех объявлений продавца")
    void getAllAdvertSellerSuccess() {
        Integer sellerId = DataGenerator.randomSellerId();

        Allure.parameter("sellerId", String.valueOf(sellerId));

        AdvertisementRequest advertisementRequest1 = new AdvertisementRequest(
            sellerId,
            DataGenerator.randomAdvertName(),
            DataGenerator.randomAdvertPrice(),
            new StatisticsResponse(10, 10, 10)
        );

        given(ApiConfig.spec_v1())
                .body(advertisementRequest1)
                .when()
                .post("/item")
                .then()
                .statusCode(200)
                .extract()
                .response();

        AdvertisementRequest advertisementRequest2 = new AdvertisementRequest(
            sellerId,
            DataGenerator.randomAdvertName(),
            DataGenerator.randomAdvertPrice(),
            new StatisticsResponse(10, 10, 10)
        );

       given(ApiConfig.spec_v1())
                .body(advertisementRequest2)
                .when()
                .post("/item")
                .then()
                .statusCode(200)
                .extract()
                .response();

        var response = given(ApiConfig.spec_v1())
                .when()
                .pathParam("sellerID", sellerId)
                .get("/{sellerID}/item")
                .then()
                .statusCode(200)
                .extract()
                .response();

        List<AdvertisementResponse> listAdvert = response.jsonPath().getList("$", AdvertisementResponse.class);
        assertThat(listAdvert).isNotEmpty();

        assertAll("Валидация ответа ",
                () -> assertThat(listAdvert).hasSize(2),
                () -> assertThat(listAdvert).extracting("name")
                        .contains(advertisementRequest1.name(), advertisementRequest2.name()),
                () -> assertThat(listAdvert).extracting("price")
                        .contains(advertisementRequest1.price(), advertisementRequest2.price()),
                () -> assertThat(listAdvert).extracting("sellerId").containsExactlyInAnyOrder(sellerId)
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Получение всех объявлений продавца с невалидным sellerID")
    void getAllAdvertSellerFail() {
    
       given(ApiConfig.spec_v1())
                .when()
                .pathParam("sellerID", "999999999999999999999999999999999")
                .get("/{sellerID}/item")
                .then()
                .statusCode(400)
                .body("result.message", equalTo("передан некорректный идентификатор продавца"));
    }
}