package io.github.qajefferson.booker.regressao;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.qajefferson.booker.client.AuthClient;
import io.github.qajefferson.booker.client.Autenticacao;
import io.github.qajefferson.booker.client.BookingClient;
import io.github.qajefferson.booker.config.Configuracao;
import io.github.qajefferson.booker.model.Booking;
import io.github.qajefferson.booker.model.CreatedBooking;
import io.github.qajefferson.booker.support.Regressao;
import io.github.qajefferson.booker.support.ReservasDeTeste;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Tabela de decisão: operação x credencial = resultado. */
@Regressao
@Feature("Autorização")
@DisplayName("Autorização")
class AutorizacaoTest {

  enum Operacao {
    PUT,
    PATCH,
    DELETE
  }

  enum Credencial {
    NENHUMA,
    TOKEN_INVALIDO,
    SENHA_ERRADA,
    TOKEN,
    BASICA
  }

  @RegisterExtension final ReservasDeTeste reservas = new ReservasDeTeste();

  private final BookingClient bookings = new BookingClient();

  @ParameterizedTest(name = "{0} com credencial {1} responde {2}")
  @CsvSource({
    "PUT,    NENHUMA,        403",
    "PUT,    TOKEN_INVALIDO, 403",
    "PUT,    SENHA_ERRADA,   403",
    "PATCH,  NENHUMA,        403",
    "PATCH,  TOKEN_INVALIDO, 403",
    "PATCH,  SENHA_ERRADA,   403",
    "DELETE, NENHUMA,        403",
    "DELETE, TOKEN_INVALIDO, 403",
    "DELETE, SENHA_ERRADA,   403",
  })
  @DisplayName("sem credencial válida, a operação é negada e a reserva não muda")
  void semCredencialValidaNadaMuda(Operacao operacao, Credencial credencial, int status) {
    CreatedBooking reserva = reservas.criar();

    executar(operacao, reserva, credencial).then().statusCode(status);

    Booking depois =
        bookings.consultar(reserva.bookingid()).then().statusCode(200).extract().as(Booking.class);
    assertThat(depois).isEqualTo(reserva.booking());
  }

  @ParameterizedTest(name = "{0} com credencial {1} responde {2}")
  @CsvSource({
    "PUT,    TOKEN,  200",
    "PUT,    BASICA, 200",
    "PATCH,  TOKEN,  200",
    "PATCH,  BASICA, 200",
    "DELETE, TOKEN,  201",
    "DELETE, BASICA, 201",
  })
  @DisplayName("com credencial válida, a operação é aceita")
  void comCredencialValidaEAceita(Operacao operacao, Credencial credencial, int status) {
    CreatedBooking reserva = reservas.criar();

    executar(operacao, reserva, credencial).then().statusCode(status);
  }

  private Response executar(Operacao operacao, CreatedBooking reserva, Credencial credencial) {
    int id = reserva.bookingid();
    Autenticacao autenticacao = autenticacaoDe(credencial);
    return switch (operacao) {
      case PUT -> bookings.substituir(id, reserva.booking().comNome("Outro"), autenticacao);
      case PATCH -> bookings.atualizarParcialmente(id, Map.of("firstname", "Outro"), autenticacao);
      case DELETE -> bookings.excluir(id, autenticacao);
    };
  }

  private static Autenticacao autenticacaoDe(Credencial credencial) {
    Configuracao configuracao = Configuracao.atual();
    return switch (credencial) {
      case NENHUMA -> Autenticacao.nenhuma();
      case TOKEN_INVALIDO -> Autenticacao.token("token-que-nao-existe");
      case SENHA_ERRADA -> Autenticacao.basica(configuracao.usuario(), "errada");
      case TOKEN -> new AuthClient().tokenValido();
      case BASICA -> Autenticacao.basica(configuracao.usuario(), configuracao.senha());
    };
  }
}
