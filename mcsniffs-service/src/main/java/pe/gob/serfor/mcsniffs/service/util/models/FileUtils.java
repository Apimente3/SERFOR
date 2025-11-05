package pe.gob.serfor.mcsniffs.service.util.models;


import java.io.*;

public class FileUtils {

    public static byte[] encodeFileToBase64Binary(String fileName) throws IOException {
        File file = new File(fileName);
        return loadFile(file);
    }

    public static byte[] loadFile(File file) throws IOException {
        InputStream is = new FileInputStream(file);

        long length = file.length();
        byte[] bytes = new byte[(int) length];

        int offset = 0;
        int numRead;
        while (offset < bytes.length
                && (numRead = is.read(bytes, offset, bytes.length - offset)) >= 0) {
            offset += numRead;
        }

        if (offset < bytes.length) {
            throw new IOException("Could not completely read file " + file.getName());
        }

        is.close();
        return bytes;
    }
}
