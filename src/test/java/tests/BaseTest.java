package tests;

import com.microsoft.playwright.Page;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import utils.DriverFactory;

public class BaseTest {
    protected Page page;

    @BeforeClass
    public void baseSetup() {
        page = DriverFactory.getPage();
    }

    @AfterClass
    public void baseTearDown() {
        DriverFactory.close();
    }
}