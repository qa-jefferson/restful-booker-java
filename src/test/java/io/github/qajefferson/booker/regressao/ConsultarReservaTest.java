package io.github.qajefferson.booker.regressao;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;

import io.github.qajefferson.booker.client.BookingClient;
import io.github.qajefferson.booker.model.Booking;
import io.github.qajefferson.booker.model.CreatedBooking;
import io.github.qajefferson.booker.support.Regressao;
import io.github.qajefferson.booker.support.ReservasDeTeste;
import io.qameta.allure.Feature;
import io.restassured.response.ValidatableResponse;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@Regressao
@Feature("Consultar reservas")
@DisplayName("Consultar reservas")
class ConsultarReservaTest {

  private static final int ID_INEXISTENTE = 999_999_999;

  @RegisterExtension final ReservasDeTeste reservas = new ReservasDeTeste();

  private final BookingClient bookings = new BookingClient();

  @Test
  @DisplayName("a consulta por ID segue o contrato")
  void consultaPorIdSegueOContrato() {
    bookings
        .consultar(reservas.criar().bookingid())
        .then()
        .statusCode(200)
        .body(matchesJsonSchemaInClasspath("schemas/booking.json"));
  }

  @Test
  @DisplayName("um ID que não existe responde 404")
  void idInexistenteResponde404() {
    bookings.consultar(ID_INEXISTENTE).then().statusCode(404);
  }

  @Test
  @DisplayName("a lista segue o contrato e inclui a reserva criada")
  void listaIncluiAReservaCriada() {
    int id = reservas.criar().bookingid();

    bookings
        .listar(Map.of())
        .then()
        .statusCode(200)
        .body(matchesJsonSchemaInClasspath("schemas/booking-ids.json"))
        .body("bookingid", hasItem(id));
  }

  @Test
  @DisplayName("o filtro por nome e sobrenome traz só a reserva procurada")
  void filtroPorNomeCompleto() {
    CreatedBooking procurada = reservas.criar();
    reservas.criar();
    Booking dados = procurada.booking();

    bookings
        .listar(Map.of("firstname", dados.firstname(), "lastname", dados.lastname()))
        .then()
        .statusCode(200)
        .body("bookingid", contains(procurada.bookingid()));
  }

  @Test
  @DisplayName("o filtro por check-in traz as reservas que começam depois da data")
  void filtroPorCheckin() {
    CreatedBooking reserva = reservas.criar();
    LocalDate checkin = LocalDate.parse(reserva.booking().bookingdates().checkin());

    filtrarPorCheckin(reserva, checkin.minusDays(1))
        .body("bookingid", contains(reserva.bookingid()));
    filtrarPorCheckin(reserva, checkin.plusDays(1)).body("bookingid", empty());
  }

  @Test
  @DisplayName("um filtro sem resultado responde uma lista vazia")
  void filtroSemResultado() {
    bookings
        .listar(Map.of("lastname", "QA-" + UUID.randomUUID()))
        .then()
        .statusCode(200)
        .body("bookingid", empty());
  }

  private ValidatableResponse filtrarPorCheckin(
      CreatedBooking reserva, LocalDate data) {
    return bookings
        .listar(Map.of("lastname", reserva.booking().lastname(), "checkin", data.toString()))
        .then()
        .statusCode(200);
  }
}
