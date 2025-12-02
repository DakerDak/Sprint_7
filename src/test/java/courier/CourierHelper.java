package courier;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;

public class CourierHelper {
    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private static final String LOGIN_COURIER_ENDPOINT = "/api/v1/courier/login";
    private static final String DELETE_COURIER_ENDPOINT = "/api/v1/courier/";
    private static final String CREATE_COURIER_ENDPOINT = "/api/v1/courier";

    static {
        RestAssured.baseURI = BASE_URL;
    }

    // Метод для удаления курьера
    public static void deleteCourierIfExists(String login, String password) {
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

    /**
     * Создает тестового курьера и возвращает массив с данными [login, password, firstName]
     */
    public static String[] createTestCourier() {
        String login = getUniqueLogin();
        String password = "1234";
        String firstName = getUniqueFirstName();

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", login);
        requestBody.put("password", password);
        requestBody.put("firstName", firstName);

        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post(CREATE_COURIER_ENDPOINT)
                .then()
                .statusCode(201);

        return new String[]{login, password, firstName};
    }

    /**
     * Создает тестового курьера с указанными credentials
     */
    public static String[] createTestCourierWithCredentials(String login, String password, String firstName) {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", login);
        requestBody.put("password", password);
        requestBody.put("firstName", firstName);

        given()
                .header("Content-Type", "application/json")
                .body(requestBody)
                .when()
                .post(CREATE_COURIER_ENDPOINT)
                .then()
                .statusCode(201);

        return new String[]{login, password, firstName};
    }

    /**
     * Логин курьера и возвращает ID
     */
    public static String loginCourierAndGetId(String login, String password) {
        Map<String, String> loginBody = new HashMap<>();
        loginBody.put("login", login);
        loginBody.put("password", password);

        Response loginResponse = given()
                .header("Content-Type", "application/json")
                .body(loginBody)
                .when()
                .post(LOGIN_COURIER_ENDPOINT);

        if (loginResponse.getStatusCode() == 200) {
            return loginResponse.jsonPath().getString("id");
        }
        return null;
    }

    /**
     * Генерирует уникальный логин
     */
    public static String getUniqueLogin() {
        return "autotest_" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Генерирует уникальное имя
     */
    public static String getUniqueFirstName() {
        return "Courier_" + UUID.randomUUID().toString().substring(0, 8);
    }
}