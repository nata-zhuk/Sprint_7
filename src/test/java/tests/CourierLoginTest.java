package tests;

import config.TestConfig;
import io.restassured.RestAssured;
import models.Courier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.CourierSteps;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;

public class CourierLoginTest {
    private CourierSteps courierSteps;
    private Courier courier;
    private Integer courierId;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = TestConfig.BASE_URL;
        courierSteps = new CourierSteps();

        // Создаем уникального курьера для тестов логина
        String uniqueLogin = "login_test_" + System.currentTimeMillis();
        courier = new Courier(uniqueLogin, "pass123", "Тестовый");

        // Создаем его в базе, чтобы можно было логиниться
        courierSteps.createCourier(courier);
        courierId = courierSteps.loginCourier(courier).then().extract().path("id");
    }

    @Test
    @DisplayName("Успешная авторизация курьера")
    public void testLoginSuccess() {
        courierSteps.loginCourier(courier)
                .then()
                .statusCode(200)
                .body("id", notNullValue()); // Проверяем, что id вернулся и он не null
    }

    @Test
    @DisplayName("Авторизация без пароля")
    public void testLoginWithoutPassword() {
        courier.setPassword(null); // Убираем обязательное поле

        courierSteps.loginCourier(courier)
                .then()
                .statusCode(400)
                .body("message", containsString("Недостаточно данных"));
    }

    @Test
    @DisplayName("Авторизация с неверным паролем")
    public void testLoginWithWrongPassword() {
        courier.setPassword("wrong_password");

        courierSteps.loginCourier(courier)
                .then()
                .statusCode(404)
                .body("message", containsString("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация несуществующего пользователя")
    public void testLoginNonExistentUser() {
        courier.setLogin("non_existent_" + System.currentTimeMillis());

        courierSteps.loginCourier(courier)
                .then()
                .statusCode(404)
                .body("message", containsString("Учетная запись не найдена"));
    }

    @AfterEach
    public void tearDown() {
        if (courierId != null) {
            courierSteps.deleteCourier(courierId);
        }
    }
}