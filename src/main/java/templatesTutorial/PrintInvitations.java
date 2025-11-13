package templatesTutorial;

import java.beans.XMLDecoder;
import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.apache.velocity.VelocityContext;
import org.apache.velocity.Template;
import org.apache.velocity.app.VelocityEngine;

public class PrintInvitations {

    public static void main(String[] args) {
        List<Person> people = readPeople("friends.xml");
        writeInvitations(people, Paths.get("invitations.txt"));
    }

    private static List<Person> readPeople(String fileName) {
        try (XMLDecoder decoder = new XMLDecoder(
                new BufferedInputStream(new FileInputStream(fileName)))) {
            @SuppressWarnings("unchecked")
            List<Person> people = (List<Person>) decoder.readObject();
            return people;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read people from " + fileName, e);
        }
    }

    private static void writeInvitations(List<Person> people, Path outputFile) {
        VelocityEngine engine = new VelocityEngine();
        engine.setProperty("resource.loader", "file,class");
        engine.setProperty("file.resource.loader.path", "resources");
        engine.setProperty("class.resource.loader.class",
                "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");

        engine.init();

        // 加载模板文件
        Template template = engine.getTemplate("sample.vm", "UTF-8");

        try (BufferedWriter writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
            for (Person person : people) {
                VelocityContext context = new VelocityContext();
                context.put("person", person);
                context.put("myName", "me");

                StringWriter sw = new StringWriter();
                template.merge(context, sw);

                writer.write(sw.toString());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to write invitations to " + outputFile, e);
        }
    }
}
