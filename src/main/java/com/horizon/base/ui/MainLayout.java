package com.horizon.base.ui;

import com.horizon.view.OwnersView;
import com.horizon.view.SeekersView;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.server.VaadinService;
import com.horizon.view.PropertyListView;
import com.horizon.view.PropertyFormView;

import static com.vaadin.flow.theme.lumo.LumoUtility.*;

public final class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addToDrawer(createHeader(), new Scroller(createSideNav()));
    }

    private Div createHeader() {
        // TODO Replace with real application logo and name
        var appLogo = VaadinIcon.CUBES.create();
        appLogo.addClassNames(TextColor.PRIMARY, IconSize.LARGE);

        var appName = new Span("Horizon Rent Ui");
        appName.addClassNames(FontWeight.SEMIBOLD, FontSize.LARGE);

        var header = new Div(appLogo, appName);
        header.addClassNames(Display.FLEX, Padding.MEDIUM, Gap.MEDIUM, AlignItems.CENTER);
        return header;
    }

    private SideNav createSideNav() {
        var nav = new SideNav();
        nav.addClassNames(Margin.Horizontal.MEDIUM);

        // Add Properties link
        nav.addItem(new SideNavItem("Properties", PropertyListView.class, VaadinIcon.HOME.create()));
        nav.addItem(new SideNavItem("Create Property", PropertyFormView.class, VaadinIcon.PLUS.create()));

        nav.addItem(new SideNavItem("Owners", OwnersView.class, VaadinIcon.USER.create()));
        nav.addItem(new SideNavItem("Seekers", SeekersView.class, VaadinIcon.USER.create()));

        SideNavItem logoutItem = new SideNavItem("");
        logoutItem.setPrefixComponent(VaadinIcon.SIGN_OUT.create());
        logoutItem.setLabel("Logout");
        logoutItem.getElement().addEventListener("click", e -> {
            UI.getCurrent().getPage().executeJs("localStorage.removeItem('jwt_token');");
            VaadinService.getCurrentRequest().getWrappedSession().invalidate();
            UI.getCurrent().navigate("/login");
        });

        nav.addItem(logoutItem);

        return nav;
    }
}
