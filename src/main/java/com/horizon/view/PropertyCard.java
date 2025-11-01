package com.horizon.view;

import com.horizonrent.frontend.dto.PropertyListResponse;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

public class PropertyCard extends VerticalLayout {

    public PropertyCard(PropertyListResponse property) {
        addClassName("property-card");
        setSpacing(false);
        getThemeList().add("spacing-s");

        Image image = new Image(property.getPrimaryImageUrl(), "Property image");
        image.addClassName("property-image");

        Span title = new Span(property.getTitle());
        title.addClassName("property-title");

        Span location = new Span(property.getCity() + ", " + property.getState());
        location.addClassName("property-location");

        Span price = new Span("$" + property.getPrice().toString() + "/month");
        price.addClassName("property-price");

        Div details = new Div(
                new Span(property.getBedrooms() + " bds"),
                new Span(property.getBathrooms() + " ba"),
                new Span(property.getSquareFeet() + " sqft")
        );
        details.addClassName("property-details");

        add(image, title, location, price, details);

        addClickListener(e -> {
            UI.getCurrent().navigate("property/" + property.getId()); // Changed route
        });
    }
}
