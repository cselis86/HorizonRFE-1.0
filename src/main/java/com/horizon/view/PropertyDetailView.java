package com.horizon.view;

import com.horizonrent.frontend.dto.PropertyDetailResponse;
import com.horizonrent.frontend.exception.PropertyNotFoundException;
import com.horizonrent.frontend.service.PropertyApiService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.horizon.base.ui.MainLayout; // Import MainLayout

@Route(value = "properties/:propertyId", layout = MainLayout.class) // Add layout
@PageTitle("Property Details | Horizon Rent")
@CssImport("./themes/default/views/property-detail-view.css")
public class PropertyDetailView extends VerticalLayout implements HasUrlParameter<Long> {

    private final PropertyApiService propertyApiService;
    private Long propertyId;

    final Div content = new Div();
    final Div errorDisplay = new Div();

    public PropertyDetailView(PropertyApiService propertyApiService) {
        this.propertyApiService = propertyApiService;
        addClassName("property-detail-view");
        setSizeFull();
        add(content, errorDisplay);
        errorDisplay.setVisible(false);
    }

    @Override
    public void setParameter(BeforeEvent event, Long propertyId) {
        this.propertyId = propertyId;
        loadPropertyDetails();
    }

    private void loadPropertyDetails() {
        content.removeAll();
        errorDisplay.setVisible(false);
        try {
            PropertyDetailResponse property = propertyApiService.getPropertyById(propertyId);
            displayProperty(property);
        } catch (PropertyNotFoundException ex) {
            showNotFoundError();
        } catch (Exception ex) {
            showGenericError();
        }
    }

    private void displayProperty(PropertyDetailResponse property) {
        // Back button
        Button backButton = new Button("Back to List", e -> UI.getCurrent().navigate("properties"));
        content.add(backButton);

        // Image Gallery
        HorizontalLayout imageGallery = new HorizontalLayout();
        imageGallery.addClassName("image-gallery");
        property.getImages().forEach(image -> {
            Image img = new Image(image.getUrl(), image.getDescription());
            img.addClassName("property-detail-image");
            imageGallery.add(img);
        });
        content.add(imageGallery);

        // Property Header
        content.add(new H1(property.getTitle()));
        content.add(new Span("Price: $" + property.getPrice() + "/month"));
        content.add(new Span(property.getAddress().getCity() + ", " + property.getAddress().getState()));

        // Key Details
        HorizontalLayout keyDetails = new HorizontalLayout(
                new Span(property.getBedrooms() + " bds"),
                new Span(property.getBathrooms() + " ba"),
                new Span(property.getSquareFeet() + " sqft"),
                new Span(property.getPropertyType().toString())
        );
        keyDetails.addClassName("key-details");
        content.add(keyDetails);

        // Description
        content.add(new H2("Description"));
        content.add(new Span(property.getDescription()));

        // Amenities
        if (property.getAmenities() != null && !property.getAmenities().isEmpty()) {
            content.add(new H2("Amenities"));
            VerticalLayout amenitiesList = new VerticalLayout();
            property.getAmenities().forEach(amenity -> amenitiesList.add(new Span(amenity.getName())));
            content.add(amenitiesList);
        }

        // Address
        content.add(new H2("Address"));
        content.add(new Span(property.getAddress().getStreet()));
        content.add(new Span(property.getAddress().getCity() + ", " + property.getAddress().getState() + " " + property.getAddress().getZipCode()));
        content.add(new Span(property.getAddress().getCountry()));

        // Apply Button
        Button applyButton = new Button("Apply Now (Coming Soon)");
        applyButton.setEnabled(false);
        content.add(applyButton);
    }

    private void showNotFoundError() {
        errorDisplay.setText("Property not found.");
        errorDisplay.setVisible(true);
    }

    private void showGenericError() {
        errorDisplay.setText("An error occurred while loading property details.");
        errorDisplay.setVisible(true);
    }
}
