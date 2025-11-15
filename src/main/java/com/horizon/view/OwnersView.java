package com.horizon.view;

import com.horizon.base.ui.MainLayout;
import com.horizon.dto.PropertyOwnerDTO;
import com.horizonrent.frontend.service.PersonService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route(value = "owners", layout = MainLayout.class)
@PageTitle("Owners | Horizon Rent")
@PermitAll
public class OwnersView extends VerticalLayout {

    private final PersonService personService;
    private final Grid<PropertyOwnerDTO> grid = new Grid<>(PropertyOwnerDTO.class);
    private final Button createButton = new Button("Create Owner");
    private final Button updateButton = new Button("Update Owner");
    private final Button deleteButton = new Button("Delete Owner");
    private final Dialog dialog = new Dialog();
    private final Binder<PropertyOwnerDTO> binder = new Binder<>(PropertyOwnerDTO.class);
    private final TextField firstNameField = new TextField("First Name");
    private final TextField lastNameField = new TextField("Last Name");
    private final TextField emailField = new TextField("Email");
    private final TextField phoneField = new TextField("Phone");

    public OwnersView(PersonService personService) {
        this.personService = personService;
        add(new H1("Property Owners"));

        configureGrid();
        configureDialog();
        configureButtons();

        HorizontalLayout buttons = new HorizontalLayout(createButton, updateButton, deleteButton);
        add(buttons, grid);

        updateList();
    }

    private void configureGrid() {
        grid.setColumns("id", "firstName", "lastName", "email", "phone");
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.asSingleSelect().addValueChangeListener(event -> {
            updateButton.setEnabled(event.getValue() != null);
            deleteButton.setEnabled(event.getValue() != null);
        });
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private void configureDialog() {
        dialog.setModal(true);
        dialog.setDraggable(true);
        dialog.setResizable(true);
        dialog.setWidth("400px");

        FormLayout formLayout = new FormLayout();
        formLayout.add(firstNameField, lastNameField, emailField, phoneField);

        // Manual binding – correct way
        binder.forField(firstNameField).bind("firstName");
        binder.forField(lastNameField).bind("lastName");
        binder.forField(emailField).bind("email");
        binder.forField(phoneField).bind("phone");

        Button saveButton = new Button("Save");
        saveButton.addClickListener(event -> {

            PropertyOwnerDTO bean = binder.getBean();

            if (bean == null) {
                bean = new PropertyOwnerDTO();
            }

            try {
                binder.writeBean(bean);  // fills bean from fields
            } catch (Exception e) {
                return; // binder validation failed
            }

            // CREATE vs UPDATE
            if (grid.asSingleSelect().getValue() == null) {
                personService.createOwner(bean);
            } else {
                bean.setId(grid.asSingleSelect().getValue().getId());
                personService.updateOwner(bean.getId().toString(), bean);
            }

            dialog.close();
            binder.setBean(null);

            updateList();
        });

        Button cancelButton = new Button("Cancel");
        cancelButton.addClickListener(event -> dialog.close());

        dialog.add(formLayout, new HorizontalLayout(saveButton, cancelButton));
    }

    private void configureButtons() {
        createButton.addClickListener(event -> {
            grid.asSingleSelect().clear();
            binder.setBean(new PropertyOwnerDTO()); // <-- important
            dialog.open();
        });

        updateButton.addClickListener(event -> {
            PropertyOwnerDTO selectedOwner = grid.asSingleSelect().getValue();
            if (selectedOwner != null) {
                binder.setBean(selectedOwner);
                dialog.open();
            }
        });

        deleteButton.addClickListener(event -> {
            PropertyOwnerDTO selectedOwner = grid.asSingleSelect().getValue();
            if (selectedOwner != null) {
                personService.deleteOwner(selectedOwner.getId().toString());
                updateList();
            }
        });
    }

    private void updateList() {
        grid.setItems(personService.getOwners());
    }
}
