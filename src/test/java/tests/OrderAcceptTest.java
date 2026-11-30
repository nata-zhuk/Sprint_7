package tests;

import config.TestConfig;
import io.restassured.RestAssured;
import models.Courier;
import models.Order;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.CourierSteps;
import steps.OrderSteps;

import java.util.List;

import static org.hamcrest.Matchers.equalTo;

public class OrderAcceptTest {
    private OrderSteps orderSteps;
    private CourierSteps courierSteps;
    private Courier courier;
    private Integer courierId;
    private int orderId;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = TestConfig.BASE_URL;
        orderSteps = new OrderSteps();
        courierSteps = new CourierSteps();

        // 1. Создаем курьера
        String uniqueLogin = "accept_test_" + System.currentTimeMillis();
        courier = new Courier(uniqueLogin, "pass123", "Курьер");
        courierSteps.createCourier(courier);
        courierId = courierSteps.loginCourier(courier).then().extract().path("id");

        // 2. Создаем заказ и получаем его ID (через track)
        Order order = new Order("Иван", "Петров", "Ленина 1", "Сокольники", "+79991112233", 1, "2024-12-31", "Коммент", List.of("BLACK"));
        int track = orderSteps.createOrder(order).then().extract().path("track");

        // Получаем ID заказа, чтобы его можно было принять
        orderId = orderSteps.getOrderByTrack(track).then().extract().path("order.id");
    }

    @Test
    @DisplayName("Успешное принятие заказа")
    public void testAcceptOrderSuccess() {
        orderSteps.acceptOrder(orderId, courierId)
                .then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Принятие заказа без ID курьера")
    public void testAcceptOrderWithoutCourierId() {
        io.restassured.RestAssured.given()
                .put(TestConfig.ORDERS_PATH + "/accept/" + orderId)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для поиска"));
    }

    @Test
    @DisplayName("Принятие заказа несуществующим курьером")
    public void testAcceptOrderWithWrongCourier() {
        orderSteps.acceptOrder(orderId, 999999)
                .then()
                .statusCode(404)
                .body("message", equalTo("Курьера с таким id не существует"));
    }

    @AfterEach
    public void tearDown() {
        if (courierId != null) {
            courierSteps.deleteCourier(courierId);
        }
    }
}