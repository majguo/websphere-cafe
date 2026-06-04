package cafe.client;

import java.util.List;

import com.google.gwt.user.client.rpc.AsyncCallback;

import cafe.shared.CoffeeDTO;

/**
 * Async twin of {@link CafeService}. Required by GWT-RPC: every
 * method has the same name, takes an extra trailing
 * {@link AsyncCallback} parameter, and returns {@code void}.
 */
public interface CafeServiceAsync {

	void getAllCoffees(AsyncCallback<List<CoffeeDTO>> callback);

	void createCoffee(CoffeeDTO coffee, AsyncCallback<CoffeeDTO> callback);

	void deleteCoffee(long coffeeId, AsyncCallback<Void> callback);
}
