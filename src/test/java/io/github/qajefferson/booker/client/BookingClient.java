package io.github.qajefferson.booker.client;

import io.restassured.response.Response;
import java.util.Map;

/**
 * Operações de {@code /booking}.
 *
 * <p>Só envia a requisição e devolve a resposta: quem decide o que é certo é o teste. O corpo é
 * {@code Object} para aceitar tanto uma reserva válida quanto um {@code Map} com dados inválidos.
 */
public class BookingClient {

  private static final String RESERVAS = "/booking";
  private static final String RESERVA = "/booking/{id}";

  public Response criar(Object corpo) {
    return Requisicao.nova().body(corpo).post(RESERVAS);
  }

  public Response consultar(int id) {
    return Requisicao.nova().get(RESERVA, id);
  }

  public Response listar(Map<String, String> filtros) {
    return Requisicao.nova().queryParams(filtros).get(RESERVAS);
  }

  public Response substituir(int id, Object corpo, Autenticacao autenticacao) {
    return Requisicao.nova(autenticacao).body(corpo).put(RESERVA, id);
  }

  public Response atualizarParcialmente(int id, Object corpo, Autenticacao autenticacao) {
    return Requisicao.nova(autenticacao).body(corpo).patch(RESERVA, id);
  }

  public Response excluir(int id, Autenticacao autenticacao) {
    return Requisicao.nova(autenticacao).delete(RESERVA, id);
  }
}
