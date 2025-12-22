package praktikum.courier;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.hamcrest.Matchers;
import praktikum.Client;
import praktikum.Creds;

import java.net.HttpURLConnection;
import java.util.Map;

import static junit.framework.TestCase.assertTrue;
//import static org.junit.jupiter.api.Assertions.assertTrue;

public class CourierClient extends Client {
    @Step("курьер залогинился")
    public Integer checkLoggedIn(ValidatableResponse loginResponse) {
        return loginResponse
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_OK)
                .extract()
                .path("id");
    }

    @Step("курьер создался")
    public void checkCreated(ValidatableResponse createResponse) {
        boolean created = createResponse
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_CREATED)
                .extract()
                .path("ok");
        assertTrue(created);
    }

    @Step("залогиниться")
    public ValidatableResponse logIn(Creds creds) {
        return spec()
                .body(creds)
                .when()
                .post("/courier/login")
                .then().log().all();
    }

    @Step("создать курьера")
    public ValidatableResponse create(Courier courier) {
        return spec()
                .body(courier)
                .when()
                .post("/courier")
                .then().log().all();
    }

    @Step("удалить курьера")
    public ValidatableResponse delete(int courierId) {
        return spec()
                .body(Map.of("id", courierId))
                .when()
                .delete("/courier/" + courierId)
                .then().log().all();
    }

    @Step("курьер удалён")
    public void checkDeleted(ValidatableResponse deleteResponse) {
        boolean deleted = deleteResponse
                .assertThat()
                .statusCode(HttpURLConnection.HTTP_OK)
                .extract()
                .path("ok");
        assertTrue("Курьер не был удалён", deleted );
    }

    @Step("Проверить ошибку: пустое поле при создании курьера")
    public void checkEmptyFieldError(ValidatableResponse response) {
        response
                .assertThat()
                .statusCode(400) // Bad Request
                .body("message", Matchers.equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Step("Проверить ошибку: дубликат курьера")
    public void checkDuplicateError(ValidatableResponse response) {
        response
                .assertThat()
                .statusCode(409) // Conflict
                .body("message", org.hamcrest.Matchers.equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Step("Проверить ошибку авторизации: пустое поле")
    public void checkEmptyFieldLoginError(ValidatableResponse response) {
        response
                .assertThat()
                .statusCode(400)
                .body("message", org.hamcrest.Matchers.equalTo("Недостаточно данных для входа"));
    }

    @Step("Проверить ошибку авторизации: неверный логин/пароль или пользователь не найден")
    public void checkAuthFailure(ValidatableResponse response) {
        response
                .assertThat()
                .statusCode(404)
                .body("message", org.hamcrest.Matchers.equalTo("Учетная запись не найдена"));
    }
}

