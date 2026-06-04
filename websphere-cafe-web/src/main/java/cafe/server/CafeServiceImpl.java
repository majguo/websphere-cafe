package cafe.server;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.ejb.EJB;

import com.google.gwt.user.server.rpc.RemoteServiceServlet;

import cafe.client.CafeService;
import cafe.ejb.CafeServiceLocal;
import cafe.model.entity.Coffee;
import cafe.shared.CoffeeDTO;

/**
 * Server-side GWT-RPC endpoint. Extends GWT's {@link RemoteServiceServlet}
 * (which is itself an {@link javax.servlet.http.HttpServlet}) and delegates
 * all business logic to the {@link CafeServiceLocal} stateless session bean
 * injected via {@code @EJB}.
 * <p>
 * Translates between the {@link Coffee} JPA entity (server-only) and the
 * {@link CoffeeDTO} transfer object (shared with the GWT client).
 */
public class CafeServiceImpl extends RemoteServiceServlet implements CafeService {

	private static final long serialVersionUID = 1L;
	private static final Logger logger = Logger.getLogger(MethodHandles.lookup().lookupClass().getName());

	@EJB
	private CafeServiceLocal cafeService;

	@Override
	public List<CoffeeDTO> getAllCoffees() {
		List<Coffee> coffees = cafeService.getAllCoffees();
		List<CoffeeDTO> dtos = new ArrayList<CoffeeDTO>(coffees.size());
		for (Coffee c : coffees) {
			dtos.add(toDto(c));
		}
		return dtos;
	}

	@Override
	public CoffeeDTO createCoffee(CoffeeDTO coffee) {
		try {
			Coffee entity = new Coffee(coffee.getName(), coffee.getPrice());
			Coffee saved = cafeService.createCoffee(entity);
			return toDto(saved);
		} catch (RuntimeException e) {
			logger.log(Level.SEVERE, "Error creating coffee " + coffee, e);
			throw e;
		}
	}

	@Override
	public void deleteCoffee(long coffeeId) {
		try {
			cafeService.deleteCoffee(coffeeId);
		} catch (RuntimeException e) {
			logger.log(Level.SEVERE, "Error deleting coffee " + coffeeId, e);
			throw e;
		}
	}

	private static CoffeeDTO toDto(Coffee c) {
		return new CoffeeDTO(c.getId(), c.getName(), c.getPrice());
	}
}
