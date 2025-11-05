package pe.gob.serfor.mcsniffs.repository.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;
import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;
import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.support.JdbcDaoSupport;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.repository.PGMFAbreviadoRepository;
import pe.gob.serfor.mcsniffs.repository.util.File_Util;
import pe.gob.serfor.mcsniffs.repository.util.SpUtil;

@Repository
public class PGMFAbreviadoRepositoryImpl extends JdbcDaoSupport implements PGMFAbreviadoRepository {
    /**
     * @autor: JaquelineDB [27-07-2021]
     * @modificado:
     * @descripción: {Servicio donde se generan los anexos}
     *
     */
    @Autowired
    @Qualifier("dataSourceBDMCSNIFFS")
    DataSource dataSource;

    @PersistenceContext
    private EntityManager em;

    @PostConstruct
    private void initialize(){
        setDataSource(dataSource);
    }

   private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(PGMFAbreviadoRepositoryImpl.class);

    /**
     * @autor: Miguel F. [31-07-2021]
     * @modificado:
     * @descripción: {obtener anexo1 PGMF}
     *
     */
    @Override
    public ResultClassEntity<List<OrdenamientoDetalleEntity>> protecionVigilanciaObtener(OrdenamientoDetalleEntity param) {
        return null;
    }

    /**
     * @autor: Miguel F. [28-07-2021]
     * @modificado:
     * @descripción: {carga masiva - protecion vigilancia (H05)}
     *
     */
    @Override
    public ResultClassEntity<String> protecionVigilanciaArchivo (MultipartFile file, OrdenamientoDetalleEntity params) throws Exception {
        
        ResultClassEntity<String> result = new ResultClassEntity<>();
        try {
            String text_resulr = ""; 

        for(Integer i=0; i<4; i++){
            Integer int_sheet  = i ;     
            File_Util fl = new File_Util();
            XSSFWorkbook workbook = fl.getWorkBook(file); //new XSSFWorkbook(file_stream); 
            //Create a blank sheet
            XSSFSheet sheet = workbook.getSheetAt(int_sheet);

            int countRow = 0; 
            if(int_sheet == 0)  params.setCodigoTipoDetalle("ORDUBI");
            if(int_sheet == 1)  params.setCodigoTipoDetalle("ORDSEN");
            if(int_sheet == 2)  params.setCodigoTipoDetalle("ORDEMALI");
            if(int_sheet == 3)  params.setCodigoTipoDetalle("ORVIGUMF");
            eliminarOrdenamientoDetalle(params);
            for(Row rowx : sheet) {    
                countRow++; 
                OrdenamientoDetalleEntity temp = new OrdenamientoDetalleEntity();
                temp.setIdPlanManejo(params.getIdPlanManejo());
                temp.setCodigoTipoDetalle(params.getCodigoTipoDetalle());
                temp.setIdUsuarioRegistro(params.getIdUsuarioRegistro());
                
                Integer countCell = 0; 
                for(Cell cell : rowx) {              
                    countCell++;
                    
                    FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
                    DataFormatter formatter = new DataFormatter();
                    if(int_sheet == 0){
                        if( countCell == 1  ){
                            temp.setVertice(formatter.formatCellValue(cell, evaluator));
                        }
                        if( countCell == 2  ){
                            temp.setCoordenadas(formatter.formatCellValue(cell, evaluator));
                        }
                        if( countCell == 3  ){
                            temp.setMaterial(formatter.formatCellValue(cell, evaluator));
                        }
                        if( countCell == 4  ){
                            temp.setObservacion(formatter.formatCellValue(cell, evaluator));
                        }
                    }
                    if(int_sheet == 1){
                        if( countCell == 1  ){
                            temp.setLugar(formatter.formatCellValue(cell, evaluator));
                        }
                        if( countCell == 2  ){
                            temp.setCoordenadas(formatter.formatCellValue(cell, evaluator));
                        }
                        if( countCell == 3  ){
                            temp.setMaterial(formatter.formatCellValue(cell, evaluator));
                        }
                        if( countCell == 4  ){
                            temp.setObservacion(formatter.formatCellValue(cell, evaluator));
                        }
                    }
                    if(int_sheet == 2){
                        if( countCell == 1  ){
                            temp.setSectorLindero(formatter.formatCellValue(cell, evaluator));
                        }
                        if( countCell == 2  ){
                            temp.setRiesgoIdentificado(formatter.formatCellValue(cell, evaluator));
                        }
                        if( countCell == 3  ){
                            temp.setLongitudLindero(formatter.formatCellValue(cell, evaluator));
                        }
                    }
                    if(int_sheet == 3){
                        if( countCell == 1  ){
                            temp.setIdRiesgoVulnerabilidad(formatter.formatCellValue(cell, evaluator));
                        }
                        if( countCell == 2  ){
                            temp.setActividadVigilancia(formatter.formatCellValue(cell, evaluator));
                        }
                        if( countCell == 3  ){
                            temp.setInfraestructuraPersonalReq(formatter.formatCellValue(cell, evaluator));
                        }
                    }
                }
                if(countRow > 1){
                  Boolean insert =  insertarOrdenamientoDetalle(temp);
                  if(insert == true){
                    text_resulr += "Fila "+ countRow +" registrado correctamente-";
                  }
                  else{
                    text_resulr += "Fila "+ countRow +" Ocurrió un error al registar-";
                  }
                }
            }
        }
        result.setSuccess(true);
        result.setData(text_resulr);
        } catch (Exception e) {
            log.error("PGMFAbreviadoRepositoryImpl - protecionVigilanciaArchivo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setData(null);
            result.setMessage("Ocurrió un error.");
        }
        return result;
    }

    private Boolean insertarOrdenamientoDetalle(OrdenamientoDetalleEntity obj){
        return null;
    }

    private Boolean eliminarOrdenamientoDetalle(OrdenamientoDetalleEntity obj){
       
        return null;
    }

     /**
     * @autor: Miguel F. [21-07-2021]
     * @modificado:
     * @descripción: {obtener anexo15 PGMF}
     *
     */
    @Override
    public ResultClassEntity<List<CronogramaActividadDetalleEntity>> cronogramaActividadDetalle_ListarDetalle (CronogramaActividadDetalleEntity param) {

        ResultClassEntity<List< CronogramaActividadDetalleEntity>> result = new ResultClassEntity<>();
        List< CronogramaActividadDetalleEntity> lista = new ArrayList<CronogramaActividadDetalleEntity>();
            
    
        try {

            StoredProcedureQuery sp = em.createStoredProcedureQuery("dbo.pa_CronogramaActividadDetalle_ListarDetalle");
            sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(sp);
            sp.setParameter("idPlanManejo", param.getIdPlanManejo());
            sp.execute();

            List<Object[]> spResult_ = sp.getResultList();
            if (!spResult_.isEmpty()) {
                for (Object[] row_ : spResult_) {

                    CronogramaActividadDetalleEntity obj = new CronogramaActividadDetalleEntity();
                    obj.setIdCronActividad((Integer) row_[1]);
                    obj.setActividad((String) row_[2]);

                    List<Boolean> checksMeses = new ArrayList<>();
                    List<Boolean> checksAnios = new ArrayList<>();
                    for(Integer i = 4; i<16; i++){
                        Boolean check = ((Integer) row_[i]==1);
                        checksMeses.add(check);
                    }
                    for(Integer i = 16; i<36; i++){
                        try{
                            Boolean check = ((Integer) row_[i]==1);
                            checksAnios.add(check);
                        }catch(Exception e){}

                    }
                    obj.setMeses(checksMeses);
                    obj.setAnios(checksAnios);
                    lista.add(obj);


                }
            }

            result.setData(lista);
            result.setSuccess(true);
            result.setMessage("Organización manejo (Objetivo 11)");
            
        } catch (Exception e) {
            log.error("PGMFAbreviadoRepositoryImpl - cronogramaActividadDetalle_ListarDetalle"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            
        }
        return result;
    }

    /**
     * @autor: Miguel F. [21-07-2021]
     * @modificado:
     * @descripción: {obtener anexo15 PGMF}
     *
     */
    @Override
    public ResultClassEntity<Boolean> cronogramaActividadDetalleRegistar (CronogramaActividadDetalleEntity filtro) {
        return null;
    }

    /**
     * @autor: Miguel F. [21-07-2021]
     * @modificado:
     * @descripción: {obtener anexo15 PGMF}
     *
     */
    @Override
    public ResultClassEntity<Boolean> cronogramaActividadEliminar (CronogramaActividadEntity filtro) {

        ResultClassEntity<Boolean> result = new ResultClassEntity<>();
        try {

            StoredProcedureQuery sp = em.createStoredProcedureQuery("dbo.pa_CronogramaActividad_Eliminar");
            sp.registerStoredProcedureParameter("idCronActividad", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(sp);
            sp.setParameter("idCronActividad", filtro.getIdCronogramaActividad());
            sp.setParameter("idUsuarioElimina", filtro.getIdUsuarioElimina());
            sp.execute();

            result.setData(true);
            result.setSuccess(true);
            result.setMessage("obtenido correctamente: Objetivo 15");
            
        } catch (Exception e) {
            log.error("PGMFAbreviadoRepositoryImpl - cronogramaActividadEliminar"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            
        }
        return result;
    }

    /**
     * @autor: Miguel F. [21-07-2021]
     * @modificado:
     * @descripción: {obtener anexo15 PGMF}
     *
     */
    @Override
    public ResultClassEntity<Boolean> cronogramaActividadActualizar (CronogramaActividadEntity filtro) {
        return null;
    }

    /**
     * @autor: Miguel F. [21-07-2021]
     * @modificado:
     * @descripción: {obtener anexo15 PGMF}
     *
     */
    @Override
    public ResultClassEntity<Boolean> cronogramaActividadRegistrar (CronogramaActividadEntity filtro) {
        return null;
    }

    
    /**
     * @autor: Miguel F. [01-07-2021]
     * @modificado:
     * @descripción: {obtener anexo2 PGMF}
     *
     */
    @Override
    public ResultClassEntity<PGMFAbreviadoObjetivo2Entity> obtenerObjetivo2(PGMFAbreviadoObjetivo2Entity filtro) {
        return null;
    }

    
    /**
     * @autor: Miguel F. [01-07-2021]
     * @modificado:
     * @descripción: {obtener anexo2 PGMF}
     *
     */
    @Override
    public ResultClassEntity<String> insertarObjetivo2(PGMFAbreviadoObjetivo2Entity params) {
        return null;
    }


    /**
     * @autor: Miguel F. [06-07-2021]
     * @modificado:
     * @descripción: {obtener anexo1 PGMF}
     *
     */
    @Override
    public ResultClassEntity<PGMFAbreviadoObjetivo1Entity> pgmfAbreviadoObj1(PGMFAbreviadoObjetivo1Entity param) {
        return null;
    }

    /**
     * @autor: Miguel F. [07-07-2021]
     * @modificado:
     * @descripción: {obtener anexo11 PGMF}
     *
     */
    @Override
    public ResultClassEntity<List< ParticipacionCiudadanaEntity>> participacionCiudadana(ParticipacionCiudadanaEntity param) {
        return null;
    }

    
    /**
     * @autor: Miguel F. [07-07-2021]
     * @modificado:
     * @descripción: {obtener anexo12 PGMF}
     *
     */
    @Override
    public ResultClassEntity<List< CapacitacionPGMFAbreviadoEntity>> Capacitacion(CapacitacionPGMFAbreviadoEntity param) {
        return null;
    }

    
    

     /**
     * @autor: Miguel F. [08-07-2021]
     * @modificado:
     * @descripción: {insertar en participacion ciudadana y capacitación}
     *
     */
    @Override
    public ResultClassEntity<String> PGMFAbreviadoDetalleRegistrar(PGMFAbreviadoDetalleRegistrarEntity param) {

        ResultClassEntity<String> result = new ResultClassEntity<>();
        try {

            StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_OrganizacionManejo_Registrar");
            sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idOrganizacionManejo", Integer.class, ParameterMode.INOUT);
            sp.registerStoredProcedureParameter("codigoSeccion", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigoTipoDetalle", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigoSubTipoDetalle", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("mecanismoParticipacion", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("metodologia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("lugar", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("fecha", Date.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("personalCapacitar", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("modalidadCapacitar", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("medidaControl", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("medidaMonitoreo", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("frecuencia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("responsable", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("contingencia", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("accionRealizada", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("operacion", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("nombreTipoDetalle", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("funcion", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("numero", Integer.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("maquinaEquipo", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("codigoTipoActividad", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("tipoActividad", String.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("esCabecera", Boolean.class, ParameterMode.IN);
            sp.registerStoredProcedureParameter("idManejoPadre", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(sp);

            sp.setParameter("idPlanManejo",  param.getIdPGMF());
            sp.setParameter("idOrganizacionManejo",  param.getIdOrganizacionManejo());
            sp.setParameter("codigoSeccion",   param.getCodigoSeccion());
            sp.setParameter("codigoTipoDetalle",  param.getCodigoTipoDetalle());
            sp.setParameter("codigoSubTipoDetalle",  param.getCodigoSubTipoDetalle());
            sp.setParameter("descripcion",  param.getDescripcion());
            sp.setParameter("mecanismoParticipacion",  param.getMecanismoParticipacion());
            sp.setParameter("metodologia",  param.getMetodologia());
            sp.setParameter("lugar",  param.getLugar());
            sp.setParameter("fecha",  param.getFecha());
            sp.setParameter("personalCapacitar",  param.getPersonalCapacitar());
            sp.setParameter("modalidadCapacitar",  param.getModalidadCapacitar());

            sp.setParameter("medidaControl",  param.getMedidaControl());
            sp.setParameter("medidaMonitoreo",  param.getMedidaMonitoreo());
            sp.setParameter("frecuencia",  param.getFrecuencia());
            sp.setParameter("responsable",  param.getResponsable());
            sp.setParameter("contingencia",  param.getContingencia());
            sp.setParameter("accionRealizada",  param.getAccionRealizada());
            sp.setParameter("operacion",  param.getOperacion());
            sp.setParameter("nombreTipoDetalle",  param.getNombreTipoDetalle());

            sp.setParameter("idUsuarioRegistro",  param.getIdUsuarioRegistro());

            sp.setParameter("funcion",  param.getFuncion());
            sp.setParameter("numero",  param.getNumero());
            sp.setParameter("maquinaEquipo",  param.getMaquinaEquipo());
            sp.setParameter("codigoTipoActividad",  param.getCodigoTipoActividad());
            sp.setParameter("tipoActividad",  param.getTipoActividad());
            sp.setParameter("esCabecera",  param.isCabecera());
            sp.setParameter("idManejoPadre",  param.getIdManejoPadre());

            sp.execute();

            Integer id = (Integer) sp.getOutputParameterValue("idOrganizacionManejo");
            result.setCodigo(id);

            result.setData("insertado correctamente");
            result.setSuccess(true);
            result.setMessage("insertado correctamente - PGMFAbreviadoDetalleRegistrar");
            
        } catch (Exception e) {
            log.error("PGMFAbreviadoRepositoryImpl - PGMFAbreviadoDetalleRegistrar"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
        }
        return result;
    }

         /**
     * @autor: Miguel F. [08-07-2021]
     * @modificado:
     * @descripción: {insertar en participacion ciudadana y capacitación}
     *
     */
    @Override
    public ResultClassEntity PGMFAbreviadoDetalleRegistrarMasivo(List<PGMFAbreviadoDetalleRegistrarEntity> params) {

        ResultClassEntity<String> result = new ResultClassEntity<>();
        try {

            for (PGMFAbreviadoDetalleRegistrarEntity param : params) {
                StoredProcedureQuery sp = em.createStoredProcedureQuery("PlanManejo.pa_OrganizacionManejo_Registrar");
                sp.registerStoredProcedureParameter("idPlanManejo", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idOrganizacionManejo", Integer.class, ParameterMode.INOUT);
                sp.registerStoredProcedureParameter("codigoSeccion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("codigoTipoDetalle", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("codigoSubTipoDetalle", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("descripcion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("mecanismoParticipacion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("metodologia", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("lugar", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("fecha", Date.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("personalCapacitar", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("modalidadCapacitar", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("medidaControl", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("medidaMonitoreo", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("frecuencia", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("responsable", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("contingencia", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("accionRealizada", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("operacion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("nombreTipoDetalle", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idUsuarioRegistro", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("funcion", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("numero", Integer.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("maquinaEquipo", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("codigoTipoActividad", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("tipoActividad", String.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("esCabecera", Boolean.class, ParameterMode.IN);
                sp.registerStoredProcedureParameter("idManejoPadre", Integer.class, ParameterMode.IN);
                SpUtil.enableNullParams(sp);

                sp.setParameter("idPlanManejo",  param.getIdPGMF());
                sp.setParameter("idOrganizacionManejo",  param.getIdOrganizacionManejo());
                sp.setParameter("codigoSeccion",   param.getCodigoSeccion());
                sp.setParameter("codigoTipoDetalle",  param.getCodigoTipoDetalle());
                sp.setParameter("codigoSubTipoDetalle",  param.getCodigoSubTipoDetalle());
                sp.setParameter("descripcion",  param.getDescripcion());
                sp.setParameter("mecanismoParticipacion",  param.getMecanismoParticipacion());
                sp.setParameter("metodologia",  param.getMetodologia());
                sp.setParameter("lugar",  param.getLugar());
                sp.setParameter("fecha",  param.getFecha());
                sp.setParameter("personalCapacitar",  param.getPersonalCapacitar());
                sp.setParameter("modalidadCapacitar",  param.getModalidadCapacitar());

                sp.setParameter("medidaControl",  param.getMedidaControl());
                sp.setParameter("medidaMonitoreo",  param.getMedidaMonitoreo());
                sp.setParameter("frecuencia",  param.getFrecuencia());
                sp.setParameter("responsable",  param.getResponsable());
                sp.setParameter("contingencia",  param.getContingencia());
                sp.setParameter("accionRealizada",  param.getAccionRealizada());
                sp.setParameter("operacion",  param.getOperacion());
                sp.setParameter("nombreTipoDetalle",  param.getNombreTipoDetalle());

                sp.setParameter("idUsuarioRegistro",  param.getIdUsuarioRegistro());

                sp.setParameter("funcion",  param.getFuncion());
                sp.setParameter("numero",  param.getNumero());
                sp.setParameter("maquinaEquipo",  param.getMaquinaEquipo());
                sp.setParameter("codigoTipoActividad",  param.getCodigoTipoActividad());
                sp.setParameter("tipoActividad",  param.getTipoActividad());
                sp.setParameter("esCabecera",  param.isCabecera());
                sp.setParameter("idManejoPadre",  param.getIdManejoPadre());

                sp.execute();
            }
            
            result.setData("insertado correctamente");
            result.setSuccess(true);
            result.setMessage("insertado correctamente - PGMFAbreviadoDetalleRegistrar");
            
        } catch (Exception e) {
            log.error("PGMFAbreviadoRepositoryImpl - PGMFAbreviadoDetalleRegistrar"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
        }
        return result;
    }


    /**
     * @autor: Miguel F. [08-07-2021]
     * @modificado:
     * @descripción: {insertar en participacion ciudadana y capacitación}
     *
     */
    @Override
    public ResultClassEntity PGMFAbreviadoDetalleEliminar(PGMFAbreviadoDetalleEntity param) {
        ResultClassEntity result = new ResultClassEntity();
        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_OrganizacionManejo_Eliminar");
            processStored.registerStoredProcedureParameter("idOrganizacionManejo", Integer.class, ParameterMode.IN);
            processStored.registerStoredProcedureParameter("idUsuarioElimina", Integer.class, ParameterMode.IN);
            processStored.setParameter("idOrganizacionManejo", param.getIdOrganizacionManejo());
            processStored.setParameter("idUsuarioElimina", param.getIdUsuarioElimina());
            processStored.execute();

        }
        catch (Exception e){
            log.error("PGMFAbreviadoRepositoryImpl - PGMFAbreviadoDetalleEliminar"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("No se pudo eliminar el requerimiento de personal por actividad de manejo solicitado");
           
            return  result;
        }
        result.setSuccess(true);
        result.setMessage("Se eliminó el requerimiento de personal por actividad de manejo correcamente.");
        return  result;
    }


    /**
     * @autor: Miguel F. [07-07-2021]
     * @modificado:
     * @descripción: {obtener anexo11 PGMF}
     *
     */
    @Override
    public ResultClassEntity<List< MonitoreoAbreviadoEntity>> Monitoreo(MonitoreoAbreviadoEntity param) {
        return null;
    }


    /**
     * @autor: Miguel F. [23-07-2021]
     * @modificado:
     * @descripción: {actualizar anexo11 PGMF}
     *
     */
    @Override
    public ResultClassEntity<Boolean> MonitoreoActualizar(List< MonitoreoAbreviadoEntity> param) {
        
        ResultClassEntity<Boolean> result = new ResultClassEntity<>();
        
         try{
            for (MonitoreoAbreviadoEntity ent : param) {
                actualizarMonitoreo(ent);
            }
            result.setSuccess(true);
            result.setMessage("monitoreo actualiado correctamente");
            result.setData(true);
         } catch(Exception e){
            log.error("PGMFAbreviadoRepositoryImpl - monitoreoActualizar"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("monitoreo actualiado - Ocurrió un problema");
            result.setData(false);
         }
    
       
        return result;
    }
    
    private Boolean actualizarMonitoreo (MonitoreoAbreviadoEntity obj){
        return null;
    }


    /**
     * @autor: Miguel F. [07-07-2021]
     * @modificado:
     * @descripción: {obtener anexo11 PGMF}
     *
     */
    @Override
    public ResultClassEntity OrganizacionManejo(OrganizacionManejoEntity param) {

        ResultClassEntity<List< OrganizacionManejoEntity>>result = new ResultClassEntity();


        try {
            StoredProcedureQuery processStored = em.createStoredProcedureQuery("PlanManejo.pa_OrganizacionManejo_Listar");
            processStored.registerStoredProcedureParameter("idPgmf", Integer.class, ParameterMode.IN);
            SpUtil.enableNullParams(processStored);
            processStored.setParameter("idPgmf",param.getIdPGMF());
            processStored.execute();

            List<OrganizacionManejoEntity> resultDet = null;
            List<Object[]> spResultDet = processStored.getResultList();

            if (spResultDet!=null && !spResultDet.isEmpty()){

                resultDet = new ArrayList<>();
                OrganizacionManejoEntity temp = null;

                    for (Object[] row : spResultDet) {
                        temp = new OrganizacionManejoEntity();

                        temp.setId(row[0]==null?null:(Integer) row[0]);
                        temp.setTipo(row[1]==null?null:(String) row[1]);
                        temp.setSubTipo(row[2]==null?null:(String) row[2]);
                        temp.setNombreSubTipo(row[3]==null?null:(String) row[3]);
                        temp.setFuncion(row[4]==null?null:(String) row[4]);
                        temp.setDescripcion(row[5]==null?null:(String) row[5]);
                        temp.setNumero(row[6]==null?null: (Integer)row[6]);
                        temp.setMaquinaEquipo(row[7]==null?null:(String) row[7]);
                        temp.setTipoActividad(row[8]==null?null:(String) row[8]);
                        temp.setEsCabecera(row[9]==null?null:(boolean) row[9]);
                        temp.setMedidaMonitoreo(row[10]==null?null:(String) row[10]);
                        temp.setIdManejoPadre(row[11]==null?null:(Integer) row[11]);

                        resultDet.add(temp);

                }
            }
            result.setData(resultDet);
            result.setSuccess(true);
            result.setMessage("Se listó correctamente.");
            return result;



            
        } catch (Exception e) {
            log.error("PGMFAbreviadoRepositoryImpl - organizacionManejo"+"Ocurrió un error :" + e.getMessage());
            result.setSuccess(false);
            result.setMessage("Ocurrió un error.");
           
            return  result;
        }
    }

    /**
     * @autor: Miguel F. [16-07-2021]
     * @modificado:
     * @descripción: {obtener anexo12 PGMF}
     *
     */
    @Override
    public ResultClassEntity<ProgramaInversionEntity> ProgramaInversionObtener(ProgramaInversionEntity param) {
        return null;
    }


    /**
     * @autor: Miguel F. [16-07-2021]
     * @modificado:
     * @descripción: {obtener anexo12 PGMF}
     *
     */
    @Override
    public ResultClassEntity<Boolean> ProgramaInversionRegistrar(ProgramaInversionEntity param) {
        return null;
    }

        /**
     * @autor: Miguel F. [16-07-2021]
     * @modificado:
     * @descripción: {obtener anexo12 PGMF}
     *
     */
    @Override
    public ResultClassEntity<Boolean> ProgramaInversionEliminar(ProgramaInversionEntity param) {
        return null;
    }
}