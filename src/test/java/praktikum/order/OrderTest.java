package praktikum.order;

import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.CoreMatchers.notNullValue;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;


public class OrderTest {

    private final OrderClient orderClient = new OrderClient();

    // Источник данных для параметризованных тестов
    static Stream<Arguments> orderScenarios() {

        return Stream.of(
                // Сценарий 1: один цвет (BLACK)
                arguments(
                        new String[]{"BLACK"},
                        "заказ с цветом BLACK"
                ),
                // Сценарий 2: один цвет (GREY)
                arguments(
                        new String[]{"GREY"},
                        "заказ с цветом GREY"
                ),
                // Сценарий 3: оба цвета
                arguments(
                        new String[]{"BLACK", "GREY"},
                        "заказ с цветами BLACK и GREY"
                ),
                // Сценарий 4: без цвета
                arguments(
                        null,
                        "заказ без указания цвета"
                )
        );
    }

    @ParameterizedTest(name = "{1}")
    @DisplayName("#")
    @MethodSource("orderScenarios")
    void createOrderWithColors(String[] colors, String description) {
        // 1. Создаём объект заказа со всеми обязательными полями
        Order order = new Order();
        order.setFirstName("Иван");
        order.setLastName("Иванов");
        order.setAddress("ул. Пушкина, 1");
        order.setMetroStation("Сокольники");
        order.setPhone("+79991234567");
        order.setRentTime(5);
        order.setDeliveryDate(LocalDate.now().plusDays(1).toString());
        order.setComment("Оставьте у двери");
        order.setColor(colors); // Устанавливаем тестируемый вариант цветов

        // 2. Отправляем запрос на создание заказа
        ValidatableResponse response = orderClient.create(order);

        // 3. Проверяем статус 201 Created
        response.assertThat().statusCode(201);

        // 4. Проверяем наличие поля track в ответе
        orderClient.assertTrackPresent(response);
    }

    @Test
    @DisplayName("В ответе возращается список заказов")
    public void shouldReturnOrdersList() {
        // 1. Отправляем GET-запрос на получение списка заказов
        ValidatableResponse response = orderClient.getOrdersList();

        // 2. Проверяем статус 200 OK
        response.assertThat().statusCode(200);

        // 3. Проверяем что в id есть значения и создаем список с их значениями
        response.assertThat().body("orders.id", notNullValue());
        List<String> orderId = response.extract().path("orders.id");

        // 4. Проверяем, что количество заказов ≥ 0
        assertTrue(orderId.size() >= 0, "Количество заказов должно быть ≥ 0");

    }
}
