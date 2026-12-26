package io.github.qajefferson.booker.bugs;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.qajefferson.booker.client.AuthClient;
import io.github.qajefferson.booker.support.BugsConhecidos;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@BugsConhecidos
@Feature("Bugs conhecidos")
@DisplayName("Bugs de autenticação")
class BugsDeAutenticacaoTest {

  @Test
  @Severity(SeverityLevel.CRITICAL)
  @DisplayName("BUG-01: login com senha errada deveria responder 401")
  void loginInvalidoDeveriaResponder401() {
    int status = new AuthClient().autenticar("admin", "errada").statusCode();

    assertThat(status).as("BUG-01: status do login com senha errada").isEqualTo(401);
  }
}
