package io.github.qajefferson.booker.regressao;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.qajefferson.booker.client.AuthClient;
import io.github.qajefferson.booker.client.Autenticacao;
import io.github.qajefferson.booker.client.BookingClient;
import io.github.qajefferson.booker.model.Booking;
import io.github.qajefferson.booker.support.Regressao;
import io.github.qajefferson.booker.support.ReservasDeTeste;
import io.qameta.allure.Feature;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

/** Transição de estados: inexistente, criada, alterada e excluída. */
@Regressao
@Feature("Ciclo de vida da reserva")
@DisplayName("Ciclo de vida da reserva")
class CicloDeVidaDaReservaTest {

  @RegisterExtension final ReservasDeTeste reservas = new ReservasDeTeste();

  private final BookingClient bookings = new BookingClient();

  @Test
  @DisplayName("a reserva é criada, alterada, excluída e deixa de existir")
  void cicloCompleto() {
    Autenticacao token = new AuthClient().tokenValido();

    int id = reservas.criar().bookingid();
    bookings.consultar(id).then().statusCode(200);

    bookings.atualizarParcialmente(id, Map.of("totalprice", 321), token).then().statusCode(200);
    Booking alterada = bookings.consultar(id).then().statusCode(200).extract().as(Booking.class);
    assertThat(alterada.totalprice()).isEqualTo(321);

    bookings.excluir(id, token).then().statusCode(201);
    bookings.consultar(id).then().statusCode(404);
  }
}
