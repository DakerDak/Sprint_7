package orders;

import io.qameta.allure.*;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;

@RunWith(Parameterized.class)
@Epic("Orders API")
@Feature("Создание заказа")
@Story("Создание заказа с разными цветами")
@DisplayName("Параметризованные тесты создания заказа с разными цветами")
public class OrderCreationTest {

    private List<String> colors;
    private String scenarioName;

    public OrderCreationTest(List<String> colors, String scenarioName) {
        this.colors = colors;
        this.scenarioName = scenarioName;
    }

    @Before
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
        RestAssured.filters(new AllureRestAssured());
    }

    @Parameterized.Parameters(name = "{index}: Создание заказа с цветом ({1})")
    public static Collection<Object[]> testData() {
        return Arrays.asList(new Object[][]{
                {Arrays.asList("BLACK"), "BLACK"},
                {Arrays.asList("GREY"), "GREY"},
                {Arrays.asList("BLACK", "GREY"), "BLACK_GREY"},
                {Arrays.asList(), "NO_COLOR"},
                {null, "NULL_COLOR"}
        });
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("Создание заказа с разными цветами самоката")
    @DisplayName("Создание заказа - ")
    public void testCreateOrderWithColors() {
        // Динамически обновляем имя теста для Allure
        setDynamicTestName("Создание заказа с цветом (" + scenarioName + ")");

        Map<String, Object> requestBody = createOrderRequestBody(colors);
        Response response = sendCreateOrderRequest(requestBody);
        verifyOrderCreatedSuccessfully(response);

        int track = extractTrackNumber(response);
        verifyTrackNumber(track);
        logTestDetails(colors, track);
    }

    @Step("Установка динамического имени теста: {testName}")
    private void setDynamicTestName(String testName) {
        Allure.getLifecycle().updateTestCase(testResult -> {
            testResult.setName(testName);
        });

        // Также добавляем параметры как вложения для лучшей видимости
        Allure.addAttachment("Параметры теста",
                "text/plain",
                "Сценарий: " + scenarioName + "\n" +
                        "Цвета: " + colors);
    }

    @Step("Создание тела запроса для заказа с цветами: {colors}")
    private Map<String, Object> createOrderRequestBody(List<String> colors) {
        Map<String, Object> body = new HashMap<>();
        body.put("firstName", "Naruto");
        body.put("lastName", "Uchiha");
        body.put("address", "Konoha, 142 apt.");
        body.put("metroStation", 4);
        body.put("phone", "+7 800 355 35 35");
        body.put("rentTime", 5);
        body.put("deliveryDate", "2020-06-06");
        body.put("comment", "Saske, come back to Konoha");

        if (colors != null) {
            body.put("color", colors);
        }

        return body;
    }

    @Step("Отправка POST запроса на создание заказа")
    private Response sendCreateOrderRequest(Map<String, Object> requestBody) {
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .post("/api/v1/orders");
    }

    @Step("Проверка успешного создания заказа")
    private void verifyOrderCreatedSuccessfully(Response response) {
        response.then()
                .statusCode(201)
                .body("track", notNullValue());
    }

    @Step("Извлечение номера трека заказа из ответа")
    private int extractTrackNumber(Response response) {
        return response.jsonPath().getInt("track");
    }

    @Step("Проверка валидности номера трека: {track}")
    private void verifyTrackNumber(int track) {
        assertThat("Track number should be greater than 0", track, greaterThan(0));
    }

    @Step("Логирование деталей теста: цвета = {colors}, трек = {track}")
    private void logTestDetails(List<String> colors, int track) {
        Allure.addAttachment("Результаты теста",
                "text/plain",
                "Сценарий: " + scenarioName + "\n" +
                        "Цвета: " + colors + "\n" +
                        "Номер трека: " + track + "\n" +
                        "Статус: УСПЕШНО");
    }
}