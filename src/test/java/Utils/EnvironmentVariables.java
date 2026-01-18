package Utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class EnvironmentVariables extends ExtentUtils {

	public static Map<String, String> envVariables = new HashMap<>();

	public static Map<String, String> readProperties(String filePath) {
		try (FileInputStream fis = new FileInputStream(filePath)) {
			Properties props = new Properties();
			props.load(fis);

			for (String key : props.stringPropertyNames()) {
				envVariables.put(key, props.getProperty(key));
			}

		} catch (IOException e) {
			throw new RuntimeException("Failed to load properties from " + filePath, e);
		}

		return envVariables;
	}

}
