package VirtualScrollLibrary;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;
import java.io.FileOutputStream;
import java.io.File;

public class FileProcessor {

    private static final String DOWNLOADS_DIR = determineDir("downloads");
    private static final String UPLOADS_DIR = determineDir("uploads") + "/";

    public static Scroll processScroll(String filePath, String scrollName, int uploaderID) {
        filePath = UPLOADS_DIR + filePath;
        System.out.println("Reading file from: " + filePath);
        try {
            byte[] data = Files.readAllBytes(Paths.get(filePath));
            Scroll scroll = new Scroll(scrollName, uploaderID, data);
            return scroll;
        } catch (IOException e) {
            System.out.println("File cannot be read. Try updating permissions.");
            System.out.println("Also make sure the file is located at resources/uploads/"+filePath);
            return null;
        }
    }



    public static String determineDir(String dirName) {
        File rootPath = new File("app/src/main/resources/" + dirName);
        if (rootPath.exists()) {
            return "app/src/main/resources/" + dirName;
        }
        
        return "src/main/resources/" + dirName;
    }

    public static byte[] getScrollContents(String filePath) {
        filePath = UPLOADS_DIR + filePath;
        System.out.println("Reading file from: " + filePath);
        try {
            byte[] data = Files.readAllBytes(Paths.get(filePath));
            return data;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void createScroll(String scrollName, byte[] contents) {
        try {
            File dir = new File(DOWNLOADS_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File file = new File(dir, scrollName + ".txt");

            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                outputStream.write(contents);
                System.out.println("Scroll file " + scrollName + " created successfully at: " 
                                   + file.getAbsolutePath());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
