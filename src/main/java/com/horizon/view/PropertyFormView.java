package com.horizon.view;

import com.horizon.base.ui.MainLayout;
import com.horizonrent.frontend.dto.PropertyRequest;
import com.horizonrent.frontend.model.Address;
import com.horizonrent.frontend.model.Amenity;
import com.horizonrent.frontend.model.PropertyStatus;
import com.horizonrent.frontend.model.PropertyType;
import com.horizonrent.frontend.service.PropertyApiService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.annotation.SpringComponent;
import com.vaadin.flow.spring.annotation.UIScope;
import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.stream.Collectors;

@Route(value = "create-property", layout = MainLayout.class)
@PageTitle("Create New Property")
@PermitAll
@SpringComponent
@UIScope
public class PropertyFormView extends VerticalLayout {

    private final PropertyApiService propertyApiService;

    private final Binder<PropertyRequest> binder = new Binder<>(PropertyRequest.class);

    private TextField title = new TextField("Title");
    private TextArea description = new TextArea("Description");
    private TextField streetAddress = new TextField("Street Address");
    private TextField city = new TextField("City");
    private TextField state = new TextField("State");
    private TextField zipCode = new TextField("Zip Code");
    private TextField country = new TextField("Country");
    private NumberField price = new NumberField("Price");
    private NumberField bedrooms = new NumberField("Bedrooms");
    private NumberField bathrooms = new NumberField("Bathrooms");
    private NumberField squareFeet = new NumberField("Square Feet");
    private ComboBox<PropertyType> propertyType = new ComboBox<>("Property Type");
    private ComboBox<PropertyStatus> status = new ComboBox<>("Status");
    private TextField amenities = new TextField("Amenities (comma-separated)");
    private TextField ownerId = new TextField("Owner ID"); // This would ideally be a lookup or based on logged-in user

    private Button saveButton = new Button("Save Property");

    @Autowired
    public PropertyFormView(PropertyApiService propertyApiService) {
        this.propertyApiService = propertyApiService;
        addClassName("create-property-view");

        Component form = createForm();

        add(new H2("Create New Property"));
        add(form);
        setupBinder();
        setupListeners();

        // Center the form horizontally
        setAlignItems(Alignment.CENTER);
        
        setSizeFull();
    }

    private Component createForm() {
        FormLayout formLayout = new FormLayout();
        formLayout.add(title, description, streetAddress, city, state, zipCode, country, price, bedrooms, bathrooms, squareFeet, propertyType, status, amenities, ownerId);
        formLayout.add(saveButton);

        // Configure ComboBoxes
        propertyType.setItems(PropertyType.values());
        propertyType.setItemLabelGenerator(type -> type.name().replace("_", " "));
        status.setItems(PropertyStatus.values());
        status.setItemLabelGenerator(s -> s.name().replace("_", " "));

        return formLayout;
    }

    private void setupBinder() {
        // Simple required validators for demonstration
        binder.forField(title).asRequired("Title is required").bind(PropertyRequest::getTitle, PropertyRequest::setTitle);
        binder.forField(description).bind(PropertyRequest::getDescription, PropertyRequest::setDescription);

        // Address binding
        binder.bind(streetAddress,
                propertyRequest -> propertyRequest.getAddress() != null ? propertyRequest.getAddress().getStreet() : "",
                (propertyRequest, value) -> {
                    if (propertyRequest.getAddress() == null) propertyRequest.setAddress(new Address());
                    propertyRequest.getAddress().setStreet(value);
                });
        binder.bind(city,
                propertyRequest -> propertyRequest.getAddress() != null ? propertyRequest.getAddress().getCity() : "",
                (propertyRequest, value) -> {
                    if (propertyRequest.getAddress() == null) propertyRequest.setAddress(new Address());
                    propertyRequest.getAddress().setCity(value);
                });
        binder.bind(state,
                propertyRequest -> propertyRequest.getAddress() != null ? propertyRequest.getAddress().getState() : "",
                (propertyRequest, value) -> {
                    if (propertyRequest.getAddress() == null) propertyRequest.setAddress(new Address());
                    propertyRequest.getAddress().setState(value);
                });
        binder.bind(zipCode,
                propertyRequest -> propertyRequest.getAddress() != null ? propertyRequest.getAddress().getZipCode() : "",
                (propertyRequest, value) -> {
                    if (propertyRequest.getAddress() == null) propertyRequest.setAddress(new Address());
                    propertyRequest.getAddress().setZipCode(value);
                });
        binder.bind(country,
                propertyRequest -> propertyRequest.getAddress() != null ? propertyRequest.getAddress().getCountry() : "",
                (propertyRequest, value) -> {
                    if (propertyRequest.getAddress() == null) propertyRequest.setAddress(new Address());
                    propertyRequest.getAddress().setCountry(value);
                });

        binder.forField(price)
                .asRequired("Price is required")
                .withConverter(
                        value -> value == null ? null : BigDecimal.valueOf(value),
                        bd -> bd == null ? null : bd.doubleValue()
                )
                .bind(PropertyRequest::getPrice, PropertyRequest::setPrice);
        binder.forField(bedrooms)
                .withConverter(
                        value -> value == null ? null : value.intValue(),
                        i -> i == null ? null : i.doubleValue()
                )
                .bind(PropertyRequest::getBedrooms, PropertyRequest::setBedrooms);
        binder.forField(bathrooms)
                .withConverter(
                        value -> value == null ? null : value.intValue(),
                        i -> i == null ? null : i.doubleValue()
                )
                .bind(PropertyRequest::getBathrooms, PropertyRequest::setBathrooms);
        binder.forField(squareFeet)
                .withConverter(
                        value -> value == null ? null : value.intValue(),
                        i -> i == null ? null : i.doubleValue()
                )
                .bind(PropertyRequest::getSquareFeet, PropertyRequest::setSquareFeet);
        binder.forField(propertyType).asRequired("Property type is required").bind(PropertyRequest::getPropertyType, PropertyRequest::setPropertyType);
        binder.forField(status).asRequired("Status is required").bind(PropertyRequest::getStatus, PropertyRequest::setStatus);

        // Amenities binding (comma-separated string to List<Amenity>)
        binder.forField(amenities)
                .withConverter(
                        s -> Arrays.stream(s.split(","))
                                .map(String::trim)
                                .filter(e -> !e.isEmpty())
                                .map(Amenity::new) // Assuming Amenity has a constructor that takes a name
                                .collect(Collectors.toList()),
                        list -> list != null ? list.stream().map(Amenity::getName).collect(Collectors.joining(",")) : ""
                )
                .bind(PropertyRequest::getAmenities, PropertyRequest::setAmenities);

        binder.forField(ownerId).asRequired("Owner ID is required").bind(PropertyRequest::getOwnerId, PropertyRequest::setOwnerId);

        // Initialize empty property request for the form
        binder.setBean(new PropertyRequest());
    }

    private void setupListeners() {
        saveButton.addClickListener(event -> {
            if (binder.isValid()) {
                try {
                    PropertyRequest newProperty = binder.getBean();
                    propertyApiService.createProperty(newProperty);
                    Notification.show("Property created successfully!", 3000, Notification.Position.MIDDLE);
                    // Navigate back to the property list view
                    getUI().ifPresent(ui -> ui.navigate(PropertyListView.class));
                } catch (Exception e) {
                    Notification.show("Error creating property: " + e.getMessage(), 3000, Notification.Position.MIDDLE);
                    e.printStackTrace();
                }
            } else {
                Notification.show("Please correct the errors in the form.", 3000, Notification.Position.MIDDLE);
            }
        });
    }
}
