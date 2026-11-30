package tests;

import config.TestConfig;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.OrderSteps;

import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.not;

public class OrderListTest {
    private OrderSteps orderSteps;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = TestConfig.BASE_URL;
        orderSteps = new OrderSteps();
    }

    @Test
    @DisplayName("Получение списка заказов")
    public void testGetOrdersList() {
        orderSteps.getOrdersList()
                .then()
                .statusCode(200)
                .body("orders", notNullValue()) // Проверяем, что поле orders не null
                .body("orders.size()", not(0)); // Проверяем, что список не пустой
    }
}