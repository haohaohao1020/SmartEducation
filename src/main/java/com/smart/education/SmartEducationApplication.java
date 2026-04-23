package com.smart.education;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.core.env.Environment;

import javax.annotation.PostConstruct;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.TimeZone;

@SpringBootApplication
@MapperScan("com.smart.education.mapper")
@ServletComponentScan(basePackages = "com.smart.education.filter")
public class SmartEducationApplication {

    private static final Logger log = LoggerFactory.getLogger(SmartEducationApplication.class);

    public static void main(String[] args) throws UnknownHostException {
        SpringApplication app = new SpringApplication(SmartEducationApplication.class);
        Environment env = app.run(args).getEnvironment();

        String protocol = "http";
        String hostAddress = InetAddress.getLocalHost().getHostAddress();
        String serverPort = env.getProperty("server.port", "8080");
        String contextPath = env.getProperty("server.servlet.context-path", "/");

        log.info("\n----------------------------------------------------------\n\t" +
                        "应用 '{}' 启动成功!\n\t" +
                        "本地访问地址: \t\t{}://localhost:{}{}\n\t" +
                        "外部访问地址: \t\t{}://{}:{}{}\n\t" +
                        "环境: \t\t\t{}\n" +
                        "----------------------------------------------------------",
                env.getProperty("spring.application.name", "smart-education"),
                protocol, serverPort, contextPath,
                protocol, hostAddress, serverPort, contextPath,
                env.getActiveProfiles().length == 0 ? "default" : env.getActiveProfiles()[0]);
    }

    @PostConstruct
    void started() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        log.info("系统时区已设置为: Asia/Shanghai");
    }
}
