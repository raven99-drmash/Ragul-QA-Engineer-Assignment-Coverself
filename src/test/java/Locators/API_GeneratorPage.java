package Locators;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;

import Utils.Driver;

public class API_GeneratorPage extends Driver {
	private List<List<String>> myData = new ArrayList<>();
	public List<List<String>> uiResponse = new ArrayList<>();
	public List<List<String>> apiResponse = new ArrayList<>();
	public String getEndpoint = null;

	public API_GeneratorPage() {
		PageFactory.initElements(Driver.getDriver(), this);

		myData.add(Arrays.asList("Name", "People", "Full Name"));
		myData.add(Arrays.asList("OrderCount", "Numbers", "Random"));
		myData.add(Arrays.asList("Email", "People", "Email Address"));
		myData.add(Arrays.asList("ProductId", "Numbers", "Product ID"));

		Locators.put("box_columnName", new LocatorFormat("//input[contains(@id,'input_name--$$$$')]", "xpath"));
		Locators.put("drp_dataType1", new LocatorFormat("//input[@class='ant-input ant-cascader-input ']", "xpath"));
		Locators.put("lnk_addCol",
				new LocatorFormat("//button[@data-testid='Component::Action-addColumn--0']", "xpath"));
		Locators.put("frame_Rest", new LocatorFormat("//iframe[contains(@title,'Retool REST')]", "xpath"));
		Locators.put("li_dataType1", new LocatorFormat("//li[@title='$$$$']", "xpath"));
		Locators.put("li_dataType2", new LocatorFormat("//li[@title='$$$$']", "xpath"));
		Locators.put("box_dataType",
				new LocatorFormat("//span[@class='ant-cascader-picker ant-cascader-picker-show-search']", "xpath"));
		Locators.put("box_rowCount", new LocatorFormat("#input_rows--0", "css"));
		Locators.put("btn_generateAPI",
				new LocatorFormat("//button[@data-testid='Component::Action-button_generate--0']", "xpath"));
		Locators.put("rows_APIresp", new LocatorFormat(
				"//div[@data-testid='RetoolGrid:generated_table']//div[@class='rt-tr-group']", "xpath"));
		Locators.put("txt_endPoint", new LocatorFormat("//code/a", "xpath"));
	}

	public void fnc_setColTitle() {
		try {
			for (int i = 0; i <= 3; i++) {
				fnc_sendKeys(GetDynamicElement("box_columnName", String.valueOf(i)), myData.get(i).get(0));
				if (i != 3)
					fnc_click("lnk_addCol");
			}

		} catch (Exception ex) {
			log("Fail", ex.toString());
		}
	}

	public void fnc_setDataType() {
		try {
			for (int i = 0; i <= 3; i++) {
				fnc_JSEclick(GetElements("box_dataType").get(i));
				List<WebElement> ul1 = driver.findElements(By.xpath("//div//ul[@class='ant-cascader-menu'][1]//li"));
				String type1 = myData.get(i).get(1);
				WebElement ele1 = ul1.stream().filter(ele -> ele.getText().equals(type1)).findFirst().get();
				fnc_scrollTillVisible(ele1);
				fnc_JSEclick(ele1);
				List<WebElement> ul2 = driver.findElements(By.xpath("//div//ul[@class='ant-cascader-menu'][2]//li"));
				String type2 = myData.get(i).get(2);
				WebElement ele2 = ul2.stream().filter(ele -> ele.getText().equals(type2)).findFirst().get();
				fnc_scrollTillVisible(ele2);
				fnc_JSEclick(ele2);
			}

		} catch (Exception ex) {
			log("Fail", ex.toString());
		}
	}

	public void fnc_setRowCount() {
		fnc_sendKeys("box_rowCount", "5");
	}

	public void fnc_generateAPI() {
		fnc_click("btn_generateAPI");
		getEndpoint = GetElement("txt_endPoint").getText();
	}

	public void assertResponseRows() {
		boolean result = GetElements("rows_APIresp").size() == 5;
		Assert.assertEquals(result, true, "Response rows shown in UI " + (GetElements("rows_APIresp").size()));
		log("Pass", "5 Response rows shown in UI");
	}

	public void fnc_storeUIresponse() {
		for (WebElement row : GetElements("rows_APIresp")) {
			List<String> rowText = new ArrayList<>();
			for (WebElement ele : row.findElements(By.xpath(".//div[@class='rt-td']"))) {
				rowText.add(ele.getText());
			}
			uiResponse.add(new ArrayList<>(rowText));
		}

	}
}
