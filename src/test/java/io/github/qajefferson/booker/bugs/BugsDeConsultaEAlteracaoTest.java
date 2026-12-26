package io.github.qajefferson.booker.bugs;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.qajefferson.booker.client.AuthClient;
import io.github.qajefferson.booker.client.BookingClient;
import io.github.qajefferson.booker.model.Booking;
import io.github.qajefferson.booker.model.CreatedBooking;
import io.github.qajefferson.booker.support.BugsConhecidos;
import io.github.qajefferson.booker.support.ReservasDeTeste;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@BugsConhecidos
@Feature("Bugs conhecidos")
@DisplayName("Bugs de consulta e alteração")
class BugsDeConsultaEAlteracaoTest {

  private static final int ID_INEXISTENTE = 999_999_999;

  @RegisterExtension final ReservasDeTeste reservas = new ReservasDeTeste();

  private final AuthClient auth = new AuthClient();
  private final BookingClient bookings = new BookingClient();

  @Test
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("BUG-08: o filtro por check-in deveria incluir a própria data")
  void filtroDeveriaIncluirAPropriaData() {
    CreatedBooking reserva = reservas.criar();
    Booking dados = reserva.booking();

    List<Integer> encontradas =
        bookings
            .listar(
                Map.of("lastname", dados.lastname(), "checkin", dados.bookingdates().checkin()))
            .path("bookingid");

    assertThat(encontradas)
        .as("BUG-08: reservas com check-in na data filtrada")
        .containsExactly(reserva.bookingid());
  }

  @Test
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("BUG-09: data inválida no filtro deveria responder 400")
  void dataInvalidaNoFiltro() {
    int status = bookings.listar(Map.of("checkin", "abc")).statusCode();

    assertThat(status).as("BUG-09: status do filtro com data \"abc\"").isEqualTo(400);
  }

  @Test
  @Severity(SeverityLevel.MINOR)
  @DisplayName("BUG-10: excluir uma reserva que não existe deveria responder 404")
  void excluirReservaInexistente() {
    int status = bookings.excluir(ID_INEXISTENTE, auth.tokenValido()).statusCode();

    assertThat(status).as("BUG-10: status ao excluir ID inexistente").isEqualTo(404);
  }

  @Test
  @Severity(SeverityLevel.BLOCKER)
  @DisplayName("BUG-11: o ID da reserva não deveria mudar em uma alteração")
  void idNaoDeveriaMudar() {
    CreatedBooking reserva = reservas.criar();
    // ID alto e aleatório, para nunca atingir a reserva de outra pessoa.
    int outroId = 900_000_000 + (int) (Math.random() * 90_000_000);

    bookings.atualizarParcialmente(
        reserva.bookingid(), Map.of("bookingid", outroId), auth.tokenValido());
    reservas.apagarDepois(outroId, reserva.booking().lastname());

    assertThat(bookings.consultar(reserva.bookingid()).statusCode())
        .as("BUG-11: status da consulta pelo ID original depois do PATCH")
        .isEqualTo(200);
  }
}
