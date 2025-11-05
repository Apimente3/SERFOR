package pe.gob.serfor.mcsniffs.service.impl;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.apache.logging.log4j.LogManager;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.dto.planmanejo.*;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.CoreCentral.CuencaSubCuencaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.RecursosForestalesMaderablesDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.RecursosForestalesMaderablesParcelaDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.ResumenAprovechamientoForestalDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.N313_HU03.InfBasicaAereaDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Objetivo.ObjetivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaEspacialResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.reporte.PmficReporte;
import pe.gob.serfor.mcsniffs.entity.Parametro.*;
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
import pe.gob.serfor.mcsniffs.repository.InformacionBasicaRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionBasicaUbigeoRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralDemaRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralRepository;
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
import pe.gob.serfor.mcsniffs.repository.PlanManejoRepository;
import pe.gob.serfor.mcsniffs.repository.PotencialProduccionForestalRepository;
import pe.gob.serfor.mcsniffs.repository.ProteccionBosqueRepository;
import pe.gob.serfor.mcsniffs.repository.RentabilidadManejoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.ResumenActividadPoRepository;
import pe.gob.serfor.mcsniffs.repository.SistemaManejoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.SolicitudOpinionRepository;
import pe.gob.serfor.mcsniffs.repository.ZonificacionRepository;
import pe.gob.serfor.mcsniffs.service.*;
import pe.gob.serfor.mcsniffs.service.client.CoreCentralFeignPideApi;
import pe.gob.serfor.mcsniffs.service.client.FeignPideApi;
import pe.gob.serfor.mcsniffs.service.planmanejo.AntecedenteService;
import pe.gob.serfor.mcsniffs.service.planmanejo.CaracterizacionService;
import pe.gob.serfor.mcsniffs.service.planmanejo.InfraestructuraService;
import pe.gob.serfor.mcsniffs.service.planmanejo.InventarioCensoForestalService;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoGeometriaService;
import pe.gob.serfor.mcsniffs.service.titulohabilitante.SolicitudPermisoService;

@Service("ArchivoPDFPMFICService")
public class ArchivoPDFPMFICServiceImpl implements  ArchivoPDFPMFICService{

    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ArchivoPDFPMFICServiceImpl.class);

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
    private SolicitudPermisoService solicitudPermisoService;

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
    private GenericoService genericoService;

    @Autowired
    private PlanManejoGeometriaService planManejoGeometriaService;

    @Autowired
    private InformacionBasicaService informacionBasicaService;

    @Autowired
    private PlanManejoService planManejoService;

    @Autowired
    private InventarioCensoForestalDetalleService inventarioCensoForestalDetalleService;

    //@Autowired
    //private InformacionGeneralDemaService informacionGeneralDemaService;

    @Autowired
    private ManejoBosqueService manejoBosqueService;

    @Autowired
    private ActividadSilviculturalService actividadSilviculturalService;

    @Autowired
    private FeignPideApi feignPideApi;

    @Autowired
	private InventarioCensoForestalService inventarioCensoForestalService;

    @Autowired
	private CaracterizacionService caracterizacionService;

    @Autowired
	private InfraestructuraService infraestructuraService;

    @Autowired
	private AntecedenteService antecedenteService;
    @Autowired
    private CoreCentralFeignPideApi coreCentralFeignPideApi;

    @Autowired
    private CronogramaActividesRepository cronogramaActividadesRepository;

    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
    SimpleDateFormat formatter2 = new SimpleDateFormat("dd/MM/yyyy");
    Font titulo= new Font(Font.HELVETICA, 11f, Font.BOLD);
    Font subTitulo= new Font(Font.HELVETICA, 10f, Font.BOLD);
    static Font contenido= new Font(Font.HELVETICA, 8f, Font.COURIER);
    static Font contenido2= new Font(Font.HELVETICA, 8f, Font.COURIER);
    static Font contenido3= new Font(Font.HELVETICA, 7f, Font.COURIER);
    Font cabecera= new Font(Font.HELVETICA, 9f, Font.BOLD);
    Font cabeceraPeque= new Font(Font.HELVETICA, 7f, Font.BOLD);
    Font subTituloTabla= new Font(Font.HELVETICA, 10f, Font.COURIER);
    Font subTitulo2= new Font(Font.HELVETICA, 10f, Font.COURIER);
    Font letraPeque = new Font(Font.HELVETICA, 6f, Font.COURIER);

    private XWPFDocument getDoc(String nameFile) throws NullPointerException, IOException {
        InputStream file = getClass().getClassLoader().getResourceAsStream(nameFile);
        return new XWPFDocument(file);
    }

    /**
     * @autor: RAFAEL AZAÑA
     * @modificado:
     * @descripción: {Ejemplo de uso PDF con itext}
     */
    @Override
    public ByteArrayResource consolidadoPMFIC_PDF(PmficReporte data, String token) throws Exception {
        File archivo = File.createTempFile("consolidadoPMFIC", ".pdf");
        FileOutputStream os = new FileOutputStream(archivo);
        return createPdfPMFIC(os, data, token, archivo);
    }

    public PdfPTable createCodigoPlanManejo(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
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

    public ByteArrayResource createPdfPMFIC(FileOutputStream os,PmficReporte param2, String token, File archivo) {
        Integer idPlanManejo = param2.getIdPlanManejo();
        Document document = new Document(PageSize.A4,40,40,40,40);
        document.setMargins(60, 60, 40, 40);

        Rectangle rectangle = new Rectangle(842.0F,595.0F);
        rectangle = new Rectangle(842.0F,595.0F);

        Document document2 = new Document(PageSize.A4,40,40,40,40);
        document2.setMargins(60, 60, 40, 40);
        document2.setPageSize(rectangle);

        Document document3 = new Document(PageSize.A4,40,40,40,40);
        document3.setMargins(60, 60, 40, 40);
        document3.setPageSize(rectangle);

        try{
            String cabeceraPagina = "";
            String piePagina = "";
            PlanManejoEstadoEntity param = new PlanManejoEstadoEntity();
            param.setIdPlanManejo(idPlanManejo);
            param.setCodigoProceso("PMFIC");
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

            InputStream inputStreamCaratula = obtenerArchivoporCodigo(idPlanManejo, "PMFICCONSCAR");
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

            HeaderFooter footer = new HeaderFooter(
                    new Phrase(  piePagina+"\n", new Font(bf_courier)), true);
            footer.setBorder(Rectangle.TOP);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.setFooter(footer);

            archivo = File.createTempFile("ConsolidadoPMFI_CCNN", ".pdf");
            os = new FileOutputStream(archivo);

            PdfWriter writer = PdfWriter.getInstance(document, os);
            PdfPTable tableGlobal = null;
            Paragraph preface = new Paragraph();
            document.setHeader(header);
            document.setFooter(footer);
            document.open();

            InformacionGeneralDto info = new InformacionGeneralDto();
            InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
            oip.setIdPlanManejo(idPlanManejo);
            var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
            if(listInfo!=null && !listInfo.isEmpty()){
                info = listInfo.get(0);
            }


            Paragraph titlePara1 = new Paragraph("PLAN DE MANEJO FORESTAL INTERMEDIO",titulo);
            titlePara1.setAlignment(Element.ALIGN_CENTER);

            String nameElabora = "";
            if(info.getCodigoTipoPersonaTitular().equals("TPERJURI")){
                nameElabora = toString(info.getNombreRepresentante()+" "+info.getApellidoPaternoTitular()+" "+info.getApellidoMaternoTitular());
            }else{
                nameElabora = toString(info.getNombreTitular());
            }
            Paragraph titlePara2 = new Paragraph(!Objects.equals(nameElabora, "") ? nameElabora : "",titulo);
            titlePara2.setAlignment(Element.ALIGN_CENTER);

            document.add(new Paragraph("\r\n\r\n"));
            document.add(new Paragraph(titlePara1));
            document.add(new Paragraph(titlePara2));
            //log.info("createPdfPMFIC - inicio - 1. INFORMACION GENERAL");
            document.add(new Paragraph("1. INFORMACION GENERAL",subTitulo));
            document.add(new Paragraph("\r\n"));

            PdfPTable table1 = createTableInformacionGeneral(writer,idPlanManejo, token);
            document.add(table1);

            document.add(new Paragraph("\r\n\r\n"));
            document.add(new Paragraph("2. OBJETIVOS DEL MANEJO",subTitulo));
            document.add(new Paragraph("\r\n"));
            //log.info("createPdfPMFIC - inicio - 2.1 Objetivo General");
            document.add(new Paragraph("2.1 Objetivo General",subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table2 = createObjetivoGeneral(writer,idPlanManejo);
            document.add(table2);

            document.add(new Paragraph("\r\n\r\n"));
            //log.info("createPdfPMFIC - inicio - 2.2 Objetivos Especificos");
            document.add(new Paragraph("2.2 Objetivos Especificos (marca con 'x')",subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table3 = createObjetivoEspecifico(writer,idPlanManejo);
            document.add(table3);

            document.add(new Paragraph("\r\n"));
            createObjetivoEspecificoAmpliacion(document, idPlanManejo);


            document.add(new Paragraph("\r\n\r\n"));
            //log.info("createPdfPMFIC - inicio - 3. INFORMACION BASICA");
            document.add(new Paragraph("3. INFORMACION BASICA",subTitulo));
            document.add(new Paragraph("\r\n"));

            PdfPTable tableTabInformativa=createInfBasicaTabInformativa(writer,idPlanManejo, param2);
            document.add(tableTabInformativa);
            document.add(new Paragraph("\r\n"));

            //log.info("createPdfPMFIC - inicio - 3.1. Ubicación de la comunidad");
            document.add(new Paragraph("3.1. Ubicación de la comunidad",subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table5=createInfBasica1(writer,idPlanManejo);
            document.add(table5);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            //log.info("createPdfPMFIC - inicio - 3.2. Superficie y ubicación de la UMF");
            createSubTitulo(document, "3.2", "Superficie y ubicación de la UMF");


            PdfPTable tableInfBasicaAreaManejo = createInfBasica32(writer,idPlanManejo);
            document.add(tableInfBasicaAreaManejo);
            document.add(new Paragraph("\r\n\r\n"));
            createInfBasica2(document, idPlanManejo);


            document.add(new Paragraph("\r\n\r\n"));
            //log.info("createPdfPMFIC - inicio - 3.3. Zonificación interna de la UMF");
            document.add(new Paragraph("3.3. Zonificación interna de la UMF",subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table7=createInfBasica3(writer,idPlanManejo);
            document.add(table7);

            document.add(new Paragraph("\r\n\r\n"));
            //log.info("createPdfPMFIC - inicio - 3.4. Accesibilidad a la UMF");
            document.add(new Paragraph("3.4. Accesibilidad a la UMF",subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table8=createInfBasica4(writer,idPlanManejo);
            document.add(table8);


            document.add(new Paragraph("\r\n\r\n"));
            createTitulo(document, "4.", "Aspectos Físicos");
            //log.info("createPdfPMFIC - inicio - 4.1 Hidrografía de la UMF");
            createSubTitulo(document, "4.1", "Hidrografía de la UMF");
            document.add(new Paragraph("\r\n"));
            PdfPTable table9=createAspectosFisicos1(writer,idPlanManejo);
            document.add(table9);

            document.add(new Paragraph("\r\n\r\n"));
            //log.info("createPdfPMFIC - inicio - 4.2 Fisiografía de la UMF");
            createSubTitulo(document, "4.2", "Fisiografía de la UMF");
            document.add(new Paragraph("\r\n"));
            PdfPTable table10=createAspectosFisicos2(writer,idPlanManejo);
            document.add(table10);


            document.add(new Paragraph("\r\n\r\n"));
            createTitulo(document, "5.", "Aspectos Biológicos");
            //log.info("createPdfPMFIC - inicio - 5.1 Fauna Silvestre");
            createSubTitulo(document, "5.1", "Fauna Silvestre");
            document.add(new Paragraph("\r\n"));
            PdfPTable table11=createAspectosBiologicos1(writer,idPlanManejo);
            document.add(table11);

            document.add(new Paragraph("\r\n\r\n"));
            //log.info("createPdfPMFIC - inicio - 5.2 Tipos de Bosque");
            createSubTitulo(document, "5.2", "Tipos de Bosque");
            document.add(new Paragraph("\r\n"));
            PdfPTable table12=createAspectosBiologicos2(writer,idPlanManejo);
            document.add(table12);

            document.add(new Paragraph("\r\n\r\n"));
            createTitulo(document, "6.", "Información Socioeconómica");
            //log.info("createPdfPMFIC - inicio - 6.1 Caracterización de la comunidad");
            createSubTitulo(document, "6.1", "Caracterización de la comunidad");
            document.add(new Paragraph("\r\n"));
            PdfPTable table13=createInfoSocio1(writer,idPlanManejo);
            document.add(table13);

            document.add(new Paragraph("\r\n\r\n"));
            //log.info("createPdfPMFIC - inicio - 6.2 Infraestructura de Servicios");
            createSubTitulo(document, "6.2", "Infraestructura de Servicios");
            document.add(new Paragraph("\r\n"));
            PdfPTable table14=createInfoSocio2(writer,idPlanManejo);
            document.add(table14);

            document.add(new Paragraph("\r\n\r\n"));
            //log.info("createPdfPMFIC - inicio - 6.3 Antecedentes de uso e identificación de conflictos");
            createSubTitulo(document, "6.3", "Antecedentes de uso e identificación de conflictos");
            document.add(new Paragraph("\r\n"));
            PdfPTable table15=createInfoSocio3(writer,idPlanManejo);
            document.add(table15);

            document.add(new Paragraph("\r\n\r\n"));
            createTitulo(document, "7.", "Ordenamiento y Protección de la UMF");
            //log.info("createPdfPMFIC - inicio - 7.1 Superficie y ubicación de los bloques(Opcional)");
            createSubTitulo(document, "7.1", "Superficie y ubicación de los bloques(Opcional)");
            document.add(new Paragraph("\r\n"));
            PdfPTable table16=createOrdenamiento1(writer,idPlanManejo);
            document.add(table16);

            document.add(new Paragraph("\r\n\r\n"));
            //log.info("createPdfPMFIC - inicio - 7.2 Superficie y ubicación del área de aprovechamiento en el primer bloque(Opcional)");
            createSubTitulo(document, "7.2", "Superficie y ubicación del área de aprovechamiento en el primer bloque(Opcional)");
            document.add(new Paragraph("\r\n"));
            PdfPTable table17=createOrdenamiento2(writer,idPlanManejo);
            document.add(table17);

             document.add(new Paragraph("\r\n\r\n"));
             //log.info("createPdfPMFIC - inicio - 7.3 Superficie y ubicación de la parcela de corta del año operativo(Opcional)");
            createSubTitulo(document, "7.3", "Superficie y ubicación de la parcela de corta del año operativo(Opcional)");
            document.add(new Paragraph("\r\n"));
            PdfPTable table18=createOrdenamiento3(writer,idPlanManejo);
            document.add(table18);

            document.add(new Paragraph("\r\n\r\n"));
            //log.info("createPdfPMFIC - inicio - 7.4 Medidas de la protección de la unidad de manejo forestal");
            createSubTitulo(document, "7.4", "Medidas de la protección de la unidad de manejo forestal");
            document.add(new Paragraph("\r\n"));
            PdfPTable table19=createOrdenamiento4(writer,idPlanManejo);
            document.add(table19);

            document.add(new Paragraph("\r\n\r\n"));
            //log.info("createPdfPMFIC - inicio - 7.5 Características del inventario forestal");
            createSubTitulo(document, "7.5", "Características del inventario forestal");
            document.add(new Paragraph("\r\n"));
            table19=createOrdenamiento5(writer,idPlanManejo);
            document.add(table19);

            Rectangle two = new Rectangle(842.0F, 595.0F);
//            document.setPageSize(two);
//            document.setMargins(40, 40, 40, 40);
            document.newPage();

            createTitulo(document, "8.", "Potencial de Producción Forestal");
            createSubTitulo(document, "8.1", "Potencial con fines de aprovechamiento forestal maderable");
            //log.info("createPdfPMFIC - inicio - 8.1.1 Inventario con fines de aprovechamiento forestal maderable");
            createSubSubTitulo(document, "8.1.1", "Inventario con fines de aprovechamiento forestal maderable");
            createInventarioFinesAprovechamiento8_1_1(document,idPlanManejo);

            createDescripcionSubTitulo(document, "Fustales");
            createInventarioFinesAprovechamiento2(document,idPlanManejo);

            //log.info("createPdfPMFIC - inicio - 8.1.2 Censo Comercial con fines de aprovechamiento forestal maderable");
            createSubSubTitulo(document, "8.1.2", "Censo Comercial con fines de aprovechamiento forestal maderable");
            createInventarioFinesAprovechamiento8_1_2(document,idPlanManejo);

            createSubTitulo(document, "8.2", "Potencial con fines de aprovechamiento forestal no maderable");
            //log.info("createPdfPMFIC - inicio - 8.2.1 Inventario con fines de aprovechamiento forestal no maderables");
            createSubSubTitulo(document, "8.2.1", "Inventario con fines de aprovechamiento forestal no maderables");
            createInventarioFinesAprovechamientoNoMaderables8_2_1(document,idPlanManejo);

            log.info("createPdfPMFIC - inicio - 8.2.2 Censo Comercial con fines de aprovechamiento forestal no maderable");
            createSubSubTitulo(document, "8.2.2", "Censo Comercial con fines de aprovechamiento forestal no maderable");
            createInventarioFinesAprovechamientoNoMaderables8_2_2(document,idPlanManejo);

            createTitulo(document, "9.", "Sistema de manejo Forestal de uso múltiple");
            //log.info("createPdfPMFIC - inicio - 9.0 Uso potencial y actividades a realizar según la categoría de la UMF");
            createSubTitulo(document, "9.0", "Uso potencial y actividades a realizar según la categoría de la UMF");
            createSistemaManejoForestalUsoMultiple9_0(document,idPlanManejo);

            createSubTitulo(document, "9.1", "Manejo Forestal con fines maderables");
            //log.info("createPdfPMFIC - inicio - 9.1.1 Sistema de manejo forestal con fines maderables");
            createSubSubTitulo(document, "9.1.1", "Sistema de manejo forestal con fines maderables");
            createInventarioFinesAprovechamientoMaderables9_1_1(document,idPlanManejo);

            //log.info("createPdfPMFIC - inicio - 9.1.2 Ciclo de Corta");
            createSubSubTitulo(document, "9.1.2", "Ciclo de Corta");
            createCicloCorta9_1_2(document,idPlanManejo);

            //log.info("createPdfPMFIC - inicio - 9.1.3 Actividades de aprovechamiento y equipos a utilizar con fines maderables");
            createSubSubTitulo(document, "9.1.3", "Actividades de aprovechamiento y equipos a utilizar con fines maderables");
            createActividadesAprovEquipos9_1_3(document,idPlanManejo);


            createSubTitulo(document, "9.2", "Manejo Forestal con fines no maderables");
            //log.info("createPdfPMFIC - inicio - 9.2.1 Sistema de manejo forestal con fines no maderables");
            createSubSubTitulo(document, "9.2.1", "Sistema de manejo forestal con fines no maderables");
            createInventarioFinesAprovechamientoNoMaderables9_2_1(document,idPlanManejo);

            //log.info("createPdfPMFIC - inicio - 9.2.2 Ciclo de aprovechamiento");
            createSubSubTitulo(document, "9.2.2", "Ciclo de aprovechamiento");
            createCicloAprovechamiento9_2_2(document,idPlanManejo);

            //log.info("createPdfPMFIC - inicio - 9.2.3 Actividades de aprovechamiento y equipos a utilizar con fines no maderables");
            createSubSubTitulo(document, "9.2.3", "Actividades de aprovechamiento y equipos a utilizar con fines no maderables");
            createActividadesAprovEquiposNoMaderables9_2_3(document,idPlanManejo);

            //log.info("createPdfPMFIC - inicio - 9.3 Labores Silviculturales");
            createSubTitulo(document, "9.3", "Labores Silviculturales");
            createLaboresSilviculturales9_3(document,idPlanManejo);

            createTitulo(document, "10.", "Evaluación Ambiental");
            //log.info("createPdfPMFIC - inicio - 10.0 Evaluación Ambiental");
            createSubTitulo(document, "10.0", "Evaluación Ambiental");
            createEvaluacionAmbiental10_0(document,idPlanManejo);

            document.setPageSize(PageSize.A4);
            document.setMargins(60, 60, 40, 40);
            document.newPage();

            createSubTitulo(document, "10.1", "Acciones orientadas a minimizar impactos");
            log.info("createPdfPMFIC - inicio - 10.1.1 Accciones de carácter preventivo - corrector");
            createSubSubTitulo(document, "10.1.1", "Accciones de carácter preventivo - corrector");
            createAccionesCaracterPreventivo10_1_1(document,idPlanManejo);

            //log.info("createPdfPMFIC - inicio - 10.1.2 Accciones de Vigilancia y Seguimiento");
            createSubSubTitulo(document, "10.1.2", "Accciones de Vigilancia y Seguimiento");
            createAccionesVigilanciaSeguimiento10_1_2(document,idPlanManejo);

            //log.info("createPdfPMFIC - inicio - 10.2 Acciones de contingencia ambiental");
            createSubTitulo(document, "10.2", "Acciones de contingencia ambiental");
            createAccionesContingenciaAmbiental10_2(document,idPlanManejo);

            //log.info("createPdfPMFIC - inicio - 11 Organización para el desarrollo de actividades");
            createTitulo(document, "11.", "Organización para el desarrollo de actividades");
            createOrganizacionDesarrolloActividades11_0(document,idPlanManejo);

            two = new Rectangle(1300.0F, 595.0F);
            document.setPageSize(two);
            document.setMargins(40, 40, 40, 40);
            document.newPage();


            //log.info("createPdfPMFIC - inicio - 12 Cronograma de actividades");
            createTitulo(document, "12.", "Cronograma de actividades");
            createCronogramaActividades12_0(document,idPlanManejo);

            //log.info("createPdfPMFIC - inicio - 13 Rentabilidad del Manejo Forestal");
            createTitulo(document, "13.", "Rentabilidad del Manejo Forestal");
            rentabilidadTab13(document, idPlanManejo);

            two = new Rectangle(842.0F, 595.0F);
            document.setPageSize(two);
            document.setMargins(40, 40, 40, 40);
            document.newPage();

            log.info("createPdfPMFIC - inicio - 14 Aspectos Complementarios");
            createTitulo(document, "14.", "Aspectos Complementarios");
            createAspectosComplementarios14_0(document,idPlanManejo, token);

            createTitulo(document, "15.", "Anexos");
            createSubTitulo(document, "15.1", "Anexo 1: Mapa base");

            document.close();
            os.flush();
            os.close();

            /*se  convierte el pdf generado para unir con otros pdf */
            byte[] fileContent = Files.readAllBytes(archivo.toPath());
            InputStream is = new ByteArrayInputStream(fileContent);
            //List<InputStream> list = new ArrayList<InputStream>();
            list.add(is);

            InputStream inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "PMFICMapa1");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }


             /*Segunda parte*/
             File sec15_2 = File.createTempFile("sec15_2", ".pdf");
             FileOutputStream os15_2 = new FileOutputStream(sec15_2);

             PdfWriter writerSec15_2 = PdfWriter.getInstance(document2, os15_2);
             document2.open();

            createSubTitulo(document2, "15.2", "Anexo 2: Mapa de ordenamiento y división administrativa");

            document2.close();
            os.flush();
            os.close();
            //fin segunda parte

            //se  convierte el pdf generado para unir con otros pdf
            byte[] fileContentSec15_2 = Files.readAllBytes(sec15_2.toPath());
            InputStream isSec15_2 = new ByteArrayInputStream(fileContentSec15_2);
            list.add(isSec15_2);

            inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "PMFIC2Mapa1");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }

            inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "PMFIC2Mapa2");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }


            //Tercera parte
            File sec15_3_9 = File.createTempFile("sec15_3_9", ".pdf");
            FileOutputStream os15_3_9 = new FileOutputStream(sec15_3_9);

            PdfWriter writerSec15_3_9 = PdfWriter.getInstance(document3, os15_3_9);
            document3.open();

            createSubTitulo(document3, "15.3", "Anexo 3: Resultados del inventario por muestreo");
            createAnexos3(document3, idPlanManejo);

            createSubTitulo(document3, "15.4", "Anexo 4: Resultados del inventario de fustales por especie");
            createAnexos4(document3, idPlanManejo);

            createSubTitulo(document3, "15.5", "Anexo 5: Resultados del censo forestal comercial con fines maderables");
            createAnexos5(document3, idPlanManejo);

            createSubTitulo(document3, "15.6", "Anexo 6: Resultados del inventario forestal con fines no maderables");
            createAnexos6(document3, idPlanManejo);

            createSubTitulo(document3, "15.7", "Anexo 7: Resultados del censo forestal comercial con fines no maderables");
            createAnexos7(document3, idPlanManejo);

            createSubTitulo(document3, "15.8", "Anexo 8: Lista de especies mencionadas");
            createAnexos8(document3, idPlanManejo);

            createSubTitulo(document3, "15.9", "Anexo 9: Acta de asamblea comunal");
            createDescripcionSubTitulo(document3, "Acta de asamblea comunal");
            createDescripcionSubTitulo(document3, "En el que conste el acuerdo para el ordenamiento interno, la zonificación interna comunal, la decisión del aprovechamiento del recurso y el compromiso de implementar el PMFI");

            createSubSubTitulo(document3, "15.10", "Anexo 10");
            createSubSubTitulo(document3, "", "Listado de archivos adjuntos donde se ha activado el check para adjuntar anexo");

            pintarTablaAnexoComplementario(document3, idPlanManejo,"PMFIC","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

            document3.close();
            os15_3_9.flush();
            os15_3_9.close();

            // Leer el contenido del archivo PDF generado
            byte[] fileContentSec16 = Files.readAllBytes(sec15_3_9.toPath());
            InputStream isSec16 = new ByteArrayInputStream(fileContentSec16);
            list.add(isSec16);

            /*DOCUMENTOS PDF_SECCION Documentos Complementarios*/
            List<PlanManejoArchivoEntity> inputStreamDocComplement = obtenerArchivosAnexoComplementario(idPlanManejo,"PMFIC","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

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
            File consolidadoPMFIC = File.createTempFile("consolidado", ".pdf");
                        OutputStream outputStream =  new FileOutputStream(consolidadoPMFIC);

            mergePdf(list, outputStream);
            byte[] fileContent2 = Files.readAllBytes(consolidadoPMFIC.toPath());


            return new ByteArrayResource(fileContent2);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            document.close();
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




    public  PdfPTable createTableInformacionGeneral(PdfWriter writer,Integer idPlanManejo, String token) throws Exception {
        PdfPTable table = new PdfPTable(4);

        try {
            table.setWidthPercentage(90);
            PdfPCell cell;
            int size=20;
            //InformacionGeneral
            //InformacionGeneralPMFIDTO o = new InformacionGeneralPMFIDTO();
            //o.setIdPlanManejo(idPlanManejo);
            //o.setCodigoProceso("PMFIC");
            //ResultEntity<InformacionGeneralPMFIDTO> req = informacionGeneralDemaService.listarInformacionGeneralPMFI(o);

            //if(!req.getData().isEmpty()){
            //    o = req.getData().get(0);
            //}


            /* Obtener el nombre del regente */
            //String nombreCompletoRegente = "";
            //String numeroDocumentoRegente = "";
            //String licenciaRegente = "";
            //if (o!=null && o.getIdPersonaRegente() != null) {
                
            //    try {
            //        ConsultaInfractorDto dto = new ConsultaInfractorDto();
            //        ConsultarRegenteDto consulregente = feignPideApi.consultarRegente(token, dto);
        
            //        if (consulregente != null && consulregente.getDataService() != null) {
            //            for (ConsultarRegenteDto.Regente i : consulregente.getDataService()) {
            //                if (i.getId().equals(o.getIdPersonaRegente())) {
            //                    nombreCompletoRegente = i.getNombres() + " " + i.getApellidos();
            //                    licenciaRegente = i.getNumeroLicencia();
            //                    numeroDocumentoRegente = i.getNumeroDocumento();
            //                    break;
            //                }
            //            }
            //        }
            //    } catch (Exception e) {
            //        log.error("ArchivoPGMFServiceImpl - informacionGeneral - consultarRegente "+e.getMessage());
            //    }
            //}


            InformacionGeneralDto info = new InformacionGeneralDto();
            InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
            oip.setIdPlanManejo(idPlanManejo);
            var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
            if(listInfo!=null && !listInfo.isEmpty()){
                info = listInfo.get(0);
            }


            ResultClassEntity resultAprov = inventarioCensoForestalService.listarAprovechamientoForestal(idPlanManejo);
            ResumenAprovechamientoForestalDTO resumen = new ResumenAprovechamientoForestalDTO();

            if (resultAprov!=null && resultAprov.getSuccess() && resultAprov.getData()!=null) {
                resumen = (ResumenAprovechamientoForestalDTO) resultAprov.getData();
            }


            cell = new PdfPCell(new Paragraph("1.1. De los datos generales de la Comunidad",subTitulo));
            cell.setColspan(4);
            cell.setFixedHeight(size);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Nº de Permiso",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getTituloHabilitante()!=null? info.getTituloHabilitante().toString() :"",contenido));
            } else {
                cell = new PdfPCell(new Paragraph("", contenido));
            }
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Nombre de la comunidad",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getNombreTitular()!=null?info.getNombreTitular().toString():"",contenido));
            } else {
                cell = new PdfPCell(new Paragraph("", contenido));
            }
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Nombre del Jefe de la Comunidad",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            if (info != null) {
                if(info.getCodigoTipoDocumentoTitular().equals("TPERJURI")){
                    cell = new PdfPCell(new Paragraph(toString(info.getNombreRepresentante()+" "+info.getApellidoPaternoRepresentante()+" "+info.getApellidoMaternoRepresentante()),contenido));
                }else{
                    cell = new PdfPCell(new Paragraph(toString(info.getNombreTitular()+" "+info.getApellidoPaternoTitular()+" "+info.getApellidoMaternoTitular()),contenido));
                }
            } else {
              cell = new PdfPCell(new Paragraph("", contenido));
            }
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Nº DNI del jefe de la comunidad",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            if (info != null) {
                if(info.getCodigoTipoDocumentoTitular().equals("TPERJURI")){
                    cell = new PdfPCell(new Paragraph(info.getDocRepresentante()!=null?toString(info.getDocRepresentante()):"",contenido));
                }else{
                    cell = new PdfPCell(new Paragraph(info.getDocumentoTitular()!=null?toString(info.getDocumentoTitular()):"",contenido));
                }

            } else {
                cell = new PdfPCell(new Paragraph("", contenido));
            }
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Federación u organización al que pertenece",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getFederacionComunidad()!=null?toString(info.getFederacionComunidad()):"",contenido));
            } else {
                cell = new PdfPCell(new Paragraph("", contenido));
            }
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Departamento",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getDepartamentoTitular()!=null?toString(info.getDepartamentoTitular()):"",contenido));
            } else {
              cell = new PdfPCell(new Paragraph("", contenido));
            }
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Provincia",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getProvinciaTitular()!=null?toString(info.getProvinciaTitular()):"",contenido));
            } else {
                cell = new PdfPCell(new Paragraph("", contenido));
            }
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Distrito",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getDistritoTitular()!=null?toString(info.getDistritoTitular()):"",contenido));
            } else {
                cell = new PdfPCell(new Paragraph("", contenido));
            }
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);

            //CuencaSubCuencaDto dto = new CuencaSubCuencaDto();
            //try {
            //    dto = coreCentralFeignPideApi.listarCuencaSubcuenca(token);
            //} catch (Exception e) {
            //    log.error("ArchivoPGMFServiceImpl - ubicacionPolitica - listarComboCuenca"+e.getMessage());
            //}

            cell = new PdfPCell(new Paragraph("Cuenca",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            //String cuenca="";
            //if(Objects.equals(info.getObservacion(), "S")){
            //    cuenca = info.getCuenca() != null ?toString(info.getCuenca()):"";
            //}else{
            //    cuenca = info.getCuenca() != null ?obtenerCuenca(dto, info.getCuenca()):"0";
            //}
            cell = new PdfPCell(new Paragraph(info.getCuenca(), contenido));

            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Subcuenca",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            //String subCuenca="";
            //if(Objects.equals(info.getObservacion(), "S")){
            //    subCuenca= info.getSubCuenca() != null ?toString(info.getSubCuenca()):"";
            //}else{
            //    subCuenca = info.getSubCuenca() != null ?obtenerSubCuenca(dto, info.getSubCuenca()):"0";
            //}
            cell = new PdfPCell(new Paragraph(info.getSubCuenca(), contenido));
    
        
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Área total (ha)",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            //BigDecimal areaTot = info.getAreaTotal();
            //BigDecimal divisor = new BigDecimal("10000");
            //BigDecimal areaTotalResult = areaTot.divide(divisor, 4, BigDecimal.ROUND_HALF_UP);
            cell = new PdfPCell(new Paragraph(info!=null && info.getAreaComunidadPredio()!=null? convertBigDecimalToFourDecimalsSm(info.getAreaComunidadPredio()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("N° de anexos de la comunidad",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info!=null && info.getNroAnexos()!=null?toString(info.getNroAnexos()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Nº de resolución de reconocimiento de la comunidad",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info!=null && info.getNroResolucion()!=null?toString(info.getNroResolucion()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Nº de título de propiedad de la comunidad",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info!=null && info.getNroTituloPropiedad()!=null?toString(info.getNroTituloPropiedad()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Nº RUC de la comunidad",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info!=null && info.getDocumentoTitular()!=null?toString(info.getDocumentoTitular()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Nº total de familias de la comunidad",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info!=null && info.getNroTotalFamilias()!=null?toString(info.getNroTotalFamilias()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("1.2. Datos del PMFI",subTitulo));
            cell.setColspan(4);
            cell.setFixedHeight(size);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Periodo de vigencia del PGMFI de vigencia del PGMFI (mes/año a mes/año)",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info!=null && info.getFechaInicio()!=null ? "Del " +formatter2.format(info.getFechaInicio()) +" al " +formatter2.format(info.getFechaInicio()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Fecha de inicia",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info!=null && info.getFechaInicio()!=null?formatter.format(info.getFechaInicio()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Fecha de finalización",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info!=null && info.getFechaFin()!=null?formatter.format(info.getFechaFin()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Área total de la UMF",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info!=null && info.getAreaTotal()!=null? convertBigDecimalToFourDecimalsSm( info.getAreaTotal()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("1.3. Datos del Regente",subTitulo));
            cell.setColspan(4);
            cell.setFixedHeight(size);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Nombre y apellidos",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getNombreRegenteForestal(),contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Nº DNI",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getNumeroDocumentoRegente(),contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Domicilio legal",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getDomicilioLegalRegente()!=null ? info.getDomicilioLegalRegente() : "",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Certificado de habilitación profesional",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getCertificadoHabilitacionRegente()!=null ? info.getCertificadoHabilitacionRegente() : "",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);

//            ResultEntity<PGMFArchivoEntity> resultDetalleArchivo = pgmfArchivoRepo.listarDetalleArchivo(idPlanManejo, "PMFIC");
//            List<PGMFArchivoEntity> lstresult = new ArrayList<>();
//            PGMFArchivoEntity objArchivoCertificado = new PGMFArchivoEntity();
//            if (resultDetalleArchivo!=null && resultDetalleArchivo.getData()!=null) {
//                lstresult = resultDetalleArchivo.getData();
//                lstresult = lstresult.stream().filter(m -> m.getTipoDocumento().equals("PMFICINFGCHP"))
//                .collect(Collectors.toList());
//
//                if (lstresult!=null && !lstresult.isEmpty()) {
//                    objArchivoCertificado = lstresult.get(0);
//                }
//            }
//
//            resultDetalleArchivo.getData();
//
//            cell = new PdfPCell(new Paragraph(objArchivoCertificado.getNombre()!=null?objArchivoCertificado.getNombre():"",contenido));
//
//   /*          List<PlanManejoArchivoDto> listarPlanManejoListar = planManejoRepository.listarPlanManejoListar(idPlanManejo,null,"PMFICINFGCHP","PMFIC",null);
//            if(listarPlanManejoListar.size()>0){
//                for(PlanManejoArchivoDto detalle : listarPlanManejoListar ){
//                    cell = new PdfPCell(new Paragraph(detalle.getNombre()!=null?detalle.getNombre():"",contenido));
//                }
//            }else{
//                cell = new PdfPCell(new Paragraph("",contenido));
//            } */
//
//            cell.setColspan(2);
//            cell.setFixedHeight(25);
//            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("Nº de inscripción en el Registro Nacional de Regentes.",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getNumeroInscripcionRegistroRegente(),contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("1.4. Información del aprovechamiento maderable.",subTitulo));
            cell.setColspan(4);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Nº de familias involucradas en el aprovechamiento forestal",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info!=null && info.getNroTotalFamilias()!=null?toString(info.getNroTotalFamilias()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Nº total de árboles maderables para aprovechar",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(resumen.getTotalArbolesMaderableAprovechar()!=null ? resumen.getTotalArbolesMaderableAprovechar().toString():"" ,contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Nº total de árboles maderables semilleros ",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(resumen.getTotalArbolMaderableSemillero()!=null ? resumen.getTotalArbolMaderableSemillero().toString():"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Superficie para el aprovechamiento maderable (ha)",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);


            GeometriaEspacialRequest request = new GeometriaEspacialRequest();
            request.setIdPlanManejo(idPlanManejo);
            request.setTipoGeometria("TPAPROVECHAMIENTOBLQ");
            ResultClassEntity resultGeom = planManejoGeometriaService.encontrarGeometrias(request);
            Double areaTotal = 0.00;
            if (resultGeom.getData() != null) {
                Map<String, Object> data = (Map<String, Object>) resultGeom.getData();
                if (data.containsKey("TPAPROVECHAMIENTOBLQ")) {
                    Object tpAreaUmfObject = data.get("TPAPROVECHAMIENTOBLQ");
                    if (tpAreaUmfObject instanceof PlanManejoGeometriaResponse) {
                        PlanManejoGeometriaResponse tpAreaUmf = (PlanManejoGeometriaResponse) tpAreaUmfObject;
                        List<PlanManejoGeometriaResponse.Detalle> features = tpAreaUmf.getFeatures();
                        for (PlanManejoGeometriaResponse.Detalle detalle : features) {
                            Double areaToSum = detalle.getArea();
                            areaTotal+= areaToSum;
                        }
                    }
                }
                areaTotal = areaTotal/10000;
            }
            cell = new PdfPCell(new Paragraph(info!=null && !areaTotal.equals(0.00)?convertDoubleToFourDecimalsSm(areaTotal):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Volumen de maderable total para aprovechar (m3) ®",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(convertDoubleToThreeDecimalsSm(resumen.getTotalVolumenMaderable()),contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("1.5.\tInformación del Aprovechamiento No Maderable",subTitulo));
            cell.setColspan(4);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Nº total de árboles no maderables para aprovechar",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(resumen.getTotalArbolesNoMaderableAprovechar()!=null? resumen.getTotalArbolesNoMaderableAprovechar().toString() :"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Nº total de árboles no maderables semilleros ",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(resumen.getTotalArbolNoMaderableSemillero()!=null? resumen.getTotalArbolNoMaderableSemillero().toString():"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Superficie para el aprovechamiento no maderable (ha) ",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info!=null && info.getSuperficieNoMaderables()!=null?toString(info.getSuperficieNoMaderables()):"",contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Volumen no maderable total para aprovechar (m3) ® ",subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(resumen.getVolumenNoMaderable()!=null ? resumen.getVolumenNoMaderable() : "" ,contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("1.6.\tDe los regímenes promocionales para el aprovechamiento forestal",subTitulo));
            cell.setColspan(4);
            cell.setFixedHeight(size);
            table.addCell(cell);
    
            cell = new PdfPCell(new Paragraph("",subTitulo2));
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("SI",subTitulo2));
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("NO",subTitulo2));
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("NO APLICA",subTitulo2));
            cell.setFixedHeight(25);
            table.addCell(cell);
    
            if (info!=null && info.getLstUmf()!=null) {
                for(InformacionGeneralDetalle det: info.getLstUmf()){
                    cell = new PdfPCell(new Paragraph(det.getDescripcion()!=null?toString(det.getDescripcion()):"",contenido));
                    cell.setFixedHeight(40);
                    table.addCell(cell);
                    if(det.getDetalle()!= null || !det.getDetalle().equals("")){
                        cell = new PdfPCell(new Paragraph(det.getDetalle().equals("SI")?"X":"",contenido));
                    }else{cell = new PdfPCell(new Paragraph("",contenido));}
                    cell.setFixedHeight(40);
                    table.addCell(cell);
                    if(det.getDetalle()!= null || !det.getDetalle().equals("")){
                        cell = new PdfPCell(new Paragraph(det.getDetalle().equals("NO")?"X":"",contenido));
                    }else{cell = new PdfPCell(new Paragraph("",contenido));}
                    cell.setFixedHeight(40);
                    table.addCell(cell);
                    if(det.getDetalle()!= null || !det.getDetalle().equals("")){
                        cell = new PdfPCell(new Paragraph(det.getDetalle().equals("No Aplica")?"X":"",contenido));
                    }else{cell = new PdfPCell(new Paragraph("",contenido));}
                    cell.setFixedHeight(40);
                    table.addCell(cell);
                }
            }
//            cell.setColspan(2);
//            cell.setFixedHeight(25);
//            table.addCell(cell);

            if(info.getTipoAprovechamiento().equals("TSPFTAPT")){
                cell = new PdfPCell(new Paragraph("1.7.\tDel contrato con terceros para el aprovechamiento forestal",subTitulo));
                cell.setColspan(4);
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Nombre de la empresa ",subTitulo2));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(info.getNombreEmpresaContTercero()!=null? info.getNombreEmpresaContTercero():"",contenido));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Domicilio fiscal de la empresa ",subTitulo2));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(info.getDomicilioEmpresaContTercero()!=null? info.getDomicilioEmpresaContTercero():"",contenido));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Nombre del representante legal de la empresa ",subTitulo2));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(info.getNombreRepLegalEmpresaContTercero()!=null?info.getNombreRepLegalEmpresaContTercero():"",contenido));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Domicilio del representante legal de la empresa ",subTitulo2));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(info.getDomicilioRepLegalEmpresaContTercero()!=null ? info.getDomicilioRepLegalEmpresaContTercero() : "" ,contenido));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("DNI del representante legal de la empresa",subTitulo2));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(info.getDniRepLegalEmpresaContTercero()!=null ? info.getDniRepLegalEmpresaContTercero() : "" ,contenido));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("RUC de la empresa",subTitulo2));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(info.getRucEmpresaContTercero()!=null ?info.getRucEmpresaContTercero() : "" ,contenido));
                cell.setColspan(2);
                cell.setFixedHeight(25);
                table.addCell(cell);
            }
            
        } catch (Exception e) {
            log.error("ArchivoPDFPPMFICServiceImpl - createTableInformacionGeneral"+e.getMessage());
        }



        return table;
    }

    public PdfPTable createObjetivoGeneral(PdfWriter writer, Integer idPlanManejo) throws DocumentException {
        PdfPTable table = new PdfPTable(1); // Genera una tabla de una columna
        try {
            table.setWidthPercentage(95);
            SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");

            PdfPCell cell;
            Font contenido = new Font(Font.HELVETICA, 11f, Font.NORMAL);

            // Obtener la lista de objetivos
            ResultEntity<ObjetivoDto> lstObjetivos = objetivoservice.listarObjetivos("PMFIC", idPlanManejo);

            int contador=0;
            if (lstObjetivos.getData() != null) {
                for (ObjetivoDto ob : lstObjetivos.getData()) {
                    if(contador==0){
                        cell = new PdfPCell(new Paragraph(ob.getDescripcion() != null ? ob.getDescripcion() : "", contenido));
                        cell.setPadding(10); // Agregar padding para mejor legibilidad
                        table.addCell(cell);
                    }else{
                        break;
                    }
                    contador++;
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPPMFICServiceImpl - createObjetivoGeneral: " + e.getMessage());
        }

        return table;
    }
    public  PdfPTable createObjetivoEspecifico(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        try {
            table.setWidthPercentage(95);
            float[] medidaCeldas = {0.20f , 1.00f, 0.10f };
            table.setWidths(medidaCeldas);
            List<ObjetivoDto> lst = new ArrayList<>();
            ResultEntity<ObjetivoDto> lstObjetivos = objetivoservice.listarObjetivos("PMFIC", idPlanManejo);
            if (lstObjetivos.getData() != null) {
                lst = (List<ObjetivoDto>) lstObjetivos.getData();
                
                setearRowsColspanStatic("Correlativo", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Objetivo", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("", 1, 1, table, Element.ALIGN_CENTER);
                for (int i = 0; i < lst.size(); i++) {
                    char letra = (char) ('a' + i);
                    setearRowsColspanData(String.valueOf(letra), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(lst.get(i).getDescripcionDetalle(), 1, 1, table, Element.ALIGN_LEFT);
                    String active = lst.get(i).getActivo().equals("A")?"X":"";
                    setearRowsColspanData(active, 1, 1, table, Element.ALIGN_CENTER);
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPPMFICServiceImpl - createObjetivoEspecifico"+e.getMessage());
        }
        return table;
        
    }

    public  void createObjetivoEspecificoAmpliacion(Document document,Integer idPlanManejo) throws Exception {

        try {

            ResultEntity<PGMFArchivoEntity> resultDetalleArchivo = pgmfArchivoRepo.listarDetalleArchivo(idPlanManejo, "PMFIC");
            List<PGMFArchivoEntity> lstresult = new ArrayList<>();
            String respuesta = "";
            if (resultDetalleArchivo!=null && resultDetalleArchivo.getData()!=null) {
                lstresult = resultDetalleArchivo.getData();
                lstresult = lstresult.stream().filter(m -> m.getTipoDocumento().equals("PMFICOBJG"))
                .collect(Collectors.toList());

                if (lstresult!=null && !lstresult.isEmpty()) {
                    respuesta = "S";
                }
            }


            Paragraph preface = new Paragraph(); 
            preface.add(new Paragraph("      Ampliar información que sustente la elección del objetivo específico: "+ (respuesta.equals("S")?"SI":"NO"), subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface); 



        } catch (Exception e) {
            log.error("ArchivoPDFPPMFICServiceImpl - createObjetivoEspecifico"+e.getMessage());
        }
    
        
    }

    public void createAccionesCaracterPreventivo10_1_1(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);

        try {

            EvaluacionAmbientalAprovechamientoEntity eval = new EvaluacionAmbientalAprovechamientoEntity();
            eval.setIdPlanManejo(idPlanManejo);
            eval.setTipoAprovechamiento("");
    
            List<EvaluacionAmbientalAprovechamientoEntity> listaActividades = evaluacionAmbientalRepository
                    .listarEvaluacionAprovechamientoFiltro(eval);

            if (listaActividades!=null && !listaActividades.isEmpty()) {
                listaActividades = listaActividades.stream()
                .filter(a -> a.getTipoAprovechamiento()!=null && a.getTipoAprovechamiento().equals("APROVEACT") &&                      
                    (a.getAuxiliar()==null || !a.getAuxiliar().equals("AVS")))
                .collect(Collectors.toList());
            }
            table.setWidthPercentage(95);

            setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Descripción del impacto", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Medidas de Control Ambiental", 1, 1, table, Element.ALIGN_CENTER);


            if (listaActividades!=null && !listaActividades.isEmpty()) {

                for (EvaluacionAmbientalAprovechamientoEntity e : listaActividades) {
                    setearRowsColspanData(e.getNombreAprovechamiento() , 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getImpacto(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getMedidasControl(), 1, 1, table, Element.ALIGN_LEFT);
                }
            }

            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 

        } catch (Exception e) {
            log.info(e);
        }

    }

     public void createAccionesVigilanciaSeguimiento10_1_2(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);

        try {

            EvaluacionAmbientalAprovechamientoEntity eval = new EvaluacionAmbientalAprovechamientoEntity();
            eval.setIdPlanManejo(idPlanManejo);
            eval.setTipoAprovechamiento("");
    
            List<EvaluacionAmbientalAprovechamientoEntity> listaActividades = evaluacionAmbientalRepository
                    .listarEvaluacionAprovechamientoFiltro(eval);

            if (listaActividades!=null && !listaActividades.isEmpty()) {
                listaActividades = listaActividades.stream()
                .filter(a -> a.getTipoAprovechamiento()!=null && a.getTipoAprovechamiento().equals("PREAPRACT") &&                      
                    (a.getAuxiliar()==null || !a.getAuxiliar().equals("AVS")))
                .collect(Collectors.toList());
            }
            table.setWidthPercentage(95);

            setearRowsColspanStatic("Descripción del impacto", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Medidas de Control Ambiental", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Medidas de Monitoreo", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Frecuencia", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Responsable", 1, 1, table, Element.ALIGN_CENTER);


            if (listaActividades!=null && !listaActividades.isEmpty()) {

                for (EvaluacionAmbientalAprovechamientoEntity e : listaActividades) {
                    setearRowsColspanData(e.getImpacto() , 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getMedidasControl(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getMedidasMonitoreo(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getFrecuencia(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getResponsable(), 1, 1, table, Element.ALIGN_LEFT);
                }
            }

            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 

        } catch (Exception e) {
            log.info(e);
        }


    }

    public void createAccionesContingenciaAmbiental10_2(Document document,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(3);

        try {

            EvaluacionAmbientalAprovechamientoEntity eval = new EvaluacionAmbientalAprovechamientoEntity();
            eval.setIdPlanManejo(idPlanManejo);
            eval.setTipoAprovechamiento("");
    
            List<EvaluacionAmbientalAprovechamientoEntity> listaActividades = evaluacionAmbientalRepository
                    .listarEvaluacionAprovechamientoFiltro(eval);

            if (listaActividades!=null && !listaActividades.isEmpty()) {
                listaActividades = listaActividades.stream()
                .filter(a -> a.getTipoAprovechamiento()!=null && a.getTipoAprovechamiento().equals("CONTIN"))
                .collect(Collectors.toList());
            }
            table.setWidthPercentage(95);

            setearRowsColspanStatic("Plan de Contingencia Ambiental", 1, 3, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Contingencia(Ejm.)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Acciones a realizar", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Responsable", 1, 1, table, Element.ALIGN_CENTER);


            if (listaActividades!=null && !listaActividades.isEmpty()) {

                for (EvaluacionAmbientalAprovechamientoEntity e : listaActividades) {
                    setearRowsColspanData(e.getContingencia(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getAcciones(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getResponsableSecundario(), 1, 1, table, Element.ALIGN_LEFT);
                }
            }

            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 

        } catch (Exception e) {
            log.info(e);
        }

 

    }

 
    public  PdfPTable createInfBasicaTabInformativa(PdfWriter writer,Integer idPlanManejo, PmficReporte param) throws Exception {
        PdfPTable table = new PdfPTable(3);

        try {
        table.setWidthPercentage(95);
      
        List<ParametroEntity> lstParametro = new ArrayList<>();
        ParametroEntity parametroEntity = new ParametroEntity();
        parametroEntity.setPrefijo("TABINFOCARTO");
        lstParametro = genericoService.ListarPorFiltroParametro(parametroEntity);

        if (lstParametro != null && !lstParametro.isEmpty()) {
            
            setearRowsColspanStatic("Mapa N°", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Información", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Nivel 2 (mediana escala)", 1, 1, table, Element.ALIGN_CENTER);
            String value = "";
            //for (ParametroEntity e : lstParametro) {
                Map<Object, List<ParametroEntity>> itemsByTeam2 = new HashMap<Object, List<ParametroEntity>>();
                itemsByTeam2 = lstParametro.stream().collect(Collectors.groupingBy(item -> item.getValorSecundario()));
            
                //setearRowsColspanData(e.getValorSecundario() == null ? "" : e.getValorSecundario(), (e.getValorSecundario() == null ? 0 : itemsByTeam2.entrySet().size()), 1, table, Element.ALIGN_CENTER);

                for (Map.Entry<Object, List<ParametroEntity>> entry : itemsByTeam2.entrySet()) {
                List<ParametroEntity> reversedList = entry.getValue();
                Collections.reverse(reversedList);

                setearRowsColspanData(entry.getKey().toString(), entry.getValue().size(), 1, table, Element.ALIGN_CENTER);

                for (ParametroEntity p : reversedList) {
                    if (p.getCodigo().equals("ODAREABLOQ") || p.getCodigo().equals("ODAREAAPROV") || p.getCodigo().equals("ODAREAPC")) {
                            value = "Opcional"; 
                        }else{
                            value = "Si";
                        }
                        setearRowsColspanData(p.getValorPrimario(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(value, 1, 1, table, Element.ALIGN_CENTER);
                }
                    
                        
                    
                }
          //  }

            
        }


        } catch (Exception e) {
            // TODO: handle exception
        }
        

        return table;
     /*    List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBATIM");
        List<List<InfBasicaAereaDetalleDto>> lists = new ArrayList<>();
        if (lstInfoAreaAcreditacionTerritorio!=null && !lstInfoAreaAcreditacionTerritorio.isEmpty()) {
            Map<String, List<InfBasicaAereaDetalleDto>> grouped = lstInfoAreaAcreditacionTerritorio.stream()
            .collect(Collectors.groupingBy(InfBasicaAereaDetalleDto::getDescripcion));


            lists = new ArrayList<>(grouped.values());
        } */
            
        /* cell = new PdfPCell(new Paragraph("Mapa N°",cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(1);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Información",cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(1);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Nivel 2",cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(1);
        table.addCell(cell);        

        if (param.getLista()!=null && !param.getLista().isEmpty()) {
            for (ListaInformacion e : param.getLista()) {
                String descripcion = e.getKey();
                cell = new PdfPCell(new Paragraph( descripcion, contenido));
                cell.setRowspan(e.getValue().size());
                table.addCell(cell);
    
                for (ListaInformacionDetalle x : e.getValue()) {
                    cell = new PdfPCell(new Paragraph( x.getLabel()==null ? "" : x.getLabel(), contenido));
                    table.addCell(cell);
    
                    cell = new PdfPCell(new Paragraph( x.getValue()==null ? "" : x.getValue(), contenido));
                    table.addCell(cell);                
                }
            }
        } */


    }

    public  PdfPTable createInfBasicaAreaManejo(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBASUUMF");
        List<List<InfBasicaAereaDetalleDto>> lists = new ArrayList<>();
        if (lstInfoAreaAcreditacionTerritorio!=null && !lstInfoAreaAcreditacionTerritorio.isEmpty()) {
            Map<String, List<InfBasicaAereaDetalleDto>> grouped = lstInfoAreaAcreditacionTerritorio.stream()
            .collect(Collectors.groupingBy(InfBasicaAereaDetalleDto::getDescripcion));


            lists = new ArrayList<>(grouped.values());
        }
            
        cell = new PdfPCell(new Paragraph("Área de manejo forestal",cabecera)); 
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Anexo a sectores",cabecera));
        cell.setColspan(1);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Superficie (ha)",cabecera)); 
        cell.setRowspan(1);
        table.addCell(cell);        

        for (List<InfBasicaAereaDetalleDto> e : lists) {
            String descripcion = e.get(0).getDescripcion();
            cell = new PdfPCell(new Paragraph( descripcion, contenido));        
            table.addCell(cell);

 
            cell = new PdfPCell(new Paragraph( "", contenido));        
            table.addCell(cell);

       
        }

        cell = new PdfPCell(new Paragraph( "Total", contenido));        
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph( "", contenido));        
        table.addCell(cell);     

        return table;
    }    

    public  PdfPTable createInfBasica1(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(4);
        try {
            table.setWidthPercentage(95);
            List<VerticeResponse> lista = new ArrayList<>();
//            GeometriaEspacialRequest geometriaEspacialRequest = new GeometriaEspacialRequest();
//            geometriaEspacialRequest.setIdPlanManejo(idPlanManejo);
//            geometriaEspacialRequest.setCodigoSeccion("PMFIC");
//            geometriaEspacialRequest.setCodigoSubSeccion("PMFICINFBATIM");
            ResultClassEntity result = planManejoGeometriaService.encontrarVerticesPor(idPlanManejo, "TPVERTTERRCOMUN");

            if (result.getData() != null) {
               lista =  (List<VerticeResponse>) result.getData();

//               lista  = lista.stream()
//                        .filter(a -> a.getTipoGeometria().equals("MPAREATC") && a.getAsunto().equals("TPPUNTO"))
//                        .collect(Collectors.toList());

                // Ordenar la lista por vertice
                lista.sort((a, b) -> {
                    String verticeA = obtenerVertice(a);
                    String verticeB = obtenerVertice(b);

                    // Convertir las cadenas a enteros
                    int numeroA = extraerNumero(verticeA);
                    int numeroB = extraerNumero(verticeB);

                    return Integer.compare(numeroA, numeroB);
                });
                        
                setearRowsColspanStatic("Punto", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Este(E)", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Norte(N)", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Referencia", 1, 1, table, Element.ALIGN_CENTER);

                for (VerticeResponse e : lista) {
                    String este = "";
                    String norte = "";

                    if (e.getVertices() != null) {
                        // Iterar sobre las propiedades de cada vértice
                        for (Object vertex : e.getVertices()) {
                            if (vertex instanceof Map) {
                                Map<String, Object> vertexMap = (Map<String, Object>) vertex;
                                Map<String, Object> propertiesGeoDto = (Map<String, Object>) vertexMap.get("properties");
                                Map<String, Object> geometry = (Map<String, Object>) vertexMap.get("geometry");

                                List<Object> listaCoordinates = (List<Object>) geometry.get("coordinates");

                                String observacion = propertiesGeoDto.get("observacion") != null ? propertiesGeoDto.get("observacion").toString() : "";
                                String punto = propertiesGeoDto.get("vertice") != null ? propertiesGeoDto.get("vertice").toString() : "";

                                if (listaCoordinates != null && listaCoordinates.size() > 0) {
                                    Double d = convertirObjectToDouble(listaCoordinates.get(0));
                                    este = convertDoubleToFourDecimals(d);
                                }
                                if (listaCoordinates != null && listaCoordinates.size() > 1) {
                                    Double d = convertirObjectToDouble(listaCoordinates.get(1));
                                    norte = convertDoubleToFourDecimals(d);
                                }

                                // Llamar a los métodos setearRowsColspanData con los datos obtenidos
                                setearRowsColspanData(punto, 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(este, 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(norte, 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(observacion, 1, 1, table, Element.ALIGN_CENTER);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            // TODO: handle exception
        }
        return table;
        /* PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        //3 -INFORMACION BASICA DEL AREA DE MANEJO
        //3.1
        List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBAUC");


        cell = new PdfPCell(new Paragraph("Vertice",cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Coordenadas UTM",cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones",cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Este",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Norte",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);



        if(lstInfoAreaAcreditacionTerritorio!=null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAcreditacionTerritorio) {

                cell = new PdfPCell(new Paragraph( detalle.getPuntoVertice() != null ? detalle.getPuntoVertice().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getCoordenadaEste() != null ? detalle.getCoordenadaEste().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getCoordenadaNorte() != null ? detalle.getCoordenadaNorte().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getReferencia() != null ? detalle.getReferencia().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table; */
    }

    private int extraerNumero(String s) {
        try {
            return Integer.parseInt(s.replaceAll("\\D", ""));
        } catch (NumberFormatException e) {
            return 0; // o algún valor predeterminado que prefieras en caso de error
        }
    }

    private String obtenerVertice(VerticeResponse verticeResponse) {
        if (verticeResponse.getVertices() != null) {
            for (Object vertex : verticeResponse.getVertices()) {
                if (vertex instanceof Map) {
                    Map<String, Object> vertexMap = (Map<String, Object>) vertex;
                    Map<String, Object> propertiesGeoDto = (Map<String, Object>) vertexMap.get("properties");
                    if (propertiesGeoDto != null && propertiesGeoDto.get("vertice") != null) {
                        return propertiesGeoDto.get("vertice").toString();
                    }
                }
            }
        }
        return "";
    }

    public  PdfPTable createInfBasica2(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table = new PdfPTable(2);
        table.setWidthPercentage(95);
        Paragraph preface = new Paragraph();

        try {
            GeometriaEspacialRequest request = new GeometriaEspacialRequest();
            request.setIdPlanManejo(idPlanManejo);
            request.setTipoGeometria("TPAREAUMF");
            ResultClassEntity result = planManejoGeometriaService.encontrarGeometrias(request);

            if (result.getData() != null) {
                Map<String, Object> data = (Map<String, Object>) result.getData();

                setearRowsColspanStatic("Área de manejo Forestal", 1, 2, table, Element.ALIGN_LEFT);
                setearRowsColspanData("Anexo o sectores", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanData("Superficie (ha)", 1, 1, table, Element.ALIGN_CENTER);

                Double areaTotal = 0.00;
                if (data.containsKey("TPAREAUMF")) {
                    Object tpAreaUmfObject = data.get("TPAREAUMF");
                    if (tpAreaUmfObject instanceof PlanManejoGeometriaResponse) {
                        PlanManejoGeometriaResponse tpAreaUmf = (PlanManejoGeometriaResponse) tpAreaUmfObject;
                        List<PlanManejoGeometriaResponse.Detalle> features = tpAreaUmf.getFeatures();
                        for (PlanManejoGeometriaResponse.Detalle detalle : features) {
                            Double areaToSum = detalle.getArea();
                            Double area = detalle.getArea()/10000;
                            String sector = "";
                            setearRowsColspanData(sector, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(convertDoubleToFourDecimalsSm(area), 1, 1, table, Element.ALIGN_CENTER);
                            areaTotal+= areaToSum;
                        }
                    }
                }
                areaTotal = areaTotal/10000;
                setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanData(convertDoubleToFourDecimalsSm(areaTotal), 1, 1, table, Element.ALIGN_CENTER);
            }
            document.add(table); 
            preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface);

        } catch (Exception e) {
            // TODO: handle exception
        }

        return table;


        /* table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        //3 -INFORMACION BASICA DEL AREA DE MANEJO
        //3.2
        List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBASUUMF");

        cell = new PdfPCell(new Paragraph("Anexo",cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Vertice",cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Coordenadas UTM",cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones",cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Este",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Norte",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);


        if(lstInfoAreaAcreditacionTerritorio!=null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAcreditacionTerritorio) {

                cell = new PdfPCell(new Paragraph( detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph( detalle.getPuntoVertice() != null ? detalle.getPuntoVertice().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getCoordenadaEste() != null ? detalle.getCoordenadaEste().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getCoordenadaNorte() != null ? detalle.getCoordenadaNorte().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getReferencia() != null ? detalle.getReferencia().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table; */
    }

    public  PdfPTable createInfBasica32(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(95);
       try {

           List<VerticeResponse> lista = new ArrayList<>();
           ResultClassEntity result = planManejoGeometriaService.encontrarVerticesPor(idPlanManejo, "TPVERUMF");

           if (result.getData() != null) {
               lista =  (List<VerticeResponse>) result.getData();

               // Ordenar la lista por vertice
               lista.sort((a, b) -> {
                   String verticeA = obtenerVertice(a);
                   String verticeB = obtenerVertice(b);

                   // Convertir las cadenas a enteros
                   int numeroA = extraerNumero(verticeA);
                   int numeroB = extraerNumero(verticeB);

                   return Integer.compare(numeroA, numeroB);
               });

            setearRowsColspanStatic("Punto", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Este(E)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Norte(N)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Referencia", 1, 1, table, Element.ALIGN_CENTER);


               for (VerticeResponse e : lista) {
                   String este = "";
                   String norte = "";

                   if (e.getVertices() != null) {
                       // Iterar sobre las propiedades de cada vértice
                       for (Object vertex : e.getVertices()) {
                           if (vertex instanceof Map) {
                               Map<String, Object> vertexMap = (Map<String, Object>) vertex;
                               // Verificar si el vértice tiene la propiedad "properties"
                               Map<String, Object> propertiesGeoDto = (Map<String, Object>) vertexMap.get("properties");
                               Map<String, Object> geometry = (Map<String, Object>) vertexMap.get("geometry");

                               List<Object> listaCoordinates = (List<Object>) geometry.get("coordinates");

                               String observacion = propertiesGeoDto.get("observacion") != null ? propertiesGeoDto.get("observacion").toString() : "";
                               String punto = propertiesGeoDto.get("vertice") != null ? propertiesGeoDto.get("vertice").toString() : "";

                               if (listaCoordinates != null && listaCoordinates.size() > 0) {
                                   Double d = convertirObjectToDouble(listaCoordinates.get(0));
                                   este = convertDoubleToFourDecimals(d);
                               }
                               if (listaCoordinates != null && listaCoordinates.size() > 1) {
                                   Double d = convertirObjectToDouble(listaCoordinates.get(1));
                                   norte = convertDoubleToFourDecimals(d);
                               }

                               // Llamar a los métodos setearRowsColspanData con los datos obtenidos
                               setearRowsColspanData(punto, 1, 1, table, Element.ALIGN_CENTER);
                               setearRowsColspanData(este, 1, 1, table, Element.ALIGN_CENTER);
                               setearRowsColspanData(norte, 1, 1, table, Element.ALIGN_CENTER);
                               setearRowsColspanData(observacion, 1, 1, table, Element.ALIGN_CENTER);
                           }
                       }
                   }
               }
           }
            

//            List<InfBasicaAereaDetalleDto> lista = new ArrayList<>();
//            ResultClassEntity result = informacionBasicaService.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBASUUMF");
//
//            if (result.getData() != null) {
//                lista = (List<InfBasicaAereaDetalleDto>) result.getData();
//                lista  = lista.stream()
//                .filter(a -> a.getCodInfBasicaDet()!=null)
//                .collect(Collectors.toList());
//            }
//
//
//            Map<Object, List<InfBasicaAereaDetalleDto>> lst = new HashMap<Object, List<InfBasicaAereaDetalleDto>>();
//            lst = lista.stream().collect(Collectors.groupingBy(item -> item.getAnexo()));
//
//            setearRowsColspanStatic("Anexos", 1, 1, table, Element.ALIGN_CENTER);
//            setearRowsColspanStatic("Vértice", 1, 1, table, Element.ALIGN_CENTER);
//            setearRowsColspanStatic("Este(E)", 1, 1, table, Element.ALIGN_CENTER);
//            setearRowsColspanStatic("Norte(N)", 1, 1, table, Element.ALIGN_CENTER);
//            setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);
//
//            for (Map.Entry<Object, List<InfBasicaAereaDetalleDto>> entry : lst.entrySet()) {
//
//
//                setearRowsColspanData(entry.getKey().toString(), entry.getValue().size(), 1, table, Element.ALIGN_CENTER);
//
//                for (InfBasicaAereaDetalleDto e : entry.getValue()) {
//                    setearRowsColspanData(e.getPuntoVertice(), 1, 1, table, Element.ALIGN_CENTER);
//                    setearRowsColspanData(convertBigDecimalTwoDecimalsSm(e.getCoordenadaEste()), 1, 1, table, Element.ALIGN_RIGHT);
//                    setearRowsColspanData(convertBigDecimalTwoDecimalsSm(e.getCoordenadaNorte()), 1, 1, table, Element.ALIGN_RIGHT);
//                    setearRowsColspanData(e.getObservaciones(), 1, 1, table, Element.ALIGN_CENTER);
//                }
//
//            }

       } catch (Exception e) {
        log.error("ArchivoPDFPMFICServiceImpl - createInfBasica32 "+e.getMessage());
       }
       return table;
    }


    public  PdfPTable createInfBasica3(PdfWriter writer,Integer idPlanManejo) throws Exception {

         PdfPTable table = new PdfPTable(3);
        try {
            table.setWidthPercentage(95);

                GeometriaEspacialRequest request = new GeometriaEspacialRequest();
                request.setIdPlanManejo(idPlanManejo);
                request.setTipoGeometria("TPZONUMF");
                ResultClassEntity result = planManejoGeometriaService.encontrarGeometrias(request);

                if (result.getData() != null) {
                    Map<String, Object> data = (Map<String, Object>) result.getData();

//                    setearRowsColspanStatic("Área de manejo Forestal", 1, 2, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData("Anexo o sectores", 1, 1, table, Element.ALIGN_CENTER);
//                    setearRowsColspanData("Superficie (ha)", 1, 1, table, Element.ALIGN_CENTER);

                    //setearRowsColspanStatic("Zonificación de la UMF", 1, 4, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Categoría", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Superficie (Ha)", 1, 1, table, Element.ALIGN_CENTER);
                    //setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);

                    Double total = 0.00;
                    //Double totalToPorcent = 0.00;
                    if (data.containsKey("TPZONUMF")) {
                        Object tpAreaUmfObject = data.get("TPZONUMF");
                        if (tpAreaUmfObject instanceof PlanManejoGeometriaResponse) {
                            PlanManejoGeometriaResponse tpAreaUmf = (PlanManejoGeometriaResponse) tpAreaUmfObject;
                            List<PlanManejoGeometriaResponse.Detalle> features = tpAreaUmf.getFeatures();
//                            for(PlanManejoGeometriaResponse.Detalle temp : features){
//                                totalToPorcent+=temp.getArea();
//                            }
                            for (PlanManejoGeometriaResponse.Detalle detalle : features) {
                                Map<String, Object> properties = detalle.getProperties();
                                Double areaSimpl = detalle.getArea()/10000;
                                String area = convertBigDecimalToFourDecimalsSm(BigDecimal.valueOf(areaSimpl));
                                //String porcentaje = String.valueOf(convertBigDecimalToTwoDecimals(BigDecimal.valueOf(obtenerPorcentaje(detalle.getArea(), totalToPorcent))));
                                String observacion = properties.containsKey("observacion")?properties.get("observacion").toString():"";
                                String zona = properties.containsKey("zona")?properties.get("zona").toString():"";
                                setearRowsColspanData(zona, 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(area, 1, 1, table, Element.ALIGN_RIGHT);
                                //setearRowsColspanData(porcentaje, 1, 1, table, Element.ALIGN_RIGHT);
                                setearRowsColspanData(observacion, 1, 1, table, Element.ALIGN_CENTER);
                                total += areaSimpl;
                            }
                        }
                    }
                    setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(convertDoubleToFourDecimalsSm(total), 1, 1, table, Element.ALIGN_RIGHT);
                    //setearRowsColspanData("100.00", 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData("", 1, 1, table, Element.ALIGN_CENTER);
                }


            //List<PlanManejoGeometriaEspacialDto> lista = new ArrayList<>();
//            List<PlanManejoGeometriaEspacialResponse> response = new ArrayList<>();
//            PlanManejoGeometriaEspacialResponse planManejoGeometriaEspacialResponse = new PlanManejoGeometriaEspacialResponse();
//            GeometriaEspacialRequest geometriaEspacialRequest = new GeometriaEspacialRequest();
//            geometriaEspacialRequest.setIdPlanManejo(idPlanManejo);
//            geometriaEspacialRequest.setCodigoSeccion("PMFIC");
//            geometriaEspacialRequest.setCodigoSubSeccion("PMFICINFBATIM");
//            //ResultClassEntity result = informacionBasicaRepository.listarInfBasicaAerea("PMFIC",idPlanManejo,"PMFICINFBAZIUMF");
//
//            List<InfBasicaAereaDetalleDto> lista = informacionBasicaRepository.listarInfBasicaAerea("PMFIC",idPlanManejo,"PMFICINFBAZIUMF");
//            lista  = lista.stream()
//                        .filter(a -> a.getIdPlanManejo()!=null && a.getCodSubInfBasicaDet()!=null && a.getCodSubInfBasicaDet().equals("PMFICINFBAZIUMF") )
//                        .collect(Collectors.toList());
//
//            System.out.println(lista);
//
//            setearRowsColspanStatic("Zonificación de la UMF", 1, 4, table, Element.ALIGN_CENTER);
//            setearRowsColspanStatic("Categoría", 1, 1, table, Element.ALIGN_CENTER);
//            setearRowsColspanStatic("Área(ha)", 1, 1, table, Element.ALIGN_CENTER);
//            setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);
//            setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);
//            BigDecimal total = BigDecimal.ZERO;
//            for (InfBasicaAereaDetalleDto e : lista) {
//                total = total.add(e.getAreaHa()!=null ? e.getAreaHa() :BigDecimal.ZERO);
//                setearRowsColspanData(e.getActividad(), 1, 1, table, Element.ALIGN_CENTER);
//                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(e.getAreaHa()), 1, 1, table, Element.ALIGN_RIGHT);
//                setearRowsColspanData(convertBigDecimalToTwoDecimals( e.getAreaHaPorcentaje()), 1, 1, table, Element.ALIGN_RIGHT);
//                setearRowsColspanData(e.getObservaciones(), 1, 1, table, Element.ALIGN_CENTER);
//
//            }
//            setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_CENTER);
//            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(total), 1, 1, table, Element.ALIGN_RIGHT);
//            setearRowsColspanData("100.00", 1, 1, table, Element.ALIGN_RIGHT);
//            setearRowsColspanData("", 1, 1, table, Element.ALIGN_CENTER);
   

            
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createInfBasica3 "+e.getMessage());
        }
        return table;
       
    }

    private Double obtenerPorcentaje(Double numero, Double total){

        Double d = 0.0;

        try {
            if(total>0){
                d = (numero/total)*100;
            }
            d = Math.round(d*100.0)/100.0;
        } catch (Exception e) {
        }
        return d;
    }

    public  PdfPTable createInfBasica4(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(95);

        try {

            List<InfBasicaAereaDetalleDto> lista = new ArrayList<>();
            ResultClassEntity result = informacionBasicaService.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBAAUMF");

            if (result.getData() != null) {
                lista = (List<InfBasicaAereaDetalleDto>) result.getData();

                
            setearRowsColspanStatic("Ruta Principal", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Medio de Transporte", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Distancia (km)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Tiempo(h)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Tipo de Vehículo", 1, 1, table, Element.ALIGN_CENTER);

            for (InfBasicaAereaDetalleDto e : lista) {
                if (e.getCodInfBasicaDet().equals("PMFICINFBAAUMF")) {
                    
                    setearRowsColspanData(e.getActividad(), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(e.getDescripcion(), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(e.getDistanciaKm().toString(), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(e.getTiempo(), 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(e.getMedioTransporte(), 1, 1, table, Element.ALIGN_CENTER);
                    
                }
                
            }

            }


            
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createInfBasica4 "+e.getMessage());
        }

        return table;

        /* PdfPCell cell;
        int size = 50; */

        //3 -INFORMACION BASICA DEL AREA DE MANEJO
        //3.4
       /*  List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBAAUMF");

        cell = new PdfPCell(new Paragraph("Ruta Principal",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Categoría",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Distancia (km)",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Tiempo (h)",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones",cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);

        size = 70;
        if(lstInfoAreaAcreditacionTerritorio!=null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAcreditacionTerritorio) {

                cell = new PdfPCell(new Paragraph( detalle.getActividad() != null ? detalle.getActividad().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph( detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getDistanciaKm() != null ? String.valueOf(redondearDecimales( detalle.getDistanciaKm().doubleValue(), 0))   : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getTiempo() != null ?   detalle.getTiempo() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getMedioTransporte() != null ? detalle.getMedioTransporte().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table; */
    }



    public  PdfPTable createAspectosFisicos1(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        try {
            table.setWidthPercentage(95);

//            List<HidrografiaEntity> listaRio = new ArrayList<>();
//            ResultClassEntity rio = informacionBasicaService.obtenerHidrografia(0, "RIO");
//
//            if (rio.getData() != null) {
//                listaRio = (List<HidrografiaEntity>) rio.getData();
//
//            }

            List<InfBasicaAereaDetalleDto> lista = new ArrayList<>();
            ResultClassEntity lstInfBasAerea = informacionBasicaService.listarInfBasicaAerea("PMFIC" , idPlanManejo, "PMFICINFBAAFHUMF");

            if (lstInfBasAerea.getData() != null) {
                lista = (List<InfBasicaAereaDetalleDto>) lstInfBasAerea.getData();


                setearRowsColspanStatic("Hidrografía de la UMF", 1, 3, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Río", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Quebrada", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Cocha", 1, 1, table, Element.ALIGN_CENTER);

                for (InfBasicaAereaDetalleDto e : lista) {
                    if (e.getIdInfBasicaDet() != null) {
                        setearRowsColspanData(e.getNombreRio(), 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData(e.getNombreQuebrada(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(e.getNombreLaguna(), 1, 1, table, Element.ALIGN_LEFT);
                    }
                }
            }

            
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createAspectosFisicos1 "+e.getMessage());
        }

        return table; 

        /* PdfPTable table = new PdfPTable(3);
        PdfPTable table1 = new PdfPTable(1);
        PdfPTable table2 = new PdfPTable(1);
        PdfPTable table3 = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20; */

        //4- ASPECTOS FISICOS PMFICAF
        /* List<InfBasicaAereaDetalleDto> lstInfoBasica = informacionBasicaRepository.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBAAFHUMF");

        cell = new PdfPCell(new Paragraph("Hidrografia de la UMF",cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(3);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Rio",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Quebrada",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Cocha",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        int cont =0;
        if(lstInfoBasica!=null) { */
            //4.1 - HIDROGRAFIA 9 PMFICAF PMFICAFHUMF
            /* List<InfBasicaAereaDetalleDto> lstInfoBasicaHID = lstInfoBasica.stream().filter(p-> p.getCodInfBasicaDet().equals("PMFICINFBAAFHUMF")).collect(Collectors.toList());
            if(lstInfoBasicaHID!=null) {
                List<InfBasicaAereaDetalleDto> lstInfoBasicaHIDDet = lstInfoBasica.stream().filter(p-> p.getDescripcion()!=null).collect(Collectors.toList());

                    if(lstInfoBasicaHIDDet!=null) {
                        List<InfBasicaAereaDetalleDto> lstInfoBasicaRio = lstInfoBasicaHIDDet.stream().filter(p -> p.getDescripcion().equals("Rio")).collect(Collectors.toList());
                        if (lstInfoBasicaRio != null) {
                            for (InfBasicaAereaDetalleDto detalle : lstInfoBasicaRio) {
                                cell = new PdfPCell(new Paragraph(detalle.getNombreRio() != null ? detalle.getNombreRio().toString() : "", contenido));
                                cell.setFixedHeight(size);
                                table1.addCell(cell);
                            }

                        }else{
                            cell = new PdfPCell(new Paragraph( "",contenido));
                            cell.setFixedHeight(size);
                            table1.addCell(cell);
                           // size=20;
                        }

                        List<InfBasicaAereaDetalleDto> lstInfoBasicaQuebrada = lstInfoBasicaHIDDet.stream().filter(p -> p.getDescripcion().equals("Quebradas")).collect(Collectors.toList());
                        if (lstInfoBasicaQuebrada != null) {
                            for (InfBasicaAereaDetalleDto detalle : lstInfoBasicaQuebrada) {
                                cell = new PdfPCell(new Paragraph(detalle.getNombreQuebrada() != null ? detalle.getNombreQuebrada().toString() : "", contenido));
                                cell.setFixedHeight(size);
                                table2.addCell(cell);
                            }
                        } else {
                            cell = new PdfPCell(new Paragraph("", contenido));
                            cell.setFixedHeight(size);
                            table2.addCell(cell);
                        }

                        List<InfBasicaAereaDetalleDto> lstInfoBasicaCocha = lstInfoBasicaHIDDet.stream().filter(p -> p.getDescripcion().equals("Cochas")).collect(Collectors.toList());
                        if (lstInfoBasicaCocha != null) {
                            for (InfBasicaAereaDetalleDto detalle : lstInfoBasicaCocha) {
                                cell = new PdfPCell(new Paragraph(detalle.getNombreLaguna() != null ? detalle.getNombreLaguna().toString() : "", contenido));
                                cell.setFixedHeight(size);
                                table3.addCell(cell);
                            }
                        } else {
                            cell = new PdfPCell(new Paragraph("", contenido));
                            cell.setFixedHeight(size);
                            table3.addCell(cell);
                        }

                        if(lstInfoBasicaRio.size()>lstInfoBasicaQuebrada.size()){
                            size=size*lstInfoBasicaRio.size();
                        }else if(lstInfoBasicaRio.size()<lstInfoBasicaQuebrada.size()){
                            size=size*lstInfoBasicaQuebrada.size();
                        }else{
                            size=size*lstInfoBasicaCocha.size();
                        } */

                       // cell = new PdfPCell(table1);
                       // cell.setFixedHeight(size);
                       /*  table.addCell(table1); */

                       // cell = new PdfPCell(table2);
                        //cell.setFixedHeight(size);
                        /* table.addCell(table2); */

                        //cell = new PdfPCell(table3);
                        //cell.setFixedHeight(size);
                     /*    table.addCell(table3);
                }
            }
        }

        return table; */
    }


    public  PdfPTable createAspectosFisicos2(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(4);

        try {
            table.setWidthPercentage(95);

            GeometriaEspacialRequest request = new GeometriaEspacialRequest();
            request.setIdPlanManejo(idPlanManejo);
            request.setTipoGeometria("TPFISIOGRAFIA");
            ResultClassEntity result = planManejoGeometriaService.encontrarGeometrias(request);

            if (result.getData() != null) {
                Map<String, Object> data = (Map<String, Object>) result.getData();

//                    setearRowsColspanStatic("Área de manejo Forestal", 1, 2, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData("Anexo o sectores", 1, 1, table, Element.ALIGN_CENTER);
//                    setearRowsColspanData("Superficie (ha)", 1, 1, table, Element.ALIGN_CENTER);

                 setearRowsColspanStatic("Fisiografía de la UMF", 1, 4, table, Element.ALIGN_LEFT);

                 setearRowsColspanStatic("Unidad Fisiográfica", 1, 1, table, Element.ALIGN_CENTER);
                 setearRowsColspanStatic("Área(ha)", 1, 1, table, Element.ALIGN_CENTER);
                 setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);
                 setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);

                Double total = 0.00;
                Double totalToPorcent = 0.00;
                if (data.containsKey("TPFISIOGRAFIA")) {
                    Object tpAreaUmfObject = data.get("TPFISIOGRAFIA");
                    if (tpAreaUmfObject instanceof PlanManejoGeometriaResponse) {
                        PlanManejoGeometriaResponse tpAreaUmf = (PlanManejoGeometriaResponse) tpAreaUmfObject;
                        List<PlanManejoGeometriaResponse.Detalle> features = tpAreaUmf.getFeatures();
                        Map<String, List<PlanManejoGeometriaResponse.Detalle>> elementosFiltrados = features.stream().collect(
                                Collectors.groupingBy(
                                        temp -> (String) temp.getProperties().get("unidad"),
                                        LinkedHashMap::new,
                                        Collectors.toList()
                                )
                        );
                        for (PlanManejoGeometriaResponse.Detalle temp : features) {
                            totalToPorcent += temp.getArea();
                        }

                        for (Map.Entry<String, List<PlanManejoGeometriaResponse.Detalle>> entry : elementosFiltrados.entrySet()) {
                            List<PlanManejoGeometriaResponse.Detalle> elementos = entry.getValue();
                            String unidad = entry.getKey();
                            Double area = 0.00;
                            String observacion = "";
                            setearRowsColspanData(unidad, 1, 1, table, Element.ALIGN_LEFT);
                            for (PlanManejoGeometriaResponse.Detalle detalle : elementos) {
                                Map<String, Object> properties = detalle.getProperties();
                                area += detalle.getArea();
                                observacion = properties.containsKey("observacion") ? properties.get("observacion").toString() : "";
                                total += detalle.getArea();
                            }

                            String porcentaje = String.valueOf(convertBigDecimalToThreeDecimals(BigDecimal.valueOf(obtenerPorcentaje(area, totalToPorcent))));
                            area = area/10000;
                            setearRowsColspanData(convertDoubleToFourDecimalsSm(area), 1, 1, table, Element.ALIGN_RIGHT);
                            setearRowsColspanData(porcentaje, 1, 1, table, Element.ALIGN_RIGHT);
                            setearRowsColspanData(observacion, 1, 1, table, Element.ALIGN_CENTER);
                        }
                    }
                }
                total = total/10000;
                setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanData(convertDoubleToFourDecimalsSm(total), 1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData("100.000", 1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData("", 1, 1, table, Element.ALIGN_CENTER);
            }

//            List<InfBasicaAereaDetalleDto> lista = new ArrayList<>();
//            ResultClassEntity<List<InfBasicaAereaDetalleDto>> result = informacionBasicaService.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBAAFFUMF");
//
//            if (result.getData() !=  null) {
//                lista = (List<InfBasicaAereaDetalleDto>) result.getData();
//
//            setearRowsColspanStatic("Fisiología de la UMF", 1, 4, table, Element.ALIGN_LEFT);
//
//             setearRowsColspanStatic("Unidad Fisiográfica", 1, 1, table, Element.ALIGN_CENTER);
//             setearRowsColspanStatic("Área(ha)", 1, 1, table, Element.ALIGN_CENTER);
//             setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);
//             setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);
//
//            List<InfBasicaAereaDetalleDto> lst = lista.stream().filter(p-> p.getCodInfBasicaDet() != null && p.getCodInfBasicaDet().equals("PMFICINFBAAFFUMF")).collect(Collectors.toList());
//
//                BigDecimal sumaAreaHa = BigDecimal.ZERO;
//                for (InfBasicaAereaDetalleDto element : lst) {
//                    if (element.getAreaHa() != null) {
//                        sumaAreaHa = sumaAreaHa.add(element.getAreaHa());
//                    }
//                }
//
//                for (InfBasicaAereaDetalleDto e : lst) {
//                    setearRowsColspanData(e.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(e.getAreaHa()), 1, 1, table, Element.ALIGN_RIGHT);
//                    setearRowsColspanData(convertBigDecimalTwoDecimalsSm(e.getAreaHaPorcentaje()) + "%", 1, 1, table, Element.ALIGN_RIGHT);
//                    setearRowsColspanData(e.getObservaciones(), 1, 1, table, Element.ALIGN_LEFT);
//                }
//
//
//             setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_LEFT);
//             setearRowsColspanData(convertBigDecimalTwoDecimalsSm(sumaAreaHa), 1, 1, table, Element.ALIGN_RIGHT);
//             setearRowsColspanData("100.00 %", 1, 1, table, Element.ALIGN_RIGHT);
//             setearRowsColspanData("", 1, 1, table, Element.ALIGN_LEFT);
//
//            }
             
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createAspectosFisicos2 "+e.getMessage());
        }

        return table;
        /* table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        //4- ASPECTOS FISICOS PMFICAF
        List<InfBasicaAereaDetalleDto> lstInfoBasica = informacionBasicaRepository.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBAAFFUMF");

        cell = new PdfPCell(new Paragraph("Fisiografía de la UTM",cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(4);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Unidad Fisiográfica",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Área",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("%",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        int i=0;
        double totalArea=0.00,totalPorc=100.00;
        if(lstInfoBasica!=null) {
            //4.2 - FISIOGRAFIA 10 PMFICAF PMFICAFFUMF
            List<InfBasicaAereaDetalleDto> lstInfoBasicaFIS = lstInfoBasica.stream().filter(p-> p.getCodSubInfBasicaDet().equals("PMFICINFBAAFFUMF")).collect(Collectors.toList());
            if(lstInfoBasicaFIS!=null) {
                for (InfBasicaAereaDetalleDto detalle : lstInfoBasicaFIS) {

                    cell = new PdfPCell(new Paragraph(detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getAreaHa() != null ? String.valueOf(redondearDecimales( detalle.getAreaHa().doubleValue(), 3))  : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    totalArea+=detalle.getAreaHa() != null ?  detalle.getAreaHa().doubleValue()   : 0.00;
                   // totalPorc+=detalle.getAreaHaPorcentaje().doubleValue();
                    cell = new PdfPCell(new Paragraph(detalle.getAreaHaPorcentaje() != null ? String.valueOf(redondearDecimales( detalle.getAreaHaPorcentaje().doubleValue(), 3))   : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getObservaciones() != null ? detalle.getObservaciones().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                }

                cell = new PdfPCell(new Paragraph("Total UMF",cabecera));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(String.valueOf(redondearDecimales( totalArea, 3) ), contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(String.valueOf(redondearDecimales( totalPorc, 3) ), contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);

            }
        }

        return table; */
    }



    public  PdfPTable createAspectosBiologicos1(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(6);

        try {
            
        table.setWidthPercentage(95);

        List<InfBasicaAereaDetalleDto> lista = new ArrayList<>();
        ResultClassEntity<List<InfBasicaAereaDetalleDto>> result = informacionBasicaService.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICABFS");

        if (result.getData() != null) {
            lista = (List<InfBasicaAereaDetalleDto>) result.getData();
            
            setearRowsColspanStatic("Fauna Silvestre presente en la UMF", 1, 6, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Nombre Común", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Nombre Nativo", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Nombre Científico", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Categoría de Amenaza", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Apéndice CITES", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);

            List<InfBasicaAereaDetalleDto> lst = lista.stream().filter(p-> p.getCodInfBasicaDet() != null && p.getCodInfBasicaDet().equals("PMFICABFS")).collect(Collectors.toList());

            for (InfBasicaAereaDetalleDto e : lst) {
                setearRowsColspanData(e.getNombreComun(), 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(e.getNombreLaguna(), 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(e.getNombreCientifico(), 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(e.getZonaVida(), 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(e.getEpoca(), 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(e.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
            }

        }


        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createAspectosBiologicos1 "+e.getMessage());
        }

        return table;
        /* PdfPCell cell;
        int size = 40;

        //5 - ASPECTOS BIOLOGICOS
        //5.1 - FAUNA 11 PMFICABFS
        List<InfBasicaAereaDetalleDto> lstInfoBasicaFAU = informacionBasicaRepository.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBAABFS");

        cell = new PdfPCell(new Paragraph("Nombre \n Comun",cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Nombre \n nativo",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Nombre \n Científico",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Categoría \nde amenaza",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Apendice \n CITES",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if(lstInfoBasicaFAU!=null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoBasicaFAU) {

                    cell = new PdfPCell(new Paragraph(detalle.getNombreComun() != null ? detalle.getNombreComun().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getNombreLaguna() != null ? detalle.getNombreLaguna().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getNombreCientifico() != null ? detalle.getNombreCientifico().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getZonaVida() != null ? detalle.getZonaVida().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getEpoca() != null ? detalle.getEpoca().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                }
        }

        return table; */
    }

        public  PdfPTable createAspectosBiologicos2(PdfWriter writer,Integer idPlanManejo) throws Exception {

            PdfPTable table = new PdfPTable(4);

            try {
                table.setWidthPercentage(95);

                GeometriaEspacialRequest request = new GeometriaEspacialRequest();
                request.setIdPlanManejo(idPlanManejo);
                request.setTipoGeometria("TGTIPBOSQ");
                ResultClassEntity result = planManejoGeometriaService.encontrarGeometrias(request);

                if (result.getData() != null) {
                    Map<String, Object> data = (Map<String, Object>) result.getData();

                    setearRowsColspanStatic("Tipos de Bosque de la UMF", 1, 4, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Tipo de Bosque ", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Área(ha)", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);

                    Double total = 0.00;
                    Double totalToPorcent = 0.00;
                    if (data.containsKey("TGTIPBOSQ")) {
                        Object tpAreaUmfObject = data.get("TGTIPBOSQ");
                        if (tpAreaUmfObject instanceof PlanManejoGeometriaResponse) {
                            PlanManejoGeometriaResponse tpAreaUmf = (PlanManejoGeometriaResponse) tpAreaUmfObject;
                            List<PlanManejoGeometriaResponse.Detalle> features = tpAreaUmf.getFeatures();
                            Map<String, List<PlanManejoGeometriaResponse.Detalle>> elementosFiltrados = features.stream().collect(
                                    Collectors.groupingBy(
                                            temp -> (String) temp.getProperties().get("COBERTURA"),
                                            LinkedHashMap::new,
                                            Collectors.toList()
                                    )
                            );
                            for (PlanManejoGeometriaResponse.Detalle temp : features) {
                                totalToPorcent += temp.getArea();
                            }

                            for (Map.Entry<String, List<PlanManejoGeometriaResponse.Detalle>> entry : elementosFiltrados.entrySet()) {
                                List<PlanManejoGeometriaResponse.Detalle> elementos = entry.getValue();
                                String nombre = entry.getKey();
                                Double area = 0.00;
                                String observacion = "";
                                setearRowsColspanData(nombre, 1, 1, table, Element.ALIGN_LEFT);
                                for (PlanManejoGeometriaResponse.Detalle detalle : elementos) {
                                    Map<String, Object> properties = detalle.getProperties();
                                    area += detalle.getArea();
                                    observacion = properties.containsKey("observacion") ? properties.get("observacion").toString() : "";
                                    total += detalle.getArea();
                                }

                                String porcentaje = String.valueOf(convertBigDecimalToThreeDecimals(BigDecimal.valueOf(obtenerPorcentaje(area, totalToPorcent))));
                                area = area/10000;
                                setearRowsColspanData(convertDoubleToFourDecimalsSm(area), 1, 1, table, Element.ALIGN_RIGHT);
                                setearRowsColspanData(porcentaje, 1, 1, table, Element.ALIGN_RIGHT);
                                setearRowsColspanData(observacion, 1, 1, table, Element.ALIGN_CENTER);
                            }
                        }
                    }
                    total = total/10000;
                    setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(convertDoubleToFourDecimalsSm(total), 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData("100.000", 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData("", 1, 1, table, Element.ALIGN_CENTER);
                }

//            List<InfBasicaAereaDetalleDto> lista = new ArrayList<>();
//            ResultClassEntity lstInfBasAerea = informacionBasicaService.listarInfBasicaAerea("PMFIC" , idPlanManejo, "PMFICABTB");
//
//                if (lstInfBasAerea.getData() != null) {
//                    lista = (List<InfBasicaAereaDetalleDto>) lstInfBasAerea.getData();
//
//
//                    setearRowsColspanStatic("Tipos de Bosque de la UMF", 1, 4, table, Element.ALIGN_CENTER);
//                    setearRowsColspanStatic("Tipo de Bosque ", 1, 1, table, Element.ALIGN_CENTER);
//                    setearRowsColspanStatic("Área(ha)", 1, 1, table, Element.ALIGN_CENTER);
//                    setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);
//                    setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);
//
//                    BigDecimal totalAreaHa = BigDecimal.ZERO;
//                    BigDecimal num = new BigDecimal(100);
//
//                    for (InfBasicaAereaDetalleDto a : lista) {
//                        if (a.getAreaHa() != null) {
//                                totalAreaHa = totalAreaHa.add(a.getAreaHa()) ;
//                            }
//                    }
//
//                    for (InfBasicaAereaDetalleDto b : lista) {
//                        BigDecimal totalAreaHaPorcentaje = BigDecimal.ZERO;
//                            if (b.getIdInfBasicaDet() != null) {
//
//                            if (b.getAreaHaPorcentaje() != null) {
//                                 //totalAreaHaPorcentaje=((num.multiply(b.getAreaHa())).divide(totalAreaHa));
//
//                                setearRowsColspanData(b.getNombre(), 1, 1, table, Element.ALIGN_LEFT);
//                                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(b.getAreaHa()), 1, 1, table, Element.ALIGN_RIGHT);
//                                setearRowsColspanData(convertBigDecimalToThreeDecimals(b.getAreaHaPorcentaje())+ "%", 1, 1, table, Element.ALIGN_RIGHT);
//                                setearRowsColspanData(b.getDescripcion(), 1, 1, table, Element.ALIGN_CENTER);
//                            }
//                        }
//
//                    }
//                    setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(totalAreaHa), 1, 1, table, Element.ALIGN_RIGHT);
//                    setearRowsColspanData("100.000%", 1, 1, table, Element.ALIGN_RIGHT);
//                    setearRowsColspanData("", 1, 1, table, Element.ALIGN_LEFT);
//
//                }
            } catch (Exception e) {
                log.error("ArchivoPDFPMFICServiceImpl - createAspectosBiologicos2 "+e.getMessage());
            }

        return table;

          
        }


    public  PdfPTable createInfoSocio1(PdfWriter writer,Integer idPlanManejo) throws Exception {

         PdfPTable table = new PdfPTable(4);

            try {
                
                table.setWidthPercentage(95);

                ResultClassEntity<CaracterizacionResponse> result = caracterizacionService.encontrarPor(idPlanManejo, "PMFIC");
                List<CaracterizacionResponse> listaInicial = new ArrayList<>();
                List<CaracterizacionResponse> listaPadre = new ArrayList<>();                                
                List<CaracterizacionResponse> listaHijo = new ArrayList<>();
                List<CaracterizacionResponse> listaSubHijo = new ArrayList<>();

                if (result!=null && result.getSuccess() && result.getData()!=null) {
                    listaInicial = (List<CaracterizacionResponse>) result.getData();

                    listaPadre = listaInicial.stream().filter(a -> a.getPadre()==null || a.getPadre().getId()==null || a.getPadre().getId()<1 ).collect(Collectors.toList());

                    for (CaracterizacionResponse e : listaPadre) {
                        listaHijo  = listaInicial.stream().filter(
                                        a -> a.getId()!=null && a.getPadre().getId()!=null &&
                                        e.getId()!=null &&
                                        e.getId().equals(a.getPadre().getId())

                                         ).collect(Collectors.toList());

                        for (CaracterizacionResponse x : listaHijo) {

                            listaSubHijo = listaInicial.stream().filter(
                                a -> a.getId()!=null && a.getPadre().getId()!=null &&
                                x.getId()!=null &&
                                x.getId().equals(a.getPadre().getId())

                                 ).collect(Collectors.toList());

                            x.setListaHijo(listaSubHijo);
                        }

                        e.setListaHijo(listaHijo);

                    }

                    System.out.println(listaPadre);
                }

                setearRowsColspanStatic("Caracterización de la Poblacion de la UMF y su entorno", 1, 4, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Tipos de Población", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Actividades Principales", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Principales Productos Comercializados", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Ubicación", 1, 1, table, Element.ALIGN_CENTER);

                if (listaPadre!=null && !listaPadre.isEmpty()) {

                    listaPadre.forEach(e->{
                        setearRowsColspanData(e.getNombre(), e.getListaHijo().size()*2, 1, table, Element.ALIGN_LEFT);
                            
                            e.getListaHijo().forEach(x->{

                                if (x.getSeleccionado()) {
                                    ZapfDingbatsList listado = new ZapfDingbatsList(51,20);
                                    listado.add(new ListItem(x.getNombre(), contenido));
                                    setearRowsColspanDataZ(listado, 2, 1, table, Element.ALIGN_LEFT);
                                }else{
                                    setearRowsColspanData(x.getNombre(), 2, 1, table, Element.ALIGN_LEFT);
                                }
                                setearRowsColspanData(x.getDetalle(), 2, 1, table, Element.ALIGN_LEFT);

                                x.getListaHijo().forEach(y->{

                                    if (y.getSeleccionado()) {
                                        ZapfDingbatsList listado = new ZapfDingbatsList(51,20);
                                        listado.add(new ListItem(y.getNombre(), contenido));
                                        setearRowsColspanDataZ(listado, 1, 1, table, Element.ALIGN_LEFT);
                                    }else{
                                        setearRowsColspanData(y.getNombre(), 1, 1, table, Element.ALIGN_LEFT);
                                    } 
                                });
                            });
                        }             
                    
                    );
                    
                }
            } catch (Exception e) {
                log.error("ArchivoPDFPMFICServiceImpl - createInfoSocio1 "+e.getMessage());
            }

        return table;
 
    }

    public  PdfPTable createInfoSocio2(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);

        try {
            
         table.setWidthPercentage(95);

         ResultClassEntity<InfraestructuraResponse> result = infraestructuraService.encontrarPor(idPlanManejo, "PMFIC");
         List<InfraestructuraResponse> dtos = new ArrayList<>();

         if (result!=null && result.getSuccess()) {
            dtos = (List<InfraestructuraResponse>) result.getData();
         }

         setearRowsColspanStatic("Infraestructura de la UMF y su entorno", 1, 5, table, Element.ALIGN_LEFT);
         setearRowsColspanStatic("Infraestructura", 2, 1, table, Element.ALIGN_CENTER);
         setearRowsColspanStatic("Nombre", 2, 1, table, Element.ALIGN_CENTER);
         setearRowsColspanStatic("Coordenadas UTM", 1, 2, table, Element.ALIGN_CENTER);
         setearRowsColspanStatic("Observaciones", 2, 1, table, Element.ALIGN_CENTER);
         setearRowsColspanStatic("Este(E)", 1, 1, table, Element.ALIGN_CENTER);
         setearRowsColspanStatic("Norte(N)", 1, 1, table, Element.ALIGN_CENTER);

         dtos.forEach(e->{
            if (e.getSeleccionado()) {
                ZapfDingbatsList listado = new ZapfDingbatsList(51,20);
                listado.add(new ListItem(e.getTipo(), contenido));
                setearRowsColspanDataZ(listado, 1, 1, table, Element.ALIGN_LEFT);
            }else{
                setearRowsColspanData(e.getTipo(), 1, 1, table, Element.ALIGN_LEFT);
            }

            setearRowsColspanData(e.getNombre(), 1, 1, table, Element.ALIGN_LEFT);
            Double coordinadax = 0.0;
            Double coordinaday = 0.0;
            try {
                Coordinate[] coordinates = e.getFeature().getGeometry().getCoordinates();
                coordinadax = coordinates[0].x;
                coordinaday = coordinates[0].y;
            } catch (Exception y) {
            }
       
            setearRowsColspanData(convertDoubleToFourDecimals(coordinadax), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanData(convertDoubleToFourDecimals(coordinaday), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanData(e.getObservacion(), 1, 1, table, Element.ALIGN_LEFT);
         });
         
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createInfoSocio2 "+e.getMessage());
        }

        return table;
       
    }



    public  PdfPTable createInfoSocio3(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);

        try {
            table.setWidthPercentage(95);

            ResultClassEntity<AntecedenteResponse> result = antecedenteService.encontrarPor(idPlanManejo, "PMFIC");
            List<AntecedenteResponse> dtos = new ArrayList<>();

            if (result!=null && result.getSuccess()) {
               dtos = (List<AntecedenteResponse>) result.getData();
            }

            setearRowsColspanStatic("Antecedentes de uso anterior e identificación de conflictos y propuestas de solución", 1, 5, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Actividad", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Especies mas extraidas", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Identificación de Conflicto", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Propuesta de soluciones al conflicto", 1, 1, table, Element.ALIGN_CENTER);
            
            if (dtos!=null && !dtos.isEmpty()) {

                dtos.forEach(e->{
                    setearRowsColspanData(e.getTipo(), 1, 1, table, Element.ALIGN_LEFT);
                    ZapfDingbatsList listado = new ZapfDingbatsList(32,20);
                    ZapfDingbatsList listadoObs = new ZapfDingbatsList(32,20);
                    ZapfDingbatsList listadoConflicto = new ZapfDingbatsList(32,20);
                    ZapfDingbatsList listadoPropuesta = new ZapfDingbatsList(32,20);
                    e.getEspecies().forEach(x->{
                        listado.add(new ListItem(x.getNombre(), contenido));
                    });
                    setearRowsColspanDataZ(listado, 1, 1, table, Element.ALIGN_LEFT);
                    e.getObservaciones().forEach(x->{
                        listadoObs.add(new ListItem(x.getDescripcion(), contenido));
                    });
                    setearRowsColspanDataZ(listadoObs, 1, 1, table, Element.ALIGN_LEFT);
                    e.getConflictos().forEach(x->{
                        listadoConflicto.add(new ListItem(x.getDescripcion(), contenido));
                    });
                    setearRowsColspanDataZ(listadoConflicto, 1, 1, table, Element.ALIGN_LEFT);
                    e.getPropuestasSoluciones().forEach(x->{
                        listadoPropuesta.add(new ListItem(x.getDescripcion(), contenido));
                    });
                    setearRowsColspanDataZ(listadoPropuesta, 1, 1, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData(e.getObservacion(), 1, 1, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData(e.getConflicto(), 1, 1, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData(e.getPropuestaSolucion(), 1, 1, table, Element.ALIGN_LEFT);
                });
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createInfoSocio2 "+e.getMessage());
        }
        return table; 
    }
    
    public  PdfPTable createOrdenamiento1(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(6);

        try {

            table.setWidthPercentage(95);

            List<VerticeResponse> verticesBloque = new ArrayList<>();
            GeometriaEspacialRequest request = new GeometriaEspacialRequest();
            request.setIdPlanManejo(idPlanManejo);
            request.setTipoGeometria("TPVERTQUIN");
            ResultClassEntity result2 =  planManejoGeometriaService.encontrarGeometrias(request);
            ResultClassEntity result =  planManejoGeometriaService.encontrarVerticesPor(idPlanManejo, "TPQUIN");
            if (result2.getData() != null) {
                Map<String, Object> data = (Map<String, Object>) result2.getData();
                if(result.getData()!=null){
                    verticesBloque = (List<VerticeResponse>) result.getData();
                }

            setearRowsColspanStatic("Superficie y ubicación de los bloques", 1, 6, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Bloque", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Superficie(ha)", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Coordenadas UTM del área de los bloques", 1, 3, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Observaciones", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Punto", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Este(e)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Norte(N)", 1, 1, table, Element.ALIGN_CENTER);

                if (data.containsKey("TPVERTQUIN")) {
                    Object tpAreaUmfObject = data.get("TPVERTQUIN");
                    if (tpAreaUmfObject instanceof PlanManejoGeometriaResponse) {
                        PlanManejoGeometriaResponse tpAreaUmf = (PlanManejoGeometriaResponse) tpAreaUmfObject;
                        List<PlanManejoGeometriaResponse.Detalle> features = tpAreaUmf.getFeatures();
                        Map<String, List<PlanManejoGeometriaResponse.Detalle>> elementosFiltrados = features.stream().collect(
                                Collectors.groupingBy(
                                        temp -> (String) temp.getProperties().get("bloque"),
                                        Collectors.toList()
                                )
                        );

                        elementosFiltrados.forEach((bloque, detalles) -> {
                            detalles.sort(Comparator.comparingInt(detalle -> Integer.parseInt((String) detalle.getProperties().get("vertice"))));
                        });

                        Integer contador = 0;
                        List<Map.Entry<String, List<PlanManejoGeometriaResponse.Detalle>>> entryList = new ArrayList<>(elementosFiltrados.entrySet());
                        for (int i = 0; i < entryList.size(); i++) {
                            Map.Entry<String, List<PlanManejoGeometriaResponse.Detalle>> entry = entryList.get(i);
                            List<PlanManejoGeometriaResponse.Detalle> elementos = entry.getValue();
                            VerticeResponse area = verticesBloque.get(i);
                            String observacion = "";
                            String vertice = "";
                            contador = contador + 1;
                            setearRowsColspanData(String.valueOf(contador), elementos.size(), 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(convertDoubleToFourDecimalsSm((area.getArea()!=null ? area.getArea() : 0.00) / 10000), elementos.size(), 1, table, Element.ALIGN_LEFT);
                            for (PlanManejoGeometriaResponse.Detalle detalle : elementos) {
                                Geometry polygon = detalle.getGeometry();
                                Coordinate[] coordinates = polygon.getCoordinates();
                                Coordinate coordinate = coordinates[0];
                                String firstCoordinateX = String.valueOf(coordinate.getX());
                                String firstCoordinateY = String.valueOf(coordinate.getY());
                                Map<String, Object> properties = detalle.getProperties();
                                observacion = properties.containsKey("observacion") ? properties.get("observacion").toString() : "";
                                vertice = properties.containsKey("vertice") ? properties.get("vertice").toString() : "";
                                setearRowsColspanData(vertice, 1, 1, table, Element.ALIGN_LEFT);
                                setearRowsColspanData(firstCoordinateX, 1, 1, table, Element.ALIGN_LEFT);
                                setearRowsColspanData(firstCoordinateY, 1, 1, table, Element.ALIGN_LEFT);
                                setearRowsColspanData(observacion, 1, 1, table, Element.ALIGN_LEFT);
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createOrdenamiento1 "+e.getMessage());
        }

        return table;
    
    }

    private String obtenerVertice7(VerticeResponse verticeResponse) {
        if (verticeResponse.getVertices() != null) {
            for (Object vertex : verticeResponse.getVertices()) {
                if (vertex instanceof Map) {
                    Map<String, Object> vertexMap = (Map<String, Object>) vertex;
                    Map<String, Object> propertiesGeoDto = (Map<String, Object>) vertexMap.get("properties");
                    if (propertiesGeoDto != null && propertiesGeoDto.get("vertice") != null) {
                        return propertiesGeoDto.get("vertice").toString();
                    }
                }
            }
        }
        return "";
    }
    
    public  PdfPTable createOrdenamiento2(PdfWriter writer,Integer idPlanManejo) throws Exception {
        
        PdfPTable table = new PdfPTable(6);

        try {
            
            table.setWidthPercentage(95);

            List<VerticeResponse> verticesBloque = new ArrayList<>();
            GeometriaEspacialRequest request = new GeometriaEspacialRequest();
            request.setIdPlanManejo(idPlanManejo);
            request.setTipoGeometria("TPVERTAPROVBLOQ");
            ResultClassEntity result2 =  planManejoGeometriaService.encontrarGeometrias(request);
            ResultClassEntity result =  planManejoGeometriaService.encontrarVerticesPor(idPlanManejo, "TPAPROVECHAMIENTOBLQ");
            if (result2.getData() != null) {
                Map<String, Object> data = (Map<String, Object>) result2.getData();
                if(result.getData()!=null){
                    verticesBloque = (List<VerticeResponse>) result.getData();
                }

                setearRowsColspanStatic("Superficie y ubicación del área de aprovechamiento del primer bloque", 1, 6, table, Element.ALIGN_CENTER);

                setearRowsColspanStatic("Anexo o Sector", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Coordenada UTM del área de aprovechamiento del primer bloque", 1, 3, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Observaciones", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Punto", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Este(E)", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Norte(N)", 1, 1, table, Element.ALIGN_CENTER);

                Double areaTotal = 0.00;
                if (data.containsKey("TPVERTAPROVBLOQ")) {
                    Object tpAreaUmfObject = data.get("TPVERTAPROVBLOQ");
                    if (tpAreaUmfObject instanceof PlanManejoGeometriaResponse) {
                        PlanManejoGeometriaResponse tpAreaUmf = (PlanManejoGeometriaResponse) tpAreaUmfObject;
                        List<PlanManejoGeometriaResponse.Detalle> features = tpAreaUmf.getFeatures();
                        Map<String, List<PlanManejoGeometriaResponse.Detalle>> elementosFiltrados = features.stream().collect(
                                Collectors.groupingBy(
                                        temp -> (String) temp.getProperties().get("bloque"),
                                        Collectors.toList()
                                )
                        );

                        elementosFiltrados.forEach((bloque, detalles) -> {
                            detalles.sort(Comparator.comparingInt(detalle -> Integer.parseInt((String) detalle.getProperties().get("vertice"))));
                        });

                        //Calcular área total
                        for(VerticeResponse ver : verticesBloque){
                            areaTotal += (ver.getArea()!=null ? ver.getArea() : 0.00) / 10000;
                        }

                        Integer contador = 0;
                        for (Map.Entry<String, List<PlanManejoGeometriaResponse.Detalle>> entry : elementosFiltrados.entrySet()) {
                            List<PlanManejoGeometriaResponse.Detalle> elementos = entry.getValue();
                            String observacion = "";
                            String vertice = "";
                            contador = contador + 1;
                            setearRowsColspanData(String.valueOf(contador), elementos.size(), 1, table, Element.ALIGN_LEFT);
                            for (PlanManejoGeometriaResponse.Detalle detalle : elementos) {
                                Geometry polygon = detalle.getGeometry();
                                Coordinate[] coordinates = polygon.getCoordinates();
                                Coordinate coordinate = coordinates[0];
                                String firstCoordinateX = String.valueOf(coordinate.getX());
                                String firstCoordinateY = String.valueOf(coordinate.getY());
                                Map<String, Object> properties = detalle.getProperties();
                                observacion = properties.containsKey("observacion") ? properties.get("observacion").toString() : "";
                                vertice = properties.containsKey("vertice") ? properties.get("vertice").toString() : "";
                                setearRowsColspanData(vertice, 1, 1, table, Element.ALIGN_LEFT);
                                setearRowsColspanData(firstCoordinateX, 1, 1, table, Element.ALIGN_LEFT);
                                setearRowsColspanData(firstCoordinateY, 1, 1, table, Element.ALIGN_LEFT);
                                setearRowsColspanData(observacion, 1, 1, table, Element.ALIGN_LEFT);
                                setearRowsColspanData("", 1, 1, table, Element.ALIGN_LEFT);
                            }
                        }
                    }
                }
                setearRowsColspanStatic("Área de aprovechamiento en el primer bloque(ha)", 1, 5, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic(convertDoubleToFourDecimalsSm(areaTotal), 1, 5, table, Element.ALIGN_LEFT);
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createOrdenamiento2 "+e.getMessage());
        }

        return table;
      
    }


    
    public  PdfPTable createOrdenamiento3(PdfWriter writer,Integer idPlanManejo) throws Exception {


        PdfPTable table = new PdfPTable(5);

        try {
            
            table.setWidthPercentage(95);
            List<VerticeResponse> verticesBloque = new ArrayList<>();
            GeometriaEspacialRequest request = new GeometriaEspacialRequest();
            request.setIdPlanManejo(idPlanManejo);
            request.setTipoGeometria("TPVERTPARC");
            ResultClassEntity result2 =  planManejoGeometriaService.encontrarGeometrias(request);
            ResultClassEntity result =  planManejoGeometriaService.encontrarVerticesPor(idPlanManejo, "TPPARC");
            if (result2.getData() != null) {
                Map<String, Object> data = (Map<String, Object>) result2.getData();
                if(result.getData()!=null){
                    verticesBloque = (List<VerticeResponse>) result.getData();
                }

                setearRowsColspanStatic("Superficie y ubicación de la PC del año operativo", 1, 5, table, Element.ALIGN_CENTER);

                setearRowsColspanStatic("Anexo o Sector", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Coordenadas UTM de la PC del año operativo", 1, 3, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Observaciones", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Punto", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Este(E)", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Norte(N)", 1, 1, table, Element.ALIGN_CENTER);

                Double areaTotal = 0.00;
                if (data.containsKey("TPVERTPARC")) {
                    Object tpAreaUmfObject = data.get("TPVERTPARC");
                    if (tpAreaUmfObject instanceof PlanManejoGeometriaResponse) {
                        PlanManejoGeometriaResponse tpAreaUmf = (PlanManejoGeometriaResponse) tpAreaUmfObject;
                        List<PlanManejoGeometriaResponse.Detalle> features = tpAreaUmf.getFeatures();
                        Map<String, List<PlanManejoGeometriaResponse.Detalle>> elementosFiltrados = features.stream().collect(
                                Collectors.groupingBy(
                                        temp -> (String) temp.getProperties().get("bloque"),
                                        Collectors.toList()
                                )
                        );

                        elementosFiltrados.forEach((bloque, detalles) -> {
                            detalles.sort(Comparator.comparingInt(detalle -> Integer.parseInt((String) detalle.getProperties().get("vertice"))));
                        });

                        //Calcular área total
                        for(VerticeResponse ver : verticesBloque){
                            areaTotal += (ver.getArea()!=null ? ver.getArea() : 0.00) / 10000;
                        }

                        Integer contador = 0;
                        for (Map.Entry<String, List<PlanManejoGeometriaResponse.Detalle>> entry : elementosFiltrados.entrySet()) {
                            List<PlanManejoGeometriaResponse.Detalle> elementos = entry.getValue();
                            String observacion = "";
                            contador = contador + 1;
                            setearRowsColspanData(String.valueOf(contador), elementos.size(), 1, table, Element.ALIGN_LEFT);
                            Integer point = 1;
                            for (PlanManejoGeometriaResponse.Detalle detalle : elementos) {
                                Geometry polygon = detalle.getGeometry();
                                Coordinate[] coordinates = polygon.getCoordinates();
                                Coordinate coordinate = coordinates[0];
                                String firstCoordinateX = String.valueOf(coordinate.getX());
                                String firstCoordinateY = String.valueOf(coordinate.getY());
                                Map<String, Object> properties = detalle.getProperties();
                                observacion = properties.containsKey("observacion") ? properties.get("observacion").toString() : "";
                                setearRowsColspanData(point.toString(), 1, 1, table, Element.ALIGN_LEFT);
                                setearRowsColspanData(firstCoordinateX, 1, 1, table, Element.ALIGN_LEFT);
                                setearRowsColspanData(firstCoordinateY, 1, 1, table, Element.ALIGN_LEFT);
                                setearRowsColspanData(observacion, 1, 1, table, Element.ALIGN_LEFT);
                                point++;
                            }
                        }
                    }
                }
                setearRowsColspanStatic("Área de la PC del año operativo(ha)", 1, 4, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic(convertDoubleToFourDecimalsSm(areaTotal), 1, 4, table, Element.ALIGN_LEFT);
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createOrdenamiento3 "+e.getMessage());
        }

        return table;

    }



    
    public  PdfPTable createOrdenamiento4(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);

        try {
            
            table.setWidthPercentage(95);

            SistemaManejoForestalDto lista = new SistemaManejoForestalDto();
            ResultClassEntity result =  sistemaManejoForestalService.obtener(idPlanManejo, "PMFIC");

            if (result.getData() != null) {
                lista = (SistemaManejoForestalDto) result.getData();
                
                setearRowsColspanStatic("Medidas", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Descripción", 1, 1, table, Element.ALIGN_CENTER);

                 for (SistemaManejoForestalDetalleEntity e : lista.getDetalle()) {
                    setearRowsColspanData(e.getActividades(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getDescripcionSistema(), 1, 1, table, Element.ALIGN_LEFT);
                }
            }
            
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createOrdenamiento4 "+e.getMessage());
        }

        return table;
 
    }

    public  PdfPTable createOrdenamiento5(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);

        try {
            
            table.setWidthPercentage(95);
            List<PotencialProduccionForestalEntity> listaProduccionForestal = potencialProduccionForestalRepository
                .ListarPotencialProducForestal(idPlanManejo, "PMFIC", null, null);
                PotencialProduccionForestalEntity data = new PotencialProduccionForestalEntity();
            if (listaProduccionForestal!=null && !listaProduccionForestal.isEmpty()) {
                data = listaProduccionForestal.get(0);                
            }

            Double totalAreaInventariada = (data.getTamanioParcela()!=null ?data.getTamanioParcela():0.0 ) *
                                            (data.getNroParcela()!=null ?data.getNroParcela():0.0 );

            Double intensidadMuestreoPorcentaje = (data.getIntensidadMuestreoPorcentaje()!=null ?data.getIntensidadMuestreoPorcentaje():0.0 ) *
                                            (data.getNroParcela()!=null ?data.getNroParcela():0.0 );

            setearRowsColspanData("Tamaño de parcela para potencial maderable", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanData(convertDoubleToTwoDecimals(data.getTamanioParcela()), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanData("Número de parcelas", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanData(data.getNroParcela()!=null ? data.getNroParcela().toString() : "", 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanData("Área total inventariada para potencial maderable (Ha)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanData(convertDoubleToTwoDecimals(totalAreaInventariada), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanData("Tamaño de parcela para regerenación de fustales (Ha)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanData(convertDoubleToTwoDecimals(data.getIntensidadMuestreoPorcentaje()), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanData(" Área muestreada para regeneración de fustales (Ha)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanData(convertDoubleToTwoDecimals(intensidadMuestreoPorcentaje), 1, 1, table, Element.ALIGN_RIGHT);
            
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createOrdenamiento4 "+e.getMessage());
        }

        return table;
 
    }

    public void createInventarioFinesAprovechamiento8_1_1(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(6);

        try {
            
            table.setWidthPercentage(95);
            
                
            createDescripcionSubTitulo(document, "Arboles Aprovechables");

            setearRowsColspanStatic("Resumen de resultados del inventario forestal con fines maderables", 1, 6, table, Element.ALIGN_LEFT);

            setearRowsColspanStatic("N° ha inventariadas", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Total", 1, 4, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Tipo de Bosque", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Especie (Nombre Común)", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Número de árboles(N)", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Volúmen Comercial(vc)", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("N°", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("m3(r)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Total", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("0", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("0", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("", 1, 1, table, Element.ALIGN_CENTER);

            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 

            
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createInventarioFinesAprovechamiento8_1_1 "+e.getMessage());
        }

    }

    public  void createInventarioFinesAprovechamiento2(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(6);

        try {
            
            table.setWidthPercentage(95);
            Paragraph preface = new Paragraph();
            
            setearRowsColspanStatic("Resumen de resultados del inventario forestal con fines maderables", 1, 6, table, Element.ALIGN_LEFT);

            setearRowsColspanStatic("N° ha inventariadas", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Total", 1, 4, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Tipo de Bosque", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Especie (Nombre Común)", 2, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Número de árboles(N)", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Volúmen Comercial(vc)", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("N°", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("m3(r)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);

            setearRowsColspanStatic("Total", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("0", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("0", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("", 1, 1, table, Element.ALIGN_CENTER);

            document.add(table); 
            preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 

            
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createInventarioFinesAprovechamiento2 "+e.getMessage());
        }

    }

    public void createInventarioFinesAprovechamiento8_1_2(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);

        try {
            
            table.setWidthPercentage(95);


            ResultEntity result = inventarioCensoForestalDetalleService.recursosForestalesMaderables(idPlanManejo,"TPPARC","PMFIC");
            RecursosForestalesMaderablesDTO recursosforestales = new RecursosForestalesMaderablesDTO();
            List<RecursosForestalesMaderablesParcelaDTO> recursosForestalesMaderablesParcelas = new ArrayList<>();

            if (result!=null && result.getIsSuccess()) {
                recursosforestales = (RecursosForestalesMaderablesDTO) result.getItem();
                recursosForestalesMaderablesParcelas = recursosforestales.getRecursosForestalesMaderablesParcelas();
            }

            setearRowsColspanData("Área total censadas(ha)", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(recursosforestales.getAreaTotalCensada()) , 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanData("N° de especies censadas", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanData(recursosforestales.getEspeciesCensadas()!=null ? recursosforestales.getEspeciesCensadas().toString():"", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanData("N° de árboles censados", 1, 2, table, Element.ALIGN_CENTER);
            setearRowsColspanData(recursosforestales.getArbolesCensados()!=null ? recursosforestales.getArbolesCensados().toString():"", 1, 1, table, Element.ALIGN_CENTER);

            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 

            if (recursosForestalesMaderablesParcelas!=null && !recursosForestalesMaderablesParcelas.isEmpty()) {
                
                for (RecursosForestalesMaderablesParcelaDTO e : recursosForestalesMaderablesParcelas) {
 
                    BigDecimal[] sumTotalArbolesHa = { BigDecimal.ZERO };
                    BigDecimal[] sumTotalVolumenHa = { BigDecimal.ZERO };

                    e.getRecursosForestalesMaderablesParcelaDetalles().forEach(x->{
                        sumTotalArbolesHa[0] = sumTotalArbolesHa[0].add(x.getTotalArbolesHa());
                        sumTotalVolumenHa[0] = sumTotalVolumenHa[0].add(x.getTotalVolumenHa());

                    });

                    PdfPTable table2 = new PdfPTable(12);
                    table2.setWidthPercentage(95);

                    setearRowsColspanStatic("Parcela de corta :  "+e.getParcela(), 1, 8, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Área de la PC:  "+convertBigDecimalToFourDecimalsSm(e.getAreaParcela()), 1, 4, table2, Element.ALIGN_CENTER);

                    setearRowsColspanStatic("Nombre Común", 2, 1, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Var", 2, 1, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("DAP(cm)", 1, 7, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Total en PC", 2, 1, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Total por ha", 2, 1, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("%", 2, 1, table2, Element.ALIGN_CENTER);
        
                    setearRowsColspanStatic("30-40", 1, 1, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("40-50", 1, 1, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("50-60", 1, 1, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("60-70", 1, 1, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("70-80", 1, 1, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("80-90", 1, 1, table2, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("+90", 1, 1, table2, Element.ALIGN_CENTER);
                    
                    e.getRecursosForestalesMaderablesParcelaDetalles().forEach(x->{

                        setearRowsColspanData(x.getNombreComun(), 2, 1, table2, Element.ALIGN_LEFT);
                        setearRowsColspanData("N", 1, 1, table2, Element.ALIGN_LEFT);
                        
                        
                        setearRowsColspanData(x.getN30a40()!=null ? x.getN30a40().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getN40a50()!=null ? x.getN40a50().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getN50a60()!=null ? x.getN50a60().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getN60a70()!=null ? x.getN60a70().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getN70a80()!=null ? x.getN70a80().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getN80a90()!=null ? x.getN80a90().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getN90amas()!=null ? x.getN90amas().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getTotalArboles()!=null ? x.getTotalArboles().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(x.getTotalArbolesHa()), 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToTwoDecimals(x.getTotalArbolesHa().multiply(new BigDecimal(100)).divide((sumTotalArbolesHa[0].compareTo(BigDecimal.ZERO)>0 ? sumTotalArbolesHa[0] : BigDecimal.ONE), 2, RoundingMode.HALF_UP)), 1, 1, table2, Element.ALIGN_RIGHT);

                        setearRowsColspanData("Vc(m3)", 1, 1, table2, Element.ALIGN_LEFT);
                        setearRowsColspanData(x.getV30a40()!=null ? x.getV30a40().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getV40a50()!=null ? x.getV40a50().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getV50a60()!=null ? x.getV50a60().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getV60a70()!=null ? x.getV60a70().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getV70a80()!=null ? x.getV70a80().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getV80a90()!=null ? x.getV80a90().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(x.getV90amas()!=null ? x.getV90amas().toString() : "", 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(x.getTotalVolumen()) , 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(x.getTotalVolumenHa()), 1, 1, table2, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToTwoDecimals(x.getTotalVolumenHa().multiply(new BigDecimal(100)).divide((sumTotalVolumenHa[0].compareTo(BigDecimal.ZERO)>0 ? sumTotalVolumenHa[0] : BigDecimal.ONE), 2, RoundingMode.HALF_UP)), 1, 1, table2, Element.ALIGN_RIGHT);

                    });

                    setearRowsColspanStatic("Total", 2, 1, table2, Element.ALIGN_LEFT);
                    setearRowsColspanStatic("N", 1, 1, table2, Element.ALIGN_LEFT);
                    setearRowsColspanStatic(convertBigDecimalNoDecimals(e.getTotalN30a40()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalNoDecimals(e.getTotalN40a50()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalNoDecimals(e.getTotalN50a60()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalNoDecimals(e.getTotalN60a70()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalNoDecimals(e.getTotalN70a80()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalNoDecimals(e.getTotalN80a90()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalNoDecimals(e.getTotalN90amas()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalNoDecimals(e.getTotalNarboles()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalNoDecimals(e.getTotalNarbolesHa()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic("100.000", 1, 1, table2, Element.ALIGN_RIGHT);
        
                    setearRowsColspanStatic("Vc(m3)", 1, 1, table2, Element.ALIGN_LEFT);
                    setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(e.getTotalV30a40()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(e.getTotalV40a50()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(e.getTotalV50a60()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(e.getTotalV60a70()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(e.getTotalV70a80()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(e.getTotalV80a90()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(e.getTotalV90amas()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(e.getTotalVolumen()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(e.getTotalVolumenHa()), 1, 1, table2, Element.ALIGN_RIGHT);
                    setearRowsColspanStatic("100.00", 1, 1, table2, Element.ALIGN_RIGHT);

                    document.add(table2); 
                    preface = new Paragraph();
                    addEmptyLine(preface, 1);    
                    document.add(preface); 

                };
            }
            
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createInventarioFinesAprovechamiento8_1_2 "+e.getMessage());
        }

    }


    public void createInventarioFinesAprovechamientoNoMaderables8_2_1(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(8);

        try {
            
            table.setWidthPercentage(95);
            
             List<InventarioCensoForestalEntity> lista = new ArrayList<>();
            ResultEntity result = inventarioCensoForestalDetalleService.listarInventario(idPlanManejo, "TCENINVNM");

            if (result.getData() != null) {
                lista = (List<InventarioCensoForestalEntity>) result.getData();

                setearRowsColspanStatic("Sector", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Área(ha)", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Especie", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Producto", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("N° Total de individuos", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Individ./ha", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Unidad", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Cantidad", 1, 1, table, Element.ALIGN_CENTER);

                
                    Map<Object, List<InventarioCensoForestalDetalleEntity>> itemsByTeam2 = new HashMap<Object, List<InventarioCensoForestalDetalleEntity>>();
                    itemsByTeam2 = lista.get(0).getLista().stream().collect(Collectors.groupingBy(item -> item.getUnidadTrabajo()));
                
                  

                    for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry : itemsByTeam2.entrySet()) {
                       setearRowsColspanData(entry.getKey().toString(), entry.getValue().size(), 1, table, Element.ALIGN_CENTER);
                       setearRowsColspanData("", entry.getValue().size(), 1, table, Element.ALIGN_CENTER);

                    
                     Map<Object, List<InventarioCensoForestalDetalleEntity>> itemsByTeam3 = new HashMap<Object, List<InventarioCensoForestalDetalleEntity>>();
                     itemsByTeam3 = entry.getValue().stream().collect(Collectors.groupingBy(p -> p.getNombreCientifico() + p.getProductoTipo() + p.getUnidadMedida()));
                        for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry2 : itemsByTeam3.entrySet()) {

                            Double cantidad = 0.00;
                            Double numeroArbol = 0.00;
                            String nombreCientifico = "";
                            String productoTipo = "";
                            String unidadMedida = "";
                            
                                 for (InventarioCensoForestalDetalleEntity i : entry2.getValue()) {
                                    if (i.getCantidad() != null) {
                                        cantidad += i.getCantidad(); 
                                    }

                                    if (!i.getNumeroArbol().equals("")) {
                                        numeroArbol += Double.valueOf(i.getNumeroArbol());
                                    }
                                    nombreCientifico = i.getNombreCientifico();
                                    productoTipo = i.getProductoTipo();
                                    unidadMedida = i.getUnidadMedida();

                            }

                            setearRowsColspanData(nombreCientifico, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(productoTipo, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(convertDoubleNoDecimals(numeroArbol), 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData("", 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(unidadMedida, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(convertDoubleNoDecimals(cantidad), 1, 1, table, Element.ALIGN_CENTER);
                            
                           
                        }
                        
                       }
                    
                    
                
            }
        
            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 

            
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createInventarioFinesAprovechamientoNoMaderables8_2_2 "+e.getMessage());
        }
    }

    public void createInventarioFinesAprovechamientoNoMaderables8_2_2(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(8);

        try {
            
            table.setWidthPercentage(95);
            
             List<InventarioCensoForestalEntity> lista = new ArrayList<>();
            ResultEntity result = inventarioCensoForestalDetalleService.listarInventario(idPlanManejo, "TCENCENNM");

            if (result.getData() != null) {
                lista = (List<InventarioCensoForestalEntity>) result.getData();

                setearRowsColspanStatic("Sector", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Área(ha)", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Especie", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Producto", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("N° Total de individuos", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Individ./ha", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Unidad", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Cantidad", 1, 1, table, Element.ALIGN_CENTER);

                
                    Map<Object, List<InventarioCensoForestalDetalleEntity>> itemsByTeam2 = new HashMap<Object, List<InventarioCensoForestalDetalleEntity>>();
                    itemsByTeam2 = lista.get(0).getLista().stream().collect(Collectors.groupingBy(item -> item.getUnidadTrabajo()));
                
                  

                    for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry : itemsByTeam2.entrySet()) {
                       setearRowsColspanData(entry.getKey().toString(), entry.getValue().size(), 1, table, Element.ALIGN_CENTER);
                       setearRowsColspanData("", entry.getValue().size(), 1, table, Element.ALIGN_CENTER);

                    
                     Map<Object, List<InventarioCensoForestalDetalleEntity>> itemsByTeam3 = new HashMap<Object, List<InventarioCensoForestalDetalleEntity>>();
                     itemsByTeam3 = entry.getValue().stream().collect(Collectors.groupingBy(p -> p.getNombreCientifico() + p.getProductoTipo() + p.getUnidadMedida()));
                        for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry2 : itemsByTeam3.entrySet()) {
                            
                            Double cantidad = 0.00;
                            Double numeroArbol = 0.00;
                            String nombreCientifico = "";
                            String productoTipo = "";
                            String unidadMedida = "";
                            
                                 for (InventarioCensoForestalDetalleEntity i : entry2.getValue()) {
                                    if (i.getCantidad() != null) {
                                        cantidad += i.getCantidad(); 
                                    }

                                    if (!i.getNumeroArbol().equals("")) {
                                        numeroArbol += Double.valueOf(i.getNumeroArbol());
                                    }
                                    nombreCientifico = i.getNombreCientifico();
                                    productoTipo = i.getProductoTipo();
                                    unidadMedida = i.getUnidadMedida();

                            }

                            setearRowsColspanData(nombreCientifico, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(productoTipo, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(convertDoubleNoDecimals(numeroArbol), 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData("", 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(unidadMedida, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(convertDoubleNoDecimals(cantidad), 1, 1, table, Element.ALIGN_CENTER);
                            

                            
                            
                           
                        }
                        
                       }
                    
                    
                
            }
        
            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 

            
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createInventarioFinesAprovechamientoNoMaderables8_2_2 "+e.getMessage());
        }

    }

    public void createSistemaManejoForestalUsoMultiple9_0(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);

        try {
            
            table.setWidthPercentage(95);

            GeometriaEspacialRequest request = new GeometriaEspacialRequest();
            request.setIdPlanManejo(idPlanManejo);
            request.setTipoGeometria("TPZONUMF");
            ResultClassEntity result = planManejoGeometriaService.encontrarGeometrias(request);

            if (result.getData() != null) {
                Map<String, Object> data = (Map<String, Object>) result.getData();
                Double total = 0.00;
                if (data.containsKey("TPZONUMF")) {
                     setearRowsColspanStatic("Zonificación de la UMF", 1, 3, table, Element.ALIGN_CENTER);
                     setearRowsColspanStatic("Categoría de la zonificación de la UMF", 1, 1, table, Element.ALIGN_CENTER);
                     setearRowsColspanStatic("Uso Potencial", 1, 1, table, Element.ALIGN_CENTER);
                     setearRowsColspanStatic("Actividades a realizar", 1, 1, table, Element.ALIGN_CENTER);

                    Object tpAreaUmfObject = data.get("TPZONUMF");
                    if (tpAreaUmfObject instanceof PlanManejoGeometriaResponse) {
                        PlanManejoGeometriaResponse tpAreaUmf = (PlanManejoGeometriaResponse) tpAreaUmfObject;
                        List<PlanManejoGeometriaResponse.Detalle> features = tpAreaUmf.getFeatures();
                        Map<String, List<PlanManejoGeometriaResponse.Detalle>> elementosFiltrados = features.stream().collect(Collectors.groupingBy(temp -> (String) temp.getProperties().get("zona")));
                        for (PlanManejoGeometriaResponse.Detalle temp : features) {
                            total += temp.getArea();
                        }

                        for (Map.Entry<String, List<PlanManejoGeometriaResponse.Detalle>> entry : elementosFiltrados.entrySet()) {
                            List<PlanManejoGeometriaResponse.Detalle> elementos = entry.getValue();
                            String zona = entry.getKey();
                            String usoPotencial = "";
                            String actRealizar = "";
                            setearRowsColspanData(zona, 1, 1, table, Element.ALIGN_LEFT);
                            for (PlanManejoGeometriaResponse.Detalle detalle : elementos) {
                                Map<String, Object> properties = detalle.getProperties();
                                usoPotencial = properties.containsKey("usoPotencial") ? properties.get("usoPotencial").toString() : "";
                                actRealizar = properties.containsKey("actRealizar") ? properties.get("actRealizar").toString() : "";
                                setearRowsColspanData(usoPotencial, 1, 1, table, Element.ALIGN_LEFT);
                                setearRowsColspanData(actRealizar, 1, 1, table, Element.ALIGN_LEFT);
                            }
                        }
                    }

                    total = total/10000;
                    setearRowsColspanData("Total ", 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(BigDecimal.valueOf(total)), 1, 2, table, Element.ALIGN_LEFT);
                }
            }

//            List<ManejoBosqueEntity> lista = new ArrayList<>();
//            ResultClassEntity<List<ManejoBosqueEntity>> result = manejoBosqueService.ListarManejoBosque(idPlanManejo,  "PMFIC", "PMFICSMFUMCZUMF", null, null, null);
//
//            if (result.getData() != null) {
//                lista = (List<ManejoBosqueEntity>) result.getData();
//
//             setearRowsColspanStatic("Zonificación de la UMF", 1, 3, table, Element.ALIGN_CENTER);
//             setearRowsColspanStatic("Categoría de la zonificación de la UMF", 1, 1, table, Element.ALIGN_CENTER);
//             setearRowsColspanStatic("Uso Potencial", 1, 1, table, Element.ALIGN_CENTER);
//             setearRowsColspanStatic("Actividades a realizar", 1, 1, table, Element.ALIGN_CENTER);
//
//             for (ManejoBosqueEntity e : lista) {
//                for (ManejoBosqueDetalleEntity det : e.getListManejoBosqueDetalle()) {
//
//                    setearRowsColspanData(det.getOrdenamiento(), 1, 1, table, Element.ALIGN_CENTER);
//                    setearRowsColspanData(det.getObservacion(), 1, 1, table, Element.ALIGN_CENTER);
//                    setearRowsColspanData(det.getActividad(), 1, 1, table, Element.ALIGN_CENTER);
//
//                }
//
//             }
//
//            }
//             setearRowsColspanStatic("Total", 1, 3, table, Element.ALIGN_LEFT);

             
            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 
            
        } catch (Exception e) {
            log.info(e);
        }

    }

    public void createInventarioFinesAprovechamientoMaderables9_1_1(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);

        try {
            
            table.setWidthPercentage(95);

             List<ManejoBosqueEntity> lista = new ArrayList<>();
             ManejoBosqueDetalleEntity obj = new ManejoBosqueDetalleEntity();
            ResultClassEntity<List<ManejoBosqueEntity>> result = manejoBosqueService.ListarManejoBosque(idPlanManejo,  "PMFIC", "PMFICSMFUMMFFM", null, null, null);

            if (result.getData() != null) {
                lista = (List<ManejoBosqueEntity>) result.getData();

                
            createDescripcionSubTitulo(document, "Sistema de manejo forestal con fines maderables");

                for (ManejoBosqueEntity e : lista) {
                    for (ManejoBosqueDetalleEntity det : e.getListManejoBosqueDetalle()) {
                        if (det.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFMSMFCFM")) {
                            obj = det;
                        }
                    }
                    
                        setearRowsColspanData(obj.getTratamientoSilvicultural(), 1, 1, table, Element.ALIGN_LEFT);
                    
                }
                
            }
            
            
            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 
        } catch (Exception e) {
            log.info(e);
        }

    }

    public void createCicloCorta9_1_2(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);

        try {
            
            table.setWidthPercentage(95);

            List<ManejoBosqueEntity> lista = new ArrayList<>();
             ManejoBosqueDetalleEntity obj2 = new ManejoBosqueDetalleEntity();
            ResultClassEntity<List<ManejoBosqueEntity>> result = manejoBosqueService.ListarManejoBosque(idPlanManejo,  "PMFIC", "PMFICSMFUMMFFM", null, null, null);

            if (result.getData() != null) {
                lista = (List<ManejoBosqueEntity>) result.getData();

                
            createDescripcionSubTitulo(document, "Ciclo de Corta");

              for (ManejoBosqueEntity e : lista) {
                    for (ManejoBosqueDetalleEntity det : e.getListManejoBosqueDetalle()) {
                        if (det.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFMCC")) {
                            obj2 = det;
                        }
                    }

                }
                setearRowsColspanData(obj2.getTratamientoSilvicultural(), 1, 1, table, Element.ALIGN_LEFT);
                
                    
            }
                
            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 
        } catch (Exception e) {
            log.info(e);
        }

    }

    public void createActividadesAprovEquipos9_1_3(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);

        try {
            
            table.setWidthPercentage(95);

            List<ManejoBosqueEntity> lista = new ArrayList<>();
            ResultClassEntity<List<ManejoBosqueEntity>> result = manejoBosqueService.ListarManejoBosque(idPlanManejo,  "PMFIC", "PMFICSMFUMMFFM", null, null, null);


            if (result.getData() != null) {
                lista = (List<ManejoBosqueEntity>) result.getData();

                
            setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Descripción del sistema a utilizar", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Maquinarias, equipos e insumos a utilizar", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Personal Requerido", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);

            for (ManejoBosqueEntity e : lista) {
                    for (ManejoBosqueDetalleEntity det : e.getListManejoBosqueDetalle()) {
                        if (det.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFMAAEUFM")) {
                            setearRowsColspanData(det.getTratamientoSilvicultural(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(det.getDescripcionTratamiento(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(det.getDescripcionCamino(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(det.getDescripcionManoObra(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(det.getDescripcionOtro(), 1, 1, table, Element.ALIGN_LEFT);
                        }
                    }

                }

            }

            
            
            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 
        } catch (Exception e) {
            log.info(e);
        }

    }

    public void createInventarioFinesAprovechamientoNoMaderables9_2_1(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);

        try {
            
            table.setWidthPercentage(95);

             List<ManejoBosqueEntity> lista = new ArrayList<>();
             ManejoBosqueDetalleEntity obj = new ManejoBosqueDetalleEntity();
            ResultClassEntity<List<ManejoBosqueEntity>> result = manejoBosqueService.ListarManejoBosque(idPlanManejo,  "PMFIC", "PMFICSMFUMMFFNM", null, null, null);


            if (result.getData() != null) {
                lista = (List<ManejoBosqueEntity>) result.getData();

                
            createDescripcionSubTitulo(document, "Sistema de manejo forestal con fines no maderables");

                for (ManejoBosqueEntity e : lista) {
                    for (ManejoBosqueDetalleEntity det : e.getListManejoBosqueDetalle()) {
                        if (det.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFNMSMFNM")) {
                            obj = det;
                        }
                    }

                }
                setearRowsColspanData(obj.getTratamientoSilvicultural(), 1, 1, table, Element.ALIGN_LEFT);

            }
            
            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 
        } catch (Exception e) {
            log.info(e);
        }

    }

    public void createCicloAprovechamiento9_2_2(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);

        try {
            
            table.setWidthPercentage(95);

            List<ManejoBosqueEntity> lista = new ArrayList<>();
             ManejoBosqueDetalleEntity obj = new ManejoBosqueDetalleEntity();
            ResultClassEntity<List<ManejoBosqueEntity>> result = manejoBosqueService.ListarManejoBosque(idPlanManejo,  "PMFIC", "PMFICSMFUMMFFNM", null, null, null);


            if (result.getData() != null) {
                lista = (List<ManejoBosqueEntity>) result.getData();

                
            createDescripcionSubTitulo(document, "Ciclo de aprovechamiento");
                for (ManejoBosqueEntity e : lista) {
                    for (ManejoBosqueDetalleEntity det : e.getListManejoBosqueDetalle()) {
                        if (det.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFNMCAPRO")) {
                            obj = det;
                        }
                    }

                }
                setearRowsColspanData(obj.getTratamientoSilvicultural(), 1, 1, table, Element.ALIGN_LEFT);

            }
            
            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 
        } catch (Exception e) {
            log.info(e);
        }

    }



    public void createActividadesAprovEquiposNoMaderables9_2_3(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);

        try {
            
            table.setWidthPercentage(95);

            List<ManejoBosqueEntity> lista = new ArrayList<>();
            ResultClassEntity<List<ManejoBosqueEntity>> result = manejoBosqueService.ListarManejoBosque(idPlanManejo,  "PMFIC", "PMFICSMFUMMFFNM", null, null, null);


            if (result.getData() != null) {
                lista = (List<ManejoBosqueEntity>) result.getData();

                
            setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Descripción del sistema a utilizar", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Maquinarias, equipos e insumos a utilizar", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Personal Requerido", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);

                for (ManejoBosqueEntity e : lista) {
                    for (ManejoBosqueDetalleEntity det : e.getListManejoBosqueDetalle()) {
                        if (det.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFNMAAEFN")) {
                            setearRowsColspanData(det.getTratamientoSilvicultural(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(det.getDescripcionTratamiento(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(det.getDescripcionCamino(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(det.getDescripcionManoObra(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(det.getDescripcionOtro(), 1, 1, table, Element.ALIGN_LEFT);
                        }
                    }

                }


            }
            
            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 
        } catch (Exception e) {
            log.info(e);
        }

    }

     public void createLaboresSilviculturales9_3(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);

        try {
            
            table.setWidthPercentage(95);

             List<ManejoBosqueEntity> lista = new ArrayList<>();
            ResultClassEntity<List<ManejoBosqueEntity>> result = manejoBosqueService.ListarManejoBosque(idPlanManejo,  "PMFIC", "PMFICSMFUMLS", null, null, null);

            if (result.getData() != null) {
                lista = (List<ManejoBosqueEntity>) result.getData();

                setearRowsColspanStatic("Actividades", 1, 2, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Práctica Silvicultural", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Descripción", 1, 1, table, Element.ALIGN_CENTER);

                List<ManejoBosqueDetalleEntity> lst = new ArrayList<>();
                for (ManejoBosqueEntity e : lista) {
                    
                    setearRowsColspanData("Obligatorias", 1, 2, table, Element.ALIGN_LEFT);
                    lst = e.getListManejoBosqueDetalle().stream().filter(p->p.getSubCodtipoManejoDet().equals("OBLI")).collect(Collectors.toList());

                    
                    for (ManejoBosqueDetalleEntity e2 : lst) {
                        if (e.getIdManejoBosque() > 0 || e.getIdManejoBosque() != null) {
                            setearRowsColspanData(e2.getTratamientoSilvicultural(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(e2.getDescripcionOtro(), 1, 1, table, Element.ALIGN_LEFT);

                        }
                    }

                    lst = e.getListManejoBosqueDetalle().stream().filter(p->p.getSubCodtipoManejoDet().equals("OPC")).collect(Collectors.toList());
                    
                    setearRowsColspanData("Opcionales", 1, 2, table, Element.ALIGN_LEFT);
                    for (ManejoBosqueDetalleEntity det : lst) {
                        if (e.getIdManejoBosque() > 0 || e.getIdManejoBosque() != null) {
                            setearRowsColspanData(det.getTratamientoSilvicultural(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(det.getDescripcionOtro(), 1, 1, table, Element.ALIGN_LEFT);
                            }
                            
                    }
                        
                }
                    
                }
            
            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 
        } catch (Exception e) {
            log.info(e);
        }

    }

    public void createEvaluacionAmbiental10_0(Document document, Integer idPlanManejo) throws Exception {
        // ------DATA-------//
        try {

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

        List<EvaluacionAmbientalAprovechamientoEntity> listaPreAprovechamiento = listaActividades.stream()
                .filter(c -> c.getTipoAprovechamiento() != null && c.getTipoAprovechamiento().equals("PREAPR"))
                .collect(Collectors.toList());

        List<EvaluacionAmbientalAprovechamientoEntity> listaAprovechamiento = listaActividades.stream()
                .filter(c -> c.getTipoAprovechamiento() != null && c.getTipoAprovechamiento().equals("APROVE"))
                .collect(Collectors.toList());

        List<EvaluacionAmbientalAprovechamientoEntity> listaPostAprovechamiento = listaActividades.stream()
                .filter(c -> c.getTipoAprovechamiento() != null && c.getTipoAprovechamiento().equals("POSTAP"))
                .collect(Collectors.toList());

        EvaluacionAmbientalDto evalDto = new EvaluacionAmbientalDto();
        evalDto.setIdPlanManejo(idPlanManejo);
        List<EvaluacionAmbientalDto> listaRespuesta = evaluacionAmbientalRepository.listarEvaluacionAmbiental(evalDto);

        List<EvaluacionAmbientalAprovechamientoEntity> listaActividadesTab2 = listaActividades.stream()
                .filter(c -> c.getTipoAprovechamiento()!=null && c.getTipoAprovechamiento().equals("POPREVENTIVO"))
                .collect(Collectors.toList());

        List<EvaluacionAmbientalAprovechamientoEntity> listaActividadesTab3 = listaActividades.stream()
                .filter(c -> c.getTipoAprovechamiento()!=null && c.getTipoAprovechamiento().equals("POVIGILANCIA"))
                .collect(Collectors.toList());

        List<EvaluacionAmbientalAprovechamientoEntity> listaActividadesTab4 = listaActividades.stream()
                .filter(c -> c.getTipoAprovechamiento()!=null && c.getTipoAprovechamiento().equals("CONTIN"))
                .collect(Collectors.toList());

        // ----------------//

        Rectangle two = new Rectangle(842.0F, 595.0F);
        document.setPageSize(two);
        document.setMargins(40, 40, 40, 40);
        document.newPage();
        document.add(new Paragraph("\r\n"));

        Integer numPre = listaPreAprovechamiento.size() == 0 ? 1 : listaPreAprovechamiento.size();
        Integer numAprov = listaAprovechamiento.size() == 0 ? 1 : listaAprovechamiento.size();
        Integer numPost = listaPostAprovechamiento.size() == 0 ? 1 : listaPostAprovechamiento.size();
        Integer dina = numPre + numAprov + numPost;

        PdfPTable table = new PdfPTable(dina + 3);
        table.setWidthPercentage(95);

        /**
         * listaFactor, listaPreAprovechamiento, listaAprovechamiento,
         * listaPostAprovechamiento, listaRespuesta,
         */
        //setearRowsColspanStatic("IDENTIFICACION DE IMPACTOS AMBIENTALES", 1, (dina + 3), table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Factores Ambientales", 3, 1, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Caracterización de Impactos", 3, 1, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Actividades", 1, dina, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Medidas de Mitigación", 3, 1, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Pre Aprovechamiento", 1, numPre, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Aprovechamiento", 1, numAprov, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Post Aprovechamiento", 1, numPost, table, Element.ALIGN_CENTER);

        if (listaPreAprovechamiento.size() == 0) {
            setearBodyStatic("", 1, table);
        } else {
            for (EvaluacionAmbientalAprovechamientoEntity e : listaPreAprovechamiento) {
                setearBodyStatic(e.getNombreAprovechamiento() == null ? "" : e.getNombreAprovechamiento(), 1, table);
            }
        }

        if (listaAprovechamiento.size() == 0) {
            setearBodyStatic("", 1, table);
        } else {
            for (EvaluacionAmbientalAprovechamientoEntity e : listaAprovechamiento) {
                setearBodyStatic(e.getNombreAprovechamiento() == null ? "" : e.getNombreAprovechamiento(), 1, table);
            }
        }

        if (listaPostAprovechamiento.size() == 0) {
            setearBodyStatic("", 1, table);
        } else {
            for (EvaluacionAmbientalAprovechamientoEntity e : listaPostAprovechamiento) {
                setearBodyStatic(e.getNombreAprovechamiento() == null ? "" : e.getNombreAprovechamiento(), 1, table);
            }
        }

        String info[] = { "ALTO", "MEDIO", "BAJO", };

        if (listaFactor != null && listaFactor.size() != 0) {
            Integer cont = 0;
            Integer i = 0;

            for (EvaluacionAmbientalActividadEntity e : listaFactor) {

                if (cont % 3 == 0)
                    setearRowsColspanData(e.getNombreActividad(), 3, 1, table, Element.ALIGN_CENTER);
                // setearRowsColspanStatic(e.getMedidasControl()==null?"":e.getMedidasControl(),1,1,table);
                setearRowsColspanStatic(info[i], 1, 1, table, Element.ALIGN_CENTER);
                i++;
                if (i == 3)
                    i = 0;

                if (listaPreAprovechamiento.size() == 0) {
                    setearBodyData("", 1, table);
                } else {
                    for (EvaluacionAmbientalAprovechamientoEntity det : listaPreAprovechamiento) {
                        setearRowsColspanData(getRespuestaImpactAmb(e, listaRespuesta, det.getIdEvalAprovechamiento()),
                                1, 1, table, Element.ALIGN_CENTER);
                    }
                }

                if (listaAprovechamiento.size() == 0) {
                    setearBodyData("", 1, table);
                } else {
                    for (EvaluacionAmbientalAprovechamientoEntity det : listaAprovechamiento) {
                        setearRowsColspanData(getRespuestaImpactAmb(e, listaRespuesta, det.getIdEvalAprovechamiento()),
                                1, 1, table, Element.ALIGN_CENTER);
                    }
                }

                if (listaPostAprovechamiento.size() == 0) {
                    setearBodyData("", 1, table);
                } else {
                    for (EvaluacionAmbientalAprovechamientoEntity det : listaPostAprovechamiento) {
                        setearRowsColspanData(getRespuestaImpactAmb(e, listaRespuesta, det.getIdEvalAprovechamiento()),
                                1, 1, table, Element.ALIGN_CENTER);
                    }
                }

                setearBodyData(e.getMedidasMonitoreo() == null ? "" : e.getMedidasMonitoreo(), 1, table);
                cont++;
            }
        }

        document.add(table);
 
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createEvaluacionAmbiental10_0 "+e.getMessage());
            e.printStackTrace();
        } 

    }

   
 

    public void createOrganizacionDesarrolloActividades11_0(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);

        try {
            
            table.setWidthPercentage(95);
            table.setWidths(new int[]{1, 2});

           // List<ActividadSilviculturalDto> lista = new ArrayList<>();
           ActividadSilviculturalDto data = new ActividadSilviculturalDto();
            ResultClassEntity<ActividadSilviculturalDto> result = actividadSilviculturalService.ListarActividadSilviculturalPFDM(idPlanManejo, "PMFIC");

            if (result.getData() != null) {
                data = (ActividadSilviculturalDto) result.getData();
                
            setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Forma de Organización", 1, 1, table, Element.ALIGN_CENTER);

            setearRowsColspanData("Aprovechamiento Forestal Maderable", 1, 2, table, Element.ALIGN_LEFT);
            List<ActividadSilviculturalDetalleDto> lst = new ArrayList<>();
                lst = data.getListaDetalle().stream().filter(p->p.getObservacionDetalle().equals("MAD")).collect(Collectors.toList());
                for (ActividadSilviculturalDetalleDto e : lst) {
                    setearRowsColspanData(e.getActividad(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getDescripcionDetalle(), 1, 1, table, Element.ALIGN_LEFT);

                }    
                    

                lst = data.getListaDetalle().stream().filter(p->p.getObservacionDetalle().equals("NMAD")).collect(Collectors.toList());

                    setearRowsColspanData("Aprovechamiento Forestal no maderable", 1, 2, table, Element.ALIGN_LEFT);
                    for (ActividadSilviculturalDetalleDto det : lst) {
                            setearRowsColspanData(det.getActividad(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(det.getDescripcionDetalle(), 1, 1, table, Element.ALIGN_LEFT);
                            
                    }
                    
                }
                
            
    

            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 

        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createOrganizacionDesarrolloActividades11_0 "+e.getMessage());
        }

    }

    public void createCronogramaActividades12_0(Document document, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(4);

        try {            
        // ------DATA-------//
        CronogramaActividadEntity request = new CronogramaActividadEntity();
        request.setIdPlanManejo(idPlanManejo);
        request.setCodigoProceso("PMFIC");
        ResultEntity<CronogramaActividadEntity> resultCronograma = cronogramaActividadesRepository
                .listarCronogramaActividad(request);
        List<CronogramaActividadEntity> listaCronogramaPlan = new ArrayList<>();
        List<CronogramaActividadEntity> listaCronogramaAprov = new ArrayList<>();

        if (resultCronograma != null && resultCronograma.getIsSuccess()) {

            List<CronogramaActividadEntity> listaCronograma = resultCronograma.getData();

            System.out.println(listaCronograma);

            listaCronogramaPlan = listaCronograma.stream()
                    .filter(c -> c.getCodigoActividad().equals("MAD"))
                    .collect(Collectors.toList());

            listaCronogramaAprov = listaCronograma.stream()
                    .filter(c -> c.getCodigoActividad().equals("NMAD"))
                    .collect(Collectors.toList());
        }

        // ----------------//
        Integer meses = 12;
        Integer añoMax = 20;

        table = new PdfPTable(37);
        float[] medidaCeldas = new float[37];
        medidaCeldas[0] =5f;
        for (int i = 1; i < 37; i++) {
            medidaCeldas[i] = 0.75f;
        }
        try {
            table.setWidths(medidaCeldas);
        } catch (DocumentException e) {
        }

        table.setWidthPercentage(100);

        setearRowsColspanStatic("Actividad", 3, 1, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("AÑO 1", 1, meses, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("AÑO 2", 1, meses, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("AÑO 3", 1, meses, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Meses", 1, meses, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Meses", 1, meses, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Meses", 1, meses, table, Element.ALIGN_CENTER);

/*         for (int i = 2; i <= añoMax; i++) {
            setearRowsColspanStatic(("" + i), 2, 1, table, Element.ALIGN_CENTER);
        } */
        for (int i = 1; i <= meses; i++) {
            setearRowsColspanStatic(("" + i), 1, 1, table, Element.ALIGN_CENTER);
        }

        for (int i = 1; i <= meses; i++) {
            setearRowsColspanStatic(("" + i), 1, 1, table, Element.ALIGN_CENTER);
        }

        for (int i = 1; i <= meses; i++) {
            setearRowsColspanStatic(("" + i), 1, 1, table, Element.ALIGN_CENTER);
        }
        setearRowsColspanStatic("Aprovechamiento Forestal Maderable", 1, 37, table, Element.ALIGN_CENTER);

        for (CronogramaActividadEntity e : listaCronogramaPlan) {
            setearBodyData2(e.getActividad() == null ? "" : e.getActividad(), 1, table);

            
            for (int i = 1; i <= 3; i++) {

                /*año 1 */
                if (i == 1) {
                    for (int j = 1; j <= meses; j++) {
                        Boolean completado = false;
                        for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                            if (f.getAnio() != null && f.getAnio() == 1 && f.getMes() == j) {
                                setearBodyData2("X", 1, table);
                                completado = true;
                            }
                        }
                        if (!completado)
                            setearBodyData2(" ", 1, table);
                    }
                }
                
                /*año 2 */
                if (i == 2) {
                    for (int j = 1; j <= meses; j++) {
                        Boolean completado = false;
                        for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                            if (f.getAnio() != null && f.getAnio() == 2 && f.getMes() == j) {
                                setearBodyData2("X", 1, table);
                                completado = true;
                            }
                        }
                        if (!completado)
                            setearBodyData2(" ", 1, table);
                    }
                }

                /*año 3 */
                if (i == 3) {
                    for (int j = 1; j <= meses; j++) {
                        Boolean completado = false;
                        for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                            if (f.getAnio() != null && f.getAnio() == 3 && f.getMes() == j) {
                                setearBodyData2("X", 1, table);
                                completado = true;
                            }
                        }
                        if (!completado)
                            setearBodyData2(" ", 1, table);
                    }
                }
            }
        }


        setearRowsColspanStatic("Aprovechamiento Forestal No Maderable", 1, 37, table, Element.ALIGN_CENTER);        

        for (CronogramaActividadEntity e : listaCronogramaAprov) {
            setearBodyData2(e.getActividad() == null ? "" : e.getActividad(), 1, table);

            
            for (int i = 1; i <= 3; i++) {

                /*año 1 */
                if (i == 1) {
                    for (int j = 1; j <= meses; j++) {
                        Boolean completado = false;
                        for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                            if (f.getAnio() != null && f.getAnio() == 1 && f.getMes() == j) {
                                setearBodyData2("X", 1, table);
                                completado = true;
                            }
                        }
                        if (!completado)
                            setearBodyData2(" ", 1, table);
                    }
                }
                
                /*año 2 */
                if (i == 2) {
                    for (int j = 1; j <= meses; j++) {
                        Boolean completado = false;
                        for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                            if (f.getAnio() != null && f.getAnio() == 2 && f.getMes() == j) {
                                setearBodyData2("X", 1, table);
                                completado = true;
                            }
                        }
                        if (!completado)
                            setearBodyData2(" ", 1, table);
                    }
                }

                /*año 3 */
                if (i == 3) {
                    for (int j = 1; j <= meses; j++) {
                        Boolean completado = false;
                        for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                            if (f.getAnio() != null && f.getAnio() == 3 && f.getMes() == j) {
                                setearBodyData2("X", 1, table);
                                completado = true;
                            }
                        }
                        if (!completado)
                            setearBodyData2(" ", 1, table);
                    }
                }
            }
        } 
        document.add(table);

        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createCronogramaActividades12_0 "+e.getMessage());
            e.printStackTrace();
        }
    }
 
    
    public void rentabilidadTab13(Document document, Integer idPlanManejo) throws Exception {

        try {
            
            Paragraph preface = new Paragraph();
            createSubSubTitulo(document, "13.1", "Flujo de Caja");

            createDescripcionSubTitulo(document, "I. Ingresos");


            PlanManejoEntity param = new PlanManejoEntity();
            param.setIdPlanManejo(idPlanManejo);
            param.setCodigoParametro("PMFIC");
            ResultClassEntity resultRenta = rentabilidadManejoForestalRepository.ListarRentabilidadManejoForestal(param);
    
            List<RentabilidadManejoForestalDto> listaFlujoCajaIngreso = new ArrayList<>();
            List<RentabilidadManejoForestalDto> listaFlujoCajaEgreso = new ArrayList<>();
            List<RentabilidadManejoForestalDto> listaNecesidadesFinanciamiento = new ArrayList<>();
    
            List<Integer> listaAnioIngreso = new ArrayList<>();
            List<Integer> listaAnioEgreso = new ArrayList<>();
    
            if (resultRenta != null && resultRenta.getSuccess()) {
    
                List<RentabilidadManejoForestalDto> listaProgramaInversiones = (ArrayList<RentabilidadManejoForestalDto>) resultRenta
                        .getData();
    
                // FLUJO CAJA INGRESO
                listaFlujoCajaIngreso = listaProgramaInversiones.stream()
                        .filter(c -> c.getIdTipoRubro().equals(1))
                        .collect(Collectors.toList());

                listaFlujoCajaEgreso = listaProgramaInversiones.stream()
                        .filter(c -> c.getIdTipoRubro().equals(2))
                        .collect(Collectors.toList());
    
            }
    
            PdfPTable table = new PdfPTable(1);
            float[] medidaCeldas = { 1.40f };

            List<Double> listaTotalGasto= new ArrayList<>();
            List<Double> listaTotalGastoEgreso= new ArrayList<>();
            if (listaFlujoCajaIngreso != null && !listaFlujoCajaIngreso.isEmpty()) {
                Integer columnas = listaAnioIngreso.size();
    
                table = new PdfPTable(37);
                table.setWidthPercentage(100);
                medidaCeldas = new float[37];
                medidaCeldas[0] = 1.10f;
                for (Integer i = 1; i <= 36; i++) {
                    medidaCeldas[i] = 0.50f;
                }
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
    
                setearRowsColspanStatic("Rubro", 3, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("AÑO 1", 1, 12, table, Element.ALIGN_CENTER);                
                setearRowsColspanStatic("AÑO 2", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("AÑO 3", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                
                for (int i = 1; i < 4; i++) {
                    setearBodyStatic("1", 1, table);
                    setearBodyStatic("2", 1, table);
                    setearBodyStatic("3", 1, table);
                    setearBodyStatic("4", 1, table);
                    setearBodyStatic("5", 1, table);
                    setearBodyStatic("6", 1, table);
                    setearBodyStatic("7", 1, table);
                    setearBodyStatic("8", 1, table);
                    setearBodyStatic("9", 1, table);
                    setearBodyStatic("10", 1, table);
                    setearBodyStatic("11", 1, table);
                    setearBodyStatic("12", 1, table);
                }

                listaTotalGasto = new ArrayList<>(Collections.nCopies(36, 0.0));
                for (RentabilidadManejoForestalDto e : listaFlujoCajaIngreso) {
                    setearBodyData2(e.getRubro(), 1, table);

                    for (int index = 1; index <= 3; index++) {  // 3 años
                        for (int j = 1; j <= 12; j++) {  // 12 meses por año
                            Double data = buscarRentabilidad(index, j, e.getListRentabilidadManejoForestalDetalle());
                            int totalIndex = (index - 1) * 12 + (j - 1); // Cálculo del índice en listaTotalGasto
                            listaTotalGasto.set(totalIndex, listaTotalGasto.get(totalIndex) + data);
                            setearBodyData2(convertDoubleToTwoDecimals(data), 1, table);
                        }
                    }
                }

                if (!listaTotalGasto.isEmpty()) {
                    setearBodyData2("TOTAL", 1, table);
                    for (Double data : listaTotalGasto) {
                        setearBodyData2(convertDoubleToTwoDecimals(data), 1, table);
                    }
                }

                document.add(table);
    
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
            }


            createDescripcionSubTitulo(document, "II. Egresos");
            if (listaFlujoCajaEgreso != null && !listaFlujoCajaEgreso.isEmpty()) {
                Integer columnas = listaAnioIngreso.size();
    
                table = new PdfPTable(37);
                table.setWidthPercentage(100);
                medidaCeldas = new float[37];
                medidaCeldas[0] = 1.10f;
                for (Integer i = 1; i <= 36; i++) {
                    medidaCeldas[i] = 0.50f;
                }
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
    
                setearRowsColspanStatic("Rubro", 3, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("AÑO 1", 1, 12, table, Element.ALIGN_CENTER);                
                setearRowsColspanStatic("AÑO 2", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("AÑO 3", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                
                for (int i = 1; i < 4; i++) {
                    setearBodyStatic("1", 1, table);
                    setearBodyStatic("2", 1, table);
                    setearBodyStatic("3", 1, table);
                    setearBodyStatic("4", 1, table);
                    setearBodyStatic("5", 1, table);
                    setearBodyStatic("6", 1, table);
                    setearBodyStatic("7", 1, table);
                    setearBodyStatic("8", 1, table);
                    setearBodyStatic("9", 1, table);
                    setearBodyStatic("10", 1, table);
                    setearBodyStatic("11", 1, table);
                    setearBodyStatic("12", 1, table);
                }

                listaTotalGastoEgreso = new ArrayList<>(Collections.nCopies(36, 0.0));

                for (RentabilidadManejoForestalDto e : listaFlujoCajaEgreso) {
                    setearBodyData2(e.getRubro(), 1, table);

                    for (int index = 1; index <= 3; index++) {  // 3 años
                        for (int j = 1; j <= 12; j++) {  // 12 meses por año
                            Double data = buscarRentabilidad(index, j, e.getListRentabilidadManejoForestalDetalle());
                            int totalIndex = (index - 1) * 12 + (j - 1); // Cálculo del índice en listaTotalGastoEgreso
                            listaTotalGastoEgreso.set(totalIndex, listaTotalGastoEgreso.get(totalIndex) + data);
                            setearBodyData2(convertDoubleToTwoDecimals(data), 1, table);
                        }
                    }
                }

                if (!listaTotalGastoEgreso.isEmpty()) {
                    setearBodyData2("TOTAL", 1, table);
                    for (Double data : listaTotalGastoEgreso) {
                        setearBodyData2(convertDoubleToTwoDecimals(data), 1, table);
                    }
                }

                document.add(table);
    
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
            }



            createDescripcionSubTitulo(document, "Utilidad Total");


            if (listaTotalGasto!=null && !listaTotalGasto.isEmpty()) {

                table = new PdfPTable(37);
                table.setWidthPercentage(100);
                medidaCeldas = new float[37];
                medidaCeldas[0] = 1.10f;
                for (Integer i = 1; i <= 36; i++) {
                    medidaCeldas[i] = 0.50f;
                }
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }

                setearRowsColspanStatic("", 3, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("AÑO 1", 1, 12, table, Element.ALIGN_CENTER);                
                setearRowsColspanStatic("AÑO 2", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("AÑO 3", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                
                for (int i = 1; i < 4; i++) {
                    setearBodyStatic("1", 1, table);
                    setearBodyStatic("2", 1, table);
                    setearBodyStatic("3", 1, table);
                    setearBodyStatic("4", 1, table);
                    setearBodyStatic("5", 1, table);
                    setearBodyStatic("6", 1, table);
                    setearBodyStatic("7", 1, table);
                    setearBodyStatic("8", 1, table);
                    setearBodyStatic("9", 1, table);
                    setearBodyStatic("10", 1, table);
                    setearBodyStatic("11", 1, table);
                    setearBodyStatic("12", 1, table);
                }

                setearBodyData2("Utilidad Total: (Ingresos - egresos)", 1, table);
                Double ingreso = 0.00;
                Double egreso = 0.00;
                for (int i = 0; i < listaTotalGasto.size(); i++) {
                    
                    ingreso = listaTotalGasto.get(i)!=null ? listaTotalGasto.get(i) : 0.00;
                    egreso = listaTotalGastoEgreso.get(i)!=null ? listaTotalGastoEgreso.get(i) : 0.00;

                    setearBodyData2(convertDoubleToTwoDecimals(ingreso - egreso), 1, table);

                    
                }

                document.add(table);
    
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
                
            }



            createDescripcionSubTitulo(document, "Rentabilidad Total");


            if (listaTotalGasto!=null && !listaTotalGasto.isEmpty()) {

                table = new PdfPTable(37);
                table.setWidthPercentage(100);
                medidaCeldas = new float[37];
                medidaCeldas[0] = 1.10f;
                for (Integer i = 1; i <= 36; i++) {
                    medidaCeldas[i] = 0.50f;
                }
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }

                setearRowsColspanStatic("", 3, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("AÑO 1", 1, 12, table, Element.ALIGN_CENTER);                
                setearRowsColspanStatic("AÑO 2", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("AÑO 3", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("MESES", 1, 12, table, Element.ALIGN_CENTER);
                
                for (int i = 1; i < 4; i++) {
                    setearBodyStatic("1", 1, table);
                    setearBodyStatic("2", 1, table);
                    setearBodyStatic("3", 1, table);
                    setearBodyStatic("4", 1, table);
                    setearBodyStatic("5", 1, table);
                    setearBodyStatic("6", 1, table);
                    setearBodyStatic("7", 1, table);
                    setearBodyStatic("8", 1, table);
                    setearBodyStatic("9", 1, table);
                    setearBodyStatic("10", 1, table);
                    setearBodyStatic("11", 1, table);
                    setearBodyStatic("12", 1, table);
                }

                setearBodyData2("Rentabilidad %: (Utilidad Total / Egresos) x 100", 1, table);
                for (int i = 0; i < listaTotalGasto.size(); i++) {
                    Double ingreso = listaTotalGasto.get(i) != null ? listaTotalGasto.get(i) : 0.00;
                    Double egreso = listaTotalGastoEgreso.get(i) != null ? listaTotalGastoEgreso.get(i) : 0.00;

                    Double saldo = 100.00;
                    if (egreso != 0) {
                        saldo = ((ingreso / egreso) - 1) * 100;
                    }
                    saldo = Math.round(saldo * 100.0) / 100.0; // Redondear a dos decimales

                    setearBodyData2(saldo + "%", 1, table);
                }


                document.add(table);
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
                
            }
    


        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - rentabilidadTab13 "+e.getMessage());
        }


    }

    private Double buscarRentabilidad(Integer anio, Integer mes, List<RentabilidadManejoForestalDetalleEntity> listaRentabilidadDetalle){
        Double data = 0.00;

        try {
            
        } catch (Exception e) {           
        }
        for (RentabilidadManejoForestalDetalleEntity e : listaRentabilidadDetalle) {
            if (e.getAnio()!=null && e.getMes()!=null && e.getAnio().equals(anio) && e.getMes().equals(mes)) {
                data = e.getMonto();
            }
        }

        return data;
    }
    


    public void createAspectosComplementarios14_0(Document document,Integer idPlanManejo, String token) throws Exception {
        PdfPTable table = new PdfPTable(1);

        try {
            
            table.setWidthPercentage(95);
            //List<InformacionGeneralDEMAEntity> lista = new ArrayList<>();
            //InformacionGeneralDEMAEntity informacionGeneralDEMAEntity = new InformacionGeneralDEMAEntity();
            //informacionGeneralDEMAEntity.setIdPlanManejo(idPlanManejo);
            //informacionGeneralDEMAEntity.setCodigoProceso("PMFIC");
            //informacionGeneralDEMAEntity.setIdInformacionGeneralDema(null);
            //ResultEntity result = informacionGeneralDemaService.listarInformacionGeneralDema(informacionGeneralDEMAEntity, token);

            //if (result.getData() != null) {
            //    lista = (List<InformacionGeneralDEMAEntity>)result.getData();
                
            createDescripcionSubTitulo(document, "Señalar otros Aspectos complementarios considerados de interés");
                //for (InformacionGeneralDEMAEntity e : lista) {
                //    informacionGeneralDEMAEntity = e;
                //}

            InformacionGeneralDto info = new InformacionGeneralDto();
            InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
            oip.setIdPlanManejo(idPlanManejo);
            var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
            if(listInfo!=null && !listInfo.isEmpty()){
                info = listInfo.get(0);
            }


             setearRowsColspanData(info.getDetalle(), 1, 1, table, Element.ALIGN_LEFT);
            //}



            document.add(table); 
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);    
            document.add(preface); 

        } catch (Exception e) {
            log.info(e);
        }

    }



    public  PdfPTable createSistManejo1(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size=20;
        int sizeD = 250;

        //9 - Sistema de manejo forestal
        //9.0 - Uso Potencial 25  PMFICSMFUMCZUMF
        /* List<ManejoBosqueEntity> lstMB_zumf= manejoBosqueRepository.ListarManejoBosque(idPlanManejo,"PMFIC","PMFICSMFUMCZUMF",null); */

        List<InfBasicaAereaDetalleDto> lstMB_zumf = informacionBasicaRepository.listarInfBasicaAerea("PMFIC", idPlanManejo, "PMFICINFBAZIUMF");



        cell = new PdfPCell(new Paragraph("Uso potencial y actividades a realizar según la categoría de zonificación de la UMF",cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(3);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Categoría de \nzonificación de la UMF",cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Uso \nPotencial",cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Actividades \na realizar",cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        int contador=0;
        double totalArea=0.00;
  
 /*        if(lstMB_zumf!=null) {
            for (ManejoBosqueEntity detalle : lstMB_zumf) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_zumf.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_zumf.get(0);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    for (ManejoBosqueDetalleEntity detalle2 : lstListaDetalle) {
                        totalArea+=detalle2.getNuTotalVcp() != null ? detalle2.getNuTotalVcp().doubleValue()  : 0.00;
                        cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null ? detalle2.getTratamientoSilvicultural().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(detalle2.getNuTotalVcp() != null ? String.valueOf(redondearDecimales(detalle2.getNuTotalVcp().doubleValue(), 2)) : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(detalle2.getActividad() != null ? detalle2.getActividad().toString() : "", contenido));
                        cell.setFixedHeight((detalle2.getActividad() != null && !detalle2.getActividad().equals("")) ? sizeD : size);
                        table.addCell(cell);

                    }
                    cell = new PdfPCell(new Paragraph("Total", cabecera));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(String.valueOf(totalArea), contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph("", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                }
            }
        }
 */

            if(lstMB_zumf!=null) {
                for (InfBasicaAereaDetalleDto detalle : lstMB_zumf) {
                    if(!detalle.getCodSubInfBasicaDet().equals("PMFICINFBAZIUMFTOT")) {
                        totalArea += detalle.getAreaHa() != null ? detalle.getAreaHa().doubleValue() : 0.00;                       

                        cell = new PdfPCell(new Paragraph(detalle.getActividad() != null ? detalle.getActividad().toString() : "", contenido));
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(detalle.getAreaHa() != null ? String.valueOf(redondearDecimales(detalle.getAreaHa().doubleValue(), 3)) : "", contenido));
                        table.addCell(cell); 
                        cell = new PdfPCell(new Paragraph(detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "", contenido));
                        table.addCell(cell);
                    }

                }
                cell = new PdfPCell(new Paragraph(  "Total", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(  redondearDecimales(totalArea,3) , contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }


 
        return table;
    }


    public  PdfPTable createSistManejo2(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size=50;
        int sizeD = 150;

        //9.1 - MF con fines maderables PMFICSMFUMMFFM
        //9.1.1 sistema maderable 26  PMFICSMFUMMFFMSMFCFM
        List<ManejoBosqueEntity> lstMB_FM= manejoBosqueRepository.ListarManejoBosque(idPlanManejo,"PMFIC","PMFICSMFUMMFFM","PMFICSMFUMMFFMSMFCFM", null, null);

        int contador=0;
        if(lstMB_FM!=null) {
            for (ManejoBosqueEntity detalle : lstMB_FM) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_FM.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_FM.get(0);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream().filter(p->p.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFMSMFCFM")).collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null ? detalle2.getTratamientoSilvicultural().toString() : "", contenido));
                            cell.setFixedHeight(detalle2.getTratamientoSilvicultural() != null ? sizeD : size);
                            table.addCell(cell);

                        }
                    }
                }
            }
        }

        return table;
    }


    public  PdfPTable createSistManejo3(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size=50;
        int sizeD = 150;

        //9.1.2 ciclo corte 27  PMFICSMFUMMFFMCC
        List<ManejoBosqueEntity> lstMB_CC= manejoBosqueRepository.ListarManejoBosque(idPlanManejo,"PMFIC","PMFICSMFUMMFFM","PMFICSMFUMMFFMCC", null, null);

        int contador=0;
        if(lstMB_CC!=null) {
            for (ManejoBosqueEntity detalle : lstMB_CC) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_CC.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_CC.get(0);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream().filter(p->p.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFMCC")).collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null ? detalle2.getTratamientoSilvicultural().toString() : "", contenido));
                            cell.setFixedHeight(detalle2.getTratamientoSilvicultural() != null ? sizeD : size);
                            table.addCell(cell);
                        }
                    }
                }
            }
        }

        return table;
    }

    public  PdfPTable createSistManejo4(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size=20;
        int sizeD = 300;

        //9.1.3 actividades 28  PMFICSMFUMMFFMAAEUFM
        List<ManejoBosqueEntity> lstMB_AA= manejoBosqueRepository.ListarManejoBosque(idPlanManejo,"PMFIC","PMFICSMFUMMFFM","PMFICSMFUMMFFMAAEUFM", null, null);

        cell = new PdfPCell(new Paragraph("Actividades de aprovechamiento con fines maderables", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Actividades", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción del sistema a utilizar", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Maquinarias, equipos e insumos a utilizar", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Personal requerido", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);


        size = 60;
        int contador=0;
        if(lstMB_AA!=null) {
            for (ManejoBosqueEntity detalle : lstMB_AA) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_AA.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_AA.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream().filter(p->p.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFMAAEUFM")).collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null ? detalle2.getTratamientoSilvicultural().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionTratamiento() != null ? detalle2.getDescripcionTratamiento().toString() : "", contenido));
                            cell.setFixedHeight((detalle2.getDescripcionTratamiento() != null && !detalle2.getDescripcionTratamiento().equals("")) ? sizeD : size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionCamino() != null ? detalle2.getDescripcionCamino().toString() : "", contenido));
                            cell.setFixedHeight((detalle2.getDescripcionCamino() != null && !detalle2.getDescripcionCamino().equals("")) ? sizeD : size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionManoObra() != null ? detalle2.getDescripcionManoObra().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionOtro() != null ? detalle2.getDescripcionOtro().toString() : "", contenido));
                            cell.setFixedHeight((detalle2.getDescripcionOtro() != null && !detalle2.getDescripcionOtro().equals("")) ? sizeD : size);
                            table.addCell(cell);

                        }
                    }
                }
            }
        }

        return table;
    }

    public  PdfPTable createSistManejo5(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size=50;
        int sizeD = 150;

        //9.2 - MF con fines no maderables  PMFICSMFUMMFFNM
        //9.2.1 sistema no maderable 29  PMFICSMFUMMFFNMSMFNM
        List<ManejoBosqueEntity> lstMB_FNM= manejoBosqueRepository.ListarManejoBosque(idPlanManejo,"PMFIC","PMFICSMFUMMFFNM","PMFICSMFUMMFFNMSMFNM", null, null);
        int contador=0;
        if(lstMB_FNM!=null) {
            for (ManejoBosqueEntity detalle : lstMB_FNM) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_FNM.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_FNM.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream().filter(p->p.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFNMSMFNM")).collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null ? detalle2.getTratamientoSilvicultural().toString() : "", contenido));
                            cell.setFixedHeight((detalle2.getTratamientoSilvicultural() != null && !detalle2.getTratamientoSilvicultural().equals("")) ? sizeD : size);
                            table.addCell(cell);
                        }
                    }
                }
            }
        }

        return table;
    }

    public  PdfPTable createSistManejo6(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size=50;
        int sizeD = 150;

        //9.2.2 ciclo aprov 30  PMFICSMFUMMFFNMCAPRO
        List<ManejoBosqueEntity> lstMB_CA= manejoBosqueRepository.ListarManejoBosque(idPlanManejo,"PMFIC","PMFICSMFUMMFFNM","PMFICSMFUMMFFNMCAPRO", null, null);

        int contador=0;
        if(lstMB_CA!=null) {
            for (ManejoBosqueEntity detalle : lstMB_CA) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_CA.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_CA.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream().filter(p->p.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFNMCAPRO")).collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null ? detalle2.getTratamientoSilvicultural().toString() : "", contenido));
                            cell.setFixedHeight((detalle2.getTratamientoSilvicultural() != null && !detalle2.getTratamientoSilvicultural().equals("")) ? sizeD : size);
                            table.addCell(cell);
                        }
                    }
                }
            }
        }

        return table;
    }

    public  PdfPTable createSistManejo7(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size=20;
        int sizeD = 250;

        //9.2.3 actividades 31  PMFICSMFUMMFFNMAAEFN
        List<ManejoBosqueEntity> lstMB_AANM= manejoBosqueRepository.ListarManejoBosque(idPlanManejo,"PMFIC","PMFICSMFUMMFFNM","PMFICSMFUMMFFNMAAEFN", null, null);

        cell = new PdfPCell(new Paragraph("Actividades de aprovechamiento con fines maderables", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Actividades", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción del sistema a utilizar", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Maquinarias, equipos e insumos a utilizar", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Personal requerido", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);


        size = 60;
        int contador=0;
        if(lstMB_AANM!=null) {
            for (ManejoBosqueEntity detalle : lstMB_AANM) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_AANM.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_AANM.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream().filter(p->p.getSubCodtipoManejoDet().equals("PMFICSMFUMMFFNMAAEFN")).collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null ? detalle2.getTratamientoSilvicultural().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionTratamiento() != null ? detalle2.getDescripcionTratamiento().toString() : "", contenido));
                            cell.setFixedHeight((detalle2.getDescripcionTratamiento() != null && !detalle2.getDescripcionTratamiento().equals("")) ? sizeD : size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionCamino() != null ? detalle2.getDescripcionCamino().toString() : "", contenido));
                            cell.setFixedHeight((detalle2.getDescripcionCamino() != null && !detalle2.getDescripcionCamino().equals("")) ? sizeD : size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionManoObra() != null ? detalle2.getDescripcionManoObra().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionOtro() != null ? detalle2.getDescripcionOtro().toString() : "", contenido));
                            cell.setFixedHeight((detalle2.getDescripcionOtro() != null && !detalle2.getDescripcionOtro().equals("")) ? sizeD : size);
                            table.addCell(cell);
                        }

                    }
                }
            }
        }

        return table;
    }


    public  PdfPTable createSistManejo8(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size=20;
        int sizeD = 110;
        //9.3 - Labores silviculturales  PMFICSMFUMLS
        //9.3.1 act obligatorias 32  OBLI
        List<ManejoBosqueEntity> lstMB_LSOB= manejoBosqueRepository.ListarManejoBosque(idPlanManejo,"PMFIC","PMFICSMFUMLS",null, null, null);

        cell = new PdfPCell(new Paragraph("Actividades", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Práctica silvicultural", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);



        int contador=0;
        if(lstMB_LSOB!=null) {
            for (ManejoBosqueEntity detalle : lstMB_LSOB) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_LSOB.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_LSOB.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream()
                            .filter(p->p.getActividad().equals("OBLI")).collect(Collectors.toList());
                    if(lstPlanAccion!=null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null ? detalle2.getTratamientoSilvicultural().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionOtro() != null ? detalle2.getDescripcionOtro().toString() : "", contenido));
                            cell.setFixedHeight((detalle2.getDescripcionOtro() != null && !detalle2.getDescripcionOtro().equals("")) ? sizeD : size);
                            table.addCell(cell);


                        }
                    }
                }
            }
        }

        return table;
    }


    public  PdfPTable createSistManejo9(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size=20;
        int sizeD = 110;
        //9.3.2 act opcionales 33  OPC
        List<ManejoBosqueEntity> lstMB_LSOP= manejoBosqueRepository.ListarManejoBosque(idPlanManejo,"PMFIC","PMFICSMFUMLS",null, null, null);

        cell = new PdfPCell(new Paragraph("Actividades", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Práctica silvicultural", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);



        int contador=0;
        if(lstMB_LSOP!=null) {
            for (ManejoBosqueEntity detalle : lstMB_LSOP) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_LSOP.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_LSOP.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream()
                            .filter(p->p.getActividad().equals("OPC")).collect(Collectors.toList());
                    if(lstPlanAccion!=null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null ? detalle2.getTratamientoSilvicultural().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionOtro() != null ? detalle2.getDescripcionOtro().toString() : "", contenido));
                            cell.setFixedHeight((detalle2.getDescripcionOtro() != null && !detalle2.getDescripcionOtro().equals("")) ? sizeD : size);
                            table.addCell(cell);
                        }
                    }
                }
            }
        }

        return table;
    }


    public  PdfPTable createPlanAccionEvaluacionImpactoAmbiental(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size=20;

        cell = new PdfPCell(new Paragraph("Acción preventivo corrector",cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(3);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Actividades",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción del Impacto",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Medidas de control ambiental",cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        //10.1.1 acciones preventivo-corrector 35
        EvaluacionAmbientalAprovechamientoEntity eaae = new EvaluacionAmbientalAprovechamientoEntity();
        eaae.setIdPlanManejo(idPlanManejo);
        eaae.setTipoAprovechamiento("");
        List<EvaluacionAmbientalAprovechamientoEntity> lstEvaluacion = evaluacionAmbientalRepository.listarEvaluacionAprovechamientoFiltro(eaae);
        size=60;
        if(lstEvaluacion!=null){
            List<EvaluacionAmbientalAprovechamientoEntity> lstPlanAccion = lstEvaluacion.stream()
                    .filter(p->!p.getTipoAprovechamiento().equals("CONTIN")).collect(Collectors.toList());
            if(lstPlanAccion.size()>0) {
                for (EvaluacionAmbientalAprovechamientoEntity detalle : lstPlanAccion) {
                    cell = new PdfPCell(new Paragraph(detalle.getNombreAprovechamiento() != null ? detalle.getNombreAprovechamiento().toString() : "", contenido));
                    /* cell.setFixedHeight(size); */
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getImpacto() != null ? detalle.getImpacto().toString() : "", contenido));
                    /* cell.setFixedHeight(size); */
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getMedidasControl() != null ? detalle.getMedidasControl().toString() : "", contenido));
                    /* cell.setFixedHeight(size); */
                    table.addCell(cell);
                }
            }
        }
        return table;
    }


    public  PdfPTable createPlanVigilanciaEvaluacionImpactoAmbiental(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 50;

        cell = new PdfPCell(new Paragraph("Descripción de \nlos Impactos", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Medidas de control\n ambiental", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Medidas de\n monitoreo", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Frecuencia", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Responsable",cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);

        // Plan de Accion Preventivo-Corrector 18 POAPRO
        EvaluacionAmbientalAprovechamientoEntity eaae = new EvaluacionAmbientalAprovechamientoEntity();
        eaae.setIdPlanManejo(idPlanManejo);
        eaae.setTipoAprovechamiento("");
        List<EvaluacionAmbientalAprovechamientoEntity> lstEvaluacion = evaluacionAmbientalRepository.listarEvaluacionAprovechamientoFiltro(eaae);
        String cadena="";
        size=60;
        if(lstEvaluacion!=null){
            /*List<EvaluacionAmbientalAprovechamientoEntity> lstPlanAccion = lstEvaluacion.stream()
                    .filter(p->!p.getTipoAprovechamiento().equals("CONTIN") && (!p.getImpacto().trim().equals("") || p.getImpacto()!=null)).collect(Collectors.toList());*/

            List<EvaluacionAmbientalAprovechamientoEntity> lstPlanAccion = lstEvaluacion.stream()
                    .filter(p->!p.getTipoAprovechamiento().equals("CONTIN") && (!p.getImpacto().trim().equals(""))).collect(Collectors.toList());

            if(lstPlanAccion!=null) {
                //10.1.2 plan igilancia seguimiento 36
               /* List<EvaluacionAmbientalAprovechamientoEntity> lstPlanVigilancia = lstPlanAccion.stream()
                        .filter(p-> !p.getImpacto().trim().equals("")).collect(Collectors.toList());
                if(lstPlanVigilancia!=null) {*/
                    for (EvaluacionAmbientalAprovechamientoEntity detalle : lstPlanAccion) {
                        cadena=detalle.getImpacto() != null ? detalle.getImpacto().toString() : "";
                        if(!cadena.equals("")) {
                            cell = new PdfPCell(new Paragraph(detalle.getImpacto() != null ? detalle.getImpacto().toString() : "", contenido));
                           /*  cell.setFixedHeight(size); */
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle.getMedidasControl() != null ? detalle.getMedidasControl().toString() : "", contenido));
                           /*  cell.setFixedHeight(size); */
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle.getMedidasMonitoreo() != null ? detalle.getMedidasMonitoreo().toString() : "", contenido));
                            /* cell.setFixedHeight(size); */
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle.getFrecuencia() != null ? detalle.getFrecuencia().toString() : "", contenido));
                            /* cell.setFixedHeight(size); */
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle.getResponsable() != null ? detalle.getResponsable().toString() : "", contenido));
                            /* cell.setFixedHeight(size); */
                            table.addCell(cell);
                        }
                    }
               // }
            }
        }
        return table;
    }


    public  PdfPTable createPlanContingenciaEvaluacionImpactoAmbiental(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        cell = new PdfPCell(new Paragraph("Plan de Contingencia ambiental", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(3);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("CONTINGENCIA", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("ACCIONES A REALIZAR", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("RESPONSABLE", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        size=60;
        //10.2 Plan de Accion Preventivo-Corrector 18 POAPRO
        EvaluacionAmbientalAprovechamientoEntity eaae = new EvaluacionAmbientalAprovechamientoEntity();
        eaae.setIdPlanManejo(idPlanManejo);
        eaae.setTipoAprovechamiento("");
        List<EvaluacionAmbientalAprovechamientoEntity> lstEvaluacion = evaluacionAmbientalRepository.listarEvaluacionAprovechamientoFiltro(eaae);
        if(lstEvaluacion!=null){
            List<EvaluacionAmbientalAprovechamientoEntity> lstPlanContingencia = lstEvaluacion.stream()
                    .filter(p->p.getTipoAprovechamiento().equals("CONTIN")).collect(Collectors.toList());

            if(lstPlanContingencia!=null) {
                for (EvaluacionAmbientalAprovechamientoEntity detalle : lstPlanContingencia) {
                    cell = new PdfPCell(new Paragraph(detalle.getContingencia() != null ? detalle.getContingencia().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getAcciones() != null ? detalle.getAcciones().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getResponsableSecundario() != null ? detalle.getResponsableSecundario().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                }
            }
        }
        return table;
    }


    public  PdfPTable createActividadSilviculturalOrganizPMFIC1(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;
        int sizeD = 100;

        //11 - Organizacion para el desarrollo
        ResultClassEntity<ActividadSilviculturalDto>lstOrganizacion= actividadSilviculturalRepository.ListarActividadSilviculturalFiltroTipo(idPlanManejo,"PMFIC");


        cell = new PdfPCell(new Paragraph("Actividad realizada", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Forma de organización", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        size = 50;
        if(lstOrganizacion.getData()!=null ) {
            //11.1 aprovechamiento maderable 38
            List<ActividadSilviculturalDetalleEntity> lstOrgAM = lstOrganizacion.getData().getDetalle().stream().filter(a->a.getObservacionDetalle().equals("MAD")).collect(Collectors.toList());

            for (ActividadSilviculturalDetalleEntity detalle : lstOrgAM) {

                cell = new PdfPCell(new Paragraph(detalle.getActividad() != null ? detalle.getActividad().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getDescripcionDetalle() != null ? detalle.getDescripcionDetalle().toString() : "", contenido));
                cell.setFixedHeight((detalle.getDescripcionDetalle() != null && !detalle.getDescripcionDetalle().equals("")) ? sizeD : size);
                table.addCell(cell);
            }
        }

        return table;
    }


    public  PdfPTable createActividadSilviculturalOrganizPMFIC2(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;
        int sizeD = 100;

        //11 - Organizacion para el desarrollo
        ResultClassEntity<ActividadSilviculturalDto>lstOrganizacion= actividadSilviculturalRepository.ListarActividadSilviculturalFiltroTipo(idPlanManejo,"PMFIC");


        cell = new PdfPCell(new Paragraph("Actividad realizada", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Forma de organización", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        size = 50;
        if(lstOrganizacion.getData()!=null ) {
            //11.2 aprovechamiento no maderable 39
            List<ActividadSilviculturalDetalleEntity> lstOrgANM = lstOrganizacion.getData().getDetalle().stream().filter(a->a.getObservacionDetalle().equals("NMAD")).collect(Collectors.toList());

            for (ActividadSilviculturalDetalleEntity detalle : lstOrgANM) {

                cell = new PdfPCell(new Paragraph(detalle.getActividad() != null ? detalle.getActividad().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getDescripcionDetalle() != null ? detalle.getDescripcionDetalle().toString() : "", contenido));
                cell.setFixedHeight((detalle.getDescripcionDetalle() != null && !detalle.getDescripcionDetalle().equals("")) ? sizeD : size);
                table.addCell(cell);
            }
        }

        return table;
    }


    public  PdfPTable createCronogramaActividadesPMFICAnios(PdfWriter writer,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(37);
        table.setWidthPercentage(100);
        PdfPCell cell;
        float[] values = new float[37];
        for(int i=0;i<values.length;i++){
            if(i==0){
                values[i] = 80;
            }else{
                values[i] = 15;
            }
        }

        table.setWidths(values);
        int size = 30;

        Paragraph titlePara1 = new Paragraph("PLAN INTERMEDIO EN BOSQUES DE COMUNIDADES NATIVAS Y/O CAMPESINAS CON FINES DE COMERCIALIZACION A ALTA ESCALA",cabecera);
        titlePara1.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara1);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setColspan(37);
        cell.setFixedHeight(30);
        table.addCell(cell);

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
        cell.setColspan(36);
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
        cell.setColspan(12);
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara6 = new Paragraph("3",cabecera);
        titlePara6.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara6);
        cell.setColspan(12);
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
        request.setCodigoProceso("PMFIC");
        request.setIdPlanManejo(idPlanManejo);
        request.setIdCronogramaActividad(null);
        List<CronogramaActividadEntity> lstcrono1 = cronograma.listarCronogramaActividad(request).getData();


        String marca="";
        if(lstcrono1!=null) {
            //List<CronogramaActividadDetalleEntity> lstcrono = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1).collect(Collectors.toList());
            //List<CronogramaActividadEntity> lstcrono = lstcrono1.stream().filter(a->a.getCodigoActividad().equals("NMAD")|| a.getCodigoActividad().equals("MAD")).collect(Collectors.toList());
            List<CronogramaActividadEntity> lstcrono = lstcrono1.stream().filter(a->a.getCodigoActividad().equals("MAD")).collect(Collectors.toList());
            List<CronogramaActividadEntity> lstcronoNMAD = lstcrono1.stream().filter(a->a.getCodigoActividad().equals("NMAD")).collect(Collectors.toList());
            lstcrono.addAll(lstcronoNMAD);

            if(lstcrono.size()>0) {
                for (CronogramaActividadEntity detalle : lstcrono) {
                    cell = new PdfPCell(new Paragraph(detalle.getActividad() != null ? detalle.getActividad().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    List<CronogramaActividadDetalleEntity> lstDetalle = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1).collect(Collectors.toList());
                    if (lstDetalle != null) {
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses2 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 2).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses2.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeseS3 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 3).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeseS3.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses4 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 4).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses4.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses5 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 5).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses5.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses6 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 6).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses6.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses7 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 7).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses7.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses8 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 8).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses8.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses9 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 9).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses9.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses10 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 10).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses10.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses11 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 11).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses11.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses12 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 1 && a.getMes() == 12).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses12.size() > 0 ? "X" : "", contenido));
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
                    List<CronogramaActividadDetalleEntity> lstDetalle2 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2).collect(Collectors.toList());
                    if (lstDetalle2 != null) {
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses2 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 2).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses2.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeseS3 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 3).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeseS3.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses4 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 4).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses4.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses5 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 5).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses5.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses6 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 6).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses6.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses7 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 7).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses7.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses8 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 8).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses8.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses9 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 9).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses9.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses10 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 10).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses10.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses11 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 11).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses11.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses12 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 2 && a.getMes() == 12).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses12.size() > 0 ? "X" : "", contenido));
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
                    List<CronogramaActividadDetalleEntity> lstDetalle3 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3).collect(Collectors.toList());
                    if (lstDetalle3 != null) {
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 1).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses2 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 2).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses2.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeseS3 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 3).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeseS3.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses4 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 4).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses4.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses5 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 5).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses5.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses6 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 6).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses6.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses7 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 7).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses7.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses8 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 8).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses8.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses9 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 9).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses9.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses10 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 10).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses10.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses11 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 11).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses11.size() > 0 ? "X" : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalleMeses12 = detalle.getDetalle().stream().filter(a -> a.getAnio() == 3 && a.getMes() == 12).collect(Collectors.toList());
                        cell = new PdfPCell(new Paragraph(lstDetalleMeses12.size() > 0 ? "X" : "", contenido));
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
                }
            }
        }

        return table;
    }

    public  PdfPTable createRentabilidadIngresos(PdfWriter writer,Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(37);// Genera una tabla de dos columnas
        PdfPCell cell;
        float[] values = new float[37];
        for(int i=0;i<values.length;i++){
            if(i==0){
                values[i] =100;
            }
            else{
                values[i] =40;
            }
        }
        table.setWidths(values);
        table.setWidthPercentage(100);
        int size = 30;
        Font cabecera= new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo= new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido= new Font(Font.HELVETICA, 7f, Font.COURIER);


        Paragraph titlePara2 = new Paragraph("RUBRO",cabecera);
        titlePara2.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara2);
        cell.isUseAscender() ;
        cell.setRowspan(2);
        cell.setFixedHeight(size);
        table.addCell(cell);

        Paragraph titlePara4 = new Paragraph("Año 1",cabecera);
        titlePara4.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara4);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara5 = new Paragraph("Año 2",cabecera);
        titlePara5.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara5);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setColspan(12);
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara6 = new Paragraph("Año 3",cabecera);
        titlePara6.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara6);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setColspan(12);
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

        int i=0;
        PlanManejoEntity pme = new PlanManejoEntity();
        pme.setIdPlanManejo(idPlanManejo);
        pme.setCodigoParametro("PMFIC");
        List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository.ListarRentabilidadManejoForestal(pme).getData();
        if(lstRMF!=null){

            List<RentabilidadManejoForestalDto> lstIngresos= lstRMF.stream().filter(p-> p.getIdTipoRubro()==1).collect(Collectors.toList());


            for(RentabilidadManejoForestalDto renta : lstIngresos) {
                cell = new PdfPCell(new Paragraph(renta.getRubro() != null ? renta.getRubro() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);

                List<RentabilidadManejoForestalDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstIngresos.size() > 0) {
                    RentabilidadManejoForestalDto PGMFEVALI = lstIngresos.get(i);
                    lstListaDetalle = PGMFEVALI.getListRentabilidadManejoForestalDetalle();
                }

                List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle = lstListaDetalle.stream().filter(p -> p.getAnio() == 1).collect(Collectors.toList());

                if (lstIngresosDetalle != null) {
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 1).collect(Collectors.toList());
                    if(lstIngresosMes1.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 2).collect(Collectors.toList());
                    if(lstIngresosMes2.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 3).collect(Collectors.toList());
                    if(lstIngresosMes3.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 4).collect(Collectors.toList());
                    if(lstIngresosMes4.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 5).collect(Collectors.toList());
                    if(lstIngresosMes5.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 6).collect(Collectors.toList());
                    if(lstIngresosMes6.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 7).collect(Collectors.toList());
                    if(lstIngresosMes7.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 8).collect(Collectors.toList());
                    if(lstIngresosMes8.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 9).collect(Collectors.toList());
                    if(lstIngresosMes9.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 10).collect(Collectors.toList());
                    if(lstIngresosMes10.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 11).collect(Collectors.toList());
                    if(lstIngresosMes11.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 12).collect(Collectors.toList());
                    if(lstIngresosMes12.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }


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
                List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle2 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2).collect(Collectors.toList());

                if (lstIngresosDetalle2 != null) {

                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 1).collect(Collectors.toList());
                    if(lstIngresosMes1.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 2).collect(Collectors.toList());
                    if(lstIngresosMes2.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 3).collect(Collectors.toList());
                    if(lstIngresosMes3.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 4).collect(Collectors.toList());
                    if(lstIngresosMes4.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 5).collect(Collectors.toList());
                    if(lstIngresosMes5.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 6).collect(Collectors.toList());
                    if(lstIngresosMes6.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 7).collect(Collectors.toList());
                    if(lstIngresosMes7.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 8).collect(Collectors.toList());
                    if(lstIngresosMes8.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 9).collect(Collectors.toList());
                    if(lstIngresosMes9.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 10).collect(Collectors.toList());
                    if(lstIngresosMes10.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 11).collect(Collectors.toList());
                    if(lstIngresosMes11.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 12).collect(Collectors.toList());
                    if(lstIngresosMes12.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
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
                List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle3 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3).collect(Collectors.toList());

                if (lstIngresosDetalle3 != null) {

                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 1).collect(Collectors.toList());
                    if(lstIngresosMes1.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 2).collect(Collectors.toList());
                    if(lstIngresosMes2.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 3).collect(Collectors.toList());
                    if(lstIngresosMes3.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 4).collect(Collectors.toList());
                    if(lstIngresosMes4.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 5).collect(Collectors.toList());
                    if(lstIngresosMes5.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 6).collect(Collectors.toList());
                    if(lstIngresosMes6.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 7).collect(Collectors.toList());
                    if(lstIngresosMes7.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 8).collect(Collectors.toList());
                    if(lstIngresosMes8.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 9).collect(Collectors.toList());
                    if(lstIngresosMes9.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 10).collect(Collectors.toList());
                    if(lstIngresosMes10.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 11).collect(Collectors.toList());
                    if(lstIngresosMes11.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 12).collect(Collectors.toList());
                    if(lstIngresosMes12.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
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
                i++;
            }
        }


        return table;
    }


    public  PdfPTable createRentabilidadEgresos(PdfWriter writer,Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(37);// Genera una tabla de dos columnas
        PdfPCell cell;
        float[] values = new float[37];
        for(int i=0;i<values.length;i++){
            if(i==0){
                values[i] =100;
            }
            else{
                values[i] =40;
            }
        }
        table.setWidths(values);
        table.setWidthPercentage(100);
        int size = 30;
        Font cabecera= new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo= new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido= new Font(Font.HELVETICA, 7f, Font.COURIER);


        Paragraph titlePara2 = new Paragraph("RUBRO",cabecera);
        titlePara2.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara2);
        cell.setRowspan(2);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setFixedHeight(size);
        table.addCell(cell);

        Paragraph titlePara4 = new Paragraph("Año 1",cabecera);
        titlePara4.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara4);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara5 = new Paragraph("Año 2",cabecera);
        titlePara5.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara5);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara6 = new Paragraph("Año 3",cabecera);
        titlePara6.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara6);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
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

        int i=0;

        PlanManejoEntity pme = new PlanManejoEntity();
        pme.setIdPlanManejo(idPlanManejo);
        pme.setCodigoParametro("PMFIC");
        List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository.ListarRentabilidadManejoForestal(pme).getData();

        if(lstRMF!=null){

            List<RentabilidadManejoForestalDto> lstIngresos= lstRMF.stream().filter(p-> p.getIdTipoRubro()==2).collect(Collectors.toList());

            for(RentabilidadManejoForestalDto renta : lstIngresos) {
                cell = new PdfPCell(new Paragraph(renta.getRubro()!=null?renta.getRubro():"", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);


                List<RentabilidadManejoForestalDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstIngresos.size() > 0) {
                    RentabilidadManejoForestalDto PGMFEVALI = lstIngresos.get(i);
                    lstListaDetalle = PGMFEVALI.getListRentabilidadManejoForestalDetalle();
                }



                List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle= lstListaDetalle.stream().filter(p-> p.getAnio()==1).collect(Collectors.toList());

                if (lstIngresosDetalle != null) {
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 1).collect(Collectors.toList());
                    if(lstIngresosMes1.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 2).collect(Collectors.toList());
                    if(lstIngresosMes2.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 3).collect(Collectors.toList());
                    if(lstIngresosMes3.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 4).collect(Collectors.toList());
                    if(lstIngresosMes4.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 5).collect(Collectors.toList());
                    if(lstIngresosMes5.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 6).collect(Collectors.toList());
                    if(lstIngresosMes6.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 7).collect(Collectors.toList());
                    if(lstIngresosMes7.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 8).collect(Collectors.toList());
                    if(lstIngresosMes8.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 9).collect(Collectors.toList());
                    if(lstIngresosMes9.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 10).collect(Collectors.toList());
                    if(lstIngresosMes10.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 11).collect(Collectors.toList());
                    if(lstIngresosMes11.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle.stream().filter(p -> p.getAnio() == 1 && p.getMes() == 12).collect(Collectors.toList());
                    if(lstIngresosMes12.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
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
                List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle2= lstListaDetalle.stream().filter(p-> p.getAnio()==2).collect(Collectors.toList());

                if (lstIngresosDetalle2 != null) {
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 1).collect(Collectors.toList());
                    if(lstIngresosMes1.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 2).collect(Collectors.toList());
                    if(lstIngresosMes2.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 3).collect(Collectors.toList());
                    if(lstIngresosMes3.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 4).collect(Collectors.toList());
                    if(lstIngresosMes4.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 5).collect(Collectors.toList());
                    if(lstIngresosMes5.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 6).collect(Collectors.toList());
                    if(lstIngresosMes6.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 7).collect(Collectors.toList());
                    if(lstIngresosMes7.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 8).collect(Collectors.toList());
                    if(lstIngresosMes8.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 9).collect(Collectors.toList());
                    if(lstIngresosMes9.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 10).collect(Collectors.toList());
                    if(lstIngresosMes10.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 11).collect(Collectors.toList());
                    if(lstIngresosMes11.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 12).collect(Collectors.toList());
                    if(lstIngresosMes12.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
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

                List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle3 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3).collect(Collectors.toList());

                if (lstIngresosDetalle3 != null) {

                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 1).collect(Collectors.toList());
                    if(lstIngresosMes1.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 2).collect(Collectors.toList());
                    if(lstIngresosMes2.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 3).collect(Collectors.toList());
                    if(lstIngresosMes3.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 4).collect(Collectors.toList());
                    if(lstIngresosMes4.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 5).collect(Collectors.toList());
                    if(lstIngresosMes5.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 6).collect(Collectors.toList());
                    if(lstIngresosMes6.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 7).collect(Collectors.toList());
                    if(lstIngresosMes7.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 8).collect(Collectors.toList());
                    if(lstIngresosMes8.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 9).collect(Collectors.toList());
                    if(lstIngresosMes9.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 10).collect(Collectors.toList());
                    if(lstIngresosMes10.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle.stream().filter(p -> p.getAnio() == 2 && p.getMes() == 11).collect(Collectors.toList());
                    if(lstIngresosMes11.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                    List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle.stream().filter(p -> p.getAnio() == 3 && p.getMes() == 12).collect(Collectors.toList());
                    if(lstIngresosMes12.size()>0){
                        for(RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12){
                            cell = new PdfPCell(new Paragraph(det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }else{
                        cell = new PdfPCell(new Paragraph("", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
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
                i++;
            }


        }


        return table;
    }


    public  PdfPTable createRentabilidadUtilidad(PdfWriter writer,Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(37);// Genera una tabla de dos columnas
        PdfPCell cell;
        float[] values = new float[37];
        for(int i=0;i<values.length;i++){
            if(i==0){
                values[i] =100;
            }
            else{
                values[i] =40;
            }
        }
        table.setWidths(values);
        table.setWidthPercentage(100);
        int size = 30;
        Font cabecera= new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo= new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido= new Font(Font.HELVETICA, 7f, Font.COURIER);


        Paragraph titlePara2 = new Paragraph("TOTAL",cabecera);
        titlePara2.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara2);
        cell.setRowspan(2);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setFixedHeight(size);
        table.addCell(cell);

        Paragraph titlePara4 = new Paragraph("Año 1",cabecera);
        titlePara4.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara4);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara5 = new Paragraph("Año 2",cabecera);
        titlePara5.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara5);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara6 = new Paragraph("Año 3",cabecera);
        titlePara6.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara6);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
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

       // int i=0;

        PlanManejoEntity pme = new PlanManejoEntity();
        pme.setIdPlanManejo(idPlanManejo);
        pme.setCodigoParametro("PMFIC");
        List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository.ListarRentabilidadManejoForestal(pme).getData();

        if(lstRMF!=null){

            List<RentabilidadManejoForestalDto> lstIngresos= lstRMF.stream().filter(p-> p.getIdTipoRubro()==1).collect(Collectors.toList());
            List<RentabilidadManejoForestalDto> lstEgresos= lstRMF.stream().filter(p-> p.getIdTipoRubro()==2).collect(Collectors.toList());


            double totalesIngresos[] = {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};
            double totalesEgresos[] =  {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};
            double totalesEgresosFinales[] =  {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};


            for(int index = 0 ; index<lstIngresos.size(); index++) {
                RentabilidadManejoForestalDto ingresos = lstIngresos.get(index);
                List<RentabilidadManejoForestalDetalleEntity> listDetalleIngresos = ingresos.getListRentabilidadManejoForestalDetalle();
                for(int jj = 1; jj<=3 ;jj++ ){
                    int finalJj = jj;
                    for(int jndex = 1 ; jndex<=12 ;jndex ++){
                        int finalJndex = jndex;
                        List<RentabilidadManejoForestalDetalleEntity> lstIngresosMesi = listDetalleIngresos.stream().filter(p -> p.getAnio() == finalJj && p.getMes() == finalJndex).collect(Collectors.toList());
                        int indice = 12 * (jj - 1 ) + (jndex - 1);
                        if(lstIngresosMesi.size()>0){
                            RentabilidadManejoForestalDetalleEntity det = lstIngresosMesi.get(0);
                            totalesIngresos[indice] =  totalesIngresos[indice] + (det.getMonto()!=null?det.getMonto():0);
                            totalesEgresosFinales[indice]=totalesEgresosFinales[indice] + (det.getMonto()!=null?det.getMonto():0);
                        }else{
                            totalesIngresos[indice] =  totalesIngresos[indice] + 0;
                            totalesEgresosFinales[indice]=totalesEgresosFinales[indice] +  0;
                        }
                    }
                }
            }

            for(int index = 0 ; index<lstEgresos.size(); index++) {
                RentabilidadManejoForestalDto egresos = lstEgresos.get(index);
                List<RentabilidadManejoForestalDetalleEntity> listDetalleEgresos = egresos.getListRentabilidadManejoForestalDetalle();
                for(int jj = 1; jj<=3 ;jj++ ){
                    int finalJj = jj;
                    for(int jndex = 1 ; jndex<=12 ;jndex ++){
                        int finalJndex = jndex;
                        List<RentabilidadManejoForestalDetalleEntity> lstEgresosMesi = listDetalleEgresos.stream().filter(p -> p.getAnio() == finalJj && p.getMes() == finalJndex).collect(Collectors.toList());
                        int indice = 12 * (jj - 1 ) + (jndex - 1);
                        if(lstEgresosMesi.size()>0){
                            RentabilidadManejoForestalDetalleEntity det = lstEgresosMesi.get(0);
                            totalesEgresos[indice] =  totalesEgresos[indice] + (det.getMonto()!=null?det.getMonto():0);
                            totalesEgresosFinales[indice] =  totalesEgresosFinales[indice] - (det.getMonto()!=null?det.getMonto():0);
                        }else{
                            totalesEgresos[indice] =  totalesEgresos[indice] + 0;
                            totalesEgresosFinales[indice] =  totalesEgresosFinales[indice] - 0;
                        }
                    }
                }
            }

            cell = new PdfPCell(new Paragraph("Utilidad total: (Ingresos - Egresos)", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);

            for (double ingre: totalesEgresosFinales) {
                cell = new PdfPCell(new Paragraph(String.valueOf(ingre), contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }
        return table;
    }

    public  PdfPTable createRentabilidadTotal(PdfWriter writer,Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(37);// Genera una tabla de dos columnas
        PdfPCell cell;
        float[] values = new float[37];
        for(int i=0;i<values.length;i++){
            if(i==0){
                values[i] =100;
            }
            else{
                values[i] =40;
            }
        }
        table.setWidths(values);
        table.setWidthPercentage(100);
        int size = 30;
        Font cabecera= new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo= new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido= new Font(Font.HELVETICA, 7f, Font.COURIER);


        Paragraph titlePara2 = new Paragraph("TOTAL",cabecera);
        titlePara2.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara2);
        cell.setRowspan(2);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setFixedHeight(size);
        table.addCell(cell);

        Paragraph titlePara4 = new Paragraph("Año 1",cabecera);
        titlePara4.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara4);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara5 = new Paragraph("Año 2",cabecera);
        titlePara5.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara5);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara6 = new Paragraph("Año 3",cabecera);
        titlePara6.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara6);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender() ;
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

        // int i=0;

        PlanManejoEntity pme = new PlanManejoEntity();
        pme.setIdPlanManejo(idPlanManejo);
        pme.setCodigoParametro("PMFIC");
        List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository.ListarRentabilidadManejoForestal(pme).getData();

        if(lstRMF!=null){

            List<RentabilidadManejoForestalDto> lstIngresos= lstRMF.stream().filter(p-> p.getIdTipoRubro()==1).collect(Collectors.toList());
            List<RentabilidadManejoForestalDto> lstEgresos= lstRMF.stream().filter(p-> p.getIdTipoRubro()==2).collect(Collectors.toList());


            double totalesIngresos[] = {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};
            double totalesEgresos[] =  {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};
            double totalesEgresosFinales[] =  {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};
            double totalesEgresosFinalesPorc[] =  {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};


            for(int index = 0 ; index<lstIngresos.size(); index++) {
                RentabilidadManejoForestalDto ingresos = lstIngresos.get(index);
                List<RentabilidadManejoForestalDetalleEntity> listDetalleIngresos = ingresos.getListRentabilidadManejoForestalDetalle();
                for(int jj = 1; jj<=3 ;jj++ ){
                    int finalJj = jj;
                    for(int jndex = 1 ; jndex<=12 ;jndex ++){
                        int finalJndex = jndex;
                        List<RentabilidadManejoForestalDetalleEntity> lstIngresosMesi = listDetalleIngresos.stream().filter(p -> p.getAnio() == finalJj && p.getMes() == finalJndex).collect(Collectors.toList());
                        int indice = 12 * (jj - 1 ) + (jndex - 1);
                        if(lstIngresosMesi.size()>0){
                            RentabilidadManejoForestalDetalleEntity det = lstIngresosMesi.get(0);
                            totalesIngresos[indice] =  totalesIngresos[indice] + (det.getMonto()!=null?det.getMonto():0);
                            totalesEgresosFinales[indice]=totalesEgresosFinales[indice] + (det.getMonto()!=null?det.getMonto():0);
                        }else{
                            totalesIngresos[indice] =  totalesIngresos[indice] + 0;
                            totalesEgresosFinales[indice]=totalesEgresosFinales[indice] +  0;
                        }
                    }
                }
            }

            for(int index = 0 ; index<lstEgresos.size(); index++) {
                RentabilidadManejoForestalDto egresos = lstEgresos.get(index);
                List<RentabilidadManejoForestalDetalleEntity> listDetalleEgresos = egresos.getListRentabilidadManejoForestalDetalle();
                for(int jj = 1; jj<=3 ;jj++ ){
                    int finalJj = jj;
                    for(int jndex = 1 ; jndex<=12 ;jndex ++){
                        int finalJndex = jndex;
                        List<RentabilidadManejoForestalDetalleEntity> lstEgresosMesi = listDetalleEgresos.stream().filter(p -> p.getAnio() == finalJj && p.getMes() == finalJndex).collect(Collectors.toList());
                        int indice = 12 * (jj - 1 ) + (jndex - 1);
                        if(lstEgresosMesi.size()>0){
                            RentabilidadManejoForestalDetalleEntity det = lstEgresosMesi.get(0);
                            totalesEgresos[indice] =  totalesEgresos[indice] + (det.getMonto()!=null?det.getMonto():0);
                            totalesEgresosFinales[indice] =  totalesEgresosFinales[indice] - (det.getMonto()!=null?det.getMonto():0);
                            totalesEgresosFinalesPorc[indice] = (totalesEgresosFinales[indice]/totalesEgresos[indice])*100 ;
                        }else{
                            totalesEgresos[indice] =  totalesEgresos[indice] + 0;
                            totalesEgresosFinales[indice] =  totalesEgresosFinales[indice] - 0;
                            totalesEgresosFinalesPorc[indice] = totalesEgresosFinalesPorc[indice]+0;
                        }
                    }
                }
            }

            cell = new PdfPCell(new Paragraph("Rentabilidad (%): (Utilidad total/Egresos) x100", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            for (double ingre: totalesEgresosFinalesPorc) {
                // for (int i=0;i<38;i++) {
                cell = new PdfPCell(new Paragraph(String.valueOf( redondearDecimales(ingre,3) )+" %", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }
        return table;
    }

    public  PdfPTable createEvaluacionAmbientalA(PdfWriter writer,Integer idPlanManejo) throws Exception {
        EvaluacionAmbientalActividadEntity actividadEntity = new EvaluacionAmbientalActividadEntity();
        actividadEntity.setIdPlanManejo(idPlanManejo);
        actividadEntity.setTipoActividad("FACTOR");
        List<EvaluacionAmbientalActividadEntity> lista = evaluacionAmbientalRepository.listarEvaluacionActividadFiltro(actividadEntity);
        String actividad="";
        int cantAprove=0,preApro=0,aprove=0,postAprov=0;
        PdfPTable table =null;
        if(lista!=null){
            EvaluacionAmbientalAprovechamientoEntity aprovechamientoEntity= new EvaluacionAmbientalAprovechamientoEntity();
            aprovechamientoEntity.setIdPlanManejo(idPlanManejo);
            aprovechamientoEntity.setTipoAprovechamiento("");
            List<EvaluacionAmbientalAprovechamientoEntity> listaAprovecha = evaluacionAmbientalRepository.listarEvaluacionAprovechamientoFiltro(aprovechamientoEntity);
            if(listaAprovecha.size()>0){

                List<EvaluacionAmbientalAprovechamientoEntity> lstPreApro = listaAprovecha.stream().filter(p->p.getTipoAprovechamiento().equals("PREAPR")).collect(Collectors.toList());
                if(lstPreApro.size()==0){
                    cantAprove++;
                }else{
                    cantAprove+=lstPreApro.size();
                }
                List<EvaluacionAmbientalAprovechamientoEntity> lstApro = listaAprovecha.stream().filter(p->p.getTipoAprovechamiento().equals("APROVE")).collect(Collectors.toList());
                if(lstApro.size()==0){
                    cantAprove++;
                }else{
                    cantAprove+=lstApro.size();
                }
                List<EvaluacionAmbientalAprovechamientoEntity> lstPostApro = listaAprovecha.stream().filter(p->p.getTipoAprovechamiento().equals("POSTAP")).collect(Collectors.toList());
                if(lstPostApro.size()==0){
                    cantAprove++;
                }else{
                    cantAprove+=lstPostApro.size();
                }
            }


            table = new PdfPTable(cantAprove+3);
            PdfPCell cell;
            table.setWidthPercentage(100);
            float[] values = new float[cantAprove+3];
            for (int j = 0; j < values.length; j++) {
                if (j == 0 ) {
                    values[j] = 80;
                }else if(j>0 && j<values.length-2) {
                    values[j] = 60;
                }else  {
                    values[j] = 40;
                }
            }

            cell = new PdfPCell(new Paragraph("\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tIDENTIFICACIÓN DE IMPACTOS AMBIENTALES",cabecera));
            cell.setFixedHeight(40);
            cell.setColspan(cantAprove+3);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Factores \nambientales",cabeceraPeque));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Caracterización \nde impactos",cabeceraPeque));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tActividades",cabeceraPeque));
            cell.setFixedHeight(40);
            cell.setColspan(cantAprove);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Medidas \n\t\tde\n Mitigación",cabeceraPeque));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
            table.addCell(cell);

            List<EvaluacionAmbientalAprovechamientoEntity> lstPreApro = listaAprovecha.stream().filter(p->p.getTipoAprovechamiento().equals("PREAPR")).collect(Collectors.toList());
            List<EvaluacionAmbientalAprovechamientoEntity> lstApro = listaAprovecha.stream().filter(p->p.getTipoAprovechamiento().equals("APROVE")).collect(Collectors.toList());
            List<EvaluacionAmbientalAprovechamientoEntity> lstPostApro = listaAprovecha.stream().filter(p->p.getTipoAprovechamiento().equals("POSTAP")).collect(Collectors.toList());
            if(lstPreApro.size()>0){
                cell = new PdfPCell(new Paragraph("\t\t\t\t\t\tPre \n\t\t\t\t\t\tAprovechamiento",cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(lstPreApro.size());
                table.addCell(cell);
            }else{
                cell = new PdfPCell(new Paragraph("\t\t\t\t\t\tPre \n\t\t\t\t\t\tAprovechamiento",cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(1);
                table.addCell(cell);
            }

            if(lstApro.size()>0){
                cell = new PdfPCell(new Paragraph("\t\t\t\tAprovechamiento",cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(lstApro.size());
                table.addCell(cell);
            }else{
                cell = new PdfPCell(new Paragraph("\t\t\t\tAprovechamiento",cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(1);
                table.addCell(cell);
            }

            if(lstPostApro.size()>0){
                cell = new PdfPCell(new Paragraph("\t\t\t\t\t\tPost \n\t\t\t\t\t\tAprovechamiento",cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(lstPostApro.size());
                table.addCell(cell);
            }else{
                cell = new PdfPCell(new Paragraph("\t\t\t\t\t\tPost \n\t\t\t\t\t\tAprovechamiento",cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(1);
                table.addCell(cell);
            }


            if(lstPreApro.size()>0){
                for(EvaluacionAmbientalAprovechamientoEntity detalle1:lstPreApro){
                    cell = new PdfPCell(new Paragraph(detalle1.getNombreAprovechamiento() != null ? detalle1.getNombreAprovechamiento().toString() : "",cabeceraPeque));
                    cell.setFixedHeight(40);
                    table.addCell(cell);
                }
            }else{
                cell = new PdfPCell(new Paragraph("",cabeceraPeque));
                cell.setFixedHeight(40);
                table.addCell(cell);
            }

            if(lstApro.size()>0){
                for(EvaluacionAmbientalAprovechamientoEntity detalle1:lstApro){
                    cell = new PdfPCell(new Paragraph(detalle1.getNombreAprovechamiento() != null ? detalle1.getNombreAprovechamiento().toString() : "",cabeceraPeque));
                    cell.setFixedHeight(40);
                    table.addCell(cell);
                }
            }else{
                cell = new PdfPCell(new Paragraph("",cabeceraPeque));
                cell.setFixedHeight(40);
                table.addCell(cell);
            }

            if(lstPostApro.size()>0){
                for(EvaluacionAmbientalAprovechamientoEntity detalle1:lstPostApro){
                    cell = new PdfPCell(new Paragraph(detalle1.getNombreAprovechamiento() != null ? detalle1.getNombreAprovechamiento().toString() : "",cabeceraPeque));
                    cell.setFixedHeight(40);
                    table.addCell(cell);
                }
            }else{
                cell = new PdfPCell(new Paragraph("",cabeceraPeque));
                cell.setFixedHeight(40);
                table.addCell(cell);
            }

            /*********************************************************** CONTENIDO  **********************************************************************************/

            String actividadCell="",aprovechaCell="",medidasMiti="";
            int cantidad=cantAprove+3;
            int cont=0;
            int contadoCero=0;
            EvaluacionAmbientalDto eval= new EvaluacionAmbientalDto();
            eval.setIdPlanManejo(idPlanManejo);
            List<EvaluacionAmbientalDto> listaEvaluacion = evaluacionAmbientalRepository.listarEvaluacionAmbiental(eval);

            if(listaEvaluacion.size()>0){
                for(EvaluacionAmbientalDto evaluacionList: listaEvaluacion){
                    if(cont==cantidad){cont=0;}
                    if(cont<=0){
                        if(contadoCero==3){contadoCero=0;}
                        if(contadoCero==0) {
                            actividadCell=evaluacionList.getNombreActividad();
                            cell = new PdfPCell(new Paragraph(evaluacionList.getNombreActividad() != null ? evaluacionList.getNombreActividad() : "",contenido));
                            cell.setFixedHeight(50);
                            cell.setRowspan(3);
                            table.addCell(cell);
                        }
                        contadoCero++;
                        cont++;
                    }
                    if(cont==1){
                            aprovechaCell = evaluacionList.getMedidasControl();
                            cell = new PdfPCell(new Paragraph(evaluacionList.getMedidasControl() != null ? evaluacionList.getMedidasControl() : "", contenido));
                            cell.setFixedHeight(50);
                            table.addCell(cell);
                        cont++;
                    }
                    if(cont>1 && cont<cantidad-1){

                                cell = new PdfPCell(new Paragraph(evaluacionList.getValorEvaluacion().equals("N")? "" : "X",contenido));
                                cell.setFixedHeight(50);
                                table.addCell(cell);

                        cont++;
                    }
                    if (cont>=cantidad-1){
                            medidasMiti=evaluacionList.getMedidasMitigacion();
                            cell = new PdfPCell(new Paragraph(evaluacionList.getMedidasMitigacion() != null ? evaluacionList.getMedidasMitigacion() : "", contenido));
                            cell.setFixedHeight(50);
                            table.addCell(cell);
                        cont++;
                    }



                }

            }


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
            cell = new PdfPCell(new Paragraph("Factores \n ambientales",cabecera));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Caracterización \nde impactos",cabecera));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Actividades",cabecera));
            cell.setFixedHeight(40);
            cell.setColspan(cantAprove);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Medidas \nde Mitigación",cabecera));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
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

        return table;

    }


    public  PdfPTable createAspectosCompPGMFA(PdfWriter writer,Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 50;

        //15.	ASPECTOS COMPLEMENTARIOS   (47)
        //InformacionGeneralDEMAEntity aspectosComRequest = new InformacionGeneralDEMAEntity();
        //aspectosComRequest.setCodigoProceso("PMFIC");
        //aspectosComRequest.setIdPlanManejo(idPlanManejo);
        //ResultEntity<InformacionGeneralDEMAEntity> lstAspectos = infoGeneralDemaRepo.listarInformacionGeneralDema(aspectosComRequest);

        //if(lstAspectos.getData()!=null) {
        //    for (InformacionGeneralDEMAEntity detalle : lstAspectos.getData()) {

        InformacionGeneralDto info = new InformacionGeneralDto();
        InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
        oip.setIdPlanManejo(idPlanManejo);
        var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
        if(listInfo!=null && !listInfo.isEmpty()){
            info = listInfo.get(0);
        }
                cell = new PdfPCell(new Paragraph(info.getDetalle() != null ? info.getDetalle().toString() : "", contenido));
                table.addCell(cell);
        //    }
        //}

        return table;
    }



    public  void createAnexos3(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = null;
        try {
            List<List<Anexo2PGMFDto>> datos = censoForestalRepository.ResultadosPMFICAnexo3(idPlanManejo, "PMFIC", null);
            if (datos!=null && !datos.isEmpty()) {
                //List<Anexo2PGMFDto> listaFinal = new ArrayList<>();
                Map<Object, List<Anexo2PGMFDto>> itemsByTeam = new HashMap<Object, List<Anexo2PGMFDto>>();

                //obteniendo los totales
                Double Dap30a39ARB = 0.0;
                Double Dap40a49ARB = 0.0;
                Double Dap50a59ARB = 0.0;
                Double Dap60a69ARB = 0.0;
                Double Dap70a79ARB = 0.0;
                Double Dap80a89ARB = 0.0;
                Double Dap90aMasARB = 0.0;
                Double TotalTipoBosqueARB = 0.0;
                Double TotalPorAreaARB = 0.0;

                Double Dap30a39AB = 0.0;
                Double Dap40a49AB = 0.0;
                Double Dap50a59AB = 0.0;
                Double Dap60a69AB = 0.0;
                Double Dap70a79AB = 0.0;
                Double Dap80a89AB = 0.0;
                Double Dap90aMasAB = 0.0;
                Double TotalTipoBosqueAB = 0.0;
                Double TotalPorAreaAB = 0.0;

                Double Dap30a39VOL = 0.0;
                Double Dap40a49VOL = 0.0;
                Double Dap50a59VOL = 0.0;
                Double Dap60a69VOL = 0.0;
                Double Dap70a79VOL = 0.0;
                Double Dap80a89VOL = 0.0;
                Double Dap90aMasVOL = 0.0;
                Double TotalTipoBosqueVOL = 0.0;
                Double TotalPorAreaVOL = 0.0;
                for (List<Anexo2PGMFDto> element : datos) {

                    itemsByTeam = element.stream().collect(Collectors.groupingBy(item -> item.getNombreBosque()));
                    for (Map.Entry<Object, List<Anexo2PGMFDto>> entry : itemsByTeam.entrySet()) {

                         Dap30a39ARB = 0.0;
                         Dap40a49ARB = 0.0;
                         Dap50a59ARB = 0.0;
                         Dap60a69ARB = 0.0;
                         Dap70a79ARB = 0.0;
                         Dap80a89ARB = 0.0;
                         Dap90aMasARB = 0.0;
                         TotalTipoBosqueARB = 0.0;
                         TotalPorAreaARB = 0.0;

                         Dap30a39AB = 0.0;
                         Dap40a49AB = 0.0;
                         Dap50a59AB = 0.0;
                         Dap60a69AB = 0.0;
                         Dap70a79AB = 0.0;
                         Dap80a89AB = 0.0;
                         Dap90aMasAB = 0.0;
                         TotalTipoBosqueAB = 0.0;
                         TotalPorAreaAB = 0.0;

                         Dap30a39VOL = 0.0;
                         Dap40a49VOL = 0.0;
                         Dap50a59VOL = 0.0;
                         Dap60a69VOL = 0.0;
                         Dap70a79VOL = 0.0;
                         Dap80a89VOL = 0.0;
                         Dap90aMasVOL = 0.0;
                         TotalTipoBosqueVOL = 0.0;
                         TotalPorAreaVOL = 0.0;

                        table = new PdfPTable(11);
                        table.setWidthPercentage(95);
                        setearRowsColspanStatic("Tipo de bosque: "+entry.getKey(), 1, 9, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("Área: "+convertDoubleToFourDecimalsSm(entry.getValue().get(0).getAreaBosque()!=null? Double.valueOf(entry.getValue().get(0).getAreaBosque()):null), 1, 2, table, Element.ALIGN_LEFT);
                    
                        setearRowsColspanStatic("Nombre Común", 2, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("Var/ha", 2, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("DAP (cm)", 1, 7, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("Total por tipo de bosque", 2, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("Total por ha", 2, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("31-40", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("41-50", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("51-60", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("61-70", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("71-80", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("81-90", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("+90", 1, 1, table, Element.ALIGN_LEFT);

                        for (Anexo2PGMFDto detalle : entry.getValue()) {
                            setearRowsColspanData(detalle.getNombreComun(), 3, 1, table, Element.ALIGN_LEFT);
                            
                            setearRowsColspanData("N", 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getArbHaDap30a39(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getArbHaDap40a49(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getArbHaDap50a59(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getArbHaDap60a69(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getArbHaDap70a79(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getArbHaDap80a89(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getArbHaDap90aMas(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(convertDoubleToFourDecimalsSm(detalle.getArbHaTotalTipoBosque()!=null? Double.valueOf(detalle.getArbHaTotalTipoBosque()):null), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(convertDoubleToFourDecimalsSm(detalle.getArbHaTotalPorArea()!=null? Double.valueOf(detalle.getArbHaTotalPorArea()):null), 1, 1, table, Element.ALIGN_LEFT);
                        
                            setearRowsColspanData("AB m2", 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getAbHaDap30a39(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getAbHaDap40a49(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getAbHaDap50a59(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getAbHaDap60a69(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getAbHaDap70a79(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getAbHaDap80a89(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getAbHaDap90aMas(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(convertDoubleToFourDecimalsSm(detalle.getAbHaTotalTipoBosque()!=null? Double.valueOf(detalle.getAbHaTotalTipoBosque()):null), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(convertDoubleToFourDecimalsSm(detalle.getAbHaTotalPorArea()!=null? Double.valueOf(detalle.getAbHaTotalPorArea()):null), 1, 1, table, Element.ALIGN_LEFT);
                        
                            setearRowsColspanData("Vc m3", 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getVolHaDap30a39(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getVolHaDap40a49(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getVolHaDap50a59(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getVolHaDap60a69(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getVolHaDap70a79(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getVolHaDap80a89(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getVolHaDap90aMas(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(convertDoubleToFourDecimalsSm(detalle.getVolHaTotalTipoBosque()!=null? Double.valueOf(detalle.getVolHaTotalTipoBosque()):null), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(convertDoubleToFourDecimalsSm(detalle.getVolHaTotalPorArea()!=null? Double.valueOf(detalle.getVolHaTotalPorArea()):null), 1, 1, table, Element.ALIGN_LEFT);
                            
                            if (entry.getKey().equals(detalle.getNombreBosque())) {
                                Dap30a39ARB = Dap30a39ARB + (detalle.getArbHaDap30a39()!=null? Double.valueOf(detalle.getArbHaDap30a39()):0.0);
                                Dap40a49ARB = Dap40a49ARB + (detalle.getArbHaDap40a49()!=null? Double.valueOf(detalle.getArbHaDap40a49()):0.0);
                                Dap50a59ARB = Dap50a59ARB + (detalle.getArbHaDap50a59()!=null? Double.valueOf(detalle.getArbHaDap50a59()):0.0);
                                Dap60a69ARB = Dap60a69ARB + (detalle.getArbHaDap60a69()!=null? Double.valueOf(detalle.getArbHaDap60a69()):0.0);
                                Dap70a79ARB = Dap70a79ARB + (detalle.getArbHaDap70a79()!=null? Double.valueOf(detalle.getArbHaDap70a79()):0.0);
                                Dap80a89ARB = Dap80a89ARB + (detalle.getArbHaDap80a89()!=null? Double.valueOf(detalle.getArbHaDap80a89()):0.0);
                                Dap90aMasARB = Dap90aMasARB + (detalle.getArbHaDap90aMas()!=null? Double.valueOf(detalle.getArbHaDap90aMas()):0.0);
                                TotalTipoBosqueARB = TotalTipoBosqueARB + (detalle.getArbHaTotalTipoBosque()!=null? Double.valueOf(detalle.getArbHaTotalTipoBosque()):0.0);
                                TotalPorAreaARB = TotalPorAreaARB + (detalle.getArbHaTotalPorArea()!=null? Double.valueOf(detalle.getArbHaTotalPorArea()):0.0);
    
                                Dap30a39AB = Dap30a39AB + (detalle.getAbHaDap30a39()!=null? Double.valueOf(detalle.getAbHaDap30a39()):0.0);
                                Dap40a49AB = Dap40a49AB + (detalle.getAbHaDap40a49()!=null? Double.valueOf(detalle.getAbHaDap40a49()):0.0);
                                Dap50a59AB = Dap50a59AB + (detalle.getAbHaDap50a59()!=null? Double.valueOf(detalle.getAbHaDap50a59()):0.0);
                                Dap60a69AB = Dap60a69AB + (detalle.getAbHaDap60a69()!=null? Double.valueOf(detalle.getAbHaDap60a69()):0.0);
                                Dap70a79AB = Dap70a79AB + (detalle.getAbHaDap70a79()!=null? Double.valueOf(detalle.getAbHaDap70a79()):0.0);
                                Dap80a89AB = Dap80a89AB + (detalle.getAbHaDap80a89()!=null? Double.valueOf(detalle.getAbHaDap80a89()):0.0);
                                Dap90aMasAB = Dap90aMasAB + (detalle.getAbHaDap90aMas()!=null? Double.valueOf(detalle.getAbHaDap90aMas()):0.0);
                                TotalTipoBosqueAB = TotalTipoBosqueAB + (detalle.getAbHaTotalTipoBosque()!=null? Double.valueOf(detalle.getAbHaTotalTipoBosque()):0.0);
                                TotalPorAreaAB = TotalPorAreaAB + (detalle.getAbHaTotalPorArea()!=null? Double.valueOf(detalle.getAbHaTotalPorArea()):0.0);
    
                                Dap30a39VOL = Dap30a39VOL + (detalle.getVolHaDap30a39()!=null? Double.valueOf(detalle.getVolHaDap30a39()):0.0);
                                Dap40a49VOL = Dap40a49VOL + (detalle.getVolHaDap40a49()!=null? Double.valueOf(detalle.getVolHaDap40a49()):0.0);
                                Dap50a59VOL = Dap50a59VOL + (detalle.getVolHaDap50a59()!=null? Double.valueOf(detalle.getVolHaDap50a59()):0.0);
                                Dap60a69VOL = Dap60a69VOL + (detalle.getVolHaDap60a69()!=null? Double.valueOf(detalle.getVolHaDap60a69()):0.0);
                                Dap70a79VOL = Dap70a79VOL + (detalle.getVolHaDap70a79()!=null? Double.valueOf(detalle.getVolHaDap70a79()):0.0);
                                Dap80a89VOL = Dap80a89VOL + (detalle.getVolHaDap80a89()!=null? Double.valueOf(detalle.getVolHaDap80a89()):0.0);
                                Dap90aMasVOL = Dap90aMasVOL + (detalle.getVolHaDap90aMas()!=null? Double.valueOf(detalle.getVolHaDap90aMas()):0.0);
                                TotalTipoBosqueVOL = TotalTipoBosqueVOL + (detalle.getVolHaTotalTipoBosque()!=null? Double.valueOf(detalle.getVolHaTotalTipoBosque()):0.0);
                                TotalPorAreaVOL = TotalPorAreaVOL + (detalle.getVolHaTotalPorArea()!=null? Double.valueOf(detalle.getVolHaTotalPorArea()):0.0);
                            }
                        }
                            setearRowsColspanStatic("Total", 3, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic("N", 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap30a39ARB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap40a49ARB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap50a59ARB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap60a69ARB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap70a79ARB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap80a89ARB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap90aMasARB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(TotalTipoBosqueARB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(TotalPorAreaARB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic("AB m2", 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap30a39AB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap40a49AB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap50a59AB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap60a69AB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap70a79AB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap80a89AB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap90aMasAB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(TotalTipoBosqueAB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(TotalPorAreaAB), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic("Vc m3", 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap30a39VOL), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap40a49VOL), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap50a59VOL), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap60a69VOL), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap70a79VOL), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap80a89VOL), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap90aMasVOL), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(TotalTipoBosqueVOL), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanStatic(convertDoubleToFourDecimalsSm(TotalPorAreaVOL), 1, 1, table, Element.ALIGN_LEFT);

                        document.add(table);
                        Paragraph preface = new Paragraph();
                        addEmptyLine(preface, 1);    
                        document.add(preface);
                    }
                    
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createAnexos3 "+e.getMessage());
        }
    }

    public void createAnexos4(Document document,Integer idPlanManejo) throws Exception {
        PdfPTable table = null;
        try {

            List<List<Anexo3PGMFDto>> datos = censoForestalRepository.ResultadosPMFICAnexo4(idPlanManejo,"PMFIC");
            if (datos!=null && !datos.isEmpty()) {

                //obteniendo los totales
                Double Dap10a20 = 0.0;
                Double Dap20a30 = 0.0;
                Double TotalTipoBosque = 0.0;
                Double TotalPorArea = 0.0;
                Double Dap10a20A = 0.0;
                Double Dap20a30A = 0.0;
                Double TotalTipoBosqueA = 0.0;
                Double TotalPorAreaA = 0.0;

                for (List<Anexo3PGMFDto> element : datos) {

                    for (Anexo3PGMFDto detalle : element) {
                        table = new PdfPTable(6);
                        table.setWidthPercentage(95);

                        setearRowsColspanStatic("Tipo de bosque: "+detalle.getNombreBosque(), 1, 4, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("Área: "+convertDoubleToFourDecimalsSm(detalle.getAreaBosque()!=null?Double.valueOf(detalle.getAreaBosque()):null), 1, 2, table, Element.ALIGN_LEFT);
                        
                        setearRowsColspanStatic("Nombre Común", 2, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("Var/ha", 2, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("DAP (cm)", 1, 2, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("Total por tipo de bosque", 2, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("Total por ha", 2, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("10-20", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("20-30", 1, 1, table, Element.ALIGN_LEFT);
                        

                        setearRowsColspanData(detalle.getNombreComun(), 2, 1, table, Element.ALIGN_LEFT);

                        setearRowsColspanData("N", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getArbHaDap10a19(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getArbHaDap20a29(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getArbHaTotalTipoBosque(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getArbHaTotalPorArea(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData("AB m2", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getAbHaDap10a19(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getAbHaDap20a29(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getAbHaTotalTipoBosque(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getAbHaTotalPorArea(), 1, 1, table, Element.ALIGN_LEFT);

                        Dap10a20 = Dap10a20 + (detalle.getArbHaDap10a19()!=null? Double.valueOf(detalle.getArbHaDap10a19()):0.0);
                        Dap20a30 = Dap20a30 + (detalle.getArbHaDap20a29()!=null? Double.valueOf(detalle.getArbHaDap20a29()):0.0);
                        TotalTipoBosque = TotalTipoBosque + (detalle.getArbHaTotalTipoBosque()!=null? Double.valueOf(detalle.getArbHaTotalTipoBosque()):0.0);
                        TotalPorArea = TotalPorArea + (detalle.getArbHaTotalPorArea()!=null? Double.valueOf(detalle.getArbHaTotalPorArea()):0.0);
                        Dap10a20A = Dap10a20A + (detalle.getAbHaDap10a19()!=null? Double.valueOf(detalle.getAbHaDap10a19()):0.0);
                        Dap20a30A = Dap20a30A + (detalle.getAbHaDap20a29()!=null? Double.valueOf(detalle.getAbHaDap20a29()):0.0);
                        TotalTipoBosqueA = TotalTipoBosqueA + (detalle.getAbHaTotalTipoBosque()!=null? Double.valueOf(detalle.getAbHaTotalTipoBosque()):0.0);
                        TotalPorAreaA = TotalPorAreaA + (detalle.getAbHaTotalPorArea()!=null? Double.valueOf(detalle.getAbHaTotalPorArea()):0.0);

                        setearRowsColspanStatic("Total", 2, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("N", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap10a20), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap20a30), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic(convertDoubleToFourDecimalsSm(TotalTipoBosque), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic(convertDoubleToFourDecimalsSm(TotalPorArea), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("AB m2", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap10a20A), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic(convertDoubleToFourDecimalsSm(Dap20a30A), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic(convertDoubleToFourDecimalsSm(TotalTipoBosqueA), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic(convertDoubleToFourDecimalsSm(TotalPorAreaA), 1, 1, table, Element.ALIGN_LEFT);

                        document.add(table);
                        Paragraph preface = new Paragraph();
                        addEmptyLine(preface, 1);    
                        document.add(preface);
                    }
                }
            }

            
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createAnexos4 "+e.getMessage());
        }
    }

    public void createAnexos5(Document document,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(10);
        table.setWidthPercentage(95);
        try {

            setearRowsColspanStatic("N° faja", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("N° Árbol (Código)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Especie", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("DAP (cm)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Altura comercial (m)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Calidad fuste", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Coordenadas UTM", 1, 2, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Vc (m3)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Árbol Aprovechable /Semillero", 1, 2, table, Element.ALIGN_LEFT);

            //Anexo 5            
            List <Anexo2Dto> lstLista=censoForestalRepository.ResultadosPOConcesionesAnexos2(idPlanManejo, "PMFIC", 1, null);

            if(lstLista!=null && !lstLista.isEmpty()){
                for (Anexo2Dto detalle : lstLista) {
                    setearRowsColspanData(detalle.getNumeroFaja(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getCodigo(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getNombreComun()+" "+detalle.getNombreEspecies(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getDap(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getAlturaComercial(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getCalidadFuste(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(convertDoubleFourDecimals(Double.parseDouble(detalle.getEste())), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(convertDoubleFourDecimals(Double.parseDouble(detalle.getNorte())), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getVolumen(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getCondicion(), 1, 1, table, Element.ALIGN_LEFT);
                }

            }
        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createAnexos5 "+e.getMessage());
        }
        
        document.add(table);
        Paragraph preface = new Paragraph();
        addEmptyLine(preface, 1);    
        document.add(preface);        
    }



    public void createAnexos6(Document document,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(95);
        try {

            setearRowsColspanStatic("Sector", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Área (ha)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Especie", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Producto", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("N° Total de individuos", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Individ./ha", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Unidad", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Cantidad", 1, 1, table, Element.ALIGN_LEFT);

            //anexo 6
            ResultEntity result = inventarioCensoForestalDetalleService.listarInventario(idPlanManejo, "TCENINVNM");

            if (result!=null && result.getIsSuccess() && result.getData()!=null) {
                List<InventarioCensoForestalEntity> listaInventario = (List<InventarioCensoForestalEntity>) result.getData();
                InventarioCensoForestalEntity inventario = new InventarioCensoForestalEntity();
                if (listaInventario!=null && !listaInventario.isEmpty() && listaInventario.get(0)!=null && listaInventario.get(0).getLista()!=null && !listaInventario.get(0).getLista().isEmpty()) {
                    inventario = listaInventario.get(0);

                    Map<Object, List<InventarioCensoForestalDetalleEntity>> itemsByTeam = new HashMap<Object, List<InventarioCensoForestalDetalleEntity>>();
                    itemsByTeam = inventario.getLista().stream().collect(Collectors.groupingBy(item -> item.getUnidadTrabajo()));

                    Double cantidad = 0.00;
                    Double numeroArbol = 0.00;
                    String nombreCientifico = "";
                    String productoTipo = "";
                    String unidadMedida = "";

                    for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry : itemsByTeam.entrySet()) {
                        setearRowsColspanData(entry.getKey().toString(), entry.getValue().size(), 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData("", entry.getValue().size(), 1, table, Element.ALIGN_CENTER);

                        Map<Object, List<InventarioCensoForestalDetalleEntity>> itemsByTeam2 = new HashMap<Object, List<InventarioCensoForestalDetalleEntity>>();
                        itemsByTeam2 = entry.getValue().stream().collect(Collectors.groupingBy(p -> p.getNombreCientifico() + p.getProductoTipo() + p.getUnidadMedida()));

                        for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry2 : itemsByTeam2.entrySet()) {
                            
                             cantidad = 0.00;
                             numeroArbol = 0.00;
                             nombreCientifico = "";
                             productoTipo = "";
                             unidadMedida = "";
                            
                                 for (InventarioCensoForestalDetalleEntity i : entry2.getValue()) {
                                    if (i.getCantidad() != null) {
                                        cantidad += i.getCantidad(); 
                                    }

                                    if (!i.getNumeroArbol().equals("")) {
                                        numeroArbol += Double.valueOf(i.getNumeroArbol());
                                    }
                                    nombreCientifico = i.getNombreCientifico();
                                    productoTipo = i.getProductoTipo();
                                    unidadMedida = i.getUnidadMedida();

                            }

                            setearRowsColspanData(nombreCientifico, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(productoTipo, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(convertDoubleNoDecimals(numeroArbol), 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData("", 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(unidadMedida, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(convertDoubleNoDecimals(cantidad), 1, 1, table, Element.ALIGN_CENTER);
                           
                        }
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createAnexos6 "+e.getMessage());
        }

        document.add(table);
        Paragraph preface = new Paragraph();
        addEmptyLine(preface, 1);    
        document.add(preface);

    }


    public void createAnexos7(Document document,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(95);
        try {

            setearRowsColspanStatic("Sector", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Área (ha)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Especie", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Producto", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("N° Total de individuos", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Individ./ha", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Unidad", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Cantidad", 1, 1, table, Element.ALIGN_LEFT);

            //anexo 7
            ResultEntity result = inventarioCensoForestalDetalleService.listarInventario(idPlanManejo, "TCENCENNM");

            if (result!=null && result.getIsSuccess() && result.getData()!=null) {
                List<InventarioCensoForestalEntity> listaInventario = (List<InventarioCensoForestalEntity>) result.getData();
                InventarioCensoForestalEntity inventario = new InventarioCensoForestalEntity();
                if (listaInventario!=null && !listaInventario.isEmpty() && listaInventario.get(0)!=null && listaInventario.get(0).getLista()!=null && !listaInventario.get(0).getLista().isEmpty()) {
                    inventario = listaInventario.get(0);

                    Map<Object, List<InventarioCensoForestalDetalleEntity>> itemsByTeam = new HashMap<Object, List<InventarioCensoForestalDetalleEntity>>();
                    itemsByTeam = inventario.getLista().stream().collect(Collectors.groupingBy(item -> item.getUnidadTrabajo()));

                    Double cantidad = 0.00;
                    Double numeroArbol = 0.00;
                    String nombreCientifico = "";
                    String productoTipo = "";
                    String unidadMedida = "";

                    for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry : itemsByTeam.entrySet()) {
                        setearRowsColspanData(entry.getKey().toString(), entry.getValue().size(), 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData("", entry.getValue().size(), 1, table, Element.ALIGN_CENTER);

                        Map<Object, List<InventarioCensoForestalDetalleEntity>> itemsByTeam2 = new HashMap<Object, List<InventarioCensoForestalDetalleEntity>>();
                        itemsByTeam2 = entry.getValue().stream().collect(Collectors.groupingBy(p -> p.getNombreCientifico() + p.getProductoTipo() + p.getUnidadMedida()));

                        for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry2 : itemsByTeam2.entrySet()) {

                            cantidad = 0.00;
                            numeroArbol = 0.00;
                            nombreCientifico = "";
                            productoTipo = "";
                            unidadMedida = "";

                            for (InventarioCensoForestalDetalleEntity i : entry2.getValue()) {
                                if (i.getCantidad() != null) {
                                    cantidad += i.getCantidad();
                                }

                                if (!i.getNumeroArbol().equals("")) {
                                    numeroArbol += Double.valueOf(i.getNumeroArbol());
                                }
                                nombreCientifico = i.getNombreCientifico();
                                productoTipo = i.getProductoTipo();
                                unidadMedida = i.getUnidadMedida();

                            }

                            setearRowsColspanData(nombreCientifico, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(productoTipo, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(convertDoubleNoDecimals(numeroArbol), 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData("", 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(unidadMedida, 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanData(convertDoubleNoDecimals(cantidad), 1, 1, table, Element.ALIGN_CENTER);

                        }
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createAnexos6 "+e.getMessage());
        }

        document.add(table);
        Paragraph preface = new Paragraph();
        addEmptyLine(preface, 1);
        document.add(preface);

//        PdfPTable table = new PdfPTable(7);
//        table.setWidthPercentage(95);
//
//        try {
//
//            setearRowsColspanStatic("N° faja", 2, 1, table, Element.ALIGN_LEFT);
//            setearRowsColspanStatic("N° Árbol o individuo", 2, 1, table, Element.ALIGN_LEFT);
//            setearRowsColspanStatic("Especie", 2, 1, table, Element.ALIGN_LEFT);
//            setearRowsColspanStatic("Coordenadas UTM", 1, 2, table, Element.ALIGN_LEFT);
//            setearRowsColspanStatic("C*", 2, 1, table, Element.ALIGN_LEFT);
//            setearRowsColspanStatic("Árbol o individuo Semillero", 2, 1, table, Element.ALIGN_LEFT);
//            setearRowsColspanStatic("E", 1, 1, table, Element.ALIGN_LEFT);
//            setearRowsColspanStatic("N", 1, 1, table, Element.ALIGN_LEFT);
//
//
//            //Anexo 7
//            List <Anexo2Dto> listaAnexo7=censoForestalRepository.ResultadosAnexo7NoMaderable(idPlanManejo,"PMFIC");
//
//
//            if (listaAnexo7!=null && !listaAnexo7.isEmpty()) {
//               for (Anexo2Dto element : listaAnexo7) {
//                    setearRowsColspanData(element.getNumeroFaja()!=null?element.getNumeroFaja():"", 1, 1, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData(element.getnArbol()!=null?element.getnArbol():"", 1, 1, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData(element.getNombreEspecies()!=null?element.getNombreEspecies():"", 1, 1, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData(element.getEste()==null?"":element.getEste(), 1, 1, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData(element.getNorte()==null?"":element.getNorte(), 1, 1, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData(element.getC()==null?"":element.getC(), 1, 1, table, Element.ALIGN_LEFT);
//                    setearRowsColspanData(element.getCategoria()==null?"":element.getCategoria(), 1, 1, table, Element.ALIGN_LEFT);
//               }
//            }
//
//
//
//        } catch (Exception e) {
//            log.error("ArchivoPDFPMFICServiceImpl - createAnexos7 "+e.getMessage());
//        }
//
//        document.add(table);
//        Paragraph preface = new Paragraph();
//        addEmptyLine(preface, 1);
//        document.add(preface);
    }


    public void createAnexos8(Document document,Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(95);

        try {
            float[] columnWidths = new float[]{0.5f, 3f, 3f, 3f};
            table.setWidths(columnWidths);

            setearRowsColspanStatic("Nro.", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Nombre científico", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Nombre común", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Nombre nativo", 1, 1, table, Element.ALIGN_LEFT);

            //Anexo 8
            List <ListaEspecieDto> listaAnexo8=censoForestalRepository.ListaEspeciesInventariadasMaderables(idPlanManejo, "PMFIC");

            if(listaAnexo8!=null && !listaAnexo8.isEmpty()){
                Integer index = 1;
                for (ListaEspecieDto detalle : listaAnexo8) {
                    setearRowsColspanData(index.toString(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getTextNombreCientifico(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getTextNombreComun(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getNombreNativo(), 1, 1, table, Element.ALIGN_LEFT);

                    index++;
                }
            }
            

        } catch (Exception e) {
            log.error("ArchivoPDFPMFICServiceImpl - createAnexos8 "+e.getMessage());
        }

        document.add(table);
        Paragraph preface = new Paragraph();
        addEmptyLine(preface, 1);    
        document.add(preface);
        
    }

    private InputStream analisisByIdArchivo(Integer idArchivo) throws Exception {
        InputStream inputStream = null;
        Image imagen= null;
        ArchivoEntity fileArchivoAdjunto = new ArchivoEntity();
        try {
            ResultClassEntity<ArchivoEntity> file = archivoRepository.obtenerArchivo(idArchivo);
            inputStream = new ByteArrayInputStream(fileArchivoAdjunto.getFile());
        } catch (Exception e) {
            log.error("ArchivoPDFDEMAServiceImpl - analisisAnexo"+e.getMessage());
            e.printStackTrace();
        }
        return inputStream;
    }

    private InputStream analisisAnexo(Integer idPlanManejo, String idTipoDocumento) throws Exception {
        InputStream inputStream = null;
        Image imagen= null;
        PlanManejoArchivoEntity archivoAdjunto = new PlanManejoArchivoEntity();
        ArchivoEntity fileArchivoAdjunto = new ArchivoEntity();
        try {
            PlanManejoArchivoEntity e = new PlanManejoArchivoEntity();
            e.setIdPlanManejo(idPlanManejo);
            e.setCodigoProceso("PMFIC");
            e.setIdTipoDocumento(idTipoDocumento);
            ResultClassEntity result = this.planManejoRepository.ListarPorFiltroPlanManejoArchivo(e);
            //ResultClassEntity<List<PlanManejoArchivoDto>> result = this.planManejoService.listarPlanManejoListar(idPlanManejo, null, idTipoDocumento, "PMFIC2", null);

            List<PlanManejoArchivoEntity> items = new ArrayList<>();
            //List<PlanManejoArchivoDto> items = new ArrayList<>();


            if(result!=null && result.getSuccess() && result.getData()!=null){
                items = (List<PlanManejoArchivoEntity>) result.getData();
                //items = (List<PlanManejoArchivoDto>) result.getData();
                if(!items.isEmpty()){
                    items = items.stream().filter(x->x.getIdTipoDocumento().equals(idTipoDocumento)).collect(Collectors.toList());
                    for (PlanManejoArchivoEntity element : items) {
                        log.info("ITEMS archivo: {}",element.getIdArchivo());
                        log.info("element archivo: {}",element.toString());
                        //for (PlanManejoArchivoDto element : items) {
                        ResultClassEntity<ArchivoEntity> file = archivoRepository.obtenerArchivo(element.getIdArchivo());

                        if (file.getSuccess()) {
                                fileArchivoAdjunto = file.getData();
                            //log.info("fileArchivoAdjunto archivo: {}",fileArchivoAdjunto.toString());
                                archivoAdjunto = element;
                                if(!archivoAdjunto.getExtension().equals(".pdf")){
                                    imagen = Image.getInstance(file.getData().getFile());
                                    imagen.scaleAbsolute(350f, 350f);
                                    imagen.setAlignment(Image.MIDDLE);
                                }
                        }
                    }

                    if (archivoAdjunto!=null) {

                        if (archivoAdjunto.getNombre()!=null &&
                                archivoAdjunto.getExtension().equals(".pdf")) {

                            inputStream = new ByteArrayInputStream(fileArchivoAdjunto.getFile());
                        }else{

                            Document documentSec14 = new Document(PageSize.A4,40,40,40,40);
                            documentSec14.setMargins(60, 60, 40, 40);
                            Rectangle rectangle = new Rectangle(842.0F,595.0F);
                            rectangle = new Rectangle(842.0F,595.0F);
                            documentSec14.setPageSize(rectangle);

                            File sec14 = File.createTempFile("sec14img", ".pdf");
                            FileOutputStream os14 = new FileOutputStream(sec14);

                            PdfWriter writerSec14 = PdfWriter.getInstance(documentSec14, os14);

                            documentSec14.open();

                            imagen = Image.getInstance(fileArchivoAdjunto.getFile());
                            imagen.scaleAbsolute(350f, 350f);
                            imagen.setAlignment(Image.MIDDLE);
                            documentSec14.add(imagen);


                            documentSec14.close();

                            os14.flush();
                            os14.close();


                            byte[] fileContentSec14 = Files.readAllBytes(sec14.toPath());
                            InputStream isSec14 = new ByteArrayInputStream(fileContentSec14);

                            return isSec14;
                        }

                    }


                }
            }


        } catch (Exception e) {
            log.error("ArchivoPDFDEMAServiceImpl - analisisAnexo"+e.getMessage());
            e.printStackTrace();
        }

        return inputStream;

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


    public static String toString(Object o) {
        if (o == null) {
            return "";
        }
        return o.toString();
    }

    public  String redondearDecimales(double valorInicial, int numeroDecimales) {
        double parteEntera, resultado;
        BigDecimal number = new BigDecimal(valorInicial);
        long iPart = number.longValue();
        BigDecimal fraccion = number.remainder(BigDecimal.ONE);

        System.out.println("Integer part = " + iPart);
        System.out.println("Fractional part = " + fraccion);
        resultado = valorInicial;
        parteEntera = Math.floor(resultado);
        resultado=(resultado-parteEntera)*Math.pow(10, numeroDecimales);
        resultado=Math.round(resultado);
        if(resultado>0){
            resultado=(resultado/Math.pow(10, numeroDecimales))+parteEntera;
            return String.valueOf(resultado);
        }else{
            return String.valueOf(iPart);
        }
    }

    private static void setearRowsColspanStatic(String dato, Integer row, Integer colum, PdfPTable table, Integer alignHorizontal) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido2));
        Color colorBody = new Color(242, 242, 242);

        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setHorizontalAlignment(alignHorizontal);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearRowsColspanStatic2(String dato, Integer row, Integer colum, PdfPTable table, Integer alignHorizontal) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido2));
        Color colorBody = new Color(242, 242, 242);

        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setHorizontalAlignment(alignHorizontal);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearRowsColspanData(String dato, Integer row, Integer colum, PdfPTable table, Integer alignHorizontal) {
        
        dato = dato != null ? dato : "";
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido2));

        c.setPadding(5);
        c.setHorizontalAlignment(alignHorizontal);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearRowsColspanDataZ(ZapfDingbatsList dato, Integer row, Integer colum, PdfPTable table, Integer alignHorizontal) {
        
        PdfPCell c = new PdfPCell();
        c.addElement(dato);     

        c.setPadding(5);
        c.setHorizontalAlignment(alignHorizontal);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private Double convertirObjectToDouble(Object data){
        Double d = 0.00;
        try {
             d = Double.parseDouble(data.toString());
             return d;
        } catch (Exception e) {            
        }


        try {
            d = (double) (int) data;
        } catch (Exception e) {
        }


        return d;
    }

       private String convertDoubleToFourDecimalsSm(Double d){

        String data = "";
        if (d!=null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.0000");
            data = formatter.format(d);
        }
        return data;
    }

    private static void addEmptyLine(Paragraph paragraph, int number) {
        try {
            
            for (int i = 0; i < number; i++) {
                paragraph.add(new Paragraph(" "));
            }
         

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - addEmptyLine");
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
            log.error("ArchivoPGMFServiceImpl - createSubTitulo2 "+e.getMessage());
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
            log.error("ArchivoPDFPGMFAServiceImpl - createSubTitulo "+e.getMessage());
            e.printStackTrace();
        }
    }

    private static void setearBodyDataTitleborder(String dato, Integer row, Integer colum, PdfPTable table) {
        Font subTituloTabla = new Font(Font.HELVETICA, 9f, Font.COURIER);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTituloTabla));
        c.setRowspan(row);
        c.setColspan(colum);
        c.setPadding(5);
        c.setBorder(0);
        c.setMinimumHeight(22);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(c);
    }

    private String convertBigDecimalToFourDecimalsSm(BigDecimal d){

        String data = "";
        if (d!=null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.0000");

            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data  = formatter.format(d);
        }
        return data;
    }

    private String convertDoubleFourDecimals(Double d){
        String data = "";
        if(d!=null){
            data = String.format("%.4f", d);
        }
        return data;
    }
    
    private String convertBigDecimalTwoDecimalsSm(BigDecimal d){

        String data = "";
        if (d!=null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.00");

            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data  = formatter.format(d);
        }
        return data;
    } 

     private String convertDoubleToTwoDecimals(Double d){

        String data = "";
        if (d!=null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.2f", d).toString();
        }
        return data;
    }

    private Double sumaAreaGeometria(List<PlanManejoGeometriaEspacialResponse> lista){
        Double sumaTotalAreaHa = 0.0;
       for (PlanManejoGeometriaEspacialResponse e : lista) {
            if (e.getAreaHa()!=null) {
                sumaTotalAreaHa += e.getAreaHa();
            }
           
       }
       return sumaTotalAreaHa;
   }


   private String obtenerRios(List<HidrografiaEntity> rio, Integer idRios){
        String data ="";

        if (rio!=null  && !rio.isEmpty() && idRios!=null ) {
            List<HidrografiaEntity> d = rio.stream()
            .filter(c -> c.getIdHidrografia()!=null && c.getIdHidrografia().equals(idRios))
            .collect(Collectors.toList());
    
            if (d!=null && !d.isEmpty()) {
                data = d.get(0).getDescripcion();
            }
        }

        return data;
    }

    private String convertirNumerosRomanos(Integer numero){
        Integer i, miles, centenas, decenas, unidades;
      String romano = "";
     //obtenemos cada cifra del número
      miles = numero / 1000;
      centenas = numero / 100 % 10;
      decenas = numero / 10 % 10;
      unidades = numero % 10;
 
     //millar
      for (i = 1; i <= miles; i++) {
             romano = romano + "M";
      }
 
     //centenas
      if (centenas == 9) {
          romano = romano + "CM";
      } else if (centenas >= 5) {
                     romano = romano + "D";
                     for (i = 6; i <= centenas; i++) {
                            romano = romano + "C";
                     }
      } else if (centenas == 4) {
                      romano = romano + "CD";
      } else {
                  for (i = 1; i <= centenas; i++) {
                         romano = romano + "C";
                  }
      }
 
     //decenas
      if (decenas == 9) {
           romano = romano + "XC";
      } else if (decenas >= 5) {
                      romano = romano + "L";
                      for (i = 6; i <= decenas; i++) {
                            romano = romano + "X";
                      }
      } else if (decenas == 4) {
                      romano = romano + "XL";
      } else {
                    for (i = 1; i <= decenas; i++) {
                           romano = romano + "X";
                    }
      }
 
     //unidades
      if (unidades == 9) {
           romano = romano + "IX";
      } else if (unidades >= 5) {
                      romano = romano + "V";
                      for (i = 6; i <= unidades; i++) {
                             romano = romano + "I";
                      }
      } else if (unidades == 4) {
                      romano = romano + "IV";
      } else {
                  for (i = 1; i <= unidades; i++) {
                         romano = romano + "I";
                  }
      }
      return romano;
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
            log.error("ArchivoPDFPGMFAServiceImpl - createSubSubTitulo "+e.getMessage());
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
            log.error("ArchivoPDFPGMFAServiceImpl - createDescripcionSubTitulo "+e.getMessage());
            e.printStackTrace();
        }
    }

    private String convertBigDecimalToFourDecimals(BigDecimal d){

        String data = "";
        if (d!=null) {
            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data  = d.toString();
        }
        return data;
    }

    private String convertBigDecimalToThreeDecimalsSm(BigDecimal d){

        String data = "";
        if (d!=null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.000");

            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data  = formatter.format(d);
        }
        return data;
    }
   
    private String convertDoubleToThreeDecimalsSm(Double d){

        String data = "";
        if (d!=null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.000");
            data = formatter.format(d);
        }
        return data;
    }

    private String convertBigDecimalToThreeDecimals(BigDecimal d){

        String data = "";
        if (d!=null) {
            d = d.setScale(3, BigDecimal.ROUND_HALF_EVEN);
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

    private String convertDoubleNoDecimals(Double d){

        String data = "";
        if (d!=null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.0f", d).toString();
        }
        return data;
    }

    private String convertDoubleToFourDecimals(Double d){

        String data = "";
        if (d!=null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.4f", d).toString();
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

    private static void setearBodyStatic(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        Color colorBody = new Color(242, 242, 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearBodyStatic2(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido3));
        Color colorBody = new Color(242, 242, 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearBodyData(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        c.setColspan(colum);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearBodyData2(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido3));
        c.setColspan(colum);
        c.setPadding(5);
        c.setMinimumHeight(20);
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
            log.error("ArchivoPGMFServiceImpl - getRespuestaImpactAmb "+e.getMessage());
            data = "";
        }
        return data;
    }

    private Double sumarColumna(List<RentabilidadManejoForestalDto> listaFlujoCaja, int columna) {
        BigDecimal bd = BigDecimal.ZERO;
        for (RentabilidadManejoForestalDto e : listaFlujoCaja) {
            for (RentabilidadManejoForestalDetalleEntity el : e.getListRentabilidadManejoForestalDetalle()) {
                if (el.getAnio().equals(columna)) {
                    BigDecimal b = new BigDecimal(el.getMonto(), MathContext.DECIMAL64);
                    bd = bd.add(b);
                }
            }
        }

        return bd.doubleValue();
    }

    private String obtenerCuenca(CuencaSubCuencaDto cuenca, String idCuenca){
        String data ="";

        if (cuenca!=null && cuenca.getData()!=null && !cuenca.getData().isEmpty() && idCuenca!=null ) {
            List<CuencaSubCuencaDto.Data> d = cuenca.getData().stream()
                    .filter(c -> c.getIdCuenca()!=null && c.getIdCuenca().equals(Integer.parseInt(idCuenca)))
                    .collect(Collectors.toList());

            if (d!=null && !d.isEmpty()) {
                data = d.get(0).getCuenca();
            }
        }

        return data;
    }

    private String obtenerSubCuenca(CuencaSubCuencaDto cuenca, String idSubcuenca){
        String data ="";

        if (cuenca!=null && cuenca.getData()!=null && !cuenca.getData().isEmpty() && idSubcuenca!=null) {
            List<CuencaSubCuencaDto.Data> d = cuenca.getData().stream()
                    .filter(c -> c.getIdSubCuenca()!=null && c.getIdSubCuenca().equals(Integer.parseInt(idSubcuenca)))
                    .collect(Collectors.toList());

            if (d!=null && !d.isEmpty()) {
                data = d.get(0).getSubCuenca();
            }
        }

        return data;
    }
}
