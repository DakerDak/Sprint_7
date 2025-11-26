import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
public class CreateCourierTests {
    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private static final String CREATE_COURIER_ENDPOINT = "/api/v1/courier";
    private static final String LOGIN_COURIER_ENDPOINT = "/api/v1/courier/login";
    private static final String DELETE_COURIER_ENDPOINT = "/api/v1/courier/";

    // Генерируем уникальные данные для каждого теста
    private String getUniqueLogin() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private String getUniqueFirstName() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    @Before
    public void setUp() {
        RestAssured.baseURI = BASE_URL;
    }

    @Test
    public void testCreateCourierSuccess() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", getUniqueLogin());
        requestBody.put("password", "1234");
        requestBody.put("firstName", getUniqueFirstName());

        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post(CREATE_COURIER_ENDPOINT)
                .then()
                .statusCode(201)
                .body("ok", is(true));
    }

    @Test
    public void testCreateCourierDuplicateLogin() {
        String login = getUniqueLogin();
        String password = "1234";
        String firstName = getUniqueFirstName();

        // Сначала создаем курьера
        Map<String, String> firstRequestBody = new HashMap<>();
        firstRequestBody.put("login", login);
        firstRequestBody.put("password", password);
        firstRequestBody.put("firstName", firstName);

        given()
                .header("Content-Type", "application/json")
                .body(firstRequestBody)
                .when()
                .post(CREATE_COURIER_ENDPOINT);

        // Пытаемся создать курьера с тем же логином
        Map<String, String> secondRequestBody = new HashMap<>();
        secondRequestBody.put("login", login);
        secondRequestBody.put("password", "different_password");
        secondRequestBody.put("firstName", "different_name");

        given()
                .header("Content-Type", "application/json")
                .body(secondRequestBody)
                .when()
                .post(CREATE_COURIER_ENDPOINT)
                .then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));


        // Очистка
        deleteCourierIfExists(login, password);
    }

    @Test
    public void testCreateCourierWithoutLogin() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("password", "1234");
        requestBody.put("firstName", getUniqueFirstName());

        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post(CREATE_COURIER_ENDPOINT)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    public void testCreateCourierWithoutPassword() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", getUniqueLogin());
        requestBody.put("firstName", getUniqueFirstName());

        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post(CREATE_COURIER_ENDPOINT)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
    //тут на самом деле не понятно как должна вести себя система, в документации поле firstName обязательное, но в описании
    //запрос без логина и пароля(про имя не говорится) возвразщает 400.Так что если тут должно возврщатся 400, а по факту возвращается 201,то это бага
    @Test
    public void testCreateCourierWithoutFirstName() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", getUniqueLogin());
        requestBody.put("password", "1234");

        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post(CREATE_COURIER_ENDPOINT)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }


    @Test
    public void testCreateCourierWithEmptyFields() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", "");
        requestBody.put("password", "");
        requestBody.put("firstName", "");

        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post(CREATE_COURIER_ENDPOINT)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    public void testCreateCourierWithNullFields() {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", null);
        requestBody.put("password", null);
        requestBody.put("firstName", null);

        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post(CREATE_COURIER_ENDPOINT)
                .then()
                .statusCode(400)
                .body("message", notNullValue());
    }



    // Метод для удаления курьера
    private void deleteCourierIfExists(String login, String password) {
        try {
            Map<String, String> loginBody = new HashMap<>();
            loginBody.put("login", login);
            loginBody.put("password", password);

            Response loginResponse = given()
                    .header("Content-Type", "application/json")
                    .body(loginBody)
                    .when()
                    .post(LOGIN_COURIER_ENDPOINT);

            if (loginResponse.getStatusCode() == 200) {
                String courierId = loginResponse.jsonPath().getString("id");

                given()
                        .when()
                        .delete(DELETE_COURIER_ENDPOINT + courierId)
                        .then()
                        .statusCode(200);
            }
        } catch (Exception e) {
            System.out.println("Courier doesn't exist or couldn't be deleted: " + e.getMessage());
        }
    }
}
