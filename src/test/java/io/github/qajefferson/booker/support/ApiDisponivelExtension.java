package io.github.qajefferson.booker.support;

import io.github.qajefferson.booker.config.Configuracao;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ExtensionContext.Namespace;

/**
 * Espera a API responder antes do primeiro teste, uma vez por execução.
 *
 * <p>Separa "a API está fora do ar" de "o teste falhou", com uma mensagem que diz o que fazer.
 */
public class ApiDisponivelExtension implements BeforeAllCallback {

  private static final Duration ESPERA_MAXIMA = Duration.ofSeconds(60);
  private static final Duration INTERVALO = Duration.ofSeconds(2);
  private static final Duration LIMITE_POR_CHAMADA = Duration.ofSeconds(10);

  @Override
  public void beforeAll(ExtensionContext contexto) {
    boolean disponivel =
        contexto
            .getRoot()
            .getStore(Namespace.create(ApiDisponivelExtension.class))
            .computeIfAbsent("disponivel", chave -> esperarResposta(), Boolean.class);
    if (!disponivel) {
      throw new IllegalStateException(
          """
          A API não respondeu em %d segundos: %s
          Isso é problema de ambiente, não do teste. Para rodar na tua máquina:
            docker compose up -d --wait
            ./mvnw test -Dambiente=local"""
              .formatted(ESPERA_MAXIMA.toSeconds(), Configuracao.atual().baseUrl()));
    }
  }

  private static boolean esperarResposta() {
    HttpClient http = HttpClient.newHttpClient();
    HttpRequest ping =
        HttpRequest.newBuilder(URI.create(Configuracao.atual().baseUrl() + "/ping"))
            .timeout(LIMITE_POR_CHAMADA)
            .build();
    Instant limite = Instant.now().plus(ESPERA_MAXIMA);
    while (Instant.now().isBefore(limite)) {
      try {
        if (http.send(ping, HttpResponse.BodyHandlers.discarding()).statusCode() == 201) {
          return true;
        }
      } catch (IOException aindaForaDoAr) {
        // Tenta de novo até o limite.
      } catch (InterruptedException interrompido) {
        Thread.currentThread().interrupt();
        return false;
      }
      if (!esperar()) {
        return false;
      }
    }
    return false;
  }

  private static boolean esperar() {
    try {
      Thread.sleep(INTERVALO.toMillis());
      return true;
    } catch (InterruptedException interrompido) {
      Thread.currentThread().interrupt();
      return false;
    }
  }
}
