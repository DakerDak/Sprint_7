package courier;

import io.qameta.allure.*;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Order;


import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;


@DisplayName("Тесты создания курьера в системе")
public class CreateCourierTests {
    private static final String CREATE_COURIER_ENDPOINT = "/api/v1/courier";
    private RequestSpecification requestSpec;

    @BeforeEach
    @Step("Инициализация базового URI")
    public void setUp() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri("https://qa-scooter.praktikum-services.ru")
                .setContentType("application/json")
                .build();
    }

    @AfterAll
    public static void tearDownGlobal() {
        io.restassured.RestAssured.reset();
    }

    @Test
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
    @Description("Проверка ошибки при попытке создать курьера с уже существующим логином")
    @DisplayName("Создание курьера с дублирующимся логином")
    public void testCreateCourierDuplicateLogin() {
        String login = CourierHelper.getUniqueLogin();
        String password = "1234";
        String firstName = CourierHelper.getUniqueFirstName();

        CourierHelper.createTestCourierWithCredentials(login, password, firstName);
        Map<String, String> secondRequestBody = createCourierRequestBody(login, "different_password", "different_name");
        Response response = sendCreateCourierRequest(secondRequestBody);
        verifyDuplicateLoginError(response);

        CourierHelper.deleteCourierIfExists(login, password);
    }

    @Test
    @Description("Проверка ошибки при создании курьера без указания обязательных полей")
    @DisplayName("Создание курьера без обязательных полей")
    public void testCreateCourierWithoutRequiredFields() {
        testCreateCourierWithoutLogin();
        testCreateCourierWithoutPassword();
    }

    //тут на самом деле не понятно как должна вести себя система, в документации поле firstName обязательное, но в описании
    //если запрос без логина и пароля(про имя не говорится) возвразщает 400.Так что если тут должно возврщатся 400, а по факту возвращается 201,то это бага
    @Test
    @DisplayName("Создание курьера без обязательного имени - ошибка")
    public void testCreateCourierWithoutRequiredFirstName() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", CourierHelper.getUniqueLogin());
        requestBody.put("password", "1234");
        Response response = sendCreateCourierRequest(requestBody);
        response.then().statusCode(400);
    }

    @Test
    @Description("Проверка ошибки при создании курьера с пустыми полями")
    @DisplayName("Создание курьера с пустыми полями")
    public void testCreateCourierWithEmptyFields() {
        Map<String, String> requestBody = createCourierRequestBody("", "", "");
        Response response = sendCreateCourierRequest(requestBody);
        verifyMissingDataError(response);
    }



    private void testCreateCourierWithoutLogin() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("password", "1234");
        requestBody.put("firstName", CourierHelper.getUniqueFirstName());

        Response response = sendCreateCourierRequest(requestBody);
        verifyMissingDataError(response);
    }

    private void testCreateCourierWithoutPassword() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", CourierHelper.getUniqueLogin());
        requestBody.put("firstName", CourierHelper.getUniqueFirstName());

        Response response = sendCreateCourierRequest(requestBody);
        verifyMissingDataError(response);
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
                .spec(requestSpec)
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