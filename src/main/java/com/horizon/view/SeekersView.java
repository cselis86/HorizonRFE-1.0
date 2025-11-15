package com.horizon.view;

import com.horizon.base.ui.MainLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route(value = "seekers", layout = MainLayout.class)
@PageTitle("Seekers | Horizon Rent")
@PermitAll
public class SeekersView extends VerticalLayout {

    public SeekersView() {
        add(new H1("Property Seekers"));
    }
}
