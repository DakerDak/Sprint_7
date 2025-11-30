package orders;

import io.qameta.allure.*;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import io.restassured.RestAssured;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;


@DisplayName("Параметризованные тесты создания заказа с разными цветами")
public class OrderCreationTest {

    private RequestSpecification requestSpec;

    @BeforeEach
    @Step("Инициализация спецификации запроса")
    public void setUp() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri("https://qa-scooter.praktikum-services.ru")
                .setBasePath("/api/v1")
                .setContentType("application/json")
                .build();
    }

    @AfterAll
    public static void tearDownGlobal() {
        RestAssured.reset();
    }

    @ParameterizedTest(name = "Создание заказа с цветом: {0}")
    @ValueSource(strings = {"BLACK", "GREY"})
    @DisplayName("Создание заказа с одним цветом")
    public void testCreateOrderWithSingleColor(String color) {
        List<String> colors = Arrays.asList(color);
        Map<String, Object> requestBody = createOrderRequestBody(colors, "Цвет: " + color);
        Response response = sendCreateOrderRequest(requestBody);

        verifyOrderCreatedSuccessfully(response);
        verifyTrackNumber(response);
    }

    @ParameterizedTest(name = "Создание заказа с комбинацией: {0}")
    @CsvSource({
            "BLACK, Один цвет BLACK",
            "GREY, Один цвет GREY",
            "BLACK_GREY, Два цвета BLACK и GREY"
    })
    @DisplayName("Создание заказа с разными комбинациями цветов")
    public void testCreateOrderWithColorCombinations(String colorString, String scenario) {
        List<String> colors = parseColorString(colorString);
        Map<String, Object> requestBody = createOrderRequestBody(colors, scenario);
        Response response = sendCreateOrderRequest(requestBody);

        verifyOrderCreatedSuccessfully(response);
        verifyTrackNumber(response);
    }

    @ParameterizedTest(name = "Создание заказа без цвета: {0}")
    @NullAndEmptySource
    @DisplayName("Создание заказа без указания цвета")
    public void testCreateOrderWithoutColor(List<String> colors) {
        String scenarioName = colors == null ? "NULL цвет" : "Пустой список цветов";
        Map<String, Object> requestBody = createOrderRequestBody(colors, scenarioName);
        Response response = sendCreateOrderRequest(requestBody);

        verifyOrderCreatedSuccessfully(response);
        verifyTrackNumber(response);
    }

    @Test
    @DisplayName("Создание заказа без поля color")
    public void testCreateOrderWithoutColorField() {
        Map<String, Object> requestBody = createBaseOrderRequestBody();
        Response response = sendCreateOrderRequest(requestBody);

        verifyOrderCreatedSuccessfully(response);
        verifyTrackNumber(response);
    }

    private List<String> parseColorString(String colorString) {
        if ("BLACK_GREY".equals(colorString)) {
            return Arrays.asList("BLACK", "GREY");
        }
        return Arrays.asList(colorString);
    }

    @Step("Создание тела запроса для заказа")
    private Map<String, Object> createOrderRequestBody(List<String> colors, String scenarioName) {
        Map<String, Object> body = createBaseOrderRequestBody();

        if (colors != null && !colors.isEmpty()) {
            body.put("color", colors);
        }

        return body;
    }

    private Map<String, Object> createBaseOrderRequestBody() {
        Map<String, Object> body = new HashMap<>();
        body.put("firstName", "Naruto");
        body.put("lastName", "Uchiha");
        body.put("address", "Konoha, 142 apt.");
        body.put("metroStation", 4);
        body.put("phone", "+7 800 355 35 35");
        body.put("rentTime", 5);
        body.put("deliveryDate", "2024-12-31");
        body.put("comment", "Saske, come back to Konoha");
        return body;
    }

    @Step("Отправка POST запроса на создание заказа")
    private Response sendCreateOrderRequest(Map<String, Object> requestBody) {
        return given()
                .spec(requestSpec)
                .body(requestBody)
                .when()
                .post("/orders");
    }

    @Step("Проверка успешного создания заказа")
    private void verifyOrderCreatedSuccessfully(Response response) {
        response.then()
                .statusCode(201)
                .body("track", notNullValue());
    }

    @Step("Проверка валидности номера трека")
    private void verifyTrackNumber(Response response) {
        int track = response.jsonPath().getInt("track");
        assertThat("Track number should be greater than 0", track, greaterThan(0));
    }
}