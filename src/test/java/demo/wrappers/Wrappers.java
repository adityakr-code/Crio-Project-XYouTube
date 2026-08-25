package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Wrappers {
    /*
     * Write your selenium wrappers here
     */

    private WebDriver driver;
    private WebDriverWait wait;

    public Wrappers(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void navigateTo(String url) {
        driver.get(url);
    }

    public void clickAboutAndPrintMessage() {
        try {
            // Wait for the "About" link to be clickable and click it
            WebElement aboutLink = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='About']")));
            aboutLink.click();
            wait.until(ExpectedConditions.urlContains("about"));
            
            if(driver.getCurrentUrl().contains("about"))
                System.out.println("Moved to About Page.");

            // Wait for the message element to be visible and print its text
            String aboutYT = wait.until(ExpectedConditions.elementToBeClickable(By.tagName("h1"))).getText();
            WebElement messageElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//p[@data-cy='pageSubHeading']")));
            
            if(aboutYT.contains("About"))
                System.out.println(aboutYT+"\n" + messageElement.getText());
        } catch (Exception e) {
            System.out.println("Element not found or not clickable: " + e.getMessage());
        }
    }

    public List<String> getMovieDetails() {
        try {
            // Wait for the "Films" or "Movies" tab to be clickable and click it
            WebElement moviesTab = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[text()='Movies & TV']")));
            if(moviesTab.getText().contains("Movies"))
                moviesTab.click();

            // Wait for the "Top Selling" section to be visible
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='Top selling']")));

            WebElement rightArrowBT =wait.until(ExpectedConditions.visibilityOfElementLocated((By.xpath("//div[@id='scroll-outer-container']/following-sibling::div[@id='right-arrow']//button"))));
            while(true){
                if(rightArrowBT.isDisplayed())
                    rightArrowBT.click();
                else
                    break;
                Thread.sleep(2000);
            }
            WebElement movieContainer = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@id='scroll-outer-container']/div/div")));
            List<WebElement> listOfMovies = movieContainer.findElements(By.xpath("./*"));

            if(listOfMovies.size()>0){
                WebElement lastMovie = listOfMovies.get((listOfMovies.size()-1));
                String movieGenre = lastMovie.findElement(By.xpath("./a/span")).getText().split("\u2022")[0];
                String movieCertification = lastMovie.findElement(By.xpath(".//div[@class='ytBadgeShapeText' and (contains(text(),'A') or contains(text(),'U'))]")).getText();
                // String movieTitle = lastMovie.findElement(By.xpath(".//span[@id='video-title']")).getText();
                return List.of(movieGenre, movieCertification);
            }
            return List.of(null,null);
        } catch (Exception e) {
            System.out.println("Element not found or not clickable: " + e.getMessage());
            return null;
        }
    }

    public List<String> getMusicPlaylistDetails() {
        try {
            // Wait for the "Music" tab to be clickable and click it
            WebElement musicTab = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[text()='Music']")));
            if(musicTab.getText().contains("Music"))
                musicTab.click();


            // Wait for the "India's Biggest Hits" section to be visible
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()=\"India's Biggest Hits\"]")));

            //Get the movies details container
            //div[@id='contents-container']/div   //span[text()="India's Biggest Hits"]/ancestor::div[@id='rich-shelf-header-container']/following-sibling::div/div
            WebElement musicPlaylistContainer = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@id='contents-container']/div")));

            WebElement lastMusicPlaylist = musicPlaylistContainer.findElement(By.xpath("./ytd-rich-item-renderer[4]"));

            String songsCount = lastMusicPlaylist.findElement(By.xpath(".//div[contains(text(),'songs')]")).getText().split(" ")[0].trim();
            String playlistTtitle = lastMusicPlaylist.findElement(By.xpath(".//a[@class='ytLockupMetadataViewModelTitle']/span")).getText();

            return List.of(playlistTtitle, songsCount);  

        } catch (Exception e) {
            System.out.println("Element not found or not clickable: " + e.getMessage());
            return null;
        }
    }

    public void getLatestNewsDetails() {
        try {
            // Wait for the "Show more" tab to be clickable and click it
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[text()='Show more']"))).click();;
            WebElement newsTab = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[text()='News']")));
            if(newsTab.getText().contains("News"))
                newsTab.click();

            // Wait for the "Latest new post" section to be visible
            String heading = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='Latest news posts']"))).getText();

            //Get the news details container
            WebElement latestNewsContainer = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Latest news posts']/ancestor::div[@id='rich-shelf-header-container']/following-sibling::div/div")));

            List<WebElement> latestNews = latestNewsContainer.findElements(By.xpath("./ytd-rich-item-renderer"));

            System.out.println(heading);
            for(WebElement news:latestNews){
                String[] headers = news.findElement(By.xpath(".//div[@id='header']")).getText().split("\u2022");
                String body = news.findElement(By.xpath(".//div[@id='body']")).getText();
                String likeCounts = news.findElement(By.xpath(".//span[@id='vote-count-middle']")).getText();
                likeCounts = likeCounts.isBlank()?"0":likeCounts;
                System.out.println("Author: "+headers[0].trim()+"\tPosted: "+headers[1].trim()+"\n"+body+"\nLikes: "+likeCounts);
            }

        }catch (Exception e) {
            System.out.println("Element not found or not clickable: " + e.getMessage());
        }
    }


    public void searchVideo(String searchString){
        //input[@name='search_query']
        //div[@id='dismissible' and contains(@class,'ytd-video-renderer')]  - video container 
        //a[@id='video-title']//yt-formatted-string - video title
        //div[@id='metadata-line']//span[contains(text(),'views')] - views eg: 15M views

        try{
            WebElement searchInput = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//input[@name='search_query']")));
            searchInput.sendKeys(searchString,Keys.ENTER);
            wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='Filters']")));
            if(driver.getCurrentUrl().contains(searchString)){ 
                System.out.println("Searched videos for: "+searchString);
            }
            Set<String> processedVideos = new HashSet<>();
            long totalViews = 0;
            while(totalViews < 100_000_000L){
                List<WebElement> listOfVideos = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//div[@id='dismissible' and contains(@class,'ytd-video-renderer')]")));
                int previousSize = processedVideos.size();
                for(WebElement video:  listOfVideos){
                    try{
                        String videoTitle = video.findElement(By.xpath(".//a[@id='video-title']//yt-formatted-string")).getText();
                        String videoViews = video.findElement((By.xpath(".//div[@id='metadata-line']//span[contains(text(),'views')]"))).getText().split(" ")[0];

                        if(processedVideos.contains(videoTitle))
                            continue;

                        processedVideos.add(videoTitle);

                        long views = parseViews(videoViews);
                        totalViews+=views;
            
                        System.out.println("Title: "+videoTitle+"\nViews: "+videoViews+"\tTotal Views: "+totalViews);

                        if(totalViews >= 100_000_000L)
                            break;
                    }catch(Exception e){
                        //Skip if video has no views or title
                    }
                    
                }

                if(processedVideos.size() == previousSize) {
                    System.out.println("No new videos found. Stopping.");
                    break;
                }
                // Scroll down
                ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.documentElement.scrollHeight);");

                Thread.sleep(2500);
            }
        }catch(Exception e){
            System.out.println("Element not found or not clickable: " + e.getMessage());
        }       
    }

    public long parseViews(String viewsText) {

        String value = viewsText.toUpperCase().replace(",", "").trim();

        double multiplier = 1;

        if (value.endsWith("K")) {
            multiplier = 1_000;
            value = value.substring(0, value.length() - 1);

        } else if (value.endsWith("M")) {
            multiplier = 1_000_000;
            value = value.substring(0, value.length() - 1);

        } else if (value.endsWith("B")) {
            multiplier = 1_000_000_000;
            value = value.substring(0, value.length() - 1);
        }

        return (long) (Double.parseDouble(value) * multiplier);
    }


}
