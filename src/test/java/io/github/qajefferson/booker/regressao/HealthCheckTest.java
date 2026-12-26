package io.github.qajefferson.booker.regressao;

import io.github.qajefferson.booker.client.HealthClient;
import io.github.qajefferson.booker.support.Regressao;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Regressao
@Feature("Saúde da API")
@DisplayName("Saúde da API")
class HealthCheckTest {

  @Test
  @DisplayName("responde que está no ar")
  void respondeQueEstaNoAr() {
    new HealthClient().ping().then().statusCode(201);
  }
}
