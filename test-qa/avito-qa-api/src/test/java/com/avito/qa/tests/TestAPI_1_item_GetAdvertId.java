package com.avito.qa.tests;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.avito.qa.config.ApiConfig;
import com.avito.qa.dto.AdvertisementRequest;
import com.avito.qa.dto.AdvertisementResponse;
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
@Feature("item/id")
public class TestAPI_1_item_GetAdvertId {

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Получение объявления по ID -> 200 OK")
    void getAdvertIdSuccess() {
        AdvertisementResponse advertisement = createItem();

        var response = given(ApiConfig.spec_v1())
                .when()
                .pathParam("id", advertisement.id())
                .get("/item/{id}")
                .then()
                .statusCode(200)
                .contentType("application/json")
                .extract()
                .response();

        var advertList = response.jsonPath().getList("$", AdvertisementResponse.class);
       
        assertThat(advertList).isNotEmpty();
        
        AdvertisementResponse actual = advertList.get(0);
        
        assertAll("Валидация ответа",
                () -> assertThat(actual.id()).isEqualTo(advertisement.id()),
                () -> assertThat(actual.name()).isEqualTo(advertisement.name()),
                () -> assertThat(actual.price()).isEqualTo(advertisement.price()),
                () -> assertThat(actual.sellerId()).isEqualTo(advertisement.sellerId()),
                () -> assertThat(actual.createdAt()).isNotBlank()
        );
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Получение объявления по ID с повторным запросом -> 200 OK")
    void getAdvertIdempotent() {
        String itemId = createItem().id();

        var response1 = given(ApiConfig.spec_v1())
                        .when()
                        .pathParam("id", itemId)
                        .get("/item/{id}")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

        var response2 = given(ApiConfig.spec_v1())
                        .when()
                        .pathParam("id", itemId)
                        .get("/item/{id}")
                        .then()
                        .statusCode(200)
                        .extract()
                        .response();

        assertAll("Валидация ответа",
                () -> assertThat(response1.body().asString()).isEqualTo(response2.body().asString())
        );
    }


    @ParameterizedTest(name="Невалидный ID: {0} -> 400 Bad Request")
    @ValueSource(strings = {"999999999999999999999999999999999", "not-uud", "123r1234-e12g-12n4-t456-123456789000X"})
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Получение объявления по ID с невалидным ID -> 400")
    void getAdvertIdFail(String invalidId) {
        given(ApiConfig.spec_v1())
                .pathParam("id", invalidId)
                .when().get("/item/{id}")
                .then()
                .statusCode(400)
                .body("result.message", equalTo("ID айтема не UUID: " + invalidId));
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Получение объявления по несуществующему ID -> 404 NotFound")
    void getAdvertIdNotFound() {
        String id = UUID.randomUUID().toString();
        given(ApiConfig.spec_v1())
                .pathParam("id", id)
                .when().get("/item/{id}")
                .then()
                .statusCode(404)
                .body("result.message", equalTo("item " + id + " not found"));
    }

    
    @Step("Создание объявления")
    private AdvertisementResponse createItem() {
        AdvertisementRequest request = new AdvertisementRequest(
                DataGenerator.randomSellerId(),
                "TestItem_" + UUID.randomUUID().toString(),
                100000000,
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

        String itemId = ExtractID.extractIDfromStatus(response.path("status"));
        return new AdvertisementResponse(
                "",
                itemId,
                request.name(),
                request.price(),
                request.sellerID(),
                request.statistics()
        );
    }

}