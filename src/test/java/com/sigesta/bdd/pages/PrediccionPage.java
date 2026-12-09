package com.sigesta.bdd.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Módulo Predicción de demanda (PrediccionPage.jsx, regresión lineal). */
public class PrediccionPage extends BasePage {

    private static final By CARGANDO = By.xpath("//*[@role='status' and contains(.,'Entrenando el modelo')]");
    private static final By SELECTOR_HORIZONTE = By.id("horizonte");
    /** Filas de la tabla de meses proyectados dentro del panel "Proyección de ventas". */
    private static final By FILAS_PROYECCION =
            By.xpath("//main//section[.//h2[normalize-space()='Proyección de ventas']]//table/tbody/tr");

    public void esperarCalculoDelModelo() {
        esperarQueDesaparezca(CARGANDO);
        // El primer panel del plan es "Desempeño del modelo..."
        visible(By.xpath("//main//*[starts-with(normalize-space(text()),'Desempeño del modelo')]"));
    }

    public boolean hayError() {
        return existeVisible(AVISO_ERROR);
    }

    public boolean seccionVisible(String inicioTitulo) {
        return visible(By.xpath("//main//*[starts-with(normalize-space(text())," + literal(inicioTitulo) + ")]")).isDisplayed();
    }

    // ---------- Horizonte (select id="horizonte") ----------

    private Select selectorHorizonte() {
        return new Select(visible(SELECTOR_HORIZONTE));
    }

    /** Valores (atributo value) de las opciones del selector, en orden. */
    public List<String> valoresDelHorizonte() {
        return selectorHorizonte().getOptions().stream().map(o -> o.getAttribute("value")).toList();
    }

    public String horizonteSeleccionado() {
        return selectorHorizonte().getFirstSelectedOption().getAttribute("value");
    }

    public void seleccionarHorizonte(int meses) {
        selectorHorizonte().selectByValue(String.valueOf(meses));
    }

    /**
     * Al cambiar el horizonte la página conserva el plan anterior mientras recalcula
     * ("Entrenando el modelo" solo aparece en la primera carga), así que el oráculo es
     * que la tabla de proyección pase a tener exactamente {@code meses} filas.
     */
    public void esperarProyeccionDe(int meses) {
        esperar().until(d -> d.findElements(FILAS_PROYECCION).size() == meses);
    }

    public int mesesProyectados() {
        List<WebElement> filas = getDriver().findElements(FILAS_PROYECCION);
        return filas.size();
    }
}
