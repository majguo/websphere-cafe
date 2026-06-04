package cafe.client;

import java.util.List;

import com.google.gwt.core.client.EntryPoint;
import com.google.gwt.core.client.GWT;
import com.google.gwt.event.dom.client.ClickEvent;
import com.google.gwt.event.dom.client.ClickHandler;
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.rpc.AsyncCallback;
import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.HorizontalPanel;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.VerticalPanel;

import cafe.shared.CoffeeDTO;

/**
 * GWT EntryPoint for the Cafe sample. Renders a simple CRUD UI that
 * talks to the server-side EJB-backed {@code CafeService} via GWT-RPC.
 */
public class Cafe implements EntryPoint {

	private final CafeServiceAsync cafeService = GWT.create(CafeService.class);

	private final FlexTable coffeesTable = new FlexTable();
	private final TextBox nameBox = new TextBox();
	private final TextBox priceBox = new TextBox();

	@Override
	public void onModuleLoad() {
		VerticalPanel root = new VerticalPanel();
		root.setSpacing(8);
		root.add(new Label("WebSphere Cafe (GWT-RPC + J2EE)"));

		coffeesTable.setText(0, 0, "ID");
		coffeesTable.setText(0, 1, "Name");
		coffeesTable.setText(0, 2, "Price");
		coffeesTable.setText(0, 3, "");
		root.add(coffeesTable);

		HorizontalPanel addPanel = new HorizontalPanel();
		addPanel.setSpacing(4);
		nameBox.getElement().setPropertyString("placeholder", "name");
		priceBox.getElement().setPropertyString("placeholder", "price");
		Button addButton = new Button("Add coffee");
		addPanel.add(nameBox);
		addPanel.add(priceBox);
		addPanel.add(addButton);
		root.add(addPanel);

		RootPanel.get("cafeContainer").add(root);

		addButton.addClickHandler(new ClickHandler() {
			@Override
			public void onClick(ClickEvent event) {
				addCoffee();
			}
		});

		refresh();
	}

	private void refresh() {
		cafeService.getAllCoffees(new AsyncCallback<List<CoffeeDTO>>() {
			@Override
			public void onFailure(Throwable caught) {
				Window.alert("Failed to load coffees: " + caught.getMessage());
			}

			@Override
			public void onSuccess(List<CoffeeDTO> result) {
				while (coffeesTable.getRowCount() > 1) {
					coffeesTable.removeRow(1);
				}
				int row = 1;
				for (final CoffeeDTO c : result) {
					coffeesTable.setText(row, 0, String.valueOf(c.getId()));
					coffeesTable.setText(row, 1, c.getName());
					coffeesTable.setText(row, 2, String.valueOf(c.getPrice()));
					Button del = new Button("Delete");
					del.addClickHandler(new ClickHandler() {
						@Override
						public void onClick(ClickEvent event) {
							deleteCoffee(c.getId());
						}
					});
					coffeesTable.setWidget(row, 3, del);
					row++;
				}
			}
		});
	}

	private void addCoffee() {
		String name = nameBox.getText().trim();
		String priceText = priceBox.getText().trim();
		if (name.isEmpty() || priceText.isEmpty()) {
			Window.alert("Both name and price are required.");
			return;
		}
		double price;
		try {
			price = Double.parseDouble(priceText);
		} catch (NumberFormatException e) {
			Window.alert("Price must be numeric.");
			return;
		}
		CoffeeDTO dto = new CoffeeDTO(null, name, price);
		cafeService.createCoffee(dto, new AsyncCallback<CoffeeDTO>() {
			@Override
			public void onFailure(Throwable caught) {
				Window.alert("Failed to create coffee: " + caught.getMessage());
			}

			@Override
			public void onSuccess(CoffeeDTO result) {
				nameBox.setText("");
				priceBox.setText("");
				refresh();
			}
		});
	}

	private void deleteCoffee(long id) {
		cafeService.deleteCoffee(id, new AsyncCallback<Void>() {
			@Override
			public void onFailure(Throwable caught) {
				Window.alert("Failed to delete coffee: " + caught.getMessage());
			}

			@Override
			public void onSuccess(Void result) {
				refresh();
			}
		});
	}
}
