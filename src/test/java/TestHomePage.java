import com.google.common.collect.Ordering;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class TestHomePage extends BaseTest {
    @Test
    public void clickingProductImageNavigatesToItsDetailPage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement user = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("user-name")));
        user.sendKeys("standard_user");
        WebElement pass = wait.until(ExpectedConditions.presenceOfElementLocated(By.name("password")));
        pass.sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // Pagina inicial
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inventory_container")));

        // Hacer click en la imagen del primer producto
        WebElement firstItem = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".inventory_item")));
        String expectedName = firstItem.findElement(By.className("inventory_item_name")).getText();

        WebElement imageLink = firstItem.findElement(By.cssSelector(".inventory_item_img a"));
        imageLink.click();

        // Verificar que estamos en la pagina del producto al que hacemos click
        WebElement detailName = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.className("inventory_details_name")));
        Assertions.assertEquals(expectedName, detailName.getText());

        // Verificar quela url cambio
        boolean onDetail = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.urlContains("inventory-item.html"));
        Assertions.assertTrue(onDetail);
    }
    @Test
    public void orderingFilterFromLowPriceToHigh() throws InterruptedException {
        // Login
        WebElement userNameTextBox = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(By.id("user-name")));
        userNameTextBox.sendKeys("standard_user");

        WebElement passwordTextBox = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(By.name("password")));
        passwordTextBox.sendKeys("secret_sauce");

        WebElement loginButton = driver.findElement(By.id("login-button"));
        loginButton.click();

        // Pagina de inicio
        WebElement sortComboBox = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(By.className("product_sort_container")));

        //Seleccionar el ordenamiento
        Select selectObject = new Select(sortComboBox);
        selectObject.selectByVisibleText("Price (low to high)");
        Thread.sleep(5000);

        // Obtener los precios de la pantalla
        List<WebElement> productPrices = driver.findElements(By.className("inventory_item_price"));

        // Cambiar textos a numeros
        List<Double> actualProductPriceOrder = new ArrayList<>();
        for (WebElement element : productPrices) {
            actualProductPriceOrder.add(Double.parseDouble(element.getText().replace("$", "")));
            System.out.println(Double.parseDouble(element.getText().replace("$", "")));
        }

        // Verificar el orden low a hight
        boolean isSorted = Ordering.natural().isOrdered(actualProductPriceOrder);
        Assertions.assertTrue(isSorted);
    }


}
