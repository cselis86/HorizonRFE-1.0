package com.horizon.view;

import com.horizon.base.ui.MainLayout;
import com.horizon.dto.PropertyOwnerDTO;
import com.horizonrent.frontend.service.PersonService;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route(value = "owners", layout = MainLayout.class)
@PageTitle("Owners | Horizon Rent")
@PermitAll
public class OwnersView extends VerticalLayout {

    private final PersonService personService;
    private final Grid<PropertyOwnerDTO> grid = new Grid<>(PropertyOwnerDTO.class);

    public OwnersView(PersonService personService) {
        this.personService = personService;
        add(new H1("Property Owners"));
        add(grid);
        grid.setColumns("id", "firstName", "lastName", "email", "phone");
        grid.setItems(personService.getOwners());
    }
}
