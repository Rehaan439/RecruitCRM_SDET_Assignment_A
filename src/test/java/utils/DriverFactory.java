package utils;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.edge.*;
import org.openqa.selenium.firefox.*;
import java.nio.file.Path;
import java.util.*;
import static utils.ConfigReader.get;

public final class DriverFactory {
    private static final List<String> ADS = List.of("doubleclick.net","googlesyndication.com",
        "googletagservices.com","adservice.google.com","amazon-adsystem.com","adnxs.com");

    public static WebDriver create(String browser, Path dir) {
        boolean block = Boolean.parseBoolean(get("adBlock"));
        boolean headless = Boolean.parseBoolean(get("headless"));
        Logger.info("Starting "+browser+" headless="+headless+" adBlock="+block);
        if (browser.equals("firefox")) {
            var options = new FirefoxOptions();
            if (headless) options.addArguments("-headless");
            options.addPreference("browser.download.folderList",2);
            options.addPreference("browser.download.dir",dir.toString());
            options.addPreference("browser.helperApps.neverAsk.saveToDisk","image/jpeg,application/octet-stream");
            if (block) {
                options.addPreference("privacy.trackingprotection.enabled",true);
                // Firefox PAC rules reject only the listed advertising hosts.
                String rules = String.join(" || ", ADS.stream()
                    .map(d -> "host=='"+d+"' || dnsDomainIs(host,'."+d+"')").toList());
                String pac = "function FindProxyForURL(url,host){return ("+rules+")?'PROXY 127.0.0.1:1':'DIRECT';}";
                options.addPreference("network.proxy.type",2);
                options.addPreference("network.proxy.autoconfig_url","data:application/x-ns-proxy-autoconfig;base64,"+
                    Base64.getEncoder().encodeToString(pac.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
            }
            return new FirefoxDriver(options);
        }
        var args = new ArrayList<String>();
        if (headless) args.add("--headless=new");
        if (block) args.add("--host-resolver-rules="+String.join(", ", ADS.stream()
            .map(d -> "MAP "+d+" ~NOTFOUND, MAP *."+d+" ~NOTFOUND").toList()));
        var prefs = Map.of("download.default_directory",dir.toString(),"download.prompt_for_download",false);
        return switch (browser) {
            case "chrome" -> new ChromeDriver(new ChromeOptions().addArguments(args).setExperimentalOption("prefs",prefs));
            case "edge" -> new EdgeDriver(new EdgeOptions().addArguments(args).setExperimentalOption("prefs",prefs));
            default -> throw new IllegalArgumentException("Unknown browser "+browser);
        };
    }
}
