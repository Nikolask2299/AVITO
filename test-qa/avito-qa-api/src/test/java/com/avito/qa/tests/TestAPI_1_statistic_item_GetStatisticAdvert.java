package com.avito.qa.tests;

import java.util.UUID;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

@Epic("Тестирование API/1")
@Feature("statistic/id")
public class TestAPI_1_statistic_item_GetStatisticAdvert {
    
    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Получение статистики объявления")
    void getStatisticAdvertSuccess() {
        String itemId = createItemAndGetID();

        var response = given(ApiConfig.spec_v1())
                .when()
                .pathParam("id", itemId)
                .get("/statistic/{id}")
                .then()
                .statusCode(200)
                .contentType("application/json")
                .extract()
                .jsonPath()
                .getList("$", StatisticsResponse.class);

        assertNotNull(response);
        
        if (!response.isEmpty()) {
            StatisticsResponse statistic = response.get(0);
            assertAll("Валидация ответа",
                    () -> assertNotNull(statistic.likes()),
                    () -> assertNotNull(statistic.contacts()),
                    () -> assertNotNull(statistic.viewCount()));
        }
    }

    @ParameterizedTest(name="Невалидный ID: {0} -> 400 Bad Request")
    @ValueSource(strings = {"999999999999999999999999999999999", "not-uud", "123r1234-e12g-12n4-t456-123456789000X"})
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Получение статистики объявления с невалидным Id")
    void getStatisticAdvertFail(String invalidId) {
        given(ApiConfig.spec_v1())
                .when()
                .pathParam("id", invalidId)
                .get("/statistic/{id}")
                .then()
                .statusCode(400)
                .body("result.message", equalTo("передан некорректный идентификатор объявления"));

    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Получение статистики объявления с несуществующим Id")
    void getStatisticAdvertNotFound() {
        String id = UUID.randomUUID().toString();
        given(ApiConfig.spec_v1())
                .when()
                .pathParam("id", id)
                .get("/statistic/{id}")
                .then()
                .statusCode(404)
                .body("result.message", equalTo("statistic " + id + " not found"));
        
    }

    @Step("Создание объявления")
    private String createItemAndGetID() {
        AdvertisementRequest request = new AdvertisementRequest(
                DataGenerator.randomSellerId(),
                "Тестовый товар",
                10000,
                new StatisticsResponse(DataGenerator.randomStat(), DataGenerator.randomStat(), DataGenerator.randomStat())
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