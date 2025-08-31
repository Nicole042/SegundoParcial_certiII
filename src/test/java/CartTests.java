import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CartTests extends BaseTest {

    @Test
    public void shouldNotProceedToCheckoutWhenCartIsEmpty() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Login
        WebElement user = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-name")));
        user.sendKeys("standard_user");
        WebElement pass = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("password")));
        pass.sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // Pagiona de inicio donde se muestran los productos
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inventory_container")));

        // Ir al carrito
        driver.findElement(By.className("shopping_cart_link")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cart_contents_container")));

        // El carrito debe estar en 0
        wait.until(ExpectedConditions.numberOfElementsToBe(By.className("cart_item"), 0));
        Assertions.assertEquals(0, driver.findElements(By.className("cart_item")).size());

        // Intentar checkout
        String cartUrlBefore = driver.getCurrentUrl();
        driver.findElement(By.id("checkout")).click();

        // Verificacion con el campo first-name si aparece este avanzo y el test deberia fallar
        boolean advancedToCheckout;
        try {
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.visibilityOfElementLocated(By.id("first-name")));
            advancedToCheckout = true;
        } catch (org.openqa.selenium.TimeoutException e) {
            advancedToCheckout = false;
        }
        Assertions.assertFalse(advancedToCheckout);
        Assertions.assertEquals(cartUrlBefore, driver.getCurrentUrl());
    }


    @Test
    public void numericFirstNameShouldNotAllowContinueAndShowError() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Login
        WebElement user = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-name")));
        user.sendKeys("standard_user");
        WebElement pass = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("password")));
        pass.sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // Pagina de inicio
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inventory_container")));

        // Agrega el producto al carrito
        WebElement addBackpack = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("add-to-cart-sauce-labs-backpack")));
        addBackpack.click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("remove-sauce-labs-backpack")));

        // Ir al carrito y hacer checkout
        driver.findElement(By.className("shopping_cart_link")).click();
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(By.className("cart_item"), 0));
        driver.findElement(By.id("checkout")).click();

        // Llenar los campos y el name con numeros
        WebElement firstName = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("first-name")));
        firstName.sendKeys("12345");                 // <- numérico a propósito
        driver.findElement(By.id("last-name")).sendKeys("User");
        driver.findElement(By.id("postal-code")).sendKeys("00000");
        driver.findElement(By.id("continue")).click();

        // Verificaciones que aparezca un mensaje de error
        boolean errorVisible = !driver.findElements(By.cssSelector("[data-test='error']")).isEmpty();

        Assertions.assertTrue(errorVisible);
    }
}


