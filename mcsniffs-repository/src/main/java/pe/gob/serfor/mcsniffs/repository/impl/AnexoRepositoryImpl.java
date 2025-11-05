package pe.gob.serfor.mcsniffs.repository.impl;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import com.google.gson.Gson;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.entity.AdjuntoRequestEntity;
import pe.gob.serfor.mcsniffs.entity.Anexo1Entity;
import pe.gob.serfor.mcsniffs.entity.Anexo2Entity;
import pe.gob.serfor.mcsniffs.entity.Anexo3Entity;
import pe.gob.serfor.mcsniffs.entity.AnexoRequestEntity;
import pe.gob.serfor.mcsniffs.entity.DocumentoAdjuntoEntity;
import pe.gob.serfor.mcsniffs.entity.EliminarDocAdjuntoEntity;
import pe.gob.serfor.mcsniffs.entity.GeneralAnexoEntity;
import pe.gob.serfor.mcsniffs.entity.PGMFArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.PersonaDto;
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.UsuarioSolicitanteEntity;
import pe.gob.serfor.mcsniffs.entity.ValidarDocumentoEntity;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.DepartamentoEntity;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.DistritoEntity;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.ProvinciaEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.DocumentoAdjunto.DocumentoAdjuntoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.DocumentoAdjunto.ValidarAnexoDto;
import pe.gob.serfor.mcsniffs.repository.AnexoRepository;
import pe.gob.serfor.mcsniffs.repository.util.FileServerConexion;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;
//

@Repository
public class AnexoRepositoryImpl extends JdbcDaoSupport implements AnexoRepository {
    /**
     * @autor: JaquelineDB [17-06-2021]
     * @modificado:
     * @descripción: {Servicio donde se generan los anexos}
     *
     */
    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(AnexoRepositoryImpl.class);

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private FileServerConexion fileCn;


    @Override
    public ResultClassEntity<PersonaDto> obtenerUsuario(PersonaDto obj) {
        ResultClassEntity<PersonaDto> result = new ResultClassEntity<PersonaDto>();
        try {
            StoredProcedureQuery sp = em.createStoredProcedureQuery("dbo.pa_Persona_Listar");
            sp.registerStoredProcedureParameter("idUsuario", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idRepLegal", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idPersona", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(sp);
            sp.setParameter("idUsuario", obj.getIdUsuario());
            sp.setParameter("idRepLegal", obj.getIdRepLegal());
            sp.setParameter("idPersona", obj.getIdPersona());
            sp.execute();

            PersonaDto c = null;
            List<Object[]> spResult = sp.getResultList();
                for (Object[] row : spResult) {
                    c = new PersonaDto();
                    c.setIdPersona((Integer) row[0]);
                    c.setNombre((String) row[1]);
                    c.setApellidoMaterno((String) row[2]);
                    c.setApellidoPaterno((String) row[3]);
                    c.setTelefono((String) row[4]);
                    c.setCodTipoPersona((String) row[5]);
                    c.setCodTipoActor((String) row[6]);
                    c.setIdDistrito((String) row[7]);
                    c.setCodTipoCncc((String) row[8]);
                    c.setCodTipoDoc((String) row[9]);
                    c.setNumeroDocumento((String) row[10]);
                    c.setEmail((String) row[11]);
                    c.setEsRepLegal((char) row[12]);
                    c.setIdRepLegal((Integer) row[13]);
                    c.setRazonSocial((String) row[14]);
                    c.setIdSolicitudAcceso((Integer) row[15]);
                    c.setIdUsuario((Integer) row[16]);
                    c.setDireccion((String) row[17]);
                    c.setCodIrena((String) row[18]);
                    c.setIdTipoRegente((Integer) row[19]);
                    c.setCodEvalSolic((String) row[20]);
                    c.setCodEvalEmpresa((String) row[21]);
                }
            
            result.setData(c);
            result.setSuccess(true);
            result.setMessage("Se obtuvo el postulante correctamente.");
            return result;
        } catch (Exception e) {
            log.error("AnexoRepositoryImpl - obtenerUsuario"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return result;
        }
    }
}
