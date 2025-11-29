package courier;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@DisplayName("Тесты авторизации курьера в системе")
public class CourierLoginTest {

    private static final String LOGIN_COURIER_ENDPOINT = "/api/v1/courier/login";

    private String testLogin;
    private String testPassword;
    private String testFirstName;

    @Before
    @Step("Настройка тестового окружения - создание тестового курьера")
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";

        String[] courierData = CourierHelper.createTestCourier();
        testLogin = courierData[0];
        testPassword = courierData[1];
        testFirstName = courierData[2];
    }

    @After
    @Step("Очистка тестовых данных - удаление тестового курьера")
    public void tearDown() {
        CourierHelper.deleteCourierIfExists(testLogin, testPassword);
    }

    @Test
    @DisplayName("Успешная авторизация курьера с валидными данными")
    @Description("Проверка, что курьер может успешно авторизоваться с правильным логином и паролем")
    public void testSuccessfulLogin() {
        Map<String, String> loginData = createLoginData(testLogin, testPassword);

        performLoginRequest(loginData)
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Авторизация с неверным паролем")
    @Description("Проверка ошибки при попытке авторизации с неправильным паролем")
    public void testLoginWithWrongPassword() {
        Map<String, String> loginData = createLoginData(testLogin, "wrongpassword");

        performLoginRequest(loginData)
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация без указания логина")
    @Description("Проверка ошибки при попытке авторизации без обязательного поля 'login'")
    public void testLoginWithoutLoginField() {
        Map<String, String> loginData = new HashMap<>();
        loginData.put("password", testPassword);

        performLoginRequest(loginData)
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

//    @Test
//    @DisplayName("Авторизация без указания пароля")
//    @Description("Проверка ошибки при попытке авторизации без обязательного поля 'password'")
//    public void testLoginWithoutPasswordField() {
//        Map<String, String> loginData = new HashMap<>();
//        loginData.put("login", testLogin);
//
//        performLoginRequest(loginData)
//                .statusCode(400)
//                .body("message", equalTo("Недостаточно данных для входа"));
//    }

    @Test
    @DisplayName("Авторизация несуществующего пользователя")
    @Description("Проверка ошибки при попытке авторизации несуществующего курьера")
    public void testLoginWithNonExistentUser() {
        String nonExistentLogin = CourierHelper.getUniqueLogin();
        Map<String, String> loginData = createLoginData(nonExistentLogin, "1234");

        performLoginRequest(loginData)
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Извлечение ID курьера после успешной авторизации")
    @Description("Проверка, что после успешной авторизации возвращается валидный ID курьера")
    public void testLoginAndExtractId() {
        Map<String, String> loginData = createLoginData(testLogin, testPassword);

        Response response = performLoginRequest(loginData)
                .extract().response();

        int courierId = extractCourierId(response);
        assertThat(courierId, greaterThan(0));
    }

    @Test
    @DisplayName("Авторизация с пустыми полями")
    @Description("Проверка ошибки при попытке авторизации с пустыми логином и паролем")
    public void testLoginWithEmptyFields() {
        Map<String, String> loginData = createLoginData("", "");

        performLoginRequest(loginData)
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация через вспомогательный метод")
    @Description("Проверка авторизации с использованием вспомогательного метода из CourierHelper")
    public void testLoginUsingHelperMethod() {
        String courierId = CourierHelper.loginCourierAndGetId(testLogin, testPassword);
        verifyCourierId(courierId);
    }

    @Step("Создание данных для авторизации: логин = {login}")
    private Map<String, String> createLoginData(String login, String password) {
        Map<String, String> loginData = new HashMap<>();
        loginData.put("login", login);
        loginData.put("password", password);
        return loginData;
    }

    @Step("Выполнение запроса на авторизацию курьера")
    private io.restassured.response.ValidatableResponse performLoginRequest(Map<String, String> loginData) {
        return given()
                .header("Content-Type", "application/json")
                .body(loginData)
                .when()
                .post(LOGIN_COURIER_ENDPOINT)
                .then();
    }

    @Step("Извлечение ID курьера из ответа")
    private int extractCourierId(Response response) {
        return response.path("id");
    }

    @Step("Проверка валидности ID курьера: {courierId}")
    private void verifyCourierId(String courierId) {
        assertThat(courierId, notNullValue());
        assertThat(Integer.parseInt(courierId), greaterThan(0));
    }
}