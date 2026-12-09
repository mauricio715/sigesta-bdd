package com.sigesta.bdd.pages;

import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.model.environment.EnvironmentSpecificConfiguration;
import net.thucydides.model.environment.SystemEnvironmentVariables;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Utilidades comunes con esperas explícitas para la SPA de React. */
public abstract class BasePage extends PageObject {

    private static final String URL_POR_DEFECTO = "http://localhost:5173";
    protected static final Duration ESPERA = Duration.ofSeconds(30);

    protected static final String MENU = "//aside[@aria-label='Módulos']";
    protected static final By TITULO_MODULO = By.cssSelector("header p.truncate");
    protected static final By AVISO_ERROR = By.cssSelector("main [role='alert']");

    /**
     * URL base de SI-GESTA: -Dwebdriver.base.url (si se pasa a Maven) o, si no,
     * webdriver.base.url de serenity.conf. Ya no está fija en el código.
     */
    protected static String urlBase() {
        String url = System.getProperty("webdriver.base.url");
        if (url == null || url.isBlank()) {
            url = EnvironmentSpecificConfiguration.from(SystemEnvironmentVariables.currentEnvironmentVariables())
                    .getOptionalProperty("webdriver.base.url")
                    .orElse(URL_POR_DEFECTO);
        }
        return url.replaceAll("/+$", "");
    }

    /**
     * Convierte un texto en un literal XPath válido aunque contenga comillas simples
     * (p. ej. "Ingrid's"): usa concat() cuando hace falta.
     */
    protected static String literal(String texto) {
        if (!texto.contains("'")) return "'" + texto + "'";
        if (!texto.contains("\"")) return "\"" + texto + "\"";
        return "concat('" + texto.replace("'", "', \"'\", '") + "')";
    }

    protected WebDriverWait esperar() {
        return new WebDriverWait(getDriver(), ESPERA);
    }

    protected WebElement visible(By localizador) {
        return esperar().until(ExpectedConditions.visibilityOfElementLocated(localizador));
    }

    protected WebElement clicable(By localizador) {
        return esperar().until(ExpectedConditions.elementToBeClickable(localizador));
    }

    protected void escribir(By localizador, String texto) {
        WebElement campo = clicable(localizador);
        campo.clear();
        campo.sendKeys(texto);
    }

    protected void esperarQueDesaparezca(By localizador) {
        esperar().until(ExpectedConditions.invisibilityOfElementLocated(localizador));
    }

    protected boolean existeVisible(By localizador) {
        return getDriver().findElements(localizador).stream().anyMatch(WebElement::isDisplayed);
    }

    // ---------- Menú lateral y encabezado ----------

    /** Enlace del menú lateral (aside "Módulos") por su texto visible. */
    public void irAlModulo(String nombreModulo) {
        By enlace = By.xpath(MENU + "//a[normalize-space()=" + literal(nombreModulo) + "]");
        clicable(enlace).click();
        esperar().until(ExpectedConditions.textToBePresentInElementLocated(TITULO_MODULO, nombreModulo));
    }

    public String tituloDelModuloActual() {
        return visible(TITULO_MODULO).getText().trim();
    }

    public String tituloH1() {
        return visible(By.cssSelector("main h1")).getText().trim();
    }

    /** ¿El menú lateral muestra el título de grupo indicado (p. ej. "Administración")? */
    public boolean grupoDelMenuVisible(String titulo) {
        visible(By.xpath(MENU + "//nav//a"));   // el menú ya se dibujó
        return existeVisible(By.xpath(MENU + "//nav/div/p[normalize-space()=" + literal(titulo) + "]"));
    }

    /** Textos de los enlaces que cuelgan de un grupo del menú (lista vacía si el grupo no existe). */
    public List<String> modulosDelGrupo(String titulo) {
        return getDriver().findElements(By.xpath(MENU + "//nav/div[p[normalize-space()=" + literal(titulo) + "]]//a"))
                .stream().map(e -> e.getText().trim()).toList();
    }

    /** Todos los módulos visibles del menú lateral. */
    public List<String> modulosDelMenu() {
        visible(By.xpath(MENU + "//nav//a"));
        return getDriver().findElements(By.xpath(MENU + "//nav//a"))
                .stream().map(e -> e.getText().trim()).toList();
    }

    /** Rol que muestra el encabezado ("Administrador · sesión hasta las…"). */
    public String rolEnEncabezado() {
        return visible(By.xpath("//header//p[contains(@class,'text-acero')]")).getText().trim();
    }

    public String urlActual() {
        return getDriver().getCurrentUrl();
    }
}
