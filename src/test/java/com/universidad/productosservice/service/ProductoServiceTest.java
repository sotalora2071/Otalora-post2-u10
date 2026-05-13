package com.universidad.productosservice.service;

import com.universidad.productosservice.domain.Producto;
import com.universidad.productosservice.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void procesarProducto_datosValidos_creaProducto() {
        Producto guardado = new Producto();
        guardado.setNombre("Laptop");
        guardado.setPrecio(1500.0);
        guardado.setStock(10);
        when(productoRepository.save(any(Producto.class))).thenReturn(guardado);

        Producto resultado = productoService.procesarProducto("Laptop", 1500.0, 10);

        assertNotNull(resultado);
        assertEquals("Laptop", resultado.getNombre());
        assertEquals(1500.0, resultado.getPrecio());
        assertEquals(10, resultado.getStock());
    }

    @Test
    void procesarProducto_nombreConEspacios_loRecorta() {
        Producto guardado = new Producto();
        guardado.setNombre("Mouse");
        when(productoRepository.save(any(Producto.class))).thenReturn(guardado);

        Producto resultado = productoService.procesarProducto("  Mouse  ", 50.0, 5);

        assertNotNull(resultado);
    }

    @Test
    void procesarProducto_nombreNull_lanzaExcepcion() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productoService.procesarProducto(null, 100.0, 5));
        assertEquals("El nombre no puede estar vacio", ex.getMessage());
    }

    @Test
    void procesarProducto_nombreVacio_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> productoService.procesarProducto("", 100.0, 5));
    }

    @Test
    void procesarProducto_nombreSoloEspacios_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> productoService.procesarProducto("   ", 100.0, 5));
    }

    @Test
    void procesarProducto_precioNull_lanzaExcepcion() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productoService.procesarProducto("Item", null, 5));
        assertEquals("El precio debe ser mayor a cero", ex.getMessage());
    }

    @Test
    void procesarProducto_precioCero_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> productoService.procesarProducto("Item", 0.0, 5));
    }

    @Test
    void procesarProducto_precioNegativo_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> productoService.procesarProducto("Item", -10.0, 5));
    }

    @Test
    void procesarProducto_precioExcesivo_lanzaExcepcion() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productoService.procesarProducto("Item", 1_000_000.0, 5));
        assertEquals("El precio excede el maximo permitido", ex.getMessage());
    }

    @Test
    void procesarProducto_stockNull_lanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> productoService.procesarProducto("Item", 100.0, null));
    }

    @Test
    void procesarProducto_stockNegativo_lanzaExcepcion() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> productoService.procesarProducto("Item", 100.0, -1));
        assertEquals("El stock no puede ser negativo", ex.getMessage());
    }

    @Test
    void buscar_existente_retornaProducto() {
        Producto p = new Producto();
        p.setNombre("Teclado");
        when(productoRepository.findById(1L)).thenReturn(Optional.of(p));

        Producto resultado = productoService.buscar(1L);

        assertNotNull(resultado);
        assertEquals("Teclado", resultado.getNombre());
    }

    @Test
    void buscar_inexistente_lanzaNoSuchElementException() {
        when(productoRepository.findById(999L)).thenReturn(Optional.empty());

        NoSuchElementException ex = assertThrows(NoSuchElementException.class,
                () -> productoService.buscar(999L));
        assertTrue(ex.getMessage().contains("999"));
    }

    @Test
    void listar_conProductos_retornaLista() {
        Producto p1 = new Producto();
        p1.setNombre("A");
        Producto p2 = new Producto();
        p2.setNombre("B");
        when(productoRepository.findAll()).thenReturn(Arrays.asList(p1, p2));

        List<Producto> resultado = productoService.listar();

        assertEquals(2, resultado.size());
    }

    @Test
    void listar_sinProductos_retornaListaVacia() {
        when(productoRepository.findAll()).thenReturn(List.of());

        List<Producto> resultado = productoService.listar();

        assertTrue(resultado.isEmpty());
    }
}
