package tests.projets.investsoliddemo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

/**
 * Classe de test E2E Selenium pour tester le scénario de connexion
 *
 * Scénario testé :
 * 1. Ouvrir la page de Login (/login)
 * 2. Remplir l'email et le mot de passe
 * 3. Cliquer sur le bouton de connexion
 * 4. Vérifier que l'URL change vers /dashboard ou qu'un élément du dashboard est visible
 */
@DisplayName("Tests E2E Selenium - Scénario de connexion")
public class SeleniumE2ETest {

    private static WebDriver driver;
    private static WebDriverWait wait;

    // Configuration des URLs
    private static final String FRONTEND_URL = "http://localhost:4200";
    private static final String LOGIN_URL = FRONTEND_URL + "/login";
    private static final String CREATE_ADMIN_URL = FRONTEND_URL + "/create-admin";

    // Identifiants de test (à adapter selon vos données de test)
    // Note: Le frontend mentionne "admin / admin123" comme identifiants par défaut
    // Vous devez créer un utilisateur avec ces identifiants dans votre base de données
    // ou adapter ces valeurs selon vos données de test existantes
    private static final String TEST_EMAIL = "achraf@gmail.com";
    private static final String TEST_PASSWORD = "123456";

    // Timeouts
    private static final int IMPLICIT_WAIT_SECONDS = 10;
    private static final int EXPLICIT_WAIT_SECONDS = 15;

    @BeforeAll
    public static void setUpAll() {
        // Configuration automatique du driver Chrome via WebDriverManager
        WebDriverManager.chromedriver().setup();

        // Configuration des options Chrome
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        // Pour les tests en mode headless (décommenter si nécessaire)
        // options.addArguments("--headless");

        // Initialisation du driver
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(IMPLICIT_WAIT_SECONDS));
        driver.manage().window().maximize();

        // Initialisation du WebDriverWait pour les attentes explicites
        wait = new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_WAIT_SECONDS));

        System.out.println("✓ Configuration Selenium terminée");
    }

    @AfterAll
    public static void tearDownAll() {
        if (driver != null) {
            driver.quit();
            System.out.println("✓ Driver fermé");
        }
    }

    @BeforeEach
    public void setUp() {
        // Nettoyer les cookies et le localStorage avant chaque test
        driver.manage().deleteAllCookies();
        // Nettoyer le localStorage via JavaScript
        driver.get("about:blank");
        System.out.println("✓ Cookies nettoyés");
    }

    /**
     * Méthode helper pour effectuer la connexion
     * Peut être réutilisée dans plusieurs tests
     */
    private void performLogin() {
        System.out.println("Connexion en cours...");
        driver.get(LOGIN_URL);

        // Attendre que la page de login soit chargée
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));

        // Remplir le formulaire
        WebElement emailInput = driver.findElement(By.id("email"));
        WebElement passwordInput = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button.login-button, button[type='submit']"));

        emailInput.clear();
        emailInput.sendKeys(TEST_EMAIL);
        passwordInput.clear();
        passwordInput.sendKeys(TEST_PASSWORD);

        // Cliquer sur le bouton de connexion
        loginButton.click();

        // Attendre la redirection vers le dashboard
        try {
            wait.until(ExpectedConditions.urlContains("/dashboard"));
        } catch (Exception e) {
            // Si l'URL n'a pas changé, vérifier qu'un élément du dashboard est visible
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(".dashboard-container, .dashboard-header, h1")
            ));
        }

        System.out.println("✓ Connexion réussie");
    }

    @Test
    @DisplayName("Test de connexion - Scénario complet")
    public void testLoginScenario() {
        System.out.println("\n=== Début du test de connexion ===");

        // Étape 1 : Ouvrir la page de Login
        System.out.println("Étape 1 : Ouverture de la page de login...");
        driver.get(LOGIN_URL);

        // Vérifier que la page de login est bien chargée
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
        String currentUrl = driver.getCurrentUrl();
        Assertions.assertTrue(currentUrl.contains("/login"),
                "La page devrait être sur /login, mais l'URL actuelle est : " + currentUrl);
        System.out.println("✓ Page de login chargée : " + currentUrl);

        // Étape 2 : Remplir l'email et le mot de passe
        System.out.println("Étape 2 : Remplissage du formulaire...");

        // Trouver et remplir le champ email
        WebElement emailInput = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
        emailInput.clear();
        emailInput.sendKeys(TEST_EMAIL);
        System.out.println("✓ Email rempli : " + TEST_EMAIL);

        // Trouver et remplir le champ password
        WebElement passwordInput = driver.findElement(By.id("password"));
        passwordInput.clear();
        passwordInput.sendKeys(TEST_PASSWORD);
        System.out.println("✓ Mot de passe rempli");

        // Vérifier que les champs sont bien remplis
        Assertions.assertEquals(TEST_EMAIL, emailInput.getAttribute("value"),
                "Le champ email devrait contenir : " + TEST_EMAIL);
        Assertions.assertNotNull(passwordInput.getAttribute("value"),
                "Le champ password devrait être rempli");

        // Étape 3 : Cliquer sur le bouton de connexion
        System.out.println("Étape 3 : Clic sur le bouton de connexion...");
        WebElement loginButton = driver.findElement(By.cssSelector("button.login-button, button[type='submit']"));
        Assertions.assertTrue(loginButton.isDisplayed(), "Le bouton de connexion devrait être visible");
        Assertions.assertTrue(loginButton.isEnabled(), "Le bouton de connexion devrait être activé");

        loginButton.click();
        System.out.println("✓ Bouton de connexion cliqué");

        // Étape 4 : Vérifier que l'URL change vers /dashboard ou qu'un élément du dashboard est visible
        System.out.println("Étape 4 : Vérification de la redirection...");

        // Attendre soit que l'URL change vers /dashboard, soit qu'un élément du dashboard soit visible
        try {
            // Option 1 : Vérifier que l'URL contient /dashboard
            wait.until(ExpectedConditions.urlContains("/dashboard"));
            String finalUrl = driver.getCurrentUrl();
            Assertions.assertTrue(finalUrl.contains("/dashboard"),
                    "L'URL devrait contenir /dashboard, mais l'URL actuelle est : " + finalUrl);
            System.out.println("✓ Redirection vers le dashboard confirmée : " + finalUrl);
        } catch (Exception e) {
            // Option 2 : Si l'URL n'a pas changé, vérifier qu'un élément du dashboard est visible
            System.out.println("L'URL n'a pas changé, vérification des éléments du dashboard...");
            try {
                // Attendre qu'un élément caractéristique du dashboard soit visible
                // Par exemple : le titre "Dashboard Admin" ou un élément avec une classe spécifique
                WebElement dashboardElement = wait.until(
                        ExpectedConditions.presenceOfElementLocated(
                                By.cssSelector(".dashboard-container, .dashboard-header")
                        )
                );
                Assertions.assertTrue(dashboardElement.isDisplayed(),
                        "Un élément du dashboard devrait être visible");
                System.out.println("✓ Élément du dashboard détecté");
            } catch (Exception e2) {
                // Essayer avec un sélecteur plus simple - XPath pour le titre
                try {
                    WebElement dashboardTitle = wait.until(
                            ExpectedConditions.presenceOfElementLocated(By.xpath("//h1[contains(text(), 'Dashboard')]"))
                    );
                    Assertions.assertTrue(dashboardTitle.isDisplayed(),
                            "Le titre du dashboard devrait être visible");
                    System.out.println("✓ Titre du dashboard détecté : " + dashboardTitle.getText());
                } catch (Exception e3) {
                    // Dernière tentative : vérifier que l'URL n'est plus sur /login
                    String currentUrlAfterLogin = driver.getCurrentUrl();
                    Assertions.assertFalse(currentUrlAfterLogin.contains("/login"),
                            "L'utilisateur ne devrait plus être sur la page de login. URL actuelle : " + currentUrlAfterLogin);
                    System.out.println("✓ Redirection confirmée (plus sur /login) : " + currentUrlAfterLogin);
                }
            }
        }

        // Vérification supplémentaire : s'assurer qu'on n'est plus sur la page de login
        String finalUrlCheck = driver.getCurrentUrl();
        Assertions.assertFalse(finalUrlCheck.contains("/login"),
                "L'utilisateur ne devrait plus être sur la page de login");

        System.out.println("=== Test de connexion terminé avec succès ===\n");
    }

    @Test
    @DisplayName("Test de connexion - Vérification des éléments du formulaire")
    public void testLoginFormElements() {
        System.out.println("\n=== Début du test des éléments du formulaire ===");

        driver.get(LOGIN_URL);

        // Vérifier que tous les éléments du formulaire sont présents
        WebElement emailInput = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("email")));
        WebElement passwordInput = driver.findElement(By.id("password"));
        WebElement loginButton = driver.findElement(By.cssSelector("button.login-button, button[type='submit']"));

        Assertions.assertTrue(emailInput.isDisplayed(), "Le champ email devrait être visible");
        Assertions.assertTrue(passwordInput.isDisplayed(), "Le champ password devrait être visible");
        Assertions.assertTrue(loginButton.isDisplayed(), "Le bouton de connexion devrait être visible");

        System.out.println("✓ Tous les éléments du formulaire sont présents et visibles");
        System.out.println("=== Test des éléments du formulaire terminé ===\n");
    }

    @Test
    @DisplayName("Test de navigation vers la page Créer Admin")
    public void testNavigateToCreateAdmin() {
        System.out.println("\n=== Début du test de navigation vers Créer Admin ===");

        // Étape 1 : Se connecter d'abord
        System.out.println("Étape 1 : Connexion...");
        performLogin();

        // Étape 2 : Naviguer vers la page Créer Admin
        System.out.println("Étape 2 : Navigation vers la page Créer Admin...");
        driver.get(CREATE_ADMIN_URL);

        // Vérifier que l'URL est correcte
        wait.until(ExpectedConditions.urlContains("/create-admin"));
        String currentUrl = driver.getCurrentUrl();
        Assertions.assertTrue(currentUrl.contains("/create-admin"),
                "L'URL devrait contenir /create-admin, mais l'URL actuelle est : " + currentUrl);
        System.out.println("✓ Page Créer Admin chargée : " + currentUrl);

        // Étape 3 : Vérifier que la page est bien chargée avec le titre
        System.out.println("Étape 3 : Vérification des éléments de la page...");
        WebElement pageTitle = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//h1[contains(text(), 'Créer') or contains(text(), 'administrateur')]")
                )
        );
        Assertions.assertTrue(pageTitle.isDisplayed(),
                "Le titre de la page devrait être visible");
        System.out.println("✓ Titre de la page détecté : " + pageTitle.getText());

        // Étape 4 : Vérifier que tous les champs du formulaire sont présents
        System.out.println("Étape 4 : Vérification des champs du formulaire...");

        WebElement usernameInput = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("username")));
        WebElement emailInput = driver.findElement(By.id("email"));
        WebElement passwordInput = driver.findElement(By.id("password"));
        WebElement submitButton = driver.findElement(By.cssSelector("button.btn-primary, button[type='submit']"));
        WebElement cancelButton = driver.findElement(By.xpath("//button[contains(text(), 'Annuler')]"));

        Assertions.assertTrue(usernameInput.isDisplayed(), "Le champ username devrait être visible");
        Assertions.assertTrue(emailInput.isDisplayed(), "Le champ email devrait être visible");
        Assertions.assertTrue(passwordInput.isDisplayed(), "Le champ password devrait être visible");
        Assertions.assertTrue(submitButton.isDisplayed(), "Le bouton de soumission devrait être visible");
        Assertions.assertTrue(cancelButton.isDisplayed(), "Le bouton Annuler devrait être visible");

        System.out.println("✓ Tous les champs du formulaire sont présents");

        // Étape 5 : Vérifier que les champs sont éditables
        System.out.println("Étape 5 : Vérification que les champs sont éditables...");
        Assertions.assertTrue(usernameInput.isEnabled(), "Le champ username devrait être activé");
        Assertions.assertTrue(emailInput.isEnabled(), "Le champ email devrait être activé");
        Assertions.assertTrue(passwordInput.isEnabled(), "Le champ password devrait être activé");
        System.out.println("✓ Tous les champs sont éditables");

        System.out.println("=== Test de navigation vers Créer Admin terminé avec succès ===\n");
    }

    @Test
    @DisplayName("Test du formulaire Créer Admin - Remplissage et validation")
    public void testCreateAdminForm() {
        System.out.println("\n=== Début du test du formulaire Créer Admin ===");

        // Données de test pour créer un admin
        String testUsername = "testadmin" + System.currentTimeMillis();
        String testEmail = "testadmin" + System.currentTimeMillis() + "@example.com";
        String testPassword = "testpass123";

        // Étape 1 : Se connecter
        System.out.println("Étape 1 : Connexion...");
        performLogin();

        // Étape 2 : Naviguer vers la page Créer Admin
        System.out.println("Étape 2 : Navigation vers la page Créer Admin...");
        driver.get(CREATE_ADMIN_URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("username")));

        // Étape 3 : Remplir le formulaire
        System.out.println("Étape 3 : Remplissage du formulaire...");

        WebElement usernameInput = driver.findElement(By.id("username"));
        WebElement emailInput = driver.findElement(By.id("email"));
        WebElement passwordInput = driver.findElement(By.id("password"));

        usernameInput.clear();
        usernameInput.sendKeys(testUsername);
        System.out.println("✓ Username rempli : " + testUsername);

        emailInput.clear();
        emailInput.sendKeys(testEmail);
        System.out.println("✓ Email rempli : " + testEmail);

        passwordInput.clear();
        passwordInput.sendKeys(testPassword);
        System.out.println("✓ Password rempli");

        // Étape 4 : Vérifier que les champs sont bien remplis
        System.out.println("Étape 4 : Vérification des valeurs saisies...");
        Assertions.assertEquals(testUsername, usernameInput.getAttribute("value"),
                "Le champ username devrait contenir : " + testUsername);
        Assertions.assertEquals(testEmail, emailInput.getAttribute("value"),
                "Le champ email devrait contenir : " + testEmail);
        Assertions.assertNotNull(passwordInput.getAttribute("value"),
                "Le champ password devrait être rempli");
        System.out.println("✓ Tous les champs sont correctement remplis");

        // Étape 5 : Vérifier que le bouton de soumission est activé
        System.out.println("Étape 5 : Vérification du bouton de soumission...");
        WebElement submitButton = driver.findElement(By.cssSelector("button.btn-primary, button[type='submit']"));
        Assertions.assertTrue(submitButton.isDisplayed(), "Le bouton de soumission devrait être visible");
        Assertions.assertTrue(submitButton.isEnabled(), "Le bouton de soumission devrait être activé");
        System.out.println("✓ Bouton de soumission prêt");

        // Note : On ne soumet pas le formulaire ici pour éviter de créer des admins à chaque test
        // Si vous voulez tester la soumission complète, décommentez les lignes suivantes :
        /*
        System.out.println("Étape 6 : Soumission du formulaire...");
        submitButton.click();

        // Attendre soit un message de succès, soit un message d'erreur
        try {
            WebElement successMessage = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(".alert-success, .alert.alert-success")
                )
            );
            Assertions.assertTrue(successMessage.isDisplayed(),
                "Un message de succès devrait être affiché");
            System.out.println("✓ Message de succès détecté : " + successMessage.getText());
        } catch (Exception e) {
            // Si pas de message de succès, vérifier s'il y a un message d'erreur
            try {
                WebElement errorMessage = driver.findElement(
                    By.cssSelector(".alert-error, .alert.alert-error, .error-message")
                );
                if (errorMessage.isDisplayed()) {
                    System.out.println("⚠ Message d'erreur détecté : " + errorMessage.getText());
                }
            } catch (Exception e2) {
                // Pas de message d'erreur non plus
            }
        }
        */

        System.out.println("=== Test du formulaire Créer Admin terminé avec succès ===\n");
    }
}