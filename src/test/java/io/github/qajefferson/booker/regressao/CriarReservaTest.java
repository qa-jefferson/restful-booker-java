package io.github.qajefferson.booker.regressao;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.qajefferson.booker.client.BookingClient;
import io.github.qajefferson.booker.data.BookingFactory;
import io.github.qajefferson.booker.model.Booking;
import io.github.qajefferson.booker.model.CreatedBooking;
import io.github.qajefferson.booker.support.Regressao;
import io.github.qajefferson.booker.support.ReservasDeTeste;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@Regressao
@Feature("Criar reserva")
@DisplayName("Criar reserva")
class CriarReservaTest {

  @RegisterExtension final ReservasDeTeste reservas = new ReservasDeTeste();

  private final BookingClient bookings = new BookingClient();

  @Test
  @DisplayName("a resposta segue o contrato")
  void respostaSegueOContrato() {
    Response resposta = bookings.criar(BookingFactory.valida());
    reservas.apagarDepois(resposta);

    resposta
        .then()
        .statusCode(200)
        .body(matchesJsonSchemaInClasspath("schemas/created-booking.json"));
  }

  static Stream<Arguments> reservasValidas() {
    Booking base = BookingFactory.valida();
    return Stream.of(
        Arguments.of("reserva completa", base),
        Arguments.of("depósito não pago", base.comDeposito(false)),
        Arguments.of("sem pedidos adicionais", base.semPedidosAdicionais()),
        Arguments.of("nome com acento e apóstrofo", base.comNome("João D'Ávila")),
        Arguments.of("preço no limite inferior: 0", base.comPreco(0)),
        Arguments.of("preço logo acima do limite: 1", base.comPreco(1)),
        Arguments.of("estadia mínima de 1 noite", base.comPeriodo("2027-03-10", "2027-03-11")),
        Arguments.of("virada de ano", base.comPeriodo("2027-12-31", "2028-01-01")),
        Arguments.of("29 de fevereiro", base.comPeriodo("2028-02-29", "2028-03-01")));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("reservasValidas")
  @DisplayName("uma reserva válida é devolvida e gravada sem alteração")
  void reservaValidaEGravada(String caso, Booking enviada) {
    CreatedBooking criada = reservas.criar(enviada);

    Booking gravada =
        bookings.consultar(criada.bookingid()).then().statusCode(200).extract().as(Booking.class);

    assertThat(criada.booking()).as("reserva devolvida na criação").isEqualTo(enviada);
    assertThat(gravada).as("reserva consultada depois").isEqualTo(enviada);
  }
}
