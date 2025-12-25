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

@DisplayName("Tests E2E Selenium - Login & Create Admin")
public class SeleniumCreateAdminE2ETest {

    private static WebDriver driver;
    private static WebDriverWait wait;

    private static final String FRONTEND_URL = "http://localhost:4200";
    private static final String LOGIN_URL = FRONTEND_URL + "/login";
    private static final String CREATE_ADMIN_URL = FRONTEND_URL + "/create-admin";

    // Note: Utiliser un mot de passe plus complexe en DB éliminerait aussi le problème
    private static final String TEST_EMAIL = "achraf@gmail.com";
    private static final String TEST_PASSWORD = "123456";

    @BeforeAll
    static void setup() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();

        // 1. Désactiver le gestionnaire de mots de passe de Chrome
        Map<String, Object> prefs = new HashMap<String, Object>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);

        // 2. Désactiver les fonctionnalités de vérification de sécurité qui causent la popup
        options.addArguments("--disable-features=SafeBrowsingPasswordCheck");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--start-maximized");
        options.addArguments("--incognito"); // Aide aussi à éviter les popups de session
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

        // Attente explicite après le clic pour s'assurer que la navigation commence
        wait.until(ExpectedConditions.urlContains("/dashboard"));
        Assertions.assertFalse(driver.getCurrentUrl().contains("/login"), "Login échoué");
    }

    @Test
    @DisplayName("Connexion utilisateur - succès")
    void testLogin() {
        login();
    }

    @Test
    @DisplayName("Créer un administrateur - succès")
    void testCreateAdmin() throws InterruptedException {
        // 🔐 Login obligatoire
        login();

        driver.get(CREATE_ADMIN_URL);

        // ✅ Données de test uniques
        String username = "admin2" + System.currentTimeMillis();
        String email = username + "@gmail.com";
        String password = "SecurePassword123!"; // Utilisation d'un mot de passe plus fort ici

        // ✅ Attendre les champs
        WebElement usernameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
        WebElement emailInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email")));
        WebElement passwordInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("password")));
        WebElement submitButton = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[type='submit']")));

        // Remplir le formulaire
        usernameInput.clear();
        usernameInput.sendKeys(username);

        emailInput.clear();
        emailInput.sendKeys(email);

        passwordInput.clear();
        passwordInput.sendKeys(password);

        // Cliquer
        submitButton.click();

        // ✅ Attendre l'apparition du message de succès
        WebElement successMessage = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-success, .toast-success"))
        );

        Assertions.assertTrue(successMessage.isDisplayed(), "L'admin n'a pas été créé (message de succès absent)");
        System.out.println("✔ Admin créé avec succès : " + username);
    }


}