package cafe.ejb;

import java.util.List;

import javax.ejb.Local;

import cafe.model.entity.Coffee;

/**
 * Local business interface for the Cafe stateless session bean.
 * <p>
 * Accessed by the GWT-RPC servlet running in the same EAR via
 * {@code @EJB} injection.
 */
@Local
public interface CafeServiceLocal {

	List<Coffee> getAllCoffees();

	Coffee createCoffee(Coffee coffee);

	void deleteCoffee(long coffeeId);

	Coffee findCoffee(long coffeeId);
}
