package fr.avenirsesr.portfolio.security.principal.infrastructure.adapter.synchronization;

import fr.avenirsesr.portfolio.security.accesscontrol.infrastructure.adapter.synchronization.RBACAssignmentSynchronizer;
import java.util.concurrent.locks.ReentrantLock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Creates the accounts of the external users of the back-office that have none yet, for instance
 * after an import, and gives them the roles of their categories. On demand only.
 */
@Service
@RequiredArgsConstructor
public class AccountSynchronizer {

  private final ReentrantLock lock = new ReentrantLock();
  private final PrincipalSynchronizer principalSynchronizer;
  private final RBACAssignmentSynchronizer rbacAssignmentSynchronizer;
  private final TransactionTemplate transactionTemplate;

  public void synchronize() {
    if (!lock.tryLock()) {
      throw new IllegalStateException("Account synchronization already running");
    }

    try {
      transactionTemplate.executeWithoutResult(
          status -> {
            principalSynchronizer.synchronize();
            rbacAssignmentSynchronizer.synchronize();
          });
    } finally {
      lock.unlock();
    }
  }
}
