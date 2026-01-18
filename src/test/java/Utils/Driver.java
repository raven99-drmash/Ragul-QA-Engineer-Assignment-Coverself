package Utils;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import Locators.LocatorFormat;

public class Driver extends EnvironmentVariables {
	public static WebDriver driver = null;
	public static JavascriptExecutor js = null;
	public static Actions act = null;
	public static TakesScreenshot ts = null;
	public static Map<String, LocatorFormat> Locators = new HashMap<>();

	public static WebDriver getDriver() {

		if (envVariables.isEmpty())
			readProperties("TestData/EnvVariables.properties");

		if (driver != null)
			return driver;

		String browser = envVariables.get("browser");
		if (browser == null || browser.isBlank())
			browser = "chrome";

		switch (browser.toLowerCase()) {
		case "chrome":
			ChromeOptions options = new ChromeOptions();
			if ("true".equalsIgnoreCase(envVariables.get("headless"))) {
				options.addArguments("--headless");
			}
			driver = new ChromeDriver(options);
			break;

		case "edge":
			EdgeOptions optionsE = new EdgeOptions();
			if ("true".equalsIgnoreCase(envVariables.get("headless"))) {
				optionsE.addArguments("--headless");
			}
			driver = new EdgeDriver();
			break;
		}
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
		js = (JavascriptExecutor) driver;
		act = new Actions(driver);
		ts = (TakesScreenshot) driver;
		return driver;
	}

	public static void quitDriver() {
		if (driver != null) {
			driver.quit();
			driver = null;
		}
	}

	public static void fnc_click(Object obj) {
		WebElement ele = null;
		if (obj instanceof WebElement) {
			ele = (WebElement) obj;
		} else if (obj instanceof String) {
			ele = GetElement((String) obj);
		}
		try {
			ele.click();
			log("Info", ele + " is clicked");
		} catch (Exception e) {
			log("Fail", e.toString());
		}
	}

	public static void fnc_JSEclick(Object obj) {
		WebElement ele = null;
		if (obj instanceof WebElement) {
			ele = (WebElement) obj;
		} else if (obj instanceof String) {
			log("Info", obj + " is clicked");
			ele = GetElement((String) obj);
		} else
			return;
		try {
			act.moveToElement(ele);
			Thread.sleep(1000);
			js.executeScript("arguments[0].click();", ele);
			Thread.sleep(1000);
			log("Info", ele + " is clicked");
		} catch (Exception e) {
			log("Fail", e.toString());
		}
	}

	public static void fnc_scrollTillVisible(Object obj) {
		WebElement ele = null;
		if (obj instanceof List<?>) {
			ele = (WebElement) obj;
		} else if (obj instanceof String) {
			ele = GetElement((String) obj);
		} else
			return;
		try {
			js.executeScript("arguments[0].scrollIntoView(true);", ele);
		} catch (Exception e) {
			log("Fail", e.toString());
		}
	}

	public static List<String> fnc_getTexts(Object obj) {
		List<String> result = new ArrayList<>();
		List<WebElement> ele = null;
		if (obj instanceof List<?>) {
			ele = (List<WebElement>) obj;
		} else if (obj instanceof String) {
			ele = GetElements((String) obj);
		} else
			return null;
		try {
			for (WebElement el : ele) {
				result.add(el.getText().trim());
			}
		} catch (Exception e) {
			log("Fail", e.toString());
		}
		return result;
	}

	public static void fnc_sendKeys(Object obj, String input) {
		WebElement ele = null;
		if (obj instanceof WebElement) {
			ele = (WebElement) obj;
		} else if (obj instanceof String) {
			log("Info", obj.toString() + " is set with value " + input);
			ele = GetElement((String) obj);
		}
		try {
			ele.click();
			ele.sendKeys(Keys.CONTROL + "a");
			ele.sendKeys(Keys.DELETE);
			ele.sendKeys(input);
		} catch (Exception e) {
			log("Fail", e.toString());
		}
	}

	public static WebElement GetElement(String loc) {
		try {
			String selector = Locators.get(loc).getLocValue();
			String locType = Locators.get(loc).getLocType();
			WebElement ele = null;
			switch (locType.toLowerCase()) {
			case "xpath":
				ele = getDriver().findElement(By.xpath(selector));
				break;
			case "css":
				ele = getDriver().findElement(By.cssSelector(selector));
				break;
			case "id":
				ele = getDriver().findElement(By.id(selector));
				break;
			}
			js.executeScript("arguments[0].scrollIntoView(true);", ele);
			return ele;
		} catch (Exception ex) {
			log("Fail", ex.toString());
		}
		return null;
	}

	public static List<WebElement> GetElements(String loc) {
		try {
			String selector = Locators.get(loc).getLocValue();
			String locType = Locators.get(loc).getLocType();
			List<WebElement> eleList = null;
			switch (locType.toLowerCase()) {
			case "xpath":
				eleList = getDriver().findElements(By.xpath(selector));
				break;
			case "css":
				eleList = getDriver().findElements(By.cssSelector(selector));
				break;
			case "id":
				eleList = getDriver().findElements(By.id(selector));
				break;
			}
			if (eleList.isEmpty()) {
				log("Fail", loc + " has no elements in UI");
				return null;
			}
			js.executeScript("arguments[0].scrollIntoView(true);", eleList.get(0));
			return eleList;
		} catch (Exception ex) {
			log("Fail", ex.toString());
		}
		return null;
	}

	public static WebElement GetDynamicElement(String loc, String replaceValue) {
		try {
			String selector = Locators.get(loc).getLocValue().replace("$$$$", replaceValue);
			String locType = Locators.get(loc).getLocType();
			WebElement ele = null;
			WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
			switch (locType.toLowerCase()) {
			case "xpath":
				ele = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(selector)));
				break;
			case "css":
				ele = getDriver().findElement(By.cssSelector(selector));
				break;
			case "id":
				ele = getDriver().findElement(By.id(selector));
				break;
			}
			js.executeScript("arguments[0].scrollIntoView(true);", ele);
			return ele;
		} catch (Exception ex) {
			log("Fail", ex.toString());
		}
		return null;
	}
}
