package com.pivot.banking.account.infrastructure.adapter.out.event;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pivot.banking.account.domain.AccountOpenedEvent;
import com.pivot.banking.account.domain.AccountPrimaryChangedEvent;
import com.pivot.banking.account.domain.AccountType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.stream.function.StreamBridge;

/** Unit tests for the Spring Cloud Stream account event publisher. */
@ExtendWith(MockitoExtension.class)
class StreamBridgeAccountEventPublisherTest {

  @Mock private StreamBridge streamBridge;

  @Test
  void publishesOpenedEventThroughTheConfiguredBinding() {
    // Arrange
    var publisher = new StreamBridgeAccountEventPublisher(streamBridge);
    AccountOpenedEvent event = openedEvent();
    when(streamBridge.send(eq(StreamBridgeAccountEventPublisher.OPENED_BINDING), eq(event)))
        .thenReturn(true);

    // Act
    var result = publisher.publishOpened(event).test().awaitDone(5, TimeUnit.SECONDS);

    // Assert
    result.assertComplete();
    verify(streamBridge)
        .send(eq(StreamBridgeAccountEventPublisher.OPENED_BINDING), eq(event));
  }

  @Test
  void publishesPrimaryChangedEventThroughTheConfiguredBinding() {
    // Arrange
    var publisher = new StreamBridgeAccountEventPublisher(streamBridge);
    AccountPrimaryChangedEvent event = primaryChangedEvent();
    when(streamBridge.send(
            eq(StreamBridgeAccountEventPublisher.PRIMARY_CHANGED_BINDING), eq(event)))
        .thenReturn(true);

    // Act
    var result = publisher.publishPrimaryChanged(event).test().awaitDone(5, TimeUnit.SECONDS);

    // Assert
    result.assertComplete();
    verify(streamBridge)
        .send(eq(StreamBridgeAccountEventPublisher.PRIMARY_CHANGED_BINDING), eq(event));
  }

  @Test
  void absorbsBrokerFailures() {
    // Arrange
    var publisher = new StreamBridgeAccountEventPublisher(streamBridge);
    when(streamBridge.send(anyString(), any()))
        .thenThrow(new IllegalStateException("broker unavailable"));

    // Act
    var result = publisher.publishOpened(openedEvent()).test().awaitDone(5, TimeUnit.SECONDS);

    // Assert
    result.assertComplete();
    verify(streamBridge).send(anyString(), any());
  }

  @Test
  void completesWhenBridgeReportsNoDelivery() {
    // Arrange
    var publisher = new StreamBridgeAccountEventPublisher(streamBridge);
    when(streamBridge.send(anyString(), any())).thenReturn(false);

    // Act
    var result = publisher.publishPrimaryChanged(primaryChangedEvent()).test().awaitDone(5, TimeUnit.SECONDS);

    // Assert
    result.assertComplete();
  }

  private AccountOpenedEvent openedEvent() {
    UUID holder = UUID.randomUUID();
    Instant now = Instant.parse("2026-02-01T00:00:00Z");
    return new AccountOpenedEvent(
        UUID.randomUUID(),
        holder,
        List.of(holder),
        AccountType.SAVINGS,
        "PEN",
        new BigDecimal("100.00"),
        true,
        now,
        "corr-1");
  }

  private AccountPrimaryChangedEvent primaryChangedEvent() {
    UUID holder = UUID.randomUUID();
    Instant now = Instant.parse("2026-02-01T00:00:00Z");
    return new AccountPrimaryChangedEvent(
        UUID.randomUUID(),
        holder,
        List.of(holder),
        AccountType.SAVINGS.name(),
        "PEN",
        new BigDecimal("100.00"),
        true,
        UUID.randomUUID(),
        now,
        "corr-1");
  }
}
