package pe.gob.serfor.mcsniffs.repository.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;
import pe.gob.serfor.mcsniffs.repository.FileServerRepository;
import pe.gob.serfor.mcsniffs.repository.util.FileServerConexion;

/**
 * @autor: Victor Matos [14-07-2021]
 * @modificado:
 * @descripción: {Repositorio cargar y descargar archivo del file server}
 *
 */

@Repository
public class FileServerRepositoryImpl implements FileServerRepository {

    private static final Logger log = LogManager.getLogger(FileServerRepositoryImpl.class);

    @Autowired
    private FileServerConexion fileServerConexion;

    //@Autowired
    //private ArchivoSolicitudAccesoRepository accesoRepository;

    //@Autowired
    //private ArchivoSolicitudRepository solicitudRepository;

    private static final String STRING_VACIO = "";
    private static final String SEPARADOR_ARCHIVO = ".";

    /**
     * @autor: Victor Matos [14-07-2021]
     * @modificado:
     * @descripción: {Transfiere el archivo al file server}
     * @param: Un archivo tipo MultipartFile que contiene el archivo cargado.
     */
    @Override
    public String insertarArchivoSolicitudAcceso(MultipartFile file) {
        log.info("FileServer - insertarArchivoSolicitud", "Inicio insertarArchivoSolicitud");
        try {
            log.info("FileServerRepositoryImpl", "Proceso realizado correctamente");
            return fileServerConexion.uploadFile(file);
        } catch (Exception e) {
            log.error("FileServerRepositoryImpl - insertarArchivoSolicitudAcceso"+"Ocurrió un error :" + e.getMessage());

        }
        return STRING_VACIO;
    }

    @Override
    public String insertarArchivoSolicitud(MultipartFile file) {
        log.info("FileServerRepositoryImpl - insertarArchivoSolicitud", "Inicio insertarArchivoSolicitud");
        try {
            log.info("FileServerRepositoryImpl - insertarArchivoSolicitud", "Proceso realizado correctamente");
            return fileServerConexion.uploadFile(file);
        } catch (Exception e) {
            log.error("FileServerRepositoryImpl - insertarArchivoSolicitud"+"Ocurrió un error :" + e.getMessage());
        }
        return STRING_VACIO;
    }


}