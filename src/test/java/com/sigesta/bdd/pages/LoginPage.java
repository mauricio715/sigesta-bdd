package com.sigesta.bdd.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

/** Pantalla de inicio de sesión (frontend/src/pages/LoginPage.jsx). */
public class LoginPage extends BasePage {

    private static final By CAMPO_CORREO = By.id("email");
    private static final By CAMPO_CONTRASENA = By.id("password");
    private static final By BOTON_INGRESAR = By.xpath("//form//button[@type='submit' and contains(normalize-space(),'Iniciar sesión')]");
    private static final By TITULO_FORMULARIO = By.xpath("//h2[normalize-space()='Iniciar sesión']");
    private static final By MENU_LATERAL = By.cssSelector("aside[aria-label='Módulos']");
    /** Aviso del formulario: <div role="alert"> (fuera de <main>, por eso no se usa AVISO_ERROR). */
    private static final By AVISO_FORMULARIO = By.cssSelector("form [role='alert']");
    private static final By ERROR_CORREO = By.id("email-error");
    private static final By ERROR_CONTRASENA = By.id("password-error");

    /**
     * El backend limita el login a 10 intentos por minuto por IP (throttle:10,1 en routes/api.php).
     * La suite completa hace ~16 inicios de sesión; si el sistema responde 429, se espera a que se
     * libere el límite y se reintenta una vez. No es un error del caso de prueba sino del ritmo de la suite.
     */
    private static final Duration ESPERA_LIMITE_INTENTOS = Duration.ofSeconds(62);

    public void abrir() {
        getDriver().manage().deleteAllCookies();
        getDriver().get(urlBase() + "/login");
        // Limpia una sesión previa guardada por la SPA
        ((JavascriptExecutor) getDriver()).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        getDriver().navigate().refresh();
        visible(TITULO_FORMULARIO);
    }

    public void ingresarCredenciales(String correo, String contrasena) {
        escribir(CAMPO_CORREO, correo);
        escribir(CAMPO_CONTRASENA, contrasena);
    }

    /** Envía el formulario y espera a que el sistema responda: menú lateral (éxito) o un aviso (error). */
    public void enviarFormulario() {
        clicarYEsperarRespuesta();
        if (limiteDeIntentosAlcanzado()) {
            esperarLiberacionDelLimite();
            clicarYEsperarRespuesta();
        }
    }

    /** Envía el formulario y exige que el inicio de sesión sea exitoso. */
    public void presionarIniciarSesion() {
        enviarFormulario();
        esperar().until(ExpectedConditions.visibilityOfElementLocated(MENU_LATERAL));
    }

    public void iniciarSesion(String correo, String contrasena) {
        ingresarCredenciales(correo, contrasena);
        presionarIniciarSesion();
    }

    public String avisoDeError() {
        return visible(AVISO_FORMULARIO).getText().trim();
    }

    public String errorDelCorreo() {
        return visible(ERROR_CORREO).getText().trim();
    }

    public String errorDeLaContrasena() {
        return visible(ERROR_CONTRASENA).getText().trim();
    }

    public boolean sigueEnLaPaginaDeLogin() {
        return urlActual().startsWith(urlBase() + "/login")
                && existeVisible(TITULO_FORMULARIO)
                && !existeVisible(MENU_LATERAL);
    }

    // ---------- internos ----------

    private void clicarYEsperarRespuesta() {
        clicable(BOTON_INGRESAR).click();
        esperar().until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(MENU_LATERAL),
                ExpectedConditions.visibilityOfElementLocated(AVISO_FORMULARIO)));
    }

    private boolean limiteDeIntentosAlcanzado() {
        return getDriver().findElements(AVISO_FORMULARIO).stream()
                .anyMatch(a -> a.isDisplayed() && a.getText().matches("(?is).*(too many|demasiad).*"));
    }

    private void esperarLiberacionDelLimite() {
        try {
            Thread.sleep(ESPERA_LIMITE_INTENTOS.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
