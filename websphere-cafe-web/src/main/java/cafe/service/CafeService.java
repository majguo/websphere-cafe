package cafe.service;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cafe.model.entity.Coffee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * Spring-managed Cafe service exposing CRUD operations against the
 * {@link Coffee} JPA entity.
 * <p>
 * Replaces the previous {@code @Stateless} EJB ({@code CafeServiceBean})
 * with a Spring {@code @Service}. Transactions are managed by Spring's
 * {@code JpaTransactionManager} configured in {@code AppConfig}.
 */
@Service
@Transactional
public class CafeService {

	private static final Logger logger = Logger.getLogger(MethodHandles.lookup().lookupClass().getName());

	@PersistenceContext
	private EntityManager entityManager;

	@Transactional(readOnly = true)
	public List<Coffee> getAllCoffees() {
		logger.log(Level.INFO, "Finding all coffees.");
		return entityManager.createNamedQuery("findAllCoffees", Coffee.class).getResultList();
	}

	public Coffee createCoffee(Coffee coffee) {
		logger.log(Level.INFO, "Persisting new coffee {0}.", coffee);
		entityManager.persist(coffee);
		entityManager.flush();
		return coffee;
	}

	public void deleteCoffee(long coffeeId) {
		logger.log(Level.INFO, "Removing coffee {0}.", coffeeId);
		Coffee coffee = entityManager.find(Coffee.class, coffeeId);
		if (coffee != null) {
			entityManager.remove(coffee);
		}
	}

	@Transactional(readOnly = true)
	public Coffee findCoffee(long coffeeId) {
		logger.log(Level.INFO, "Finding coffee {0}.", coffeeId);
		return entityManager.find(Coffee.class, coffeeId);
	}
}
