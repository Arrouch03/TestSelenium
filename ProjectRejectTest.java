package tests.projets.investsoliddemo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@DisplayName("Tests E2E Selenium - Reject Project")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProjectRejectTest {

    private static WebDriver driver;
    private static WebDriverWait wait;

    private static final String FRONTEND_URL = "http://localhost:4200";
    private static final String LOGIN_URL = FRONTEND_URL + "/login";
    private static final String DASHBOARD_URL = FRONTEND_URL + "/dashboard";

    private static final String TEST_EMAIL = "achraf@gmail.com";
    private static final String TEST_PASSWORD = "123456";

    @BeforeAll
    static void setup() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        options.addArguments("--disable-features=SafeBrowsingPasswordCheck");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--start-maximized");
        options.addArguments("--incognito");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @AfterAll
    static void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void login() {
        driver.get(LOGIN_URL);

        WebElement email = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
        WebElement password = driver.findElement(By.id("password"));
        WebElement submit = driver.findElement(By.cssSelector("button[type='submit']"));

        email.clear();
        email.sendKeys(TEST_EMAIL);

        password.clear();
        password.sendKeys(TEST_PASSWORD);

        submit.click();

        wait.until(ExpectedConditions.urlContains("/dashboard"));
        Assertions.assertFalse(driver.getCurrentUrl().contains("/login"), "Login échoué");
    }

    @Test
    @DisplayName("Rejeter le premier projet avec deux popups")
    void testRejectProjectWithTwoPopups() {
        login();

        driver.get(DASHBOARD_URL);

        // Localiser la première carte de projet
        WebElement firstProject = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".projects-grid .project-card")
        ));

        // Cliquer sur le bouton "Reject"
        WebElement rejectButton = firstProject.findElement(By.cssSelector(".btn-reject"));
        rejectButton.click();

        // Premier popup : saisir la raison du rejet (optionnel)
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().sendKeys("Raison de test"); // optionnel
        driver.switchTo().alert().accept(); // Cliquer OK

        // Deuxième popup : confirmation du rejet
        wait.until(ExpectedConditions.alertIsPresent());
        driver.switchTo().alert().accept(); // Cliquer OK

        // Relocaliser le projet après le rerender pour éviter StaleElementReferenceException
        WebElement firstProjectAfter = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".projects-grid .project-card")
        ));
        WebElement rejectButtonAfter = firstProjectAfter.findElement(By.cssSelector(".btn-reject"));


    }
}
