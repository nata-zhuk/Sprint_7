package steps;

import config.TestConfig;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.Order;
import static io.restassured.RestAssured.given;

public class OrderSteps {

    @Step("Создание заказа")
    public Response createOrder(Order order) {
        return given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post(TestConfig.ORDERS_PATH)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Получение списка заказов")
    public Response getOrdersList() {
        return given()
                .log().all()
                .when()
                .get(TestConfig.ORDERS_PATH)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Получение заказа по его номеру track: {track}")
    public Response getOrderByTrack(int track) {
        return given()
                .log().all()
                .queryParam("t", track) // Передаем query-параметр
                .when()
                .get(TestConfig.ORDERS_PATH + "/track")
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Принятие заказа с id: {orderId} курьером с id: {courierId}")
    public Response acceptOrder(int orderId, int courierId) {
        return given()
                .log().all()
                .queryParam("courierId", courierId) // Передаем query-параметр
                .when()
                .put(TestConfig.ORDERS_PATH + "/accept/" + orderId)
                .then()
                .log().all()
                .extract().response();
    }
}