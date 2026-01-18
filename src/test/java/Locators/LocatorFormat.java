package Locators;

public class LocatorFormat {
	public String locValue;
	public String locType;
	
	LocatorFormat(String locValue, String locType) {
		this.locValue = locValue;
		this.locType = locType;
	}

	/**
	 * @return the locValue
	 */
	public String getLocValue() {
		return locValue;
	}

	/**
	 * @return the locType
	 */
	public String getLocType() {
		return locType;
	}

}
