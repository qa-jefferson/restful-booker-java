package io.github.qajefferson.booker.client;

import io.github.qajefferson.booker.config.Configuracao;
import io.restassured.response.Response;
import java.util.Map;

/** Operações de {@code /auth}. */
public class AuthClient {

  public Response autenticar(String usuario, String senha) {
    return Requisicao.nova()
        .body(Map.of("username", usuario, "password", senha))
        .post("/auth");
  }

  /** Gera um token novo com o usuário de demonstração. */
  public Autenticacao tokenValido() {
    Configuracao configuracao = Configuracao.atual();
    String token =
        autenticar(configuracao.usuario(), configuracao.senha())
            .then()
            .statusCode(200)
            .extract()
            .path("token");
    return Autenticacao.token(token);
  }
}
