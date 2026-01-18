package Tests;

import static io.restassured.RestAssured.given;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import Locators.API_GeneratorPage;
import Utils.CollectionUtils;
import Utils.Driver;
import io.restassured.RestAssured;
import io.restassured.response.Response;

public class API_Generator extends API_GeneratorPage {

	@BeforeTest
	void launcher() {
		Driver.getDriver().get(envVariables.get("baseUrl"));
		log("Info", envVariables.get("baseUrl") + " is launched");
	}

	@AfterTest
	void tearDown() {
		if (driver != null) {
			driver.quit();
			driver = null;
		}
		if (extent != null) {
			extent.flush();
			extent = null;
		}

	}

	@Test
	void tc001() {
		try {
			js.executeScript("window.scrollBy(0,800)", "");
			driver.switchTo().frame(GetElement("frame_Rest"));
			fnc_setColTitle();
			fnc_setDataType();
			fnc_setRowCount();
			fnc_generateAPI();
			assertResponseRows();
			fnc_storeUIresponse();
		} catch (Exception ex) {
			log("Fail", ex.toString());
		}
	}

	@Test
	void tc002() {
		try {
			RestAssured.baseURI = getEndpoint;
			Response response = given().when().get().then().extract().response();

			String jsonString = response.asString();
			JsonArray jsonArray = JsonParser.parseString(jsonString).getAsJsonArray();

			for (JsonElement element : jsonArray) {
				JsonObject obj = element.getAsJsonObject();
				List<String> values = new ArrayList<>();

				for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
					values.add(entry.getValue().isJsonNull() ? "" : entry.getValue().getAsString());
				}
				apiResponse.add(values);
			}
			Assert.assertEquals(CollectionUtils.compare2DListsIgnoreOrder(uiResponse, apiResponse), true,
					"Difference noted in expected vs actual API response");
			log("Pass", "API response: " + jsonArray);
		} catch (Exception ex) {
			log("Fail", ex.toString());
		}
	}
}
