package pe.gob.serfor.mcsniffs.repository.util;

import jcifs.smb.*;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;
import pe.gob.serfor.mcsniffs.dto.coreCentral.EspecieForestalDto;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.EspecieForestalEntity;

import java.io.*;
import java.net.MalformedURLException;
import java.net.UnknownHostException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @autor: Victor Matos [14-07-2021]
 * @modificado:
 * @descripción: {Repositorio generico cargar y descargar archivo del file
 *               server}
 *
 */

@Repository
public class FileServerConexion {

    @Value("${smb.file.server.username}")
    private String fileServerUserName;

    @Value("${smb.file.server.password}")
    private String fileServerPassword;

    @Value("${smb.file.server.host}")
    private String fileServerHost;

    @Value("${smb.file.server.path}")
    private String fileServerPath;

    private static final String SEPARADOR_ARCHIVO = ".";
    private static final String FORMATO_FECHA_HORA = "_dd-MM-yyyy_HHmmss";
    private static final String STRING_VACIO = "";

    private static final Logger log = LogManager.getLogger(FileServerConexion.class);

    /**
     * @autor: Victor Matos [14-07-2021]
     * @modificado:
     * @descripción: {Transfiere el archivo al file server}
     * @param: Un archivo tipo MultipartFile que contiene el archivo cargado.
     */
    public String uploadFile(MultipartFile multipartFile) {
        System.out.println("CRED: "+fileServerHost+"/"+fileServerUserName+"/"+fileServerPassword);
        log.info("FileServer - uploadFile : \n" + multipartFile.getOriginalFilename());
        log.info("FileServer - host : \n" + fileServerHost);
        log.info("FileServer - username : \n" + fileServerUserName);
        log.info("FileServer - password : \n" + fileServerPassword);
        log.info("FileServer - path : \n" + fileServerPath);
        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            String nombreNuevo = getFileName(multipartFile.getOriginalFilename());
            NtlmPasswordAuthentication auth = new NtlmPasswordAuthentication(fileServerHost, fileServerUserName,
                    fileServerPassword);
            SmbFile smbfile = new SmbFile(fileServerPath, nombreNuevo, auth);
            inputStream = new BufferedInputStream(multipartFile.getInputStream());
            outputStream = new BufferedOutputStream(new SmbFileOutputStream(smbfile));
            FileCopyUtils.copy(inputStream, outputStream);
            log.info("FileServerConexion - insertarArchivo \n" + "Proceso realizado correctamente");
            return nombreNuevo;
        } catch (SmbException e) {
            log.error("FileServerConexion - insertarArchivo \n" + "Ocurrió un error de conexion en: " + e.getMessage());
        } catch (MalformedURLException e) {
            log.error("FileServerConexion - insertarArchivo \n" + "Ocurrió un error de ruta del archivo en: " + e.getMessage());
        } catch (UnknownHostException e) {
            log.error("FileServerConexion - insertarArchivo \n" + "Ocurrió un error al conectarse al servidor en: "
                    + e.getMessage());
        } catch (IOException e) {
            log.error(
                    "FileServerConexion - insertarArchivo \n" + "Ocurrió un error al transferir archivo en: " + e.getMessage());
        } finally {
            closeStreanm(inputStream, outputStream);
        }
        return STRING_VACIO;
    }



    public String uploadFile(MultipartFile multipartFile, String path) {
        log.info("FileServer - uploadFile : \n" + multipartFile.getOriginalFilename());
        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            String nombreNuevo = getFileName(multipartFile.getOriginalFilename());
            NtlmPasswordAuthentication auth = new NtlmPasswordAuthentication(fileServerHost, fileServerUserName,
                    fileServerPassword);
            SmbFile smbfile = new SmbFile(fileServerPath+path, nombreNuevo, auth);
            inputStream = new BufferedInputStream(multipartFile.getInputStream());
            outputStream = new BufferedOutputStream(new SmbFileOutputStream(smbfile));
            FileCopyUtils.copy(inputStream, outputStream);
            log.info("FileServerConexion - insertarArchivo \n" + "Proceso realizado correctamente");
            return nombreNuevo;
        } catch (SmbException e) {
            log.error("FileServerConexion - insertarArchivo \n" + "Ocurrió un error de conexion en: " + e.getMessage());
        } catch (MalformedURLException e) {
            log.error("FileServerConexion - insertarArchivo \n" + "Ocurrió un error de ruta del archivo en: " + e.getMessage());
        } catch (UnknownHostException e) {
            log.error("FileServerConexion - insertarArchivo \n" + "Ocurrió un error al conectarse al servidor en: "
                    + e.getMessage());
        } catch (IOException e) {
            log.error(
                    "FileServerConexion - insertarArchivo \n" + "Ocurrió un error al transferir archivo en: " + e.getMessage());
        } finally {
            closeStreanm(inputStream, outputStream);
        }
        return STRING_VACIO;
    }

    /**
     * @autor: Abner Valdez [25-04-2022]
     * @modificado:
     * @descripción: {Transfiere el archivo al file server para un file Sqlite}
     * @param: Un archivo tipo MultipartFile que contiene el archivo cargado .
     */
    public String uploadFileDBSqlite(MultipartFile multipartFile) {
        log.info("FileServerConexion - uploadFileDBSqlite : \n" + multipartFile.getOriginalFilename());
        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            String nombreNuevo = "ArchivoSqlite";
            NtlmPasswordAuthentication auth = new NtlmPasswordAuthentication(fileServerHost, fileServerUserName,
                    fileServerPassword);
            SmbFile smbfile = new SmbFile(fileServerPath, nombreNuevo, auth);
            inputStream = new BufferedInputStream(multipartFile.getInputStream());
            outputStream = new BufferedOutputStream(new SmbFileOutputStream(smbfile));
            FileCopyUtils.copy(inputStream, outputStream);
            log.info("FileServerConexion - uploadFileDBSqlite \n" + "Proceso realizado correctamente");
            return nombreNuevo;
        } catch (SmbException e) {
            log.error("FileServerConexion - uploadFileDBSqlite \n" + "Ocurrió un error de conexion en: " + e.getMessage());
        } catch (MalformedURLException e) {
            log.error("FileServerConexion - uploadFileDBSqlite \n" + "Ocurrió un error de ruta del archivo en: " + e.getMessage());
        } catch (UnknownHostException e) {
            log.error("FileServerConexion - uploadFileDBSqlite \n" + "Ocurrió un error al conectarse al servidor en: "
                    + e.getMessage());
        } catch (IOException e) {
            log.error(
                    "FileServerConexion - uploadFileDBSqlite \n" + "Ocurrió un error al transferir archivo en: " + e.getMessage());
        } finally {
            closeStreanm(inputStream, outputStream);
        }
        return STRING_VACIO;
    }

    /**
     * @autor: Victor Matos [14-07-2021]
     * @modificado:
     * @descripción: {Descarga el archivo del file server a la aplicacion}
     * @param: Nombre de archivo con su extension.
     * @return
     */
    public byte[] loadFileAsResource(String fileName) throws IOException {
        InputStream inputStream = null;
        OutputStream outputStream = null;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bytes = null;
        try {
            NtlmPasswordAuthentication auth = new NtlmPasswordAuthentication(fileServerHost, fileServerUserName,
                    fileServerPassword);
            SmbFile smbfile = new SmbFile(fileServerPath, fileName, auth);
            inputStream = new BufferedInputStream(new SmbFileInputStream(smbfile));
            outputStream = new BufferedOutputStream(byteArrayOutputStream);
            bytes = IOUtils.toByteArray(inputStream);

            return bytes;
        } catch (SmbException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error de conexion en: "+ e.getMessage());
        } catch (MalformedURLException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error de ruta del archivo en: ",
                    e.getMessage());
        } catch (UnknownHostException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error al conectarse al servidor en: ",
                    e.getMessage());
        } catch (IOException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error al transferir archivo en: ",
                    e.getMessage());
        } finally {
            closeStreanm(inputStream, outputStream);
        }
        return bytes;
    }

    public byte[] loadFileAsResourceInventario(String fileName, List<EspecieForestalDto> data) throws IOException {
        InputStream inputStream = null;
        OutputStream outputStream = null;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bytes = null;

        try {
            NtlmPasswordAuthentication auth = new NtlmPasswordAuthentication(fileServerHost, fileServerUserName,
                    fileServerPassword);
            SmbFile smbfile = new SmbFile(fileServerPath, fileName, auth);
            inputStream = new BufferedInputStream(new SmbFileInputStream(smbfile));
            outputStream = new BufferedOutputStream(byteArrayOutputStream);
            bytes = IOUtils.toByteArray(inputStream);

            if(data.get(0).getEspecie()!=null){
                Path path = Files.createTempFile("templateInventario", ".xlsx");
                FileOutputStream fileOutputStream = new FileOutputStream(path.toString());
                InputStream fis = new ByteArrayInputStream(bytes);
                List<LinkedHashMap<String, String>> valoresExcel = new ArrayList<>();
                //Objeto que tendra el libro de Excel
                XSSFWorkbook workbook = new XSSFWorkbook(fis);
                CellStyle _TextCellStyle = workbook.createCellStyle();
                _TextCellStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("@"));
                /*
                 * Obtenemos la primera pestaña a la que se quiera procesar indicando el indice.
                 * Una vez obtenida la hoja excel con las filas que se quieren leer obtenemos el iterator
                 * que nos permite recorrer cada una de las filas que contie ne.
                 */
                XSSFSheet sheet = workbook.getSheetAt(1);
                Integer headerLength=8;

                AtomicInteger rowCount2 = new AtomicInteger(1);
                for (EspecieForestalDto dto : data) {
                    Row row2 = sheet.createRow(rowCount2.getAndIncrement());
                    for (int j = 0; j < headerLength; j++) {
                        sheet.setDefaultColumnStyle(j,_TextCellStyle);
                        Cell cell = row2.createCell(j);
                        cell.setCellValue(evaluateTemplateEspecies(j, dto));
                      //  sheet.autoSizeColumn(j);
                    }
                }

                workbook.write(fileOutputStream);
                bytes = encodeFileToBase64Binary(path.toString());
            }


            return bytes;
        } catch (SmbException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error de conexion en: "+ e.getMessage());
        } catch (MalformedURLException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error de ruta del archivo en: ",
                    e.getMessage());
        } catch (UnknownHostException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error al conectarse al servidor en: ",
                    e.getMessage());
        } catch (IOException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error al transferir archivo en: ",
                    e.getMessage());
        } finally {
            closeStreanm(inputStream, outputStream);
        }
        return bytes;
    }

    public byte[] loadFileAsResource2(byte[] bytes,String fileName, List<EspecieForestalDto> data) throws IOException {
        InputStream inputStream = null;
        OutputStream outputStream = null;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

       /* try {
            NtlmPasswordAuthentication auth = new NtlmPasswordAuthentication(fileServerHost, fileServerUserName,
                    fileServerPassword);
            SmbFile smbfile = new SmbFile(fileServerPath, fileName, auth);
            inputStream = new BufferedInputStream(new SmbFileInputStream(smbfile));
            outputStream = new BufferedOutputStream(byteArrayOutputStream);
            bytes = IOUtils.toByteArray(inputStream);
*/

        Path path = Files.createTempFile("templateInventario", ".xlsx");
        FileOutputStream fileOutputStream = new FileOutputStream(path.toString());
        InputStream fis = new ByteArrayInputStream(bytes);
        List<LinkedHashMap<String, String>> valoresExcel = new ArrayList<>();

        try {
            //Objeto que tendra el libro de Excel
            XSSFWorkbook workbook = new XSSFWorkbook(fis);
            CellStyle _TextCellStyle = workbook.createCellStyle();
            _TextCellStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("@"));
            /*
             * Obtenemos la primera pestaña a la que se quiera procesar indicando el indice.
             * Una vez obtenida la hoja excel con las filas que se quieren leer obtenemos el iterator
             * que nos permite recorrer cada una de las filas que contiene.
             */
            XSSFSheet sheet = workbook.getSheetAt(1);
            Iterator<Row> rowIterator = sheet.iterator();
            Row row;
            Integer headerLength=8;
            while (rowIterator.hasNext()) {
                row = rowIterator.next();
            }

            AtomicInteger rowCount2 = new AtomicInteger(1);
            for (EspecieForestalDto dto : data) {

                Row row2 = sheet.createRow(rowCount2.getAndIncrement());
                for (int j = 0; j < headerLength; j++) {
                    sheet.setDefaultColumnStyle(j,_TextCellStyle);
                    Cell cell = row2.createCell(j);
                    cell.setCellValue(evaluateTemplateEspecies(j, dto));
                    sheet.autoSizeColumn(j);
                }
            }

            workbook.write(fileOutputStream);
            bytes = encodeFileToBase64Binary(path.toString());
            return bytes;
        }catch (Exception e){
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error de conexion en: "+ e.getMessage());
        }

       /* } catch (SmbException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error de conexion en: "+ e.getMessage());
        } catch (MalformedURLException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error de ruta del archivo en: ",
                    e.getMessage());
        } catch (UnknownHostException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error al conectarse al servidor en: ",
                    e.getMessage());
        } catch (IOException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error al transferir archivo en: ",
                    e.getMessage());
        } finally {
            closeStreanm(inputStream, outputStream);
        }*/
        return bytes;
    }

    private String evaluateTemplateEspecies(Integer indice, EspecieForestalDto dto){
        switch (indice){
            case 0:
                return dto.getEspecie();
            case 1:
                return dto.getNombreCientifico();
            case 2:
                return dto.getIdEspecie()==null  ?"0":String.valueOf(dto.getIdEspecie());
            case 3:
                return dto.getNombreComun()==null || dto.getNombreComun().isEmpty() ?"Aún no disponible":dto.getNombreComun();
            case 4:
                return dto.getIdNombreComun()==null ?"0":String.valueOf(dto.getIdNombreComun());
            case 5:
                return dto.getFamilia();
            case 6:
                return String.valueOf(dto.getDmc());
            case 7:
                return String.valueOf(dto.getNombrecomercial());
            default:
                return "";
        }
    }


    /**
     * @autor: Victor Matos [14-07-2021]
     * @modificado:
     * @descripción: {Descarga el archivo del file server a la aplicacion}
     * @param: Nombre de archivo con su extension.
     * @return
     */
    public InputStream loadFileAsInputStream(String fileName) {
        InputStream inputStream = null;
        OutputStream outputStream = null;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bytes = null;
        System.out.println(fileServerHost+"/-/"+fileServerUserName+"/-/"+fileServerPassword+"/-/"+fileServerPath);
        log.error("descargar Archivo "+ fileServerHost+"/-/"+fileServerUserName+"/-/"+fileServerPassword+"/-/"+fileServerPath);
        try {
            NtlmPasswordAuthentication auth = new NtlmPasswordAuthentication(fileServerHost, fileServerUserName,
                    fileServerPassword);
            SmbFile smbfile = new SmbFile(fileServerPath, fileName, auth);
            System.out.println("SMBFILE: : "+smbfile);
            log.error("SMBFILE: "+ smbfile);
            inputStream = new BufferedInputStream(new SmbFileInputStream(smbfile));
            System.out.println("INPUTSTREAM: "+inputStream);
            log.error("SMBFILE: "+ inputStream);
            outputStream = new BufferedOutputStream(byteArrayOutputStream);
            bytes = IOUtils.toByteArray(inputStream);
            return inputStream;
        } catch (SmbException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error de conexion en: "+ e.getMessage());
        } catch (MalformedURLException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error de ruta del archivo en: ",
                    e.getMessage());
        } catch (UnknownHostException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error al conectarse al servidor en: ",
                    e.getMessage());
        } catch (IOException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error al transferir archivo en: ",
                    e.getMessage());
        } finally {
            closeStreanm(inputStream, outputStream);
        }
        return inputStream;
    }

    public byte[] loadFileAsResource(String fileName, String path) {
        InputStream inputStream = null;
        OutputStream outputStream = null;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bytes = null;
        try {
            NtlmPasswordAuthentication auth = new NtlmPasswordAuthentication(fileServerHost, fileServerUserName,
                    fileServerPassword);
            SmbFile smbfile = new SmbFile(path, fileName, auth);
            inputStream = new BufferedInputStream(new SmbFileInputStream(smbfile));
            outputStream = new BufferedOutputStream(byteArrayOutputStream);
            bytes = IOUtils.toByteArray(inputStream);
            return bytes;
        } catch (SmbException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error de conexion en: "+ e.getMessage());
        } catch (MalformedURLException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error de ruta del archivo en: ",
                    e.getMessage());
        } catch (UnknownHostException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error al conectarse al servidor en: ",
                    e.getMessage());
        } catch (IOException e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error al transferir archivo en: ",
                    e.getMessage());
        } finally {
            closeStreanm(inputStream, outputStream);
        }
        return bytes;
    }

    /**
     * @autor: Abner Valdez [25-04-2022]
     * @modificado:
     * @descripción: {Descarga el archivo del file server para leer}
     * @param: Nombre de archivo con su extension.
     * @return
     */
    public String loadFileAsResourceDbSqlite(String fileName) {
        InputStream inputStream = null;
        OutputStream outputStream = null;
        String path = null;
        String location = null;
        try {
            NtlmPasswordAuthentication auth = new NtlmPasswordAuthentication(fileServerHost, fileServerUserName,
                    fileServerPassword);
            SmbFile smbFile = new SmbFile(fileServerPath, fileName, auth);
            location = System.getProperty("user.dir") + smbFile.getName();
            SmbFile destinationFolder = new SmbFile(location);

            smbFile.copyTo(destinationFolder);
            path = destinationFolder.getPath();
            return path;
        } catch (Exception e) {
            log.error("uploadFileDBSqlite - loadFileAsResource \n" + "Ocurrió un error al transferir archivo en: ",
                    e.getMessage());
        } finally {
            closeStreanm(inputStream, outputStream);
        }
        return path;
    }
    public String saveLocalTemp(MultipartFile file){
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ddMMyyyy-HHmmss-");
        String fileName =  System.getProperty("java.io.tmpdir")+"/"+dtf.format(LocalDateTime.now())+"SqliteJavaDB.db";
        log.info("uploadFileDBSqlite - fileName" + fileName);
        File fileServer = new File(fileName);
        String path = null;
        try {
            fileServer.delete();
            File convFile = new File(fileName);
            file.transferTo(convFile);
            path = convFile.toPath().toString();

            log.info("uploadFileDBSqlite - path" + path);
            Constantes.PATH = path;
        } catch (IllegalStateException | IOException e) {
            e.printStackTrace();
            log.error("uploadFileDBSqlite - path error" + e.getMessage());

        }
        return path;
    }

    private String getFileName(String fullFileName) {
        SimpleDateFormat formatter = new SimpleDateFormat(FORMATO_FECHA_HORA);
        Date date = new Date();
        if (Objects.nonNull(fullFileName)) {
            String newFileName = FilenameUtils.getBaseName(fullFileName)
                    .concat(formatter.format(date))
                    .concat(SEPARADOR_ARCHIVO)
                    .concat(FilenameUtils.getExtension(fullFileName));
            return newFileName;
        }
        return STRING_VACIO;
    }

    private void closeStreanm(InputStream in, OutputStream out) {
        try {
            if (in != null) {
                in.close();
            }
            if (out != null) {
                out.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
            log.error("uploadFileDBSqlite - closeStreanm \n" + "Ocurrió un error: "+ e.getMessage());
        }
    }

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
