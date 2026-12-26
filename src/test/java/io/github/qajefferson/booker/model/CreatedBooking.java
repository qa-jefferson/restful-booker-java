package io.github.qajefferson.booker.model;

/** Resposta da criação: o ID gerado e a reserva gravada. */
public record CreatedBooking(int bookingid, Booking booking) {}
