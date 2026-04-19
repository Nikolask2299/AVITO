package com.avito.qa.tests;

import java.util.UUID;

import static org.hamcrest.CoreMatchers.equalTo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.avito.qa.config.ApiConfig;
import com.avito.qa.dto.AdvertisementRequest;
import com.avito.qa.dto.StatisticsResponse;
import com.avito.qa.utils.DataGenerator;
import com.avito.qa.utils.ExtractID;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Step;
import static io.restassured.RestAssured.given;

@Epic("Тестирование API/2")
@Feature("item/id")
public class TestAPI_2_item_DeleteAdvert {

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Удаление объявления")
    void deleteAdvertSuccess() {
        String itemId = createItemAndGetID();

        given(ApiConfig.spec_v2())
                .when()
                .pathParam("id", itemId)
                .delete("/item/{id}")
                .then()
                .statusCode(200);
        
        given(ApiConfig.spec_v1())
                .when()
                .pathParam("id", itemId)
                .get("/item/{id}")
                .then()
                .statusCode(404)
                .body("result.message", equalTo("item " + itemId + " not found"));     
    }


    @ParameterizedTest(name="Невалидный ID: {0} -> 400 Bad Request")
    @ValueSource(strings = {"999999999999999999999999999999999", "not-uud", "123r1234-e12g-12n4-t456-123456789000X"})
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Удаление объявления с невалидным Id")
    void deleteAdvertFail(String invalidId) {
        given(ApiConfig.spec_v2())
                .when()
                .pathParam("id", invalidId)
                .delete("/item/{id}")
                .then()
                .statusCode(400)
                .body("result.message", equalTo("переданный id айтема некорректный"));
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Удаление объявления с несуществующим Id")
    void deleteAdvertNotFound() {
        String id = UUID.randomUUID().toString();

        given(ApiConfig.spec_v2())
                .when()
                .pathParam("id", id)
                .delete("/item/{id}")
                .then()
                .statusCode(404)
                .body("result.message", equalTo(""));
    }


    @Step("Создание объявления")
    private String createItemAndGetID() {
        AdvertisementRequest request = new AdvertisementRequest(
                DataGenerator.randomSellerId(),
                DataGenerator.randomAdvertName(),
                10000,
                new StatisticsResponse(1, 1, 1)
        );

        var response = given(ApiConfig.spec_v1())
                .body(request)
                .when()
                .post("/item")
                .then()
                .statusCode(200)
                .extract()
                .response();

        return ExtractID.extractIDfromStatus(response.path("status"));
    }
}