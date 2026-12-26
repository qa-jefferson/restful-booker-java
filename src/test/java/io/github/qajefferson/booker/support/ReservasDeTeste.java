package io.github.qajefferson.booker.support;

import io.github.qajefferson.booker.client.AuthClient;
import io.github.qajefferson.booker.client.Autenticacao;
import io.github.qajefferson.booker.client.BookingClient;
import io.github.qajefferson.booker.data.BookingFactory;
import io.github.qajefferson.booker.model.Booking;
import io.github.qajefferson.booker.model.CreatedBooking;
import io.restassured.response.Response;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/** Cria as reservas de um teste e apaga todas quando ele termina, passando ou falhando. */
public class ReservasDeTeste implements AfterEachCallback {

  private record Criada(int id, String sobrenome) {}

  private final BookingClient bookings = new BookingClient();
  private final List<Criada> criadas = new ArrayList<>();

  public CreatedBooking criar() {
    return criar(BookingFactory.valida());
  }

  public CreatedBooking criar(Booking reserva) {
    Response resposta = bookings.criar(reserva).then().statusCode(200).extract().response();
    apagarDepois(resposta);
    return resposta.as(CreatedBooking.class);
  }

  /**
   * Inclui na limpeza uma reserva que o próprio teste criou.
   *
   * <p>Lê só o necessário da resposta, porque os testes de bug recebem respostas malformadas.
   */
  public void apagarDepois(Response criacao) {
    apagarDepois(criacao.path("bookingid"), criacao.path("booking.lastname"));
  }

  public void apagarDepois(int id, String sobrenome) {
    criadas.add(new Criada(id, sobrenome));
  }

  @Override
  public void afterEach(ExtensionContext contexto) {
    List<Criada> restantes = criadas.stream().filter(this::aindaExiste).toList();
    criadas.clear();
    if (!restantes.isEmpty()) {
      Autenticacao token = new AuthClient().tokenValido();
      restantes.forEach(reserva -> bookings.excluir(reserva.id(), token));
    }
  }

  /**
   * Confere o sobrenome, que é único, antes de apagar: depois de um reinício da API o mesmo ID pode
   * ser da reserva de outra pessoa.
   */
  private boolean aindaExiste(Criada reserva) {
    Response resposta = bookings.consultar(reserva.id());
    return resposta.statusCode() == 200
        && reserva.sobrenome().equals(resposta.path("lastname"));
  }
}
