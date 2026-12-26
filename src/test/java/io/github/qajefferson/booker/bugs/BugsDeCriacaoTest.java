package io.github.qajefferson.booker.bugs;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.qajefferson.booker.client.BookingClient;
import io.github.qajefferson.booker.data.BookingFactory;
import io.github.qajefferson.booker.support.BugsConhecidos;
import io.github.qajefferson.booker.support.ReservasDeTeste;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Dados inválidos na criação: em todos os casos a API deveria responder 400. */
@BugsConhecidos
@Feature("Bugs conhecidos")
@DisplayName("Bugs na criação de reserva")
class BugsDeCriacaoTest {

  @RegisterExtension final ReservasDeTeste reservas = new ReservasDeTeste();

  private final BookingClient bookings = new BookingClient();

  @ParameterizedTest(name = "BUG-02: sem {0}")
  @ValueSource(strings = {"firstname", "lastname", "totalprice", "depositpaid", "bookingdates"})
  @Severity(SeverityLevel.NORMAL)
  @DisplayName("BUG-02: a falta de um campo obrigatório deveria responder 400")
  void campoObrigatorioAusente(String campo) {
    Map<String, Object> reserva = BookingFactory.validaComoMapa();
    reserva.remove(campo);

    deveSerRecusada("BUG-02: reserva sem " + campo, reserva);
  }

  @Test
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("BUG-03: preço em texto deveria ser recusado")
  void precoEmTexto() {
    deveSerRecusada("BUG-03: reserva com preço \"abc\"", reservaCom("totalprice", "abc"));
  }

  @Test
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("BUG-04: preço negativo deveria ser recusado")
  void precoNegativo() {
    deveSerRecusada("BUG-04: reserva com preço -1", reservaCom("totalprice", -1));
  }

  @Test
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("BUG-05: os centavos do preço não deveriam ser perdidos")
  void centavosDoPreco() {
    Number gravado = criar(reservaCom("totalprice", 150.75)).path("booking.totalprice");

    assertThat(gravado.doubleValue()).as("BUG-05: preço gravado para 150.75").isEqualTo(150.75);
  }

  @Test
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("BUG-06: depósito \"false\" em texto não deveria virar pago")
  void depositoEmTexto() {
    deveSerRecusada("BUG-06: reserva com depósito \"false\"", reservaCom("depositpaid", "false"));
  }

  @Test
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("BUG-07: check-out antes do check-in deveria ser recusado")
  void checkoutAntesDoCheckin() {
    deveSerRecusada(
        "BUG-07: reserva com check-out antes do check-in",
        BookingFactory.valida().comPeriodo("2027-03-15", "2027-03-10"));
  }

  private void deveSerRecusada(String descricao, Object reserva) {
    assertThat(criar(reserva).statusCode()).as(descricao).isEqualTo(400);
  }

  /** Se a API aceitar a reserva, ela entra na limpeza. */
  private Response criar(Object reserva) {
    Response resposta = bookings.criar(reserva);
    if (resposta.statusCode() == 200) {
      reservas.apagarDepois(resposta);
    }
    return resposta;
  }

  private static Map<String, Object> reservaCom(String campo, Object valor) {
    Map<String, Object> reserva = BookingFactory.validaComoMapa();
    reserva.put(campo, valor);
    return reserva;
  }
}
