package com.pivot.banking.account.infrastructure.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pivot.banking.account.domain.Account;
import com.pivot.banking.account.domain.AccountType;
import com.pivot.banking.account.domain.CustomerType;
import com.pivot.banking.account.domain.Money;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.data.relational.core.mapping.Column;

/** Unit tests for the primary flag mapping in the account persistence entity. */
class AccountEntityTest {

  @Test
  void primaryFlagIsMappedInBothDirections() {
    // Arrange
    Account account = account(true);

    // Act
    AccountEntity entity = AccountEntity.fromDomain(account);
    Account restored =
        entity.toDomain(account.holders(), account.holderType(), account.authorizedSigners());

    // Assert
    assertTrue(entity.isPrimary());
    assertTrue(restored.primary());
    assertEquals(account.primary(), restored.primary());
    assertFalse(AccountEntity.fromDomain(account(false)).isPrimary());
  }

  @Test
  void legacyRowWithoutPrimaryColumnValueLoadsAsNonPrimary() {
    // Arrange
    AccountEntity legacy = new AccountEntity();
    legacy.setAccountType(AccountType.SAVINGS.name());
    legacy.setCurrency("PEN");
    legacy.setBalance(BigDecimal.ZERO);

    // Act
    Account restored =
        legacy.toDomain(List.of(UUID.randomUUID()), CustomerType.PERSONAL, List.of());

    // Assert
    assertFalse(restored.primary());
    assertEquals(new Money(BigDecimal.ZERO, "PEN"), restored.minimumDailyAverage());
  }

  @Test
  void primaryPropertyUsesTheIsPrimaryColumn() throws NoSuchFieldException {
    // Arrange / Act
    Column column = AccountEntity.class.getDeclaredField("primary").getAnnotation(Column.class);

    // Assert
    assertNotNull(column);
    assertEquals("is_primary", column.value());
  }

  private Account account(boolean primary) {
    return new Account(
        UUID.randomUUID(),
        "19100012345678",
        AccountType.SAVINGS,
        new Money(new BigDecimal("100.00"), "PEN"),
        new Money(BigDecimal.ZERO, "PEN"),
        List.of(UUID.randomUUID()),
        CustomerType.PERSONAL,
        List.of(),
        null,
        20,
        null,
        0,
        YearMonth.now(),
        0L,
        Instant.now(),
        primary);
  }
}
