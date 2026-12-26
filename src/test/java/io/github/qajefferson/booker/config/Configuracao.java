package io.github.qajefferson.booker.config;

/**
 * Configuração da execução, lida uma única vez.
 *
 * <p>O usuário e a senha são os de demonstração, publicados na documentação da própria API.
 */
public record Configuracao(String baseUrl, String usuario, String senha) {

  private static final Configuracao ATUAL = carregar();

  public static Configuracao atual() {
    return ATUAL;
  }

  private static Configuracao carregar() {
    String urlInformada = System.getProperty("baseUrl", "");
    String url =
        urlInformada.isBlank()
            ? Ambiente.porNome(System.getProperty("ambiente", "online")).url()
            : urlInformada;
    return new Configuracao(url, "admin", "password123");
  }
}
