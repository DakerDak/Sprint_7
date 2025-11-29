package courier;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.qameta.allure.Step;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@Epic("Courier API")
@Feature("Создание курьера")
@DisplayName("Тесты создания курьера в системе")
public class CreateCourierTests {
    private static final String CREATE_COURIER_ENDPOINT = "/api/v1/courier";

    @Before
    @Step("Инициализация базового URI и настройка фильтров Allure")
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";

        // Ключевое добавление - фильтр для интеграции Rest Assured с Allure
        RestAssured.filters(new AllureRestAssured());
    }

    @Test
    @Story("Успешное создание курьера")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Проверка успешного создания курьера с валидными данными")
    @DisplayName("Успешное создание курьера с валидными данными")
    public void testCreateCourierSuccess() {
        String login = CourierHelper.getUniqueLogin();
        String password = "1234";
        String firstName = CourierHelper.getUniqueFirstName();

        Map<String, String> requestBody = createCourierRequestBody(login, password, firstName);

        Response response = sendCreateCourierRequest(requestBody);

        verifySuccessfulCreation(response);

        CourierHelper.deleteCourierIfExists(login, password);
    }

    @Test
    @Story("Создание курьера через хелпер")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка создания курьера с использованием вспомогательного метода")
    @DisplayName("Создание курьера через вспомогательный метод")
    public void testCreateCourierUsingHelperMethod() {
        String[] courierData = CourierHelper.createTestCourier();
        String login = courierData[0];
        String password = courierData[1];

        String courierId = CourierHelper.loginCourierAndGetId(login, password);
        assertThat("Курьер должен быть создан и доступен для логина", courierId, notNullValue());

        CourierHelper.deleteCourierIfExists(login, password);
    }

    @Test
    @Story("Создание дубликата курьера")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Проверка ошибки при попытке создать курьера с уже существующим логином")
    @DisplayName("Создание курьера с дублирующимся логином")
    public void testCreateCourierDuplicateLogin() {
        String login = CourierHelper.getUniqueLogin();
        String password = "1234";
        String firstName = CourierHelper.getUniqueFirstName();

        String[] firstCourier = CourierHelper.createTestCourierWithCredentials(login, password, firstName);

        Map<String, String> secondRequestBody = createCourierRequestBody(login, "different_password", "different_name");

        Response response = sendCreateCourierRequest(secondRequestBody);

        verifyDuplicateLoginError(response);

        CourierHelper.deleteCourierIfExists(login, password);
    }

    @Test
    @Story("Создание курьера без логина")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка ошибки при создании курьера без указания логина")
    @DisplayName("Создание курьера без логина")
    public void testCreateCourierWithoutLogin() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("password", "1234");
        requestBody.put("firstName", CourierHelper.getUniqueFirstName());

        Response response = sendCreateCourierRequest(requestBody);

        verifyMissingDataError(response);
    }

    @Test
    @Story("Создание курьера без пароля")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка ошибки при создании курьера без указания пароля")
    @DisplayName("Создание курьера без пароля")
    public void testCreateCourierWithoutPassword() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", CourierHelper.getUniqueLogin());
        requestBody.put("firstName", CourierHelper.getUniqueFirstName());

        Response response = sendCreateCourierRequest(requestBody);

        verifyMissingDataError(response);
    }

    @Test
    @Story("Создание курьера без имени")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка ошибки при создании курьера без указания имени")
    @DisplayName("Создание курьера без имени")
    public void testCreateCourierWithoutFirstName() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", CourierHelper.getUniqueLogin());
        requestBody.put("password", "1234");

        Response response = sendCreateCourierRequest(requestBody);

        verifyMissingDataError(response);
    }

    @Test
    @Story("Создание курьера с пустыми полями")
    @Severity(SeverityLevel.MINOR)
    @Description("Проверка ошибки при создании курьера с пустыми полями")
    @DisplayName("Создание курьера с пустыми полями")
    public void testCreateCourierWithEmptyFields() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", "");
        requestBody.put("password", "");
        requestBody.put("firstName", "");

        Response response = sendCreateCourierRequest(requestBody);

        verifyMissingDataError(response);
    }

    @Test
    @Story("Создание курьера с null полями")
    @Severity(SeverityLevel.MINOR)
    @Description("Проверка поведения при создании курьера с null значениями полей")
    @DisplayName("Создание курьера с null полями")
    public void testCreateCourierWithNullFields() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", null);
        requestBody.put("password", null);
        requestBody.put("firstName", null);

        Response response = sendCreateCourierRequest(requestBody);

        verifyBadRequest(response);
    }

    @Step("Создание тела запроса для курьера: логин={login}, пароль={password}, имя={firstName}")
    private Map<String, String> createCourierRequestBody(String login, String password, String firstName) {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", login);
        requestBody.put("password", password);
        requestBody.put("firstName", firstName);
        return requestBody;
    }

    @Step("Отправка запроса на создание курьера")
    private Response sendCreateCourierRequest(Map<String, String> requestBody) {
        return given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post(CREATE_COURIER_ENDPOINT);
    }

    @Step("Проверка успешного создания курьера")
    private void verifySuccessfulCreation(Response response) {
        response.then()
                .statusCode(201)
                .body("ok", is(true));
    }

    @Step("Проверка ошибки дублирования логина")
    private void verifyDuplicateLoginError(Response response) {
        response.then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Step("Проверка ошибки недостаточных данных")
    private void verifyMissingDataError(Response response) {
        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Step("Проверка ошибки запроса")
    private void verifyBadRequest(Response response) {
        response.then()
                .statusCode(400)
                .body("message", notNullValue());
    }
}