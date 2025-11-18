package com.selenium.practica;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SeleccionarCine {

    public static void main(String[] args) {

        // Configura automáticamente el driver (sin rutas manuales)
        WebDriverManager.chromedriver().setup();

        // ===== 1RA PARTE: configuración del navegador =====
        ChromeOptions options = new ChromeOptions();

        // Bloquear notificaciones
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.notifications", 2); // 1 = allow, 2 = block
        options.setExperimentalOption("prefs", prefs);

        options.addArguments("--remote-allow-origins=*");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);
        options.addArguments("start-maximized");
        // ===== FIN 1RA PARTE =====

        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));

        try {
            // 1) Ir a Cineplanet
            driver.get("https://www.cineplanet.com.pe");

            // 2) ACEPTAR COOKIES (si aparece)
            try {
                WebElement aceptarCookies = wait.until(
                        ExpectedConditions.elementToBeClickable(
                                By.xpath("//button[.//span[contains(text(),'Aceptar Cookies')]]")
                        )
                );
                aceptarCookies.click();
            } catch (TimeoutException e) {
                System.out.println("No apareció el botón de 'Aceptar Cookies'.");
            }

            // 3) CERRAR COMUNICADO (si aparece)
            try {
                WebElement cerrarComunicado = wait.until(
                        ExpectedConditions.elementToBeClickable(
                                By.xpath("//span[contains(@class,'cineplanet-icon_close') and contains(@class,'alert--title-icon-close')]")
                        )
                );
                cerrarComunicado.click();
            } catch (TimeoutException e) {
                System.out.println("No apareció el comunicado emergente.");
            }

            // 4) ABRIR BUSCADOR (LUPA)
            WebElement lupa = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("span.cineplanet-icon_search")
                    )
            );
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", lupa);

            // 5) ESCRIBIR NOMBRE DE LA PELÍCULA
            WebElement buscador = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            By.cssSelector("input.autocomplete--input")
                    )
            );
            buscador.sendKeys("Harry Potter y el cáliz de fuego [2005]");
            Thread.sleep(1500); // pequeña pausa para que cargue el autocomplete

            // 6) SELECCIONAR PRIMER RESULTADO
            WebElement primerResultado = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(".autocomplete--item")
                    )
            );
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", primerResultado);

            // 7) ESPERAR A QUE APAREZCAN LOS FILTROS
            Thread.sleep(2000);

            // 8) BUSCAR LOS SELECT DE FILTRO (Ciudad y Cine)
            //    En vez de usar IDs dinámicos, buscamos los <select> de la zona de filtros.
            List<WebElement> selects = wait.until(driver1 -> {
                List<WebElement> allSelects = driver1.findElements(By.tagName("select"));
                // esperamos a tener al menos 2 selects (ciudad y cine)
                return allSelects.size() >= 2 ? allSelects : null;
            });

            // Vamos a asumir:
            // selects.get(0) -> Ciudad
            // selects.get(1) -> Cine
            WebElement selectCiudadElement = selects.get(0);
            WebElement selectCineElement = selects.get(1);

            // === CIUDAD: Arequipa ===
            Select selectCiudad = new Select(selectCiudadElement);
            selectCiudad.selectByVisibleText("Arequipa");
            Thread.sleep(800);

            // === CINE: CP Arequipa Mall Plaza ===
            Select selectCine = new Select(selectCineElement);
            selectCine.selectByVisibleText("CP Arequipa Mall Plaza");
            Thread.sleep(1500);

            // 9) ABRIR LISTA DEL CINE (resumen de funciones del cine elegido)
            WebElement abrirCine = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//div[contains(@class,'cinema-showcases--summary')]")
                    )
            );
            abrirCine.click();
            Thread.sleep(1000);

            // 10) SELECCIONAR LA HORA
            // Primero intentamos específicamente 18:00
            WebElement botonFuncion;
            try {
                botonFuncion = wait.until(
                        ExpectedConditions.elementToBeClickable(
                                By.xpath("//button[contains(normalize-space(text()),'18:00')]")
                        )
                );
                System.out.println("Se encontró función a las 18:00.");
            } catch (TimeoutException e) {
                // Si no hay 18:00, tomamos la PRIMERA función disponible.
                System.out.println("No se encontró 18:00, seleccionando la primera función disponible.");
                botonFuncion = wait.until(
                        ExpectedConditions.elementToBeClickable(
                                By.xpath("(//div[contains(@class,'cinema-showcases')]//button)[1]")
                        )
                );
            }

            botonFuncion.click();
            System.out.println("Función seleccionada correctamente.");

            // 11) ESPERAR A QUE CARGUE LA PÁGINA DE ASIENTOS
            wait.until(ExpectedConditions.urlContains("/asientos"));

            // 12) SELECCIONAR UN ASIENTO DISPONIBLE
            WebElement asientoDisponible = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector("div.seat-map--seat.seat-map--seat_available")
                    )
            );

            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", asientoDisponible);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", asientoDisponible);

            System.out.println("Asiento seleccionado correctamente.");

            // 13) Dejar la página abierta unos segundos para ver el resultado
            Thread.sleep(8000);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Si no quieres que se cierre solo mientras pruebas, comenta esta línea:
            driver.quit();
        }
    }
}
