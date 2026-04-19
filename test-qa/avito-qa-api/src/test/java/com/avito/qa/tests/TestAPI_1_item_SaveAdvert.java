package com.avito.qa.tests;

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
import com.avito.qa.utils.ExtractID;

import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Step;
import static io.restassured.RestAssured.given;

@Epic("Тестирование API/1")
@Feature("item")
public class TestAPI_1_item_SaveAdvert {


    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Создание объявления -> 200 OK")
    void saveAdvertSuccess() {
        AdvertisementRequest advertisementRequest = new AdvertisementRequest(
            DataGenerator.randomSellerId(),
            DataGenerator.randomAdvertName(),
            DataGenerator.randomAdvertPrice(),
            new StatisticsResponse(10, 10, 10)
        );

        Allure.parameter("sellerId", advertisementRequest.sellerID().toString());
        Allure.parameter("name", advertisementRequest.name());
        Allure.parameter("price", advertisementRequest.price().toString());

        var response = given(ApiConfig.spec_v1())
                .body(advertisementRequest)
                .when()
                .post("/item")
                .then()
                .statusCode(200)
                .extract()
                .response();

       
        String itemId = ExtractID.extractIDfromStatus(response.path("status"));
        assertThat(itemId).isNotBlank();
        Allure.parameter("itemId", itemId);
       
        AdvertisementResponse advertisementResponse = getAdvertId(itemId);
        assertThat(advertisementResponse).isNotNull();

        assertAll("Валидация ответа",
                () -> assertThat(advertisementResponse.id()).isEqualTo(itemId),
                () -> assertThat(advertisementResponse.name()).isEqualTo(advertisementRequest.name()),
                () -> assertThat(advertisementResponse.price()).isEqualTo(advertisementRequest.price()),
                () -> assertThat(advertisementResponse.sellerId()).isEqualTo(advertisementRequest.sellerID()),
                () -> assertThat(advertisementResponse.statistics()).isEqualTo(advertisementRequest.statistics()),
                () -> assertThat(advertisementResponse.createdAt()).isNotBlank()
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Создание объявления с невалидными параметрами")
    void saveAdvertFail() {
        AdvertisementRequest advertisementRequest = new AdvertisementRequest(
                999999999,
                "",
                -1654645645,
                new StatisticsResponse(10, 10, 10)
        );

        given(ApiConfig.spec_v1())
                .body(advertisementRequest)
                .when()
                .post("/item")
                .then()
                .statusCode(400)
                .body("result.message", equalTo("поле name обязательно"));
    }

    @Step("Получение объявления по ID")
    private AdvertisementResponse getAdvertId(String itemId) {
        var response = given(ApiConfig.spec_v1())
                .when()
                .pathParam("id", itemId)
                .get("/item/{id}")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getList("$", AdvertisementResponse.class).get(0);

        return response;
    }
    
}
