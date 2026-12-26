package io.github.qajefferson.booker.client;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/** Forma de se identificar para a API, representada pelos headers que ela exige. */
public record Autenticacao(Map<String, String> headers) {

  public static Autenticacao nenhuma() {
    return new Autenticacao(Map.of());
  }

  public static Autenticacao token(String token) {
    return new Autenticacao(Map.of("Cookie", "token=" + token));
  }

  public static Autenticacao basica(String usuario, String senha) {
    byte[] credencial = (usuario + ":" + senha).getBytes(StandardCharsets.UTF_8);
    return new Autenticacao(
        Map.of("Authorization", "Basic " + Base64.getEncoder().encodeToString(credencial)));
  }
}
