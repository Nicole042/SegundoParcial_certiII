import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class FooterSocialTests extends BaseTest {

    @Test
    public void clickingFirstFooterIconOpensSauceLabsX() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Login
        WebElement user = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-name")));
        user.sendKeys("standard_user");
        WebElement pass = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("password")));
        pass.sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // Cargó el catálogo
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inventory_container")));

        // Ir al footer a buscar los iconos
        WebElement social = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(".social")));
        WebElement firstIconLink = social.findElements(By.tagName("a")).get(0);

        // Guardar ventana actual por que se reabre una nueva ventana
        String parent = driver.getWindowHandle();
        int before = driver.getWindowHandles().size();

        // Click en el primer icono
        wait.until(ExpectedConditions.elementToBeClickable(firstIconLink)).click();

        // Cambiar a la nueva pestaña
        wait.until(ExpectedConditions.numberOfWindowsToBe(before + 1));
        for (String h : driver.getWindowHandles()) {
            if (!h.equals(parent)) {
                driver.switchTo().window(h);
                break;
            }
        }
        // Verificación URL de X/Twitter de Sauce Labs
        boolean onX = new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                ExpectedConditions.or(
                        ExpectedConditions.urlContains("x.com/saucelabs"),
                        ExpectedConditions.urlContains("twitter.com/saucelabs")
                )
        );
        Assertions.assertTrue(onX);
    }
}

