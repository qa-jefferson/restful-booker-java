package io.github.qajefferson.booker.data;

import io.github.qajefferson.booker.model.Booking;
import io.github.qajefferson.booker.model.BookingDates;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.datafaker.Faker;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/** Cria a massa de dados das reservas. */
public final class BookingFactory {

  private static final Faker FAKER = new Faker(Locale.forLanguageTag("pt-BR"));
  private static final ObjectMapper MAPPER = new ObjectMapper();

  private BookingFactory() {}

  /** Reserva válida, com sobrenome único para não se confundir com a de outra pessoa. */
  public static Booking valida() {
    LocalDate checkin = LocalDate.now().plusDays(FAKER.number().numberBetween(1, 180));
    LocalDate checkout = checkin.plusDays(FAKER.number().numberBetween(1, 15));
    return new Booking(
        FAKER.name().firstName(),
        "QA-" + UUID.randomUUID(),
        FAKER.number().numberBetween(100, 5_000),
        true,
        new BookingDates(checkin.toString(), checkout.toString()),
        "Café da manhã");
  }

  /** Reserva válida em forma de mapa, para o teste trocar ou remover campos à vontade. */
  public static Map<String, Object> validaComoMapa() {
    return MAPPER.convertValue(valida(), new TypeReference<Map<String, Object>>() {});
  }
}
