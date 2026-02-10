package com.example.books.views;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Layout principal de la aplicación
 * Proporciona navegación y estructura de la UI
 */
@PageTitle("Books Store")
public class MainLayout extends AppLayout {
    
    public MainLayout() {
        createHeader();
        createDrawer();
    }
    

     // Crear la barra superior (header)

    private void createHeader() {
        var toggle = new DrawerToggle();
        toggle.setAriaLabel("Abrir menú");
        
        var title = new H1("📚 Books Store");
        title.addClassNames(
            LumoUtility.FontSize.LARGE,
            LumoUtility.Margin.NONE
        );
        
        var header = new HorizontalLayout(toggle, title);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(title);
        header.setWidthFull();
        header.addClassNames(LumoUtility.Padding.MEDIUM);
        
        addToNavbar(header);
    }
    

     // Crear el drawer de navegación (menú lateral)

    private void createDrawer() {
        var nav = new SideNav();
        nav.setLabel("Navegación");
        
        // Opción Inicio
        var homeItem = new SideNavItem(
            "Inicio",
            HomeView.class,
            new Icon(VaadinIcon.HOME)
        );
        
        // Opción Libros
        var booksItem = new SideNavItem(
            "Libros",
            BooksView.class,
            new Icon(VaadinIcon.BOOK)
        );
        
        nav.addItem(homeItem, booksItem);
        addToDrawer(nav);
    }
}
