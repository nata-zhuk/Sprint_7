package tests;

import io.restassured.RestAssured;
import models.Courier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.CourierSteps;
import config.TestConfig;
import static org.hamcrest.Matchers.containsString;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CourierCreateTest {
    private CourierSteps courierSteps;
    private Courier courier;
    private Integer courierId; // Храним ID, чтобы удалить в конце

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = TestConfig.BASE_URL;
        courierSteps = new CourierSteps();

        // Генерируем уникальный логин, чтобы тесты были независимы
        String uniqueLogin = "test_login_" + System.currentTimeMillis();
        courier = new Courier(uniqueLogin, "password123", "Иван");
    }

    @Test
    @DisplayName("Успешное создание курьера")
    public void testCreateCourierSuccess() {
        courierSteps.createCourier(courier)
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));

        // Получаем ID, чтобы удалить курьера после теста
        courierId = courierSteps.loginCourier(courier).then().extract().path("id");
    }

    @Test
    @DisplayName("Создание двух одинаковых курьеров")
    public void testCreateDuplicateCourier() {
        // Создаем первого
        courierSteps.createCourier(courier).then().statusCode(201);
        courierId = courierSteps.loginCourier(courier).then().extract().path("id");

        // Пытаемся создать второго с тем же логином
        courierSteps.createCourier(courier)
                .then()
                .statusCode(409)
                .body("message", containsString("Этот логин уже используется"));
    }

    @Test
    @DisplayName("Создание курьера без логина")
    public void testCreateCourierWithoutLogin() {
        courier.setLogin(null); // Убираем обязательное поле

        courierSteps.createCourier(courier)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @AfterEach
    public void tearDown() {
        // Если курьер был создан, удаляем его, чтобы не засорять базу
        if (courierId != null && courierId != 0) {
            courierSteps.deleteCourier(courierId);
        }
    }
}