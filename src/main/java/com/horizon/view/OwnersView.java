package com.horizon.view;

import com.horizon.base.ui.MainLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route(value = "owners", layout = MainLayout.class)
@PageTitle("Owners | Horizon Rent")
@PermitAll
public class OwnersView extends VerticalLayout {

    public OwnersView() {
        add(new H1("Property Owners"));
    }
}
