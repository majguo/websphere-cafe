package cafe.shared;

import java.io.Serializable;

/**
 * GWT-RPC transfer object for a Coffee.
 * <p>
 * Lives in the {@code shared} package so that both the GWT client
 * (cross-compiled to JavaScript) and the server-side RPC servlet
 * reference the exact same class. Implements {@link Serializable}
 * (with a default constructor) which is what GWT-RPC's serialization
 * policy generator requires.
 */
public class CoffeeDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	private String name;
	private double price;

	public CoffeeDTO() {
	}

	public CoffeeDTO(Long id, String name, double price) {
		this.id = id;
		this.name = name;
		this.price = price;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}
}
