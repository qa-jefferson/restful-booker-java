package io.github.qajefferson.booker.regressao;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.qajefferson.booker.client.AuthClient;
import io.github.qajefferson.booker.client.BookingClient;
import io.github.qajefferson.booker.data.BookingFactory;
import io.github.qajefferson.booker.model.Booking;
import io.github.qajefferson.booker.model.CreatedBooking;
import io.github.qajefferson.booker.support.Regressao;
import io.github.qajefferson.booker.support.ReservasDeTeste;
import io.qameta.allure.Feature;
import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@Regressao
@Feature("Atualizar reserva")
@DisplayName("Atualizar reserva")
class AtualizarReservaTest {

  @RegisterExtension final ReservasDeTeste reservas = new ReservasDeTeste();

  private final AuthClient auth = new AuthClient();
  private final BookingClient bookings = new BookingClient();

  @Test
  @DisplayName("PUT substitui a reserva inteira")
  void putSubstituiAReservaInteira() {
    int id = reservas.criar().bookingid();
    // Mantém o sobrenome da original para a limpeza reconhecer a reserva.
    Booking original = consultar(id);
    Booking gerada = BookingFactory.valida();
    Booking nova =
        new Booking(
            gerada.firstname(),
            original.lastname(),
            gerada.totalprice(),
            false,
            gerada.bookingdates(),
            "Berço");

    Booking devolvida =
        bookings
            .substituir(id, nova, auth.tokenValido())
            .then()
            .statusCode(200)
            .extract()
            .as(Booking.class);

    assertThat(devolvida).as("reserva devolvida no PUT").isEqualTo(nova);
    assertThat(consultar(id)).as("reserva consultada depois").isEqualTo(nova);
  }

  @ParameterizedTest(name = "sem {0}")
  @ValueSource(strings = {"firstname", "lastname", "totalprice", "depositpaid", "bookingdates"})
  @DisplayName("PUT sem um campo obrigatório é recusado e a reserva não muda")
  void putIncompletoERecusado(String campo) {
    CreatedBooking reserva = reservas.criar();
    Map<String, Object> incompleta = BookingFactory.validaComoMapa();
    incompleta.remove(campo);

    bookings
        .substituir(reserva.bookingid(), incompleta, auth.tokenValido())
        .then()
        .statusCode(400);

    assertThat(consultar(reserva.bookingid())).isEqualTo(reserva.booking());
  }

  static Stream<Arguments> alteracoesParciais() {
    return Stream.of(
        alteracao("nome", Map.of("firstname", "Maria"), reserva -> reserva.comNome("Maria")),
        alteracao("preço", Map.of("totalprice", 777), reserva -> reserva.comPreco(777)),
        alteracao("depósito", Map.of("depositpaid", false), reserva -> reserva.comDeposito(false)),
        alteracao(
            "período",
            Map.of("bookingdates", Map.of("checkin", "2027-05-01", "checkout", "2027-05-04")),
            reserva -> reserva.comPeriodo("2027-05-01", "2027-05-04")));
  }

  @ParameterizedTest(name = "só {0}")
  @MethodSource("alteracoesParciais")
  @DisplayName("PATCH muda só o campo enviado")
  void patchMudaSoOCampoEnviado(Map<String, Object> envio, UnaryOperator<Booking> mudanca) {
    CreatedBooking reserva = reservas.criar();

    bookings
        .atualizarParcialmente(reserva.bookingid(), envio, auth.tokenValido())
        .then()
        .statusCode(200);

    assertThat(consultar(reserva.bookingid())).isEqualTo(mudanca.apply(reserva.booking()));
  }

  private static Arguments alteracao(
      String nome, Map<String, Object> envio, UnaryOperator<Booking> mudanca) {
    return Arguments.of(Named.of(nome, envio), mudanca);
  }

  private Booking consultar(int id) {
    return bookings.consultar(id).then().statusCode(200).extract().as(Booking.class);
  }
}
