package com.example.jspservletbasics;

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getProperty("app.port", System.getenv().getOrDefault("PORT", "8080")));

        Path projectRoot = Paths.get("").toAbsolutePath();
        Path webAppDir = projectRoot.resolve("src/main/webapp");
        Path classesDir = projectRoot.resolve("target/classes");
        Path tomcatBaseDir = projectRoot.resolve("target/tomcat");

        Files.createDirectories(tomcatBaseDir);

        if (!Files.exists(webAppDir)) {
            throw new IllegalStateException("Web application directory not found: " + webAppDir);
        }

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.setBaseDir(tomcatBaseDir.toString());
        tomcat.getConnector();

        Context context = tomcat.addWebapp("", webAppDir.toString());
        context.setParentClassLoader(Main.class.getClassLoader());

        WebResourceRoot resources = context.getResources();
        if (resources == null) {
            resources = new StandardRoot(context);
            context.setResources(resources);
        }

        if (Files.exists(classesDir)) {
            resources.addPreResources(new DirResourceSet(resources, "/WEB-INF/classes", classesDir.toString(), "/"));
        }

        tomcat.start();

        System.out.println("JSP/Servlet CRUD app started at http://localhost:" + port);
        System.out.println("Press Ctrl+C to stop the server.");

        tomcat.getServer().await();
    }
}

