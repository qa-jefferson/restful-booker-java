package io.github.qajefferson.booker.client;

import static io.restassured.RestAssured.given;

import io.github.qajefferson.booker.config.Configuracao;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/** Ponto de partida comum de todas as requisições. */
final class Requisicao {

  private static final RequestSpecification BASE =
      new RequestSpecBuilder()
          .setBaseUri(Configuracao.atual().baseUrl())
          .setContentType(ContentType.JSON)
          // Texto exato: a API responde 418 para a lista de tipos que ContentType.JSON enviaria.
          .setAccept("application/json")
          .setConfig(
              RestAssuredConfig.config()
                  .logConfig(
                      LogConfig.logConfig().enableLoggingOfRequestAndResponseIfValidationFails()))
          .addFilter(new AllureRestAssured())
          .build();

  private Requisicao() {}

  static RequestSpecification nova() {
    return given().spec(BASE);
  }

  static RequestSpecification nova(Autenticacao autenticacao) {
    return nova().headers(autenticacao.headers());
  }
}
