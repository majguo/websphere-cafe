package cafe.ejb;

import java.lang.invoke.MethodHandles;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cafe.model.entity.Coffee;

/**
 * Stateless session bean exposing Cafe CRUD operations.
 * <p>
 * Container-managed JPA {@link EntityManager} bound to the
 * {@code coffees} persistence unit (JTA datasource
 * {@code jdbc/WebSphereCafeDB}).
 */
@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class CafeServiceBean implements CafeServiceLocal {

	private static final Logger logger = Logger.getLogger(MethodHandles.lookup().lookupClass().getName());

	@PersistenceContext(unitName = "coffees")
	private EntityManager entityManager;

	@Override
	public List<Coffee> getAllCoffees() {
		logger.log(Level.INFO, "Finding all coffees.");
		return entityManager.createNamedQuery("findAllCoffees", Coffee.class).getResultList();
	}

	@Override
	public Coffee createCoffee(Coffee coffee) {
		logger.log(Level.INFO, "Persisting new coffee {0}.", coffee);
		entityManager.persist(coffee);
		entityManager.flush();
		return coffee;
	}

	@Override
	public void deleteCoffee(long coffeeId) {
		logger.log(Level.INFO, "Removing coffee {0}.", coffeeId);
		Coffee coffee = entityManager.find(Coffee.class, coffeeId);
		if (coffee != null) {
			entityManager.remove(coffee);
		}
	}

	@Override
	public Coffee findCoffee(long coffeeId) {
		logger.log(Level.INFO, "Finding coffee {0}.", coffeeId);
		return entityManager.find(Coffee.class, coffeeId);
	}
}
