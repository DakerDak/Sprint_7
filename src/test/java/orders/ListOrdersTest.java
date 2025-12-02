package orders;

import io.qameta.allure.*;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import io.restassured.RestAssured;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;





@DisplayName("Тесты получения списка заказов")
public class ListOrdersTest {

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

    @Test
    @Description("Проверка структуры ответа и всех обязательных полей при получении списка заказов")
    @DisplayName("Проверка структуры ответа и обязательных полей заказов")
    public void testResponseStructureAndAllFields() {
        OrdersResponse response = sendGetOrdersRequest();

        verifyResponseStructure(response);
        verifyOrdersDataExists(response);
        verifyFirstOrderFields(response.getOrders()[0]);
    }

    @Test
    @Description("Проверка ошибки 404 при запросе списка заказов для несуществующего курьера")
    @DisplayName("Проверка ошибки 404 для несуществующего курьера")
    public void testErrorForNonExistentCourier() {
        Response response = sendGetOrdersRequestWithCourierId(999999);
        verifyCourierNotFoundError(response, 999999);
    }

    @Test
    @Description("Тестирование фильтрации заказов по конкретной станции метро")
    @DisplayName("Проверка фильтрации заказов по станции метро")
    public void testSpecificStationFilter() {
        String stationNumber = "2";
        OrdersResponse response = sendGetOrdersRequestWithStationFilter(stationNumber, 10);
        verifyStationFilter(response, stationNumber);
    }
        @Test

    @Description("Тестирование пагинации с разными параметрами limit и page")
    @DisplayName("Тестирование пагинации с различными параметрами")
    public void testPaginationWithDifferentParameters() {
        int[][] paginationParams = {
                {1, 0},  // limit=1, page=0
                {5, 0},  // limit=5, page=0
                {10, 1}, // limit=10, page=1
                {3, 2}   // limit=3, page=2
        };

        for (int[] params : paginationParams) {
            int limit = params[0];
            int page = params[1];

            OrdersResponse response = sendGetOrdersRequestWithPagination(limit, page);
            verifyPagination(response, limit, page);
        }
    }

    @Step("Отправка GET запроса с пагинацией: limit = {limit}, page = {page}")
    private OrdersResponse sendGetOrdersRequestWithPagination(int limit, int page) {
        return given()
                .spec(requestSpec)
                .queryParam("limit", limit)
                .queryParam("page", page)
                .when()
                .get("/orders")
                .then()
                .statusCode(200)
                .extract()
                .as(OrdersResponse.class);
    }

    @Step("Проверка пагинации: limit = {limit}, page = {page}")
    private void verifyPagination(OrdersResponse response, int limit, int page) {
        assertNotNull(response, "Response should not be null for limit=" + limit + ", page=" + page);
        assertTrue(response.getOrders().length <= limit,
                "Should return no more than " + limit + " orders");
        assertEquals(Integer.valueOf(page), response.getPageInfo().getPage(), "Page should match");
        assertEquals(Integer.valueOf(limit), response.getPageInfo().getLimit(), "Limit should match");
    }
    @Step("Отправка GET запроса для получения списка заказов")
    private OrdersResponse sendGetOrdersRequest() {
        return given()
                .spec(requestSpec)
                .when()
                .get("/orders")
                .then()
                .statusCode(200)
                .extract()
                .as(OrdersResponse.class);
    }

    @Step("Отправка GET запроса с courierId = {courierId}")
    private Response sendGetOrdersRequestWithCourierId(int courierId) {
        return given()
                .spec(requestSpec)
                .queryParam("courierId", courierId)
                .when()
                .get("/orders");
    }

    @Step("Отправка GET запроса с фильтром по станции: station = {stationNumber}, limit = {limit}")
    private OrdersResponse sendGetOrdersRequestWithStationFilter(String stationNumber, int limit) {
        return given()
                .spec(requestSpec)
                .queryParam("nearestStation", "[\"" + stationNumber + "\"]")
                .queryParam("limit", limit)
                .when()
                .get("/orders")
                .then()
                .statusCode(200)
                .extract()
                .as(OrdersResponse.class);
    }

    @Step("Проверка общей структуры ответа")
    private void verifyResponseStructure(OrdersResponse response) {
        assertNotNull(response, "Response should not be null");
        assertNotNull(response.getOrders(), "Orders array should not be null");
        assertNotNull(response.getPageInfo(), "PageInfo should not be null");
        assertNotNull(response.getAvailableStations(), "AvailableStations should not be null");
    }

    @Step("Проверка наличия данных в ответе")
    private void verifyOrdersDataExists(OrdersResponse response) {
        assertTrue(response.getOrders().length > 0, "Should have at least one order");
        assertTrue(response.getAvailableStations().length > 0, "Should have at least one station");
    }

    @Step("Проверка полей первого заказа в списке")
    private void verifyFirstOrderFields(Order firstOrder) {
        assertNotNull(firstOrder.getId(), "Order ID should not be null");
        assertNotNull(firstOrder.getCreatedAt(), "CreatedAt should not be null");
        assertNotNull(firstOrder.getUpdatedAt(), "UpdatedAt should not be null");
        assertNotNull(firstOrder.getStatus(), "Status should not be null");
    }

    @Step("Проверка ошибки 'Курьер не найден' для courierId = {expectedCourierId}")
    private void verifyCourierNotFoundError(Response response, int expectedCourierId) {
        response.then()
                .statusCode(404)
                .body("code", equalTo(404))
                .body("message", equalTo("Курьер с идентификатором " + expectedCourierId + " не найден"));
    }

    @Step("Проверка фильтрации по станции {stationNumber}")
    private void verifyStationFilter(OrdersResponse response, String stationNumber) {
        assertNotNull(response, "Response should not be null");

        if (response.getOrders().length > 0) {
            for (Order order : response.getOrders()) {
                assertEquals(
                        stationNumber,
                        order.getMetroStation(),
                        "All orders should have metroStation = " + stationNumber
                );
            }
        }
    }
}