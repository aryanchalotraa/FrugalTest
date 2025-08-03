import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Random;

public class ShineJobAutomation {

    /**
     * Simulates human-like typing by sending keys one character at a time with a random delay.
     * This can help bypass some anti-automation security measures.
     * @param element The WebElement to type into.
     * @param text The string to be typed.
     * @throws InterruptedException if the thread is interrupted during the sleep delay.
     */
    private static void typeText(WebElement element, String text) throws InterruptedException {
        Random r = new Random();
        for (char c : text.toCharArray()) {
            element.sendKeys(String.valueOf(c));
            Thread.sleep(r.nextInt(120) + 30); // Random delay between 30ms and 150ms
        }
    }

    /**
     * Captures a screenshot of the current browser state.
     * @param driver The WebDriver instance.
     * @param fileName The name of the file to save the screenshot as.
     */
    private static void takeScreenshot(WebDriver driver, String fileName) {
        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(screenshot, new File(fileName));
            System.out.println("INFO: Screenshot saved as " + fileName);
        } catch (IOException | WebDriverException e) {
            System.err.println("ERROR: Failed to save screenshot: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        WebDriver driver = null;
        try {
            // 1. LOGIN PROCESS
            System.out.println("--- Step 1: Login Process ---");
            System.out.println("INFO: Setting up WebDriver for Google Chrome...");
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized");
            options.addArguments("--incognito");
            // These arguments help the automated browser appear more like a regular user's browser.
            options.addArguments("--disable-blink-features=AutomationControlled");
            options.addArguments("user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/108.0.0.0 Safari/537.36");

            driver = new ChromeDriver(options);
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            JavascriptExecutor executor = (JavascriptExecutor) driver;

            System.out.println("INFO: Navigating to https://www.shine.com");
            driver.get("https://www.shine.com/");

            System.out.println("INFO: Waiting for page to complete loading...");
            wait.until(webDriver -> ((JavascriptExecutor) webDriver).executeScript("return document.readyState").equals("complete"));
            System.out.println("SUCCESS: Page loaded.");

            // Handle various pop-ups that may appear on the homepage.
            try {
                System.out.println("INFO: Checking for large initial window...");
                WebElement initialLoginButton = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(@class, 'btn-outline-secondary') and contains(text(),'Login')]")));
                initialLoginButton.click();
                System.out.println("INFO: Clicked login on initial window.");
            } catch (Exception e) {
                System.out.println("INFO: Large initial window not found. Checking for other pop-ups...");
                try {
                    System.out.println("INFO: Checking for smaller pop-up...");
                    WebElement closeButton = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.btn-close")));
                    executor.executeScript("arguments[0].click();", closeButton);
                    System.out.println("INFO: Smaller pop-up closed.");
                } catch (Exception e2) {
                    System.out.println("INFO: No smaller pop-up found.");
                }

                System.out.println("INFO: Locating header login button...");
                WebElement topLoginButton = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a.track_login_click")));

                // Use JavascriptExecutor for a more reliable click.
                System.out.println("INFO: Clicking header login button...");
                executor.executeScript("arguments[0].click();", topLoginButton);
            }

            System.out.println("INFO: Waiting for login form to appear...");
            WebElement emailField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("id_email_login")));
            WebElement passwordField = driver.findElement(By.id("id_password"));

            System.out.println("INFO: Entering user credentials...");
            typeText(emailField, "your@gmail.com");  // Replace with your actual Shine.com email
            typeText(passwordField, "password"); // Replace with your actual Shine.com password

            System.out.println("INFO: Submitting login form...");
            WebElement loginButton = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.cls_base_1_pw_login_btn")));
            executor.executeScript("arguments[0].click();", loginButton);

            System.out.println("INFO: Waiting for dashboard URL...");
            wait.until(ExpectedConditions.urlContains("/myshine/mydashboard/"));

            System.out.println("SUCCESS: Login successful.");
            System.out.println("  Page Title: " + driver.getTitle());
            System.out.println("  Current URL: " + driver.getCurrentUrl());
            takeScreenshot(driver, "post_login_screenshot.png");

            // 2. JOB SEARCH
            System.out.println("\n--- Step 2: Job Search ---");

            System.out.println("INFO: Checking for post-login campaign pop-up...");
            try {
                WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
                WebElement skillSubmitButton = shortWait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.skillUpdateNova_modalInnerBottomBtn__fKhUK")));
                skillSubmitButton.click();
                System.out.println("INFO: Post-login pop-up handled.");
            } catch (Exception e) {
                System.out.println("INFO: No post-login pop-up found.");
            }

            System.out.println("INFO: Activating dashboard search bar...");
            WebElement mainSearchBar = wait.until(ExpectedConditions.elementToBeClickable(By.id("id_searchBase_new")));
            mainSearchBar.click();

            System.out.println("INFO: Entering job search criteria...");
            WebElement jobTitleInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("id_q")));
            WebElement locationInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("id_loc")));
            WebElement experienceInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("searchBar_experience")));

            typeText(jobTitleInput, "Software Tester");
            typeText(locationInput, "Hyderabad");
            typeText(experienceInput, "2");

            System.out.println("INFO: Submitting job search...");
            WebElement searchButton = driver.findElement(By.id("id_new_search_submit_button"));
            searchButton.click();

            System.out.println("INFO: Waiting for search results page to load...");
            wait.until(ExpectedConditions.titleContains("Software Tester Jobs in Hyderabad"));
            System.out.println("SUCCESS: Search results page loaded.");

            System.out.println("  Page Title: " + driver.getTitle());
            System.out.println("  Current URL: " + driver.getCurrentUrl());
            takeScreenshot(driver, "job_search_details_screenshot.png");

            System.out.println("INFO: Waiting 20 seconds for any post-search pop-ups to appear...");
            Thread.sleep(20000);

            System.out.println("INFO: Checking for post-search pop-ups...");
            try {
                WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
                WebElement popUp1 = shortWait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.modalNova_modalClose__sxVHP")));
                executor.executeScript("arguments[0].click();", popUp1);
                System.out.println("INFO: Closed pop-up type 1.");
            } catch (Exception e) {
                System.out.println("INFO: Pop-up type 1 not found.");
            }

            try {
                WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
                WebElement popUp2 = shortWait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.btn-close")));
                executor.executeScript("arguments[0].click();", popUp2);
                System.out.println("INFO: Closed pop-up type 2.");
            } catch (Exception e) {
                System.out.println("INFO: Pop-up type 2 not found.");
            }

            // 3. SELECT AND APPLY
            System.out.println("\n--- Step 3: Select and Apply for Job ---");

            System.out.println("INFO: Waiting for job listings to load...");
            List<WebElement> jobListings = wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(By.cssSelector("div.jobCardNova_bigCard__W2xn3"), 1));
            System.out.println("SUCCESS: Found " + jobListings.size() + " job listings.");

            WebElement secondJob = jobListings.get(1); // Get the second job from the list (index 1)

            String jobTitle = secondJob.findElement(By.cssSelector("p[itemprop='name']")).getText();
            String companyName = secondJob.findElement(By.cssSelector("span.jobCardNova_bigCardTopTitleName__M_W_m")).getText();

            System.out.println("INFO: Selecting second job from list:");
            System.out.println("  Job Title: " + jobTitle);
            System.out.println("  Company Name: " + companyName);

            System.out.println("INFO: Clicking the job listing to navigate to its details page...");
            secondJob.click();
            takeScreenshot(driver, "job_selection_screenshot.png");

            System.out.println("INFO: Clicking 'Apply' on the job details page...");
            WebElement applyOnDetailsPageButton = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[id^='id_apply_']")));
            executor.executeScript("arguments[0].click();", applyOnDetailsPageButton);

            // --- START: NEW APPLICATION FLOW ---
            System.out.println("INFO: Waiting for 'Get Call' pop-up...");
            WebElement getCallButton = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.interviewAssuredModalNova_interviewModalInnerBottomBtn__w6zor")));

            System.out.println("INFO: Clicking 'Get Call in 15 Mins' button...");
            getCallButton.click();

            System.out.println("INFO: Waiting for 'Done' button pop-up...");
            WebElement doneButton = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.youAreAllSetModalNova_youAreModalInnerBottomBtn__2vgYS")));

            System.out.println("INFO: Clicking 'Done' button...");
            doneButton.click();

            System.out.println("INFO: Waiting for application confirmation message...");
            // A reliable way to confirm is to check if the main apply button's text has changed to "Applied".
            WebElement confirmation = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[contains(text(), 'Applied')]")));

            System.out.println("SUCCESS: Application submitted.");
            System.out.println("  Confirmation Message: " + confirmation.getText());
            takeScreenshot(driver, "application_successful_screenshot.png");
            // --- END: NEW APPLICATION FLOW ---

        } catch (Exception e) {
            System.err.println("ERROR: An unhandled exception occurred: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            if (driver != null) {
                takeScreenshot(driver, "error_screenshot_" + System.currentTimeMillis() + ".png");
            }
        } finally {
            if (driver != null) {
                driver.quit();
                System.out.println("\nINFO: Browser closed. Script execution finished.");
            }
        }
    }
}
