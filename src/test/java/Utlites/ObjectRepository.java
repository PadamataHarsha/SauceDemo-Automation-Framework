package Utilities;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ObjectRepository {

    private static Properties properties;

    static {

        try {

            properties = new Properties();

            FileInputStream fis = new FileInputStream(
                    "src/test/resources/saucedemo.properties");

            properties.load(fis);

        } catch (IOException e) {

            e.printStackTrace();
        }
    }

    public static String getLocator(String key) {
        return properties.getProperty(key);
    }
}