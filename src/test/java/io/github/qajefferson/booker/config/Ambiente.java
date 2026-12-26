package io.github.qajefferson.booker.config;

import java.util.Arrays;
import java.util.Locale;

/** Lugares onde a API pode estar rodando. */
public enum Ambiente {
  ONLINE("https://restful-booker.herokuapp.com"),
  LOCAL("http://localhost:3001");

  private final String url;

  Ambiente(String url) {
    this.url = url;
  }

  public String url() {
    return url;
  }

  static Ambiente porNome(String nome) {
    return Arrays.stream(values())
        .filter(ambiente -> ambiente.name().equalsIgnoreCase(nome))
        .findFirst()
        .orElseThrow(
            () ->
                new IllegalArgumentException(
                    "Ambiente desconhecido: '%s'. Use um destes: %s"
                        .formatted(nome, Arrays.toString(values()).toLowerCase(Locale.ROOT))));
  }
}
