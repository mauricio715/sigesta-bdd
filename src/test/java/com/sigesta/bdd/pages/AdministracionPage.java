package com.sigesta.bdd.pages;

import org.openqa.selenium.By;

/**
 * Rutas /admin/* (App.jsx: SeccionAdmin envuelta en ProtectedRoute roles={['admin']}).
 * Si el rol no es admin, ProtectedRoute muestra "Acceso restringido".
 */
public class AdministracionPage extends BasePage {

    private static final By TITULO_RESTRINGIDO = By.xpath("//h1[normalize-space()='Acceso restringido']");
    private static final By MENSAJE_RESTRINGIDO = By.xpath("//h1[normalize-space()='Acceso restringido']/following-sibling::p");
    private static final By TABLA_O_FORMULARIO = By.cssSelector("main table, main form");

    /** Escribe la ruta directamente en la barra de direcciones (la sesión sigue en localStorage). */
    public void abrirRutaDirecta(String ruta) {
        getDriver().get(urlBase() + ruta);
        visible(By.cssSelector("aside[aria-label='Módulos']"));
    }

    public String tituloAccesoRestringido() {
        return visible(TITULO_RESTRINGIDO).getText().trim();
    }

    public String mensajeAccesoRestringido() {
        return visible(MENSAJE_RESTRINGIDO).getText().replaceAll("\\s+", " ").trim();
    }

    public boolean muestraContenidoDeAdministracion() {
        return existeVisible(TABLA_O_FORMULARIO);
    }
}
