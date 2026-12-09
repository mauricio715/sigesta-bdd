package com.sigesta.bdd.stepdefinitions;

import com.sigesta.bdd.pages.AdministracionPage;
import com.sigesta.bdd.pages.LoginPage;
import com.sigesta.bdd.pages.PanelControlPage;
import com.sigesta.bdd.pages.PrediccionPage;
import com.sigesta.bdd.pages.TrazabilidadPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.openqa.selenium.WebElement;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Definiciones de pasos en español para sigesta_bdd.feature y caja_negra.feature. */
public class SigestaStepDefinitions {

    // Serenity instancia y comparte el WebDriver de cada PageObject
    LoginPage login;
    PanelControlPage panel;
    TrazabilidadPage trazabilidad;
    PrediccionPage prediccion;
    AdministracionPage administracion;

    // ---------- Antecedentes / Login ----------

    @Dado("que el administrador abre la página de inicio de sesión de SI-GESTA")
    @Dado("que el usuario abre la página de inicio de sesión de SI-GESTA")
    public void abrirLogin() {
        login.abrir();
    }

    @Cuando("ingresa el correo {string} y la contraseña {string}")
    public void ingresarCredenciales(String correo, String contrasena) {
        login.ingresarCredenciales(correo, contrasena);
    }

    @Cuando("deja vacíos el correo y la contraseña")
    public void dejarCamposVacios() {
        login.ingresarCredenciales("", "");
    }

    @Y("presiona el botón Iniciar sesión")
    public void presionarIniciarSesion() {
        login.presionarIniciarSesion();
    }

    /** Envía sin exigir éxito: el resultado lo verifican los pasos "Entonces". */
    @Y("envía el formulario de inicio de sesión")
    public void enviarFormulario() {
        login.enviarFormulario();
    }

    @Dado("que inició sesión con el correo {string} y la contraseña {string}")
    public void iniciarSesion(String correo, String contrasena) {
        login.iniciarSesion(correo, contrasena);
    }

    @Entonces("ingresa al módulo {string}")
    public void ingresaAlModulo(String modulo) {
        assertThat(panel.estaEnLaRaiz()).isTrue();
        assertThat(panel.tituloDelModuloActual()).isEqualTo(modulo);
        assertThat(panel.enlaceActivoDelMenu()).isEqualTo(modulo);
    }

    @Y("ve el saludo de bienvenida y los indicadores de la planta")
    public void veSaludoEIndicadores() {
        assertThat(panel.saludo()).startsWith("Buen turno");
        assertThat(panel.indicadoresVisibles()).isTrue();
    }

    @Entonces("ve el aviso de error {string}")
    public void veAvisoDeError(String mensaje) {
        assertThat(login.avisoDeError()).isEqualTo(mensaje);
    }

    @Y("ve bajo el correo el mensaje {string}")
    public void veErrorDelCorreo(String mensaje) {
        assertThat(login.errorDelCorreo()).isEqualTo(mensaje);
    }

    @Y("ve bajo la contraseña el mensaje {string}")
    public void veErrorDeLaContrasena(String mensaje) {
        assertThat(login.errorDeLaContrasena()).isEqualTo(mensaje);
    }

    @Y("permanece en la página de inicio de sesión")
    public void permaneceEnLogin() {
        assertThat(login.sigueEnLaPaginaDeLogin())
                .as("Debe seguir en /login, sin menú lateral (no inició sesión)").isTrue();
    }

    // ---------- Navegación ----------

    @Cuando("navega al módulo {string} desde el menú lateral")
    public void navegarAlModulo(String modulo) {
        panel.irAlModulo(modulo);
        assertThat(panel.tituloDelModuloActual()).isEqualTo(modulo);
    }

    @Y("no se muestra ningún aviso de error")
    public void sinAvisoDeError() {
        assertThat(trazabilidad.hayError()).as("No debe mostrarse un aviso role=\"alert\"").isFalse();
    }

    // ---------- Trazabilidad ----------

    @Y("busca el lote {string}")
    public void buscarLote(String codigo) {
        trazabilidad.buscarLote(codigo);
        trazabilidad.esperarResultadoDeBusqueda();
    }

    @Entonces("ve la trazabilidad {string} del lote {string}")
    public void veTrazabilidad(String direccion, String codigo) {
        assertThat(trazabilidad.direccionDeTrazabilidad(direccion)).isEqualTo(direccion);
        assertThat(trazabilidad.loteSeleccionadoVisible(codigo)).isTrue();
    }

    @Y("el proveedor de origen del lote es {string}")
    public void proveedorDeOrigen(String proveedor) {
        assertThat(trazabilidad.proveedorDelLote(proveedor)).contains(proveedor);
    }

    @Y("ve la sección {string}")
    public void veSeccionTrazabilidad(String titulo) {
        assertThat(trazabilidad.seccionVisible(titulo)).isTrue();
        assertThat(trazabilidad.hayError()).as("No debe mostrarse un aviso de error").isFalse();
    }

    @Entonces("ve el mensaje informativo {string}")
    public void veMensajeInformativo(String texto) {
        WebElement mensaje = trazabilidad.mensajeDeBusqueda(texto);
        assertThat(mensaje.getText().trim()).isEqualTo(texto);
        // Es un aviso informativo (<p> gris), no un role="alert"
        assertThat(mensaje.getAttribute("role")).as("El mensaje no debe ser role=\"alert\"").isNull();
    }

    @Y("no se muestra la trazabilidad {string}")
    public void noSeMuestraTrazabilidad(String direccion) {
        assertThat(trazabilidad.direccionVisible(direccion))
                .as("No debe mostrarse la trazabilidad \"%s\"", direccion).isFalse();
    }

    @Entonces("ve una lista con al menos {int} lotes para elegir")
    public void veListaDeLotes(int minimo) {
        assertThat(trazabilidad.lotesParaElegir()).hasSizeGreaterThanOrEqualTo(minimo);
    }

    @Y("la lista incluye el lote {string}")
    public void listaIncluyeLote(String codigo) {
        assertThat(trazabilidad.lotesParaElegir()).anyMatch(texto -> texto.contains(codigo));
    }

    // ---------- Predicción de demanda ----------

    @Entonces("ve el título de la página {string}")
    public void veTitulo(String titulo) {
        assertThat(prediccion.tituloH1()).isEqualTo(titulo);
    }

    @Y("el modelo termina de calcular sin mostrar errores")
    public void modeloSinErrores() {
        prediccion.esperarCalculoDelModelo();
        assertThat(prediccion.hayError()).as("El módulo de ML no debe mostrar errores").isFalse();
    }

    @Y("ve las secciones {string} y {string}")
    public void veSecciones(String primera, String segunda) {
        assertThat(prediccion.seccionVisible(primera)).isTrue();
        assertThat(prediccion.seccionVisible(segunda)).isTrue();
    }

    @Entonces("el selector de horizonte ofrece exactamente los meses {string}")
    public void opcionesDelHorizonte(String meses) {
        assertThat(prediccion.valoresDelHorizonte()).containsExactlyElementsOf(lista(meses));
    }

    @Y("el horizonte seleccionado por defecto es de {int} meses")
    public void horizontePorDefecto(int meses) {
        assertThat(prediccion.horizonteSeleccionado()).isEqualTo(String.valueOf(meses));
    }

    @Cuando("selecciona un horizonte de {int} meses")
    public void seleccionarHorizonte(int meses) {
        prediccion.seleccionarHorizonte(meses);
    }

    @Entonces("la proyección de ventas muestra {int} meses")
    public void proyeccionMuestraMeses(int meses) {
        prediccion.esperarProyeccionDe(meses);
        assertThat(prediccion.mesesProyectados()).isEqualTo(meses);
        assertThat(prediccion.horizonteSeleccionado()).isEqualTo(String.valueOf(meses));
    }

    // ---------- Roles y administración ----------

    @Entonces("el encabezado muestra el rol {string}")
    public void encabezadoMuestraRol(String rol) {
        assertThat(panel.rolEnEncabezado()).startsWith(rol);
    }

    @Y("la sección {string} del menú lateral está {word}")
    public void seccionDelMenu(String titulo, String estado) {
        boolean esperadoVisible = switch (estado) {
            case "visible" -> true;
            case "oculta", "oculto" -> false;
            default -> throw new IllegalArgumentException("Estado no reconocido: " + estado);
        };
        assertThat(panel.grupoDelMenuVisible(titulo)).as("Grupo \"%s\" visible", titulo).isEqualTo(esperadoVisible);
    }

    @Y("los módulos de {string} son {string}")
    public void modulosDelGrupo(String titulo, String modulos) {
        List<String> esperados = "ninguno".equalsIgnoreCase(modulos.trim()) ? List.of() : lista(modulos);
        assertThat(panel.modulosDelGrupo(titulo)).containsExactlyElementsOf(esperados);
        if (esperados.isEmpty()) {
            // Ningún módulo de administración debe aparecer en ninguna parte del menú
            assertThat(panel.modulosDelMenu())
                    .doesNotContainAnyElementsOf(lista("Insumos, Productos, Recetas, Proveedores, Clientes, Usuarios"));
        }
    }

    @Cuando("abre directamente la dirección {string}")
    public void abrirDireccion(String ruta) {
        administracion.abrirRutaDirecta(ruta);
    }

    @Entonces("ve la página {string}")
    public void vePagina(String titulo) {
        assertThat(administracion.tituloAccesoRestringido()).isEqualTo(titulo);
    }

    @Y("el mensaje indica {string}")
    public void mensajeIndica(String mensaje) {
        assertThat(administracion.mensajeAccesoRestringido()).isEqualTo(mensaje);
    }

    @Y("no se muestra el contenido de administración")
    public void sinContenidoDeAdministracion() {
        assertThat(administracion.muestraContenidoDeAdministracion())
                .as("La pantalla de administración no debe dibujarse para el operador").isFalse();
    }

    private static List<String> lista(String valores) {
        return Arrays.stream(valores.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
