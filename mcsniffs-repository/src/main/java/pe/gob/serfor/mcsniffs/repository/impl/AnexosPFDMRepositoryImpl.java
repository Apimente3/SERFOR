package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.Anexo1PFDMEntity;
import pe.gob.serfor.mcsniffs.entity.AnexosPFDMResquestEntity;
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.AnexosPFDMRepository;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.google.common.io.Files;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTRow;

@Repository
public class AnexosPFDMRepositoryImpl implements AnexosPFDMRepository{
    /**
     * @autor: JaquelineDB [24-08-2021]
     * @modificado:
     * @descripción: {Repository de los anexos pfdm}
     *
     */
   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(AnexosPFDMRepositoryImpl.class);
    
    //@Autowired
    //private PostulacionPFDMRepository postulacion;


    /**
     * @autor: JaquelineDB [24-08-2021]
     * @modificado:
     * @descripción: {Generar el anexo 1}
     * @param:AnexosPFDMResquestEntity
     */
    @Override
    public ResultArchivoEntity generarAnexo1PFDM(AnexosPFDMResquestEntity filtro) {
        ResultArchivoEntity result = new ResultArchivoEntity();
        try {
            Anexo1PFDMEntity anexo3 = new Anexo1PFDMEntity();
            //ResultClassEntity<Anexo1PFDMEntity> anexo = postulacion.obtenerAnexo1PFDM(filtro);
            //anexo3 = anexo.getData();
            int salida = -1;
            InputStream inputStream = AnexosPFDMRepositoryImpl.class.getResourceAsStream("/PlantillaAnexo1PFDM.docx");

            XWPFDocument doc = new XWPFDocument(inputStream);
            SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
            Date date = new Date();

            XWPFTable table = doc.getTables().get(0);
            XWPFTableRow row2 = table.getRow(17);
            for (int i = 0; i < anexo3.getAreaCoordenadasUTM().size(); i++) {
                XWPFTableRow copiedRow = new XWPFTableRow((CTRow) row2.getCtRow().copy(), table);
                copiedRow.getTableCells().get(0).setText("SOME MODIFICATION HERE");
                table.addRow(copiedRow);
            }

            ByteArrayOutputStream b = new ByteArrayOutputStream();
            doc.write(b);
            doc.close();
            byte[] fileContent = b.toByteArray();
            result.setArchivo(fileContent);
            result.setNombeArchivo("Anexo3.docx");
            result.setContenTypeArchivo("application/octet-stream");
            result.setSuccess(true);
            result.setMessage("Se descargo el anexo 3.");
            Files.write(fileContent, new File("C:\\docs"));
            try (FileOutputStream fos = new FileOutputStream("C:\\docs")) {
                fos.write(fileContent);
                //fos.close(); There is no more need for this line since you had created the instance of "fos" inside the try. And this will automatically close the OutputStream
             }
            return result;
        } catch (Exception e) {
            log.error("AnexoPFDMRepositoryImpl - generarAnexo3"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return result;
        }
    }

}
