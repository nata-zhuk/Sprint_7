package tests;

import config.TestConfig;
import io.restassured.RestAssured;
import models.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.OrderSteps;

import java.util.List;

import static org.hamcrest.Matchers.notNullValue;

public class OrderGetByTrackTest {
    private OrderSteps orderSteps;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = TestConfig.BASE_URL;
        orderSteps = new OrderSteps();
    }

    @Test
    @DisplayName("Успешное получение заказа по track")
    public void testGetOrderByTrackSuccess() {
        // Создаем заказ, чтобы получить его track
        Order order = new Order("Иван", "Петров", "Ленина 1", "Сокольники", "+79991112233", 1, "2024-12-31", "Коммент", List.of("BLACK"));
        int track = orderSteps.createOrder(order).then().extract().path("track");

        // Ищем его по track
        orderSteps.getOrderByTrack(track)
                .then()
                .statusCode(200)
                .body("order", notNullValue()); // Проверяем, что вернулся объект заказа
    }

    @Test
    @DisplayName("Получение заказа без track")
    public void testGetOrderWithoutTrack() {
        io.restassured.RestAssured.given()
                .get(TestConfig.ORDERS_PATH + "/track")
                .then()
                .statusCode(400)
                .body("message", org.hamcrest.Matchers.equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Получение несуществующего заказа")
    public void testGetNonExistentOrder() {
        orderSteps.getOrderByTrack(999999)
                .then()
                .statusCode(404)
                .body("message", org.hamcrest.Matchers.equalTo("Заказ не найден"));
    }
}