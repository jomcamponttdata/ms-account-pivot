package com.pivot.banking.account.infrastructure.adapter.out.event;

import com.pivot.banking.account.application.port.out.AccountEventPublisher;
import com.pivot.banking.account.domain.AccountOpenedEvent;
import com.pivot.banking.account.domain.AccountPrimaryChangedEvent;
import io.reactivex.rxjava3.core.Completable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Publishes account events through Spring Cloud Stream output bindings.
 *
 * <p>Delivery is best effort: a broker failure is logged and swallowed because the local database
 * commit remains the source of truth for an opened account.
 */
@Component
public class StreamBridgeAccountEventPublisher implements AccountEventPublisher {

  /** Name of the account-opened output binding declared in the service configuration. */
  public static final String OPENED_BINDING = "accountOpened-out-0";

  /** Name of the primary-changed output binding declared in the service configuration. */
  public static final String PRIMARY_CHANGED_BINDING = "accountPrimaryChanged-out-0";

  private static final Logger LOGGER =
      LoggerFactory.getLogger(StreamBridgeAccountEventPublisher.class);

  private final StreamBridge streamBridge;

  /** Creates the publisher with the Spring Cloud Stream bridge. */
  public StreamBridgeAccountEventPublisher(StreamBridge streamBridge) {
    this.streamBridge = streamBridge;
  }

  /** Sends an account-opened event to the configured Kafka destination. */
  @Override
  public Completable publishOpened(AccountOpenedEvent event) {
    return send(OPENED_BINDING, event);
  }

  /** Sends a primary-account-changed event to the configured Kafka destination. */
  @Override
  public Completable publishPrimaryChanged(AccountPrimaryChangedEvent event) {
    return send(PRIMARY_CHANGED_BINDING, event);
  }

  /** Sends one event, absorbing broker failures so account creation never rolls back. */
  private Completable send(String binding, Object event) {
    // StreamBridge.send() is synchronous: keep it off the WebFlux event loop.
    Mono<Void> delivery =
        Mono.<Void>fromRunnable(
                () -> {
                  if (!streamBridge.send(binding, event)) {
                    LOGGER.warn("No message was sent to binding {}", binding);
                  }
                })
            .doOnError(
                failure -> LOGGER.warn("Could not publish event to binding {}", binding, failure))
            .onErrorComplete()
            .subscribeOn(Schedulers.boundedElastic());
    return RxJava3Adapter.monoToCompletable(delivery);
  }
}
