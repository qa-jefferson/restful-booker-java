package io.github.qajefferson.booker.client;

import io.restassured.response.Response;

/** Operação de {@code /ping}. */
public class HealthClient {

  public Response ping() {
    return Requisicao.nova().get("/ping");
  }
}
