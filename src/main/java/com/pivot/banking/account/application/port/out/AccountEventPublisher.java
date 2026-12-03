package com.pivot.banking.account.application.port.out;

import com.pivot.banking.account.domain.AccountOpenedEvent;
import com.pivot.banking.account.domain.AccountPrimaryChangedEvent;
import io.reactivex.rxjava3.core.Completable;

/** Outbound boundary for account lifecycle events. */
public interface AccountEventPublisher {

  /** Publishes an account-opened event to downstream consumers. */
  Completable publishOpened(AccountOpenedEvent event);

  /** Publishes a primary-account-changed event to downstream consumers. */
  Completable publishPrimaryChanged(AccountPrimaryChangedEvent event);
}
