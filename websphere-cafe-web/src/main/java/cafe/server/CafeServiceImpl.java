package cafe.server;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.support.SpringBeanAutowiringSupport;

import com.google.gwt.user.server.rpc.jakarta.RemoteServiceServlet;

import cafe.client.CafeService;
import cafe.model.entity.Coffee;
import cafe.shared.CoffeeDTO;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;

/**
 * Server-side GWT-RPC endpoint.
 * <p>
 * Extends {@link RemoteServiceServlet} from {@code gwt-servlet-jakarta}
 * (a {@code jakarta.servlet.http.HttpServlet}) and delegates business
 * logic to the Spring-managed {@link cafe.service.CafeService} bean.
 * <p>
 * Because servlets are instantiated by the servlet container (Tomcat),
 * not Spring, autowiring is wired up explicitly in {@link #init} via
 * {@link SpringBeanAutowiringSupport#processInjectionBasedOnCurrentContext}.
 */
public class CafeServiceImpl extends RemoteServiceServlet implements CafeService {

	private static final long serialVersionUID = 1L;
	private static final Logger logger = Logger.getLogger(MethodHandles.lookup().lookupClass().getName());

	@Autowired
	private cafe.service.CafeService cafeService;

	@Override
	public void init(ServletConfig config) throws ServletException {
		super.init(config);
		SpringBeanAutowiringSupport.processInjectionBasedOnCurrentContext(this);
	}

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
