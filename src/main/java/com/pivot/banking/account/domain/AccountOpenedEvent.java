package com.pivot.banking.account.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Immutable event emitted after a new account has been persisted. It carries the data downstream
 * services need to build their local account read models.
 *
 * <p>The {@code balance} is a plain decimal amount (paired with {@code currency}) so consumers can
 * deserialize the event without depending on this service's {@link Money} type.
 */
public record AccountOpenedEvent(
    UUID accountId,
    UUID customerId,
    List<UUID> holders,
    AccountType accountType,
    String currency,
    BigDecimal balance,
    boolean primary,
    Instant createdAt,
    String correlationId) {

  /** Defensively copies the holder collection. */
  public AccountOpenedEvent {
    holders = List.copyOf(holders);
  }
}
