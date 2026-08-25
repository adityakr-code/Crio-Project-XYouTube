package demo;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.logging.Level;

import demo.utils.ExcelDataProvider;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;

public class TestCases extends ExcelDataProvider{ // Lets us read the data
        ChromeDriver driver;
        Wrappers wrapper;
        SoftAssert softAssert;

        /*
         * TODO: Write your tests here with testng @Test annotation.
         * Follow `testCase01` `testCase02`... format or what is provided in
         * instructions
         */

        /*
         * Do not change the provided methods unless necessary, they will help in
         * automation and assessment
         */
        @BeforeMethod
        public void startBrowser() {
                System.setProperty("java.util.logging.config.file", "logging.properties");

                // NOT NEEDED FOR SELENIUM MANAGER
                // WebDriverManager.chromedriver().timeout(30).setup();

                ChromeOptions options = new ChromeOptions();
                LoggingPreferences logs = new LoggingPreferences();

                logs.enable(LogType.BROWSER, Level.ALL);
                logs.enable(LogType.DRIVER, Level.ALL);
                options.setCapability("goog:loggingPrefs", logs);
                options.addArguments("--remote-allow-origins=*");

                System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

                driver = new ChromeDriver(options);
                wrapper = new Wrappers(driver);
                softAssert = new SoftAssert();
                wrapper.navigateTo("https://www.youtube.com");
                driver.manage().window().maximize();
        }

        @Test
        public void testCase01() {
                softAssert.assertEquals(driver.getCurrentUrl(), "https://www.youtube.com/", "URL is not correct");
                wrapper.clickAboutAndPrintMessage();
        }

        @Test
        public void testCase02() {
                List<String> movieDetails = wrapper.getMovieDetails();
                System.out.println("Movie genre: "+movieDetails.get(0)+"\tCertification: "+movieDetails.get(1));
                softAssert.assertFalse(movieDetails.get(0).isBlank(),"Movie category/genre should exist");
                softAssert.assertEquals(movieDetails.get(1),"A","Movie should be marked as A (Mature)");
        }

        @Test
        public void testCase03(){
                List<String> musicPlaylistDetails = wrapper.getMusicPlaylistDetails();
                System.out.println("Playlist Name: "+musicPlaylistDetails.get(0)+"\tTotal Songs: "+musicPlaylistDetails.get(1));
                int trackCount = Integer.parseInt(musicPlaylistDetails.get(1));
                softAssert.assertTrue(trackCount <= 50, "Number of tracks should be less than or equal to 50, but found: " + trackCount);
        }

        @Test
        public void testCase04(){
                wrapper.getLatestNewsDetails();
        }

        @Test(dataProvider = "excelData", dataProviderClass = ExcelDataProvider.class)
        public void testCase05(String search){
                wrapper.searchVideo(search);
                // System.out.println(search);
        }

        @AfterMethod
        public void endMethod() {
                if (driver != null) {
                        driver.quit();
                }
        }

        @AfterTest
        public void endTest(){
                softAssert.assertAll();
        }
}