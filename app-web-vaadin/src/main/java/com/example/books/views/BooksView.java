package com.example.books.views;

import com.example.books.model.Book;
import com.example.books.service.BookService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


 // Vista con lista de libros disponibles

@PageTitle("Libros | Books Store")
@Route(value = "books", layout = MainLayout.class)
public class BooksView extends VerticalLayout {
    
    private static final Logger logger = Logger.getLogger(BooksView.class.getName());
    
    private final BookService bookService;
    private Grid<Book> grid;
    private Button loadButton;
    private ProgressBar progressBar;
    
    @Autowired
    public BooksView(BookService bookService) {
        this.bookService = bookService;
        
        addClassNames(LumoUtility.Padding.LARGE);
        
        var title = new H2("📖 Libros disponibles");
        
        // Botón para cargar datos
        loadButton = new Button("Cargar datos");
        loadButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        loadButton.addClickListener(e -> loadBooks());
        
        // Barra de progreso (inicialmente invisible)
        progressBar = new ProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        
        // Layout de botones
        var buttonLayout = new HorizontalLayout(loadButton, progressBar);
        buttonLayout.setAlignItems(Alignment.CENTER);
        buttonLayout.setSpacing(true);
        
        // Grid de libros
        grid = createBooksGrid();
        
        add(title, buttonLayout, grid);
        setSpacing(true);
        setPadding(true);
        
        // Cargar datos al iniciar
        loadBooks();
    }
    

     // Crear y configurar la tabla de libros

    private Grid<Book> createBooksGrid() {
        Grid<Book> grid = new Grid<>(Book.class, false);
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.setHeight("500px");
        grid.setWidth("100%");
        
        // Columna ISBN (clickable)
        grid.addColumn(Book::getIsbn)
            .setHeader("ISBN")
            .setFlexGrow(1)
            .setSortable(true);
            
        // Columna Título
        grid.addColumn(Book::getTitle)
            .setHeader("Título")
            .setFlexGrow(2)
            .setSortable(true);
            
        // Columna Precio
        grid.addColumn(Book::getPrice)
            .setHeader("Precio")
            .setFlexGrow(1)
            .setSortable(true);
            
        // Columna Autores
        grid.addColumn(book -> book.getAuthors().size())
            .setHeader("# Autores")
            .setFlexGrow(1);
        
        // Listener para click en fila
        grid.addSelectionListener(selection ->
            selection.getFirstSelectedItem().ifPresent(book -> {
                logger.log(Level.INFO, "Navegando a detalle del libro: {0}", book.getIsbn());
                UI.getCurrent().navigate("book/" + book.getIsbn());
            })
        );

        return grid;
    }
    

     // Cargar libros desde el servicio

    private void loadBooks() {
        loadButton.setEnabled(false);
        progressBar.setVisible(true);
        
        // Ejecutar en thread separado para no bloquear UI
        getUI().ifPresent(ui -> {
            new Thread(() -> {
                try {
                    List<Book> books = bookService.getAllBooks();
                    
                    // Actualizar UI en el thread correcto
                    ui.access(() -> {
                        if (books.isEmpty()) {
                            Notification notification = Notification.show(
                                "No hay libros disponibles"
                            );
                            notification.addThemeVariants(NotificationVariant.LUMO_WARNING);
                        }
                        grid.setItems(books);
                        logger.log(Level.INFO, "Se cargaron {0} libros", books.size());
                    });
                } catch (Exception e) {
                    ui.access(() -> {
                        Notification notification = Notification.show(
                            "Error al cargar: " + e.getMessage()
                        );
                        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                        logger.log(Level.SEVERE, "Error cargando libros", e);
                    });
                } finally {
                    ui.access(() -> {
                        loadButton.setEnabled(true);
                        progressBar.setVisible(false);
                    });
                }
            }).start();
        });
    }
}
