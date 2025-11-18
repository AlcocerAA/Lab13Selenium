package com.selenium.practica.steps;

import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.Before;
import io.cucumber.java.After;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SeleccionarCineSteps {

    private WebDriver driver;
    private WebDriverWait wait;

    @Before
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.notifications", 2);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--remote-allow-origins=*");
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);
        options.addArguments("start-maximized");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(25));
    }

    @After
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    @Dado("que abro la página de Cineplanet")
    public void abrirCineplanet() {
        driver.get("https://www.cineplanet.com.pe");

        try {
            WebElement aceptar = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//button[.//span[contains(text(),'Aceptar Cookies')]]")
                    )
            );
            aceptar.click();
        } catch (Exception ignored) {}

        try {
            WebElement cerrar = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//span[contains(@class,'cineplanet-icon_close') and contains(@class,'alert--title-icon-close')]")
                    )
            );
            cerrar.click();
        } catch (Exception ignored) {}
    }

    @Cuando("selecciono la película {string}")
    public void seleccionarPelicula(String pelicula) throws InterruptedException {
        WebElement lupa = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("span.cineplanet-icon_search")
                )
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", lupa);

        WebElement buscador = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("input.autocomplete--input")
                )
        );
        buscador.sendKeys(pelicula);
        Thread.sleep(1500);

        WebElement resultado = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(".autocomplete--item")
                )
        );
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", resultado);
        Thread.sleep(2000);
    }

    @Cuando("filtro por la ciudad {string} y el cine {string}")
    public void filtroCiudadCine(String ciudad, String cine) throws InterruptedException {
        List<WebElement> selects = wait.until(d -> {
            List<WebElement> s = d.findElements(By.tagName("select"));
            return s.size() >= 2 ? s : null;
        });

        Select sCiudad = new Select(selects.get(0));
        Select sCine = new Select(selects.get(1));

        sCiudad.selectByVisibleText(ciudad);
        Thread.sleep(800);

        sCine.selectByVisibleText(cine);
        Thread.sleep(1500);
    }

    @Cuando("elijo una función disponible \\(preferencia {string})")
    public void seleccionarFuncion(String hora) throws InterruptedException {

        WebElement abrir = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//div[contains(@class,'cinema-showcases--summary')]")
                )
        );
        abrir.click();
        Thread.sleep(1000);

        WebElement funcion = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[contains(normalize-space(text()),'21:40')]")
                )
        );

        funcion.click();
        wait.until(ExpectedConditions.urlContains("/asientos"));
    }

    @Entonces("selecciono un asiento disponible")
    public void seleccionarAsiento() throws InterruptedException {

        WebElement asiento = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("div.seat-map--seat.seat-map--seat_available")
                )
        );

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", asiento);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", asiento);

        Thread.sleep(5000);
        driver.quit();
    }
}
