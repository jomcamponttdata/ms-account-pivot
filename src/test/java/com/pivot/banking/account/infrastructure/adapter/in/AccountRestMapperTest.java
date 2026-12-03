package com.pivot.banking.account.infrastructure.adapter.in;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.pivot.banking.account.adapter.in.dto.AccountCreateRequest;
import com.pivot.banking.account.adapter.in.dto.AccountUpdateRequest;
import com.pivot.banking.account.adapter.in.dto.AuthorizedSigner;
import com.pivot.banking.account.adapter.in.dto.CheckingAccountCreateRequest;
import com.pivot.banking.account.adapter.in.dto.FixedTermAccountCreateRequest;
import com.pivot.banking.account.adapter.in.dto.OperationRequest;
import com.pivot.banking.account.adapter.in.dto.SavingsAccountCreateRequest;
import com.pivot.banking.account.domain.Account;
import com.pivot.banking.account.domain.AccountType;
import com.pivot.banking.account.domain.CustomerType;
import com.pivot.banking.account.domain.Money;
import com.pivot.banking.account.domain.MovementReceipt;
import com.pivot.banking.account.domain.MovementType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Unit tests for REST request and response mapping. */
class AccountRestMapperTest {

  private final AccountRestMapper mapper = new AccountRestMapper();

  @Test
  void mapsEverySupportedCreateRequestType() {
    // Arrange
    UUID holder = UUID.randomUUID();
    var savings = new SavingsAccountCreateRequest();
    savings.setHolders(List.of(holder));
    savings.setCurrency("PEN");
    savings.setMaxMonthlyMovements(10);
    var checking = new CheckingAccountCreateRequest();
    checking.setHolders(List.of(holder));
    checking.setCurrency("USD");
    checking.setMaintenanceFee(new BigDecimal("2.50"));
    checking.setAuthorizedSigners(List.of(apiSigner()));
    var fixedTerm = new FixedTermAccountCreateRequest();
    fixedTerm.setHolders(List.of(holder));
    fixedTerm.setCurrency("PEN");
    fixedTerm.setAllowedMovementDay(15);

    // Act
    var savingsCommand = mapper.toCreateCommand(savings);
    var checkingCommand = mapper.toCreateCommand(checking);
    var fixedTermCommand = mapper.toCreateCommand(fixedTerm);

    // Assert
    assertEquals(AccountType.SAVINGS, savingsCommand.accountType());
    assertEquals(10, savingsCommand.maxMonthlyMovements());
    assertEquals(AccountType.CHECKING, checkingCommand.accountType());
    assertEquals("USD", checkingCommand.maintenanceFee().currency());
    assertEquals(1, checkingCommand.authorizedSigners().size());
    assertEquals(AccountType.FIXED_TERM, fixedTermCommand.accountType());
    assertEquals(15, fixedTermCommand.allowedMovementDay());
  }

  @Test
  void mapsOptionalOpeningAmountWithExplicitAndDefaultCurrency() {
    // Arrange
    UUID holder = UUID.randomUUID();
    var savings = new SavingsAccountCreateRequest();
    savings.setHolders(List.of(holder));
    savings.setCurrency("USD");
    savings.setOpeningAmount(new BigDecimal("50.00"));
    savings.setMaxMonthlyMovements(10);
    var checking = new CheckingAccountCreateRequest();
    checking.setHolders(List.of(holder));
    checking.setCurrency("PEN");
    checking.setOpeningAmount(new BigDecimal("30.00"));
    checking.setMaintenanceFee(new BigDecimal("2.50"));
    var fixedTerm = new FixedTermAccountCreateRequest();
    fixedTerm.setHolders(List.of(holder));
    fixedTerm.setCurrency("PEN");
    fixedTerm.setAllowedMovementDay(15);
    var noCurrency = new SavingsAccountCreateRequest();
    noCurrency.setHolders(List.of(holder));
    noCurrency.setCurrency(null);
    noCurrency.setOpeningAmount(new BigDecimal("5.00"));
    noCurrency.setMaxMonthlyMovements(10);

    // Act
    var savingsCommand = mapper.toCreateCommand(savings);
    var checkingCommand = mapper.toCreateCommand(checking);
    var fixedTermCommand = mapper.toCreateCommand(fixedTerm);
    var defaultCurrencyCommand = mapper.toCreateCommand(noCurrency);

    // Assert
    assertEquals(new Money(new BigDecimal("50.00"), "USD"), savingsCommand.openingAmount());
    assertEquals(new Money(new BigDecimal("30.00"), "PEN"), checkingCommand.openingAmount());
    assertNull(fixedTermCommand.openingAmount());
    assertEquals(new Money(new BigDecimal("5.00"), "PEN"), defaultCurrencyCommand.openingAmount());
  }

  @Test
  void mapsOptionalMinimumDailyAverageWithExplicitAndDefaultCurrency() {
    // Arrange
    UUID holder = UUID.randomUUID();
    var explicit = new SavingsAccountCreateRequest();
    explicit.setHolders(List.of(holder));
    explicit.setCurrency("USD");
    explicit.setMaxMonthlyMovements(10);
    explicit.setMinimumDailyAverage(new BigDecimal("300.00"));
    var defaultCurrency = new SavingsAccountCreateRequest();
    defaultCurrency.setHolders(List.of(holder));
    defaultCurrency.setCurrency(null);
    defaultCurrency.setMaxMonthlyMovements(10);
    defaultCurrency.setMinimumDailyAverage(new BigDecimal("100.00"));
    var omitted = new SavingsAccountCreateRequest();
    omitted.setHolders(List.of(holder));
    omitted.setCurrency("PEN");
    omitted.setMaxMonthlyMovements(10);

    // Act
    var explicitCommand = mapper.toCreateCommand(explicit);
    var defaultCommand = mapper.toCreateCommand(defaultCurrency);
    var omittedCommand = mapper.toCreateCommand(omitted);

    // Assert
    assertEquals(new Money(new BigDecimal("300.00"), "USD"), explicitCommand.minimumDailyAverage());
    assertEquals(new Money(new BigDecimal("100.00"), "PEN"), defaultCommand.minimumDailyAverage());
    assertNull(omittedCommand.minimumDailyAverage());
  }

  @Test
  void mapsPrimaryFlagWithExplicitNullAndDefaultValues() {
    // Arrange
    UUID holder = UUID.randomUUID();
    var savingsPrimary = new SavingsAccountCreateRequest();
    savingsPrimary.setHolders(List.of(holder));
    savingsPrimary.setCurrency("PEN");
    savingsPrimary.setMaxMonthlyMovements(10);
    savingsPrimary.setPrimary(true);
    var savingsNull = new SavingsAccountCreateRequest();
    savingsNull.setHolders(List.of(holder));
    savingsNull.setCurrency("PEN");
    savingsNull.setMaxMonthlyMovements(10);
    savingsNull.setPrimary(null);
    var checkingPrimary = new CheckingAccountCreateRequest();
    checkingPrimary.setHolders(List.of(holder));
    checkingPrimary.setCurrency("PEN");
    checkingPrimary.setMaintenanceFee(new BigDecimal("2.50"));
    checkingPrimary.setPrimary(true);
    var checkingDefault = new CheckingAccountCreateRequest();
    checkingDefault.setHolders(List.of(holder));
    checkingDefault.setCurrency("PEN");
    checkingDefault.setMaintenanceFee(new BigDecimal("2.50"));
    var fixedTerm = new FixedTermAccountCreateRequest();
    fixedTerm.setHolders(List.of(holder));
    fixedTerm.setCurrency("PEN");
    fixedTerm.setAllowedMovementDay(15);

    // Act
    var savingsPrimaryCommand = mapper.toCreateCommand(savingsPrimary);
    var savingsNullCommand = mapper.toCreateCommand(savingsNull);
    var checkingPrimaryCommand = mapper.toCreateCommand(checkingPrimary);
    var checkingDefaultCommand = mapper.toCreateCommand(checkingDefault);
    var fixedTermCommand = mapper.toCreateCommand(fixedTerm);

    // Assert
    assertTrue(savingsPrimaryCommand.primary());
    assertFalse(savingsNullCommand.primary());
    assertTrue(checkingPrimaryCommand.primary());
    assertFalse(checkingDefaultCommand.primary());
    assertFalse(fixedTermCommand.primary());
  }

  @Test
  void rejectsUnsupportedCreateRequest() {
    // Arrange
    AccountCreateRequest unsupported =
        new AccountCreateRequest() {
          @Override
          public Enum getAccountType() {
            return null;
          }
        };

    // Act
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> mapper.toCreateCommand(unsupported));

    // Assert
    assertEquals("Unsupported account creation request", error.getMessage());
  }

  @Test
  void mapsUpdateRequestWithAndWithoutOptionalFields() {
    // Arrange
    UUID holder = UUID.randomUUID();
    var withoutFee = new AccountUpdateRequest();
    withoutFee.setHolders(List.of(holder));
    withoutFee.setAuthorizedSigners(null);
    var withFee = new AccountUpdateRequest();
    withFee.setHolders(List.of(holder));
    withFee.setAuthorizedSigners(List.of(apiSigner()));
    withFee.setMaintenanceFee(new BigDecimal("3.00"));

    // Act
    var first = mapper.toUpdateCommand(withoutFee);
    var second = mapper.toUpdateCommand(withFee);

    // Assert
    assertNull(first.maintenanceFee());
    assertEquals(List.of(), first.authorizedSigners());
    assertEquals(new Money(new BigDecimal("3.00"), "PEN"), second.maintenanceFee());
    assertEquals(1, second.authorizedSigners().size());
  }

  @Test
  void mapsOperationRequestWithDefaultAndExplicitCurrency() {
    // Arrange
    var withDefault = new OperationRequest();
    withDefault.setAmount(new BigDecimal("10.00"));
    var withExplicit = new OperationRequest();
    withExplicit.setAmount(new BigDecimal("20.00"));
    withExplicit.setCurrency("USD");
    withExplicit.setDescription("ATM");

    // Act
    var first = mapper.toOperationCommand(withDefault);
    var second = mapper.toOperationCommand(withExplicit);

    // Assert
    assertEquals(new Money(new BigDecimal("10.00"), "PEN"), first.amount());
    assertEquals(new Money(new BigDecimal("20.00"), "USD"), second.amount());
    assertEquals("ATM", second.description());
  }

  @Test
  void mapsAccountWithAndWithoutMaintenanceFeeToResponse() {
    // Arrange
    Account withFee =
        account(
            new BigDecimal("2.50"),
            new Money(new BigDecimal("1.00"), "PEN"),
            List.of(
                new com.pivot.banking.account.domain.AuthorizedSigner(
                    "Carlos Ruiz", "DNI", "45678912")));
    Account withoutFee = account(null, null, List.of());

    // Act
    var first = mapper.toResponse(withFee);
    var second = mapper.toResponse(withoutFee);
    var balance = mapper.toBalanceResponse(withoutFee);
    var receipt =
        mapper.toMovementResponse(
            new MovementReceipt(
                "movement-1",
                MovementType.DEPOSIT,
                new BigDecimal("1.00"),
                "PEN",
                Instant.parse("2025-01-01T00:00:00Z")));

    // Assert
    assertEquals(new BigDecimal("1.00"), first.getMaintenanceFee());
    assertEquals(1, first.getAuthorizedSigners().size());
    assertNull(second.getMaintenanceFee());
    assertEquals(0, second.getAuthorizedSigners().size());
    assertEquals("BANK_ACCOUNT", balance.getProductType().getValue());
    assertEquals("DEPOSIT", receipt.getMovementType().getValue());
  }

  private AuthorizedSigner apiSigner() {
    return new AuthorizedSigner("Carlos Ruiz", AuthorizedSigner.DocumentTypeEnum.DNI, "45678912");
  }

  private Account account(
      BigDecimal maintenanceFee,
      Money fee,
      List<com.pivot.banking.account.domain.AuthorizedSigner> signers) {
    return new Account(
        UUID.randomUUID(),
        "19100012345678",
        AccountType.CHECKING,
        new Money(new BigDecimal("100.00"), "PEN"),
        List.of(UUID.randomUUID()),
        CustomerType.BUSINESS,
        signers,
        fee,
        null,
        null,
        0,
        YearMonth.from(LocalDate.now()),
        0L,
        Instant.parse("2025-01-01T00:00:00Z"));
  }
}
