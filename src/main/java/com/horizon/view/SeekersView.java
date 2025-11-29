package com.horizon.view;

import com.horizon.base.ui.MainLayout;
import com.horizon.dto.PropertySeekerDTO;
import com.horizonrent.frontend.service.PropertySeekerService;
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

@Route(value = "seekers", layout = MainLayout.class)
@PageTitle("Seekers | Horizon Rent")
@PermitAll
public class SeekersView extends VerticalLayout {

    private final PropertySeekerService seekerService;
    private final Grid<PropertySeekerDTO> grid = new Grid<>(PropertySeekerDTO.class);
    private final Button createButton = new Button("Create Seeker");
    private final Button updateButton = new Button("Update Seeker");
    private final Button deleteButton = new Button("Delete Seeker");
    private final Dialog dialog = new Dialog();
    private final Binder<PropertySeekerDTO> binder = new Binder<>(PropertySeekerDTO.class);
    private final TextField firstNameField = new TextField("First Name");
    private final TextField lastNameField = new TextField("Last Name");
    private final TextField emailField = new TextField("Email");
    private final TextField phoneField = new TextField("Phone");

    public SeekersView(PropertySeekerService seekerService) {
        this.seekerService = seekerService;
        add(new H1("Property Seekers"));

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

        binder.forField(firstNameField).bind("firstName");
        binder.forField(lastNameField).bind("lastName");
        binder.forField(emailField).bind("email");
        binder.forField(phoneField).bind("phone");

        Button saveButton = new Button("Save");
        saveButton.addClickListener(event -> {

            PropertySeekerDTO bean = binder.getBean();

            if (bean == null) {
                bean = new PropertySeekerDTO();
            }

            try {
                binder.writeBean(bean);
            } catch (Exception e) {
                return;
            }

            if (grid.asSingleSelect().getValue() == null) {
                seekerService.createSeeker(bean);
            } else {
                bean.setId(grid.asSingleSelect().getValue().getId());
                seekerService.updateSeeker(bean.getId().toString(), bean);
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
            binder.setBean(new PropertySeekerDTO());
            dialog.open();
        });

        updateButton.addClickListener(event -> {
            PropertySeekerDTO selectedSeeker = grid.asSingleSelect().getValue();
            if (selectedSeeker != null) {
                binder.setBean(selectedSeeker);
                dialog.open();
            }
        });

        deleteButton.addClickListener(event -> {
            PropertySeekerDTO selectedSeeker = grid.asSingleSelect().getValue();
            if (selectedSeeker != null) {
                seekerService.deleteSeeker(selectedSeeker.getId().toString());
                updateList();
            }
        });
    }

    private void updateList() {
        grid.setItems(seekerService.getSeekers());
    }
}