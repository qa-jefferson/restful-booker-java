package io.github.qajefferson.booker.model;

/** Período da reserva, com datas no formato AAAA-MM-DD. */
public record BookingDates(String checkin, String checkout) {}
