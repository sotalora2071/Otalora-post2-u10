package com.universidad.productosservice.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductoTest {

    @Test
    void getEstado_stockNull_retornaDesconocido() {
        Producto p = new Producto();
        p.setStock(null);
        assertEquals("DESCONOCIDO", p.getEstado());
    }

    @Test
    void getEstado_stockCero_retornaAgotado() {
        Producto p = new Producto();
        p.setStock(0);
        assertEquals("AGOTADO", p.getEstado());
    }

    @Test
    void getEstado_stockBajo_retornaBajo() {
        Producto p = new Producto();
        p.setStock(3);
        assertEquals("BAJO", p.getEstado());
    }

    @Test
    void getEstado_stockNormal_retornaNormal() {
        Producto p = new Producto();
        p.setStock(15);
        assertEquals("NORMAL", p.getEstado());
    }

    @Test
    void getEstado_stockAlto_retornaAlto() {
        Producto p = new Producto();
        p.setStock(40);
        assertEquals("ALTO", p.getEstado());
    }

    @Test
    void getEstado_stockMuyAlto_retornaMuyAlto() {
        Producto p = new Producto();
        p.setStock(80);
        assertEquals("MUY_ALTO", p.getEstado());
    }

    @Test
    void getEstado_stockExcedente_retornaExcedente() {
        Producto p = new Producto();
        p.setStock(200);
        assertEquals("EXCEDENTE", p.getEstado());
    }
}
