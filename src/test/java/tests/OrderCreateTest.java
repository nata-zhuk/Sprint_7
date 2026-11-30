package tests;

import config.TestConfig;
import io.restassured.RestAssured;
import models.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import steps.OrderSteps;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.notNullValue;

public class OrderCreateTest {
    private OrderSteps orderSteps;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = TestConfig.BASE_URL;
        orderSteps = new OrderSteps();
    }

    // Параметризация: передаем разные наборы цветов
    static Stream<Arguments> orderColorData() {
        return Stream.of(
                Arguments.of((Object) null), // Без цвета
                Arguments.of(List.of("BLACK")), // Только черный
                Arguments.of(List.of("GREY")), // Только серый
                Arguments.of(List.of("BLACK", "GREY")) // Оба цвета
        );
    }

    @ParameterizedTest(name = "Создание заказа с цветами: {0}")
    @MethodSource("orderColorData")
    @DisplayName("Проверка создания заказа с разными цветами")
    public void testCreateOrderWithDifferentColors(List<String> colors) {
        // Создаем объект заказа с тестовыми данными
        Order order = new Order(
                "Иван", "Петров", "ул. Ленина 1", "Сокольники",
                "+79991112233", 2, "2024-12-31", "Тестовый заказ", colors
        );

        orderSteps.createOrder(order)
                .then()
                .statusCode(201)
                .body("track", notNullValue()); // Проверяем, что в ответе есть track
    }
}
