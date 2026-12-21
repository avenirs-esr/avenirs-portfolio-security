package fr.avenirsesr.portfolio.security.principal.infrastructure.adapter.synchronization;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.avenirsesr.portfolio.common.testutils.BddLogger;
import fr.avenirsesr.portfolio.security.accesscontrol.infrastructure.adapter.synchronization.RBACAssignmentSynchronizer;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

class AccountSynchronizerTest {

  private final PrincipalSynchronizer principals = mock(PrincipalSynchronizer.class);
  private final RBACAssignmentSynchronizer assignments = mock(RBACAssignmentSynchronizer.class);
  private final PlatformTransactionManager transactions = mock(PlatformTransactionManager.class);
  private final AccountSynchronizer synchronizer =
      new AccountSynchronizer(principals, assignments, new TransactionTemplate(transactions));

  @Test
  void shouldCreateTheAccountsThenTheirRoles() {
    BddLogger.given("external users without account");
    BddLogger.when("synchronizing the accounts");
    synchronizer.synchronize();

    BddLogger.then("the accounts are created before their roles");
    var order = inOrder(principals, assignments);
    order.verify(principals).synchronize();
    order.verify(assignments).synchronize();
  }

  @Test
  void shouldRollBackWhenAnAccountCannotBeCreated() {
    BddLogger.given("a failing creation of accounts");
    var status = new SimpleTransactionStatus();
    when(transactions.getTransaction(any())).thenReturn(status);
    var failure = new IllegalStateException("boom");
    when(principals.synchronize()).thenThrow(failure);

    BddLogger.when("synchronizing the accounts");
    assertThatThrownBy(synchronizer::synchronize).isSameAs(failure);

    BddLogger.then("nothing is kept");
    verify(assignments, never()).synchronize();
    verify(transactions).rollback(status);
  }

  @Test
  void shouldRejectASecondSynchronizationWhileOneIsRunning() {
    BddLogger.given("a synchronization already running");
    var concurrentFailure = new AtomicReference<Throwable>();
    doAnswer(
            invocation -> {
              var other =
                  new Thread(
                      () -> {
                        try {
                          synchronizer.synchronize();
                        } catch (Throwable t) {
                          concurrentFailure.set(t);
                        }
                      });
              other.start();
              other.join();
              return null;
            })
        .when(assignments)
        .synchronize();

    BddLogger.when("a second one is requested");
    synchronizer.synchronize();

    BddLogger.then("it is rejected");
    assertThat(concurrentFailure.get())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Account synchronization already running");
  }
}
