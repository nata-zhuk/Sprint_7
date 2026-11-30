package steps;

import config.TestConfig;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.Courier;

import static io.restassured.RestAssured.given;

public class CourierSteps {

    @Step("Создание курьера с логином: {courier.login}")
    public Response createCourier(Courier courier) {
        return given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(courier)
                .when()
                .post(TestConfig.COURIER_PATH)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Авторизация курьера с логином: {courier.login}")
    public Response loginCourier(Courier courier) {
        return given()
                .log().all()
                .contentType(ContentType.JSON)
                .body(courier)
                .when()
                .post(TestConfig.COURIER_LOGIN_PATH)
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Удаление курьера по ID: {id}")
    public Response deleteCourier(int id) {
        return given()
                .log().all()
                .when()
                .delete(TestConfig.COURIER_PATH + "/" + id)
                .then()
                .log().all()
                .extract().response();
    }
}