package com.example.books.views;

import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;


 // Vista de inicio de la aplicación

@PageTitle("Inicio | Books Store")
@Route(value = "", layout = MainLayout.class)
public class HomeView extends VerticalLayout {
    
    public HomeView() {
        addClassNames(
            LumoUtility.Padding.LARGE,
            LumoUtility.Display.FLEX,
            LumoUtility.FlexDirection.COLUMN
        );
        
        var title = new H1("Bienvenido a Books Store");
        var subtitle = new H3("Gestor de Libros");
        
        var description = new Paragraph(
            "App web en Vaadin"
        );
        

        
        var footer = new Paragraph(
            new Span("Selecciona \"Libros\" para comenzar")
        );
        footer.addClassNames(LumoUtility.TextColor.SECONDARY);
        
        add(title, subtitle, description, footer);
        setSpacing(true);
        setPadding(true);
        setMaxWidth("800px");
    }
}
