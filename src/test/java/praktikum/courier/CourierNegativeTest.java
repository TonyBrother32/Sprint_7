package praktikum.courier;

import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.DisplayName;
import praktikum.Creds;

import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;

import static org.junit.jupiter.params.provider.Arguments.arguments;

public class CourierNegativeTest {

    private final CourierClient client = new CourierClient();
    int courierId;

    @AfterEach
    public void dropCourier() {
        if (courierId > 0) {
            ValidatableResponse deleteResponse = client.delete(courierId);
            client.checkDeleted(deleteResponse);
        }
    }

    // Источник данных для теста "пустые поля"
    static Stream<Arguments> emptyFieldCases() {
        String login = "Jack" + ThreadLocalRandom.current().nextInt(1000, 100_10000);
        return Stream.of(
                arguments("", "password123", "Test Name", "Пустое поле логин при создании курьера"),
                arguments(login, "", "Test Name", "Пустое поле пароль при создании курьера"),
                arguments(login, "password123", "", "Пустое поле имя при создании курьера")
        );
    }

    // Источник данных для теста "дубликат курьера"
    static Stream<Arguments> duplicateCases() {
        String login = "Jack" + ThreadLocalRandom.current().nextInt(1000, 100_10000);
        return Stream.of(
                arguments(
                        login, "password123", "original",
                        login, "password123", "duplicate"
                )
        );
    }

    @ParameterizedTest(name = "{3}")
    @DisplayName("#")
    @MethodSource("emptyFieldCases")
    void createCourierWithEmptyField(
            String login, String password, String firstName, String fieldName) {

        Courier courier = new Courier(login, password, firstName);
        ValidatableResponse response = client.create(courier);
        client.checkEmptyFieldError(response);
    }

    @ParameterizedTest(name = "Дубликат курьера: попытка создать с логином {0}")
    @DisplayName("#")
    @MethodSource("duplicateCases")
    void createDuplicateCourier(
            String originalLogin, String originalPass, String originalName,
            String dupLogin, String dupPass, String dupName) {


        // 1. Создаём оригинального курьера
        Courier original = new Courier(originalLogin, originalPass, originalName);
        ValidatableResponse firstCreate = client.create(original);
        client.checkCreated(firstCreate);

        var creds = Creds.fromCourier(original);
        ValidatableResponse loginResponse = client.logIn(creds);
        courierId = client.checkLoggedIn(loginResponse);

        // 2. Пытаемся создать дубликат
        Courier duplicate = new Courier(dupLogin, dupPass, dupName);
        ValidatableResponse secondCreate = client.create(duplicate);

        // 3. Проверяем ошибку дубликата
        client.checkDuplicateError(secondCreate);
    }

    // Источник данных для теста "пустые поля при логине"
    static Stream<Arguments> emptyFieldCasesLogin() {
        return Stream.of(
                arguments("", "password123", "Пустое поле логина при авторизации"),
                arguments("login123", "", "Пустое поле пароля при авторизации")
        );
    }

    // Источник данных для теста "неверные данные / несуществующий пользователь"
    static Stream<Arguments> invalidAuthCases() {
        return Stream.of(
                arguments("wrong_login", "correct_password", "Ошибка авторизации - неверный логин"),
                arguments("correct_login", "wrong_password", "Ошибка авторизаци - неверный пароль"),
                arguments("nonexistent_login", "any_password", "Ошибка авторизации - несуществующий пользователь")
        );
    }

    @ParameterizedTest(name = "{2}")
    @DisplayName("#")
    @MethodSource("emptyFieldCasesLogin")
    void loginWithEmptyFields(String login, String password, String fieldName) {
        Creds creds = new Creds(login, password);
        ValidatableResponse response = client.logIn(creds);
        client.checkEmptyFieldLoginError(response);
    }

    @ParameterizedTest(name = "{2}")
    @DisplayName("#")
    @MethodSource("invalidAuthCases")
    void loginWithInvalidCredentials(String login, String password, String fieldName) {
        Creds creds = new Creds(login, password);
        ValidatableResponse response = client.logIn(creds);
        client.checkAuthFailure(response);
    }
}