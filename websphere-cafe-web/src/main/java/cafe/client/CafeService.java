package cafe.client;

import java.util.List;

import com.google.gwt.user.client.rpc.RemoteService;
import com.google.gwt.user.client.rpc.RemoteServiceRelativePath;

import cafe.shared.CoffeeDTO;

/**
 * Synchronous GWT-RPC service interface. The relative path
 * {@code "cafe"} is resolved against the host page's module base URL
 * and matches the {@code <url-pattern>} of {@code CafeServiceImpl}
 * in {@code web.xml}.
 */
@RemoteServiceRelativePath("cafe")
public interface CafeService extends RemoteService {

	List<CoffeeDTO> getAllCoffees();

	CoffeeDTO createCoffee(CoffeeDTO coffee);

	void deleteCoffee(long coffeeId);
}
