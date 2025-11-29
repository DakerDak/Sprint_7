package orders;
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

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

@Epic("Orders API")
@Feature("Получение списка заказов")
@DisplayName("Тесты API получения списка заказов")
public class ListOrdersTest {

    @Before
    @Step("Инициализация базового URI и настройка фильтров Allure")
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
        RestAssured.basePath = "/api/v1";

        // Добавляем фильтр для интеграции Rest Assured с Allure
        RestAssured.filters(new AllureRestAssured());
    }

    @Test
    @Story("Структура ответа")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Проверка структуры ответа и всех обязательных полей при получении списка заказов")
    @DisplayName("Проверка структуры ответа и обязательных полей заказов")
    public void testResponseStructureAndAllFields() {
        OrdersResponse response = sendGetOrdersRequest();

        verifyResponseStructure(response);
        verifyOrdersDataExists(response);
        verifyFirstOrderFields(response.getOrders()[0]);
        verifyPageInfoStructure(response.getPageInfo());
        verifyStationStructure(response.getAvailableStations()[0]);
    }

    @Test
    @Story("Ошибки")
    @Severity(SeverityLevel.NORMAL)
    @Description("Проверка ошибки 404 при запросе списка заказов для несуществующего курьера")
    @DisplayName("Проверка ошибки 404 для несуществующего курьера")
    public void testErrorForNonExistentCourier() {
        Response response = sendGetOrdersRequestWithCourierId(999999);

        verifyCourierNotFoundError(response, 999999);
    }

//    @Test
//    @Story("Пагинация")
//    @Severity(SeverityLevel.CRITICAL)
//    @Description("Тестирование пагинации с разными параметрами limit и page")
//    @DisplayName("Тестирование пагинации с различными параметрами")
//    public void testPaginationWithDifferentParameters() {
//        int[][] paginationParams = {
//                {1, 0},  // limit=1, page=0
//                {5, 0},  // limit=5, page=0
//                {10, 1}, // limit=10, page=1
//                {3, 2}   // limit=3, page=2
//        };
//
//        for (int[] params : paginationParams) {
//            int limit = params[0];
//            int page = params[1];
//
//            OrdersResponse response = sendGetOrdersRequestWithPagination(limit, page);
//            verifyPagination(response, limit, page);
//        }
//    }

    @Test
    @Story("Фильтрация")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Тестирование фильтрации заказов по конкретной станции метро")
    @DisplayName("Проверка фильтрации заказов по станции метро")
    public void testSpecificStationFilter() {
        String stationNumber = "2";

        OrdersResponse response = sendGetOrdersRequestWithStationFilter(stationNumber, 10);

        verifyStationFilter(response, stationNumber);
    }

    @Step("Отправка GET запроса для получения списка заказов")
    private OrdersResponse sendGetOrdersRequest() {
        return given()
                .header("Content-Type", "application/json")
                .body("{}")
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
                .header("Content-Type", "application/json")
                .queryParam("courierId", courierId)
                .body("{}")
                .when()
                .get("/orders");
    }

    @Step("Отправка GET запроса с пагинацией: limit = {limit}, page = {page}")
    private OrdersResponse sendGetOrdersRequestWithPagination(int limit, int page) {
        return given()
                .header("Content-Type", "application/json")
                .queryParam("limit", limit)
                .queryParam("page", page)
                .body("{}")
                .when()
                .get("/orders")
                .then()
                .statusCode(200)
                .extract()
                .as(OrdersResponse.class);
    }

    @Step("Отправка GET запроса с фильтром по станции: station = {stationNumber}, limit = {limit}")
    private OrdersResponse sendGetOrdersRequestWithStationFilter(String stationNumber, int limit) {
        return given()
                .header("Content-Type", "application/json")
                .queryParam("nearestStation", "[\"" + stationNumber + "\"]")
                .queryParam("limit", limit)
                .body("{}")
                .when()
                .get("/orders")
                .then()
                .statusCode(200)
                .extract()
                .as(OrdersResponse.class);
    }

    @Step("Проверка общей структуры ответа")
    private void verifyResponseStructure(OrdersResponse response) {
        assertNotNull("Response should not be null", response);
        assertNotNull("Orders array should not be null", response.getOrders());
        assertNotNull("PageInfo should not be null", response.getPageInfo());
        assertNotNull("AvailableStations should not be null", response.getAvailableStations());
    }

    @Step("Проверка наличия данных в ответе")
    private void verifyOrdersDataExists(OrdersResponse response) {
        assertTrue("Should have at least one order", response.getOrders().length > 0);
        assertTrue("Should have at least one station", response.getAvailableStations().length > 0);
    }

    @Step("Проверка полей первого заказа в списке")
    private void verifyFirstOrderFields(Order firstOrder) {
        assertNotNull("Order ID should not be null", firstOrder.getId());
        assertNotNull("CreatedAt should not be null", firstOrder.getCreatedAt());
        assertNotNull("UpdatedAt should not be null", firstOrder.getUpdatedAt());
        assertNotNull("Status should not be null", firstOrder.getStatus());
    }

    @Step("Проверка структуры информации о пагинации")
    private void verifyPageInfoStructure(PageInfo pageInfo) {
        assertNotNull("Page should not be null", pageInfo.getPage());
        assertNotNull("Total should not be null", pageInfo.getTotal());
        assertNotNull("Limit should not be null", pageInfo.getLimit());
    }

    @Step("Проверка структуры данных станции")
    private void verifyStationStructure(Station firstStation) {
        assertNotNull("Station name should not be null", firstStation.getName());
        assertNotNull("Station number should not be null", firstStation.getNumber());
        assertNotNull("Station color should not be null", firstStation.getColor());
    }

    @Step("Проверка ошибки 'Курьер не найден' для courierId = {expectedCourierId}")
    private void verifyCourierNotFoundError(Response response, int expectedCourierId) {
        response.then()
                .statusCode(404)
                .body("code", equalTo(404))
                .body("message", equalTo("Курьер с идентификатором " + expectedCourierId + " не найден"));
    }

    @Step("Проверка пагинации: limit = {limit}, page = {page}")
    private void verifyPagination(OrdersResponse response, int limit, int page) {
        assertNotNull("Response should not be null for limit=" + limit + ", page=" + page, response);
        assertTrue("Should return no more than " + limit + " orders",
                response.getOrders().length <= limit);
        assertEquals("Page should match", Integer.valueOf(page), response.getPageInfo().getPage());
        assertEquals("Limit should match", Integer.valueOf(limit), response.getPageInfo().getLimit());
    }

    @Step("Проверка фильтрации по станции {stationNumber}")
    private void verifyStationFilter(OrdersResponse response, String stationNumber) {
        assertNotNull("Response should not be null", response);

        if (response.getOrders().length > 0) {
            for (Order order : response.getOrders()) {
                assertEquals(
                        "All orders should have metroStation = " + stationNumber,
                        stationNumber,
                        order.getMetroStation()
                );
            }

            System.out.println("Successfully filtered " + response.getOrders().length +
                    " orders for station " + stationNumber);
        }
    }
}