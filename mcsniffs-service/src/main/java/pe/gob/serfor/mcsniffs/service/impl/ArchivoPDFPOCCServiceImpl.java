package pe.gob.serfor.mcsniffs.service.impl;
 
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.lowagie.text.*;
import com.lowagie.text.Document;
import com.lowagie.text.pdf.*;
import org.apache.logging.log4j.LogManager;
import org.apache.poi.xwpf.usermodel.*;
import org.dom4j.Text;
import org.openxmlformats.schemas.wordprocessingml.x2006.main.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalQueryRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioForestalResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeResponse;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.CondicionMinima.ConsultaInfractorDto;
import pe.gob.serfor.mcsniffs.entity.Dto.CondicionMinima.ConsultarRegenteDto;
import pe.gob.serfor.mcsniffs.entity.Dto.DescargarPGMF.DescargarPGMFDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Generico.ParametroDto;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.ParcelaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.RecursosForestalesMaderablesDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.RecursosForestalesMaderablesParcelaDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.RecursosForestalesMaderablesParcelaDetalleDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.ResultadoVolumenCortaDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.VolumenCortaDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.VolumenCortaDetalleDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.N313_HU03.InfBasicaAereaDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Objetivo.ObjetivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.OrdenamientoResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaEspacialDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoObtenerContrato;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.TipoBosquesResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.CapacitacionDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionAmbientalDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.InformacionGeneralDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.PlanManejoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.RentabilidadManejoForestalDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalEntity;
import pe.gob.serfor.mcsniffs.repository.ActividadAprovechamientoRepository;
import pe.gob.serfor.mcsniffs.repository.ActividadSilviculturalRepository;
import pe.gob.serfor.mcsniffs.repository.AprovechamientoRepository;
import pe.gob.serfor.mcsniffs.repository.ArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.CapacitacionRepository;
import pe.gob.serfor.mcsniffs.repository.CensoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.CronogramaActividesRepository;
import pe.gob.serfor.mcsniffs.repository.EvaluacionAmbientalRepository;
import pe.gob.serfor.mcsniffs.repository.EvaluacionCampoRespository;
import pe.gob.serfor.mcsniffs.repository.EvaluacionDetalleRepository;
import pe.gob.serfor.mcsniffs.repository.EvaluacionRepository;
import pe.gob.serfor.mcsniffs.repository.GenericoRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionBasicaRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionBasicaUbigeoRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralDemaRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralRepository;
import pe.gob.serfor.mcsniffs.repository.InventarioCensoForestalDetalleRepository;
import pe.gob.serfor.mcsniffs.repository.ManejoBosqueRepository;
import pe.gob.serfor.mcsniffs.repository.MonitoreoRepository;
import pe.gob.serfor.mcsniffs.repository.ObjetivoManejoRepository;
import pe.gob.serfor.mcsniffs.repository.OrdenamientoProteccionRepository;
import pe.gob.serfor.mcsniffs.repository.PGMFAbreviadoRepository;
import pe.gob.serfor.mcsniffs.repository.PGMFArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.ParticipacionComunalRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoContratoRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoEvaluacionDetalleRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoEvaluacionRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoGeometriaRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoRepository;
import pe.gob.serfor.mcsniffs.repository.PotencialProduccionForestalRepository;
import pe.gob.serfor.mcsniffs.repository.ProteccionBosqueRepository;
import pe.gob.serfor.mcsniffs.repository.RentabilidadManejoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.ResumenActividadPoRepository;
import pe.gob.serfor.mcsniffs.repository.SistemaManejoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.SolicitudOpinionRepository;
import pe.gob.serfor.mcsniffs.repository.ZonificacionRepository;
import pe.gob.serfor.mcsniffs.repository.util.FechaUtil;
import pe.gob.serfor.mcsniffs.service.*;
import pe.gob.serfor.mcsniffs.service.client.CoreCentralFeignPideApi;
import pe.gob.serfor.mcsniffs.service.client.FeignPideApi;
import pe.gob.serfor.mcsniffs.service.planmanejo.InventarioCensoForestalService;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoGeometriaService;

//import javax.xml.transform.Result;

@Service("ArchivoPDFPOCCService")
public class ArchivoPDFPOCCServiceImpl implements ArchivoPDFPOCCService {


    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ArchivoPDFPOCCServiceImpl.class);

    //@Autowired
    //private  SolicitudAccesoServiceImpl acceso;

    @Autowired
    private PlanManejoRepository planManejoRepository;

    @Autowired
    private PlanManejoContratoRepository planManejoContratoRepository;

    //@Autowired
    //private InformacionGeneralPlanificacionBosqueRepository infoGeneralPlanRepo;

    @Autowired
    private PGMFArchivoRepository pgmfArchivoRepo;

    @Autowired
    private InformacionGeneralDemaRepository infoGeneralDemaRepo;

    @Autowired
    private SistemaManejoForestalRepository smfRepo;

    @Autowired
    private ActividadSilviculturalRepository actividadSilviculturalRepository;

    @Autowired
    private CronogramaActividesRepository cronograma;

    @Autowired
    private SistemaManejoForestalRepository sistema;

    @Autowired
    private ImpactoAmbientalService ambiental;

    @Autowired
    CensoForestalRepository censoForestalDetalleRepo;

    @Autowired
    ZonificacionRepository zonificacionRepository;

    @Autowired
    private ArchivoService serArchivo;

    @Autowired
    private ObjetivoManejoService objetivoservice;

    @Autowired
    private InformacionBasicaRepository informacionBasicaRepository;

    //@Autowired
    //private RecursoForestalRepository recursoForestalRepository;

    @Autowired
    private OrdenamientoProteccionRepository ordenamientoRepo;

    @Autowired
    private AprovechamientoRepository aprovechamientoRepository;

    @Autowired
    private ActividadAprovechamientoRepository actividadAprovechamientoRepository;

    //@Autowired
    //private PlanManejoEvaluacionIterRepository planManejoEvaluacionIterRepository;

    @Autowired
    private PlanManejoEvaluacionService planManejoEvaluacionService;

    @Autowired
    private InformacionGeneralRepository infoGeneralRepo;

    @Autowired
    private PlanManejoEvaluacionRepository planManejoEvaluacionRepository;

    @Autowired
    private PlanManejoEvaluacionDetalleRepository planManejoEvaluacionDetalleRepository;

    @Autowired
    private ArchivoRepository archivoRepository;

    @Autowired
    private SolicitudOpinionRepository solicitudOpinionRepository;

    @Autowired
    private EvaluacionCampoRespository evaluacionCampoRespository;

    @Autowired
    private ProteccionBosqueRepository proteccionBosqueRespository;

    @Autowired
    private MonitoreoRepository monitoreoRepository;

    @Autowired
    private PotencialProduccionForestalRepository potencialProduccionForestalRepository;

    @Autowired
    private ParticipacionComunalRepository participacionComunalRepository;

    @Autowired
    private CapacitacionRepository capacitacionRepository;

    @Autowired
    private RentabilidadManejoForestalRepository rentabilidadManejoForestalRepository;

    @Autowired
    private ManejoBosqueRepository manejoBosqueRepository;

    @Autowired
    private ResumenActividadPoRepository resumenActividadPoRepository;

    @Autowired
    private EvaluacionAmbientalRepository evaluacionAmbientalRepository;

    @Autowired
    private EvaluacionRepository evaluacionRepository;

    @Autowired
    private EvaluacionDetalleRepository evaluacionDetalleRepository;


    @Autowired
    private ObjetivoManejoRepository objetivoManejoRepository;


    @Autowired
    private InformacionBasicaUbigeoRepository informacionBasicaUbigeoRepository;

    //@Autowired
    //private UnidadFisiograficaRepository unidadFisiograficaRepository;

    @Autowired
    private OrdenamientoProteccionRepository ordenamientoProteccionRepository;

    @Autowired
    private CensoForestalRepository censoForestalRepository;

    @Autowired
    private PGMFAbreviadoRepository pgmfaBreviadoRepository;

    @Autowired
    private CronogramaActividesRepository repCronAct;

    @Autowired
    private SistemaManejoForestalService sistemaManejoForestalService;

    
    @Autowired
    private CensoForestalDetalleService censoForestalDetalleService;

    @Autowired
    private PlanManejoGeometriaRepository planManejoGeometriaRepository;

    @Autowired
    private FeignPideApi feignPideApi;

    @Autowired
    private PlanManejoGeometriaService planManejoGeometriaService;

    @Autowired
    private GenericoRepository genericoRepository;    

    @Autowired
    private InventarioCensoForestalDetalleRepository inventarioCensoForestalDetalleRepository;

    @Autowired
    private InventarioCensoForestalDetalleService inventarioCensoForestalDetalleService;    

    @Autowired
    private CoreCentralFeignPideApi coreCentralFeignPideApi;

	@Autowired
	private InventarioCensoForestalService inventarioCensoForestalService;

    @Autowired
    private TituloHabilitantePersonaService tituloHabilitantePersonaService;

    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
    Font titulo= new Font(Font.HELVETICA, 11f, Font.BOLD);
    Font subTitulo= new Font(Font.HELVETICA, 10f, Font.BOLD);
    static Font contenido= new Font(Font.HELVETICA, 8f, Font.COURIER);
    Font cabecera= new Font(Font.HELVETICA, 9f, Font.BOLD);
    Font subTituloTabla= new Font(Font.HELVETICA, 10f, Font.COURIER);
    Font subTitulo2= new Font(Font.HELVETICA, 10f, Font.COURIER);
    Font letraPeque = new Font(Font.HELVETICA, 6f, Font.COURIER);
    List<Double> SaldoIngreso = new ArrayList<>();
    List<Double> SaldoEgreso = new ArrayList<>();
    private XWPFDocument getDoc(String nameFile) throws NullPointerException, IOException {
        InputStream file = getClass().getClassLoader().getResourceAsStream(nameFile);
        return new XWPFDocument(file);
    }

    /**
     * @autor: Rafael Azaña [26-02-2022]
     * @modificado:
     * @descripción: {Ejemplo de uso PDF con Apache POI}
     */

    @Override
    public ByteArrayResource consolidadoPOCC(Integer idPlanManejo, String token) throws Exception {
        File archivo = File.createTempFile("ConsolidadoPOCC", ".pdf");
        FileOutputStream os = new FileOutputStream(archivo);
        return createPdfPOCC(os,idPlanManejo, token, archivo);
    }


    public PdfPTable createCodigoPlanManejo(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
        float[] values = new float[2];
        values[0] = 40;
        values[1] = 150;
        table.setWidths(values);
        PdfPCell cell;
        int size = 20;

        cell = new PdfPCell(new Paragraph("Plan Manejo: ", subTitulo));
        cell.setFixedHeight(size);
        cell.setBorder(0);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph(idPlanManejo.toString(), subTitulo2));
        cell.setFixedHeight(size);
        cell.setBorder(0);
        table.addCell(cell);
        return table;
    }

    public  ByteArrayResource createPdfPOCC(FileOutputStream os,Integer idPlanManejo, String token, File archivo) {
        Document document = new Document(PageSize.A4,40,40,40,40);
        document.setMargins(60, 60, 40, 40);

        Document documentSec14 = new Document(PageSize.A4,40,40,40,40);
        documentSec14.setMargins(60, 60, 40, 40);
        Rectangle rectangle = new Rectangle(842.0F,595.0F);
        rectangle = new Rectangle(842.0F,595.0F);
        documentSec14.setPageSize(rectangle);
        try {
            String cabeceraPagina = "";
            String piePagina = "";
            PlanManejoEstadoEntity param = new PlanManejoEstadoEntity();
            param.setIdPlanManejo(idPlanManejo);
            param.setCodigoProceso("POCC");
            ResultClassEntity planManejoPdf = planManejoRepository.ListarPlanManejoPdfs(param);
            if (planManejoPdf!=null && planManejoPdf.getData()!=null) {
                List<PlanManejoEntity> resultDet = (List<PlanManejoEntity>) planManejoPdf.getData();
                if (resultDet!=null && !resultDet.isEmpty()) {
                    for(PlanManejoEntity resultPlan: resultDet ){
                        cabeceraPagina = resultPlan.getTxCabeceraPdf();
                        piePagina = resultPlan.getTxPiePaginaPf();
                    }
                }
            }
            List<InputStream> list = new ArrayList<InputStream>();

            InputStream inputStreamCaratula = obtenerArchivoporCodigo(idPlanManejo, "POCCCONSCAR");
            if (inputStreamCaratula!=null) { list.add(inputStreamCaratula); }

            BaseFont bf_courier = BaseFont.createFont(BaseFont.COURIER, "Cp1252", false);

            HeaderFooter header = new HeaderFooter(
                    new Phrase(cabeceraPagina, subTitulo), false);
            header.setBorder(Rectangle.BOTTOM);
            header.setAlignment(Element.ALIGN_LEFT);
            document.setHeader(header);

            //Para agregar el Logo
            /*
            InputStream inputStreamLogo = archivo(obj.getIdPlanManejo(), "PGMFCONSLOGO");
            if (inputStreamLogo!=null) {
                Image imageLogo = Image.getInstance(inputStreamLogo.readAllBytes());
            }*/
            //
            HeaderFooter footer = new HeaderFooter(new Phrase(  (piePagina==null?"":piePagina+"\n"), new Font(bf_courier)), true);
                footer.setBorder(Rectangle.TOP);
                footer.setAlignment(Element.ALIGN_CENTER);
                document.setFooter(footer);


            archivo = File.createTempFile("ConsolidadoPOCC", ".pdf");
            os = new FileOutputStream(archivo);

            PdfWriter writer = PdfWriter.getInstance(document, os);
            Paragraph preface = new Paragraph();
            document.setHeader(header);
            document.setFooter(footer);

            document.open();

            Paragraph titlePara2 = new Paragraph("PLAN OPERATIVO (PO) PARA CONCESIONES CON FINES MADERABLES",titulo);
            titlePara2.setAlignment(Element.ALIGN_CENTER);
            document.add(new Paragraph(titlePara2));
            document.add(new Paragraph("\r\n\r\n"));

             createTitulo(document, "1.", "INFORMACIÓN GENERAL"); 
             PdfPTable table0 = createCodigoPlanManejo(writer, idPlanManejo);
             document.add(table0);
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);
             PdfPTable table = createTableInformacionGeneral(writer,idPlanManejo, token);
             document.add(table);
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);

             createTitulo(document, "2.", "RESUMEN DE ACTIVIDADES Y RECOMENDACIONES DEL PO ANTERIOR"); 
             createSubTitulo(document, "2.1", "Resumen de actividades operativas en el PO.");
             createResumenActividadFrenteCortaPOCC(idPlanManejo, document);            
             createSubTitulo(document, "2.2", "Resumen de los resultados del PO ejecutado"); 

             PdfPTable table4 = createResumenActividadesR(writer,idPlanManejo);
             document.add(table4);
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);

             createTitulo(document, "3.", "OBJETIVOS");       
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);

             PdfPTable table5 = createObjetivoEspecifico(writer,idPlanManejo);
             document.add(table5); 
             preface = new Paragraph();
             //addEmptyLine(preface, 1);
             document.add(preface);
             createAnexo(document, idPlanManejo,"POCCOBJOE");
             preface = new Paragraph();
             //addEmptyLine(preface, 1);
             document.add(preface);


             createTitulo(document, "4.", "INFORMACIÓN BASICA DE LA PARCELA DE CORTA (PC)"); 
             createSubTitulo(document, "4.1", "Ubicación y extensión de la PC");
             createDescripcionSubTitulo(document, "(Mapa 01 Anexo 1)");
 
             PdfPTable table6 = createInfBasicaUbicacion(writer,idPlanManejo);
             document.add(table6);
            
             createInfBasicaUbicacionParcela(document, idPlanManejo);        
             createSubTitulo(document, "4.2", "Tipos de bosque");         
             createInfBasicaTipoBosque(document,idPlanManejo);
            
             createSubTitulo(document, "4.3", "Accesibilidad");
             createDescripcionSubTitulo(document, "Rutas o vías de acceso terrestre o fluvial a la PC"+
             "(Incluir en el Mapa 1 Anexo 1, y adjuntar el registro de los puntos recorridos y georreferenciados en formato digital “trackear).");
       
             PdfPTable table9 = createInfoAreaAccesibilidad1PGMFA(writer,idPlanManejo);
             document.add(table9);
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);

            createTitulo(document, "5.", "ORDENAMIENTO DE LAS PARCELAS DE CORTA Y PROTECCION DE UMF"); 
            createSubTitulo(document, "5.1", "Categorías de ordenamiento");
            PdfPTable table10 = createOrdenamientoInternoPGMFA(writer,idPlanManejo);
            document.add(table10);
            
            createAnexo(document, idPlanManejo,"POCCCAPA");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createSubTitulo(document, "5.2", "Frentes de Corta");
            createDescripcionSubTitulo(document, "Se debe señalar si el aprovechamiento se realiza en uno o más frentes de corta. Los frentes de corta deben de delimitarse en el Mapa 3 del Anexo 1 y deberá proponerse respetando el principio de sostenibilidad del ciclo de corta.");                                
            PdfPTable table10_1 = createFrenteCortaOrden(writer,idPlanManejo);
            document.add(table10_1);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createSubTitulo(document, "5.3", "Protección y vigilancia de la UMF");
 
            PdfPTable table11 = createOrdenamientoProteccionPOCC(writer,idPlanManejo);
            document.add(table11);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            
            createTitulo(document, "6.", "ACTIVIDADES DE APROVECHAMIENTO"); 
            createSubTitulo(document, "6.1", "Censo comercial");
            createSubSubTitulo(document, "6.1.1", "Metodología");
            createDescripcionSubTitulo(document,"De acuerdo a la metodología que se haya utilizada describir aspectos relacionados con: tamaño y número de fajas, distanciamiento entre fajas, otros.");            
            
            ActividadAprovechamientoEntity actAprov= createAprovechamientoMetodologia(idPlanManejo);
            List<ActividadSilviculturalDto> actSilvicultural= createActividadAreasDegradadas(idPlanManejo);
            PdfPTable table11_1 = createMetodologiaAprov(writer,actAprov.getMetodologia());
            document.add(table11_1);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);


            createSubSubTitulo(document, "6.1.2", "Delimitación y división interna de las parcelas de corta (PC)");   
            createDescripcionSubTitulo(document, createAprovechamientoParcela(idPlanManejo)); 
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createSubSubTitulo(document, "6.1.3", "Lista de especies");  
            createDescripcionSubTitulo(document, "Especies incluidas para el censo, con sus DMC y líneas de producción");           
            PdfPTable table12 = createActividadAprovechamientoPOCC(writer,idPlanManejo, token);
            document.add(table12);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createSubSubTitulo(document, "6.1.4", "Variables e información registrada");  
            createDescripcionSubTitulo(document, "Las variables e información que se registren durante el censo forestal deben incluirse en el cuadro del Anexo 2.");           
            
            PdfPTable table12_1 = createVariableInformationAprov(writer,actAprov.getVariablesInformacion());
            document.add(table12_1);
            createAnexo(document, idPlanManejo, "POCCAAPROCCVI");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);            

            createSubSubTitulo(document, "6.1.5", "Marcado y limpieza de arboles"); 
            createDescripcionSubTitulo(document, "El marcado de los árboles se reporta según Io indicado en el cuadro del Anexo 2. Cuando se realice la corta de lianas de algún árbol (aprovechable, semillero o futura cosecha) se debe registrar en la última columna del cuadro del Anexo 2."); 
            PdfPTable table12_2 = createMarcadoArbolesAprov(writer,actAprov.getMarcadoArboles());
            document.add(table12_2);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);        
 
               Rectangle two = new Rectangle(842.0F,595.0F);
             document.setPageSize(two);
             document.setMargins(40, 40, 40, 40);
               document.newPage();

             createSubSubTitulo(document, "6.1.6", "Resultados de recursos forestales maderables");             
             createActividadAprovechamientoRecursosMPOCC(document,idPlanManejo);
             createAnexo(document, idPlanManejo, "POCCAAPROCCRR");
 
 
             two = new Rectangle(595.0F,842.0F);
             document.setPageSize(two);
             document.setMargins(60, 60, 40, 40);
             document.newPage();            
             createSubSubTitulo(document, "6.1.7", "Aprovechamiento de recursos forestales no maderables o fauna silvestre (de ser el caso)");
             createDescripcionSubTitulo(document, "Para este plan operativo, no se considera el aprovechamiento de recursos forestales no maderables o de fauna silvestre.");
  
             PdfPTable table14 = createActividadAprovechamientoRecursosNMPOCC(writer,idPlanManejo);
             document.add(table14);
 
             createAnexo(document, idPlanManejo, "POCCAAPROCCAR");
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);
 
            createSubTitulo(document, "6.2", "Volumen de Corta");
            createDescripcionSubTitulo(document, "Área efectiva, número de árboles a cortar y volumen de corta (VC) por especie a extraer en el periodo operativo del PO.");
  
            createActividadAprovechamientoVolCorta(document, idPlanManejo);
         

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
 
            createSubTitulo(document, "6.3", "Operaciones de aprovechamiento");
            createDescripcionSubTitulo(document, "Consignar información de las operaciones vinculadas con el aprovechamiento. Además, se debe mostrar el trazado de camino principal y de acceso en el Mapa 1 y Mapa 2. En el Mapa 2, además debe incluirse el trazado de caminos secundarios, patios de acopio y principales viales de arrastre.");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);            
            PdfPTable table15 = createActividadAprovechamientoOperaPOCC(writer,idPlanManejo);
            document.add(table15);
 
 
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
 
 
             createTitulo(document, "7.", "ACTIVIDADES SILVICULTURALES");
            createSubTitulo(document, "7.1", "Necesidad de Intervenciones silviculturales");
  
            createDescripcionSubTitulo(document, createIntervencionSilvi(idPlanManejo,"POCCASILVNIS"));
             preface = new Paragraph();
            addEmptyLine(preface, 1);
             document.add(preface);
 
            createSubTitulo(document, "7.2", "Tratamientos silviculturales");
              
            PdfPTable table16 = createActividadSilviculturalTratamientosPOCC(writer,idPlanManejo);
            document.add(table16);
            createAnexo(document, idPlanManejo, "POCCASILVTS");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
             
              createSubTitulo(document, "7.3", "Enriquecimiento de áreas degradas (opcional)");
              if(actSilvicultural!=null){
                  createDescripcionSubTitulo(document, (createAreaDesgragada(actSilvicultural)));
                  preface = new Paragraph();
                  addEmptyLine(preface, 1);
                  document.add(preface);
 
                  PdfPTable table17 = createActividadSilviculturalEnriqPOCC(writer,actSilvicultural);
                  document.add(table17);
 
              }
 
              createAnexo(document, idPlanManejo, "POCCASILVEAD");
              preface = new Paragraph();
              addEmptyLine(preface, 1);
              document.add(preface);
  
               two = new Rectangle(842.0F,595.0F);
              document.setPageSize(two);
              document.setMargins(40, 40, 40, 40);
              document.newPage();
 
              createTitulo(document, "8.", "EVALUACIÓN DE IMPACTOS AMBIENTALES"); 
 
              createDescripcionSubTitulo(document, ("En este ítem el concesionario debe precisar las acciones que deben ejecutarse para obtener y mantener " +
                      "la viabilidad ambiental del Plan " +
                      "General de Manejo Forestal, una vez puesto en marcha, con medidas apropiadas para la prevención y corrección de impactos " +
                      "ambientales. " +
                      "debe incluir un programa de acción preventivo corrector, programa de vigilancia y seguimiento a los impactos y de ser el caso, " +
                      "un programa de contingencias:"));
   
               createSubTitulo(document, "8.1", "Identificación de impactos ambientales");
  
               PdfPTable table17_ = createEvaluacionAmbientalA(writer,idPlanManejo, document);
               document.add(table17_);
               preface = new Paragraph();
              addEmptyLine(preface, 1);
               document.add(preface);
 
              two = new Rectangle(595.0F,842.0F);
              document.setPageSize(two);
              document.setMargins(60, 60, 40, 40);
              document.newPage();
 
             createSubTitulo(document, "8.2", "Plan de Acci\u00F3n preventivo Corrector"); 
             PdfPTable table18 = createPlanAccionEvaluacionImpactoAmbiental(writer,idPlanManejo);
             document.add(table18);
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);
 
             createSubTitulo(document, "8.3", "Plan de Vigilancia y de Seguimiento Ambiental");  
             PdfPTable table19 = createPlanVigilanciaEvaluacionImpactoAmbiental(writer,idPlanManejo);
             document.add(table19);
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);            
             
             createSubTitulo(document, "8.4", "Plan de Contingencia ambiental (de ser el caso)");
             
             PdfPTable table20 = createPlanContingenciaEvaluacionImpactoAmbiental(writer,idPlanManejo);
             document.add(table20);
             createAnexo(document, idPlanManejo, "POCCEIAPCA");
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);
             
             createTitulo(document, "9.", "MONITOREO");
             createDescripcionSubTitulo(document, "Describir las acciones del monitoreo (Actividades de Aprovechamiento, silviculturales, impactos de flora y fauna silvestres, administrativo, entre otros).");
             
  
             PdfPTable table21 = createMonitoreoPGMFA(writer,idPlanManejo);
             document.add(table21);      
             createAnexo(document, idPlanManejo,"POCCMON");
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);  
  
             createTitulo2(document, "10.", "PARTICIPACIÓN CIUDADANA");
             createDescripcionSubTitulo(document,"10.1 En la implementación del Plan Operativo");
             
             PdfPTable table22 = createParticipacionComunalPOCC(writer,idPlanManejo);
             document.add(table22);
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);              
             
             createDescripcionSubTitulo(document,"10.2 En los cómites de Gestión Forestal y de Fauna Silvestre");
             PdfPTable table22_2 = createParticipacionComunalPOCC2(writer,idPlanManejo);
             document.add(table22_2);
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);  
 
             createDescripcionSubTitulo(document,"10.3 Plan de relacionamiento comunitario (de ser el caso)");
     
             PdfPTable table22_3 = createParticipacionComunalPOCC3(writer,idPlanManejo);
             document.add(table22_3);
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);  
 
             createTitulo2(document, "11.", "CAPACITACIÓN");
             createDescripcionSubTitulo(document, "Actividades de capacitación previstas para el año operativo:");           
             PdfPTable table23 = createCapacitacionPOCC(writer,idPlanManejo);
             document.add(table23);
             createAnexo(document, idPlanManejo,"POCCCAPA");
             preface = new Paragraph();
             addEmptyLine(preface, 1);
             document.add(preface);

                 two = new Rectangle(842.0F,595.0F);
                 document.setPageSize(two);
                 document.setMargins(40, 40, 40, 40);
                 document.newPage();

            PlanManejoEntity pme = new PlanManejoEntity();
            pme.setIdPlanManejo(idPlanManejo);
            pme.setCodigoParametro("POCC");
            List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository
                    .ListarRentabilidadManejoForestal(pme).getData();
            List<RentabilidadManejoForestalDto> lstIngresos = lstRMF.stream()
                    .filter(p -> p.getIdTipoRubro() == 1).collect(Collectors.toList());

            createTitulo2(document, "12.", "PROGRAMA DE INVERSIONES");
           createSubTitulo(document, "12.1", "FLUJO DE CAJA");
           createDescripcionSubTitulo(document, "Incluir cuadro de costos e ingresos para el periodo de duración del PO.");
           preface = new Paragraph();
           addEmptyLine(preface, 1);
           document.add(preface);

            SaldoIngreso = new ArrayList<>();
            SaldoEgreso = new ArrayList<>();

           document.add(new Paragraph("INGRESOS",subTitulo));
           preface = new Paragraph();
           addEmptyLine(preface, 1);
           document.add(preface);   
           PdfPTable table24 = createRentabilidadIngresos(lstIngresos, writer,idPlanManejo);
           document.add(table24);
           preface = new Paragraph();
           addEmptyLine(preface, 1);
           document.add(preface);


           document.add(new Paragraph("EGRESOS",subTitulo));
           preface = new Paragraph();
           addEmptyLine(preface, 1);
           document.add(preface);   
           PdfPTable table25 = createRentabilidadEgresos(lstIngresos,writer,idPlanManejo);
           document.add(table25);


            
           document.add(new Paragraph("SALDO TOTAL",subTitulo));
           preface = new Paragraph();
           addEmptyLine(preface, 1);
           document.add(preface);   
           PdfPTable table25_3 = SaldoTotalTabla(lstIngresos,writer,idPlanManejo);
           document.add(table25_3);


           preface = new Paragraph();
           addEmptyLine(preface, 1);
           document.add(preface);               
            
           createSubTitulo(document, "12.2", "NECESIDADES DE FINANCIAMIENTO");
            
           PdfPTable table25_2 = createRentabilidad2(writer,idPlanManejo);
           document.add(table25_2);
           preface = new Paragraph();
           addEmptyLine(preface, 1);
           document.add(preface);

             two = new Rectangle(595.0F,842.0F);
             document.setPageSize(two);
            document.setMargins(60, 60, 40, 40);
             document.newPage();

            createTitulo2(document, "13.", "CRONOGRAMA DE ACTIVIDADES");
 
            PdfPTable table26 = createCronogramaActividadesPOACAnios(writer,idPlanManejo);
            document.add(table26);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createTitulo2(document, "14.", "ANEXOS");
            createSubSubTitulo(document, "14.1", "Anexo 1");
            document.close();
             os.flush();
             os.close();
          
            //     /*se  convierte el pdf generado para unir con otros pdf */
              byte[] fileContent = Files.readAllBytes(archivo.toPath());
              InputStream is = new ByteArrayInputStream(fileContent); 
               //List<InputStream> list = new ArrayList<InputStream>();
               list.add(is);

            InputStream inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "POCCMapa1");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }

            inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "POCCMapa2");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }


             // /*Seguna parte */
            File sec14 = File.createTempFile("sec14", ".pdf");
           FileOutputStream os14 = new FileOutputStream(sec14);

            PdfWriter writerSec14 = PdfWriter.getInstance(documentSec14, os14);
           documentSec14.open();

          createSubSubTitulo(documentSec14, "14.2", "Anexo 2");
          PdfPTable tableAnexo2 = createAnexo2(writerSec14, idPlanManejo, token);
          documentSec14.add(tableAnexo2);
          preface = new Paragraph();
          addEmptyLine(preface, 1);
          documentSec14.add(preface);             
          createSubSubTitulo(documentSec14, "14.3", "Anexo 3");
          createSubSubTitulo(documentSec14, "", "Listado de archivos adjuntos donde se ha activado el check para adjuntar anexo");

          pintarTablaAnexoComplementario(documentSec14, idPlanManejo,"POCC","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");
          documentSec14.close();

          os14.flush();
          os14.close();
           /*se  convierte el pdf generado para unir con otros pdf */
           byte[] fileContentSec14 = Files.readAllBytes(sec14.toPath());
          InputStream isSec14 = new ByteArrayInputStream(fileContentSec14);
          list.add(isSec14);

           /*DOCUMENTOS PDF_SECCION Documentos Complementarios*/
            List<PlanManejoArchivoEntity> inputStreamDocComplement = obtenerArchivosAnexoComplementario(idPlanManejo,"POCC","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

           if (inputStreamDocComplement!=null) {
            for (PlanManejoArchivoEntity obj2 : inputStreamDocComplement) {
                InputStream isSec14_3 = obtenerArchivoxIdArchivo(idPlanManejo,obj2.getIdArchivo());
                 list.add(isSec14_3);
            }
           }
           /**/
            // Documentos del regente
            InputStream inputStreamContratoTitular = obtenerArchivoporCodigo(idPlanManejo, "PGMF01C");
            if (inputStreamContratoTitular!=null) { list.add(inputStreamContratoTitular); }

            InputStream inputStreamCertificadoHabilidad = obtenerArchivoporCodigo(idPlanManejo, "PGMF01CR");
            if (inputStreamCertificadoHabilidad!=null) { list.add(inputStreamCertificadoHabilidad); }

            InputStream inputStreamRegistroRegente = obtenerArchivoporCodigo(idPlanManejo, "PGMFREGREGTR");
            if (inputStreamRegistroRegente!=null) { list.add(inputStreamRegistroRegente); }

            /*Se crea un nuevo documento para unir todos los pdfs*/
            File consolidadoPOCC = File.createTempFile("consolidadoPOCC", ".pdf");
            OutputStream outputStream =  new FileOutputStream(consolidadoPOCC);

            mergePdf(list, outputStream);           
            byte[] fileContent2 = Files.readAllBytes(consolidadoPOCC.toPath());


            return new ByteArrayResource(fileContent2);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            document.close();
            documentSec14.close();
            
        } 
        return new ByteArrayResource(null);

    }
    private InputStream obtenerArchivoporCodigo(Integer idPlanManejo, String tipoDocumento) throws Exception {
        InputStream inputStream = null;
        try {
            List<PlanManejoArchivoDto> items = this.planManejoRepository.listarPlanManejoArchivoTipoDocumentoListar(idPlanManejo, null, null,tipoDocumento,null);
            if(!items.isEmpty()){
                PlanManejoArchivoDto item = items.get(0);
                inputStream = new ByteArrayInputStream(item.getDocumento());
            }
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - analisisImpactoAmbientalTab7 "+e.getMessage());
            e.printStackTrace();
        }
        return inputStream;
    }
    private InputStream obtenerArchivoxIdArchivo(Integer idPlanManejo,Integer idArchivo) throws Exception {
        InputStream inputStream = null;
        try {
                List<PlanManejoArchivoDto> items_ = this.planManejoRepository.listarPlanManejoArchivoTipoDocumentoListar(idPlanManejo, idArchivo,null,null,null);
                if(!items_.isEmpty()){
                    PlanManejoArchivoDto item = items_.get(0);
                    inputStream = new ByteArrayInputStream(item.getDocumento());
                }
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - analisisImpactoAmbientalTab7 "+e.getMessage());
            e.printStackTrace();
        }
        return inputStream;
    }
    private  List<PlanManejoArchivoEntity> obtenerArchivosAnexoComplementario(Integer idPlanManejo,String tipoProceso,String tipoDocumentos) throws Exception {
        List<PlanManejoArchivoEntity> items = new ArrayList<PlanManejoArchivoEntity>();
      
        try {
       
            String tipoDocumento = tipoDocumentos;

            PlanManejoArchivoEntity planManejoArchivoEntity = new PlanManejoArchivoEntity();
            planManejoArchivoEntity.setIdPlanManejo(idPlanManejo);
            planManejoArchivoEntity.setCodigoTipo(tipoProceso);
            planManejoArchivoEntity.setTipoDocumento(tipoDocumento);
            items = (List<PlanManejoArchivoEntity>) planManejoRepository.listarPlanManejoAnexoArchivo(planManejoArchivoEntity).getData();
           
         
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - analisisImpactoAmbientalTab7 "+e.getMessage());
            e.printStackTrace();
        }

        return items;

    }
    private void pintarTablaAnexoComplementario(Document document, Integer idPlanManejo, String tipoProceso, String tipoDocumentos){
        try {
            PlanManejoArchivoEntity planManejoArchivoEntity = new PlanManejoArchivoEntity();
            planManejoArchivoEntity.setIdPlanManejo(idPlanManejo);
            planManejoArchivoEntity.setCodigoTipo(tipoProceso);
            planManejoArchivoEntity.setTipoDocumento(tipoDocumentos);
            ResultClassEntity result = planManejoRepository.listarPlanManejoAnexoArchivo(planManejoArchivoEntity);

            List<PlanManejoArchivoEntity> lista = new ArrayList<>();
            if (result!=null && result.getSuccess()) {

                lista = (List<PlanManejoArchivoEntity>) result.getData();
            }
            PdfPTable table = new PdfPTable(4);
            float[] medidaCeldas = {1.20f, 1.20f, 1.20f, 1.20f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Item", 1, table);
            setearBodyStatic("Justificación", 1, table);
            setearBodyStatic("Asunto", 1, table);
            setearBodyStatic("Acápite", 1, table);

            if (lista!=null && !lista.isEmpty()) {
                for (PlanManejoArchivoEntity e : lista) {
                    setearBodyData(e.getItem() == null ? "" : e.getItem(), 1, table);
                    setearBodyData(e.getDescripcion()== null ? "" : e.getDescripcion(), 1, table);
                    setearBodyData(e.getAsunto() == null ? "" : e.getAsunto(), 1, table);
                    setearBodyData(e.getAcapite() == null ? "" : e.getAcapite(), 1, table);
                }
            }
            document.add(table);

        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - pintarTablaAnexoComplementario"+e.getMessage());
            e.printStackTrace();
        }
    }
       private static void mergePdf(List<InputStream> list, OutputStream outputStream) throws DocumentException, IOException
        {    
            Document document = new Document();
            PdfCopy copy = new PdfCopy(document, outputStream);
            document.open();
            PdfReader reader;
            int n;
            for (InputStream inputStream : list) {
                reader = new PdfReader(inputStream);;
                n = reader.getNumberOfPages();
                for (int page = 0; page < n; ) {
                    copy.addPage(copy.getImportedPage(reader, ++page));
                }
                copy.freeReader(reader);
                reader.close();
            }

            outputStream.flush();
            document.close();
            outputStream.close();

        }    

    public PdfPTable createAnexo2(PdfWriter writer,Integer idPlanManejo, String token){
        PdfPTable table = new PdfPTable(14);
        try {
            table.setWidthPercentage(95);
            int[] anchos = {14,8,20,10,14,18,70,16,18,16,20,16,16,24};
            table.setWidths(anchos);
            table.setHeaderRows(1);
            InventarioCensoForestalQueryRequest request = new InventarioCensoForestalQueryRequest();
            request.setIdPlanManejo(idPlanManejo);
            request.setTipo("TCENCEN");
            ResultClassEntity result = inventarioCensoForestalService.encontrarPor(request);


            Map<String, Object> dtos = new HashMap<>();
            dtos = (Map<String, Object>) result.getData();

            InventarioForestalResponse esp = (InventarioForestalResponse) dtos.get("TPUESPECIE");
            List<pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioForestalResponse.Detalle> lista  = esp.getFeatures();

            setearRowsColspanStatic("N°", 1, 1, table);
            setearRowsColspanStatic("PC", 1, 1, table);
            setearRowsColspanStatic("Unidad de Trabajo", 1, 1, table);
            setearRowsColspanStatic("N° Faja", 1, 1, table);
            setearRowsColspanStatic("N° Árbol", 1, 1, table);
            setearRowsColspanStatic("Código", 1, 1, table);
            setearRowsColspanStatic("Especie", 1, 1, table);
            setearRowsColspanStatic("DAP(cm)", 1, 1, table);
            setearRowsColspanStatic("Altura comercial (m)", 1, 1, table);
            setearRowsColspanStatic("Vc (m3)", 1, 1, table);
            setearRowsColspanStatic("Calidad de fuste", 1, 1, table);
            setearRowsColspanStatic("X(este)", 1, 1, table);
            setearRowsColspanStatic("Y(norte)", 1, 1, table);
            setearRowsColspanStatic("Categoría", 1, 1, table);
            
            
            if (lista!=null && !lista.isEmpty()) {
                int i = 1;
                for (pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioForestalResponse.Detalle e: lista) {
                    setearRowsColspanData(i+"", 1, 1, table);
                    setearRowsColspanData(e.getParcela()+"", 1, 1, table);
                    setearRowsColspanData(e.getUnidadTrabajo()+"", 1, 1, table);
                    setearRowsColspanData(e.getFaja()+"", 1, 1, table);
                    setearRowsColspanData(e.getNumeroArbol(), 1, 1, table);
                    setearRowsColspanData(e.getCodigo(), 1, 1, table);
                    setearRowsColspanEspecieData(e.getNombreCientifico(),e.getNombreComun(), 1, 1, table);
                    setearRowsColspanData(convertDoubleToTwoDecimals(e.getDap()), 1, 1, table);
                    setearRowsColspanData(convertDoubleToTwoDecimals(e.getAlturaComercial()), 1, 1, table);
                    setearRowsColspanData(convertDoubleToThreeDecimals(e.getVolumen()), 1, 1, table);
                    setearRowsColspanData(e.getFuste(), 1, 1, table);
                    setearRowsColspanData(convertDoubleNoDecimals(e.getX()), 1, 1, table);
                    setearRowsColspanData(convertDoubleNoDecimals(e.getY()), 1, 1, table);
                    setearRowsColspanData(e.getCategoria(), 1, 1, table);
                    i++;
                }    
            }
    
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createAnexo2"+e.getMessage());
        }
        return table;
    }

    public  PdfPTable createTableInformacionGeneral(PdfWriter writer,Integer idPlanManejo, String token) throws Exception {

        PdfPTable table = new PdfPTable(4);
        try {

            table.setWidthPercentage(95);
            PdfPCell cell;
            int size=20;

            InformacionGeneralDto info = new InformacionGeneralDto();
            List<InformacionGeneralDto> listInfo2 = new ArrayList<>();
            InformacionGeneralDtoInput ou = new InformacionGeneralDtoInput();
            ou.setIdPlanManejo(idPlanManejo);
            ResultClassEntity result2 = new ResultClassEntity<>();

            try {
                result2 = infoGeneralRepo.listarInformacionGeneral(ou);

                if (result2 != null && result2.getSuccess() && result2.getData() != null) {
                    listInfo2 = (List<InformacionGeneralDto>)result2.getData();
                    if(listInfo2!=null && !listInfo2.isEmpty()){
                        info = listInfo2.get(0);
                        //Para guardar la nueva fecha de presentación.
                        info.setFechaPresentacion(new java.sql.Timestamp((new Timestamp(System.currentTimeMillis())).getTime()));
                        var result3 = infoGeneralRepo.guardar(info);
                    }
                }
            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - informacionGeneral - listarInformacionGeneral "+e.getMessage());
            }
            
            String nombreRepresentante = info.getNombreRepresentante()+" "+info.getApellidoPaternoRepresentante()+" "+ info.getApellidoMaternoRepresentante();  //nombreRe + " "+ paternoRe + " "+ maternoRe;
            String email="";

             if(info.getDescTipoDocumentoTitular().equals("RUC")){
                email=   info.getCorreoRepresentante()!=null? info.getCorreoRepresentante():"";
             }
             else{
                email=   info.getCorreoTitular()!=null? info.getCorreoTitular():"";
             }

            cell = new PdfPCell(new Paragraph("Del Contrato",subTitulo));
            cell.setColspan(4);
            table.addCell(cell);        
            cell = new PdfPCell(new Paragraph("Nombre deL Titular: ",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);

            if(info.getDescTipoDocumentoTitular().equals("RUC")){
            cell = new PdfPCell(new Paragraph( info.getNombreTitular()!=null? info.getNombreTitular():"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);

            }
            else{
                cell = new PdfPCell(new Paragraph( info.getNombreTitular()+" " + info.getApellidoPaternoTitular()+" "+ info.getApellidoMaternoTitular(),contenido));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
            }

            if(info.getDescTipoDocumentoTitular().equals("RUC")){
                cell = new PdfPCell(new Paragraph("Nombre del Representante Legal: ",contenido));
                cell.setColspan(2);
                cell.setFixedHeight(size);
                table.addCell(cell);
             }

            cell = new PdfPCell(new Paragraph( nombreRepresentante ,contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Consolidado Forestal \n N° de contrato de la concesión:",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getTituloHabilitante(),contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Número de DNI: ",contenido));
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getDocRepresentante()!=null ? info.getDocRepresentante():info.getDocumentoTitular()   ,contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Número de RUC: ",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getCodigoTipoDocumentoTitular()!=null && info.getDocumentoTitular()!=null &&  info.getCodigoTipoDocumentoTitular().equals("TDOCRUC") ? info.getDocumentoTitular() : ""   ,contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Domicilio Legal / Distrito: ",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getDistritoTitular()!=null?(info.getDomicilioLegal()+", "+info.getDistritoTitular()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Departamento: ",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getDepartamentoTitular()!=null? info.getDepartamentoTitular():"",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Provincia: ",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getProvinciaTitular()!=null? info.getProvinciaTitular():"",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);



            cell = new PdfPCell(new Paragraph("Email: ",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( email,contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("N° de Contrato de concesión: ",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getTituloHabilitante()!=null? info.getTituloHabilitante():"",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);




            cell = new PdfPCell(new Paragraph("Del Plan Operativo PO",subTitulo));
            cell.setColspan(4);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Objetivo General del PO: ",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getDetalle()!=null? info.getDetalle():"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Numero de PO: ",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getNumeroCorrelativo()!=null? info.getNumeroCorrelativo().toString():"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Fecha de presentación del PO:",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getFechaPresentacion() != null ? FechaUtil.obtenerFechaString(new Date(), "dd/MM/yyyy") : "",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Duración del PO:",contenido));
            cell.setFixedHeight(size);
            cell.setRowspan(2);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getDuracion() != null ? info.getDuracion().toString() : "",contenido));
            cell.setFixedHeight(size);
            cell.setRowspan(2);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Fecha de Inicio:",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getFechaInicio() != null ? formatter.format(info.getFechaInicio()) : "",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Fecha de finalización:",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getFechaFin() != null ? formatter.format(info.getFechaFin()) : "",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Numero de PC a las que aplica el PO:",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getNumeroPc() != null ? info.getNumeroPc(): "",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Área total de la PC (s) a aprovechar (ha):",contenido));
            cell.setFixedHeight(25);
            cell.setRowspan(2);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(convertBigDecimalToFourDecimalsSm(info.getAreaTotal()),contenido));
            cell.setFixedHeight(25);
            cell.setRowspan(2);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Área de Bosque de\n" +
                    "producción forestal (ha):\n",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(convertBigDecimalToFourDecimalsSm(info.getAreaBosqueProduccion()),contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Área de protección (ha):",contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(convertBigDecimalToFourDecimalsSm(info.getAreaProteccion()),contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Volumen total solicitado (m3):",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph((info.getVolumenMaderables()!=null? convertBigDecimalToFourDecimals(new BigDecimal(info.getVolumenMaderables())):null),contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Volumen, cantidad, peso (kg) total de productos forestales\n" +
                    "no maderables solicitado:\n",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(30);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getVolumenNoMaderables()==null ? "" : info.getVolumenNoMaderables(),contenido));
            cell.setColspan(2);
            cell.setFixedHeight(30);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Del Regente Forestal:",subTitulo));
            cell.setColspan(4);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Nombre del Regente Forestal del PO:",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getNombreRegenteForestal(),contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Domicilio Legal:",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getDomicilioLegalRegente() != null ? info.getDomicilioLegalRegente() : "",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Número de registro de CIP:",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( info.getCertificadoHabilitacionRegente() != null ? info.getCertificadoHabilitacionRegente()  : "",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Contrato suscrito con el titular del título habilitante:",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getContratoSuscritoTitularTituloHabilitante() != null ? info.getContratoSuscritoTitularTituloHabilitante() : "",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("N° inscripción en el registro de regentes que conduce el\n" +
                    "SERFOR\n",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(30);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getNumeroInscripcionRegistroRegente(),contenido));
            cell.setColspan(2);
            cell.setFixedHeight(30);
            table.addCell(cell);

            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createTableInformacionGeneral"+e.getMessage());
        }

        

        return table;
    }
 

    public  void createResumenActividadFrenteCortaPOCC(Integer idPlanManejo, Document document) throws Exception {
 
        Map<Object, List<ResumenActividadPoDetalleEntity>> itemsByTeam = new HashMap<Object, List<ResumenActividadPoDetalleEntity>>();
        try {
            Paragraph preface = new Paragraph(); 


            //2 - Resumen de actividades 2
            //2.1
            ResumenActividadPoEntity resumenRequest = new ResumenActividadPoEntity();
            resumenRequest.setCodTipoResumen("POCC");
            resumenRequest.setIdPlanManejo(idPlanManejo);

            List<ResumenActividadPoEntity> lstResumen =  resumenActividadPoRepository.ListarResumenActividad_Detalle(resumenRequest);
            List<ResumenActividadPoEntity> lstResumen21= new ArrayList<>();

            ResumenActividadPoEntity data = new ResumenActividadPoEntity();

            
            
            if (lstResumen!=null && !lstResumen.isEmpty()) {
                lstResumen21 = lstResumen.stream()
                        .filter(eval -> eval.getCodigoSubResumen()!=null && eval.getCodigoSubResumen().equals("POCCRARPOARARPO")).collect(Collectors.toList());
                
                if (lstResumen21!=null && !lstResumen21.isEmpty()) {
                    data=lstResumen21.get(0);
                    
                    data.getListResumenActividadDetalle();
                    itemsByTeam = data.getListResumenActividadDetalle().stream().collect(Collectors.groupingBy(item -> item.getActividad()));        
                }                    
            }


            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo= {  1.20f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);
        
            setearBodyDataTitleborder("N° Resolución que aprueba el PO :", 1, 1, tableTitulo);
            setearBodyDataTitleborder(data.getNroResolucion(), 1, 1, tableTitulo);
            setearBodyDataTitleborder("Número de PC(s):", 1, 1, tableTitulo);
            setearBodyDataTitleborder(data.getNroPcs(), 1, 1, tableTitulo);
            setearBodyDataTitleborder("Área(ha) :", 1, 1, tableTitulo);
            setearBodyDataTitleborder(convertDoubleToFourDecimalsSm(data.getAreaHa()), 1, 1, tableTitulo);                
            document.add(tableTitulo);

            addEmptyLine(preface, 1);
            document.add(preface);


            } catch (Exception e) {
                log.error("ArchivoPDFPOCCServiceImpl - createResumenActividadFrenteCortaPOCC"+e.getMessage());
            }


            try {
                PdfPTable table = new PdfPTable(4);
                table.setHorizontalAlignment(Element.ALIGN_LEFT);
                float[] medidaCeldasTable= {  1.00f, 1.00f, 0.5f, 0.5f };
                try {
                    table.setWidths(medidaCeldasTable);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);
                table.setHeaderRows(1);
                setearRowsColspanStatic("Actividades", 1, 1, table);
                setearRowsColspanStatic("Ejemplo de Indicadores", 1, 1, table);
                setearRowsColspanStatic("Programado", 1, 1, table);
                setearRowsColspanStatic("Realizado", 1, 1, table);
                       

                for (Map.Entry<Object, List<ResumenActividadPoDetalleEntity>> entry : itemsByTeam.entrySet()) {                
                    setearRowsColspanData((entry.getKey()!=null ? entry.getKey().toString():""), entry.getValue().size(), 1, table);
                    for (ResumenActividadPoDetalleEntity e : entry.getValue()) {
                        setearRowsColspanData(e.getIndicador(), 1, 1, table);
                        setearRowsColspanData(e.getProgramado(), 1, 1, table);
                        setearRowsColspanData(e.getRealizado(), 1, 1, table);
                    }
                }
                
                document.add(table);                
            } catch (Exception e) {
                log.error("ArchivoPDFPOCCServiceImpl - createResumenActividadFrenteCortaPOCC2"+e.getMessage());
            } 
    }


    public  PdfPTable createResumenActividadesR(PdfWriter writer,Integer idPlanManejo) throws Exception {


        PdfPTable table = new PdfPTable(1);

        try {

        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 30;

        //2 - Resumen de actividades 2
        //2.1
        ResumenActividadPoEntity resumenRequest = new ResumenActividadPoEntity();
        resumenRequest.setCodTipoResumen("POCC");
        resumenRequest.setIdPlanManejo(idPlanManejo);
        List<ResumenActividadPoEntity> lstResumen =  resumenActividadPoRepository.ListarResumenActividad_Detalle(resumenRequest);

        if(lstResumen!=null && !lstResumen.isEmpty()) {
            List<ResumenActividadPoEntity> listPGMFEVALI = lstResumen.stream()
                    .filter(eval -> eval.getCodigoSubResumen()!=null && eval.getCodigoSubResumen().equals("POCCRARPOARRPOE")).collect(Collectors.toList());
            List<ResumenActividadPoDetalleEntity> lstListaDetalle = new ArrayList<>();
            if (listPGMFEVALI.size() > 0) {
                ResumenActividadPoEntity PGMFEVALI = listPGMFEVALI.get(0);
                lstListaDetalle = PGMFEVALI.getListResumenActividadDetalle();
            }

            if(lstListaDetalle!=null && !lstResumen.isEmpty()) {
                for (ResumenActividadPoDetalleEntity resumen : lstListaDetalle) {
                    if(!resumen.getResumen().isEmpty()){
                        cell = new PdfPCell(new Paragraph(resumen.getResumen() != null ? resumen.getResumen() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }
        }            
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createResumenActividadesR"+e.getMessage());
        }


        return table;
    }


    public  PdfPTable createObjetivoEspecifico(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(2);
        try {

            
            table.setWidthPercentage(95);
            float[] values = new float[2];
            values[0] = 10;
            values[1] = 130;
            //values[2] = 130;
            table.setWidths(values);
            PdfPCell cell;
            int size=20;

            //2 - Objetivos de Manejo
            ResultEntity<ObjetivoDto> lstObjetivos = objetivoservice.listarObjetivos("POCC", idPlanManejo);

            List<ObjetivoDto> lisObjetivosFilters = new ArrayList<>();
            if (lstObjetivos!=null && lstObjetivos.getData()!=null && !lstObjetivos.getData().isEmpty()) {
                lisObjetivosFilters = lstObjetivos.getData().stream().filter(m -> m.getDetalle()!=null)
                .collect(Collectors.toList());
            }


            table.setHeaderRows(1);
            cell = new PdfPCell(new Paragraph("Correl",cabecera));
            //cell.setColspan(2);
            cell.setFixedHeight(20);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Objetivo",cabecera));
            //cell.setColspan(2);
            cell.setFixedHeight(20);
            table.addCell(cell);
            //cell = new PdfPCell(new Paragraph("Maderable",subTituloTabla));
            //cell.setRowspan(lisObjetivosFilters.size());
            //cell.setFixedHeight(size);
        // table.addCell(cell);
            String marcaM="";
            Integer index = 0;
            for(ObjetivoDto obM : lisObjetivosFilters){
                if(obM.getActivo().equals("A")){
                    //marcaM="(X)"
                    switch (index){
                        case 0: marcaM="a"; break;
                        case 1: marcaM="b"; break;
                        case 2: marcaM="c"; break;
                        case 3: marcaM="d"; break;
                        case 4: marcaM="e"; break;
                        case 5: marcaM="f"; break;
                        case 6: marcaM="g"; break;
                        case 7: marcaM="h"; break;
                        case 8: marcaM="i"; break;
                        case 9: marcaM="j"; break;
                        case 10: marcaM="k"; break;
                        case 11: marcaM="l"; break;
                        case 12: marcaM="m"; break;
                        case 13: marcaM="n"; break;
                        case 14: marcaM="ñ"; break;
                        case 15: marcaM="o"; break;
                        case 16: marcaM="p"; break;
                        case 17: marcaM="q"; break;
                        case 18: marcaM="r"; break;
                        case 19: marcaM="s"; break;
                        case 20: marcaM="t"; break;
                        case 21: marcaM="u"; break;
                        case 22: marcaM="v"; break;
                        case 23: marcaM="w"; break;
                        case 24: marcaM="x"; break;
                        case 25: marcaM="y"; break;
                        case 26: marcaM="z"; break;
                    }
                    index++;
                }else{marcaM="";}
                cell = new PdfPCell(new Paragraph(marcaM,contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);

                cell = new PdfPCell(new Paragraph(obM.getDescripcionDetalle(),contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }            
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createObjetivoEspecifico"+e.getMessage());
        }

        return table;
    }


    public  PdfPTable createInfBasicaUbicacion(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
    
        try {

            //4 - INFORMACIÓN BASICA DE LA PARCELA DE CORTA (PC)
            //4.1  -- 4
            List<InfBasicaAereaDetalleDto> lstInfoBasicaUEPC = informacionBasicaRepository.listarInfBasicaAerea("POCC", idPlanManejo, "POCCIBPCUEPC");
 
            InfBasicaAereaDetalleDto data = new InfBasicaAereaDetalleDto();
            if(lstInfoBasicaUEPC!=null && !lstInfoBasicaUEPC.isEmpty()){
                data = lstInfoBasicaUEPC.get(lstInfoBasicaUEPC.size()-1);

                setearBodyData("Número de la(s) PC: "+(data.getNroPc()!=null ? data.getNroPc() : ""), 1, table);
                setearBodyData("Área total (ha): "+(data.getAreaTotal()!=null ? data.getAreaTotal() : ""), 1, table);
                setearBodyData("Nº Hoja Catastral: "+(data.getNroHojaCatastral()!=null ? data.getNroHojaCatastral() : ""), 1, table);
                setearBodyData("Nombre de la Hoja Catastral: "+(data.getNombreHojaCatastral()!=null ? data.getNombreHojaCatastral() : ""), 1, table);
                setearBodyData("Cuenca / SubCuenca: "+(data.getCuenca()!=null ? data.getCuenca() : ""), 1, table);
                setearBodyData("Departamento: "+(data.getNombreDepartamento()!=null ? data.getNombreDepartamento() : ""), 1, table);
                setearBodyData("Provincia: "+(data.getNombreProvincia()!=null ? data.getNombreProvincia() : ""), 1, table);
                setearBodyData("Distrito: "+(data.getNombreDistrito()!=null ? data.getNombreDistrito() : ""), 1, table);

            }
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createInfBasicaUbicacion"+e.getMessage());
        }
        return table;
    }

    public  void createInfBasicaUbicacionParcela(Document document,Integer idPlanManejo) throws Exception {      

        Map<Object, List<InfBasicaAereaDetalleDto>> infBasic = new HashMap<Object, List<InfBasicaAereaDetalleDto>>();

        try {
            Paragraph preface = new Paragraph();

           // ResultClassEntity result = planManejoGeometriaService.encontrarVerticesPorPropiedad(idPlanManejo, tipoGeometria, clavePropiedad, valoresPropiedad);

            List<InfBasicaAereaDetalleDto> listInfBasicaAerea= informacionBasicaRepository.listarInfBasicaAerea("POCC", idPlanManejo, "POCCIBPCUEPC");

            if (listInfBasicaAerea!=null && !listInfBasicaAerea.isEmpty()) {

                listInfBasicaAerea = listInfBasicaAerea.stream().filter(a -> a.getCodSubInfBasicaDet()!=null && !a.getCodSubInfBasicaDet().equals("null")).collect(Collectors.toList());

                infBasic = listInfBasicaAerea.stream().collect(Collectors.groupingBy(item -> item.getCodSubInfBasicaDet()));

                 preface = new Paragraph();
                //addEmptyLine(preface, 1);
                document.add(preface);                   
                createDescripcionSubTitulo(document,"PO con dos o más PC o frendes de corta: "+(infBasic.size()>=2?"Si(X)  No( )":"Si( )  No(X)"));
                //preface = new Paragraph();
                //addEmptyLine(preface, 1);
                //document.add(preface);
                
                PdfPTable table = new PdfPTable(4);
                float[] medidaCeldas = { 0.40f, 0.75f, 0.75f, 1.50f };
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);


                for (Map.Entry<Object, List<InfBasicaAereaDetalleDto>> entry : infBasic.entrySet()) {

                    table = new PdfPTable(4);                    
                    try {
                        table.setWidths(medidaCeldas);
                    } catch (DocumentException e) {
                    }
                    table.setWidthPercentage(95);
                    table.setHeaderRows(2);

                    setearRowsColspanStaticLeft(
                        entry.getKey() + 
                        "  Área(ha) : " +
                        convertDoubleToFourDecimalsSm(entry.getValue().get(0).getAreaHa().doubleValue()) , 1, 4, table);

                    setearRowsColspanStatic("Vértice", 1, 1, table);
                    setearRowsColspanStatic("Este(E)", 1, 1, table);
                    setearRowsColspanStatic("Norte(N)", 1, 1, table);
                    setearRowsColspanStatic("Referencia", 1, 1, table);

                      for (InfBasicaAereaDetalleDto element : entry.getValue()) {
                           setearRowsColspanData(element.getPuntoVertice(), 1, 1, table);
                           setearRowsColspanData(convertDoubleToFourDecimalsSm(element.getCoordenadaEste().doubleValue()), 1, 1, table);
                           setearRowsColspanData(convertDoubleToFourDecimalsSm(element.getCoordenadaNorte().doubleValue()), 1, 1, table);
                           setearRowsColspanData(element.getReferencia(), 1, 1, table);
                      }  

                    document.add(table);
                    preface = new Paragraph();
                    addEmptyLine(preface, 1);
                    document.add(preface);  
                }
            }


            PlanManejoGeometriaEntity p = new PlanManejoGeometriaEntity();
            p.setIdPlanManejo(idPlanManejo);
            p.setTipoGeometria("TPPARC"); 
            ResultClassEntity data = planManejoGeometriaRepository.listarPlanManejoGeometria(p);

            List<PlanManejoGeometriaEntity> objList = new ArrayList<PlanManejoGeometriaEntity>();

            if (data!=null && data.getSuccess() ) {
                objList = (List<PlanManejoGeometriaEntity>) data.getData();
            }

            PlanManejoDto planManejoDto = new PlanManejoDto();
            planManejoDto.setIdPlanManejo(idPlanManejo);            
            ResultClassEntity lstPlanManejo = planManejoRepository.ObtenerPlanManejo(planManejoDto);
            PlanManejoEntity planManejoList = (PlanManejoEntity) lstPlanManejo.getData();


            GeometriaEspacialRequest request = new GeometriaEspacialRequest();
            request.setIdPlanManejo(planManejoList.getIdPlanManejoPadre());
            request.setTipoGeometria("TPVERTPARC");
            ResultClassEntity resultGeoEspa = planManejoGeometriaService.listarGeometriaEspacial(request);
            List<PlanManejoGeometriaEspacialDto> dtos = new ArrayList<>();

            if (resultGeoEspa.getSuccess()) {
                dtos = (List<PlanManejoGeometriaEspacialDto>) resultGeoEspa.getData();
            }

            if (objList!=null && !objList.isEmpty()) {

               /* preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);                   
                createDescripcionSubTitulo(document,"PO con dos o más PC o frendes de corta:  Si (X) No()");*/
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);  

                PdfPTable table = new PdfPTable(4);
                float[] medidaCeldas = { 0.40f, 0.75f, 0.75f, 1.50f };
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);
//                LinkedHashMap properties = new LinkedHashMap<>();
//                LinkedHashMap coordinates = new LinkedHashMap<>();
//                ArrayList features = new ArrayList<>();
//                ArrayList listCoordenates = new ArrayList<>();

                List<String> numerosCapa = new ArrayList<>();

                for (PlanManejoGeometriaEntity element : objList) {
                    numerosCapa.add(element.getNumeroCapa());
                }

                String numerosCapaStr = String.join(",", numerosCapa);

                ResultClassEntity refes = planManejoGeometriaService.encontrarVerticesPorPropiedad(idPlanManejo, "TPVERTPARC", "pc", numerosCapaStr);

                List<VerticeResponse> geoDtos = new ArrayList<>();
                if(refes.getSuccess()){
                    geoDtos = (List<VerticeResponse>) refes.getData();
                }

                for (PlanManejoGeometriaEntity element : objList) {

                    int numeroCapa = Integer.parseInt(element.getNumeroCapa());
                    List<VerticeResponse> elementosFiltrados = new ArrayList<>();

                    // Filtrar los vértices por el valor de "pc"
                    for (VerticeResponse verticeResponse : geoDtos) {
                        // Verificar si el vértice tiene propiedades
                        if (verticeResponse.getVertices() != null) {
                            // Iterar sobre las propiedades de cada vértice
                            for (Object vertex : verticeResponse.getVertices()) {
                                if (vertex instanceof Map) {
                                    Map<String, Object> vertexMap = (Map<String, Object>) vertex;
                                    // Verificar si el vértice tiene la propiedad "properties"
                                    if (vertexMap.containsKey("properties")) {
                                        Map<String, Object> propertiesGeoDto = (Map<String, Object>) vertexMap.get("properties");
                                        // Verificar si las propiedades contienen "pc"
                                        if (propertiesGeoDto.containsKey("pc")) {
                                            String pcValue = String.valueOf(propertiesGeoDto.get("pc"));
                                            // Si el valor de "pc" coincide con el número de capa, añadir el vértice a la lista de elementos filtrados
                                            if (pcValue.equals(String.valueOf(numeroCapa))) {
                                                elementosFiltrados.add(verticeResponse);
                                                break; // Salir del bucle interno una vez que se ha encontrado una coincidencia
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    table = new PdfPTable(4);                    
                    try {
                        table.setWidths(medidaCeldas);
                    } catch (DocumentException e) {
                    }
                    table.setWidthPercentage(95);
                    
                    setearRowsColspanStaticLeft(
                        element.getNombreCapa() + 
                        "  Área(ha) : " +
                        convertDoubleToFourDecimalsSm(element.getArea()) , 1, 4, table);

                    setearRowsColspanStatic("Vértice", 1, 1, table);
                    setearRowsColspanStatic("Este(E)", 1, 1, table);
                    setearRowsColspanStatic("Norte(N)", 1, 1, table);
                    setearRowsColspanStatic("Referencia", 1, 1, table);
                    String pc = "";


//                    for (PlanManejoGeometriaEspacialDto x : dtos) {
//
//                        properties = new LinkedHashMap<>();
//                        coordinates = new LinkedHashMap<>();
//                        features = new ArrayList<>();
//                        listCoordenates = new ArrayList<>();
//
                        try {
//
//                            properties = (LinkedHashMap) x.getGeoJson().get("bd");
//                            features = (ArrayList)properties.get("features");
//                            properties = (LinkedHashMap)features.get(0);
//
//                            coordinates =  (LinkedHashMap)properties.get("geometry");
//                            listCoordenates =  (ArrayList)coordinates.get("coordinates");
//
//                            properties = (LinkedHashMap)properties.get("properties");
//                            pc = (String)properties.get("pc");

                            //if (element.getNumeroCapa().equals(pc)) {
                                for (VerticeResponse verticeResponse : elementosFiltrados) {
                                    String verticeGeDto = obtenerVerticeDesdeVertice(verticeResponse);
                                    ArrayList<Double> coordinatesGeoDto = obtenerCoordinatesDesdeProperties(verticeResponse);
                                    String referenciaGeoDto = obtenerReferenciaDesdeVertice(verticeResponse);

                                    setearRowsColspanData(verticeGeDto!=null ? verticeGeDto : "", 1, 1, table);
                                    setearRowsColspanData(convertDoubleToFourDecimalsSm(coordinatesGeoDto.get(0)), 1, 1, table);
                                    setearRowsColspanData(convertDoubleToFourDecimalsSm(coordinatesGeoDto.get(1)), 1, 1, table);
                                    setearRowsColspanData(referenciaGeoDto, 1, 1, table);
                                }
                            //}
                            
                        } catch (Exception e) {
                            log.error("ArchivoPDFPOCCServiceImpl - createInfBasicaUbicacionParcela - PlanManejoGeometriaEspacialDto"+e.getMessage());
                        }
                 
                    //}
                    document.add(table);
                    preface = new Paragraph();
                    addEmptyLine(preface, 1);
                    document.add(preface);                                          
                }

            }
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createInfBasicaUbicacionParcela"+e.getMessage());
        }
 
    }

    private String obtenerVerticeDesdeVertice(VerticeResponse verticeResponse) {
        if (verticeResponse.getVertices() != null && !verticeResponse.getVertices().isEmpty()) {
            Map<String, Object> vertex = (Map<String, Object>) verticeResponse.getVertices().get(0);
            if (vertex.containsKey("properties")) {
                Map<String, Object> properties = (Map<String, Object>) vertex.get("properties");
                if (properties.containsKey("vertice")) {
                    return String.valueOf(properties.get("vertice"));
                }
            }
        }
        return "";
    }

    private ArrayList<Double> obtenerCoordinatesDesdeProperties(VerticeResponse verticeResponse) {
        ArrayList<Double> coordinates = new ArrayList<>();
        if (verticeResponse.getVertices() != null && !verticeResponse.getVertices().isEmpty()) {
            Map<String, Object> vertex = (Map<String, Object>) verticeResponse.getVertices().get(0);
            if (vertex.containsKey("geometry")) {
                Map<String, Object> geometry = (Map<String, Object>) vertex.get("geometry");
                if (geometry.containsKey("coordinates")) {
                    ArrayList<?> coordList = (ArrayList<?>) geometry.get("coordinates");
                    for (Object coord : coordList) {
                        if (coord instanceof Integer) {
                            coordinates.add(((Integer) coord).doubleValue());
                        } else if (coord instanceof Double) {
                            coordinates.add((Double) coord);
                        }
                    }
                }
            }
        }
        return coordinates;
    }

    private String obtenerReferenciaDesdeVertice(VerticeResponse verticeResponse) {
        if (verticeResponse.getVertices() != null && !verticeResponse.getVertices().isEmpty()) {
            Map<String, Object> vertex = (Map<String, Object>) verticeResponse.getVertices().get(0);
            if (vertex.containsKey("properties")) {
                Map<String, Object> properties = (Map<String, Object>) vertex.get("properties");
                if (properties.containsKey("referencia")) {
                    return String.valueOf(properties.get("referencia"));
                }
            }
        }
        return "";
    }

    public  void createInfBasicaTipoBosque(Document document,Integer idPlanManejo) throws Exception {

        try {
            Paragraph preface = new Paragraph();

            PlanManejoDto planManejoDto = new PlanManejoDto();
            planManejoDto.setIdPlanManejo(idPlanManejo);            
            ResultClassEntity lstPlanManejo = planManejoRepository.ObtenerPlanManejo(planManejoDto);
            PlanManejoEntity planManejoList = (PlanManejoEntity) lstPlanManejo.getData();
           

            PlanManejoGeometriaEntity p = new PlanManejoGeometriaEntity();
            p.setIdPlanManejo(idPlanManejo);
            p.setTipoGeometria("TPPARC"); 
            ResultClassEntity data = planManejoGeometriaRepository.listarPlanManejoGeometria(p);

            List<PlanManejoGeometriaEntity> objList = new ArrayList<PlanManejoGeometriaEntity>();

            if (data!=null && data.getSuccess() ) {
                objList = (List<PlanManejoGeometriaEntity>) data.getData();
            }

            
            List<PlanManejoGeometriaEntity> items =new ArrayList<>();
            PlanManejoGeometriaEntity it = new PlanManejoGeometriaEntity();
            List<TipoBosquesResponse> listaFrenteCorta = new ArrayList<>();
            Map<Object, List<TipoBosquesResponse>> itemsByTeam = new HashMap<Object, List<TipoBosquesResponse>>();

            for (PlanManejoGeometriaEntity element : objList) {

                PdfPTable table = new PdfPTable(3);
                float[] medidaCeldas = { 1.00f, 0.60f, 0.60f  };
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);   

                
                setearRowsColspanStaticLeft(element.getNombreCapa(), 1, 3, table);

                setearRowsColspanStatic("Tipos de bosques", 2, 1, table);
                setearRowsColspanStatic("AFP", 1, 2, table);
                setearRowsColspanStatic("Ha", 1, 1, table);
                setearRowsColspanStatic("%", 1, 1, table);                
                
                items =new ArrayList<>();
                it = new PlanManejoGeometriaEntity();
                it.setIdPlanManejo(planManejoList.getIdPlanManejoPadre());
                it.setIdPlanManejoGeometria(element.getIdPlanManejoGeometria());
                items.add(it);
                ResultClassEntity resultFrenteCorta = planManejoGeometriaService.listarTipoBosqueByIdParcela(items);

                if (resultFrenteCorta.getSuccess()) {
                    listaFrenteCorta = (List<TipoBosquesResponse>) resultFrenteCorta.getData();
                }

                Double totalArea = 0.00;

                if (listaFrenteCorta!=null && !listaFrenteCorta.isEmpty()) {

                    itemsByTeam = listaFrenteCorta.stream().collect(Collectors.groupingBy(item -> item.getDescripcion()));
                   
                    Double area = 0.00;
                    for (Map.Entry<Object, List<TipoBosquesResponse>> entry : itemsByTeam.entrySet()) {
                        totalArea += sumaAreaGeometriaTipoBosque(entry.getValue());
                    }

                    for (Map.Entry<Object, List<TipoBosquesResponse>> entry : itemsByTeam.entrySet()) {
                        area = sumaAreaGeometriaTipoBosque(entry.getValue());
                        setearRowsColspanData(entry.getKey().toString() , 1, 1, table);
                        setearRowsColspanData(convertDoubleToFourDecimalsSm(area), 1, 1, table);
                        setearRowsColspanData(convertDoubleToTwoDecimals(obtenerPorcentaje(area, totalArea)), 1, 1, table);
                    }

                }

                setearRowsColspanData("Total", 1, 1, table);
                setearRowsColspanData(convertDoubleToFourDecimalsSm(totalArea), 1, 1, table);
                setearRowsColspanData(convertDoubleToTwoDecimals(100.00), 1, 1, table);

                document.add(table);
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);                    
            }
            

            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createInfBasicaUbicacionParcela"+e.getMessage());
        }

    
    }


    public  PdfPTable createInfoAreaAccesibilidad1PGMFA(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(6);
        try {

            table.setWidthPercentage(95); 
            PdfPCell cell;
            int size=20;
    
            //4.3  --7
            List<InfBasicaAereaDetalleDto> lstInfoBasicaACCE = informacionBasicaRepository.listarInfBasicaAerea("POCC", idPlanManejo, "POCCIBPCACCE")
                    .stream().filter(x->x.getCoordenadaEste()!=null || x.getReferencia()!=null || x.getCoordenadaNorte()!=null || x.getDistanciaKm()!=null || x.getTiempo()!=null)
                    .collect(Collectors.toList());
    
            ParametroDto parametroDto = new ParametroDto();
            parametroDto.setPrefijo("TSTM");
            List<ParametroEntity> lista = genericoRepository.listarParametroPorPrefijo(parametroDto);

            cell = new PdfPCell(new Paragraph("Punto de referencia\n (carretera, rio o\n quebrada,etc) ",cabecera));
            cell.setFixedHeight(size);
            cell.setRowspan(2);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Coordenadas UTM",cabecera));
            cell.setFixedHeight(size);
            cell.setColspan(2);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Distancia \n (km)",cabecera));
            cell.setFixedHeight(size);
            cell.setRowspan(2);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Tiempo\n (horas)",cabecera));
            cell.setFixedHeight(size);
            cell.setRowspan(2);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Medio de\n Transporte",cabecera));
            cell.setFixedHeight(size);
            cell.setRowspan(2);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Este",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Norte",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
    
            if(lstInfoBasicaACCE!=null && !lstInfoBasicaACCE.isEmpty()){
                    for (InfBasicaAereaDetalleDto detalle : lstInfoBasicaACCE) {
    
                        cell = new PdfPCell(new Paragraph(detalle.getReferencia() != null ? detalle.getReferencia().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(convertBigDecimalNoDecimals(detalle.getCoordenadaEste()), contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(convertBigDecimalNoDecimals(detalle.getCoordenadaNorte()), contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(convertBigDecimalToTwoDecimals(detalle.getDistanciaKm()), contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(detalle.getTiempo() != null ? detalle.getTiempo() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(detalle.getMedioTransporte() != null ? detalle.getMedioTransporte() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
            }            
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createInfoAreaAccesibilidad1PGMFA"+e.getMessage());
        } 
        return table;
    }


    public  PdfPTable createOrdenamientoInternoPGMFA(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(3);
        Map<Object, List<OrdenamientoResponse>> listaOrdenamientoCategoria = new HashMap<Object, List<OrdenamientoResponse>>();
        try {

            table.setWidthPercentage(95);
            table.setHeaderRows(1);
            //5.	ORDENAMIENTO INTERNO
            //5.1 --8

            PlanManejoDto planManejoDto = new PlanManejoDto();
            planManejoDto.setIdPlanManejo(idPlanManejo);
            ResultClassEntity lstPlanManejo = planManejoRepository.ObtenerPlanManejo(planManejoDto);
            PlanManejoEntity planManejoList = (PlanManejoEntity) lstPlanManejo.getData();

            GeometriaEspacialRequest request = new GeometriaEspacialRequest();
            request.setIdPlanManejo(idPlanManejo);
            request.setCodigoSeccion("PGMFCFFMOPUMF,PGMFCFFMIBUMF");
            request.setCodigoSubSeccion("PGMFCFFMOPUMF,PGMFCFFMIBUMF,PGMFCFFMOPUMFCO");
            ResultClassEntity resultGeoEspa = planManejoGeometriaService.listarGeometriaEspacial(request);
            List<PlanManejoGeometriaEspacialDto> dtos = new ArrayList<>();

            if (resultGeoEspa.getSuccess()) {
                dtos = (List<PlanManejoGeometriaEspacialDto>) resultGeoEspa.getData();
            }

            dtos = dtos.stream().filter(a -> a.getTipoGeometria().equals("TPPARC")).collect(Collectors.toList());

            List<PlanManejoGeometriaEntity> listaEnt = new ArrayList<>();
            PlanManejoGeometriaEntity ent = new PlanManejoGeometriaEntity();
            for (PlanManejoGeometriaEspacialDto espacialDto : dtos) {
                ent = new PlanManejoGeometriaEntity();
                ent.setIdPlanManejo(planManejoList.getIdPlanManejoPadre());
                ent.setIdPlanManejoGeometria(espacialDto.getIdPlanManejoGeometria());
                ent.setTipoGeometria("TPORD");
                listaEnt.add(ent);
            }

           
            List<OrdenamientoResponse> response = (List<OrdenamientoResponse>) planManejoGeometriaService.intersectarGeometriaByIdParcela(listaEnt).getData();

            setearRowsColspanStatic("Categoría de ordenamiento", 1, 1, table);
            setearRowsColspanStatic("Area (ha)", 1, 1, table);
            setearRowsColspanStatic("Porcentaje (%)", 1, 1, table);
            LinkedHashMap properties = new LinkedHashMap<>();
            ArrayList features = new ArrayList<>();
            LinkedHashMap propertiesA = new LinkedHashMap<>();
            ArrayList featuresA = new ArrayList<>();
            String tipo = "";
            String tipo2 = "";
            if (response!=null && !response.isEmpty()) {
                
                listaOrdenamientoCategoria = response.stream().collect(Collectors.groupingBy(item -> item.getNombreCapa()));

                double area = 0.0;
                for (Map.Entry<Object, List<OrdenamientoResponse>> entry : listaOrdenamientoCategoria.entrySet()) {
                    for (OrdenamientoResponse e : entry.getValue()) {
                        area += Double.parseDouble(convertDoubleToSevenDecimalsSm(e.getArea()));
                    }
                }
                    for (Map.Entry<Object, List<OrdenamientoResponse>> entry : listaOrdenamientoCategoria.entrySet()) {
                        Double sumaAreas = 0.0;
                        for (OrdenamientoResponse e : entry.getValue()) {
                            properties = (LinkedHashMap) e.getGeoJsonIntersectado().get("bd");
                            features = (ArrayList)properties.get("features");
                            properties = (LinkedHashMap)features.get(0);
                            properties = (LinkedHashMap)properties.get("properties");
                            tipo = (String)properties.get("tipo");
                            sumaAreas += Double.parseDouble(convertDoubleToSevenDecimalsSm(e.getArea()));
                        }
                        tipo2 = !Objects.equals(tipo2, tipo)?tipo:"";
                        if(!Objects.equals(tipo2, "")){
                            setearRowsColspanStaticLeft(tipo2, 1, 3, table);
                        }
                        setearRowsColspanData((entry.getKey() != null ? entry.getKey().toString() : ""), 1, 1, table);
                        setearRowsColspanData(convertDoubleToFourDecimalsSm(sumaAreas), 1, 1, table);
                        setearRowsColspanData(convertDoubleToTwoDecimals(obtenerPorcentaje(sumaAreas, area)), 1, 1, table);
                    }

                setearRowsColspanData("Total", 1, 1, table);
                setearRowsColspanData(convertDoubleToFourDecimalsSm(area), 1, 1, table);
                setearRowsColspanData("100.00%", 1, 1, table);
            }  
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createOrdenamientoInternoPGMFA"+e.getMessage());
        } 
        return table;
    }

    public String createFrenteCorta(PdfWriter writer,Integer idPlanManejo) throws Exception {

        OrdenamientoProteccionEntity ordenProteccion = (OrdenamientoProteccionEntity) ordenamientoRepo.obtenerOrdenamientoInterno(idPlanManejo,
                "POCC").getData();

        if(ordenProteccion.getDescripcionFrenteCorta() != null && !ordenProteccion.getDescripcionFrenteCorta().equals("")){
            return ordenProteccion.getDescripcionFrenteCorta();
        } else {
            return "";
        }
    }

    public  PdfPTable createOrdenamientoProteccionPOCC(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
        table.setHeaderRows(1);
        PdfPCell cell;
        int size=20;

        OrdenamientoProteccionEntity ordenProteccion = (OrdenamientoProteccionEntity) ordenamientoRepo.obtenerOrdenamientoInterno(idPlanManejo,
                "POCC").getData();
        List<OrdenamientoProteccionDetalleEntity> lstOrdenamientoCategoria =
                ordenamientoRepo.ListarOrdenamientoProteccionDetalle(ordenProteccion.getIdOrdenamientoProteccion(), null);
        //5.	ORDENAMIENTO PROTECCION VIGILANCIA
        //5.3 --8

        cell = new PdfPCell(new Paragraph("Actividades propuestas en el PGMF",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Metas durante la ejecución del presente PO",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if(lstOrdenamientoCategoria!=null && !lstOrdenamientoCategoria.isEmpty()) {

            for (OrdenamientoProteccionDetalleEntity ordenProteccionEnt : lstOrdenamientoCategoria) {
                cell = new PdfPCell(new Paragraph(ordenProteccionEnt.getCategoria() != null ? ordenProteccionEnt.getCategoria(): "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);

                cell = new PdfPCell(new Paragraph(ordenProteccionEnt.getDescripcion() != null ? ordenProteccionEnt.getDescripcion(): "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }
        return table;
    }

    public ActividadAprovechamientoEntity createAprovechamientoMetodologia(Integer idPlanManejo) throws Exception {

        try {

            List<ActividadAprovechamientoEntity>  actAprovHerramienta = new ArrayList<>();
            ActividadAprovechamientoEntity actAprovHerramientaFil = new ActividadAprovechamientoEntity();
            ActividadAprovechamientoParam valueParam = new ActividadAprovechamientoParam();
            valueParam.setCodActvAprove("POCC");
            valueParam.setIdPlanManejo(idPlanManejo);
            ResultEntity<ActividadAprovechamientoEntity>  aprovListEntity = actividadAprovechamientoRepository.ListarActvidadAprovechamiento(valueParam);
            List<ActividadAprovechamientoEntity> aprovList = aprovListEntity.getData();

            if(!aprovList.isEmpty() && aprovList.size() > 0 ){
                actAprovHerramienta = aprovList.stream().filter(a -> a.getCodSubActvAprove().equals("POCCAAPROCC")).collect(Collectors.toList());
                return actAprovHerramienta.get(0);
            } else {
                return  actAprovHerramientaFil;
            }            
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createAprovechamientoMetodologia"+e.getMessage());
        }

        return new ActividadAprovechamientoEntity();
    }

    public List<ActividadSilviculturalDto> createActividadAreasDegradadas(Integer idPlanManejo) throws Exception {

        try {

            ActividadSilviculturalDto act= new ActividadSilviculturalDto();
            act.setIdPlanManejo(idPlanManejo);
            act.setCodigoTipo("POCC");
            List<ActividadSilviculturalDto> lstActSilvicultural2= (List<ActividadSilviculturalDto>) actividadSilviculturalRepository.listarActividadSilvicultural(act).getData();

            if(!lstActSilvicultural2.isEmpty() && lstActSilvicultural2.size() > 0 ){

                return lstActSilvicultural2.stream()
                        .filter(eval -> eval.getMonitoreo()!=null && eval.getMonitoreo().equals("C")).collect(Collectors.toList());
            } else {
                return  null;
            }            
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createActividadAreasDegradadas"+e.getMessage());
        }
        
        return null;
    }

    public  PdfPTable createActividadAprovechamientoPOCC(PdfWriter writer,Integer idPlanManejo, String token) throws Exception {

        PdfPTable table = new PdfPTable(6);

        try {

            float[] medidaCeldasTitulo= {  0.50f, 1.40f, 1.40f, 1.40f, 1.40f, 0.50f };
            try {
                table.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);
            table.setHeaderRows(1);

            List<ActividadAprovechamientoEspecieEntity> lsEspeciesRegistradas = new ArrayList<>();
            ResultClassEntity result = inventarioCensoForestalDetalleRepository.listarEspeciesPorPlanManejo(idPlanManejo, "TCENCEN", null);

            if (result.getSuccess()) {
                lsEspeciesRegistradas = (List<ActividadAprovechamientoEspecieEntity>) result.getData();
            }

            List<ParametroEntity> dto = new ArrayList<ParametroEntity>();
            log.info("ArchivoPGMFServiceImpl - especiesManejo - especiesManejo - inicio");
            try {
               // dto = coreCentralFeignPideApi.listarPorFiltroTipoProducto(token, new PlanManejoDto());
                ParametroDto parametroDto = new ParametroDto();
                parametroDto.setPrefijo("LPROD");
                dto = genericoRepository.listarParametroPorPrefijo(parametroDto);


            } catch (Exception e) {
                 log.error("ArchivoPGMFServiceImpl - especiesManejo - especiesManejo "+e.getMessage());
            }            

 
            setearRowsColspanStatic("N°", 1, 1, table);
            setearRowsColspanStatic("Nombre Común", 1, 1, table);
            setearRowsColspanStatic("Nombre Científico", 1, 1, table);
            setearRowsColspanStatic("Familia", 1, 1, table);
            setearRowsColspanStatic("Línea de producción", 1, 1, table);
            setearRowsColspanStatic("DMC \n (cm)", 1, 1, table);

            int i = 1;
            for (ActividadAprovechamientoEspecieEntity e : lsEspeciesRegistradas) {
                
                setearRowsColspanData(i+"", 1, 1, table);
                setearRowsColspanData(e.getNombreComun(), 1, 1, table);
                setearRowsColspanData(e.getNombreCientifico(), 1, 1, table);
                setearRowsColspanData(e.getFamilia(), 1, 1, table);
                setearRowsColspanData(obtenerLinea(dto, e.getCodigoProductos()), 1, 1, table);          
                setearRowsColspanData(convertBigDecimalToTwoDecimals(e.getDmc()), 1, 1, table);
                i++;
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createActividadAprovechamientoPOCC"+e.getMessage());
        }

   
        return table;
    }

    public void createAnexo(Document document, Integer idPlanManejo, String codigoTipoPGMF) throws Exception {

        try {

            ResultEntity<?> data = pgmfArchivoRepo.listarDetalleArchivo(idPlanManejo,"POCC");
            List<PGMFArchivoEntity> lstresult = new ArrayList<>();

            if (data!=null && data.getIsSuccess()) {
                lstresult = (List<PGMFArchivoEntity>) data.getData();
            }
            
            lstresult = lstresult.stream()
            .filter(c -> c.getCodigoSubTipoPGMF()!=null && c.getCodigoSubTipoPGMF().equals(codigoTipoPGMF))
            .collect(Collectors.toList()); 
 
            String respuesta = "N";
            if (lstresult!=null && !lstresult.isEmpty()) {
                respuesta = "S";
            }

            Paragraph preface = new Paragraph(); 
            preface.add(new Paragraph("      Se amplía información en el Anexo 3: "+ (respuesta.equals("S")?"SI":"NO"), subTituloTabla));
            //addEmptyLine(preface, 1);
            document.add(preface); 

        }catch(Exception e){
            e.printStackTrace();
        }

    }    

 
    public String createAprovechamientoParcela(Integer idPlanManejo) throws Exception {

        String responseAprovechamientoParcelo = "";
        try {

            

            ActividadAprovechamientoParam aprovechamiento = new ActividadAprovechamientoParam();
            aprovechamiento.setIdPlanManejo(idPlanManejo);
            aprovechamiento.setCodActvAprove("POCC");
            ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository.ListarActvidadAprovechamiento(aprovechamiento);

            List<ActividadAprovechamientoEntity> lstAprovechamientoFilter = lstAprovechamiento.getData().stream().filter(a -> a.getCodSubActvAprove().equals("POCCAAPROCC")).collect(Collectors.toList());

            if(lstAprovechamientoFilter!= null && lstAprovechamientoFilter.size()>0){

                String trocha = lstAprovechamientoFilter.get(0).getTrochas() != null && !lstAprovechamientoFilter.get(0).getTrochas().isEmpty() ? "X" : "";
                String postes = lstAprovechamientoFilter.get(0).getPostes() != null && !lstAprovechamientoFilter.get(0).getPostes().isEmpty() ? "X" : "";
                String limites = lstAprovechamientoFilter.get(0).getLimites() != null && !lstAprovechamientoFilter.get(0).getLimites().isEmpty() ? "X" : "";
                String distancia = lstAprovechamientoFilter.get(0).getDistancia() != null ? lstAprovechamientoFilter.get(0).getDistancia().toString() : "";
                String subdivision = lstAprovechamientoFilter.get(0).getSubdivision() != null && lstAprovechamientoFilter.get(0).getSubdivision().equals("S") ? "X" : "";
                String subdivisionFalse = lstAprovechamientoFilter.get(0).getSubdivision() != null && lstAprovechamientoFilter.get(0).getSubdivision().equals("N") ? "X" : "";
                String dimension = lstAprovechamientoFilter.get(0).getDimension() != null ? lstAprovechamientoFilter.get(0).getDimension().toString() : "";
                String superficie = lstAprovechamientoFilter.get(0).getSuperficie() != null ? lstAprovechamientoFilter.get(0).getSuperficie().toString() : "";
                String numero = lstAprovechamientoFilter.get(0).getNumero() != null ? lstAprovechamientoFilter.get(0).getNumero().toString() : "";


                BigDecimal distancia_ = new BigDecimal(distancia);

                // Formatear el número con dos decimales
                DecimalFormat df = new DecimalFormat("#.00");
                String numeroFormateado = df.format(distancia_);


                responseAprovechamientoParcelo = "Se delimitaron los linderos de las PC:\n\n" +
                        "\tTrochas: \uF078\t"+trocha +"   -   "+"\t\tPostes de madera: \uF078\t"+ postes+"  -    "+"\t\tLímites naturales: \t"+limites+"\n\n" +
                        "Distanciamiento entre trochas de orientación (m): "+numeroFormateado +"\n\n" +
                        "Subdivisión de las PC en unidades de trabajo (UTM): \tSi ("+subdivision+")\t\tNo ("+subdivisionFalse+")\uF078\n\n" ;


                        if (subdivision != null && !subdivision.isEmpty()) {
                            responseAprovechamientoParcelo=responseAprovechamientoParcelo+      "\t\tMapa 2 \uF078\t(Anexo 1)"+"\n\n"+
                                    "Si se delimitaron UTM: \tDimensiones (m): "+dimension+"   Superficie: "+ superficie+" \tNumero: "+numero+"\n\n";
                        }

            }
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createAprovechamientoParcela"+e.getMessage());
        }


        return responseAprovechamientoParcelo;
    }

    public String createAnexoCodigo(Integer idPlanManejo, String codigo){

        String responseAnexo;

        List<PGMFArchivoEntity> archivoEntity =  pgmfArchivoRepo.listarDetalleArchivo(idPlanManejo, codigo).getData();

        if(archivoEntity != null && archivoEntity.size()>0){

            String anexo = "\tIncluye Anexo: Si(X)  NO()\uF078\n";
            String detalle = "\tJustificación: \t " + archivoEntity.get(0).getDescripcion() + "  \n ";
           // String evidencia= "\uF046 Evidencia: \t " + archivoEntity.get(0).getNombre();
            responseAnexo = anexo + detalle ;

        }else{
            responseAnexo = "Incluye Anexo: Si()  NO(X)";
        }
        return responseAnexo;
    }

    public String createAreaDesgragada(List<ActividadSilviculturalDto> value){

        String responseAnexo;

        List<ActividadSilviculturalDto> valActividad = value.stream().filter(v -> v.getActividad().equals("S")).collect(Collectors.toList());
        if(valActividad != null && valActividad.size()>0){
            responseAnexo = "Incluye Areas Desgragadas: Si(X)  NO()";

        }else{
            responseAnexo = "Incluye Areas Desgragadas: Si()  NO(X)";
        }
        return responseAnexo;
    }


    public String createIntervencionSilvi(Integer idPlanManejo, String codigo) throws Exception {
        String responseAnexo = null;
        try {

            ActividadSilviculturalDto actividadSilviculturalDto = new ActividadSilviculturalDto();
            actividadSilviculturalDto.setCodigoTipo("POCC");
            actividadSilviculturalDto.setIdPlanManejo(idPlanManejo);
            List<ActividadSilviculturalDto> actSilvicultar = (List<ActividadSilviculturalDto>) actividadSilviculturalRepository.listarActividadSilvicultural(actividadSilviculturalDto).getData();
            List<ActividadSilviculturalDto> actSilvicultarFilter = actSilvicultar.stream().filter(a -> a.getMonitoreo().equals("A") && a.getActividad()!=null && a.getActividad().equals("S")).collect(Collectors.toList());

            if(actSilvicultarFilter != null && actSilvicultarFilter.size()>0){

                List<PGMFArchivoEntity> archivoEntity =  pgmfArchivoRepo.listarDetalleArchivo(idPlanManejo, codigo).getData();
                String monitoreoSirvicultural = "\tMonitoreo Sirvicultural: Si(X)  NO()\uF078\n\n";
                if(archivoEntity != null){
                    monitoreoSirvicultural =monitoreoSirvicultural+ "\tSe amplía en el Anexo 3: Si(X)  NO() \uF078\n\n"
                    + "\t Justificación: \t " + archivoEntity.get(0).getDescripcion() + "\uF078\t"+  "\n\n";

                    responseAnexo = monitoreoSirvicultural ;


                }else{
                    responseAnexo = "Se amplía en el Anexo 3: Si()  NO(X)";
                }
            } else{
                responseAnexo = "Monitoreo Sirvicultural: Si()  NO(X)";
            }            
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createIntervencionSilvi"+e.getMessage());
        }

        


        return responseAnexo;
    }

    public PdfPTable createAnexoCodigoAmbientales(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(1);
        List<PlanManejoArchivoDto> manejoArchivoDtos = planManejoRepository.listarPlanManejoConArchivoListar(idPlanManejo,
                null,"EIA","POCC",null);

        if(manejoArchivoDtos != null && manejoArchivoDtos.size() > 0){
            for(PlanManejoArchivoDto manejoArchivoDto : manejoArchivoDtos){
                table.setWidthPercentage(95);
                PdfPCell cell;
                int size = 20;
                cell = new PdfPCell(new Paragraph(manejoArchivoDto.getNombre() != null ? manejoArchivoDto.getNombre() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }
        return table;
    }

    public PdfPTable createFrenteCortaOrden(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(1);

        try {

            OrdenamientoProteccionEntity ordenProteccion = (OrdenamientoProteccionEntity) ordenamientoRepo.obtenerOrdenamientoInterno(idPlanManejo,
                    "POCC").getData();
            
            if(ordenProteccion.getDescripcionFrenteCorta() != null && !ordenProteccion.getDescripcionFrenteCorta().equals("")){
                table.setWidthPercentage(95);

                setearRowsColspanData(ordenProteccion.getDescripcionFrenteCorta(), 1, 1, table);        
                return table;
            } else {
                return table;
            }            
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createFrenteCortaOrden"+e.getMessage());
        }

        return table;

    }

    public PdfPTable createMetodologiaAprov(PdfWriter writer, String Value){

        PdfPTable table = null;
        try {
            table = new PdfPTable(1);      
            
            table.setWidthPercentage(95);    
            
            setearBodyData(Value, 1, table);
            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createMetodologiaAprov "+e.getMessage());
        }

        return table;
    }

    public PdfPTable createVariableInformationAprov(PdfWriter writer, String Value){

        PdfPTable table = new PdfPTable(1);
        try {            
            table.setWidthPercentage(95);
            setearBodyData(Value, 1, table);
            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createVariableInformationAprov "+e.getMessage());
        }
        return table;
    }

    public PdfPTable createMarcadoArbolesAprov(PdfWriter writer, String Value){

        PdfPTable table = new PdfPTable(1);
        try {            
            table.setWidthPercentage(95);
            setearBodyData(Value, 1, table);
            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createMarcadoArbolesAprov "+e.getMessage());
        }
        return table;
 
    }
    public  void createActividadAprovechamientoRecursosMPOCC(Document document,Integer idPlanManejo) throws Exception {

        
        try {
            
            ResultEntity data = inventarioCensoForestalDetalleService.recursosForestalesMaderables(idPlanManejo,null,null);
    		RecursosForestalesMaderablesDTO recursosforestales = new RecursosForestalesMaderablesDTO();
            List<RecursosForestalesMaderablesParcelaDTO> listaRecursosForestales = new ArrayList<>();
            if (data.getIsSuccess()) {
                recursosforestales = (RecursosForestalesMaderablesDTO) data.getItem();  
                listaRecursosForestales = recursosforestales.getRecursosForestalesMaderablesParcelas();          
            }

            PdfPTable tableCabecera = new PdfPTable(3);
            float[] medidaCeldas2 = {1.20f, 1.20f, 1.20f};
            try {
                tableCabecera.setWidths(medidaCeldas2);
            } catch (DocumentException e) {
            }
            tableCabecera.setWidthPercentage(95);                 
            //Área Total censada (ha)
            setearRowsColspanData("Área Total censada: "+ convertBigDecimalToFourDecimalsSm(recursosforestales.getAreaTotalCensada()), 1, 1, tableCabecera);
            setearRowsColspanData("N° especies censadas: "+  (recursosforestales.getEspeciesCensadas()!=null ? recursosforestales.getEspeciesCensadas() : ""), 1, 1, tableCabecera);
            setearRowsColspanData("N° árboles censados: "+ (recursosforestales.getArbolesCensados()!=null ? recursosforestales.getArbolesCensados() : ""), 1, 1, tableCabecera);

            document.add(tableCabecera);
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);            

            createDescripcionSubTitulo(document, "Consignar el número de árboles aprovechables (N) y volumen comercial (Vc) por especie y clase");            

            if (listaRecursosForestales!=null && !listaRecursosForestales.isEmpty()) {
                
                for (RecursosForestalesMaderablesParcelaDTO e : listaRecursosForestales) {                    

                    PdfPTable table = new PdfPTable(11);
                    float[] medidaCeldas = {1.20f,0.40f,0.40f,0.40f,0.40f,0.40f,0.40f,0.40f,0.40f,0.40f,0.40f};
                    try {
                        table.setWidths(medidaCeldas);
                    } catch (DocumentException ex) {
                    }
                    table.setWidthPercentage(95);    

                    setearRowsColspanStatic("Parcela de corta: " + e.getParcela() , 1, 7, table);
                    setearRowsColspanStatic("Área de la PC: " +  convertBigDecimalToFourDecimalsSm( e.getAreaParcela()) , 1, 4, table);

                    setearRowsColspanStatic("Nombre Común", 2, 1, table);
                    setearRowsColspanStatic("Var.", 2, 1, table);
                    setearRowsColspanStatic("DAP(cm)", 1, 7, table);
                    setearRowsColspanStatic("Total en PC", 2, 1, table);
                    setearRowsColspanStatic("Total por ha", 2, 1, table);

                    setearRowsColspanStatic("30-40", 1, 1, table);
                    setearRowsColspanStatic("40-50", 1, 1, table);
                    setearRowsColspanStatic("50-60", 1, 1, table);
                    setearRowsColspanStatic("60-70", 1, 1, table);
                    setearRowsColspanStatic("70-80", 1, 1, table);
                    setearRowsColspanStatic("80-90", 1, 1, table);
                    setearRowsColspanStatic("90+", 1, 1, table);

                    for (RecursosForestalesMaderablesParcelaDetalleDTO y : e.getRecursosForestalesMaderablesParcelaDetalles()) {
                        
                        setearRowsColspanData(y.getNombreComun(), 2, 1, table);

                        setearRowsColspanData("N", 1, 1, table);
                        setearRowsColspanData((y.getN30a40()!=null ? y.getN30a40().toString():"" ), 1, 1, table);
                        setearRowsColspanData((y.getN40a50()!=null ? y.getN40a50().toString():"" ), 1, 1, table);
                        setearRowsColspanData((y.getN50a60()!=null ? y.getN50a60().toString():"" ), 1, 1, table);
                        setearRowsColspanData((y.getN60a70()!=null ? y.getN60a70().toString():"" ), 1, 1, table);
                        setearRowsColspanData((y.getN70a80()!=null ? y.getN70a80().toString():"" ), 1, 1, table);
                        setearRowsColspanData((y.getN80a90()!=null ? y.getN80a90().toString():"" ), 1, 1, table);
                        setearRowsColspanData((y.getN90amas()!=null ? y.getN90amas().toString():"" ), 1, 1, table);
                        setearRowsColspanData((y.getTotalArboles()!=null ? y.getTotalArboles().toString():"" ), 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(y.getTotalArbolesHa()), 1, 1, table);

                        setearRowsColspanData("V", 1, 1, table);


                        setearRowsColspanData(convertBigDecimalToFourDecimals_3(y.getV30a40()), 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimals_3(y.getV40a50()), 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimals_3(y.getV50a60()), 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimals_3(y.getV60a70()), 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimals_3(y.getV70a80()), 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimals_3(y.getV80a90()), 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimals_3(y.getV90amas()), 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimals_3(y.getTotalVolumen()), 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimals_3(y.getTotalVolumenHa()), 1, 1, table);
                    }

                    setearRowsColspanData("Total", 1, 2, table);
                    setearRowsColspanData(convertBigDecimalToInteger(e.getTotalN30a40()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToInteger(e.getTotalN40a50()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToInteger(e.getTotalN50a60()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToInteger(e.getTotalN60a70()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToInteger(e.getTotalN70a80()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToInteger(e.getTotalN80a90()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToInteger(e.getTotalN90amas()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToInteger(e.getTotalNarboles()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToInteger(e.getTotalNarbolesHa()), 1, 1, table);

                    setearRowsColspanData("Total", 1, 2, table);
                    setearRowsColspanData(convertBigDecimalToFourDecimals_3(e.getTotalV30a40()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToFourDecimals_3(e.getTotalV40a50()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToFourDecimals_3(e.getTotalV50a60()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToFourDecimals_3(e.getTotalV60a70()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToFourDecimals_3(e.getTotalV70a80()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToFourDecimals_3(e.getTotalV80a90()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToFourDecimals_3(e.getTotalV90amas()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToFourDecimals_3(e.getTotalVolumen()), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToFourDecimals_3(e.getTotalVolumenHa()), 1, 1, table);
               

                    document.add(table);
                    preface = new Paragraph();
                    addEmptyLine(preface, 1);
                    document.add(preface);     
                }                
            }



            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createActividadAprovechamientoRecursosMPOCC "+e.getMessage());
        }
 
    }

    public  PdfPTable createActividadAprovechamientoRecursosNMPOCC(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(5);
        try {
 
            table.setWidthPercentage(95);
            table.setHeaderRows(2);
 

            //6.1.3 --10
            List<PotencialProduccionForestalEntity>  lstProduccionForestal = potencialProduccionForestalRepository.ListarPotencialProducForestal(idPlanManejo,"POCC",null,"POCC6_1_7");
            List<PotencialProduccionForestalDto> lstProduccionForestalDto = new ArrayList<>();
            for(PotencialProduccionForestalEntity prodForestal: lstProduccionForestal){
                lstProduccionForestalDto.addAll(prodForestal.getListPotencialProduccion());
            }

            
            setearRowsColspanStatic("Especie:", 1, 2, table);
            setearRowsColspanStatic("Producto a aprovechar:", 1, 3, table);
            setearRowsColspanStatic("Sector", 1, 1, table);
            setearRowsColspanStatic("Área (ha)", 1, 1, table);
            setearRowsColspanStatic("N° Total Individuos", 1, 1, table);

            setearRowsColspanStatic("Individuos (ha)", 1, 1, table);
            setearRowsColspanStatic("Volumen, peso o número aprovechable", 1, 1, table);

           

            if(lstProduccionForestalDto != null  && !lstProduccionForestalDto.isEmpty() ){

                for(PotencialProduccionForestalDto prodForestalDto: lstProduccionForestalDto){
                    setearRowsColspanData(prodForestalDto.getSector(), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(prodForestalDto.getAreaMuestreadaHa()), 1, 1, table);
                    setearRowsColspanData(prodForestalDto.getNroIndividuos()!=null? prodForestalDto.getNroIndividuos().toString():"" , 1, 1, table);
                    setearRowsColspanData(prodForestalDto.getNroIndividuos()!=null? prodForestalDto.getNroIndividuos().toString():"" , 1, 1, table);                    
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(prodForestalDto.getTotalVolumenComercial()), 1, 1, table); 
                }
            }
            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createActividadAprovechamientoRecursosNMPOCC "+e.getMessage());
        }

        return table;
    }

    public  void createActividadAprovechamientoVolCorta(Document document,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(5);
        try {            
            table.setWidthPercentage(95);
          
            ResultadoVolumenCortaDTO resulVolumenCorta = new ResultadoVolumenCortaDTO();

            ResultEntity result = inventarioCensoForestalDetalleService.resultadosVolumenCorta(idPlanManejo);

            if (result.getIsSuccess()) {
                resulVolumenCorta = (ResultadoVolumenCortaDTO) result.getItem();
            }

            Integer frentesPC1=0;
            Integer frentesPC2=0;
            Integer frentesPC3=0;
            

            List<VolumenCortaDTO> listVolumenCorta = resulVolumenCorta.getVolumenCortaList();
            List<VolumenCortaDetalleDTO> listVolumenCortaDetalle = resulVolumenCorta.getVolumenCortaDetalleList();

            String titulo = "";

            if (listVolumenCorta!=null && !listVolumenCorta.isEmpty()) {
                if (listVolumenCorta.get(0).getIdFrenteCorta()!=null) {
                    titulo = "Con frente de Corta";
                }else{
                    titulo = "Sin frente de Corta";
                }

                Integer parcela1 = listVolumenCorta.get(0).getIdParcela();
                //Integer parcela1 = Integer.parseInt(listVolumenCorta.get(0).getParcela());
                Integer parcela2 = 0;
                Integer parcela3 = 0;

                Integer numeroParcelas = 1;

                ParcelaDto pc1 = new ParcelaDto();
                ParcelaDto pc2 = new ParcelaDto();
                ParcelaDto pc3 = new ParcelaDto();
                pc1.setNombreParcela(listVolumenCorta.get(0).getParcela());
                pc1.setIdParcela(listVolumenCorta.get(0).getIdParcela());

                for (VolumenCortaDTO e : listVolumenCorta) {
                    
                    if (e.getIdParcela()!=null && parcela1!=null && e.getIdParcela()==parcela1 ) {
                        frentesPC1 = frentesPC1+1;
                    }else if(parcela2!=null  && parcela2==0){
                        parcela2 = e.getIdParcela();
                        numeroParcelas = 2;
                        pc2.setNombreParcela(e.getParcela());
                        pc2.setIdParcela(e.getIdParcela());
                    } 

                    if (e.getIdParcela()!=null && parcela2!=null && e.getIdParcela()==parcela2 ) {
                        frentesPC2 = frentesPC2+1;
                    }else if(parcela3==0 && parcela2!=null && parcela2 >0){
                        parcela3 = e.getIdParcela();
                        numeroParcelas = 3;
                        pc3.setNombreParcela(e.getParcela());
                        pc3.setIdParcela(e.getIdParcela());
                    }                     

                    if (e.getIdParcela()!=null && e.getIdParcela()==parcela3 ) {
                        frentesPC3 = frentesPC3+1;
                    }
                }
                Integer cols = 5+(listVolumenCorta.size()*2);

                table = new PdfPTable(cols);
                float[] values = new float[cols];

                values[0] = 40;
                values[1] = 130;
                values[2] = 160;

                for (int i = 3; i < cols; i++) {
                    values[i] = 65;
                }

                table.setWidths(values);

                table.setWidthPercentage(95);

                Paragraph preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
                createDescripcionSubTitulo(document, titulo);

                setearRowsColspanData("", 1, 3, table);
                if (numeroParcelas>0) {
                    if (frentesPC1>0) {
                        setearRowsColspanData(pc1.getNombreParcela(), 1, (frentesPC1*2), table);
                    }
                }
                if (numeroParcelas>1) {
                    if (frentesPC2>0) {
                        setearRowsColspanData(pc2.getNombreParcela(), 1, (frentesPC2*2), table);
                    }
                }
                              
                if (numeroParcelas>2) {
                    if (frentesPC3>0) {
                        setearRowsColspanData(pc3.getNombreParcela(), 1, (frentesPC3*2), table);
                    }
                }

                setearRowsColspanData("", 1, 2, table);

                setearRowsColspanData("Área Total de la(s) PC (ha)", 1, 3, table);
                for (VolumenCortaDTO e : listVolumenCorta) {
                    if (e.getIdFrenteCorta()!=null) {
                        setearRowsColspanData("Área efectiva FC "+convertBigDecimalToFourDecimalsSm(e.getAreaFrenteCorta()), 1, 2, table);
                    }else{
                        setearRowsColspanData("Área efectiva PC "+convertBigDecimalToFourDecimalsSm(e.getAreaParcela()), 1, 2, table);
                    }
                }
                setearRowsColspanData("Total (ha) "+convertBigDecimalToFourDecimalsSm(resulVolumenCorta.getAreaTotal()), 1, 2, table);

                setearRowsColspanData("Nº", 2, 1, table);                
                setearRowsColspanData("Especie", 1, 2, table);

                for (VolumenCortaDTO e : listVolumenCorta) {
                    setearRowsColspanData("PC: "+e.getIdParcela(), 1, 2, table);
                }
                setearRowsColspanData("Total", 1, 2, table);

                setearRowsColspanData("Nombre Común", 1, 1, table);
                setearRowsColspanData("Nombre Científico", 1, 1, table);

                if (frentesPC1>0) {
                    setearRowsColspanData("N° Árbol", 1, 1, table);
                    setearRowsColspanData("Vol(m3)", 1, 1, table);                    
                }
                if (frentesPC1>1) {
                    setearRowsColspanData("N° Árbol", 1, 1, table);
                    setearRowsColspanData("Vol(m3)", 1, 1, table);                    
                }
                if (frentesPC1>2) {
                    setearRowsColspanData("N° Árbol", 1, 1, table);
                    setearRowsColspanData("Vol(m3)", 1, 1, table);                    
                }        
                
                if (frentesPC2>0) {
                    setearRowsColspanData("N° Árbol", 1, 1, table);
                    setearRowsColspanData("Vol(m3)", 1, 1, table);                    
                }
                if (frentesPC2>1) {
                    setearRowsColspanData("N° Árbol", 1, 1, table);
                    setearRowsColspanData("Vol(m3)", 1, 1, table);                    
                }
                if (frentesPC2>2) {
                    setearRowsColspanData("N° Árbol", 1, 1, table);
                    setearRowsColspanData("Vol(m3)", 1, 1, table);                    
                }        
                
                
                if (frentesPC3>0) {
                    setearRowsColspanData("N° Árbol", 1, 1, table);
                    setearRowsColspanData("Vol(m3)", 1, 1, table);                    
                }
                if (frentesPC3>1) {
                    setearRowsColspanData("N° Árbol", 1, 1, table);
                    setearRowsColspanData("Vol(m3)", 1, 1, table);                    
                }
                if (frentesPC3>2) {
                    setearRowsColspanData("N° Árbol", 1, 1, table);
                    setearRowsColspanData("Vol(m3)", 1, 1, table);                    
                }                  
 
                /*del total */
                setearRowsColspanData("N° Árbol", 1, 1, table);
                setearRowsColspanData("Vol(m3)", 1, 1, table);                        

                int i = 0;
                for (VolumenCortaDetalleDTO e : listVolumenCortaDetalle) {
                    i++;
                    setearRowsColspanData(i+"", 1, 1, table);
                    setearRowsColspanData(e.getNombreComun(), 1, 1, table);
                    setearRowsColspanData(e.getNombreCientifico(), 1, 1, table);

                    if (frentesPC1>0) {
                        setearRowsColspanData(frentesPC1==1 ? e.getArbolParcela1()+"" :  e.getArbolPC1FC1()+"", 1, 1, table);
                        setearRowsColspanData(frentesPC1==1 ? convertBigDecimalToThreeDecimalsSm(e.getVolumenParcela1()) : convertBigDecimalToThreeDecimalsSm(e.getVolumenPC1FC1()), 1, 1, table);
                    }

                    if (frentesPC1>1) {
                        setearRowsColspanData(e.getArbolPC1FC2()+"", 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(e.getVolumenPC1FC2()), 1, 1, table);
                     }

                    if (frentesPC1>2) {
                        setearRowsColspanData(e.getArbolPC1FC3()+"", 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(e.getVolumenPC1FC3()), 1, 1, table);
                     }      



                    if (frentesPC2>0) {
                        setearRowsColspanData(frentesPC2==1 ? e.getArbolParcela2()+"" :  e.getArbolPC2FC1()+"", 1, 1, table);
                        setearRowsColspanData(frentesPC2==1 ? convertBigDecimalToThreeDecimalsSm(e.getVolumenParcela2()) : convertBigDecimalToThreeDecimalsSm(e.getVolumenPC2FC1()), 1, 1, table);
                    }

                    if (frentesPC2>1) {
                        setearRowsColspanData(e.getArbolPC2FC2()+"", 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(e.getVolumenPC2FC2()), 1, 1, table);
                     }

                    if (frentesPC2>2) {
                        setearRowsColspanData(e.getArbolPC2FC3()+"", 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(e.getVolumenPC2FC3()), 1, 1, table);
                     }         
                     
                     

                     
                    if (frentesPC3>0) {
                        setearRowsColspanData(frentesPC3==1 ? e.getArbolParcela3()+"" :  e.getArbolPC3FC1()+"", 1, 1, table);
                        setearRowsColspanData(frentesPC3==1 ? convertBigDecimalToThreeDecimalsSm(e.getVolumenParcela3()) : convertBigDecimalToThreeDecimalsSm(e.getVolumenPC3FC1()), 1, 1, table);
                    }

                    if (frentesPC3>1) {
                        setearRowsColspanData(e.getArbolPC3FC2()+"", 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(e.getVolumenPC3FC2()), 1, 1, table);
                     }

                    if (frentesPC3>2) {
                        setearRowsColspanData(e.getArbolPC3FC3()+"", 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(e.getVolumenPC3FC3()), 1, 1, table);
                     }                     
                    setearRowsColspanData(e.getTotalArboles()+"", 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(e.getTotalVolumen()), 1, 1, table);

                }

                /*total */
                setearRowsColspanData("Total", 1, 3, table);
                if (frentesPC1>0) {
                    setearRowsColspanData(frentesPC1==1 ? resulVolumenCorta.getTotalArbolesParcela1()+"" :  resulVolumenCorta.getTotalArbolesParcela1FC1()+"", 1, 1, table);
                    setearRowsColspanData(frentesPC1==1 ? convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela1()) : convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela1FC1()), 1, 1, table);
                }

                if (frentesPC1>1) {
                    setearRowsColspanData(resulVolumenCorta.getTotalArbolesParcela1FC2() +"", 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela1FC2()), 1, 1, table);
                }

                if (frentesPC1>2) {
                    setearRowsColspanData(resulVolumenCorta.getTotalArbolesParcela1FC3()+"", 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela1FC3()), 1, 1, table);
                }      

                if (frentesPC2>0) {
                    setearRowsColspanData(frentesPC2==1 ? resulVolumenCorta.getTotalArbolesParcela2()+"" :  resulVolumenCorta.getTotalArbolesParcela2FC1()+"", 1, 1, table);
                    setearRowsColspanData(frentesPC2==1 ? convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela2()) : convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela2FC1()), 1, 1, table);
                }

                if (frentesPC2>1) {
                    setearRowsColspanData(resulVolumenCorta.getTotalArbolesParcela2FC2() +"", 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela2FC2()), 1, 1, table);
                }
                if (frentesPC2>2) {
                    setearRowsColspanData(resulVolumenCorta.getTotalArbolesParcela2FC3()+"", 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela2FC3()), 1, 1, table);
                }
                if (frentesPC3>0) {
                    setearRowsColspanData(frentesPC3==1 ? resulVolumenCorta.getTotalArbolesParcela3()+"" :  resulVolumenCorta.getTotalArbolesParcela3FC1()+"", 1, 1, table);
                    setearRowsColspanData(frentesPC3==1 ? convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela3()) : convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela3FC1()), 1, 1, table);
                }
                if (frentesPC3>1) {
                    setearRowsColspanData(resulVolumenCorta.getTotalArbolesParcela3FC2() +"", 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela3FC2()), 1, 1, table);
                }
                if (frentesPC3>2) {
                    setearRowsColspanData(resulVolumenCorta.getTotalArbolesParcela3FC3()+"", 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumenParcela3FC3()), 1, 1, table);
                }
 
                setearRowsColspanData(resulVolumenCorta.getTotalArboles()+"", 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(resulVolumenCorta.getTotalVolumen()), 1, 1, table);
                


                document.add(table);
            }
 
        } catch (Exception e) {
           log.error("ArchivoPGMFServiceImpl - createActividadAprovechamientoOperaPOCC "+e.getMessage());
        }
         
    }    

    public  PdfPTable createActividadAprovechamientoOperaPOCC(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(5);
        try {
            
           
            float[] values = new float[5];
            values[0] = 110;
            values[1] = 60;
            values[2] = 110;
            values[3] = 110;
            values[4] = 110;
            table.setWidths(values);
            table.setWidthPercentage(95);
            table.setHeaderRows(1);
            
            //6.1.3 --10
            ActividadAprovechamientoParam aprovechamiento = new ActividadAprovechamientoParam();
            aprovechamiento.setIdPlanManejo(idPlanManejo);
            aprovechamiento.setCodActvAprove("POCC");
            ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository.ListarActvidadAprovechamiento(aprovechamiento);

            setearRowsColspanStatic("Operaciones", 1, 1, table);
            setearRowsColspanStatic("Unidad", 1, 1, table);
            setearRowsColspanStatic("Características técnicas y planificación", 1, 1, table);
            setearRowsColspanStatic("Personal (por función)", 1, 1, table);
            setearRowsColspanStatic("Maquinarias,equipos y materiales", 1, 1, table);
 

            int contador=1;
            if(lstAprovechamiento!=null && lstAprovechamiento.getData()!=null && !lstAprovechamiento.getData().isEmpty()) {

                List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                        .filter(eval -> eval.getCodSubActvAprove()!=null && eval.getCodSubActvAprove().equals("POCCAAPROOA")).collect(Collectors.toList());

                if(lstListaFil!=null && !lstListaFil.isEmpty()) {
                    List<ActividadAprovechamientoDetEntity> lstListaDetalle = new ArrayList<>();
                    if (lstListaFil.size() > 0) {
                        ActividadAprovechamientoEntity PGMFEVALI = lstListaFil.get(0);
                        lstListaDetalle = PGMFEVALI.getLstactividadDet();
                    }
                    if(lstListaDetalle!=null && !lstListaDetalle.isEmpty()) {                    
                        
                            for (ActividadAprovechamientoDetEntity detalle : lstListaDetalle) {
                                setearRowsColspanData(detalle.getOperaciones(), 1, 1, table);
                                setearRowsColspanData(detalle.getUnidad(), 1, 1, table);
                                setearRowsColspanData(detalle.getCarcteristicaTec(), 1, 1, table);
                                setearRowsColspanData(detalle.getPersonal(), 1, 1, table);
                                setearRowsColspanData(detalle.getMaquinariaMaterial(), 1, 1, table);          
                                contador++;
                            }
                        
                    }
                }
            }

        } catch (Exception e) {
           log.error("ArchivoPGMFServiceImpl - createActividadAprovechamientoOperaPOCC "+e.getMessage());
        }
        return table;
    }


    public  PdfPTable createActividadSilviculturalTratamientosPOCC(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        try {
            PdfPCell cell;
            float[] medidaCeldas = { 1.40f, 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);
            table.setHeaderRows(1);

            List<ActividadSilviculturalDto> lstActSilvicultural2 = new ArrayList<>();
            ActividadSilviculturalDto actividadSilviculturalDto = new ActividadSilviculturalDto();
            actividadSilviculturalDto.setIdPlanManejo(idPlanManejo);
            actividadSilviculturalDto.setCodigoTipo("POCC");
            List<ActividadSilviculturalDto> itemsTB = (List<ActividadSilviculturalDto>)
                    actividadSilviculturalRepository.listarActividadSilvicultural(actividadSilviculturalDto).getData();

            if(itemsTB!= null && !itemsTB.isEmpty()){
                ActividadSilviculturalDto param = new ActividadSilviculturalDto();
                for(ActividadSilviculturalDto itemTB : itemsTB){
                    param.setIdActividadSilvicultural(itemTB.getIdActividadSilvicultural());
                    itemTB.setListaDetalle((List<ActividadSilviculturalDetalleDto>)
                            actividadSilviculturalRepository.listarActividadSilviculturalDetalle(param).getData());
                    lstActSilvicultural2.add(itemTB);
                }
            }

           // setearRowsColspanStatic("Localización del Área a tratar silviculturalmente", 1, 1, table);
          //  setearRowsColspanStatic("Parcela de corta N° 01", 1, 1, table);
 

            if(lstActSilvicultural2!=null && !lstActSilvicultural2.isEmpty()) {

                List<ActividadSilviculturalDto> lstListaFil = lstActSilvicultural2.stream()
                        .filter(eval -> eval.getMonitoreo()!=null &&   eval.getMonitoreo().equals("B")).collect(Collectors.toList());

                if(lstListaFil!=null && !lstListaFil.isEmpty()) {
                    List<ActividadSilviculturalDetalleDto> lstListaDetalle = new ArrayList<>();
                    if (lstListaFil.size() > 0) {
                        ActividadSilviculturalDto PGMFEVALI = lstListaFil.get(0);
                        lstListaDetalle = PGMFEVALI.getListaDetalle();
                    }
                    if(lstListaDetalle!=null && !lstListaDetalle.isEmpty()) {
                            for (ActividadSilviculturalDetalleDto detalle : lstListaDetalle) {
                                setearRowsColspanData(detalle.getTratamiento(), 1, 1, table);
                                setearRowsColspanData(detalle.getDescripcionDetalle(), 1, 1, table);                 
                            }
                    }
                }
            }            
        } catch (Exception e) {
           log.error("ArchivoPGMFServiceImpl - createActividadSilviculturalTratamientosPOCC"+e.getMessage());
        }

        return table;
    }


    public  PdfPTable createActividadSilviculturalEnriqPOCC(PdfWriter writer,List<ActividadSilviculturalDto> lstListaFil) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
 

        List<ActividadSilviculturalDto> valActividad = lstListaFil.stream().filter(v -> v.getActividad().equals("S")).collect(Collectors.toList());
        List<ActividadSilviculturalDto> valActividadFinal = new ArrayList<>();
        if(valActividad!=null && !valActividad.isEmpty()) {

            for (ActividadSilviculturalDto valAct : valActividad){
                ActividadSilviculturalDto param = null;
                param = new ActividadSilviculturalDto();
                param.setIdActividadSilvicultural(valAct.getIdActividadSilvicultural());
                List<ActividadSilviculturalDetalleDto> result = (List<ActividadSilviculturalDetalleDto>) actividadSilviculturalRepository.listarActividadSilviculturalDetalle(param).getData();
                valAct.setListaDetalle(result);
                valActividadFinal.add(valAct);
            }

            List<ActividadSilviculturalDetalleDto> lstListaDetalle = new ArrayList<>();
            if (valActividadFinal.size() > 0) {
                ActividadSilviculturalDto PGMFEVALI = valActividadFinal.get(0);
                lstListaDetalle = PGMFEVALI.getListaDetalle();
            }

            if(lstListaDetalle!=null && !lstListaDetalle.isEmpty()) {
                for (ActividadSilviculturalDetalleDto detalle : lstListaDetalle) {
                    setearRowsColspanData(detalle.getTratamiento(), 1, 1, table);
                    setearRowsColspanData(detalle.getDescripcionDetalle(), 1, 1, table);  
                }
            }
        }
        return table;
    }


    public  PdfPTable createEvaluacionAmbientalA(PdfWriter writer,Integer idPlanManejo, Document document) throws Exception {

        PdfPTable table =null;
        try {

            EvaluacionAmbientalActividadEntity actividadEntity = new EvaluacionAmbientalActividadEntity();
            actividadEntity.setIdPlanManejo(idPlanManejo);
            actividadEntity.setTipoActividad("FACTOR");
            List<EvaluacionAmbientalActividadEntity> lista = evaluacionAmbientalRepository.listarEvaluacionActividadFiltro(actividadEntity);
            String actividad="";
            int cantAprove=0,preApro=0,aprove=0,postAprov=0;
           
            if(lista!=null && !lista.isEmpty()){

            //------DATA-------//
            EvaluacionAmbientalActividadEntity ev = new EvaluacionAmbientalActividadEntity();
            ev.setIdPlanManejo(idPlanManejo);
            ev.setTipoActividad("FACTOR");

            List<EvaluacionAmbientalActividadEntity> listaFactor = evaluacionAmbientalRepository
                    .listarEvaluacionActividadFiltro(ev);

            EvaluacionAmbientalAprovechamientoEntity eval = new EvaluacionAmbientalAprovechamientoEntity();
            eval.setIdPlanManejo(idPlanManejo);
            eval.setTipoAprovechamiento("");

            List<EvaluacionAmbientalAprovechamientoEntity> listaActividades = evaluacionAmbientalRepository
                    .listarEvaluacionAprovechamientoFiltro(eval);

            List<EvaluacionAmbientalAprovechamientoEntity> listaPreAprovechamiento = new ArrayList<>();
            List<EvaluacionAmbientalAprovechamientoEntity> listaAprovechamiento = new ArrayList<>();
            List<EvaluacionAmbientalAprovechamientoEntity> listaPostAprovechamiento = new ArrayList<>();
            if (listaActividades!=null && listaActividades.size()>0) {
                listaPreAprovechamiento = listaActividades.stream()
                .filter(c -> c.getTipoAprovechamiento() != null && c.getTipoAprovechamiento().equals("PREAPR"))
                .collect(Collectors.toList());

                listaAprovechamiento = listaActividades.stream()
                        .filter(c -> c.getTipoAprovechamiento() != null && c.getTipoAprovechamiento().equals("APROVE"))
                        .collect(Collectors.toList());

                listaPostAprovechamiento = listaActividades.stream()
                        .filter(c -> c.getTipoAprovechamiento() != null && c.getTipoAprovechamiento().equals("POSTAP"))
                        .collect(Collectors.toList());
            }

            EvaluacionAmbientalDto evalDto = new EvaluacionAmbientalDto();
            evalDto.setIdPlanManejo(idPlanManejo);
            List<EvaluacionAmbientalDto> listaRespuesta = evaluacionAmbientalRepository.listarEvaluacionAmbiental(evalDto);

            List<EvaluacionAmbientalAprovechamientoEntity> listaActividadesTab2 = listaActividades.stream()
                    .filter(c -> c.getNombreAprovechamiento() != null && !c.getNombreAprovechamiento().equals(""))
                    .collect(Collectors.toList());

            List<EvaluacionAmbientalAprovechamientoEntity> listaActividadesTab3 = listaActividades.stream()
                    .filter(c -> c.getImpacto() != null && !c.getImpacto().equals(""))
                    .collect(Collectors.toList());

            List<EvaluacionAmbientalAprovechamientoEntity> listaActividadesTab4 = listaActividades.stream()
                    .filter(c -> c.getContingencia() != null && !c.getContingencia().equals(""))
                    .collect(Collectors.toList());

            //----------------//

                //  Rectangle two = new Rectangle(842.0F,595.0F);
                //  document.setPageSize(two);
                // document.setMargins(40, 40, 40, 40);
                //  document.newPage();
                //  document.add(new Paragraph("\r\n"));

            Integer numPre = listaPreAprovechamiento.size()==0?1:listaPreAprovechamiento.size();
            Integer numAprov = listaAprovechamiento.size()==0?1:listaAprovechamiento.size();
            Integer numPost = listaPostAprovechamiento.size()==0?1:listaPostAprovechamiento.size(); 
            Integer dina = numPre + numAprov + numPost ;

            table = new PdfPTable(dina + 3);



                float[] values = new float[dina + 3];

                values[0] = 55;
                values[1] = 55;
                values[2] = 35;


                for (int i = 3; i < values.length - 1; i++) {
                    values[i] = 35;
                }


                values[values.length - 1] = 410;
                table.setWidths(values);



                table.setWidthPercentage(95);

            /**listaFactor, listaPreAprovechamiento, listaAprovechamiento,
                    listaPostAprovechamiento, listaRespuesta, */

            
            setearRowsColspanStatic("IDENTIFICACION DE IMPACTOS AMBIENTALES",1, (dina +3), table);
            setearRowsVerticalColspanStatic("Factores Ambientales", 3, 1, table);
            setearRowsVerticalColspanStatic("Caracterización de Impactos", 3, 1, table);
            setearRowsColspanStatic("Actividades",1,dina,table);
            setearRowsVerticalColspanStatic_("Medidas de Mitigación", 3, 1, table);
            setearRowsColspanStatic("Pre Aprovechamiento",1, numPre, table);
            setearRowsColspanStatic("Aprovechamiento",1, numAprov, table);
            setearRowsColspanStatic("Post Aprovechamiento",1, numPost, table);

            if(listaPreAprovechamiento.size()==0) {
                setearBodyStatic("",1,table);
            }else{
                for (EvaluacionAmbientalAprovechamientoEntity e : listaPreAprovechamiento) {
                    setearBodyVerticalStatic(e.getNombreAprovechamiento()==null?"":e.getNombreAprovechamiento(),1, table);
                }
            }

            if(listaAprovechamiento.size()==0) {
                setearBodyStatic("", 1, table);
            }else{
                for (EvaluacionAmbientalAprovechamientoEntity e : listaAprovechamiento) {
                    setearBodyVerticalStatic(e.getNombreAprovechamiento()==null?"":e.getNombreAprovechamiento(),1, table);
                }
            }


            if(listaPostAprovechamiento.size()==0){
                setearBodyStatic("", 1, table);
            }else{
                for (EvaluacionAmbientalAprovechamientoEntity e : listaPostAprovechamiento) {
                    setearBodyVerticalStatic(e.getNombreAprovechamiento()==null?"":e.getNombreAprovechamiento(),1, table);
                }
            }

            String info[]={"ALTO","MEDIO","BAJO",};

            if(listaFactor!=null && listaFactor.size()!=0){
                Integer cont = 0; Integer i = 0;

                for (EvaluacionAmbientalActividadEntity e : listaFactor) {

                        if(cont%3==0) setearRowsColspanData(e.getNombreActividad(),3,1,table);
                        //setearRowsColspanStatic(e.getMedidasControl()==null?"":e.getMedidasControl(),1,1,table);
                        setearRowsColspanStatic(info[i], 1, 1, table); i++; if(i==3)i=0;

                        if(listaPreAprovechamiento.size()==0){
                            setearBodyData("", 1, table);
                        }else{
                            for (EvaluacionAmbientalAprovechamientoEntity det : listaPreAprovechamiento) {
                                setearRowsColspanData(getRespuestaImpactAmb(e, listaRespuesta, det.getIdEvalAprovechamiento()),1,1,table);                       
                            }
                        }

                        if(listaAprovechamiento.size()==0){
                            setearBodyData("", 1, table);
                        }else{
                            for (EvaluacionAmbientalAprovechamientoEntity det : listaAprovechamiento) {
                                setearRowsColspanData(getRespuestaImpactAmb(e, listaRespuesta, det.getIdEvalAprovechamiento()),1,1,table);                       
                            }
                        }
                        
                        if(listaPostAprovechamiento.size()==0){
                            setearBodyData("", 1, table);
                        }else{
                            for (EvaluacionAmbientalAprovechamientoEntity det : listaPostAprovechamiento) {
                                setearRowsColspanData(getRespuestaImpactAmb(e, listaRespuesta, det.getIdEvalAprovechamiento()),1,1,table);               
                            } 
                        }
                                                                

                        setearBodyData(e.getMedidasMonitoreo()==null?"":e.getMedidasMonitoreo(),1, table);
                        cont++;
                    }    
            }

            return table;
    
            }else{
                table = new PdfPTable(6);
                PdfPCell cell;
                float[] values = new float[6];
                for (int j = 0; j < values.length; j++) {
                    if (j == 0 ) {
                        values[j] = 80;
                    }else if(j>0 && j<values.length-2) {
                        values[j] = 60;
                    }else  {
                        values[j] = 40;
                    }
                }

                cell = new PdfPCell(new Paragraph("IDENTIFICACIÓN DE IMPACTOS AMBIENTALES",cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(6);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Factores ambientales",cabecera));
                cell.setFixedHeight(40);
                cell.setRotation(90); // Rotación del texto
                cell.setRowspan(3);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Caracterización de impactos",cabecera));
                cell.setFixedHeight(40);
                cell.setRotation(90); // Rotación del texto
                cell.setRowspan(3);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Actividades",cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(cantAprove);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Medidas de Mitigación",cabecera));
                cell.setFixedHeight(40);
                cell.setRowspan(3);
                cell.setRotation(90); // Rotación del texto
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Pre \nAprovechamiento",cabecera));
                cell.setFixedHeight(40);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Aprovechamiento",cabecera));
                cell.setFixedHeight(40);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Post \nAprovechamiento",cabecera));
                cell.setFixedHeight(40);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("",cabecera));
                cell.setFixedHeight(40);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("",cabecera));
                cell.setFixedHeight(40);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("",cabecera));
                cell.setFixedHeight(40);
                table.addCell(cell);
            }            
                
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createEvaluacionAmbientalA"+e.getMessage());
        }

        return table;

    }




    public  PdfPTable createPlanAccionEvaluacionImpactoAmbiental(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        try {

            table.setWidthPercentage(95);
            table.setHeaderRows(2);

            setearRowsColspanStatic("Acción preventivo corrector", 1, 3, table);
            setearRowsColspanStatic("Actividades", 1, 1, table);
            setearRowsColspanStatic("Descripción del Impacto", 1, 1, table);
            setearRowsColspanStatic("Medidas de control ambiental", 1, 1, table);

     
            //8.2 Plan de Accion Preventivo-Corrector 18 POAPRO
            EvaluacionAmbientalAprovechamientoEntity eaae = new EvaluacionAmbientalAprovechamientoEntity();
            eaae.setIdPlanManejo(idPlanManejo);
            eaae.setTipoAprovechamiento("");
            List<EvaluacionAmbientalAprovechamientoEntity> lstEvaluacion = evaluacionAmbientalRepository.listarEvaluacionAprovechamientoFiltro(eaae);
            if(lstEvaluacion!=null && !lstEvaluacion.isEmpty()){
                List<EvaluacionAmbientalAprovechamientoEntity> lstPlanAccion = lstEvaluacion.stream()
                        .filter(p-> p.getCodTipoAprovechamiento()!=null && p.getCodTipoAprovechamiento().equals("POAPRO")).collect(Collectors.toList());

                // lstPlanAccion = lstPlanAccion.stream()
                //         .filter(p-> p.getIdPadreEval()!=null).collect(Collectors.toList());
                if(lstPlanAccion!=null && !lstPlanAccion.isEmpty()) {
                    for (EvaluacionAmbientalAprovechamientoEntity detalle : lstPlanAccion) {
                        setearRowsColspanData(detalle.getNombreAprovechamiento(), 1, 1, table);
                        setearRowsColspanData(detalle.getImpacto(), 1, 1, table);
                        setearRowsColspanData(detalle.getMedidasControl(), 1, 1, table);
               
                    }
                }
            }            
            
        } catch (Exception e) {
          log.error("ArchivoPGMFServiceImpl - createPlanAccionEvaluacionImpactoAmbiental"+e.getMessage());
        }
        return table;
    }


    public  PdfPTable createPlanVigilanciaEvaluacionImpactoAmbiental(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(5);

        try {


                table.setWidthPercentage(95);
                table.setHeaderRows(1);
                float[] values = new float[5];
                values[0] = 76;
                values[1] = 144;
                values[2] = 144;
                values[3] = 144;
                values[4] = 76;

                table.setWidths(values);

            log.info("createPlanVigilanciaEvaluacionImpactoAmbiental 1");
            table.setWidthPercentage(95);
            table.setHeaderRows(1);

            setearRowsColspanStatic("Descripción de \n impactos", 1, 1, table);
            setearRowsColspanStatic("Medidas de control \n  ambiental", 1, 1, table);
            setearRowsColspanStatic("Medidas de control \n  monitoreo", 1, 1, table);
            setearRowsColspanStatic("Frecuencia", 1, 1, table);
            setearRowsColspanStatic("Responsable", 1, 1, table);

            List<EvaluacionAmbientalAprovechamientoEntity> lst83 = new ArrayList<>();


            //8.2 Plan de Accion Preventivo-Corrector 18 POAPRO
            EvaluacionAmbientalAprovechamientoEntity eaae = new EvaluacionAmbientalAprovechamientoEntity();
            eaae.setIdPlanManejo(idPlanManejo);
            eaae.setTipoAprovechamiento("");
            List<EvaluacionAmbientalAprovechamientoEntity> listaEvaluacion82 = evaluacionAmbientalRepository.listarEvaluacionAprovechamientoFiltro(eaae);
            if(listaEvaluacion82!=null && !listaEvaluacion82.isEmpty()){
                listaEvaluacion82 = listaEvaluacion82.stream()
                        .filter(p-> p.getCodTipoAprovechamiento()!=null && p.getCodTipoAprovechamiento().equals("POAPRO")).collect(Collectors.toList());

                listaEvaluacion82 = listaEvaluacion82.stream()
                        .filter(p-> p.getIdPadreEval()!=null).collect(Collectors.toList()); 
            }                  
 

            log.info("createPlanVigilanciaEvaluacionImpactoAmbiental 2");
            //8.3 Plan de Accion Preventivo-Corrector 18 POAPRO
            eaae = new EvaluacionAmbientalAprovechamientoEntity();
            eaae.setIdPlanManejo(idPlanManejo);
            eaae.setTipoAprovechamiento("");
            List<EvaluacionAmbientalAprovechamientoEntity> lstEvaluacion = evaluacionAmbientalRepository.listarEvaluacionAprovechamientoFiltro(eaae);
            List<EvaluacionAmbientalAprovechamientoEntity> lstPlanAccion =  new ArrayList<>();
            if(lstEvaluacion!=null && !lstEvaluacion.isEmpty()){
                 lstPlanAccion = lstEvaluacion.stream()
                        .filter(p-> p.getCodTipoAprovechamiento()!=null && p.getCodTipoAprovechamiento().equals("EIAPVSA")).collect(Collectors.toList());

                if(lstPlanAccion!=null && !lstPlanAccion.isEmpty()) {
                    //8.3 Plan de Vigilancia y Seguimiento Ambiental 19 POAPRO
                    lstPlanAccion = lstPlanAccion.stream()
                            .filter(p-> p.getImpacto()!=null && !p.getImpacto().trim().equals("")).collect(Collectors.toList());
       
                    log.info("createPlanVigilanciaEvaluacionImpactoAmbiental lstPlanAccion> "+lstPlanAccion.size());
                }

                
            }

            

            if (listaEvaluacion82!=null && !listaEvaluacion82.isEmpty()) {

                for (EvaluacionAmbientalAprovechamientoEntity e : listaEvaluacion82) {                    
                    List<EvaluacionAmbientalAprovechamientoEntity> pp =   lstPlanAccion.stream()
                            .filter(p-> p.getIdPadreEval()!=null && p.getIdPadreEval().equals(e.getIdEvalAprovechamiento())).collect(Collectors.toList());

                    if (pp!=null && !pp.isEmpty()) {                        
                    }else{
                        lst83.add(e);
                    }
                }               
            }

            log.info("createPlanVigilanciaEvaluacionImpactoAmbiental 3");
            if (lstPlanAccion!=null && !lstPlanAccion.isEmpty()) {
                for (EvaluacionAmbientalAprovechamientoEntity e : lstPlanAccion) {
                    lst83.add(e);
                }
                log.info("createPlanVigilanciaEvaluacionImpactoAmbiental lst83> "+lst83.size());
            }             

            if(lst83!=null && !lst83.isEmpty()) {
             //8.3 Plan de Vigilancia y Seguimiento Ambiental 19 POAPRO
                lst83 = lst83.stream()
                     .filter(p-> p.getEliminado()==null || !p.getEliminado()).collect(Collectors.toList());
       
            }

            if (lst83!=null && !lst83.isEmpty()) {

                for (EvaluacionAmbientalAprovechamientoEntity e : lst83) {
                    
                    setearRowsColspanData(e.getImpacto(), 1, 1, table);
                    setearRowsColspanData(e.getMedidasControl(), 1, 1, table);
                    setearRowsColspanData(e.getMedidasMonitoreo(), 1, 1, table);
                    setearRowsColspanData(e.getFrecuencia(), 1, 1, table);
                    setearRowsColspanData(e.getResponsable(), 1, 1, table);
                 }
                
            }

            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createPlanVigilanciaEvaluacionImpactoAmbiental"+e.getMessage());
        }       

        return table;
    }


    public  PdfPTable createPlanContingenciaEvaluacionImpactoAmbiental(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        try {
            
            table.setWidthPercentage(95);
            table.setHeaderRows(2);
 
            setearRowsColspanStatic("Plan de Contingencia ambiental", 1, 3, table);
            setearRowsColspanStatic("CONTINGENCIA", 1, 1, table);
            setearRowsColspanStatic("ACCIONES A REALIZAR", 1, 1, table);
            setearRowsColspanStatic("RESPONSABLE", 1, 1, table);
 

            //8.2 Plan de Accion Preventivo-Corrector 18 POAPRO
            EvaluacionAmbientalAprovechamientoEntity eaae = new EvaluacionAmbientalAprovechamientoEntity();
            eaae.setIdPlanManejo(idPlanManejo);
            eaae.setTipoAprovechamiento("");
            List<EvaluacionAmbientalAprovechamientoEntity> lstEvaluacion = evaluacionAmbientalRepository.listarEvaluacionAprovechamientoFiltro(eaae);
            if(lstEvaluacion!=null && !lstEvaluacion.isEmpty()){
                List<EvaluacionAmbientalAprovechamientoEntity> lstPlanContingencia = lstEvaluacion.stream()
                        .filter(p->p.getCodTipoAprovechamiento()!=null && p.getCodTipoAprovechamiento().equals("POEAPR")).collect(Collectors.toList());

                    if(lstPlanContingencia!=null && !lstPlanContingencia.isEmpty()) {
                        for (EvaluacionAmbientalAprovechamientoEntity detalle : lstPlanContingencia) {
                            setearRowsColspanData(detalle.getContingencia(), 1, 1, table);
                            setearRowsColspanData(detalle.getAcciones(), 1, 1, table);
                            setearRowsColspanData(detalle.getResponsableSecundario(), 1, 1, table);                 
                        }
                    }
            }            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createPlanContingenciaEvaluacionImpactoAmbiental"+e.getMessage());
        }       

        return table;
    }


    public  PdfPTable createMonitoreoPGMFA(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(6);

        try {

            table.setWidthPercentage(95);
            table.setHeaderRows(1);

            float[] values = new float[6];
            values[0] = 90;
            values[1] = 90;
            values[2] = 150;
            values[3] = 90;
            values[4] = 90;
            values[5] = 90;

            table.setWidths(values);


            PdfPCell cell; 

            //9  Monitoreo 21
            List<MonitoreoEntity> lstMonitoreoPOCC = monitoreoRepository.listarMonitoreoPOCC(idPlanManejo,"POCC");

            setearRowsColspanStatic("Monitoreo", 1, 1, table);
            setearRowsColspanStatic("Operaciones", 1, 1, table);
            setearRowsColspanStatic("Descripción", 1, 1, table);
            setearRowsColspanStatic("Indicador", 1, 1, table);
            setearRowsColspanStatic("Frecuencia", 1, 1, table);
            setearRowsColspanStatic("Responsable", 1, 1, table);
         
            String operaciones = "";
            List<MonitoreoDetalleEntity> lstListaDetalle = new ArrayList<>();
            if(lstMonitoreoPOCC!=null && !lstMonitoreoPOCC.isEmpty()) {
                for (MonitoreoEntity detalle : lstMonitoreoPOCC) {

                    setearRowsColspanData(detalle.getMonitoreo(), 1, 1, table);
 
                    List<MonitoreoEntity> lstListaCate = lstMonitoreoPOCC.stream()
                            .filter(eval -> eval.getIdMonitoreo()!=null && detalle.getIdMonitoreo()!=null && eval.getIdMonitoreo() == detalle.getIdMonitoreo())
                            .collect(Collectors.toList());
                    if(lstListaCate!=null && !lstListaCate.isEmpty()) {
                        if (lstListaCate.size() > 0) {
                            MonitoreoEntity PGMFEVALI = lstListaCate.get(0);
                            lstListaDetalle = PGMFEVALI.getLstDetalle();
                        }
                        operaciones = "";
                        if (lstListaDetalle.size() > 0) {
                            for (MonitoreoDetalleEntity detalleEntity2 : lstListaDetalle) {
                                operaciones += "* "+detalleEntity2.getOperacion() + "\n";
                            }
                        }
                    }
                    
                    setearRowsColspanData(operaciones, 1, 1, table);
                    setearRowsColspanData(detalle.getDescripcion(), 1, 1, table);
                    setearRowsColspanData(detalle.getIndicador(), 1, 1, table);
                    setearRowsColspanData(detalle.getFrecuencia(), 1, 1, table);
                    setearRowsColspanData(detalle.getResponsable(), 1, 1, table);            
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createMonitoreoPGMFA"+e.getMessage());
        }
        return table;
    }


    public  PdfPTable createParticipacionComunalPOCC(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        try {
            
            
            table.setWidthPercentage(95);
            table.setHeaderRows(1);
            PdfPCell cell; 

            //10 Participación ciudadana 22 deberia ser 10.3
            ParticipacionComunalParamEntity participacion = new ParticipacionComunalParamEntity();
            participacion.setIdPlanManejo(idPlanManejo);
            participacion.setCodTipoPartComunal("POCCPO");
            ResultEntity<ParticipacionComunalEntity> lstParticipacionComunal =
                    participacionComunalRepository.listarParticipacionComunalCaberaDetalle(participacion);

            setearRowsColspanStaticLeft("Actividades", 1, 1, table);
       

            if(lstParticipacionComunal!=null && lstParticipacionComunal.getData()!=null) {
                if(lstParticipacionComunal!=null) {
                    List<ParticipacionComunalDetEntity> lstListaDetalle = new ArrayList<>();
                    if (lstParticipacionComunal.getData().size() > 0) {
                        ParticipacionComunalEntity PGMFEVALI = lstParticipacionComunal.getData().get(0);
                        lstListaDetalle = PGMFEVALI.getLstDetalle();
                    }
                    if(lstListaDetalle!=null && !lstListaDetalle.isEmpty()) {
                        for (ParticipacionComunalDetEntity detalle : lstListaDetalle) {
                            setearRowsColspanData(detalle.getActividad(), 1, 1, table);                     
                        }
                    }
                }
            }            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createParticipacionComunalPOCC"+e.getMessage());
        }
        return table;
    }



    public  PdfPTable createParticipacionComunalPOCC2(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(1);
        try {

            
            table.setWidthPercentage(95);
            table.setHeaderRows(1);
            PdfPCell cell; 

            //10 Participación ciudadana 22 deberia ser 10.3
            ParticipacionComunalParamEntity participacion = new ParticipacionComunalParamEntity();
            participacion.setIdPlanManejo(idPlanManejo);
            participacion.setCodTipoPartComunal("POCCGF");
            ResultEntity<ParticipacionComunalEntity> lstParticipacionComunal = participacionComunalRepository.listarParticipacionComunalCaberaDetalle(participacion);

            setearRowsColspanStaticLeft("Actividades", 1, 1, table);
 
            if(lstParticipacionComunal!=null && lstParticipacionComunal.getData()!=null) {
                if(lstParticipacionComunal!=null) {
                    List<ParticipacionComunalDetEntity> lstListaDetalle = new ArrayList<>();
                    if (lstParticipacionComunal.getData().size() > 0) {
                        ParticipacionComunalEntity PGMFEVALI = lstParticipacionComunal.getData().get(0);
                        lstListaDetalle = PGMFEVALI.getLstDetalle();
                    }
                    if(lstListaDetalle!=null && !lstListaDetalle.isEmpty()) {
                        for (ParticipacionComunalDetEntity detalle : lstListaDetalle) {
                             setearRowsColspanData(detalle.getActividad(), 1, 1, table);        
                
                        }
                    }
                }
            }            
            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createParticipacionComunalPOCC2"+e.getMessage());
        }

        return table;
    }



    public  PdfPTable createParticipacionComunalPOCC3(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(4);

        try {

            table.setWidthPercentage(95);
            table.setHeaderRows(1);

            //10 Participación ciudadana 22 deberia ser 10.3
            ParticipacionComunalParamEntity participacion = new ParticipacionComunalParamEntity();
            participacion.setIdPlanManejo(idPlanManejo);
            participacion.setCodTipoPartComunal("POCCPC");
            ResultEntity<ParticipacionComunalEntity> lstParticipacionComunal = participacionComunalRepository.listarParticipacionComunalCaberaDetalle(participacion);

            setearRowsColspanStatic("Mecanismos de participación", 1, 1, table);
            setearRowsColspanStatic("Metodología", 1, 1, table);
            setearRowsColspanStatic("Lugar", 1, 1, table);
            setearRowsColspanStatic("Fecha", 1, 1, table);
 

            if(lstParticipacionComunal!=null && lstParticipacionComunal.getData()!=null) {
                if(lstParticipacionComunal!=null) {
                    List<ParticipacionComunalDetEntity> lstListaDetalle = new ArrayList<>();
                    if (lstParticipacionComunal.getData().size() > 0) {
                        ParticipacionComunalEntity PGMFEVALI = lstParticipacionComunal.getData().get(0);
                        lstListaDetalle = PGMFEVALI.getLstDetalle();
                    }
                    if(lstListaDetalle!=null && !lstListaDetalle.isEmpty()) {
                        for (ParticipacionComunalDetEntity detalle : lstListaDetalle) {
                            setearRowsColspanData(detalle.getActividad(), 1, 1, table);
                            setearRowsColspanData(detalle.getMetodologia(), 1, 1, table);
                            setearRowsColspanData(detalle.getLugar(), 1, 1, table);
                            setearRowsColspanData(FechaUtil.obtenerFechaString(detalle.getFecha(), "dd/MM/yyyy"), 1, 1, table);                        
                        }
                    }
                }
            }            
            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createParticipacionComunalPOCC3"+e.getMessage());
        }

        return table;
    }


    public  PdfPTable createCapacitacionPOCC(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(7);
        try {

           
            table.setWidthPercentage(95);
            table.setHeaderRows(1);
            float[] values = new float[7];
            values[0] = 45;
            values[1] = 190;
            values[2] = 90;
            values[3] = 90;
            values[4] = 90;
            values[5] = 90;
            values[6] = 90;
            table.setWidths(values);
 
 
            //11 CAPACITACION 23
            CapacitacionDto capacitacion = new CapacitacionDto();
            capacitacion.setIdPlanManejo(idPlanManejo);
            capacitacion.setCodTipoCapacitacion("POCC");
            List<CapacitacionDto> lstCapacitacion = capacitacionRepository.ListarCapacitacion(capacitacion);

            ParametroDto parametroDto = new ParametroDto();
            parametroDto.setPrefijo("TIPOMODACAPA");
            List<ParametroEntity> lista = genericoRepository.listarParametroPorPrefijo(parametroDto);            

            setearRowsColspanStatic("Item", 1, 1, table);
            setearRowsColspanStatic("Temas o actividades", 1, 1, table);
            setearRowsColspanStatic("Personal a capacitar", 1, 1, table);
            setearRowsColspanStatic("Modalidad de capacitación", 1, 1, table);
            setearRowsColspanStatic("Lugar", 1, 1, table);
            setearRowsColspanStatic("Periodo", 1, 1, table);
            setearRowsColspanStatic("Responsable", 1, 1, table);
 

            int contador=1;
            String temas="";
            if(lstCapacitacion!=null && !lstCapacitacion.isEmpty()) {
                for (CapacitacionDto detalle : lstCapacitacion) {

                    for (CapacitacionDetalleEntity t : detalle.getListCapacitacionDetalle()) {
                        temas += t.getActividad() != null ? "* "+t.getActividad() + "\n" : "";
                    }

                    setearRowsColspanData(contador+"", 1, 1, table);
                    setearRowsColspanData(detalle.getTema(), 1, 1, table);
                    setearRowsColspanData(detalle.getPersonaCapacitar(), 1, 1, table);
                    setearRowsColspanData(buscarCodigoParametro(lista, detalle.getIdTipoModalidad()+""), 1, 1, table);
                    setearRowsColspanData(detalle.getLugar(), 1, 1, table);
                    setearRowsColspanData(detalle.getPeriodo(), 1, 1, table);
                    setearRowsColspanData(detalle.getResponsable(), 1, 1, table);

                    contador++;
                }
            }            
            
        } catch (Exception e) {
           log.error("ArchivoPGMFServiceImpl - createCapacitacionPOCC"+e.getMessage());
        }
        return table;
    }



    public  PdfPTable createRentabilidad2(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(1);
        try {            
            table.setWidthPercentage(95);
     
            PlanManejoEntity pme = new PlanManejoEntity();
            pme.setIdPlanManejo(idPlanManejo);
            pme.setCodigoParametro("POCC");
            List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>)
                    rentabilidadManejoForestalRepository.ListarRentabilidadManejoForestal(pme).getData();

         
            if(lstRMF!=null) {

                List<RentabilidadManejoForestalDto> lstIngresos = lstRMF.stream().filter(p -> p.getIdTipoRubro()!=null && p.getIdTipoRubro() == 3).collect(Collectors.toList());
                if(lstIngresos!=null && !lstIngresos.isEmpty()) {
                    for (RentabilidadManejoForestalDto renta : lstIngresos) {
                        setearRowsColspanData(renta.getDescripcion(), 1, 1, table);                     
                    }
                }
            }            
            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createRentabilidad2"+e.getMessage());
        }


        return table;
    }

    public  PdfPTable createRentabilidadIngresos(List<RentabilidadManejoForestalDto> lstIngresos_, PdfWriter writer,Integer idPlanManejo) throws Exception {



        List<Integer> lstAnios = lstIngresos_.stream()
                .flatMap(a -> a.getListRentabilidadManejoForestalDetalle().stream())
                .map(RentabilidadManejoForestalDetalleEntity::getAnio)
                .distinct()
                .sorted()
                .collect(Collectors.toList());


        lstIngresos_.forEach(a -> a.getListRentabilidadManejoForestalDetalle().forEach(b -> lstAnios.add(b.getAnio())));
        List<Integer> lstAniosFinal = lstAnios.stream().sorted(Comparator.naturalOrder()).distinct()
                .collect(Collectors.toList());


        PdfPTable table = new PdfPTable((lstAniosFinal.toArray().length*12)+1);

        try {

            SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
            // Genera una tabla de dos columnas
      
            float[] values = new float[(lstAniosFinal.toArray().length*12)+1];
            for(int i=0;i<values.length;i++){
                if(i==0){
                    values[i] =40;
                }
                else{
                    values[i] =15;
                }
            }
            table.setWidths(values);
            table.setWidthPercentage(100);
            int size = 30;
            Font cabecera= new Font(Font.HELVETICA, 10f, Font.BOLD);
            Font subTitulo= new Font(Font.HELVETICA, 10f, Font.COURIER);
            Font contenido= new Font(Font.HELVETICA, 9f, Font.COURIER); 

            setearRowsColspanStatic_12("RUBRO", 2, 1, table);
            Integer anio=1;
            for(int i=0;i<lstAniosFinal.toArray().length;i++){

                setearRowsColspanStatic_12("Año "+anio, 1, 12, table);
                anio++;
            }

            for(int i=0;i<lstAniosFinal.toArray().length;i++){


                setearRowsColspanStatic_12("1", 1, 1, table);
                setearRowsColspanStatic_12("2", 1, 1, table);
                setearRowsColspanStatic_12("3", 1, 1, table);
                setearRowsColspanStatic_12("4", 1, 1, table);
                setearRowsColspanStatic_12("5", 1, 1, table);
                setearRowsColspanStatic_12("6", 1, 1, table);
                setearRowsColspanStatic_12("7", 1, 1, table);
                setearRowsColspanStatic_12("8", 1, 1, table);
                setearRowsColspanStatic_12("9", 1, 1, table);
                setearRowsColspanStatic_12("10", 1, 1, table);
                setearRowsColspanStatic_12("11", 1, 1, table);
                setearRowsColspanStatic_12("12", 1, 1, table);


            }

            int i=0;
            PlanManejoEntity pme = new PlanManejoEntity();
            pme.setIdPlanManejo(idPlanManejo);
            pme.setCodigoParametro("POCC");

            ResultClassEntity resRentabilidad = rentabilidadManejoForestalRepository.ListarRentabilidadManejoForestal(pme);

            List<RentabilidadManejoForestalDto> lstRMF = new ArrayList<>();
            if (resRentabilidad!=null && resRentabilidad.getData()!=null) {
                lstRMF = (List<RentabilidadManejoForestalDto>)resRentabilidad.getData();
            }

            if(lstRMF!=null && lstRMF.size() > 0){

                List<RentabilidadManejoForestalDto> lstIngresos= lstRMF.stream().filter(p-> p.getIdTipoRubro()!=null && p.getIdTipoRubro()==1).collect(Collectors.toList());
                Double total1 = 0.00;
                Double total2 = 0.00;
                Double total3 = 0.00;
                Double total4 = 0.00;
                Double total5 = 0.00;
                Double total6 = 0.00;
                Double total7 = 0.00;
                Double total8 = 0.00;
                Double total9 = 0.00;
                Double total10 = 0.00;
                Double total11 = 0.00;
                Double total12 = 0.00;


                List<Double> listOfIngreso = new ArrayList<>();
                    for(RentabilidadManejoForestalDto renta : lstIngresos) {
                        setearRowsColspanData_12(renta.getRubro(), 1, 1, table);


                        Integer anioIngreso=1;

                        for(int z=0;z<lstAniosFinal.toArray().length;z++){

                            total1 = 0.00;
                            total2 = 0.00;
                            total3 = 0.00;
                            total4 = 0.00;
                            total5 = 0.00;
                            total6 = 0.00;
                            total7 = 0.00;
                            total8 = 0.00;
                            total9 = 0.00;
                            total10 = 0.00;
                            total11 = 0.00;
                            total12 = 0.00;

                            Integer finalAnioIngreso = anioIngreso;


                            List<RentabilidadManejoForestalDetalleEntity> lstListaDetalle = new ArrayList<>();
                            if (lstIngresos.size() > 0 && lstIngresos.size()>i) {
                                RentabilidadManejoForestalDto PGMFEVALI = lstIngresos.get(i);
                                lstListaDetalle = PGMFEVALI.getListRentabilidadManejoForestalDetalle();
                            }

                            if (lstListaDetalle != null && !lstListaDetalle.isEmpty()) {

                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) && p.getMes()!=null  && p.getMes() == 1).collect(Collectors.toList());
                                if(lstIngresosMes1.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total1+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total1);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) && p.getMes() == 2).collect(Collectors.toList());
                                if(lstIngresosMes2.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total2+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total2);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream().filter(p ->  p.getAnio().equals(finalAnioIngreso) && p.getMes() == 3).collect(Collectors.toList());
                                if(lstIngresosMes3.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total3+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total3);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream().filter(p ->  p.getAnio().equals(finalAnioIngreso) && p.getMes() == 4).collect(Collectors.toList());
                                if(lstIngresosMes4.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total4+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total4);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream().filter(p ->  p.getAnio().equals(finalAnioIngreso) && p.getMes() == 5).collect(Collectors.toList());
                                if(lstIngresosMes5.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total5+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total5);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream().filter(p ->  p.getAnio().equals(finalAnioIngreso) &&p.getMes() == 6).collect(Collectors.toList());
                                if(lstIngresosMes6.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total6+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total6);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream().filter(p ->  p.getAnio().equals(finalAnioIngreso) && p.getMes() == 7).collect(Collectors.toList());
                                if(lstIngresosMes7.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total7+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total7);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream().filter(p ->  p.getAnio().equals(finalAnioIngreso) && p.getMes() == 8).collect(Collectors.toList());
                                if(lstIngresosMes8.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total8+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total8);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) && p.getMes() == 9).collect(Collectors.toList());
                                if(lstIngresosMes9.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total9+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total9);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle.stream().filter(p ->  p.getAnio().equals(finalAnioIngreso) &&p.getMes() == 10).collect(Collectors.toList());
                                if(lstIngresosMes10.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total10+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total10);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) && p.getMes() == 11).collect(Collectors.toList());
                                if(lstIngresosMes11.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total11+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total11);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle.stream().filter(p ->  p.getAnio().equals(finalAnioIngreso) &&p.getMes() == 12).collect(Collectors.toList());
                                if(lstIngresosMes12.size()>0){
                                    for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12){
                                        setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                        total12+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                        listOfIngreso.add(total12);
                                    }
                                }else{
                                    setearRowsColspanData_12("", 1, 1, table);
                                    listOfIngreso.add(0.00);
                                }


                            } else {
                                setearRowsColspanData_12("", 1, 1, table);
                                setearRowsColspanData_12("", 1, 1, table);
                                setearRowsColspanData_12("", 1, 1, table);
                                setearRowsColspanData_12("", 1, 1, table);
                                setearRowsColspanData_12("", 1, 1, table);
                                setearRowsColspanData_12("", 1, 1, table);
                                setearRowsColspanData_12("", 1, 1, table);
                                setearRowsColspanData_12("", 1, 1, table);
                                setearRowsColspanData_12("", 1, 1, table);
                                setearRowsColspanData_12("", 1, 1, table);
                                setearRowsColspanData_12("", 1, 1, table);
                                setearRowsColspanData_12("", 1, 1, table);
                            }



                            anioIngreso++;



                        }



                        i++;



                    }




                    setearRowsColspanData_12("TOTAL", 1, 1, table);
                List<Double> sumResults = new ArrayList<>();
                int half = listOfIngreso.size() /  (lstAniosFinal.size()* 12);
                for (int aa = 0; aa < (lstAniosFinal.size()* 12); aa++) {

                    Double sum =0.00;


                //    if(listOfIngreso.size()>1){
                        for (int dd = 0; dd < (lstIngresos.size()); dd++) {

                            sum+=  listOfIngreso.get((12*lstAniosFinal.size())*dd+aa);

                        }
                 //   }
                 //   else{
                 //      sum+=  listOfIngreso.get(aa);
                //    }




                    sumResults.add(sum);
                }




                SaldoIngreso.addAll(sumResults);

                for(double ingreso : sumResults) {

                    setearRowsColspanData_12(convertDoubleToTwoDecimals(ingreso), 1, 1, table);
                }



            }

            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createRentabilidadIngresos"+e.getMessage());
        }



        return table;
    }

    public  PdfPTable createRentabilidadEgresos(List<RentabilidadManejoForestalDto> lstIngresos_,PdfWriter writer,Integer idPlanManejo) throws Exception {

        List<Integer> lstAnios = lstIngresos_.stream()
                .flatMap(a -> a.getListRentabilidadManejoForestalDetalle().stream())
                .map(RentabilidadManejoForestalDetalleEntity::getAnio)
                .distinct()
                .sorted()
                .collect(Collectors.toList());


        lstIngresos_.forEach(a -> a.getListRentabilidadManejoForestalDetalle().forEach(b -> lstAnios.add(b.getAnio())));
        List<Integer> lstAniosFinal = lstAnios.stream().sorted(Comparator.naturalOrder()).distinct()
                .collect(Collectors.toList());


        PdfPTable table = new PdfPTable((lstAniosFinal.toArray().length*12)+1);

        try {

            SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");


            float[] values = new float[(lstAniosFinal.toArray().length*12)+1];
            for(int i=0;i<values.length;i++){
                if(i==0){
                    values[i] =40;
                }
                else{
                    values[i] =15;
                }
            }
            table.setWidths(values);
            table.setWidthPercentage(100);
          
            Font cabecera= new Font(Font.HELVETICA, 10f, Font.BOLD);
            Font subTitulo= new Font(Font.HELVETICA, 10f, Font.COURIER);
            Font contenido= new Font(Font.HELVETICA, 9f, Font.COURIER);


            setearRowsColspanStatic_12("RUBRO", 2, 1, table);
            Integer anio=1;
            for(int i=0;i<lstAniosFinal.toArray().length;i++){

                setearRowsColspanStatic_12("Año "+anio, 1, 12, table);
                anio++;
            }
            for(int i=0;i<lstAniosFinal.toArray().length;i++){


                setearRowsColspanStatic_12("1", 1, 1, table);
                setearRowsColspanStatic_12("2", 1, 1, table);
                setearRowsColspanStatic_12("3", 1, 1, table);
                setearRowsColspanStatic_12("4", 1, 1, table);
                setearRowsColspanStatic_12("5", 1, 1, table);
                setearRowsColspanStatic_12("6", 1, 1, table);
                setearRowsColspanStatic_12("7", 1, 1, table);
                setearRowsColspanStatic_12("8", 1, 1, table);
                setearRowsColspanStatic_12("9", 1, 1, table);
                setearRowsColspanStatic_12("10", 1, 1, table);
                setearRowsColspanStatic_12("11", 1, 1, table);
                setearRowsColspanStatic_12("12", 1, 1, table);


            }

            int i=0;
            PlanManejoEntity pme = new PlanManejoEntity();
            pme.setIdPlanManejo(idPlanManejo);
            pme.setCodigoParametro("POCC");

            ResultClassEntity resRentabilidad = rentabilidadManejoForestalRepository.ListarRentabilidadManejoForestal(pme);

            List<RentabilidadManejoForestalDto> lstRMF = new ArrayList<>();
            if (resRentabilidad!=null && resRentabilidad.getData()!=null) {
                lstRMF = (List<RentabilidadManejoForestalDto>)resRentabilidad.getData();
            }

            if(lstRMF!=null && lstRMF.size() > 0){

                List<RentabilidadManejoForestalDto> lstEgresos= lstRMF.stream().filter(p-> p.getIdTipoRubro()!=null && p.getIdTipoRubro()==2).collect(Collectors.toList());

                Double total1 = 0.00;
                Double total2 = 0.00;
                Double total3 = 0.00;
                Double total4 = 0.00;
                Double total5 = 0.00;
                Double total6 = 0.00;
                Double total7 = 0.00;
                Double total8 = 0.00;
                Double total9 = 0.00;
                Double total10 = 0.00;
                Double total11 = 0.00;
                Double total12 = 0.00;
                List<Double> listOfIngreso = new ArrayList<>();
                for(RentabilidadManejoForestalDto renta : lstEgresos) {

                    setearRowsColspanData_12(renta.getRubro(), 1, 1, table);
                    Integer anioIngreso=1;


                    for(int z=0;z<lstAniosFinal.toArray().length;z++){

                        total1 = 0.00;
                        total2 = 0.00;
                        total3 = 0.00;
                        total4 = 0.00;
                        total5 = 0.00;
                        total6 = 0.00;
                        total7 = 0.00;
                        total8 = 0.00;
                        total9 = 0.00;
                        total10 = 0.00;
                        total11 = 0.00;
                        total12 = 0.00;

                        Integer finalAnioIngreso = anioIngreso;


                        List<RentabilidadManejoForestalDetalleEntity> lstListaDetalle = new ArrayList<>();
                        if (lstEgresos.size() > 0) {
                            RentabilidadManejoForestalDto PGMFEVALI = lstEgresos.get(i);
                            lstListaDetalle = PGMFEVALI.getListRentabilidadManejoForestalDetalle();
                        }

                        if (lstListaDetalle != null && !lstListaDetalle.isEmpty()) {
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresoMes1 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) && p.getMes()!=null  && p.getMes() == 1).collect(Collectors.toList());
                            if(lstEgresoMes1.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresoMes1){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total1+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total1);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);

                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresosMes2 = lstListaDetalle.stream().filter(p ->p.getAnio().equals(finalAnioIngreso) && p.getMes() == 2).collect(Collectors.toList());
                            if(lstEgresosMes2.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresosMes2){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total2+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total2);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);

                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresosMes3 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) && p.getMes() == 3).collect(Collectors.toList());
                            if(lstEgresosMes3.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresosMes3){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total3=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total3);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);

                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresosMes4 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) && p.getMes() == 4).collect(Collectors.toList());
                            if(lstEgresosMes4.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresosMes4){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total4+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total4);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);

                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresosMes5 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) && p.getMes() == 5).collect(Collectors.toList());
                            if(lstEgresosMes5.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresosMes5){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total5+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total5);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);

                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresosMes6 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) &&p.getMes() == 6).collect(Collectors.toList());
                            if(lstEgresosMes6.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresosMes6){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total6+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total6);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresosMes7 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) && p.getMes() == 7).collect(Collectors.toList());
                            if(lstEgresosMes7.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresosMes7){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total7+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total7);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresosMes8 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) && p.getMes() == 8).collect(Collectors.toList());
                            if(lstEgresosMes8.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresosMes8){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total8+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total8);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresosMes9 = lstListaDetalle.stream().filter(p -> p.getAnio().equals(finalAnioIngreso) &&p.getMes() == 9).collect(Collectors.toList());
                            if(lstEgresosMes9.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresosMes9){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total9+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total9);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresosMes10 = lstListaDetalle.stream().filter(p ->p.getAnio().equals(finalAnioIngreso) && p.getMes() == 10).collect(Collectors.toList());
                            if(lstEgresosMes10.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresosMes10){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total10+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total10);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresosMes11 = lstListaDetalle.stream().filter(p ->p.getAnio().equals(finalAnioIngreso) && p.getMes() == 11).collect(Collectors.toList());
                            if(lstEgresosMes11.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresosMes11){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total11+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total11);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstEgresosMes12 = lstListaDetalle.stream().filter(p ->p.getAnio().equals(finalAnioIngreso) && p.getMes() == 12).collect(Collectors.toList());
                            if(lstEgresosMes12.size()>0){
                                for(RentabilidadManejoForestalDetalleEntity det : lstEgresosMes12){
                                    setearRowsColspanData_12(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table);
                                    total12+=(det.getMonto()!=null ? det.getMonto() : 0.00);
                                    listOfIngreso.add(total12);
                                }
                            }else{
                                setearRowsColspanData_12("", 1, 1, table);
                                listOfIngreso.add(0.00);
                            }


                        } else {
                            setearRowsColspanData_12("", 1, 1, table);
                            setearRowsColspanData_12("", 1, 1, table);
                            setearRowsColspanData_12("", 1, 1, table);
                            setearRowsColspanData_12("", 1, 1, table);
                            setearRowsColspanData_12("", 1, 1, table);
                            setearRowsColspanData_12("", 1, 1, table);
                            setearRowsColspanData_12("", 1, 1, table);
                            setearRowsColspanData_12("", 1, 1, table);
                            setearRowsColspanData_12("", 1, 1, table);
                            setearRowsColspanData_12("", 1, 1, table);
                            setearRowsColspanData_12("", 1, 1, table);
                            setearRowsColspanData_12("", 1, 1, table);
                        }


                        anioIngreso++;



                    }




                    i++;
                }



                setearRowsColspanData_12("TOTAL", 1, 1, table);
                List<Double> sumResults = new ArrayList<>();
                int half = listOfIngreso.size() /  (lstAniosFinal.size()* 12);
                for (int aa = 0; aa < (lstAniosFinal.size()* 12); aa++) {

                    Double sum =0.00;


                    //    if(listOfIngreso.size()>1){
                    for (int dd = 0; dd < (lstEgresos.size()); dd++) {

                        sum+=  listOfIngreso.get((12*lstAniosFinal.size())*dd+aa);

                    }
                    //   }
                    //   else{
                    //      sum+=  listOfIngreso.get(aa);
                    //    }




                    sumResults.add(sum);
                }

                SaldoEgreso.addAll(sumResults);
                for(double ingreso : sumResults) {

                    setearRowsColspanData_12(convertDoubleToTwoDecimals(ingreso), 1, 1, table);
                }
            }            
            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createRentabilidadEgresos"+e.getMessage());
        }


        return table;
    }
    public  PdfPTable SaldoTotalTabla(List<RentabilidadManejoForestalDto> lstIngresos_,PdfWriter writer,Integer idPManejo) throws Exception 
    {

        List<Integer> lstAnios = lstIngresos_.stream()
                .flatMap(a -> a.getListRentabilidadManejoForestalDetalle().stream())
                .map(RentabilidadManejoForestalDetalleEntity::getAnio)
                .distinct()
                .sorted()
                .collect(Collectors.toList());


        lstIngresos_.forEach(a -> a.getListRentabilidadManejoForestalDetalle().forEach(b -> lstAnios.add(b.getAnio())));
        List<Integer> lstAniosFinal = lstAnios.stream().sorted(Comparator.naturalOrder()).distinct()
                .collect(Collectors.toList());


        PdfPTable table = new PdfPTable((lstAniosFinal.toArray().length*12)+1);

        try {

            SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");


            float[] values = new float[(lstAniosFinal.toArray().length*12)+1];
            for(int i=0;i<values.length;i++){
                if(i==0){
                    values[i] =40;
                }
                else{
                    values[i] =15;
                }
            }
            table.setWidths(values);
            table.setWidthPercentage(100);
          
            Font cabecera= new Font(Font.HELVETICA, 10f, Font.BOLD);
            Font subTitulo= new Font(Font.HELVETICA, 10f, Font.COURIER);
            Font contenido= new Font(Font.HELVETICA, 9f, Font.COURIER);


            setearRowsColspanStatic_12("     ", 2, 1, table);
            Integer anio=1;
            for(int i=0;i<lstAniosFinal.toArray().length;i++){

                setearRowsColspanStatic_12("Año "+anio, 1, 12, table);
                anio++;
            }
            for(int i=0;i<lstAniosFinal.toArray().length;i++){


                setearRowsColspanStatic_12("1", 1, 1, table);
                setearRowsColspanStatic_12("2", 1, 1, table);
                setearRowsColspanStatic_12("3", 1, 1, table);
                setearRowsColspanStatic_12("4", 1, 1, table);
                setearRowsColspanStatic_12("5", 1, 1, table);
                setearRowsColspanStatic_12("6", 1, 1, table);
                setearRowsColspanStatic_12("7", 1, 1, table);
                setearRowsColspanStatic_12("8", 1, 1, table);
                setearRowsColspanStatic_12("9", 1, 1, table);
                setearRowsColspanStatic_12("10", 1, 1, table);
                setearRowsColspanStatic_12("11", 1, 1, table);
                setearRowsColspanStatic_12("12", 1, 1, table);


            }

          


                setearRowsColspanData_12("SALDO TOTAL", 1, 1, table);
                List<Double> sumResults = new ArrayList<>();

                for (int aa = 0; aa < SaldoIngreso.size(); aa++) {

                    Double sum =0.00;

                  

                        sum+=  SaldoIngreso.get(aa)-SaldoEgreso.get(aa);

                    
                    sumResults.add(sum);
                }
                for(double ingreso : sumResults) {

                    setearRowsColspanData_12(convertDoubleToTwoDecimals(ingreso), 1, 1, table);
                }

            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createRentabilidadEgresos"+e.getMessage());
        }


        return table;
    }

    public  PdfPTable createCronogramaActividadesPOACAnios(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(15);
        try {

            SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
            
            table.setWidthPercentage(95);
            PdfPCell cell;
            float[] values = new float[15];
            for(int i=0;i<values.length;i++){
                if(i==0){
                    values[i] = 80;
                }else{
                    values[i] = 15;
                }
            }

            table.setWidths(values);
            int size = 30;
            Font cabecera= new Font(Font.HELVETICA, 10f, Font.BOLD);
            Font subTitulo= new Font(Font.HELVETICA, 10f, Font.COURIER);
            Font contenido= new Font(Font.HELVETICA, 9f, Font.COURIER);

           // Paragraph titlePara1 = new Paragraph("FORMULACIÓN PLAN OPERATIVO EN BOSQUES DE LA COMUNIDAD NATIVA SAN JUAN DE INUYA CON FINES DE COMERCIALIZACIÓN A ALTA ESCALA",cabecera);
          //  titlePara1.setAlignment(Element.ALIGN_CENTER);
          //  cell = new PdfPCell(titlePara1);
           // cell.setVerticalAlignment(3);
        //    cell.isUseAscender() ;
         //   cell.setColspan(37);
           // cell.setFixedHeight(30);
           // table.addCell(cell);

            Paragraph titlePara2 = new Paragraph("Actividad",cabecera);
            titlePara2.setAlignment(Element.ALIGN_CENTER);
            cell = new PdfPCell(titlePara2);
            cell.setRowspan(3);
            cell.setVerticalAlignment(3);
            cell.isUseAscender() ;
            cell.setFixedHeight(size);
            table.addCell(cell);
            Paragraph titlePara3 = new Paragraph("Años",cabecera);
            titlePara3.setAlignment(Element.ALIGN_CENTER);
            cell = new PdfPCell(titlePara3);
            cell.setColspan(14);
            cell.setVerticalAlignment(3);
            cell.isUseAscender() ;
            cell.setFixedHeight(size);
            table.addCell(cell);

            Paragraph titlePara4 = new Paragraph("1",cabecera);
            titlePara4.setAlignment(Element.ALIGN_CENTER);
            cell = new PdfPCell(titlePara4);
            cell.setColspan(12);
            cell.setFixedHeight(size);
            table.addCell(cell);

            Paragraph titlePara5 = new Paragraph("2",cabecera);
            titlePara5.setAlignment(Element.ALIGN_CENTER);
            cell = new PdfPCell(titlePara5);
            cell.setRowspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);

            Paragraph titlePara6 = new Paragraph("3",cabecera);
            titlePara6.setAlignment(Element.ALIGN_CENTER);
            cell = new PdfPCell(titlePara6);
            cell.setRowspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph( "1",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( "2",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( "3",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( "4",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( "5",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( "6",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( "7",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( "8",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( "9",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( "10",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( "11",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph( "12",cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);




            //13. Cronograma de Actividades 36
            CronogramaActividadEntity request = new CronogramaActividadEntity();
            request.setCodigoProceso("POCC");
            request.setIdPlanManejo(idPlanManejo);
            request.setIdCronogramaActividad(null);
            ResultEntity<CronogramaActividadEntity> resCronograma = cronograma.listarCronogramaActividad(request);

            List<CronogramaActividadEntity> lstcrono = new ArrayList<>();

            List<CronogramaActividadEntity> itemsPlanificacion = new ArrayList<>();
            List<CronogramaActividadEntity> itemsAprovechamiento = new ArrayList<>();

            if (resCronograma!= null && resCronograma.getData()!=null && resCronograma.getData().size()>0) {
                lstcrono = resCronograma.getData();
                itemsPlanificacion  =   lstcrono.stream().filter(a -> a.getCodigoActividad().equals("PLANIFICACION")).collect(Collectors.toList());
                itemsAprovechamiento=  lstcrono.stream().filter(a -> a.getCodigoActividad().equals("APROVECHAMIENTO")).collect(Collectors.toList());

            
            }
            else{
                ParametroDto parametroDto = new ParametroDto();
                parametroDto.setPrefijo("CRONACT");
                List<ParametroEntity> lista = genericoRepository.listarParametroPorPrefijo(parametroDto);

                
                //InformacionGeneralDEMAEntity infGeneral = new InformacionGeneralDEMAEntity();
                //infGeneral.setIdPlanManejo(idPlanManejo);
                //infGeneral.setCodigoProceso("POCC");
    
                //ResultEntity<InformacionGeneralDEMAEntity> resInfoGeneral = infoGeneralDemaRepo.listarInformacionGeneralDema(infGeneral);
                
                //if (resInfoGeneral!=null && resInfoGeneral.getData()!=null && !resInfoGeneral.getData().isEmpty()) {
                //    infGeneral = infoGeneralDemaRepo.listarInformacionGeneralDema(infGeneral).getData().get(0);
                    //o.getVigencia();
                
                //}


                InformacionGeneralDto info = new InformacionGeneralDto();
                InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
                oip.setIdPlanManejo(idPlanManejo);
                var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
                if(listInfo!=null && !listInfo.isEmpty()){
                    info = listInfo.get(0);
                }


                for (ParametroEntity elem : lista) {
            
                    CronogramaActividadEntity item = new CronogramaActividadEntity();

                    for (Integer x=1;info.getDuracion()>=x;x++) {
                    //  if(x<=3){
                      //  for (Integer x1=1;12>=x1;x1++) {
                            if ("PLANIFICACION".equals(elem.getValorSecundario())) {
                            
                                    item.setActividad(elem.getValorPrimario());
                                    item.setAnio(x);
                             //       item.setMes(x1);

                             List<CronogramaActividadDetalleEntity> detalle = new ArrayList<CronogramaActividadDetalleEntity>();
                              item.setDetalle(detalle);
                                    itemsPlanificacion.add(item);
                            }
                   // }
                  //  for (Integer x2=1;12>=x2;x2++) {
                        if ("APROVECHAMIENTO".equals(elem.getValorSecundario())) {
                        
                                item.setActividad(elem.getValorPrimario());
                                item.setAnio(x);
                         //       item.setMes(x2);

                         List<CronogramaActividadDetalleEntity> detalle = new ArrayList<CronogramaActividadDetalleEntity>();
                         item.setDetalle(detalle);

                                itemsAprovechamiento.add(item);
                        }
                   //  }
                   //   }

                    //   else{


                    //   }
                       
 

                   }
                }
            }
            


            String marca="";

            
            

            if(itemsPlanificacion!=null && !itemsPlanificacion.isEmpty()) {
            //    setearRowsColspanData_12("FASE DE PLANIFICACION", 1, 1, table);
                for (CronogramaActividadEntity detalle : itemsPlanificacion) {
                    cell = new PdfPCell(new Paragraph(detalle.getActividad() != null ? detalle.getActividad().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    List<CronogramaActividadDetalleEntity> lstDetalle = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1).collect(Collectors.toList());
                    if (lstDetalle != null && !lstDetalle.isEmpty()) {
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 &&
                                a.getMes()==1 && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses2 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==2  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses2.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeseS3 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==3  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeseS3.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses4 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==4  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses4.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses5 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==5  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses5.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses6 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==6  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses6.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses7 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==7  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses7.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses8 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==8  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses8.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses9 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==9  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses9.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses10 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==10  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses10.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses11 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==11 && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses11.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses12 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==12 && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses12.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                    } else {
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                    }
                    List<CronogramaActividadDetalleEntity> lstDetalle2 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 ).collect(Collectors.toList());
                    if (lstDetalle2 != null && !lstDetalle2.isEmpty()) {
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2
                                && a.getMes() ==1 && a.getMarcado() == 1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    } else {
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<CronogramaActividadDetalleEntity> lstDetalle3 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3).collect(Collectors.toList());
                    if (lstDetalle3 != null && !lstDetalle3.isEmpty()) {
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3
                                && a.getMes()==1 && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                    } else {
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }       
            

            if(itemsAprovechamiento!=null && !itemsAprovechamiento.isEmpty()) {
             //   setearRowsColspanData_12("FASE DE APROVECHAMIENTO", 1, 1, table);
                for (CronogramaActividadEntity detalle : itemsAprovechamiento) {
                    cell = new PdfPCell(new Paragraph(detalle.getActividad() != null ? detalle.getActividad().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    List<CronogramaActividadDetalleEntity> lstDetalle = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1).collect(Collectors.toList());
                    if (lstDetalle != null && !lstDetalle.isEmpty()) {
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 &&
                                a.getMes()==1 && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses2 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==2  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses2.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeseS3 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==3  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeseS3.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses4 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==4  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses4.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses5 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==5  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses5.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses6 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==6  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses6.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses7 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==7  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses7.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses8 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==8  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses8.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses9 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==9  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses9.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses10 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==10  && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses10.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses11 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==11 && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses11.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses12 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1
                                && a.getMes()==12 && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses12.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                    } else {
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                        table.addCell(cell);
                    }
                    List<CronogramaActividadDetalleEntity> lstDetalle2 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 ).collect(Collectors.toList());
                    if (lstDetalle2 != null && !lstDetalle2.isEmpty()) {
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2
                                && a.getMes() ==1 && a.getMarcado() == 1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    } else {
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<CronogramaActividadDetalleEntity> lstDetalle3 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3).collect(Collectors.toList());
                    if (lstDetalle3 != null && !lstDetalle3.isEmpty()) {
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3
                                && a.getMes()==1 && a.getMarcado() ==1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size()>0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                    } else {
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }       
            


            
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createCronogramaActividadesPOACAnios"+e.getMessage());
        }



        return table;
    }
    public static String toString(Object o) {
        if (o == null) {
            return "";
        }
        return o.toString();
    }

    private static void setearRowsColspanStatic(String dato, Integer row,Integer colum, PdfPTable table){
        String data = dato==null ? "" : dato;

        PdfPCell c = new PdfPCell(new Phrase(data, contenido));
        java.awt.Color colorBody = new java.awt.Color(242 , 242 , 242);

        c.setBackgroundColor(colorBody);
        c.setPadding(3);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(12);
        table.addCell(c);
    }
    private static void setearRowsVerticalColspanStatic(String dato, Integer row,Integer colum, PdfPTable table){
        String data = dato==null ? "" : dato;

        PdfPCell c = new PdfPCell(new Phrase(data, contenido));
        java.awt.Color colorBody = new java.awt.Color(242 , 242 , 242);

        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(12);
        c.setFixedHeight(60);
        c.setRotation(90); // Rotación del texto
        table.addCell(c);
    }
    private static void setearRowsVerticalColspanStatic_(String dato, Integer row,Integer colum, PdfPTable table){
        String data = dato==null ? "" : dato;

        PdfPCell c = new PdfPCell(new Phrase(data, contenido));
        java.awt.Color colorBody = new java.awt.Color(242 , 242 , 242);

        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(12);
        c.setFixedHeight(60);
        table.addCell(c);
    }
    private static void setearRowsColspanStaticLeft(String dato, Integer row,Integer colum, PdfPTable table){
        String data = dato==null ? "" : dato;

        PdfPCell c = new PdfPCell(new Phrase(data, contenido));
        java.awt.Color colorBody = new java.awt.Color(242 , 242 , 242);
        
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(12);
        table.addCell(c);
    }

    private static void setearRowsColspanStatic_12(String dato, Integer row,Integer colum, PdfPTable table){
        String data = dato==null ? "" : dato;
         Font contenido= new Font(Font.HELVETICA, 6f, Font.COURIER);// Cambia el tamaño a 12

        PdfPCell c = new PdfPCell(new Phrase(data, contenido));
        java.awt.Color colorBody = new java.awt.Color(242 , 242 , 242);
        
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(12);
        table.addCell(c);
    }
    private static void setearRowsColspanData_12(String dato, Integer row,Integer colum, PdfPTable table){

        Font contenido= new Font(Font.HELVETICA, 6f, Font.COURIER);// Cambia el tamaño a 12
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        
        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        c.setVerticalAlignment(Element.ALIGN_LEFT);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(12);
        table.addCell(c);
    }
    private static void setearRowsColspanData(String dato, Integer row,Integer colum, PdfPTable table){
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(3);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        c.setVerticalAlignment(Element.ALIGN_LEFT);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(12);
        table.addCell(c);
    }
    private static void setearRowsColspanEspecieData(String cientifico,String comun, Integer row,Integer colum, PdfPTable table){
        PdfPCell c = new PdfPCell(new Phrase(cientifico+" ("+comun+")", contenido));

        c.setUseDescender(false);
        c.setPadding(3);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        c.setVerticalAlignment(Element.ALIGN_LEFT);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(12);
        table.addCell(c);
    }
    private static void setearBodyStatic(String dato, Integer colum, PdfPTable table){
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        java.awt.Color colorBody = new java.awt.Color(242 , 242 , 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(12);
        table.addCell(c);
    }
    private static void setearBodyVerticalStatic(String dato, Integer colum, PdfPTable table){
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        java.awt.Color colorBody = new java.awt.Color(242 , 242 , 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setRotation(90); // Rotación del texto
        c.setMinimumHeight(12);
        table.addCell(c);
    }
    private static void setearBodyData(String dato, Integer colum, PdfPTable table){
        String data = dato==null ? "" : dato;
        PdfPCell c = new PdfPCell(new Paragraph(data, contenido));
        c.setColspan(colum);
        c.setPadding(5);
        c.setMinimumHeight(12);
        table.addCell(c);
    }

    private static String getRespuestaImpactAmb(EvaluacionAmbientalActividadEntity eval, 
    List<EvaluacionAmbientalDto> listaRespuesta, Integer idEvalAprovechamiento) {
    String data = "";
    try {

        for (EvaluacionAmbientalDto resp : listaRespuesta) {
            if (resp.getIdEvalActividad().equals(eval.getIdEvalActividad()) &&
                    resp.getIdEvalAprovechamiento().equals(idEvalAprovechamiento) &&                
                    resp.getValorEvaluacion() != null && resp.getValorEvaluacion().equals("S")) {
                data = "X";
                break;
            }
        }

    } catch (Exception e) {
        data = "";
    }
    return data;
    }

   private String convertDoubleToFourDecimals(Double d){
        String data = "";
        if (d!=null) { Formatter formatter = new Formatter(); data = formatter.format("%.4f", d).toString(); }
        return data;
    }

    private String convertDoubleToSevenDecimalsSm(Double d){
        String data = "";
        if (d!=null) { DecimalFormat formatter = new DecimalFormat("#,##0.0000000"); data = formatter.format(d); }
        return data;
    }

    private String convertDoubleToFourDecimalsSm(Double d){
        String data = "";
        if (d!=null) { DecimalFormat formatter = new DecimalFormat("#,##0.0000"); data = formatter.format(d); }
        return data;
    }
    private String convertBigDecimalToInteger(BigDecimal d){
        String data = "";
        if (d!=null) { int intValue1 = d.intValue(); data = Integer.toString(intValue1); }
        return data;
    }
    private String convertBigDecimalToFourDecimals_3(BigDecimal d){
        String data = "";
        if (d!=null) { d = d.setScale(3, BigDecimal.ROUND_HALF_EVEN); data  = d.toString(); }
        return data;
    }

    private String convertBigDecimalToFourDecimals(BigDecimal d){

        String data = "";
        if (d!=null) { d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN); data  = d.toString(); }
        return data;
    }

    private String convertBigDecimalToFourDecimalsSm(BigDecimal d){
        String data = "";
        if (d!=null) { DecimalFormat formatter = new DecimalFormat("#,##0.0000");
            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data  = formatter.format(d);
        }
        return data;
    }
    private String convertBigDecimalToThreeDecimalsSm(BigDecimal d){
        String data = "";
        if (d!=null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.000");
            d = d.setScale(3, BigDecimal.ROUND_HALF_EVEN);
            data  = formatter.format(d);
        }
        return data;
    }


    private static void setearBodyDataTitleborder(String dato, Integer row, Integer colum, PdfPTable table) {
        Font subTituloTabla = new Font(Font.HELVETICA, 9f, Font.COURIER);
        String d = "";
        if (dato!=null) {
            d = dato;
        }
        PdfPCell c = new PdfPCell(new Phrase(d, subTituloTabla));
        c.setRowspan(row);
        c.setColspan(colum);
        c.setPadding(5);
        c.setBorder(0);
        c.setMinimumHeight(22);
        table.addCell(c);
    }
 
    private static void addEmptyLine(Paragraph paragraph, int number) {
        for (int i = 0; i < number; i++) {
            paragraph.add(new Paragraph(" "));
        }
    }


    private void createTitulo(Document document, String numeroSubSubSeccion, String descripcion){
        try {
            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo= {  0.07f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(98);
    
            setearBodyDataTitle2(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitle2(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);
        

        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createSubTitulo2 "+e.getMessage());
            e.printStackTrace();
        }
    } 

    private void createTitulo2(Document document, String numeroSubSubSeccion, String descripcion){
        try {
         
            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo= {  0.09f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(98);
    
            setearBodyDataTitle2(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitle2(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);
        

        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createSubTitulo2 "+e.getMessage());
            e.printStackTrace();
        }
    }    

    private static void setearBodyDataTitle2(String dato, Integer row, Integer colum, PdfPTable table) {
        Font subTituloTabla = new Font(Font.HELVETICA, 12f, Font.BOLD);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTituloTabla));
        c.setRowspan(row);
        c.setColspan(colum);
        c.setPadding(5);
        c.setBorder(0);
        c.setMinimumHeight(22);
        table.addCell(c);
    }     

    private void createSubTitulo(Document document, String numeroSubSubSeccion, String descripcion){

        try {
         
            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo= {  0.08f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);
    
            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);
        

        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createSubTitulo "+e.getMessage());
            e.printStackTrace();
        }
    }    


    private void createDescripcionSubTitulo(Document document, String descripcion){

        try {
         
            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo= {  0.08f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);
    
            setearBodyDataTitleborder("", 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);
        

        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createDescripcionSubTitulo "+e.getMessage());
            e.printStackTrace();
        }
    }

    private Double sumaAreaGeometriaTipoBosque(List<TipoBosquesResponse> lista){
        Double sumaTotal = 0.0;
       for (TipoBosquesResponse e : lista) {
            if (e.getArea()!=null) {
                sumaTotal += e.getArea();
            }
           
       }
       return sumaTotal;
   }

   private Double obtenerPorcentaje(Double numero, Double total){
        Double d = 0.0;
        try {
            if(total>0){ d = (numero/total)*100; }
            d = Math.round(d*100.0)/100.0;                        
        } catch (Exception e) {        
        }
        return d;
    }   

    private String convertDoubleToTwoDecimals(Double d){
        String data = "";
        if (d!=null) { Formatter formatter = new Formatter(); data = formatter.format("%.2f", d).toString(); }
        return data;
    }
    private String convertDoubleToThreeDecimals(Double d){
        String data = "";
        if (d!=null) { Formatter formatter = new Formatter(); data = formatter.format("%.3f", d).toString(); }
        return data;
    }

    private String convertDoubleNoDecimals(Double d){

        String data = "";
        if (d!=null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.0f", d).toString();
        }
        return data;
    }    

    private String convertBigDecimalNoDecimals(BigDecimal d){

        String data = "";
        if (d!=null) {
            d = d.setScale(0, BigDecimal.ROUND_HALF_EVEN);
            data  = d.toString();
        }
        return data;
    }     

    private String convertBigDecimalToTwoDecimals(BigDecimal d){

        String data = "";
        if (d!=null) {
            d = d.setScale(2, BigDecimal.ROUND_HALF_EVEN);
            data  = d.toString();
        }
        return data;
    }    

    private String buscarCodigoParametro(List<ParametroEntity> lista, String valorSecundario){

        String data = "";
        try {

            lista = lista.stream()
                            .filter(c -> c.getCodigo()!=null && c.getCodigo().equals(valorSecundario))
                            .collect(Collectors.toList());  

            if (lista!=null && !lista.isEmpty()) {
                data = lista.get(0).getValorPrimario();
            }            
            
        } catch (Exception e) {
            data = "";
        }
        return data;
    }

    private void createSubSubTitulo(Document document, String numeroSubSubSeccion, String descripcion){

        try {
              
            PdfPTable tableTitulo = new PdfPTable(2);
            float[] medidaCeldasTitulo= {  0.12f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);
    
            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);
             
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createSubSubTitulo "+e.getMessage());
            e.printStackTrace();
        }
    }    

    private String obtenerLinea(List<ParametroEntity> cuenca, String idProducto){
        String data ="";

        try {
            idProducto = idProducto.replaceAll("\\[", "");
            idProducto = idProducto.replaceAll("\\]", "");
            idProducto = idProducto.replaceAll("", "");
            String [] parts = idProducto.split(","); 

            if (parts!=null) {
               // parts = idProducto.split("\",\"");
                Pattern pattern = Pattern.compile("\"(\\d+)\"");
                Matcher matcher = pattern.matcher(idProducto);
                List<String> numbers = new ArrayList<>();
                while (matcher.find()) {
                    numbers.add(matcher.group(1));
                }
                parts = numbers.toArray(new String[0]);

                for (String string : parts) {
                    
                    List<ParametroEntity> d = cuenca.stream()
                    .filter(c -> c.getCodigo().equals(string))
                    .collect(Collectors.toList());

                    if (d!=null && !d.isEmpty()) {
                        data += d.get(0).getValorPrimario()+", ";
                    }
                }            
            }

            if (data.length()>2) {
                data = data.substring(0, data.length()-2);
            }            
            
        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - obtenerLinea "+e.getMessage());
            data="";
        }       
        return data;
    }
}
