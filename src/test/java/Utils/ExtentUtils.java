package Utils;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.openqa.selenium.OutputType;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.google.common.io.Files;

public class ExtentUtils {
	private static ExtentSparkReporter sparkReporter;
	public static ExtentReports extent = null;
	private static ExtentTest test;
	private static String snapPath = "TestResults\\" + new SimpleDateFormat("yyyy MM dd HHmm").format(new Date());;

	public static void log(String logLevel, String content) {
		if (extent == null) {
			configure();
			new File(snapPath).mkdirs();
		}
		if (logLevel.equals("Fail")) {
			test.fail(content);
		} else if (logLevel.equals("Pass")) {
			test.pass(content).addScreenCaptureFromPath(takeSnap(content));
		} else {
			test.info(content);
		}
	}

	private static String takeSnap(String fileName) {
		File src = null;
		try {
			File tgt = Driver.ts.getScreenshotAs(OutputType.FILE);
			src = new File(snapPath + "\\" + fileName + ".png");
			Files.copy(tgt, src);
		} catch (Exception ex) {
		}
		return src.getAbsolutePath();
	}

	private static void configure() {
		String reportName = snapPath + "\\Retool API Generator.html";
		sparkReporter = new ExtentSparkReporter(reportName);
		extent = new ExtentReports();
		extent.attachReporter(sparkReporter);
		test = extent.createTest("COVERSELF CODING ROUND - Ragul Mohanasundaram");
	}
}
