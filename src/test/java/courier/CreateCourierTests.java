package courier;

import io.qameta.allure.*;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;


import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;


@DisplayName("Тесты создания курьера в системе")
public class CreateCourierTests {
    private static final String CREATE_COURIER_ENDPOINT = "/api/v1/courier";
    private RequestSpecification requestSpec;
    private String login;
    private String password;

    @BeforeEach
    @Step("Инициализация базового URI")
    public void setUp() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri("https://qa-scooter.praktikum-services.ru")
                .setContentType("application/json")
                .build();
    }
    @AfterEach
    @Step("Очистка тестовых данных после теста")
    public void tearDown() {
        // Удаляем курьера, если он был создан в тесте
        if (login != null && password != null) {
            try {

                CourierHelper.deleteCourierIfExists(login, password);
                System.out.println("Курьер успешно удален: " + login);
            } catch (Exception e) {
                System.err.println("Ошибка при удалении курьера " + login + ": " + e.getMessage());
            }
        } else {
            System.out.println("Удаление курьера не требуется (логин или пароль не указаны)");
        }
    }
    @AfterAll
    public static void tearDownGlobal() {
        io.restassured.RestAssured.reset();
    }

    @Test
    @Description("Проверка успешного создания курьера с валидными данными")
    @DisplayName("Успешное создание курьера с валидными данными")
    public void testCreateCourierSuccess() {
        login = CourierHelper.getUniqueLogin();
        password = "1234";
        String firstName = CourierHelper.getUniqueFirstName();

        Map<String, String> requestBody = createCourierRequestBody(login, password, firstName);
        Response response = sendCreateCourierRequest(requestBody);
        verifySuccessfulCreation(response);


    }

    @Test
    @Description("Проверка создания курьера с использованием вспомогательного метода")
    @DisplayName("Создание курьера через вспомогательный метод")
    public void testCreateCourierUsingHelperMethod() {
        String[] courierData = CourierHelper.createTestCourier();
        login = courierData[0];
        password = courierData[1];

        String courierId = CourierHelper.loginCourierAndGetId(login, password);
        assertThat("Курьер должен быть создан и доступен для логина", courierId, notNullValue());

    }

    @Test
    @Description("Проверка ошибки при попытке создать курьера с уже существующим логином")
    @DisplayName("Создание курьера с дублирующимся логином")
    public void testCreateCourierDuplicateLogin() {
        login = CourierHelper.getUniqueLogin();
        password = "1234";
        String firstName = CourierHelper.getUniqueFirstName();

        CourierHelper.createTestCourierWithCredentials(login, password, firstName);
        Map<String, String> secondRequestBody = createCourierRequestBody(login, "different_password", "different_name");
        Response response = sendCreateCourierRequest(secondRequestBody);
        verifyDuplicateLoginError(response);


    }

    @Test
    @Description("Проверка ошибки при создании курьера без указания обязательных полей")
    @DisplayName("Создание курьера без обязательных полей")
    public void testCreateCourierWithoutRequiredFields() {
        login = null;
        password = null;
        testCreateCourierWithoutLogin();
        testCreateCourierWithoutPassword();
    }

    //тут на самом деле не понятно как должна вести себя система, в документации поле firstName обязательное, но в описании
    //если запрос без логина и пароля(про имя не говорится) возвразщает 400.Так что если тут должно возврщатся 400, а по факту возвращается 201,то это бага
    @Test
    @DisplayName("Создание курьера без обязательного имени - ошибка")
    public void testCreateCourierWithoutRequiredFirstName() {
        // Сохраняем логин в переменную класса на случай бага
        login = CourierHelper.getUniqueLogin();
        password = "1234";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", login);
        requestBody.put("password", password);
        Response response = sendCreateCourierRequest(requestBody);
        response.then().statusCode(400);
    }

    @Test
    @Description("Проверка ошибки при создании курьера с пустыми полями")
    @DisplayName("Создание курьера с пустыми полями")
    public void testCreateCourierWithEmptyFields() {
        // Для пустых полей сбрасываем переменные
        login = null;
        password = null;

        Map<String, String> requestBody = createCourierRequestBody("", "", "");
        Response response = sendCreateCourierRequest(requestBody);
        verifyMissingDataError(response);
    }



    private void testCreateCourierWithoutLogin() {
        // Генерируем и сохраняем логин на случай бага
        String tempLogin = CourierHelper.getUniqueLogin();
        String tempPassword = "1234";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("password", tempPassword);
        requestBody.put("firstName", CourierHelper.getUniqueFirstName());

        Response response = sendCreateCourierRequest(requestBody);
        verifyMissingDataError(response);

        // Проверяем, не создался ли курьер (баг)
        checkForUnexpectedCourier(tempLogin, tempPassword);
    }

    private void testCreateCourierWithoutPassword() {
        // Генерируем и сохраняем логин на случай бага
        String tempLogin = CourierHelper.getUniqueLogin();
        String tempPassword = "1234";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", tempLogin);
        requestBody.put("firstName", CourierHelper.getUniqueFirstName());

        Response response = sendCreateCourierRequest(requestBody);
        verifyMissingDataError(response);

        // Проверяем, не создался ли курьер (баг)
        checkForUnexpectedCourier(tempLogin, tempPassword);
    }

    private void checkForUnexpectedCourier(String login, String password) {
        try {
            // Пробуем залогиниться - если получится, значит курьер создался (баг)
            String courierId = CourierHelper.loginCourierAndGetId(login, password);
            if (courierId != null) {
                System.out.println("БАГ! Курьер создался без обязательных полей: " + login);
                System.out.println("Удаляю ошибочно созданного курьера");
                CourierHelper.deleteCourierIfExists(login, password);
            }
        } catch (Exception e) {
            // Ожидаемо - курьер не создан
        }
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