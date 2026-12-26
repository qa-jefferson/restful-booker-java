package io.github.qajefferson.booker.regressao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

import io.github.qajefferson.booker.client.AuthClient;
import io.github.qajefferson.booker.config.Configuracao;
import io.github.qajefferson.booker.support.Regressao;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Regressao
@Feature("Autenticação")
@DisplayName("Autenticação")
class AutenticacaoTest {

  private final AuthClient auth = new AuthClient();
  private final Configuracao configuracao = Configuracao.atual();

  @Test
  @DisplayName("credenciais válidas geram um token")
  void credenciaisValidasGeramToken() {
    auth.autenticar(configuracao.usuario(), configuracao.senha())
        .then()
        .statusCode(200)
        .body("token", not(blankOrNullString()));
  }

  @Test
  @DisplayName("cada login gera um token diferente")
  void cadaLoginGeraTokenDiferente() {
    assertThat(auth.tokenValido()).isNotEqualTo(auth.tokenValido());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "usuário errado, outro, password123",
    "senha errada, admin, errada",
    "senha com caixa diferente, admin, PASSWORD123",
    "senha vazia, admin, ''",
  })
  @DisplayName("credenciais inválidas não geram token")
  void credenciaisInvalidasNaoGeramToken(String caso, String usuario, String senha) {
    auth.autenticar(usuario, senha)
        .then()
        .body("token", nullValue())
        .body("reason", equalTo("Bad credentials"));
  }
}
