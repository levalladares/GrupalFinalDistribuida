package com.example.books.views;

import com.example.books.model.Author;
import com.example.books.model.Book;
import com.example.books.service.BookService;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.*;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.logging.Level;
import java.util.logging.Logger;


@PageTitle("Detalle Libro | Books Store")
@Route(value = "books/:isbn", layout = MainLayout.class)
public class BookDetailView extends VerticalLayout implements BeforeEnterObserver {
    
    private static final Logger logger = Logger.getLogger(BookDetailView.class.getName());
    
    private final BookService bookService;
    private Book book;
    
    // Campos del formulario
    private TextField isbnField = new TextField("ISBN");
    private TextField titleField = new TextField("Título");
    private NumberField priceField = new NumberField("Precio");
    private NumberField suppliedField = new NumberField("Inventario Suministrado");
    private NumberField soldField = new NumberField("Vendidos");
    
    // Grid de autores
    private Grid<Author> authorsGrid;
    
    // Binder para validación y binding automático
    private Binder<Book> binder = new Binder<>(Book.class);
    
    @Autowired
    public BookDetailView(BookService bookService) {
        this.bookService = bookService;
        
        addClassNames(LumoUtility.Padding.LARGE);
        
        // Configurar campos como readonly
        isbnField.setReadOnly(true);
        soldField.setReadOnly(true);
        
        // Configurar Binder con validaciones
        configureBinder();
        
        // Crear botones
        var saveButton = new Button("Guardar", this::handleSave);
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        var backButton = new Button("Regresar", e -> 
            UI.getCurrent().navigate(BooksView.class)
        );
        backButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        
        var buttonLayout = new HorizontalLayout(saveButton, backButton);
        buttonLayout.setSpacing(true);
        
        // Sección de información del libro
        var bookSection = new VerticalLayout(
            new H3("ℹ️ Información del Libro"),
            isbnField, titleField, priceField
        );
        bookSection.setMaxWidth("500px");
        bookSection.setSpacing(true);
        
        // Sección de inventario
        var inventorySection = new VerticalLayout(
            new H3("📦 Inventario"),
            suppliedField, soldField
        );
        inventorySection.setMaxWidth("500px");
        inventorySection.setSpacing(true);
        
        // Layout del formulario
        var formLayout = new VerticalLayout(
            bookSection,
            inventorySection,
            buttonLayout
        );
        formLayout.setMaxWidth("500px");
        formLayout.setSpacing(true);
        
        // Grid de autores
        authorsGrid = createAuthorsGrid();
        
        var authorsSection = new VerticalLayout(
            new H3("✍️ Autores"),
            authorsGrid
        );
        authorsSection.setMaxWidth("500px");
        
        // Formulario + autores lado a lado
        var mainLayout = new HorizontalLayout(formLayout, authorsSection);
        mainLayout.setSpacing(true);
        mainLayout.setWidthFull();
        
        // Agregar todo a la vista
        add(new H2("📚 Detalle del Libro"), mainLayout);
        setSpacing(true);
    }
    

    private void configureBinder() {
        // Validar y bindear título
        binder.forField(titleField)
            .asRequired("El título es obligatorio")
            .withValidator(s -> s.length() >= 2, "Mínimo 2 caracteres")
            .withValidator(s -> s.length() <= 255, "Máximo 255 caracteres")
            .bind(Book::getTitle, Book::setTitle);
        
        // Validar y bindear precio
        binder.forField(priceField)
            .asRequired("El precio es obligatorio")
            .withConverter(
                v -> v != null ? new BigDecimal(v) : BigDecimal.ZERO,
                v -> v != null ? v.doubleValue() : 0.0
            )
            .withValidator(v -> v.compareTo(BigDecimal.ZERO) >= 0, "El precio debe ser positivo")
            .bind(Book::getPrice, Book::setPrice);
        
        // Validar y bindear inventario suministrado
        binder.forField(suppliedField)
            .asRequired("El inventario es obligatorio")
            .withConverter(
                v -> v != null ? v.intValue() : 0,
                v -> v != null ? v.doubleValue() : 0.0
            )
            .withValidator(v -> v >= 0, "Debe ser un número positivo")
            .bind(Book::getInventorySupplied, Book::setInventorySupplied);
    }
    

    private Grid<Author> createAuthorsGrid() {
        Grid<Author> grid = new Grid<>(Author.class, false);
        grid.setMaxWidth("500px");
        grid.setHeight("300px");
        grid.setWidth("100%");
        
        grid.addColumn(Author::getId)
            .setHeader("ID")
            .setFlexGrow(1);
        grid.addColumn(Author::getName)
            .setHeader("Nombre")
            .setFlexGrow(2);
        
        return grid;
    }
    
    /**
     * Se ejecuta antes de entrar a la ruta
     * Carga los datos del libro desde la URL
     */
    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String isbn = event.getRouteParameters().get("isbn").orElse(null);
        
        if (isbn != null && !isbn.isEmpty()) {
            book = bookService.getBookByIsbn(isbn);
            
            if (book != null) {
                loadBookData();
            } else {
                Notification notification = Notification.show(
                    "❌ No se encontró el libro con ISBN: " + isbn
                );
                notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
                event.forwardTo(BooksView.class);
            }
        } else {
            event.forwardTo(BooksView.class);
        }
    }
    

      //Cargar datos del libro en los campos

    private void loadBookData() {
        isbnField.setValue(book.getIsbn());
        titleField.setValue(book.getTitle());
        priceField.setValue(book.getPrice().doubleValue());
        suppliedField.setValue((double) book.getInventorySupplied());
        soldField.setValue((double) book.getInventorySold());
        
        // Cargar autores en la tabla
        if (book.getAuthors() != null && !book.getAuthors().isEmpty()) {
            authorsGrid.setItems(book.getAuthors());
        }
        
        logger.log(Level.INFO, "Datos cargados para ISBN: {0}", book.getIsbn());
    }
    

     // Manejar el guardado del libro

    private void handleSave(ClickEvent<Button> event) {
        try {
            // Validar y escribir datos en el objeto Book
            binder.writeBean(book);
            
            // Actualizar en el servidor
            bookService.updateBook(book.getIsbn(), book);
            
            // Mostrar mensaje de éxito
            Notification notification = Notification.show(
                "✅ Libro actualizado correctamente"
            );
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            
            logger.log(Level.INFO, "Libro guardado: {0}", book.getIsbn());
            
        } catch (ValidationException e) {
            logger.log(Level.WARNING, "Error de validación", e);
            Notification notification = Notification.show(
                "⚠️ Por favor verifica los datos ingresados"
            );
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error al guardar", e);
            Notification notification = Notification.show(
                "❌ Error al guardar: " + e.getMessage()
            );
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        }
    }
}
