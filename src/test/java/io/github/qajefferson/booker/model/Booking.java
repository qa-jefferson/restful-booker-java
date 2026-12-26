package io.github.qajefferson.booker.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Reserva, com os mesmos nomes de campo do JSON da API. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Booking(
    String firstname,
    String lastname,
    int totalprice,
    boolean depositpaid,
    BookingDates bookingdates,
    String additionalneeds) {

  public Booking comNome(String nome) {
    return new Booking(
        nome, lastname, totalprice, depositpaid, bookingdates, additionalneeds);
  }

  public Booking comPreco(int preco) {
    return new Booking(
        firstname, lastname, preco, depositpaid, bookingdates, additionalneeds);
  }

  public Booking comDeposito(boolean pago) {
    return new Booking(firstname, lastname, totalprice, pago, bookingdates, additionalneeds);
  }

  public Booking comPeriodo(String checkin, String checkout) {
    return new Booking(
        firstname,
        lastname,
        totalprice,
        depositpaid,
        new BookingDates(checkin, checkout),
        additionalneeds);
  }

  public Booking semPedidosAdicionais() {
    return new Booking(firstname, lastname, totalprice, depositpaid, bookingdates, null);
  }
}
