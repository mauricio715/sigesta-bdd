package com.sigesta.bdd.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** Módulo Trazabilidad (TrazabilidadPage.jsx + BuscadorLote.jsx). */
public class TrazabilidadPage extends BasePage {

    private static final By CAMPO_LOTE = By.id("lote-trazabilidad");
    private static final By BOTON_BUSCAR = By.xpath("//input[@id='lote-trazabilidad']/following-sibling::button[contains(normalize-space(),'Buscar')]");
    private static final By CARGANDO = By.xpath("//*[@role='status' and contains(.,'Reconstruyendo la cadena del lote')]");
    /** Lista que BuscadorLote muestra cuando hay más de un resultado. */
    private static final By LISTA_LOTES = By.cssSelector("ul[aria-label='Lotes encontrados']");
    private static final By OPCIONES_LOTES = By.cssSelector("ul[aria-label='Lotes encontrados'] li button");
    /** Mensaje gris de BuscadorLote: un <p class="text-acero">, no un role="alert". */
    private static final String SIN_RESULTADOS = "No se encontraron lotes con ese código.";

    public void buscarLote(String codigo) {
        escribir(CAMPO_LOTE, codigo);
        clicable(BOTON_BUSCAR).click();
    }

    /** Espera a que la búsqueda termine (el botón "Buscar" deja de mostrar el estado de carga). */
    public void esperarResultadoDeBusqueda() {
        esperar().until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//main//p[normalize-space()=" + literal(SIN_RESULTADOS) + "]")),
                ExpectedConditions.visibilityOfElementLocated(LISTA_LOTES),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//main//p[normalize-space()='Hacia adelante' or normalize-space()='Hacia atrás']"))));
    }

    public String direccionDeTrazabilidad(String direccionEsperada) {
        return visible(By.xpath("//main//p[normalize-space()=" + literal(direccionEsperada) + "]")).getText().trim();
    }

    public boolean direccionVisible(String direccion) {
        return existeVisible(By.xpath("//main//p[normalize-space()=" + literal(direccion) + "]"));
    }

    public boolean loteSeleccionadoVisible(String codigo) {
        return visible(By.xpath("//main//span[contains(@class,'cifra') and normalize-space()=" + literal(codigo) + "]")).isDisplayed();
    }

    public String proveedorDelLote(String proveedor) {
        return visible(By.xpath("//main//span[contains(normalize-space()," + literal(proveedor) + ")]")).getText().trim();
    }

    public boolean seccionVisible(String titulo) {
        esperarQueDesaparezca(CARGANDO);
        return visible(By.xpath("//main//*[normalize-space(text())=" + literal(titulo) + "]")).isDisplayed();
    }

    public boolean hayError() {
        return existeVisible(AVISO_ERROR);
    }

    /** Devuelve el elemento del mensaje (para verificar texto y que no sea un role="alert"). */
    public WebElement mensajeDeBusqueda(String texto) {
        return visible(By.xpath("//main//p[normalize-space()=" + literal(texto) + "]"));
    }

    public List<String> lotesParaElegir() {
        visible(LISTA_LOTES);
        return getDriver().findElements(OPCIONES_LOTES).stream()
                .map(e -> e.getText().replaceAll("\\s+", " ").trim()).toList();
    }
}
