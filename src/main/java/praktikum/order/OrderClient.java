package praktikum.order;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import praktikum.Client;

import static org.hamcrest.Matchers.notNullValue;

public class OrderClient extends Client {

    @Step("Создать заказ: {0}")
    public ValidatableResponse create(Order order) {
        return spec()
                .body(order)
                .when()
                .post("/orders")
                .then().log().all();
    }

    @Step("Проверить наличие track в ответе")
    public void assertTrackPresent(ValidatableResponse response) {
        response.assertThat().body("track", notNullValue());
    }

    @Step("Получить список заказов")
    public ValidatableResponse getOrdersList() {
        return spec()
                .when()
                .queryParam("limit", 3)
                .queryParam("nearestStation", 2)
                .get("/orders")
                .then().log().all();
    }

}
