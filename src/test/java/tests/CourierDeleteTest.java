package tests;

import config.TestConfig;
import io.restassured.RestAssured;
import models.Courier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.CourierSteps;

import static org.hamcrest.Matchers.equalTo;

public class CourierDeleteTest {
    private CourierSteps courierSteps;
    private Courier courier;
    private Integer courierId;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = TestConfig.BASE_URL;
        courierSteps = new CourierSteps();

        // Создаем курьера для тестов удаления
        String uniqueLogin = "delete_test_" + System.currentTimeMillis();
        courier = new Courier(uniqueLogin, "pass123", "ДляУдаления");

        courierSteps.createCourier(courier);
        courierId = courierSteps.loginCourier(courier).then().extract().path("id");
    }

    @Test
    @DisplayName("Успешное удаление курьера")
    public void testDeleteCourierSuccess() {
        courierSteps.deleteCourier(courierId)
                .then()
                .statusCode(200)
                .body("ok", equalTo(true));

        courierId = null; // Чтобы не удалять его второй раз в tearDown
    }

    @Test
    @DisplayName("Удаление курьера без ID")
    public void testDeleteCourierWithoutId() {
        // Отправляем запрос без ID (путь без числа в конце)
        io.restassured.RestAssured.given()
                .delete(TestConfig.COURIER_PATH + "/")
                .then()
                .statusCode(404); // Обычно API возвращает 404 на несуществующий путь
    }

    @Test
    @DisplayName("Удаление несуществующего курьера")
    public void testDeleteNonExistentCourier() {
        courierSteps.deleteCourier(9999999)
                .then()
                .statusCode(404)
                .body("message", equalTo("Курьера с таким id нет."));
    }

    @AfterEach
    public void tearDown() {
        if (courierId != null) {
            courierSteps.deleteCourier(courierId);
        }
    }
}