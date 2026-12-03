package com.pivot.banking.account.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Immutable event emitted when an account becomes the primary account of its holders.
 *
 * <p>It carries the new account's balance and the identifier of the account that stopped being
 * primary, so downstream read models can replace the old snapshot in one step. The balance is a
 * plain decimal paired with {@code currency} so consumers do not depend on this service's {@link
 * Money} type.
 */
public record AccountPrimaryChangedEvent(
    UUID accountId,
    UUID customerId,
    List<UUID> holders,
    String accountType,
    String currency,
    BigDecimal balance,
    boolean primary,
    UUID previousPrimaryAccountId,
    Instant changedAt,
    String correlationId) {

  /** Defensively copies the holder collection. */
  public AccountPrimaryChangedEvent {
    holders = List.copyOf(holders);
  }
}
