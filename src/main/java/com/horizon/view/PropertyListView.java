package com.horizon.view;

import com.horizonrent.frontend.dto.PagedPropertyResponse;
import com.horizonrent.frontend.dto.PropertyListResponse;
import com.horizonrent.frontend.service.PropertyApiService;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.horizon.base.ui.MainLayout; // Import MainLayout

@Route(value = "properties", layout = MainLayout.class) // Add layout
@PageTitle("Browse Properties | Horizon Rent")
@CssImport("./themes/default/views/property-list-view.css")
public class PropertyListView extends VerticalLayout {

    private final PropertyApiService propertyApiService;

    final Div cardContainer = new Div();
    final Paginator paginator;
    private final ProgressBar progressBar = new ProgressBar();
    final Span emptyState = new Span("No properties found.");

    public PropertyListView(PropertyApiService propertyApiService) {
        this.propertyApiService = propertyApiService;
        addClassName("property-list-view");
        setSizeFull();

        paginator = new Paginator(this::onPageChange);
        configureCardContainer();
        configureProgressBar();
        emptyState.setVisible(false);

        add(progressBar, cardContainer, emptyState, paginator);
        updateList(0);
    }

    private void configureProgressBar() {
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
    }

    private void configureCardContainer() {
        cardContainer.addClassName("property-card-container");
    }

    private void onPageChange(int page) {
        updateList(page);
    }

    private void updateList(int page) {
        progressBar.setVisible(true);
        cardContainer.removeAll();
        emptyState.setVisible(false);

        PagedPropertyResponse response = propertyApiService.getAllProperties(page, 12, "createdAt", "desc");

        if (response.getContent().isEmpty()) {
            emptyState.setVisible(true);
        } else {
            response.getContent().forEach(property -> {
                cardContainer.add(new PropertyCard((PropertyListResponse) property));
            });
        }

        paginator.setPage(response.getCurrentPage(), response.getTotalPages());
        progressBar.setVisible(false);
    }
}
