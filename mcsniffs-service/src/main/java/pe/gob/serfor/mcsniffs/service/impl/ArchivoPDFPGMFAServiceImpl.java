package pe.gob.serfor.mcsniffs.service.impl;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.MathContext;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.apache.commons.lang3.SerializationUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import com.google.gson.Gson;

import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalQueryRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioForestalResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeResponse;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Parametro.*;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.EspecieFaunaEntity;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.EspecieFaunaRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.CondicionMinima.ConsultaInfractorDto;
import pe.gob.serfor.mcsniffs.entity.Dto.CondicionMinima.ConsultarRegenteDto;
import pe.gob.serfor.mcsniffs.entity.Dto.CoreCentral.CuencaSubCuencaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Generico.ParametroDto;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioEspecieDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioForestalAnexo3DTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioForestalAnexo3DetalleDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.PotencialMaderableValoresPromedioDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.PotencialMaderableValoresPromedioDetalleDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.ResultadoInventarioAnexo3DTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.ResumenPotencialMaderableDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.N313_HU03.InfBasicaAereaDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Objetivo.ObjetivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoDivAdminDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaDivisionAdmResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaTipoBosqueDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.ProteccionBosque.ProteccionBosqueImpactoActividadDto;
import pe.gob.serfor.mcsniffs.entity.Dto.ProteccionBosque.ProteccionBosqueImpactoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteAreaResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenComercialPromedioCabeceraDto;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenComercialPromedioDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenComercialPromedioEspecieDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalEntity;
import pe.gob.serfor.mcsniffs.repository.ActividadSilviculturalRepository;
import pe.gob.serfor.mcsniffs.repository.ArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.CapacitacionRepository;
import pe.gob.serfor.mcsniffs.repository.CronogramaActividesRepository;
import pe.gob.serfor.mcsniffs.repository.GenericoRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionBasicaRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralDemaRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralRepository;
import pe.gob.serfor.mcsniffs.repository.ManejoBosqueRepository;
import pe.gob.serfor.mcsniffs.repository.MonitoreoRepository;
import pe.gob.serfor.mcsniffs.repository.OrdenamientoProteccionRepository;
import pe.gob.serfor.mcsniffs.repository.ParametroRepository;
import pe.gob.serfor.mcsniffs.repository.ParticipacionComunalRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoGeometriaRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoRepository;
import pe.gob.serfor.mcsniffs.repository.PotencialProduccionForestalRepository;
import pe.gob.serfor.mcsniffs.repository.ProteccionBosqueRepository;
import pe.gob.serfor.mcsniffs.repository.RentabilidadManejoForestalRepository;
import pe.gob.serfor.mcsniffs.service.ArchivoPDFPGMFAService;
import pe.gob.serfor.mcsniffs.service.CensoForestalDetalleService;
import pe.gob.serfor.mcsniffs.service.InformacionBasicaService;
import pe.gob.serfor.mcsniffs.service.InventarioCensoForestalDetalleService;
import pe.gob.serfor.mcsniffs.service.ManejoBosqueService;
import pe.gob.serfor.mcsniffs.service.ObjetivoManejoService;
import pe.gob.serfor.mcsniffs.service.PlanManejoService;
import pe.gob.serfor.mcsniffs.service.ServicioExternoService;
import pe.gob.serfor.mcsniffs.service.TituloHabilitantePersonaService;
import pe.gob.serfor.mcsniffs.service.client.CoreCentralFeignPideApi;
import pe.gob.serfor.mcsniffs.service.client.FeignPideApi;
import pe.gob.serfor.mcsniffs.service.planmanejo.InventarioCensoForestalService;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoGeometriaService;
import pe.gob.serfor.mcsniffs.service.util.DocUtil;

@Service("ArchivoPDFPGMFAService")
public class ArchivoPDFPGMFAServiceImpl extends BaseService implements ArchivoPDFPGMFAService {

    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ArchivoPDFPGMFAServiceImpl.class);

    @Autowired
    private InformacionGeneralDemaRepository infoGeneralDemaRepo;

    @Autowired
    private ObjetivoManejoService objetivoservice;

    @Autowired
    private InformacionBasicaRepository informacionBasicaRepository;

    @Autowired
    private OrdenamientoProteccionRepository ordenamientoRepo;

    @Autowired
    private ManejoBosqueRepository manejoBosqueRepository;

    @Autowired
    private PotencialProduccionForestalRepository potencialProduccionForestalRepository;

    @Autowired
    private ProteccionBosqueRepository proteccionBosqueRespository;

    @Autowired
    private MonitoreoRepository monitoreoRepository;

    @Autowired
    private ParticipacionComunalRepository participacionComunalRepository;

    @Autowired
    private CapacitacionRepository capacitacionRepository;

    @Autowired
    private ActividadSilviculturalRepository actividadSilviculturalRepository;

    @Autowired
    private RentabilidadManejoForestalRepository rentabilidadManejoForestalRepository;

    @Autowired
    private CronogramaActividesRepository cronograma;

    @Autowired
    private PlanManejoRepository planManejoRepository;


    @Autowired
    private ParametroRepository parametroValorRepository;

    @Autowired
    private CoreCentralFeignPideApi coreCentralFeignPideApi;

    @Autowired
    private FeignPideApi feignPideApi;

    @Autowired
    private InventarioCensoForestalDetalleService inventarioCensoForestalDetalleService;

    @Autowired
    private PlanManejoGeometriaRepository planManejoGeometriaRepository;

    @Autowired
    private pe.gob.serfor.mcsniffs.repository.planmanejo.PlanManejoGeometriaRepository repositorioPlanManejoGeometria;

    @Autowired
    private GenericoRepository genericoRepository;

    @Autowired
    private PlanManejoGeometriaService planManejoGeometriaService;

    @Autowired
    private InformacionGeneralRepository infoGeneralRepo;

    @Autowired
    private PlanManejoService planManejoService;

    @Autowired
    private pe.gob.serfor.mcsniffs.service.titulohabilitante.TituloHabilitanteService tituloHabilitanteService;

    @Autowired
    private InventarioCensoForestalService inventarioCensoForestalService;

    @Autowired
    private TituloHabilitantePersonaService tituloHabilitantePersonaService;

    @Autowired
    private ManejoBosqueService manejoBosqueService;

    @Autowired
    private ArchivoRepository archivoRepository;

    @Autowired
    private InformacionBasicaService informacionBasicaService;

    @Autowired
    private CensoForestalDetalleService censoForestalDetalleService;

    @Value("${spring.urlMcsniffsCoreCentral}")
    private String urlCoreCentral;

    @Autowired
    private ServicioExternoService serExt;

    SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
    NumberFormat nf = new DecimalFormat("##.####");
    Font titulo = new Font(Font.HELVETICA, 12f, Font.BOLD);
    Font subTitulo = new Font(Font.HELVETICA, 10f, Font.BOLD);
    static Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);
    Font cabecera = new Font(Font.HELVETICA, 9f, Font.BOLD);
    Font subTituloTabla = new Font(Font.HELVETICA, 9f, Font.COURIER);
    Font subTitulo2 = new Font(Font.HELVETICA, 10f, Font.COURIER);
    Font letraPeque = new Font(Font.HELVETICA, 6f, Font.COURIER);
    Font normal = new Font(Font.HELVETICA, 10f);
    static Font contenido5f = new Font(Font.HELVETICA, 5f, Font.COURIER);

    private double totalVolumenMaderable;
    private double areaGeometria = 0.00;

    private XWPFDocument getDoc(String nameFile) throws NullPointerException, IOException {
        InputStream file = getClass().getClassLoader().getResourceAsStream(nameFile);
        return new XWPFDocument(file);
    }

    /**
     * @autor: Rafael Azaña [19-02-2022]
     * @modificado:
     * @descripción: {Ejemplo de uso PDF con Apache POI}
     */

    @Override
    public ByteArrayResource consolidadoPGMFA_PDF(Integer idPlanManejo, String token) throws Exception {
        File archivo = File.createTempFile("consolidadoPGMFA", ".pdf");
        FileOutputStream os = new FileOutputStream(archivo);
        return createPdfPGMFA(os, idPlanManejo, token, archivo);
    }

    public PdfPTable createCodigoPlanManejo(PdfWriter writer, Integer idPlanManejo, String token) throws Exception {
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

    public ByteArrayResource createPdfPGMFA(FileOutputStream os, Integer idPlanManejo, String token, File archivo) {
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        document.setMargins(60, 60, 40, 40);

        Document documentSec12 = new Document(PageSize.A4, 40, 40, 40, 40);
        documentSec12.setMargins(60, 60, 40, 40);
        Rectangle rectangle12 = new Rectangle(842.0F, 595.0F);
        rectangle12 = new Rectangle(842.0F, 595.0F);
        documentSec12.setPageSize(rectangle12);

        Document documentSec14 = new Document(PageSize.A4, 40, 40, 40, 40);
        documentSec14.setMargins(60, 60, 40, 40);
        Rectangle rectangle = new Rectangle(842.0F, 595.0F);
        rectangle = new Rectangle(842.0F, 595.0F);
        documentSec14.setPageSize(rectangle);

        try {
            String cabeceraPagina = "";
            String piePagina = "";
            PlanManejoEstadoEntity param = new PlanManejoEstadoEntity();
            param.setIdPlanManejo(idPlanManejo);
            param.setCodigoProceso("PGMFA");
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

            InputStream inputStreamCaratula = obtenerArchivoporCodigo(idPlanManejo, "PGMFACONSCAR");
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

            archivo = File.createTempFile("ConsolidadoPGMFA", ".pdf");
            os = new FileOutputStream(archivo);

            PdfWriter writer = PdfWriter.getInstance(document, os);
            PdfPTable tableGlobal = null;
            Paragraph preface = new Paragraph();
            document.setHeader(header);
            document.setFooter(footer);
            document.open();

            preface = new Paragraph(
                    "FORMATO DEL PLAN GENERAL DE MANEJO FORESTAL  (PGMF) EN BOSQUES DE COMUNIDADES NATIVAS Y/O CAMPESINAS CON FINES DE COMERCIALIZACIÓN A ALTA ESCALA",
                    titulo);
            preface.setAlignment(Element.ALIGN_CENTER);
            document.add(new Paragraph(preface));
            document.add(new Paragraph("\r\n\r\n"));

            createTitulo(document, "1.", "RESUMEN EJECUTIVO");
            PdfPTable table = createTableInformacionGeneral(writer, idPlanManejo, token);
            document.add(table);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo(document, "2.", "OBJETIVOS DEL MANEJO");
            createSubTitulo(document, "2.1", "Objetivo General");
            PdfPTable table2 = createObjetivoGeneral(writer, idPlanManejo);
            document.add(table2);

            document.add(new Paragraph("\r\n"));
            preface = new Paragraph();
            createSubTitulo(document, "2.2", "Objetivos Específicos:");
            PdfPTable table3 = createObjetivoEspecifico(writer, idPlanManejo);
            document.add(table3);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo(document, "3.", "DURACIÓN Y REVISIÓN DEL PLAN");
            createSubTitulo(document, "3.1", "Duración del Plan");
            PdfPTable table4 = createDuracion(writer, idPlanManejo);
            document.add(table4);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo(document, "4.", "INFORMACIÓN BÁSICA DEL ÁREA DE MANEJO");
            createSubTitulo(document, "4.1", "Acreditación del Territorio Comunal");
            tableGlobal = createInfBasicaAcreditacion(writer, idPlanManejo);
            document.add(tableGlobal);

            createSubTitulo(document, "4.2", "Ubicación Política");
            tableGlobal = createInfoAreaUbiPoliticaPGMFA(writer, idPlanManejo, token);
            document.add(tableGlobal);

            createSubTitulo(document, "4.3", "Coordenadas UTM del Área a manejar");
            createSubSubTitulo(document, "4.3.1", "Área de Manejo Continua");
            tableGlobal = createInfoAreaCoordenadasUTMNativaPGMFA(writer, idPlanManejo);
            document.add(tableGlobal);

            createSubTitulo(document, "4.4", "Accesibilidad");
            tableGlobal = createInfoAreaAccesibilidad1PGMFA_1(writer, idPlanManejo);
            document.add(tableGlobal);
            createDescripcionSubTitulo2(document,
                    "a) Rutas o vías de acceso terrestre (T) o fluvial (F) al área de manejo forestal");
            tableGlobal = createInfoAreaAccesibilidad1PGMFA(writer, idPlanManejo);
            document.add(tableGlobal);
            createDescripcionSubTitulo2(document,
                    "b) Indicar si es necesaria la construcción de caminos de acceso para conectar el o las área(s) de manejo forestal con los sistemas fluviales o terrestres");
            tableGlobal = createInfoAreaAccesibilidad2PGMFA(writer, idPlanManejo);
            document.add(tableGlobal);

            createSubTitulo(document, "4.5", "Aspectos Físicos");
            createSubSubTitulo(document, "4.5.1", "Hidrografía");
            tableGlobal = createInfoAreaHidrografia(writer, idPlanManejo);
            document.add(tableGlobal);
            createSubSubTitulo(document, "4.5.2", "Fisiografía");
            tableGlobal = createInfoAreaFisiografia(writer, idPlanManejo);
            document.add(tableGlobal);

            createSubTitulo(document, "4.6", "Aspectos Biológicos");
            createSubSubTitulo(document, "4.6.1", "Fauna Silvestre");
            createDescripcionSubTitulo2(document,
                    "Metodología empleada para la identificación de las especies de fauna silvestre");
            tableGlobal = createInfoAreaFaunaPGMFA_0(writer, idPlanManejo);
            document.add(tableGlobal);
            createDescripcionSubTitulo2(document, "Nuevas Especies");
            tableGlobal = createInfoAreaFaunaPGMFA_1(writer, idPlanManejo);
            document.add(tableGlobal);
            createDescripcionSubTitulo2(document, "Fauna Silvestre");
            tableGlobal = createInfoAreaFaunaPGMFA_2(writer, idPlanManejo, token);
            document.add(tableGlobal);
            createSubSubTitulo(document, "4.6.2", "Cuadro de Tipo de bosque");
            tableGlobal = createInfoAreaTipoBosquePGMFA(writer, idPlanManejo);
            document.add(tableGlobal);
            createSubSubTitulo(document, "4.6.3", "Características del Inventario Forestal");
            tableGlobal = createCaractInventarioForestalPGMFA(writer, idPlanManejo);
            document.add(tableGlobal);

            createSubTitulo(document, "4.7", "Aspectos Socioeconómicos");
            createSubSubTitulo(document, "4.7.1", "Caracterización de la comunidad");
            tableGlobal = createInfoAreCaracComunidadCabecera(writer, idPlanManejo);
            document.add(tableGlobal);
            document.add(new Paragraph("\r\n"));
            tableGlobal = createInfoAreCaracComunidad(writer, idPlanManejo);
            document.add(tableGlobal);
            createSubSubTitulo(document, "4.7.2", "Infraestructura de servicios");
            tableGlobal = createInfoAreInfraEstructurasPGMFA(writer, idPlanManejo);
            document.add(tableGlobal);
            createSubSubTitulo(document, "4.7.3", "Antecedentes de uso del bosque e identificación de conflictos");
            createDescripcionSubTitulo2(document, "a) Antecedentes de uso");
            tableGlobal = createInfoAreAnteUsoPGMFA(writer, idPlanManejo);
            document.add(tableGlobal);
            createDescripcionSubTitulo2(document, "b) Identificación de conflictos de uso de los recursos forestales");
            tableGlobal = createInfoAreConflictoPGMFA(writer, idPlanManejo);
            document.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo(document, "5.", "ORDENAMIENTO DEL ÁREA DE MANEJO");
            //createDescripcionSubTitulo2(document, "");
            tableGlobal = createOrdenamientoInternoPGMFA(writer, idPlanManejo);
            document.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo(document, "6.", "POTENCIAL DE PRODUCCIÓN DEL RECURSO FORESTAL");
            createDescripcionSubTitulo2(document,
                    "6.a Cuadro de Resultados de Inventario de Especies Maderables por Muestreo");
            tableGlobal = createPotencialProduccionA(writer, idPlanManejo);
            document.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createDescripcionSubTitulo2(document, "6.b Cuadro de Resultados de Inventario de Fustales");
            tableGlobal = createPotencialProduccionB(writer, idPlanManejo);
            document.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo(document, "7.", "MANEJO DEL BOSQUE");
            createSubTitulo(document, "7.1", "Actividades Principales según Ordenamiento");
            createManejoBosqueActiPrOrd(document, idPlanManejo);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createSubTitulo(document, "7.2", "Aprovechamiento");
            createSubSubTitulo(document, "7.2.1", "Método de Aprovechamiento");
            tableGlobal = createMetodoAprovechamientoPGMFA(writer, idPlanManejo);
            document.add(tableGlobal);

            createSubSubTitulo(document, "7.2.2", "Infraestructura para Aprovechamiento y Transporte");
            tableGlobal = createSistemaTransportePGMFA_722(writer, idPlanManejo);
            document.add(tableGlobal);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            tableGlobal = createMedioTransportePGMFA_722(writer, idPlanManejo);
            document.add(tableGlobal);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createDescripcionSubTitulo(document, "Red de Caminos de Acceso y Principales a Construir");
            tableGlobal = createRedCaminosPGMFA_722(writer, idPlanManejo);
            document.add(tableGlobal);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createDescripcionSubTitulo(document, "Especificaciones sobre los Caminos");
            tableGlobal = createEspecificacionesCaminosPGMFA_722(writer, idPlanManejo);
            document.add(tableGlobal);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createDescripcionSubTitulo(document, "Construcción de caminos principales");
            createDescripcionSubTitulo(document,
                    "Para la construcción de caminos principales, secundarios y patios de trozas se deberá tomar en cuenta las especificaciones que se señalan en el cuadro a continuación:");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            tableGlobal = createConstruccionCaminosPGMFA_722(writer, idPlanManejo);
            document.add(tableGlobal);

            createSubSubTitulo(document, "7.2.3", "Operaciones de Corta y Arrastre");
            createDescripcionSubTitulo(document,
                    "Cuadro de requerimientos de mano de obra y equipos para la corta y el arrastre");
            tableGlobal = createOperacionesCortaArrastrePGMFA_723(writer, idPlanManejo);
            document.add(tableGlobal);

            createSubTitulo(document, "7.3", "Especies a Proteger");
            createDescripcionSubTitulo(document, "Fauna");
            tableGlobal = createEspecieProtegerFauna(writer, idPlanManejo);
            document.add(tableGlobal);

            createSubTitulo(document, "7.4", "Tratamiento Silvicultural");
            createDescripcionSubTitulo(document, "Tratamientos Previstos a Aplicar");
            tableGlobal = createTratamientoSilviculturalPrevistoPGMFA_74(writer, idPlanManejo);
            document.add(tableGlobal);
            createDescripcionSubTitulo(document, "Reforestación");
            tableGlobal = createTratamientoSilviculturalReforestacionPGMFA_74(writer, idPlanManejo);
            document.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo(document, "8.", "PROTECCIÓN DEL BOSQUE");
            createSubTitulo(document, "8.1", "Demarcación y Mantenimiento de Linderos");
            tableGlobal = createProteccionBosquePGMFA1(writer, idPlanManejo);
            document.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createSubTitulo(document, "8.2", "Evaluación de impacto ambiental");
            createSubSubTitulo(document, "8.2.1", "Análisis de Impacto Ambiental");
            tableGlobal = createProteccionBosquePGMFA2(writer, idPlanManejo);
            document.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createSubSubTitulo(document, "8.2.2", "Análisis de Impacto Ambiental");
            createDescripcionSubTitulo2(document, "Programa Preventivo Corrector");
            tableGlobal = createProteccionBosquePGMFA3(writer, idPlanManejo);
            document.add(tableGlobal);

            createDescripcionSubTitulo2(document, "Programa de Vigilancia y Seguimiento");
            tableGlobal = createProteccionBosquePGMFA4(writer, idPlanManejo);
            document.add(tableGlobal);

            createDescripcionSubTitulo2(document, "Programas de Contingencias Ambientales");
            tableGlobal = createProteccionBosquePGMFA5(writer, idPlanManejo);
            document.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo(document, "9.", "MONITOREO");
            tableGlobal = createMonitoreoPGMFA(writer, idPlanManejo);
            document.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo2(document, "10.", "PARTICIPACIÓN COMUNAL");
            tableGlobal = createParticipacionComunalPGMFA(writer, idPlanManejo);
            document.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo2(document, "11.", "CAPACITACIÓN");
            createDescripcionSubTitulo2(document, "Cuadro de Actividades de Capacitación");
            tableGlobal = createCapacitacionPGMFA(writer, idPlanManejo);
            document.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);
            createTitulo2(document, "12.", "ORGANIZACIÓN PARA EL DESARROLLO DE LA ACTIVIDAD");
            /* fin sec12 */

            document.close();
            os.flush();
            os.close();

            byte[] fileContent = Files.readAllBytes(archivo.toPath());
            InputStream is = new ByteArrayInputStream(fileContent);

            list.add(is);

            InputStream inputStreamOne = analisisImpactoAmbientalTab12_1(idPlanManejo);
            if (inputStreamOne != null) {
                list.add(inputStreamOne);
            }

            File sec12 = File.createTempFile("sec12", ".pdf");
            FileOutputStream os12 = new FileOutputStream(sec12);

            PdfWriter writerSec12 = PdfWriter.getInstance(documentSec12, os12);
            documentSec12.open();

            tableGlobal = createActividadSilviculturalOrganizPGMFA(writerSec12, idPlanManejo);
            documentSec12.add(tableGlobal);

            Rectangle two = new Rectangle(842.0F, 595.0F);
            documentSec12.setPageSize(two);
            documentSec12.setMargins(40, 40, 40, 40);
            documentSec12.newPage();
            documentSec12.newPage();

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            documentSec12.add(preface);
            createTitulo2(documentSec12, "13.", "RENTABILIDAD DEL MANEJO FORESTAL");
            programaInversionesTab13(documentSec12, idPlanManejo);

            documentSec12.newPage();
            createTitulo2(documentSec12, "14.", "CRONOGRAMA DE ACTIVIDADES");
            tableGlobal = createActCronogramaPGMFA(writerSec12, idPlanManejo);
            documentSec12.add(tableGlobal);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            documentSec12.add(preface);
            createTitulo2(documentSec12, "15.", "ASPECTOS COMPLEMENTARIOS");
            tableGlobal = createAspectosCompPGMFA(writerSec12, idPlanManejo);
            documentSec12.add(tableGlobal);

            createTitulo2(documentSec12, "16.", "ANEXOS");
            createSubTitulo(documentSec12, "", "Anexo 1");

            documentSec12.close();
            os12.flush();
            os12.close();

            /* se convierte el pdf generado para unir con otros pdf */
            byte[] fileContentSec12 = Files.readAllBytes(sec12.toPath());
            InputStream isSec12 = new ByteArrayInputStream(fileContentSec12);
            list.add(isSec12);

            InputStream inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "PGMFA_MAP1");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }

            inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "PGMFA_MAP2");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }


            File sec14 = File.createTempFile("sec14", ".pdf");
            FileOutputStream os14 = new FileOutputStream(sec14);

            PdfWriter writerSec14 = PdfWriter.getInstance(documentSec14, os14);
            documentSec14.open();

            createSubTitulo(documentSec14, "", "Anexo 2");
            anexosResultadoAnexo2(documentSec14, idPlanManejo);
            createSubTitulo(documentSec14, "", "Anexo 3");
            anexosResultadoAnexo3(documentSec14, idPlanManejo);
            createSubTitulo(documentSec14, "", "Anexo 4");
            anexosResultadoAnexo4(documentSec14, idPlanManejo);

            createSubSubTitulo(documentSec14, "", "Anexo 5");
            createSubSubTitulo(documentSec14, "", "Listado de archivos adjuntos donde se ha activado el check para adjuntar anexo");

            pintarTablaAnexoComplementario(documentSec14, idPlanManejo,"PGMFA","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

            documentSec14.close();

            os14.flush();
            os14.close();
            /* fin segunda parte */

            /* se convierte el pdf generado para unir con otros pdf */
            byte[] fileContentSec14 = Files.readAllBytes(sec14.toPath());
            InputStream isSec14 = new ByteArrayInputStream(fileContentSec14);
            list.add(isSec14);

            /*DOCUMENTOS PDF_SECCION Documentos Complementarios*/
            List<PlanManejoArchivoEntity> inputStreamDocComplement = obtenerArchivosAnexoComplementario(idPlanManejo,"PGMFA","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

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

            /* Se crea un nuevo documento para unir todos los pdfs */
            File consolidadoPOCC = File.createTempFile("consolidado", ".pdf");
            OutputStream outputStream = new FileOutputStream(consolidadoPOCC);

            mergePdf(list, outputStream);
            byte[] fileContent2 = Files.readAllBytes(consolidadoPOCC.toPath());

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


    private static void mergePdf(List<InputStream> list, OutputStream outputStream)
            throws DocumentException, IOException {
        Document document = new Document();
        PdfCopy copy = new PdfCopy(document, outputStream);
        document.open();
        PdfReader reader;
        int n;
        for (InputStream inputStream : list) {
            reader = new PdfReader(inputStream);
            ;
            n = reader.getNumberOfPages();
            for (int page = 0; page < n;) {
                copy.addPage(copy.getImportedPage(reader, ++page));
            }
            copy.freeReader(reader);
            reader.close();
        }

        outputStream.flush();
        document.close();
        outputStream.close();

    }

    private InputStream analisisImpactoAmbientalTab12_1(Integer idPlanManejo) throws Exception {
        InputStream inputStream = null;
        Image imagen = null;
        PlanManejoArchivoEntity archivoAdjunto = new PlanManejoArchivoEntity();
        ArchivoEntity fileArchivoAdjunto = new ArchivoEntity();
        try {
            PlanManejoArchivoEntity e = new PlanManejoArchivoEntity();
            e.setIdPlanManejo(idPlanManejo);
            e.setCodigoProceso("PGMFA-ORGANI");
            e.setIdTipoDocumento("40");
            ResultClassEntity result = this.planManejoRepository.ListarPorFiltroPlanManejoArchivo(e);

            List<PlanManejoArchivoEntity> items = new ArrayList<>();

            log.info("analisisImpactoAmbientalTab12_1_1");
            if (result != null && result.getSuccess() && result.getData() != null) {
                items = (List<PlanManejoArchivoEntity>) result.getData();

                log.info("analisisImpactoAmbientalTab12_1_2" + items.size());

                for (PlanManejoArchivoEntity element : items) {
                    ResultClassEntity<ArchivoEntity> file = archivoRepository.obtenerArchivo(element.getIdArchivo());
                    log.info("analisisImpactoAmbientalTab12_1_3 " + items.size());
                    if (file != null && file.getSuccess() && file.getData() != null
                            && file.getData().getFile() != null) {
                        log.info("analisisImpactoAmbientalTab12_1_4 " + file);

                        if (element.getIdTipoDocumento().equals("40")) {
                            log.info("analisisImpactoAmbientalTab12_1_5 " + file.getData());
                            fileArchivoAdjunto = file.getData();
                            archivoAdjunto = element;
                            try {
                                imagen = Image.getInstance(file.getData().getFile());
                                imagen.scaleAbsolute(350f, 350f);
                                imagen.setAlignment(Image.MIDDLE);
                            } catch (Exception ex) {
                                log.info("analisisImpactoAmbientalTab12_1_6 catch imagen");
                            }

                        }
                    }
                }

            }

            if (archivoAdjunto != null) {
                log.info("analisisImpactoAmbientalTab12_1_7 " + archivoAdjunto.getNombre());

                if (archivoAdjunto.getNombre() != null &&
                        archivoAdjunto.getNombre().substring(
                                archivoAdjunto.getNombre().length() - 3, archivoAdjunto.getNombre().length())
                                .toLowerCase().equals("pdf")) {
                    log.info("analisisImpactoAmbientalTab12_1_8 " + archivoAdjunto.getNombre());
                    inputStream = new ByteArrayInputStream(fileArchivoAdjunto.getFile());
                } else {

                    Document documentSec14 = new Document(PageSize.A4, 40, 40, 40, 40);
                    documentSec14.setMargins(60, 60, 40, 40);
                    Rectangle rectangle = new Rectangle(842.0F, 595.0F);
                    rectangle = new Rectangle(842.0F, 595.0F);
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

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - analisisImpactoAmbientalTab12_1" + e.getMessage());
            e.printStackTrace();
        }

        return inputStream;

    }

    // "PGMFA_MAP1"
    // "PGMFA_MAP2"
    private InputStream analisisImpactoAmbientalTab16_1(Integer idPlanManejo, String idTipoDocumento) throws Exception {
        InputStream inputStream = null;
        Image imagen = null;
        try {

            ResultClassEntity<List<PlanManejoArchivoDto>> result = planManejoService
                    .listarPlanManejoListar(idPlanManejo, null, idTipoDocumento, "PGMFA", null);

            List<PlanManejoArchivoDto> data = new ArrayList<>();
            PlanManejoArchivoDto o = new PlanManejoArchivoDto();

            if (result != null && result.getSuccess() && result.getData() != null) {
                data = (List<PlanManejoArchivoDto>) result.getData();
                o = data.get(0);
            }

            if (o != null) {
                if (o.getNombre() != null && o.getNombre().substring(
                        o.getNombre().length() - 3, o.getNombre().length()).toLowerCase().equals("pdf")) {

                    inputStream = new ByteArrayInputStream(o.getDocumento());
                } else {

                    Document documentSec14 = new Document(PageSize.A4, 40, 40, 40, 40);
                    documentSec14.setMargins(60, 60, 40, 40);
                    Rectangle rectangle = new Rectangle(842.0F, 595.0F);
                    rectangle = new Rectangle(842.0F, 595.0F);
                    documentSec14.setPageSize(rectangle);

                    File sec14 = File.createTempFile("sec14img", ".pdf");
                    FileOutputStream os14 = new FileOutputStream(sec14);

                    PdfWriter writerSec14 = PdfWriter.getInstance(documentSec14, os14);

                    documentSec14.open();

                    imagen = Image.getInstance(o.getDocumento());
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

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - analisisImpactoAmbientalTab14_1" + e.getMessage());
            e.printStackTrace();
        }

        return inputStream;

    }

    private void anexosResultadoAnexo2(Document document, Integer idPlanManejo) {
        // ResultadoInventarioAnexo3DTO
        try {
            ResultadoInventarioAnexo3DTO resultadoAnexoPotencial = new ResultadoInventarioAnexo3DTO();
            ResultEntity resultData = inventarioCensoForestalDetalleService
                    .ListarInventarioForestalPotencialPermisos(idPlanManejo);

            if (resultData != null && resultData.getItem() != null) {
                resultadoAnexoPotencial = (ResultadoInventarioAnexo3DTO) resultData.getItem();
            }

            boolean sinBQPotencial = false;
            PdfPTable table = new PdfPTable(10);

            for (InventarioForestalAnexo3DTO element : resultadoAnexoPotencial.getInventarioForestalAnexo3()) {
                table = new PdfPTable(11);
                float[] medidaCeldas = { 1.00f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f };
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);

                setearRowsColspanStatic(
                        "Tipo de Bosque/Estrato: " + (element.getTxBloque() + "-" + element.getTxTipoBosque()), 1, 9,
                        table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Área(ha): " + (convertBigDecimalToFourDecimalsSm(element.getAreaTipoBosque())),
                        1, 2, table, Element.ALIGN_LEFT);

                setearRowsColspanStatic("Nombre Común", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Var/Ha", 2, 1, table, Element.ALIGN_CENTER);

                setearRowsColspanStatic("Dap(cm)", 1, 7, table, Element.ALIGN_CENTER);

                setearRowsColspanStatic("Total en el tipo de bosque", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Total por ha", 2, 1, table, Element.ALIGN_CENTER);

                setearRowsColspanStatic("30-40", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("40-50", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("50-60", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("60-70", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("70-80", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("80-90", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("90+", 1, 1, table, Element.ALIGN_CENTER);

                for (InventarioForestalAnexo3DetalleDTO x : element.getListInventarioForestalAnexo3DetalleDTO()) {
                    setearRowsColspanData(x.getNombreComun() == null ? "" : x.getNombreComun(),
                            x.getInventarioEspecies().size(), 1, table, Element.ALIGN_LEFT);

                    for (InventarioEspecieDTO y : x.getInventarioEspecies()) {

                        setearRowsColspanData(y.getValor() == null ? "" : y.getValor(), 1, 1, table,
                                Element.ALIGN_LEFT);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor30a40()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor40a50()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor50a60()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor60a70()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor70a80()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor80a90()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor90amas()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(y.getValorTotalTipobosque()), 1, 1,
                                table, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(y.getValorSuma()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                    }
                }

                setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData("N", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN30a40VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN40a50VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN50a60VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN60a70VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN70a80VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN80a90VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN90amasVP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resultadoAnexoPotencial.getSumaTotalNTipoBosqueVP()), 1, 1,
                        table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(resultadoAnexoPotencial.getSumaTotalNHAVP()), 1,
                        1, table, Element.ALIGN_RIGHT);

                setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData("AB m2", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB30a40VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB40a50VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB50a60VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB60a70VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB70a80VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB80a90VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB90amasVP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resultadoAnexoPotencial.getSumaTotalABTipoBosqueVP()), 1, 1,
                        table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(resultadoAnexoPotencial.getSumaTotalABHAVP()),
                        1, 1, table, Element.ALIGN_RIGHT);

                setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData("Vp m3", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalV30a40VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalV40a50VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalV50a60VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalV60a70VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalV70a80VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalV80a90VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalV90amasVP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resultadoAnexoPotencial.getSumaTotalVTipoBosqueVP()), 1, 1,
                        table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(resultadoAnexoPotencial.getSumaTotalVHAVP()), 1,
                        1, table, Element.ALIGN_RIGHT);

                document.add(table);

                Paragraph preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
            }
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - anexosResultadoInvExploratorio" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void anexosResultadoAnexo3(Document document, Integer idPlanManejo) {
        // ResultadoInventarioAnexo3DTO
        try {
            ResultadoInventarioAnexo3DTO resultadoAnexoPotencial = new ResultadoInventarioAnexo3DTO();
            ResultEntity resultData = inventarioCensoForestalDetalleService
                    .ListarInventarioForestalFustalPermisos(idPlanManejo);

            if (resultData != null && resultData.getItem() != null) {
                resultadoAnexoPotencial = (ResultadoInventarioAnexo3DTO) resultData.getItem();
            }

            boolean sinBQPotencial = false;

            for (InventarioForestalAnexo3DTO element : resultadoAnexoPotencial.getInventarioForestalAnexo3()) {
                PdfPTable table = new PdfPTable(6);
                float[] medidaCeldas = { 1.00f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f };
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);

                setearRowsColspanStatic(
                        "Tipo de Bosque/Estrato: " + (element.getTxBloque() + "-" + element.getTxTipoBosque()), 1, 4,
                        table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Área(ha): " + (convertBigDecimalToFourDecimalsSm(element.getAreaTipoBosque())),
                        1, 2, table, Element.ALIGN_LEFT);

                setearRowsColspanStatic("Especie(Nombre Común)", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Var/Ha", 2, 1, table, Element.ALIGN_CENTER);

                setearRowsColspanStatic("Dap(cm)", 1, 2, table, Element.ALIGN_CENTER);

                setearRowsColspanStatic("Total en el tipo de bosque", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Total por ha", 2, 1, table, Element.ALIGN_CENTER);

                setearRowsColspanStatic("10-20", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("20-30", 1, 1, table, Element.ALIGN_CENTER);

                for (InventarioForestalAnexo3DetalleDTO x : element.getListInventarioForestalAnexo3DetalleDTO()) {
                    setearRowsColspanData(x.getNombreComun() == null ? "" : x.getNombreComun(),
                            x.getInventarioEspecies().size(), 1, table, Element.ALIGN_LEFT);

                    for (InventarioEspecieDTO y : x.getInventarioEspecies()) {

                        setearRowsColspanData(y.getValor() == null ? "" : y.getValor(), 1, 1, table,
                                Element.ALIGN_LEFT);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor10a20()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor20a30()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(y.getValorTotalTipobosque()), 1, 1,
                                table, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(y.getValorSuma()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                    }
                }

                setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData("N", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN20a30VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN30a40VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resultadoAnexoPotencial.getSumaTotalNTipoBosqueVP()), 1, 1,
                        table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(resultadoAnexoPotencial.getSumaTotalNHAVP()), 1,
                        1, table, Element.ALIGN_RIGHT);

                setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData("AB m2", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB20a30VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB30a40VP()),
                        1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resultadoAnexoPotencial.getSumaTotalABTipoBosqueVP()), 1, 1,
                        table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(resultadoAnexoPotencial.getSumaTotalABHAVP()),
                        1, 1, table, Element.ALIGN_RIGHT);

                document.add(table);

                Paragraph preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
            }
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - anexosResultadoInvExploratorio" + e.getMessage());
            e.printStackTrace();
        }
    }

    private void anexosResultadoAnexo4(Document document, Integer idPlanManejo) {
        try {

            PdfPTable table = new PdfPTable(10);
            table.setWidthPercentage(95);

            InventarioCensoForestalQueryRequest request = new InventarioCensoForestalQueryRequest();
            request.setIdPlanManejo(idPlanManejo);
            request.setTipo("TCENINV");

            Map<String, Object> dtos = new HashMap<>();
            ResultClassEntity result = inventarioCensoForestalService.encontrarDataPor(request);

            InventarioForestalResponse response = new InventarioForestalResponse();
            List<InventarioForestalResponse.Detalle> lista = new ArrayList<>();
            /*
             * Map<Object, List<InventarioForestalResponse.Detalle>> itemsByTeam = new
             * HashMap<Object, List<InventarioForestalResponse.Detalle>>();
             */

            if (result.getSuccess() != null && result.getSuccess()) {

                dtos = (Map<String, Object>) result.getData();
                response = (InventarioForestalResponse) dtos.get("TPUESPECIE");
                lista = response.getFeatures();
            }

            setearRowsColspanStatic("Código de Especie", 1, 1, table, idPlanManejo);
            setearRowsColspanStatic("Nombre Común", 1, 1, table, idPlanManejo);
            setearRowsColspanStatic("Nombre Científico", 1, 1, table, idPlanManejo);
            setearRowsColspanStatic("Tipo de Bosque", 1, 1, table, idPlanManejo);
            setearRowsColspanStatic("DAP", 1, 1, table, idPlanManejo);
            setearRowsColspanStatic("Altura Total", 1, 1, table, idPlanManejo);
            setearRowsColspanStatic("Volumen", 1, 1, table, idPlanManejo);
            setearRowsColspanStatic("Cantidad", 1, 1, table, idPlanManejo);
            setearRowsColspanStatic("Condición de Árbol", 1, 1, table, idPlanManejo);
            setearRowsColspanStatic("Tipo de Recurso", 1, 1, table, idPlanManejo);

            if (lista != null && !lista.isEmpty()) {

                for (InventarioForestalResponse.Detalle e : lista) {

                    setearRowsColspanData(e.getIdNombreCientifico() + "", 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData(e.getNombreComun(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getNombreCientifico(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getTipoBosque(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(convertDoubleToThreeDecimals(e.getDap()), 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData(convertDoubleToThreeDecimals(e.getAlturaTotal()), 1, 1, table,
                            Element.ALIGN_RIGHT);
                    setearRowsColspanData(convertDoubleToThreeDecimals(e.getVolumen()), 1, 1, table,
                            Element.ALIGN_RIGHT);
                    setearRowsColspanData(convertDoubleNoDecimals(e.getCantidad()), 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData(e.getCondicion(), 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData(e.getTipoRecurso(), 1, 1, table, Element.ALIGN_RIGHT);

                }

            }
            document.add(table);

        } catch (Exception e) {
            log.error("ArchivoPGMFAServiceImpl - anexosResultadoAnexo4" + e.getMessage());
            e.printStackTrace();
        }

    }

    public PdfPTable createTableInformacionGeneral(PdfWriter writer, Integer idPlanManejo, String token)
            throws Exception {
        PdfPTable table = new PdfPTable(4);

        try {

            table.setWidthPercentage(95);
            PdfPCell cell;
            int size = 20;
            double areaGeometria1 = 0.00;

            // 1 - Resumen Ejecutivo
            //nformacionGeneralDEMAEntity o = new InformacionGeneralDEMAEntity();
            //o.setIdPlanManejo(idPlanManejo);
            //o.setCodigoProceso("PGMFA");
            //o = infoGeneralDemaRepo.listarInformacionGeneralDema(o).getData().get(0);

            InformacionGeneralDto info = new InformacionGeneralDto();
            InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
            oip.setIdPlanManejo(idPlanManejo);
            var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
            if(listInfo!=null && !listInfo.isEmpty()){
                info = listInfo.get(0);
            }


            ResultEntity resumenPotencialMaderableDTO = new ResultEntity<>();
            resumenPotencialMaderableDTO = inventarioCensoForestalDetalleService
                    .resultadosPotencialMaderable(idPlanManejo, "");
            BigDecimal volumenM3rMaderables = BigDecimal.ZERO;
            if (resumenPotencialMaderableDTO.getItem() != null) {
                ResumenPotencialMaderableDTO potencialMaderable = (ResumenPotencialMaderableDTO) resumenPotencialMaderableDTO
                        .getItem();
                volumenM3rMaderables = potencialMaderable.getTotalVolumenTipobosque();
            }

            //String departamento = "";
            //String provincia = "";
            //String distrito = "";
            //String nombre = "";
            //String paterno = "";
            //String materno = "";
            //String nombreComunidad = "";
            //ResultClassEntity tituloHabilitantePersona = new ResultClassEntity<>();
            //TituloHabilitantePersonaInput tituloHabPersonaInp = new TituloHabilitantePersonaInput();
            //List<TituloHabilitantePersona> persona = new ArrayList<>();
            //tituloHabPersonaInp.setIdPlanManejo(idPlanManejo);
            //tituloHabilitantePersona = tituloHabilitantePersonaService
            //        .listarTituloHabilitantePersona(tituloHabPersonaInp,token);
            //if (tituloHabilitantePersona.getData() != null) {
            //    persona = (List<TituloHabilitantePersona>) tituloHabilitantePersona.getData();
            //    for (TituloHabilitantePersona e : persona) {
            //        if (e.getCodigo().equals("PERTIRETIT")) {
            //            if (e.getTipoPersona().equals("TPERNATU")) {
            //                nombre = e.getNombres() != null ? e.getNombres() : "";
            //                paterno = e.getApellidoPaterno() != null ? e.getApellidoPaterno() : "";
            //                materno = e.getApellidoMaterno() != null ? e.getApellidoMaterno() : "";
            //                nombreComunidad = nombre + " " + paterno + " " + materno;
            //            }else{
            //                nombreComunidad = e.getRazonSocial();
            //            }
            //            departamento = e.getDepartamento();
            //            provincia = e.getProvincia();
            //            distrito = e.getDistrito();
            //        } else if (e.getCodigo().equals("PERTIRERLE")) {
            //            nombre = e.getNombres() != null ? e.getNombres() : "";
            //            paterno = e.getApellidoPaterno() != null ? e.getApellidoPaterno() : "";
            //            materno = e.getApellidoMaterno() != null ? e.getApellidoMaterno() : "";
            //            nombreComunidad = nombre + " " + paterno + " " + materno;
            //        }

            //    }
            //}

            PlanManejoGeometriaEntity p = new PlanManejoGeometriaEntity();
            p.setIdPlanManejo(idPlanManejo);
            ResultClassEntity planManejoGeometria = planManejoGeometriaRepository.listarPlanManejoGeometria(p);

            List<PlanManejoGeometriaEntity> objList = new ArrayList<PlanManejoGeometriaEntity>();

            if (planManejoGeometria.getData() != null) {
                objList = (List<PlanManejoGeometriaEntity>) planManejoGeometria.getData();
                if(objList.size()>0){
                    objList = objList.stream()
                            .filter(a -> a.getTipoGeometria().equals("TPAREAUMF"))
                            .collect(Collectors.toList());
                    areaGeometria1 = objList.get(0).getArea();
                }
            }

            /*
             * List<PotencialProduccionForestalEntity> listaPtMaderable =
             * (List<PotencialProduccionForestalEntity>)
             * potencialProduccionForestalService.ListarPotencialProducForestal(
             * idPlanManejo, "PGMF", null).getData();
             * 
             * if (listaPtMaderable != null && !listaPtMaderable.isEmpty() ) {
             * for (PotencialProduccionForestalEntity p : listaPtMaderable) {
             * if (p.getCodEstadoArbol() != "TESTADOARBFUS") {
             * for (PotencialProduccionForestalDto t : p.getListPotencialProduccion()) {
             * for (PotencialProduccionForestalVariableEntity j :
             * t.getListPotencialProduccionVariable()) {
             * if (j.getVariable().equals("Vc m3")) {
             * volumenM3rMaderables = volumenM3rMaderables.add(j.getNuTotalTipoBosque());
             * }
             * }
             * }
             * }
             * }
             * }
             */

            cell = new PdfPCell(new Paragraph("1.1 Del Titular del Permiso", subTitulo));
            cell.setColspan(4);
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph(
                    info.getNombreTitular() != null ? "Nombre de la comunidad: " + info.getNombreTitular() : "",
                    contenido));
            cell.setColspan(4);
            cell.setFixedHeight(45);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph("Nombre del Jefe de la comunidad o representante legal: ", subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph(
                    toString(info.getNombreRepresentante()+" "+info.getApellidoPaternoRepresentante()+" "+info.getApellidoMaternoRepresentante()),
                    contenido));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph("Nro de la credencial", subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getDescripcion() != null ? info.getDescripcion() : "", contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph("Nro de RUC", subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getDocumentoTitular() != null ? info.getDocumentoTitular() : "", contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph("Federación u organización a la que pertenece la comunidad", subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(25);
            table.addCell(cell);
            cell = new PdfPCell(
                    new Paragraph(info.getFederacionComunidad() != null ? info.getFederacionComunidad(): "", contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph("1.2. Del Plan General de Manejo Forestal", subTitulo));
            cell.setColspan(4);
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph("Regente Forestal: ", subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            /* Obtener el nombre del regente */
            ///String licenciaRegente = "";

            //licenciaRegente = info.getNumeroInscripcionRegistroRegente();
            cell = new PdfPCell(new Paragraph(info.getNombreRegenteForestal(), contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);

            /*if (o.getRegente().getIdRegente() != null) {
                try {
                    ConsultaInfractorDto dto = new ConsultaInfractorDto();
                    ConsultarRegenteDto consulregente = feignPideApi.consultarRegente(token, dto);

                    if (consulregente != null && consulregente.getDataService() != null) {
                        for (ConsultarRegenteDto.Regente i : consulregente.getDataService()) {
                            if (i.getId().equals(o.getRegente().getIdRegente())) {
                                licenciaRegente = i.getNumeroLicencia();
                                cell = new PdfPCell(new Paragraph(
                                        o.getRegente() != null ? i.getNombres() + " " + i.getApellidos() : "",
                                        contenido));
                                cell.setColspan(2);
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                                break;
                            }
                        }
                    }
                } catch (Exception e) {
                    log.error("ArchivoPGMFServiceImpl - informacionGeneral - consultarRegente " + e.getMessage());
                }
            }*/

            cell = new PdfPCell(
                    new Paragraph("N° inscripción en el registro de regentes que conduce el SERFOR: ", subTitulo2));
            cell.setColspan(2);
            //cell.setFixedHeight(25);
            table.addCell(cell);
            if (info != null) {
                cell = new PdfPCell(new Paragraph(info.getNumeroInscripcionRegistroRegente(), contenido
                        /*o.getRegente() != null ? toString(licenciaRegente) : "", contenido*/));
            } else {
                cell = new PdfPCell(new Paragraph("", contenido));
            }
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph("Duración del PGMF:  ", subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getFechaInicio() != null
                    ? "" + this.getDifferenceInDays(info.getFechaInicio(), info.getFechaFin()) + " Años"
                    : "", contenido));// obtener la duración entre fechas
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph("Fecha de presentación del PGMF:    ", subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(
                    info.getFechaPresentacion() != null ? formatter.format(info.getFechaPresentacion()) : "",
                    contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph("Fecha de inicio: ", subTitulo2));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(
                    info.getFechaInicio() != null ? formatter.format(info.getFechaInicio()) : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Fecha de finalización: ", subTitulo2));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(
                    new Paragraph(info.getFechaFin() != null ? formatter.format(info.getFechaFin()) : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            // VolumenMaderable
            cell = new PdfPCell(new Paragraph(
                    "Potencial maderable (m3 totales):   " + convertBigDecimalToThreeDecimalsSm(volumenM3rMaderables),
                    subTitulo2));
            cell.setColspan(4);
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph(info.getDepartamentoTitular() != null ? "Departamento: " + info.getDepartamentoTitular() : "", contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getProvinciaTitular() != null ? "Provincia: " + info.getProvinciaTitular() : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(info.getDistritoTitular() != null ? "Distrito: " + info.getDistritoTitular() : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph("Nº de sectores o anexos:  ", subTitulo2));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(
                    info.getNroAnexos() != null ? info.getNroAnexos().toString() : "", contenido));
            cell.setColspan(2);
            cell.setFixedHeight(size);
            table.addCell(cell);

            cell = new PdfPCell(new Paragraph("Superficie de la comunidad (ha):", subTitulo2));
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(
                    info.getAreaComunidadPredio() != null ? convertBigDecimalToFourDecimalsSm(info.getAreaComunidadPredio()) : "", contenido));
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Área de manejo forestal  (ha): ", subTitulo2));
            table.addCell(cell);
            // Area Manejo Forestal
            // DecimalFormat df = new DecimalFormat("###.##");
            cell = new PdfPCell(new Paragraph(convertDoubleToFourDecimalsSm(areaGeometria1), contenido));
            table.addCell(cell);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createTableInformacionGeneral");
        }

        return table;
    }

    public static int getDifferenceInDays(Date date, Date date2) {
        LocalDate localDate1 = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate localDate2 = date2.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        
        int years = (int) ChronoUnit.YEARS.between(localDate1, localDate2);
        return years;
    }

    public PdfPTable createObjetivoGeneral(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(1);
        try {
            table.setWidthPercentage(95);
            ResultEntity<ObjetivoDto> lstObjetivos = objetivoservice.listarObjetivos("PGMFA", idPlanManejo);
            int contador = 0;
            for (ObjetivoDto ob : lstObjetivos.getData()) {
                if (contador == 0) {
                    setearRowsColspanData(ob.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                }
                contador++;
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createObjetivoGeneral");
        }

        return table;
    }

    public PdfPTable createObjetivoEspecifico(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        try {

            table.setWidthPercentage(95);
            float[] values = new float[3];
            values[0] = 110;
            values[1] = 30;
            values[2] = 130;
            table.setWidths(values);
            PdfPCell cell;
            int size = 20;

            // 2 - Objetivos de Manejo
            ResultEntity<ObjetivoDto> lstObjetivos = objetivoservice.listarObjetivos("PGMFA", idPlanManejo);
            List<ObjetivoDto> maderables = lstObjetivos.getData().stream()
                    .filter(m -> m.getDetalle().equals("Maderable"))
                    .collect(Collectors.toList());

            setearRowsColspanData("Productos a obtener del manejo", 1, 3, table, Element.ALIGN_LEFT);
            setearRowsColspanData("Maderable", maderables.size(), 1, table, Element.ALIGN_LEFT);
            String marcaM = "";

            for (ObjetivoDto obM : maderables) {
                if (obM.getActivo().equals("A")) {
                    marcaM = "(X)";
                } else {
                    marcaM = "";
                }
                setearRowsColspanData(marcaM, 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanData(obM.getDescripcionDetalle(), 1, 1, table, Element.ALIGN_LEFT);
            }
            List<ObjetivoDto> NMaderables = lstObjetivos.getData().stream()
                    .filter(m -> m.getDetalle().equals("No Maderable"))
                    .collect(Collectors.toList());

            setearRowsColspanData("No Maderable", NMaderables.size(), 1, table, Element.ALIGN_LEFT);

            String marcaNM = "";
            for (ObjetivoDto obNM : NMaderables) {
                if (obNM.getActivo().equals("A")) {
                    marcaNM = "(X)";
                } else {
                    marcaNM = "";
                }
                setearRowsColspanData(marcaNM, 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanData(obNM.getDescripcionDetalle(), 1, 1, table, Element.ALIGN_LEFT);
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createObjetivoEspecifico");
        }
        return table;
    }

    public PdfPTable createDuracion(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        try {

            table.setWidthPercentage(95);

            //InformacionGeneralDEMAEntity D = new InformacionGeneralDEMAEntity();
            //D.setIdPlanManejo(idPlanManejo);
            //D.setCodigoProceso("PGMFA");
            //D = infoGeneralDemaRepo.listarInformacionGeneralDema(D).getData().get(0);

            InformacionGeneralDto info = new InformacionGeneralDto();
            InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
            oip.setIdPlanManejo(idPlanManejo);
            var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
            if(listInfo!=null && !listInfo.isEmpty()){
                info = listInfo.get(0);
            }


            String fechaInicio = "";
            String fechaFinal = "";
            if (info.getFechaInicio() != null || info.getFechaInicio().equals("")) {
                fechaInicio = "Fecha de Inicio: " + formatter.format(info.getFechaInicio());
            }
            if (info.getFechaFin() != null || info.getFechaFin().equals("")) {
                fechaFinal = "Fecha de Finalización: " + formatter.format(info.getFechaFin());
            }

            setearRowsColspanData(fechaInicio, 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanData(fechaFinal, 1, 1, table, Element.ALIGN_LEFT);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createDuracion");
        }
        return table;
    }

    public void createManejoBosqueActiPrOrd(Document document, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        try {

            table.setWidthPercentage(95);
            ManejoBosqueEntity bosque = new ManejoBosqueEntity();
            List<ManejoBosqueEntity> listaGeneral = manejoBosqueRepository.ListarManejoBosque(idPlanManejo, "PGMFA",
                    null, null, null, null);

            ManejoBosqueDetalleEntity data7_1 = new ManejoBosqueDetalleEntity();
            List<ManejoBosqueEntity> lista7_1 = new ArrayList<>();
            List<ManejoBosqueDetalleEntity> lista7_1_1 = new ArrayList<>();
            List<ManejoBosqueDetalleEntity> lista7_1_2 = new ArrayList<>();
            List<ManejoBosqueDetalleEntity> lista7_1_2_0 = new ArrayList<>();
            List<ManejoBosqueDetalleEntity> lista7_1_2_1 = new ArrayList<>();
            List<ManejoBosqueDetalleEntity> lista7_1_2_2 = new ArrayList<>();
            List<ManejoBosqueDetalleEntity> lista7_1_2_3 = new ArrayList<>();
            List<ManejoBosqueDetalleEntity> lista7_1_2_4 = new ArrayList<>();
            List<ManejoBosqueDetalleEntity> detalle = new ArrayList<>();
            List<PlanManejoGeometriaDivisionAdmResponse> lista7_1_3 = new ArrayList<>();
            List<PlanManejoDivAdminDto> obtenerDatosPGMFDivAdmin = new ArrayList<>();
            ResultClassEntity resultTipoBosque = new ResultClassEntity<>();

            PlanManejoContratoEntity planManejoContratoEntity = new PlanManejoContratoEntity();
            planManejoContratoEntity.setIdPlanManejoContrato(null);
            planManejoContratoEntity.setIdPlanManejo(idPlanManejo);
            planManejoContratoEntity.setIdContrato(null);
            ResultClassEntity resultPlanManejoContrato = planManejoService
                    .obtenerPlanManejoContrato(planManejoContratoEntity);

            List<ContratoResponseRequest> listaContratos = new ArrayList<ContratoResponseRequest>();
            String idsContratos = "";
            if (resultPlanManejoContrato.getData() != null) {
                listaContratos = (List<ContratoResponseRequest>) resultPlanManejoContrato.getData();
            }

            for (int index = 0; index < listaContratos.size(); index++) {
                idsContratos = idsContratos.concat(
                        index == (listaContratos.size() - 1) ? listaContratos.get(index).getIdContrato().toString()
                                : listaContratos.get(index).getIdContrato().toString() + ",");
            }

            BigDecimal areaTotalUMF = BigDecimal.ZERO;
            // areaTotalUMF = obtenerDatosPGMFDivAdmin.get(0).getArea();
            ResultClassEntity geometria = tituloHabilitanteService.listarGeometria(idsContratos);
            List<TituloHabilitanteAreaResponse> listaGeometria = new ArrayList<TituloHabilitanteAreaResponse>();

            Double area = 0.0;
            if (geometria.getData() != null) {
                listaGeometria = (List<TituloHabilitanteAreaResponse>) geometria.getData();

                System.out.println(listaGeometria);
                listaGeometria = listaGeometria.stream()
                        .filter(p -> p.getTipoGeometria().equals("TPAREAUMF")
                                || p.getTipoGeometria().equals("TPAREAUMFCOMUNIDAD"))
                        .collect(Collectors.toList());

                for (TituloHabilitanteAreaResponse e : listaGeometria) {
                    if (e.getSuperficie() != null) {
                        area = area + e.getSuperficie() / 10000;
                    }
                }
                areaTotalUMF = BigDecimal.valueOf(area);

            }

            obtenerDatosPGMFDivAdmin = infoGeneralRepo.obtenerDatosPGMFDivAdmin(idPlanManejo);

            PlanManejoGeometriaTipoBosqueDto pgtb = new PlanManejoGeometriaTipoBosqueDto();
            pgtb.setIdPlanManejo(idPlanManejo);
            pgtb.setCodigoTipoGeometria("TPQUIN");
            resultTipoBosque = planManejoGeometriaService.listarTipoBosquePorBQoPC(pgtb);

            lista7_1 = listaGeneral.stream().filter(
                    a -> a.getIdPlanManejo() != null && a.getSubCodigoManejo() != null
                            && a.getSubCodigoManejo().equals("PGMFAMBAPO"))
                    .collect(Collectors.toList());

            List<InfBasicaAereaDetalleDto> listaV7_1_2 = informacionBasicaRepository.listarInfoBasicaDetallePGMF(0,
                    idPlanManejo, "PGMFAIBAMCUAMAC");
            if (lista7_1 != null && !lista7_1.isEmpty()) {

                lista7_1_1 = lista7_1.get(0).getListManejoBosqueDetalle().stream().filter(
                        a -> a.getCodtipoManejoDet() != null && a.getCodtipoManejoDet().equals("PGMFAMBDSM"))
                        .collect(Collectors.toList());

                lista7_1_2 = lista7_1.get(0).getListManejoBosqueDetalle().stream().filter(
                        a -> a.getCodtipoManejoDet() != null && a.getCodtipoManejoDet().equals("PGMFAMBDPF"))
                        .collect(Collectors.toList());
                lista7_1_2_0 = lista7_1.get(0).getListManejoBosqueDetalle().stream().filter(
                        a -> a.getCodtipoManejoDet() != null && a.getCodtipoManejoDet().equals("PGMFAACPORESPVE "))
                        .collect(Collectors.toList());
                lista7_1_2_1 = lista7_1.get(0).getListManejoBosqueDetalle().stream().filter(
                        a -> a.getCodtipoManejoDet() != null && a.getCodtipoManejoDet().equals("PGMFAACPORESP"))
                        .collect(Collectors.toList());
                lista7_1_2_2 = lista7_1.get(0).getListManejoBosqueDetalle().stream().filter(
                        a -> a.getCodtipoManejoDet() != null && a.getCodtipoManejoDet().equals("PGMFAACPORCOA"))
                        .collect(Collectors.toList());
                lista7_1_2_3 = lista7_1.get(0).getListManejoBosqueDetalle().stream().filter(
                        a -> a.getCodtipoManejoDet() != null && a.getCodtipoManejoDet().equals("PGMFAACPORESP"))
                        .collect(Collectors.toList());
                lista7_1_2_4 = lista7_1.get(0).getListManejoBosqueDetalle().stream().filter(
                        a -> a.getCodtipoManejoDet() != null && a.getCodtipoManejoDet().equals("PGMFAACPORBLO"))
                        .collect(Collectors.toList());

            }

            if (lista7_1_1 != null && !lista7_1_1.isEmpty()) {
                data7_1 = lista7_1_1.get(0);
            }

            for (ManejoBosqueEntity bosq : lista7_1) {
                for (ManejoBosqueDetalleEntity det : bosq.getListManejoBosqueDetalle()) {
                    if (det.getCodtipoManejoDet() != null && det.getCodtipoManejoDet().equals("PGMFAMBAPO")) {
                        detalle.add(det);
                    }
                }
            }

            ManejoBosqueDetalleEntity manejoBosqueDetalleEntity = new ManejoBosqueDetalleEntity();
            List<ManejoBosqueDetalleEntity> listaManejoBosqueDetalleEntity = new ArrayList<>();
            ResultClassEntity listaManejoBosque = new ResultClassEntity<>();
            listaManejoBosque = manejoBosqueService.ListarManejoBosque(idPlanManejo, "PGMFA", null, null, null, null);
            List<ManejoBosqueEntity> objList = new ArrayList<ManejoBosqueEntity>();
            if (listaManejoBosque.getData() != null) {
                objList = (List<ManejoBosqueEntity>) listaManejoBosque.getData();

                for (ManejoBosqueEntity e : objList) {
                    if (e.getSubCodigoManejo().equals("PGMFAMBAPO")) {
                        listaManejoBosqueDetalleEntity = e.getListManejoBosqueDetalle().stream().filter(
                                p -> p.getCodtipoManejoDet() != null && p.getCodtipoManejoDet().contains("PGMFAMBDPF"))
                                .collect(Collectors.toList());

                    }
                }

                if (listaManejoBosqueDetalleEntity != null && !listaManejoBosqueDetalleEntity.isEmpty()) {
                    manejoBosqueDetalleEntity = listaManejoBosqueDetalleEntity.get(0);
                }
            }

            setearRowsColspanStatic("Categoría de Ordenamiento", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Actividades Principales", 1, 1, table, Element.ALIGN_CENTER);
            Collections.sort(detalle, Comparator.comparing(ManejoBosqueDetalleEntity::getOrdenamiento));
            if (detalle != null && !detalle.isEmpty()) {

                for (ManejoBosqueDetalleEntity e : detalle) {

                    setearRowsColspanData(e.getOrdenamiento(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getActividad(), 1, 1, table, Element.ALIGN_LEFT);

                }

            }

            document.add(table);
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createSubSubTitulo(document, "7.1.1", "Sistema de Manejo");

            String data = data7_1.getCodOpcion() != null && data7_1.getCodOpcion().equals("1") ? "Otro Sistema"
                    : "Sistema policíclico basado en la regeneración natural";
            createDescripcionSubTitulo(document, data);
            table = new PdfPTable(1);
            table.setWidthPercentage(95);

            if(data7_1.getCodOpcion() != null && data7_1.getCodOpcion().equals("1")){
                setearRowsColspanData(data7_1.getDescripcionOrd(), 1, 1, table, Element.ALIGN_LEFT);
                document.add(table);
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
            }
            createSubSubTitulo(document, "7.1.2", "Producción Forestal");


            if (listaV7_1_2 != null && !listaV7_1_2.isEmpty()) {
                table = new PdfPTable(4);
                table.setWidthPercentage(95);
                setearRowsColspanStatic("Vértice", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Este(E)", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Norte(N)", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Referencia", 1, 1, table, Element.ALIGN_CENTER);
    
                for (InfBasicaAereaDetalleDto e : listaV7_1_2) {

                    setearRowsColspanData(e.getPuntoVertice(), 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData(convertBigDecimalToFourDecimals(e.getCoordenadaEste()), 1, 1, table,
                            Element.ALIGN_RIGHT);
                    setearRowsColspanData(convertBigDecimalToFourDecimals(e.getCoordenadaNorte()), 1, 1, table,
                            Element.ALIGN_RIGHT);
                    setearRowsColspanData(e.getReferencia(), 1, 1, table, Element.ALIGN_RIGHT);
                }
                document.add(table);
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
            }


            createDescripcionSubTitulo(document, "Duración del ciclo de corta");

            table = new PdfPTable(2);
            table.setWidthPercentage(95);

            setearRowsColspanData("20 años " + (manejoBosqueDetalleEntity.getCodOpcion().equals("0") ? "(X)" : "( )"),
                    1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanData(
                    "Otro (justificar) " + (manejoBosqueDetalleEntity.getCodOpcion().equals("1") ? "(X)" : "( )"), 1, 1,
                    table, Element.ALIGN_CENTER);
            if(manejoBosqueDetalleEntity.getCodOpcion().equals("1")){
                setearRowsColspanData(
                    manejoBosqueDetalleEntity.getDescripcionOrd() != "" ? manejoBosqueDetalleEntity.getDescripcionOrd()
                            : "",
                    1, 2, table, Element.ALIGN_LEFT);
            }


            document.add(table);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createDescripcionSubTitulo(document, "Especies a Aprovechar y Diámetros Mínimos de Corta");
            table = new PdfPTable(3);
            table.setWidthPercentage(95);
            setearRowsColspanStatic("Especie", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Línea de Producción", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Diámetros(cm)", 1, 1, table, Element.ALIGN_CENTER);

            if (lista7_1_2_1 != null && !lista7_1_2_1.isEmpty()) {

                for (ManejoBosqueDetalleEntity e : lista7_1_2_1) {
                    setearRowsColspanData(e.getEspecie(), 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData(e.getLineaProduccion(), 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData(convertBigDecimalNoDecimals(e.getNuDiametro()), 1, 1, table,
                            Element.ALIGN_RIGHT);
                }

            }
            document.add(table);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createDescripcionSubTitulo(document, "Corta Anual Permisible(CAP)");
            createDescripcionSubTitulo(document, "Cuadro de Volúmen Comercial promedio (m3)");

            ResultEntity resultPotencialMad = null;
            resultPotencialMad = inventarioCensoForestalDetalleService.resultadosPotencialMaderable(idPlanManejo, "");

            ResumenPotencialMaderableDTO resumenPotencialMaderable = new ResumenPotencialMaderableDTO();

            if (resultPotencialMad != null && resultPotencialMad.getIsSuccess()) {
                resumenPotencialMaderable = (ResumenPotencialMaderableDTO) resultPotencialMad.getItem();
            }

            table = new PdfPTable(5);
            table.setWidthPercentage(95);

            setearBodyStatic("Tipo de Bosque", 1, table);
            setearBodyStatic("Especie", 1, table);
            setearBodyStatic("Variable", 1, table);
            setearBodyStatic("Total en el tipo de bosque", 1, table);
            setearBodyStatic("Total por Ha", 1, table);

            Double totalN = 0.0;
            Double totalNHa = 0.00, totalAb = 0.00, totalAbHa = 0.00, totalVp = 0.00, totalVpHa = 0.00;

            if (resumenPotencialMaderable != null
                    && resumenPotencialMaderable.getPotencialMaderableValoresPromedioList() != null &&
                    !resumenPotencialMaderable.getPotencialMaderableValoresPromedioList().isEmpty()) {

                for (PotencialMaderableValoresPromedioDTO e : resumenPotencialMaderable
                        .getPotencialMaderableValoresPromedioList()) {

                    Integer rows = e.getPotencialMaderableValoresPromedioDetalleList().size() * 3;

                    setearRowsColspanData(e.getNombreTipoBosque() == null ? "" : e.getNombreTipoBosque(), rows, 1,
                            table, Element.ALIGN_CENTER);
                    for (PotencialMaderableValoresPromedioDetalleDTO det : e
                            .getPotencialMaderableValoresPromedioDetalleList()) {

                        setearRowsColspanData(det.getNombreEspecie() == null ? "" : det.getNombreEspecie(), 3, 1, table,
                                Element.ALIGN_LEFT);

                        setearBodyData("N", 1, table);

                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(det.getArbolesTipobosque()), 1, 1,
                                table, Element.ALIGN_RIGHT);
                        totalN += det.getArbolesTipobosque() == null ? 0.00 : det.getArbolesTipobosque().doubleValue();

                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(det.getArbolesHa()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        totalNHa += det.getArbolesHa() == null ? 0.00 : det.getArbolesHa().doubleValue();

                        setearBodyData("AB m2", 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(det.getAreabasalTipobosque()), 1, 1,
                                table, Element.ALIGN_RIGHT);
                        totalAb += det.getAreabasalTipobosque() == null ? 0.00
                                : det.getAreabasalTipobosque().doubleValue();

                        setearRowsColspanData(convertBigDecimalToFourDecimals(det.getAreabasalHa()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        totalAbHa += det.getAreabasalHa() == null ? 0.00 : det.getAreabasalHa().doubleValue();

                        setearBodyData("Vp m3", 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(det.getVolumenTipobosque()), 1, 1,
                                table, Element.ALIGN_RIGHT);
                        totalVp += det.getVolumenTipobosque() == null ? 0.00 : det.getVolumenTipobosque().doubleValue();

                        setearRowsColspanData(convertBigDecimalToFourDecimals(det.getVolumenHa()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        totalVpHa += det.getVolumenHa() == null ? 0.00 : det.getVolumenHa().doubleValue();
                    }
                }

            }

            setearRowsColspanStatic(" ", 3, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanStatic("TOTAL", 3, 1, table, Element.ALIGN_RIGHT);
            setearBodyStatic("N", 1, table);
            setearRowsColspanData(convertDoubleToFourDecimalsSm(totalN), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanData(convertDoubleToFourDecimals(totalNHa), 1, 1, table, Element.ALIGN_RIGHT);
            setearBodyStatic("AB m2", 1, table);
            setearRowsColspanData(convertDoubleToFourDecimalsSm(totalAb), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanData(convertDoubleToFourDecimals(totalAbHa), 1, 1, table, Element.ALIGN_RIGHT);
            setearBodyStatic("Vp m3", 1, table);
            setearRowsColspanData(convertDoubleToFourDecimalsSm(totalVp), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanData(convertDoubleToFourDecimals(totalVpHa), 1, 1, table, Element.ALIGN_RIGHT);

            document.add(table);
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            /* 7.2. CORTA ANUAL PERMISIBLE (CAP) NUEVO */

            createDescripcionSubTitulo(document, "Corta Anual Permisible (CAP)");
            createDescripcionSubTitulo(document, "Por Bloque");

            ResultClassEntity volComercialPromedio = new ResultClassEntity<>();
            List<VolumenComercialPromedioCabeceraDto> lstVolComerPromedio = new ArrayList<>();
            volComercialPromedio = censoForestalDetalleService.listarVolumenComercialPromedio(idPlanManejo, "PGMF");

            if (volComercialPromedio.getData() != null) {
                lstVolComerPromedio = (List<VolumenComercialPromedioCabeceraDto>) volComercialPromedio.getData();
            }

            /* DEFINIMOS LA CORTA ANUAL PERMISIBLE POR BLOQUE */

            for (VolumenComercialPromedioCabeceraDto lst : lstVolComerPromedio) {
                table = new PdfPTable(7);
                table.setWidthPercentage(95);
                setearRowsColspanData("Bloque: " + lst.getBloquequinquenal(), 1, 5, table, Element.ALIGN_LEFT);
                setearRowsColspanData("Área Afectiva(ha): " + lst.getToTalAreaHa().toString(), 1, 2, table,
                        Element.ALIGN_LEFT);

                for (VolumenComercialPromedioDetalleDto det : lst.getDetalle()) {
                    setearRowsColspanData("Tipo de Bosque: " + det.getTipoBosque(), 1, 5, table, Element.ALIGN_LEFT);
                    setearRowsColspanData("Área (ha): " + det.getAreaHa(), 1, 2, table, Element.ALIGN_LEFT);

                    setearRowsColspanData("Especies", 1, 2, table, Element.ALIGN_CENTER);
                    setearRowsColspanData("DMC", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData("N° árboles", 1, 2, table, Element.ALIGN_CENTER);
                    setearRowsColspanData("Vcp(m3)", 1, 2, table, Element.ALIGN_CENTER);

                    setearRowsColspanData("N. común", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData("N. Cientificos", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData("(cm)", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData("ha", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData("ha", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_CENTER);

                    setearRowsColspanData("Total tipo de bosque: " + det.getTipoBosque(), 1, 3, table,
                            Element.ALIGN_LEFT);
                    setearRowsColspanData("0.0000", 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData("0.0000", 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData("0.000", 1, 1, table, Element.ALIGN_RIGHT);
                    setearRowsColspanData("0.000", 1, 1, table, Element.ALIGN_RIGHT);

                }

                document.add(table);
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);

            }

            /* FIN */

            Double sumaAreaPorc = 0.0;
            Double sumaTotalHa = 0.00;

            if (resultTipoBosque != null && resultTipoBosque.getData() != null) {
                lista7_1_3 = (List<PlanManejoGeometriaDivisionAdmResponse>) resultTipoBosque.getData();

                if (lista7_1_3 != null && !lista7_1_3.isEmpty()) {
                    createSubSubTitulo(document, "7.1.3", "Bloques quinquenales(opcional)");
                    OrdenamientoProteccionEntity request = new OrdenamientoProteccionEntity();
                    request.setIdPlanManejo(idPlanManejo);
                    request.setCodTipoOrdenamiento("PGMFAMBAPOBQ");
                    ResultEntity resultInternoDetalle = new ResultEntity();
                    OrdenamientoProteccionEntity itemOrdenDetalleBQ = new OrdenamientoProteccionEntity();
                    resultInternoDetalle = ordenamientoRepo.ListarOrdenamientoInternoDetalle(request);
                    if (resultInternoDetalle != null && resultInternoDetalle.getData() != null) {
                        itemOrdenDetalleBQ = (OrdenamientoProteccionEntity) resultInternoDetalle.getData().get(0);
                        if(itemOrdenDetalleBQ.getListOrdenamientoProteccionDet().size() > 0){
                            table = new PdfPTable(2);
                            table.setWidthPercentage(95);
                            setearRowsColspanStatic("Números de Bloque", 1, 1, table, Element.ALIGN_CENTER);
                            setearRowsColspanStatic("Periodo de Aprovechamiento (años)", 1, 1, table, Element.ALIGN_CENTER);
                            for (OrdenamientoProteccionDetalleEntity item : itemOrdenDetalleBQ.getListOrdenamientoProteccionDet()) {
                                if(item.getCodigoTipoOrdenamientoDet().equals("PGMFAMBAPOBQ")){
                                    setearRowsColspanData(item.getDescripcion(), 1, 1, table, Element.ALIGN_CENTER);
                                    setearRowsColspanData(item.getObservacion(), 1, 1, table, Element.ALIGN_CENTER);
                                }
                            }
                            document.add(table);
                            preface = new Paragraph();
                            addEmptyLine(preface, 1);
                            document.add(preface);
                        }
                    }


                    table = new PdfPTable(4);
                    float[] medidaCeldas3 = { 0.50f, 1.50f, 0.50f, 0.50f };
                    try {
                        table.setWidths(medidaCeldas3);
                    } catch (DocumentException e) {
                    }
                    table.setWidthPercentage(95);

                    setearRowsColspanStatic("Bloque", 2, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Tipo de Bosque", 2, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("AFP", 1, 2, table, Element.ALIGN_CENTER);
                    setearBodyStatic("Ha", 1, table);
                    setearBodyStatic("%", 1, table);

                    sumaTotalHa = sumaAreaPorcentajeBosque2(lista7_1_3);

                    for (PlanManejoGeometriaDivisionAdmResponse e : lista7_1_3) {

                        Map<Object, List<TipoBosqueEntity>> itemsByTeam2 = new HashMap<Object, List<TipoBosqueEntity>>();
                        itemsByTeam2 = e.getTipoBosque().stream()
                                .collect(Collectors.groupingBy(item -> item.getDescripcion()));

                        setearRowsColspanStatic(e.getNombre() == null ? "" : e.getNombre(),
                                (e.getNombre() == null ? 0 : itemsByTeam2.entrySet().size()), 1, table,
                                Element.ALIGN_CENTER);

                        for (Map.Entry<Object, List<TipoBosqueEntity>> entry : itemsByTeam2.entrySet()) {

                            setearRowsColspanData(entry.getKey().toString(), 1, 1, table, Element.ALIGN_CENTER);
                            Double sumaTipoBosque = 0.00;
                            for (TipoBosqueEntity y : entry.getValue()) {
                                sumaTipoBosque += y.getArea();
                            }
                            sumaAreaPorc = obtenerPorcentaje(sumaTipoBosque, sumaTotalHa);

                            setearRowsColspanData(convertDoubleToFourDecimalsSm(sumaTipoBosque), 1, 1, table,
                                    Element.ALIGN_RIGHT);
                            setearRowsColspanData(convertDoubleToTwoDecimals(sumaAreaPorc), 1, 1, table,
                                    Element.ALIGN_RIGHT);

                        }

                    }

                    Double totalPorcentajeQuinquenal = sumaTotalHa * 100.00 / areaTotalUMF.doubleValue();
                    Double totalAreaNoProductiva = areaTotalUMF.doubleValue() - sumaTotalHa;
                    Double porcentajeAreaNoProductiva = obtenerPorcentaje(totalAreaNoProductiva,
                            areaTotalUMF.doubleValue());

                    setearRowsColspanStatic("Total", 3, 1, table, Element.ALIGN_CENTER);

                    setearRowsColspanStatic("Total AFP de los Bosques", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic(convertDoubleToFourDecimalsSm(sumaTotalHa), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanStatic("100.00%", 1, 1, table, Element.ALIGN_CENTER);

                    setearRowsColspanStatic("Total áreas no productivas", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("", 1, 1, table, Element.ALIGN_CENTER);

                    setearRowsColspanStatic("Área total de la concesión", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic(convertBigDecimalToFourDecimalsSm(areaTotalUMF), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanStatic("", 1, 1, table, Element.ALIGN_CENTER);

                    document.add(table);
                    preface = new Paragraph();
                    addEmptyLine(preface, 1);
                    document.add(preface);
                }

            }

            createSubSubTitulo(document, "7.1.4", "Parcelas de Corta (PC)");

            resultTipoBosque = new ResultClassEntity<>();

            resultTipoBosque = planManejoGeometriaService.listarTipoBosquePorBQyPC(pgtb);

            List<PlanManejoGeometriaDivisionAdmResponse> listTipoBosque = new ArrayList<>();

            if (resultTipoBosque != null && resultTipoBosque.getData() != null) {
                listTipoBosque = (List<PlanManejoGeometriaDivisionAdmResponse>) resultTipoBosque.getData();

            }

            if (listTipoBosque != null && !listTipoBosque.isEmpty()) {
                createDescripcionSubTitulo(document, "Primera Opción");

                table = new PdfPTable(5);
                float[] medidaCeldas3 = { 0.50f, 0.50f, 1.50f, 0.50f, 0.50f };
                try {
                    table.setWidths(medidaCeldas3);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);

                setearRowsColspanStatic("Bloque", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("PC", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Tipo de Bosque", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("AFP", 1, 2, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Ha", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);

                // sumaTotalHa = sumaAreaPorcentajeBosque3(listTipoBosque);

                for (PlanManejoGeometriaDivisionAdmResponse e : listTipoBosque) {
                    int totalRowBQ = 0;

                    Map<Object, List<ParcelaCorteDto>> itemsByTeam2 = new HashMap<Object, List<ParcelaCorteDto>>();
                    itemsByTeam2 = e.getParcela().stream()
                            .collect(Collectors.groupingBy(item -> item.getDescripcion()));

                    for (Map.Entry<Object, List<ParcelaCorteDto>> entry : itemsByTeam2.entrySet()) {

                        for (ParcelaCorteDto x : entry.getValue()) {
                            for (TipoBosqueEntity y : x.getTipoBosques()) {
                                totalRowBQ++;
                            }
                        }
                    }

                    setearRowsColspanData(e.getNombre() == null ? "" : e.getNombre(), totalRowBQ, 1, table,
                            Element.ALIGN_LEFT);

                    itemsByTeam2 = new HashMap<Object, List<ParcelaCorteDto>>();
                    itemsByTeam2 = e.getParcela().stream()
                            .collect(Collectors.groupingBy(item -> item.getDescripcion()));
                    sumaTotalHa = 0.00;
                    for (Map.Entry<Object, List<ParcelaCorteDto>> entry : itemsByTeam2.entrySet()) {

                        for (ParcelaCorteDto x : entry.getValue()) {
                            for (TipoBosqueEntity y : x.getTipoBosques()) {
                                if (y.getArea() != null) {
                                    sumaTotalHa += y.getArea();
                                }

                            }
                        }

                    }

                    for (Map.Entry<Object, List<ParcelaCorteDto>> entry : itemsByTeam2.entrySet()) {

                        int totalRowPC = 0;

                        for (ParcelaCorteDto x : entry.getValue()) {
                            for (TipoBosqueEntity y : x.getTipoBosques()) {
                                totalRowPC++;
                            }
                        }

                        setearRowsColspanData(entry.getKey().toString(), totalRowPC, 1, table, Element.ALIGN_CENTER);

                        for (ParcelaCorteDto x : entry.getValue()) {
                            for (TipoBosqueEntity y : x.getTipoBosques()) {

                                Double areaBosque = (y.getArea());
                                sumaAreaPorc = obtenerPorcentaje(areaBosque, sumaTotalHa);
                                setearRowsColspanData(y.getDescripcion(), 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(convertDoubleToFourDecimalsSm(areaBosque), 1, 1, table,
                                        Element.ALIGN_RIGHT);
                                setearRowsColspanData(convertDoubleToTwoDecimals(sumaAreaPorc), 1, 1, table,
                                        Element.ALIGN_RIGHT);

                            }
                        }
                    }

                }

                setearRowsColspanStatic("Total", 1, 2, table, Element.ALIGN_RIGHT);
                setearRowsColspanStatic(convertDoubleToFourDecimalsSm(sumaTotalHa), 1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanStatic("100.00", 1, 1, table, Element.ALIGN_RIGHT);

                document.add(table);
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);

            } else {

                pgtb = new PlanManejoGeometriaTipoBosqueDto();
                pgtb.setIdPlanManejo(idPlanManejo);
                pgtb.setCodigoTipoGeometria("TPPARC");
                resultTipoBosque = planManejoGeometriaService.listarTipoBosquePorBQoPC(pgtb);

                if (resultTipoBosque != null && resultTipoBosque.getSuccess()) {

                    List<PlanManejoGeometriaDivisionAdmResponse> listaParc = (List<PlanManejoGeometriaDivisionAdmResponse>) resultTipoBosque
                            .getData();

                    if (listaParc != null && !listaParc.isEmpty()) {
                        createDescripcionSubTitulo(document, "Segunda Opción");

                        table = new PdfPTable(4);
                        float[] medidaCeldas3 = { 0.50f, 1.50f, 0.50f, 0.50f };
                        try {
                            table.setWidths(medidaCeldas3);
                        } catch (DocumentException e) {
                        }
                        table.setWidthPercentage(95);

                        setearRowsColspanStatic("PC", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Tipo de Bosque", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("AFP", 1, 2, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Ha", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);

                        sumaTotalHa = 0.00;
                        sumaTotalHa = sumaAreaPorcentajeBosque2(listaParc);
                        Double porc = 0.00;
                        for (PlanManejoGeometriaDivisionAdmResponse e : listaParc) {

                            setearRowsColspanData(e.getNombre() == null ? "" : e.getNombre(), e.getTipoBosque().size(),
                                    1, table, Element.ALIGN_LEFT);

                            for (TipoBosqueEntity x : e.getTipoBosque()) {
                                porc = obtenerPorcentaje(x.getArea(), sumaTotalHa);
                                setearRowsColspanData(x.getDescripcion(), 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(convertDoubleToFourDecimalsSm(x.getArea()), 1, 1, table,
                                        Element.ALIGN_RIGHT);
                                setearRowsColspanData(convertDoubleToTwoDecimals(porc), 1, 1, table,
                                        Element.ALIGN_RIGHT);
                            }
                        }

                        setearRowsColspanData("Total", 1, 2, table, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertDoubleToFourDecimalsSm(sumaTotalHa), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData("100.00", 1, 1, table, Element.ALIGN_RIGHT);

                        document.add(table);
                        preface = new Paragraph();
                        addEmptyLine(preface, 1);
                        document.add(preface);
                    }

                }

            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createManejoBosqueActiPrOrd");
        }

    }

    private Double sumaAreaPorcentajeBosque2(List<PlanManejoGeometriaDivisionAdmResponse> listTipoBosque) {

        Double sumaTotal = 0.0;
        for (PlanManejoGeometriaDivisionAdmResponse e : listTipoBosque) {
            for (TipoBosqueEntity x : e.getTipoBosque()) {
                if (x.getArea() != null) {
                    sumaTotal += x.getArea();
                }
            }
        }
        // sumaTotal = Math.round(sumaTotal*100.0)/100.0;
        return sumaTotal;
    }

    private Double sumaAreaPorcentajeBosque3(List<PlanManejoGeometriaDivisionAdmResponse> listTipoBosque) {

        Double sumaTotal = 0.0;
        for (PlanManejoGeometriaDivisionAdmResponse e : listTipoBosque) {
            if (e.getParcela() != null && !e.getParcela().isEmpty()) {
                for (ParcelaCorteDto x : e.getParcela()) {
                    if (x.getTipoBosques() != null && !x.getTipoBosques().isEmpty()) {
                        for (TipoBosqueEntity y : x.getTipoBosques()) {
                            if (y.getArea() != null) {
                                sumaTotal += y.getArea();
                            }
                        }
                    }
                }
            }

        }

        // sumaTotal = Math.round(sumaTotal*100.0)/100.0;
        return sumaTotal;
    }

    public PdfPTable createInfBasicaAcreditacion(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(95);

        try {

            ParametroValorEntity parametroValorEntity = new ParametroValorEntity();
            parametroValorEntity.setPrefijo("TDOCPRO");
            List<ParametroValorEntity> lista = parametroValorRepository
                    .ListarPorCodigoParametroValor(parametroValorEntity);

            List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository
                    .listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMATC");
            lstInfoAreaAcreditacionTerritorio = lstInfoAreaAcreditacionTerritorio.stream()
                    .filter(a -> a.getCodInfBasicaDet() != null && a.getCodInfBasicaDet().equals("PGMFAIBAMATC"))
                    .collect(Collectors.toList());

            setearRowsColspanStatic("Tipo de Documento", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Número", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Superficie (ha)", 1, 1, table, Element.ALIGN_LEFT);

            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAcreditacionTerritorio) {
                setearRowsColspanData(buscarTipoDocumento(lista, detalle.getReferencia()), 1, 1, table,
                        Element.ALIGN_LEFT);
                if (detalle.getReferencia().equals("TDOCPROPR")) {
                    setearRowsColspanData(detalle.getPartidaRegistral(), 1, 1, table, Element.ALIGN_LEFT);
                } else if (detalle.getReferencia().equals("TDOCPROTP")) {
                    setearRowsColspanData(detalle.getTituloPropiedad(), 1, 1, table, Element.ALIGN_LEFT);
                } else {
                    setearRowsColspanData("", 1, 1, table, Element.ALIGN_LEFT);
                }
                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(detalle.getAreaHa()), 1, 1, table,
                        Element.ALIGN_LEFT);
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfBasicaAcreditacion");
        }

        return table;
    }

    public PdfPTable createInfoAreaUbiPoliticaPGMFA(PdfWriter writer, Integer idPlanManejo, String token)
            throws Exception {

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(95);

        try {

            List<InfBasicaAereaDetalleDto> lstInfoAreaUbiPolitica = informacionBasicaRepository
                    .listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMUP");

            if (lstInfoAreaUbiPolitica != null && !lstInfoAreaUbiPolitica.isEmpty()) {
                lstInfoAreaUbiPolitica = lstInfoAreaUbiPolitica.stream().filter(
                        a -> a.getCodNombreInfBasica() != null && a.getCodNombreInfBasica().equals("PGMFAIBAMUP"))
                        .collect(Collectors.toList());
            }

            /*
             * CuencaSubCuencaDto dto = new CuencaSubCuencaDto();
             * try {
             * dto = coreCentralFeignPideApi.listarCuencaSubcuenca(token);
             * } catch (Exception e) {
             * log.error("ArchivoPGMFServiceImpl - ubicacionPolitica - listarComboCuenca"+e.
             * getMessage());
             * }
             */

            setearRowsColspanStatic("Departamento", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Provincia", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Distrito", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Cuenca", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Sub Cuenca", 1, 1, table, Element.ALIGN_LEFT);

            if (lstInfoAreaUbiPolitica != null && !lstInfoAreaUbiPolitica.isEmpty()) {
                for (InfBasicaAereaDetalleDto detalle : lstInfoAreaUbiPolitica) {

                    setearRowsColspanData(detalle.getNombreDepartamento(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getNombreProvincia(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getNombreDistrito(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getCuenca(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getSubCuenca(), 1, 1, table, Element.ALIGN_LEFT);

                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreaUbiPoliticaPGMFA");
        }

        return table;
    }

    public PdfPTable createInfoAreaCoordenadasUTMNativaPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(4);
        try {

            table.setWidthPercentage(95);
            setearRowsColspanStatic("Vértice", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Este", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Norte", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Referencia", 1, 1, table, Element.ALIGN_LEFT);
            List<VerticeResponse> lista = new ArrayList<>();
            ResultClassEntity resultadoVertice = planManejoGeometriaService.encontrarVerticesPor(idPlanManejo,
                    "TPVERTPGMFACONT");
            if (resultadoVertice.getData() != null) {
                lista = (List<VerticeResponse>) resultadoVertice.getData();
                Integer point = 1;
                for (VerticeResponse e : lista) {
                    String este = "";
                    String norte = "";
                    if (e.getVertices() != null) {
                        // Iterar sobre las propiedades de cada vértice
                        for (Object vertex : e.getVertices()) {
                            if (vertex instanceof Map) {
                                Map<String, Object> vertexMap = (Map<String, Object>) vertex;
                                Map<String, Object> propertiesGeoDto = (Map<String, Object>) vertexMap
                                        .get("properties");
                                Map<String, Object> geometry = (Map<String, Object>) vertexMap.get("geometry");

                                List<Object> listaCoordinates = (List<Object>) geometry.get("coordinates");

                                String valorVertice = "";
                                String valorReferencia = "";
                                String vertice = propertiesGeoDto.get("vertice") != null
                                        ? propertiesGeoDto.get("vertice").toString()
                                        : "";
                                if (vertice.equals(""))
                                    valorVertice = propertiesGeoDto.get("ID") != null
                                            ? propertiesGeoDto.get("ID").toString()
                                            : "";
                                else
                                    valorVertice = vertice;

                                String observacion = propertiesGeoDto.get("referencia") != null
                                        ? propertiesGeoDto.get("referencia").toString()
                                        : "";

                                if (observacion.equals(""))
                                    valorReferencia = propertiesGeoDto.get("observacion") != null
                                            ? propertiesGeoDto.get("observacion").toString()
                                            : "";
                                else
                                    valorReferencia = observacion;

                                if (listaCoordinates != null && listaCoordinates.size() > 0) {
                                    Double d = DocUtil.convertirObjectToDouble(listaCoordinates.get(0));
                                    este = DocUtil.convertDoubleToFourDecimals(d);
                                }
                                if (listaCoordinates != null && listaCoordinates.size() > 1) {
                                    Double d = DocUtil.convertirObjectToDouble(listaCoordinates.get(1));
                                    norte = DocUtil.convertDoubleToFourDecimals(d);
                                }
                                setearRowsColspanData(valorVertice, 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(este, 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(norte, 1, 1, table, Element.ALIGN_CENTER);
                                setearRowsColspanData(valorReferencia, 1, 1, table, Element.ALIGN_LEFT);
                            }
                            point++;
                        }
                    }
                }
            }

            /*
             * List<InfBasicaAereaDetalleDto> lista =
             * informacionBasicaRepository.listarInfoBasicaDetallePGMF(0,idPlanManejo,
             * "PGMFAIBAMCUAMAC");
             * if(lista!=null && !lista.isEmpty()){
             * for(InfBasicaAereaDetalleDto detalle: lista){
             * setearRowsColspanData(detalle.getPuntoVertice(), 1, 1, table,
             * Element.ALIGN_LEFT);
             * setearRowsColspanData(convertBigDecimalToFourDecimals(detalle.
             * getCoordenadaEste()), 1, 1, table, Element.ALIGN_LEFT);
             * setearRowsColspanData(convertBigDecimalToFourDecimals(detalle.
             * getCoordenadaNorte()), 1, 1, table, Element.ALIGN_LEFT);
             * setearRowsColspanData(detalle.getReferencia(), 1, 1, table,
             * Element.ALIGN_LEFT);
             * }
             * }
             */

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreaCoordenadasUTMNativaPGMFA");
        }
        return table;
    }

    public PdfPTable createInfoAreaCoordenadasUTMMFPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 20;

        // 4.3.2 Coordenadas UTM de la Unidad de Manejo Forestal de la Comunidad
        List<InfBasicaAereaDetalleDto> lstInfoAreaCoordenadasUTMMF = informacionBasicaRepository
                .listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMCUMD");

        cell = new PdfPCell(new Paragraph("Anexo o sector", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Punto", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Este (E)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Norte (N)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Referencia", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (lstInfoAreaCoordenadasUTMMF != null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaCoordenadasUTMMF) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getPuntoVertice() != null ? detalle.getPuntoVertice().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getCoordenadaEste() != null ? nf.format(detalle.getCoordenadaEste()).toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getCoordenadaNorte() != null ? nf.format(detalle.getCoordenadaNorte()).toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getReferencia() != null ? detalle.getReferencia().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createInfoAreaAccesibilidad1PGMFA_1(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 20;

        try {
            String fluvial = " ", terrestre = " ";
            // 4.4 ACCESIBILIDAD
            List<InfBasicaAereaDetalleDto> lstInfoAreaAccesibilidad = informacionBasicaRepository
                    .listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMA");

            if (lstInfoAreaAccesibilidad != null) {
                List<InfBasicaAereaDetalleDto> lstInfoAreaAccesibilidad1 = lstInfoAreaAccesibilidad.stream()
                        .filter(a -> a.getCodInfBasicaDet() != null && a.getCodInfBasicaDet().equals("PGMFAIBAMA"))
                        .collect(Collectors.toList());
                if (lstInfoAreaAccesibilidad1 != null && !lstInfoAreaAccesibilidad1.isEmpty()) {
                    /*
                     * for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAccesibilidad1) {
                     * if(detalle.getCuenca()!=null){
                     * fluvial=detalle.getCuenca().equals("Fluvial") ?"X":" ";
                     * terrestre=detalle.getCuenca().equals("Terrestre") ?"X":" ";
                     * }
                     * }
                     */
                    InfBasicaAereaDetalleDto infoAreaAccesiblidad = lstInfoAreaAccesibilidad1.get(0);
                    if (infoAreaAccesiblidad.getCuenca() != null) {
                        fluvial = infoAreaAccesiblidad.getCuenca().equals("Fluvial") ? "X"
                                : infoAreaAccesiblidad.getCuenca().equals("Ambas") ? "X" : " ";
                        terrestre = infoAreaAccesiblidad.getCuenca().equals("Terrestre") ? "X"
                                : infoAreaAccesiblidad.getCuenca().equals("Ambas") ? "X" : " ";
                    }

                }
            }
            cell = new PdfPCell(new Paragraph(
                    "Terrestre: (" + terrestre + ") \t\t\t\t\t\t\t\t" + "Fluvial: (" + fluvial + ")", contenido));
            cell.setFixedHeight(size);
            cell.setBorder(0);
            table.addCell(cell);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreaAccesibilidad1PGMFA_1");
        }

        return table;

    }

    public PdfPTable createInfoAreaAccesibilidad1PGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(95);

        try {
            // 4.4 a)

            List<InfBasicaAereaDetalleDto> lstInfoAreaAccesibilidad = informacionBasicaRepository
                    .listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMA");

            setearRowsColspanStatic("Anexo o sector", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("SubParcela", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Punto de Referencia (carretera, etc)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Vía", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Distancia (km)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Tiempo (horas)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Tipo de Vehículo", 1, 1, table, Element.ALIGN_LEFT);

            if (lstInfoAreaAccesibilidad != null) {
                List<InfBasicaAereaDetalleDto> lstInfoAreaAccesibilidad1 = lstInfoAreaAccesibilidad.stream()
                        .filter(a -> a.getCodInfBasicaDet() != null && a.getCodInfBasicaDet().equals("PGMFAIBAMA"))
                        .collect(Collectors.toList());
                if (lstInfoAreaAccesibilidad1 != null && !lstInfoAreaAccesibilidad1.isEmpty()) {
                    List<InfBasicaAereaDetalleDto> lstInfoAreaAccesibilidad2 = lstInfoAreaAccesibilidad1.stream()
                            .filter(a -> a.getCodSubInfBasicaDet() != null && a.getCodSubInfBasicaDet().equals("TAB_1"))
                            .collect(Collectors.toList());
                    if (lstInfoAreaAccesibilidad2 != null) {
                        for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAccesibilidad2) {

                            setearRowsColspanData(detalle.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getPuntoVertice(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getReferencia(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getMedioTransporte(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(
                                    String.valueOf(redondearDecimales(detalle.getDistanciaKm().doubleValue(), 1)), 1, 1,
                                    table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getTiempo(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getZonaVida(), 1, 1, table, Element.ALIGN_LEFT);
                        }
                    }

                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreaAccesibilidad1PGMFA");
        }

        return table;
    }

    public PdfPTable createInfoAreaAccesibilidad2PGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(95);

        try {
            // 4.4 b)
            List<InfBasicaAereaDetalleDto> lstInfoAreaAccesibilidad = informacionBasicaRepository
                    .listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMA");

            if (lstInfoAreaAccesibilidad != null) {
                List<InfBasicaAereaDetalleDto> lstInfoAreaAccesibilidad1 = lstInfoAreaAccesibilidad.stream()
                        .filter(a -> a.getCodInfBasicaDet() != null && a.getCodInfBasicaDet().equals("PGMFAIBAMA"))
                        .collect(Collectors.toList());
                if (lstInfoAreaAccesibilidad1 != null && !lstInfoAreaAccesibilidad1.isEmpty()) {
                    List<InfBasicaAereaDetalleDto> lstInfoAreaAccesibilidad2 = lstInfoAreaAccesibilidad1.stream()
                            .filter(a -> a.getCodSubInfBasicaDet() != null && a.getCodSubInfBasicaDet().equals("TAB_2"))
                            .collect(Collectors.toList());
                    if (lstInfoAreaAccesibilidad2 != null) {
                        for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAccesibilidad2) {

                            setearRowsColspanData(detalle.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);

                        }
                    }

                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreaAccesibilidad2PGMFA");
        }

        return table;
    }

    public PdfPTable createInfoAreaHidrografia(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(95);

        try {

            setearRowsColspanStatic("Ríos (Principales y Secundarios)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Quebradas", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Lagunas (cochas)", 1, 1, table, Element.ALIGN_LEFT);

            // 4.5.1 HIDROGRAFIA
            List<InfBasicaAereaDetalleDto> lstInfoAreaHF = informacionBasicaRepository.listarInfBasicaAerea("PGMFA",
                    idPlanManejo, "PGMFAIBAMAF");

            if (lstInfoAreaHF != null) {

                List<InfBasicaAereaDetalleDto> lstInfoAreaHidrografia = lstInfoAreaHF.stream()
                        .filter(h -> h.getCodInfBasicaDet() != null && h.getCodInfBasicaDet().equals("PGMFAIBAMAF"))
                        .collect(Collectors.toList());
                if (lstInfoAreaHidrografia != null && !lstInfoAreaHidrografia.isEmpty()) {
                    List<InfBasicaAereaDetalleDto> lstInfoAreaHidrografia1 = lstInfoAreaHidrografia.stream()
                            .filter(h -> h.getCodSubInfBasicaDet() != null && h.getCodSubInfBasicaDet().equals("TAB_1"))
                            .collect(Collectors.toList());
                    if (lstInfoAreaHidrografia1 != null) {
                        for (InfBasicaAereaDetalleDto detalle : lstInfoAreaHidrografia1) {

                            setearRowsColspanData(detalle.getNombreRio(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getNombreQuebrada(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getNombreLaguna(), 1, 1, table, Element.ALIGN_LEFT);

                        }
                    }

                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreaHidrografia");
        }

        return table;
    }

    public PdfPTable createInfoAreaFisiografia(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(95);

        try {
            // 4.5.2 FISIOGRAFIA
            List<InfBasicaAereaDetalleDto> lstInfoAreaHF = informacionBasicaRepository.listarInfBasicaAerea("PGMFA",
                    idPlanManejo, "PGMFAIBAMAF");

            setearRowsColspanStatic("Unidades Fisiográficas", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Especificaciones (pendiente/altura)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Área aproximada (ha)", 1, 1, table, Element.ALIGN_LEFT);

            BigDecimal sumaArea = new BigDecimal(0);
            if (lstInfoAreaHF != null) {
                List<InfBasicaAereaDetalleDto> lstInfoAreaFisiografia = lstInfoAreaHF.stream()
                        .filter(h -> h.getCodInfBasicaDet() != null && h.getCodInfBasicaDet().equals("PGMFAIBAMAF"))
                        .collect(Collectors.toList());
                if (lstInfoAreaFisiografia != null && !lstInfoAreaFisiografia.isEmpty()) {
                    List<InfBasicaAereaDetalleDto> lstInfoAreaFisiografia1 = lstInfoAreaFisiografia.stream()
                            .filter(h -> h.getCodSubInfBasicaDet() != null && h.getCodSubInfBasicaDet().equals("TAB_2"))
                            .collect(Collectors.toList());
                    if (lstInfoAreaFisiografia1 != null) {
                        for (InfBasicaAereaDetalleDto detalle : lstInfoAreaFisiografia1) {

                            setearRowsColspanData(detalle.getReferencia(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(convertBigDecimalToFourDecimals(detalle.getAreaHa()), 1, 1, table,
                                    Element.ALIGN_LEFT);
                            sumaArea = sumaArea.add(detalle.getAreaHa());
                        }

                        setearRowsColspanStatic("Total", 1, 2, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic(convertBigDecimalToFourDecimals(sumaArea), 1, 1, table,
                                Element.ALIGN_LEFT);

                    }
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreaFisiografia");
        }

        return table;
    }

    public PdfPTable createInfoAreaFaunaPGMFA_0(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(95);

        try {

            // 4.6.0 FAUNA SILVESTRE - fauna silvestre
            List<InfBasicaAereaDetalleDto> lstInfoAreaFAU = informacionBasicaRepository.listarInfBasicaAerea("PGMFA",
                    idPlanManejo, "PGMFAIBAMAB");

            lstInfoAreaFAU = lstInfoAreaFAU.stream()
                    .filter(c -> c.getCodSubInfBasicaDet() != null && c.getCodSubInfBasicaDet().equals("TAB_0"))
                    .collect(Collectors.toList());

            String data = "";
            if (lstInfoAreaFAU != null && !lstInfoAreaFAU.isEmpty()) {
                data = lstInfoAreaFAU.get(0).getDescripcion();

            }
            setearRowsColspanData(data, 1, 1, table, Element.ALIGN_LEFT);

            /*
             * setearRowsColspanStatic("Nombre científico", 1, 1, table,
             * Element.ALIGN_LEFT);
             * setearRowsColspanStatic("Nombre común", 1, 1, table, Element.ALIGN_LEFT);
             * setearRowsColspanStatic("Estado", 1, 1, table, Element.ALIGN_LEFT);
             * setearRowsColspanStatic("Familia", 1, 1, table, Element.ALIGN_LEFT);
             * 
             * EspecieFaunaEntity especieFauna = new EspecieFaunaEntity();
             * especieFauna = new EspecieFaunaEntity();
             * //especieFauna.setIdEspecie(null);
             * especieFauna.setNombreComun("");
             * especieFauna.setNombreCientifico("");
             * especieFauna.setAutor(null);
             * especieFauna.setFamilia(null);
             * especieFauna.setPageNum(0);
             * especieFauna.setPageSize(0);
             * ResultEntity ent = corecentral.ListaEspecieFaunaPorFiltro(especieFauna);
             * List<EspecieFaunaEntity> comboListFauna = new ArrayList<>();
             * if (ent!=null) {
             * comboListFauna = ent.getData();
             * }
             * if(lstInfoAreaFAU!=null) {
             * for (InfBasicaAereaDetalleDto detalle : lstInfoAreaFAU) {
             * if ((detalle.getNombreCientifico()!=null &&
             * !detalle.getNombreCientifico().equals("")) || (detalle.getNombreComun()!=null
             * && !detalle.getNombreCientifico().equals(""))) {
             * setearRowsColspanData(detalle.getNombreCientifico(), 1, 1, table,
             * Element.ALIGN_LEFT);
             * setearRowsColspanData(detalle.getNombreComun(), 1, 1, table,
             * Element.ALIGN_LEFT);
             * setearRowsColspanData(buscarEspecieFauna(comboListFauna,
             * detalle.getIdFauna()), 1, 1, table, Element.ALIGN_LEFT);
             * setearRowsColspanData(detalle.getFamilia(), 1, 1, table, Element.ALIGN_LEFT);
             * }
             * }
             * }
             * 
             * } catch (Exception e) {
             * log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreaFaunaPGMFA_2");
             * }
             */

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreaFaunaPGMFA_0");
        }

        return table;
    }

    public PdfPTable createInfoAreaFaunaPGMFA_1(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(95);

        try {
            // 4.6.1 FAUNA SILVESTRE - nuevas especies
            ResultClassEntity<List<FaunaEntity>> lstInfoAreaFAU = informacionBasicaRepository.obtenerFauna(idPlanManejo,
                    "", "", "", "", "", "PGMFA");

            setearRowsColspanStatic("Nombre Científico", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Nombre Común", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Nombre Familia", 1, 1, table, Element.ALIGN_LEFT);
            if (lstInfoAreaFAU != null) {
                List<FaunaEntity> listaFauna = lstInfoAreaFAU.getData();

                if (listaFauna != null && !listaFauna.isEmpty()) {
                    for (FaunaEntity detalle : listaFauna) {
                        setearRowsColspanData(detalle.getNombreCientifico(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getNombre(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getFamilia(), 1, 1, table, Element.ALIGN_LEFT);
                    }
                }

            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreaFaunaPGMFA_1");
        }

        return table;
    }

    public PdfPTable createInfoAreaFaunaPGMFA_2(PdfWriter writer, Integer idPlanManejo, String token) throws Exception {

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(95);

        try {

            // 4.6.1 FAUNA SILVESTRE - fauna silvestre
            List<InfBasicaAereaDetalleDto> lstInfoAreaFAU = informacionBasicaRepository.listarInfBasicaAerea("PGMFA",
                    idPlanManejo, "PGMFAIBAMAB");
            lstInfoAreaFAU = lstInfoAreaFAU.stream()
                    .filter(c -> c.getCodSubInfBasicaDet() != null && c.getCodSubInfBasicaDet().equals("TAB_1"))
                    .collect(Collectors.toList());

            setearRowsColspanStatic("Nombre científico", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Nombre común", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Estado", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Familia", 1, 1, table, Element.ALIGN_LEFT);

            EspecieFaunaRequest especieFauna = new EspecieFaunaRequest();
            // especieFauna.setIdEspecie(null);
            especieFauna.setNombreComun("");
            especieFauna.setNombreCientifico("");
            especieFauna.setAutor(null);
            especieFauna.setFamilia(null);
            especieFauna.setPageNum(0);
            especieFauna.setPageSize(0);

            Gson gson = new Gson();
            List<EspecieFaunaEntity> comboListFauna = new ArrayList<>();
            ResultEntity responseApiExt = serExt.ejecutarServicio(
                    urlCoreCentral + "coreCentral/listaPorFiltroEspecieFauna", gson.toJson(especieFauna), token);
            ResultEntity resultApiExt = gson.fromJson(responseApiExt.getMessage(), ResultEntity.class);

            comboListFauna = (List<EspecieFaunaEntity>) resultApiExt.getData().stream()
                    .map(item -> {
                        Map<Object, Object> val = (Map<Object, Object>) item;

                        EspecieFaunaEntity dto = new EspecieFaunaEntity();
                        dto.setIdEspecie(((Double) val.get("idEspecie")).shortValue());

                        dto.setNombreComun((String) val.get("nombreComun"));
                        dto.setNombreCientifico((String) val.get("nombreCientifico"));
                        dto.setAutor((String) val.get("autor"));
                        dto.setFamilia((String) val.get("familia"));
                        dto.setAmenaza((String) val.get("categoriaAmenaza"));
                        dto.setCites((String) val.get("cites"));
                        dto.setNombreNativo((String) val.get("nombreNativo"));
                        // dto.setTotalRecord(((Double) val.get("totalRecord")).intValue());
                        return dto;
                    })
                    .collect(Collectors.toList());

            if (lstInfoAreaFAU != null) {
                for (InfBasicaAereaDetalleDto detalle : lstInfoAreaFAU) {
                    if ((detalle.getNombreCientifico() != null && !detalle.getNombreCientifico().equals(""))
                            || (detalle.getNombreComun() != null && !detalle.getNombreCientifico().equals(""))) {
                        setearRowsColspanData(detalle.getNombreCientifico(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getNombreComun(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(buscarEspecieFauna(comboListFauna, detalle.getIdFauna()), 1, 1, table,
                                Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getFamilia(), 1, 1, table, Element.ALIGN_LEFT);
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreaFaunaPGMFA_2");
        }

        return table;
    }

    public PdfPTable createInfoAreaTipoBosquePGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(3);
        Map<Object, List<PlanManejoGeometriaEntity>> itemsByTeam = new HashMap<Object, List<PlanManejoGeometriaEntity>>();
        try {

            PlanManejoGeometriaEntity p = new PlanManejoGeometriaEntity();
            p.setIdPlanManejo(idPlanManejo);
            p.setTipoGeometria("TGTIPBOSQ");
            ResultClassEntity data = planManejoGeometriaRepository.listarPlanManejoGeometria(p);

            List<PlanManejoGeometriaEntity> objList = new ArrayList<PlanManejoGeometriaEntity>();

            if (data != null && data.getSuccess()) {
                objList = (List<PlanManejoGeometriaEntity>) data.getData();
                // objList = objList.stream().filter(c -> c.getTipoGeometria()!=null &&
                // c.getTipoGeometria().equals("TGTIPBOSQ") ).collect(Collectors.toList());
            }

            float[] medidaCeldas = { 1.40f, 1.40f, 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Tipo Bosque", 1, table);
            setearBodyStatic("Área (ha)", 1, table);
            setearBodyStatic("%", 1, table);

            Double sumaTotal = sumaAreaGeometria(objList);
            Double sumaPorc = 0.0;
            Double porc = 0.0;

            itemsByTeam = objList.stream().collect(Collectors.groupingBy(item -> item.getNombreCapa()));

            Double area = 0.0;
            for (Map.Entry<Object, List<PlanManejoGeometriaEntity>> entry : itemsByTeam.entrySet()) {
                setearRowsColspanData((entry.getKey() != null ? entry.getKey().toString() : ""), 1, 1, table,
                        Element.ALIGN_LEFT);
                area = 0.0;
                for (PlanManejoGeometriaEntity e : entry.getValue()) {
                    area += e.getArea() != null ? e.getArea() : 0;
                }
                porc = obtenerPorcentaje(area, sumaTotal);

                setearRowsColspanData(convertDoubleToFourDecimalsSm(area), 1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertDoubleToTwoDecimals(porc), 1, 1, table, Element.ALIGN_RIGHT);

                sumaPorc += porc;
            }
            setearBodyStatic("Total", 1, table);
            setearRowsColspanData(convertDoubleToFourDecimalsSm(sumaTotal), 1, 1, table, Element.ALIGN_RIGHT);
            setearRowsColspanData("100.00", 1, 1, table, Element.ALIGN_RIGHT);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - aspectoTipoBosque" + e.getMessage());
            e.printStackTrace();
        }

        return table;

    }

    public PdfPTable createCaractInventarioForestalPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(2);
        PotencialProduccionForestalEntity objFPM = new PotencialProduccionForestalEntity();
        PotencialProduccionForestalEntity objIFRF = new PotencialProduccionForestalEntity();
        try {

            table.setWidthPercentage(95);

            List<PotencialProduccionForestalEntity> list1 = new ArrayList<>();
            List<PotencialProduccionForestalEntity> list2 = new ArrayList<>();

            List<PotencialProduccionForestalEntity> listPotencialProduccion = potencialProduccionForestalRepository
                    .ListarPotencialProducForestal(idPlanManejo, "PGMFA", null, null);

            list1 = listPotencialProduccion.stream()
                    .filter(c -> c.getCodigoSubTipoPotencialProdForestal() != null
                            && c.getCodigoSubTipoPotencialProdForestal().equals("PGMFCFFMPPRFMCIFPM"))
                    .collect(Collectors.toList());

            list2 = listPotencialProduccion.stream()
                    .filter(c -> c.getCodigoSubTipoPotencialProdForestal() != null
                            && c.getCodigoSubTipoPotencialProdForestal().equals("PGMFCFFMPPRFMCIFRF"))
                    .collect(Collectors.toList());

            if (list1 != null && !list1.isEmpty()) {
                objFPM = list1.get(0);
            }

            if (list2 != null && !list2.isEmpty()) {
                objIFRF = list2.get(0);
            }

            setearRowsColspanData("N° Parcelas", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanData(objFPM.getNroParcela() != null ? objFPM.getNroParcela().toString() : "", 1, 1, table,
                    Element.ALIGN_RIGHT);

            setearRowsColspanData("Tamaño de parcela para potencial maderable(ha)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanData(objFPM.getTamanioParcela() != null ? objFPM.getTamanioParcela().toString() : "", 1, 1,
                    table, Element.ALIGN_RIGHT);

            setearRowsColspanData("Área Total Inventariada para potencial Maderable(ha)", 1, 1, table,
                    Element.ALIGN_LEFT);
            setearRowsColspanData(
                    objFPM.getTotalAreaInventariada() != null ? objFPM.getTotalAreaInventariada().toString() : "", 1, 1,
                    table, Element.ALIGN_RIGHT);

            setearRowsColspanData("Tamaño de parcela para regeneración de fustales(ha)", 1, 1, table,
                    Element.ALIGN_LEFT);
            setearRowsColspanData(objIFRF.getTamanioParcela() != null ? objIFRF.getTamanioParcela().toString() : "", 1,
                    1, table, Element.ALIGN_RIGHT);

            setearRowsColspanData("Área muestreada para regeneración de fustales (ha)", 1, 1, table,
                    Element.ALIGN_LEFT);
            setearRowsColspanData(objIFRF.getAreaMuestreada() != null ? objIFRF.getAreaMuestreada().toString() : "", 1,
                    1, table, Element.ALIGN_RIGHT);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createCaractInventarioForestalPGMFA" + e.getMessage());
            e.printStackTrace();
        }

        return table;

    }

    public PdfPTable createInfoAreCaracComunidadCabecera(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
        float[] values = new float[2];
        values[0] = 60;
        values[1] = 150;
        table.setWidths(values);
        PdfPCell cell;

        try {
            // 4.7 Aspectos socioeconómicos
            List<InfBasicaAereaDetalleDto> lstInfoAreaAspectosSocio = informacionBasicaRepository
                    .listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMAS");
            if (lstInfoAreaAspectosSocio != null) {
                List<InfBasicaAereaDetalleDto> lstCaracCom = lstInfoAreaAspectosSocio.stream()
                        .filter(c -> c.getCodInfBasicaDet() != null && c.getCodInfBasicaDet().equals("PGMFAIBAMAS"))
                        .collect(Collectors.toList());
                if (lstCaracCom != null && !lstCaracCom.isEmpty()) {

                    List<InfBasicaAereaDetalleDto> lstCaracCom1 = lstCaracCom.stream()
                            .filter(c -> c.getCodSubInfBasicaDet().equals("TAB_CAB")).collect(Collectors.toList());
                    if (lstCaracCom1 != null && !lstCaracCom1.isEmpty()) {
                        InfBasicaAereaDetalleDto cabecera = lstCaracCom1.get(0);

                        setearRowsColspanData("N° de personas empadronadas:  ", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData("N° de personas que trabajan:  ", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(cabecera.getIdFlora().toString(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(cabecera.getIdFauna().toString(), 1, 1, table, Element.ALIGN_LEFT);

                    }
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreCaracComunidadCabecera");
        }

        return table;
    }

    public PdfPTable createInfoAreCaracComunidad(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(95);

        try {
            // 4.7 Aspectos socioeconómicos
            List<InfBasicaAereaDetalleDto> lstInfoAreaAspectosSocio = informacionBasicaRepository
                    .listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMAS");

            setearRowsColspanStatic("Principales Actividades Económicas", 1, 1, table, Element.ALIGN_LEFT);

            if (lstInfoAreaAspectosSocio != null) {
                // 4.7.1 Caracterización de la Comunidad 14
                List<InfBasicaAereaDetalleDto> lstCaracCom = lstInfoAreaAspectosSocio.stream()
                        .filter(c -> c.getCodInfBasicaDet() != null && c.getCodInfBasicaDet().equals("PGMFAIBAMAS"))
                        .collect(Collectors.toList());
                if (lstCaracCom != null && !lstCaracCom.isEmpty()) {
                    List<InfBasicaAereaDetalleDto> lstCaracCom1 = lstCaracCom.stream()
                            .filter(c -> c.getCodSubInfBasicaDet() != null && c.getCodSubInfBasicaDet().equals("TAB_1"))
                            .collect(Collectors.toList());
                    if (lstCaracCom1 != null && !lstCaracCom1.isEmpty()) {
                        for (InfBasicaAereaDetalleDto detalle : lstCaracCom1) {
                            setearRowsColspanData(detalle.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                        }
                    }

                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreCaracComunidad");
        }
        return table;
    }

    public PdfPTable createInfoAreInfraEstructurasPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(95);

        try {
            // 4.7 Aspectos socioeconómicos
            List<InfBasicaAereaDetalleDto> lstInfoAreaAspectosSocio = informacionBasicaRepository
                    .listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMAS");

            setearRowsColspanStatic("Infraestructura", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Este", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Norte", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Zona UTM", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Referencia", 1, 1, table, Element.ALIGN_LEFT);

            if (lstInfoAreaAspectosSocio != null) {
                // 4.7.2 Infraestructura de Servicios 15
                List<InfBasicaAereaDetalleDto> lstInfra = lstInfoAreaAspectosSocio.stream()
                        .filter(c -> c.getCodInfBasicaDet() != null && c.getCodInfBasicaDet().equals("PGMFAIBAMAS"))
                        .collect(Collectors.toList());
                if (lstInfra != null && !lstInfra.isEmpty()) {
                    List<InfBasicaAereaDetalleDto> lstInfra1 = lstInfra.stream()
                            .filter(c -> c.getCodSubInfBasicaDet() != null && c.getCodSubInfBasicaDet().equals("TAB_2"))
                            .collect(Collectors.toList());
                    if (lstInfra1 != null && !lstInfra1.isEmpty()) {
                        for (InfBasicaAereaDetalleDto detalle : lstInfra1) {

                            setearRowsColspanData(detalle.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(convertBigDecimalToFourDecimals(detalle.getCoordenadaEste()), 1, 1,
                                    table, Element.ALIGN_LEFT);
                            setearRowsColspanData(convertBigDecimalToFourDecimals(detalle.getCoordenadaNorte()), 1, 1,
                                    table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getZonaVida(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getReferencia(), 1, 1, table, Element.ALIGN_LEFT);
                        }
                    }

                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreInfraEstructurasPGMFA");
        }

        return table;
    }

    public PdfPTable createInfoAreAnteUsoPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(95);

        try {
            // 4.7 Aspectos socioeconómicos
            List<InfBasicaAereaDetalleDto> lstInfoAreaAspectosSocio = informacionBasicaRepository
                    .listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMAS");

            setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Especies Extraídas", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_LEFT);

            if (lstInfoAreaAspectosSocio != null) {
                // 4.7.3 Antecedentes de uso del bosque e identificación de conflictos
                // a 16
                List<InfBasicaAereaDetalleDto> lstAnteUso = lstInfoAreaAspectosSocio.stream()
                        .filter(c -> c.getCodInfBasicaDet() != null && c.getCodInfBasicaDet().equals("PGMFAIBAMAS"))
                        .collect(Collectors.toList());
                if (lstAnteUso != null && !lstAnteUso.isEmpty()) {
                    List<InfBasicaAereaDetalleDto> lstAnteUso1 = lstAnteUso.stream()
                            .filter(c -> c.getCodSubInfBasicaDet() != null && c.getCodSubInfBasicaDet().equals("TAB_3"))
                            .collect(Collectors.toList());
                    if (lstAnteUso1 != null && !lstAnteUso1.isEmpty()) {
                        for (InfBasicaAereaDetalleDto detalle : lstAnteUso1) {
                            setearRowsColspanData(detalle.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getNombreLaguna(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getReferencia(), 1, 1, table, Element.ALIGN_LEFT);
                        }
                    }

                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreAnteUsoPGMFA");
        }
        return table;
    }

    public PdfPTable createInfoAreConflictoPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
        try {
            // 4.7 Aspectos socioeconómicos
            List<InfBasicaAereaDetalleDto> lstInfoAreaAspectosSocio = informacionBasicaRepository
                    .listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMAS");

            setearRowsColspanStatic("Conflicto", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Propuesta de solución", 1, 1, table, Element.ALIGN_LEFT);

            if (lstInfoAreaAspectosSocio != null) {
                // 4.7.3 Antecedentes de uso del bosque e identificación de conflictos
                // b 17
                List<InfBasicaAereaDetalleDto> lstConflic = lstInfoAreaAspectosSocio.stream()
                        .filter(c -> c.getCodInfBasicaDet() != null && c.getCodInfBasicaDet().equals("PGMFAIBAMAS"))
                        .collect(Collectors.toList());
                if (lstConflic != null && !lstConflic.isEmpty()) {
                    List<InfBasicaAereaDetalleDto> lstConflic1 = lstConflic.stream()
                            .filter(c -> c.getCodSubInfBasicaDet() != null && c.getCodSubInfBasicaDet().equals("TAB_4"))
                            .collect(Collectors.toList());
                    if (lstConflic1 != null) {
                        for (InfBasicaAereaDetalleDto detalle : lstConflic1) {
                            setearRowsColspanData(detalle.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                            setearRowsColspanData(detalle.getReferencia(), 1, 1, table, Element.ALIGN_LEFT);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createInfoAreConflictoPGMFA");
        }
        return table;
    }

    public PdfPTable createOrdenamientoInternoPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        Map<Object, List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity>> itemsByTeam = new HashMap<Object, List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity>>();
        try {

            table.setWidthPercentage(95);
            float[] values = new float[3];
            values[0] = 150;
            values[1] = 50;
            values[2] = 50;
            table.setWidths(values);

            List<OrdenamientoProteccionEntity> objList = new ArrayList<>();

            OrdenamientoProteccionEntity ordenaRequest = new OrdenamientoProteccionEntity();
            ordenaRequest.setIdPlanManejo(idPlanManejo);
            ordenaRequest.setCodTipoOrdenamiento("PGMFA");
            ResultEntity resultEntity = ordenamientoRepo.ListarOrdenamientoInterno(ordenaRequest);

            setearRowsColspanStatic("Categoría de ordenamiento de la UMF", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Área (ha)", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);

            if (resultEntity != null && resultEntity.getIsSuccess()) {
                objList = resultEntity.getData();
            }

            if (objList != null && !objList.isEmpty() && objList.get(0) != null &&
                    objList.get(0).getListOrdenamientoProteccionDet() != null &&
                    !objList.get(0).getListOrdenamientoProteccionDet().isEmpty()) {

                List<OrdenamientoProteccionDetalleEntity> listaDetalle = new ArrayList<>();
                listaDetalle = objList.get(0).getListOrdenamientoProteccionDet().stream()
                        .filter(a -> a.getCodigoTipoOrdenamientoDet().equals("PGMFADET")
                                && a.getIdOrdenamientoProteccionDet() > 0)
                        .collect(Collectors.toList());

                // if (listaDetalle.isEmpty()) {
                if (listaDetalle.size() == 0) {
                    ParametroDto dto = new ParametroDto();
                    dto.setPrefijo("CATORD");
                    List<ParametroEntity> listParat = genericoRepository.listarParametroPorPrefijo(dto);

                    listParat = listParat.stream().filter(a -> a.getCodigo().equals("CATORD") && !a.getValorTerciario().equals("TPORDCCNNPP"))
                            .collect(Collectors.toList());

                    OrdenamientoProteccionDetalleEntity det = new OrdenamientoProteccionDetalleEntity();
                    for (ParametroEntity parametro : listParat) {
                        det = new OrdenamientoProteccionDetalleEntity();
                        det.setCategoria(parametro.getValorPrimario());
                        det.setCodigoTipoOrdenamientoDet(parametro.getValorTerciario());
                        det.setObservacionDetalle("");
                        det.setAreaHA(null);
                        det.setAreaHAPorcentaje(null);
                        det.setObservacion("");
                        det.setIdOrdenamientoProteccionDet(0);
                        listaDetalle.add(det);
                    }
                }

                GeometriaEspacialRequest geometriaEspacial = new GeometriaEspacialRequest();
                geometriaEspacial.setIdPlanManejo(idPlanManejo);
                List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity> listaGeometriaEspacial = repositorioPlanManejoGeometria
                        .listarGeometriaEspacial(dataSource, geometriaEspacial);

                Double sumaTotalSuperficie = 0.0;
                Double porc = 0.0;

                if (listaGeometriaEspacial != null && !listaGeometriaEspacial.isEmpty()) {
                    List<String> tiposBuscados = Arrays.asList("TPDEFORESTADA", "TPPROTECCION", "TPAPROVEFECTIVA",
                            "TPBOSQUEPRIMARIO", "TPBOSQUESECUNDARIO"/*, "TPORDCCNNPP"*/);
                    listaGeometriaEspacial = listaGeometriaEspacial.stream()
                            .filter(a -> tiposBuscados.contains(a.getTipoGeometria())).collect(Collectors.toList());

                    itemsByTeam = listaGeometriaEspacial.stream()
                            .collect(Collectors.groupingBy(item -> item.getNombreCapa()));

                    Double superficie = 0.0;
                    for (Map.Entry<Object, List<pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity>> element : itemsByTeam
                            .entrySet()) {
                        superficie = 0.0;
                        for (pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity value : element
                                .getValue()) {
                            superficie += value.getSuperficie() != null ? value.getSuperficie() : 0;
                        }
                        for (OrdenamientoProteccionDetalleEntity ordenamiento : listaDetalle) {
                            if (ordenamiento.getCodigoTipoOrdenamientoDet()
                                    .equals(element.getValue().get(0).getTipoGeometria())) {
                                ordenamiento.setAreaHA(BigDecimal.valueOf(superficie / 10000));
                            }
                        }
                    }

                    for (OrdenamientoProteccionDetalleEntity ordenamiento2 : listaDetalle) {
                        sumaTotalSuperficie += ordenamiento2.getAreaHA() != null
                                ? ordenamiento2.getAreaHA().doubleValue()
                                : 0;
                    }
                }

                for (OrdenamientoProteccionDetalleEntity detalle : listaDetalle) {
                    setearRowsColspanData(detalle.getCategoria(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(detalle.getAreaHA()), 1, 1, table,
                            Element.ALIGN_RIGHT);

                    porc = obtenerPorcentaje(detalle.getAreaHA() != null ? detalle.getAreaHA().doubleValue() : 0,
                            sumaTotalSuperficie);

                    setearRowsColspanData(convertDoubleToTwoDecimals(porc), 1, 1, table, Element.ALIGN_RIGHT);
                }
                setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(convertDoubleToFourDecimalsSm(sumaTotalSuperficie), 1, 1, table,
                        Element.ALIGN_RIGHT);
                setearRowsColspanData("100.00", 1, 1, table, Element.ALIGN_RIGHT);
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createOrdenamientoInternoPGMFA");
        }

        return table;
    }

    public PdfPTable createPotencialProduccion1aPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPCell cell;
        int size = 20;

        // 6. Potencial de Produccion del Recurso Forestal
        List<PotencialProduccionForestalEntity> lst = potencialProduccionForestalRepository
                .ListarPotencialProducForestal(idPlanManejo, "PGMFA", null, null);

        int contador = 0;
        if (lst != null) {
            List<PotencialProduccionForestalEntity> lst1a = lst.stream()
                    .filter(a -> a.getCodigoSubTipoPotencialProdForestal().equals("PGMFAA"))
                    .collect(Collectors.toList());
            if (lst1a != null) {
                for (PotencialProduccionForestalEntity detalle : lst1a) {

                    List<PotencialProduccionForestalDto> lstListaDetalle = new ArrayList<>();
                    if (lst1a.size() > 0) {
                        PotencialProduccionForestalEntity PGMFEVALI = lst1a.get(contador);
                        lstListaDetalle = PGMFEVALI.getListPotencialProduccion();
                    }
                    contador++;
                }
            }

        }
        PdfPTable table = new PdfPTable(contador + 2);
        table.setWidthPercentage(95);
        System.out.println(contador);

        return table;
    }

    public PdfPTable createActividadesOrdenamientoManejoBosque(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 20;

        // 7. MANEJO DEL BOSQUE ORDENAMIENTO INTERNO
        // 7.1 Actividades principales según ordenamiento 23 PGMFAMBAPO,PGMFAMBAPO
        ManejoBosqueEntity oManejoBosque = manejoBosqueRepository
                .ListarManejoBosque(idPlanManejo, "PGMFA", "PGMFAMBAPO", "PGMFAMBDSM", null, null).get(0);

        cell = new PdfPCell(new Paragraph("Categoría de ordenamiento", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Actividades Principales", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (oManejoBosque != null) {
            ManejoBosqueEntity o71 = SerializationUtils.clone(oManejoBosque);
            if (o71 != null) {
                o71.setListManejoBosqueDetalle(o71.getListManejoBosqueDetalle().stream()
                        .filter(p -> p.getCodtipoManejoDet().contains("PGMFAMBAPO")).collect(Collectors.toList()));
                if (o71 != null && o71.getListManejoBosqueDetalle() != null) {
                    for (ManejoBosqueDetalleEntity detalle : o71.getListManejoBosqueDetalle()) {
                        cell = new PdfPCell(new Paragraph(
                                detalle.getOrdenamiento() != null ? detalle.getOrdenamiento().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getActividad() != null ? detalle.getActividad().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createSistemasManejoManejoBosquePGMFA_Cabecera_712(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 40;

        // 7.1 Actividades principales según ordenamiento 23 PGMFAMBAPO,PGMFAMBAPO
        ManejoBosqueEntity oManejoBosque = manejoBosqueRepository
                .ListarManejoBosque(idPlanManejo, "PGMFA", "PGMFAMBAPO", "PGMFAMBDSM", null, null).get(0);
        if (oManejoBosque != null) {
            ManejoBosqueEntity o711 = SerializationUtils.clone(oManejoBosque);
            if (o711 != null) {
                o711.setListManejoBosqueDetalle(o711.getListManejoBosqueDetalle().stream()
                        .filter(p -> p.getCodtipoManejoDet().contains("PGMFAMBDPF")).collect(Collectors.toList()));
                if (o711 != null && o711.getListManejoBosqueDetalle() != null) {
                    ManejoBosqueDetalleEntity mbd_cab = o711.getListManejoBosqueDetalle()
                            .get(o711.getListManejoBosqueDetalle().size() - 1);
                    if (mbd_cab != null) {
                        cell = new PdfPCell(new Paragraph("20 años: ", subTitulo2));
                        cell.setFixedHeight(size);
                        cell.setBorder(0);
                        table.addCell(cell);
                        if (mbd_cab.getCodOpcion().equals("0")) {
                            cell = new PdfPCell(new Paragraph("( X )", contenido));
                        } else {
                            cell = new PdfPCell(new Paragraph("(   )", contenido));
                        }
                        cell.setFixedHeight(size);
                        cell.setBorder(0);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Otro (Justificar): ", subTitulo2));
                        cell.setFixedHeight(size);
                        cell.setBorder(0);
                        table.addCell(cell);
                        if (mbd_cab.getCodOpcion().equals("1")) {
                            cell = new PdfPCell(new Paragraph("( X )", contenido));
                        } else {
                            cell = new PdfPCell(new Paragraph("(   )", contenido));
                        }
                        cell.setFixedHeight(size);
                        cell.setBorder(0);
                        table.addCell(cell);
                        if (mbd_cab.getCodOpcion().equals("1")) {
                            cell = new PdfPCell(new Paragraph(
                                    mbd_cab.getDescripcionOrd() != null ? mbd_cab.getDescripcionOrd().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            cell.setBorder(0);
                            cell.setColspan(2);
                            table.addCell(cell);
                        }

                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createMetodoAprovechamientoPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);

        try {
            table.setWidthPercentage(95);

            // 7.2.1 Metodos de aprovechamiento
            setearRowsColspanDataNoBorde("Método de Aprovechamiento", 1, 3, table, 0);

            List<ManejoBosqueEntity> listaManejoBosque = manejoBosqueRepository.ListarManejoBosque(idPlanManejo,
                    "PGMFA", null, null, null, null);

            List<ManejoBosqueDetalleEntity> listaDetalleManejoBosque = new ArrayList<>();
            ManejoBosqueEntity manejoBosque = new ManejoBosqueEntity();
            boolean checkManual = false;
            boolean checkMecanizado = false;
            boolean checkMixto = false;

            if (listaManejoBosque != null && !listaManejoBosque.isEmpty()) {

                listaManejoBosque = listaManejoBosque.stream()
                        .filter(p -> p.getIdPlanManejo() != null && p.getSubCodigoManejo().contains("PGMFAAPRO"))
                        .collect(Collectors.toList());

                if (!listaManejoBosque.isEmpty()) {
                    manejoBosque = listaManejoBosque.get(0);
                    listaDetalleManejoBosque = manejoBosque.getListManejoBosqueDetalle().stream()
                            .filter(d -> (d.getCodtipoManejoDet().contains("PGMFAMBMA"))).collect(Collectors.toList());

                    if (!listaDetalleManejoBosque.isEmpty()) {
                        String[] metodos = listaDetalleManejoBosque.get(0).getIdtipoMetodoAprov().split(",");
                        for (String met : metodos) {
                            if (met.equals("1")) {
                                checkManual = true;
                            }
                            if (met.equals("2")) {
                                checkMecanizado = true;
                            }
                            if (met.equals("3")) {
                                checkMixto = true;
                            }
                        }
                        setearRowsColspanDataNoBorde("Manual " + (checkManual ? "(X)" : "( )"), 1, 1, table, 0);
                        setearRowsColspanDataNoBorde("Mecanizado " + (checkMecanizado ? "(X)" : "( )"), 1, 1, table, 0);
                        setearRowsColspanDataNoBorde("Mixto " + (checkMixto ? "(X)" : "( )"), 1, 1, table, 0);
                    } else {
                        listaDetalleManejoBosque = manejoBosque.getListManejoBosqueDetalle().stream()
                                .filter(d -> (d.getCodtipoManejoDet().contains("PGMFAMBIAT")))
                                .collect(Collectors.toList());
                        if (!listaDetalleManejoBosque.isEmpty()) {
                            String[] metodos = listaDetalleManejoBosque.get(0).getIdtipoMetodoAprov().split(",");
                            for (String met : metodos) {
                                if (met.equals("1")) {
                                    checkManual = true;
                                }
                                if (met.equals("2")) {
                                    checkMecanizado = true;
                                }
                                if (met.equals("3")) {
                                    checkMixto = true;
                                }
                            }
                            setearRowsColspanDataNoBorde("Manual " + (checkManual ? "(X)" : "( )"), 1, 1, table, 0);
                            setearRowsColspanDataNoBorde("Mecanizado " + (checkMecanizado ? "(X)" : "( )"), 1, 1, table,
                                    0);
                            setearRowsColspanDataNoBorde("Mixto " + (checkMixto ? "(X)" : "( )"), 1, 1, table, 0);
                        }

                    }
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createMetodoAprovechamientoPGMFA " + e.getMessage());
        }

        return table;
    }

    public PdfPTable createSistemaTransportePGMFA_722(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);

        try {
            table.setWidthPercentage(95);

            // 7.2.2 Sistema de transporte de madera a utilizar
            setearRowsColspanDataNoBorde("Sistema de Transporte de Madera a utilizar", 1, 3, table, 0);

            List<ManejoBosqueEntity> listaManejoBosque = manejoBosqueRepository.ListarManejoBosque(idPlanManejo,
                    "PGMFA", null, null, null, null);

            List<ManejoBosqueDetalleEntity> listaDetalleManejoBosque = new ArrayList<>();
            ManejoBosqueEntity manejoBosque = new ManejoBosqueEntity();
            boolean checkFluvial = false;
            boolean checkTerrestre = false;
            boolean checkMixto = false;

            if (listaManejoBosque != null && !listaManejoBosque.isEmpty()) {

                listaManejoBosque = listaManejoBosque.stream()
                        .filter(p -> p.getIdPlanManejo() != null && p.getSubCodigoManejo().contains("PGMFAAPRO"))
                        .collect(Collectors.toList());

                if (!listaManejoBosque.isEmpty()) {
                    manejoBosque = listaManejoBosque.get(0);
                    listaDetalleManejoBosque = manejoBosque.getListManejoBosqueDetalle().stream()
                            .filter(d -> d.getCodtipoManejoDet().contains("PGMFAMBIAT")).collect(Collectors.toList());

                    if (!listaDetalleManejoBosque.isEmpty()) {
                        String[] sistemas = listaDetalleManejoBosque.get(0).getIdtipoTransMaderable().split(",");
                        for (String sis : sistemas) {
                            if (sis.equals("1")) {
                                checkFluvial = true;
                            }
                            if (sis.equals("2")) {
                                checkTerrestre = true;
                            }
                            if (sis.equals("3")) {
                                checkMixto = true;
                            }
                        }
                        setearRowsColspanDataNoBorde("Fluvial " + (checkFluvial ? "(X)" : "( )"), 1, 1, table, 0);
                        setearRowsColspanDataNoBorde("Terrestre " + (checkTerrestre ? "(X)" : "( )"), 1, 1, table, 0);
                        setearRowsColspanDataNoBorde("Mixto " + (checkMixto ? "(X)" : "( )"), 1, 1, table, 0);
                    }
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createSistemaTransportePGMFA_722 " + e.getMessage());
        }

        return table;
    }

    public PdfPTable createMedioTransportePGMFA_722(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(4);

        try {
            table.setWidthPercentage(95);

            //

            // 7.2.2 Metodos de Transporte a utilizar
            setearRowsColspanDataNoBorde(
                    "Medios de Transporte a utilizar entre el Área de Manejo y el Destino de la madera", 1, 4, table,
                    0);

            List<ManejoBosqueEntity> listaManejoBosque = manejoBosqueRepository.ListarManejoBosque(idPlanManejo,
                    "PGMFA", null, null, null, null);

            List<ManejoBosqueDetalleEntity> listaDetalleManejoBosque = new ArrayList<>();
            ManejoBosqueEntity manejoBosque = new ManejoBosqueEntity();
            boolean checkFlotacion = false;
            boolean checkChatas = false;
            boolean checkCamion = false;
            boolean checkOtros = false;

            if (listaManejoBosque != null && !listaManejoBosque.isEmpty()) {

                listaManejoBosque = listaManejoBosque.stream()
                        .filter(p -> p.getIdPlanManejo() != null && p.getSubCodigoManejo().contains("PGMFAAPRO"))
                        .collect(Collectors.toList());

                if (!listaManejoBosque.isEmpty()) {
                    manejoBosque = listaManejoBosque.get(0);
                    listaDetalleManejoBosque = manejoBosque.getListManejoBosqueDetalle().stream()
                            .filter(d -> d.getCodtipoManejoDet().contains("PGMFAMBIAT")).collect(Collectors.toList());

                    if (!listaDetalleManejoBosque.isEmpty()) {
                        String[] mediosTransporte = listaDetalleManejoBosque.get(0).getIdtipoTransDestino().split(",");
                        for (String med : mediosTransporte) {
                            if (med.equals("Flotación")) {
                                checkFlotacion = true;
                            }
                            if (med.equals("Chatas")) {
                                checkChatas = true;
                            }
                            if (med.equals("Camión")) {
                                checkCamion = true;
                            }
                            if (med.equals("Otros")) {
                                checkOtros = true;
                            }
                        }
                        setearRowsColspanDataNoBorde("Flotación " + (checkFlotacion ? "(X)" : "( )"), 1, 1, table, 0);
                        setearRowsColspanDataNoBorde("Chatas " + (checkChatas ? "(X)" : "( )"), 1, 1, table, 0);
                        setearRowsColspanDataNoBorde("Camión " + (checkCamion ? "(X)" : "( )"), 1, 1, table, 0);
                        setearRowsColspanDataNoBorde("Otros " + (checkOtros ? "(X)" : "( )"), 1, 1, table, 0);

                        if (checkOtros) {
                            setearRowsColspanDataNoBorde(listaDetalleManejoBosque.get(0).getTipoTransDestino(), 1, 4,
                                    table, 0);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createMedioTransportePGMFA_722 " + e.getMessage());
        }

        return table;
    }

    public PdfPTable createRedCaminosPGMFA_722(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);

        try {
            table.setWidthPercentage(95);

            // 7.2 Red de Caminos

            ManejoBosqueDetalleEntity manejoBosqueDetalleEntity = new ManejoBosqueDetalleEntity();
            List<ManejoBosqueDetalleEntity> listaManejoBosqueDetalleEntity = new ArrayList<>();
            ResultClassEntity listaManejoBosque = new ResultClassEntity<>();
            listaManejoBosque = manejoBosqueService.ListarManejoBosque(idPlanManejo, "PGMFA", null, null, null, null);
            List<ManejoBosqueEntity> objList = new ArrayList<ManejoBosqueEntity>();
            if (listaManejoBosque.getData() != null) {
                objList = (List<ManejoBosqueEntity>) listaManejoBosque.getData();

                for (ManejoBosqueEntity e : objList) {
                    if (e.getSubCodigoManejo().equals("PGMFAAPRO")) {
                        listaManejoBosqueDetalleEntity = e.getListManejoBosqueDetalle().stream().filter(
                                p -> p.getCodtipoManejoDet() != null && p.getCodtipoManejoDet().contains("PGMFAMBIAT"))
                                .collect(Collectors.toList());

                    }
                }

                if (listaManejoBosqueDetalleEntity != null && !listaManejoBosqueDetalleEntity.isEmpty()) {
                    manejoBosqueDetalleEntity = listaManejoBosqueDetalleEntity.get(0);
                }

            }
            setearRowsColspanDataNoBorde("Caminos de Acceso(KM)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanDataNoBorde(manejoBosqueDetalleEntity.getNuCaminoAcceso() != null
                    ? String.valueOf(manejoBosqueDetalleEntity.getNuCaminoAcceso())
                    : String.valueOf(0), 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanDataNoBorde("Caminos Principales(KM)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanDataNoBorde(manejoBosqueDetalleEntity.getNuCaminoPrincipal() != null
                    ? String.valueOf(manejoBosqueDetalleEntity.getNuCaminoPrincipal())
                    : String.valueOf(0), 1, 1, table, Element.ALIGN_LEFT);

            setearRowsColspanDataNoBorde("Otros(Especifique)", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanDataNoBorde(manejoBosqueDetalleEntity.getDescripcionCamino() != ""
                    ? manejoBosqueDetalleEntity.getDescripcionCamino()
                    : "", 1, 1, table, Element.ALIGN_LEFT);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createTratamientoSilviculturalPrevistoPGMFA_74 " + e.getMessage());
        }

        return table;
    }

    public PdfPTable createEspecificacionesCaminosPGMFA_722(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);

        try {
            table.setWidthPercentage(95);

            // 7.2.2 Especificaciones sobre los caminos

            List<ManejoBosqueEntity> listaManejoBosque = manejoBosqueRepository.ListarManejoBosque(idPlanManejo,
                    "PGMFA", null, null, null, null);

            ParametroDto parametroDto = new ParametroDto();
            parametroDto.setPrefijo("TINFV");
            List<ParametroEntity> listaParametro = genericoRepository.listarParametroPorPrefijo(parametroDto);

            List<ManejoBosqueDetalleEntity> listaDetalleManejoBosque = new ArrayList<>();
            ManejoBosqueEntity manejoBosque = new ManejoBosqueEntity();

            setearRowsColspanStatic("Infraestructura Vial", 1, 1, table, 0);
            setearRowsColspanStatic("Características Técnicas", 1, 1, table, 0);
            setearRowsColspanStatic("Método de Construcción", 1, 1, table, 0);
            setearRowsColspanStatic("Mano de obra (tipo y número)", 1, 1, table, 0);
            setearRowsColspanStatic("Maquinaria (tipo y número)", 1, 1, table, 0);

            if (listaManejoBosque != null && !listaManejoBosque.isEmpty()) {

                listaManejoBosque = listaManejoBosque.stream()
                        .filter(p -> p.getIdPlanManejo() != null && p.getSubCodigoManejo().contains("PGMFAAPRO"))
                        .collect(Collectors.toList());

                if (!listaManejoBosque.isEmpty()) {
                    manejoBosque = listaManejoBosque.get(0);
                    listaDetalleManejoBosque = manejoBosque.getListManejoBosqueDetalle().stream()
                            .filter(d -> d.getCodtipoManejoDet().contains("PGMFAAPROCA")).collect(Collectors.toList());

                    if (!listaDetalleManejoBosque.isEmpty()) {
                        for (ManejoBosqueDetalleEntity detalle : listaDetalleManejoBosque) {
                            setearRowsColspanData(detalle.getInfraestructura(), 1, 1, table, 0);
                            setearRowsColspanData(detalle.getCaracteristicasTecnicas(), 1, 1, table, 0);
                            setearRowsColspanData(detalle.getMetodoConstruccion(), 1, 1, table, 0);
                            setearRowsColspanData(detalle.getManoObra(), 1, 1, table, 0);
                            setearRowsColspanData(detalle.getMaquina(), 1, 1, table, 0);

                        }

                    }
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createEspecificacionesCaminosPGMFA_722 " + e.getMessage());
        }

        return table;
    }

    public PdfPTable createConstruccionCaminosPGMFA_722(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);

        try {
            table.setWidthPercentage(95);

            // 7.2.2 Construcción de caminos principales

            ParametroDto parametroDto = new ParametroDto();
            parametroDto.setPrefijo("INFRCAM");
            List<ParametroEntity> listaParametro = genericoRepository.listarParametroPorPrefijo(parametroDto);

            setearRowsColspanStatic("Infraestructura", 1, 1, table, 0);
            setearRowsColspanStatic("Especificaciones", 1, 1, table, 0);

            if (listaParametro != null && !listaParametro.isEmpty()) {
                for (ParametroEntity parametro : listaParametro) {
                    setearRowsColspanData(parametro.getValorPrimario(), 1, 1, table, 0);
                    setearRowsColspanData(parametro.getValorSecundario(), 1, 1, table, 0);
                }

            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createConstruccionCaminosPGMFA_722 " + e.getMessage());
        }

        return table;
    }

    public PdfPTable createOperacionesCortaArrastrePGMFA_723(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(6);

        try {
            table.setWidthPercentage(95);

            // 7.2.3 Operaciones de Corta y Arrastre

            List<ManejoBosqueEntity> listaManejoBosque = manejoBosqueRepository.ListarManejoBosque(idPlanManejo,
                    "PGMFA", null, null, null, null);

            List<ManejoBosqueDetalleEntity> listaDetalleManejoBosque = new ArrayList<>();
            ManejoBosqueEntity manejoBosque = new ManejoBosqueEntity();

            setearRowsColspanStatic("Operaciones", 2, 1, table, 0);
            setearRowsColspanStatic("Mano de obra", 1, 2, table, 0);
            setearRowsColspanStatic("Equipos/Maquinaria", 1, 2, table, 0);
            setearRowsColspanStatic("Descripción", 2, 1, table, 0);
            setearRowsColspanStatic("Tipo", 1, 1, table, 0);
            setearRowsColspanStatic("Número", 1, 1, table, 0);
            setearRowsColspanStatic("Tipo", 1, 1, table, 0);
            setearRowsColspanStatic("Número", 1, 1, table, 0);

            if (listaManejoBosque != null && !listaManejoBosque.isEmpty()) {

                listaManejoBosque = listaManejoBosque.stream()
                        .filter(p -> p.getIdPlanManejo() != null && p.getSubCodigoManejo().contains("PGMFAAPRO"))
                        .collect(Collectors.toList());

                if (!listaManejoBosque.isEmpty()) {
                    manejoBosque = listaManejoBosque.get(0);
                    listaDetalleManejoBosque = manejoBosque.getListManejoBosqueDetalle().stream()
                            .filter(d -> d.getCodtipoManejoDet().contains("PGMFAMBOCA")).collect(Collectors.toList());

                    if (!listaDetalleManejoBosque.isEmpty()) {

                        for (ManejoBosqueDetalleEntity detalle : listaDetalleManejoBosque) {
                            setearRowsColspanData(detalle.getActividad(), 1, 1, table, 0);
                            setearRowsColspanData(detalle.getManoObra(), 1, 1, table, 0);
                            setearRowsColspanData(detalle.getTipoTransDestino(), 1, 1, table, 0);
                            setearRowsColspanData(detalle.getMaquina(), 1, 1, table, 0);
                            setearRowsColspanData(detalle.getNuCaminoPrincipal().toString(), 1, 1, table, 0);
                            setearRowsColspanData(detalle.getDescripcionOtro(), 1, 1, table, 0);
                        }

                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createOperacionesCortaArrastrePGMFA_723 " + e.getMessage());
        }

        return table;
    }

    public PdfPTable createSistemasManejoManejoBosquePGMFA_Cabecera(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 40;

        // 7.1 Actividades principales según ordenamiento 23 PGMFAMBAPO,PGMFAMBAPO
        ManejoBosqueEntity oManejoBosque = manejoBosqueRepository
                .ListarManejoBosque(idPlanManejo, "PGMFA", "PGMFAMBAPO", "PGMFAMBDSM", null, null).get(0);
        if (oManejoBosque != null) {
            ManejoBosqueEntity o711 = SerializationUtils.clone(oManejoBosque);
            if (o711 != null) {
                o711.setListManejoBosqueDetalle(o711.getListManejoBosqueDetalle().stream()
                        .filter(p -> p.getCodtipoManejoDet().contains("PGMFAMBDSM")).collect(Collectors.toList()));
                if (o711 != null && o711.getListManejoBosqueDetalle() != null) {
                    ManejoBosqueDetalleEntity mbd_cab = o711.getListManejoBosqueDetalle()
                            .get(o711.getListManejoBosqueDetalle().size() - 1);
                    if (mbd_cab != null) {
                        cell = new PdfPCell(
                                new Paragraph("Sistema policíclico basado en la regeneración natural: ", subTitulo2));
                        cell.setFixedHeight(size);
                        cell.setBorder(0);
                        table.addCell(cell);
                        if (mbd_cab.getCodOpcion().equals("0")) {
                            cell = new PdfPCell(new Paragraph("( X )", contenido));
                        } else {
                            cell = new PdfPCell(new Paragraph("(   )", contenido));
                        }
                        cell.setFixedHeight(size);
                        cell.setBorder(0);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Otro Sistema (detallar): ", subTitulo2));
                        cell.setFixedHeight(size);
                        cell.setBorder(0);
                        table.addCell(cell);
                        if (mbd_cab.getCodOpcion().equals("1")) {
                            cell = new PdfPCell(new Paragraph("( X )", contenido));
                        } else {
                            cell = new PdfPCell(new Paragraph("(   )", contenido));
                        }
                        cell.setFixedHeight(size);
                        cell.setBorder(0);
                        table.addCell(cell);
                        if (mbd_cab.getCodOpcion().equals("1")) {
                            cell = new PdfPCell(new Paragraph(
                                    mbd_cab.getDescripcionOrd() != null ? mbd_cab.getDescripcionOrd().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            cell.setBorder(0);
                            table.addCell(cell);
                        }

                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createSistemasManejoManejoBosquePGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 50;

        // 7. MANEJO DEL BOSQUE ORDENAMIENTO INTERNO
        // 7.1 Actividades principales según ordenamiento 23 PGMFAMBAPO,PGMFAMBAPO
        ManejoBosqueEntity oManejoBosque = manejoBosqueRepository
                .ListarManejoBosque(idPlanManejo, "PGMFA", "PGMFAMBAPO", "PGMFAMBDSM", null, null).get(0);

        if (oManejoBosque != null) {
            // 7.1.1 sistema manejo 24 PGMFAMBAPO,PGMFAMBDSM
            ManejoBosqueEntity o711 = SerializationUtils.clone(oManejoBosque);
            if (o711 != null) {
                o711.setListManejoBosqueDetalle(o711.getListManejoBosqueDetalle().stream()
                        .filter(p -> p.getCodtipoManejoDet().contains("PGMFAMBDSM")).collect(Collectors.toList()));
                if (o711 != null && o711.getListManejoBosqueDetalle() != null) {
                    for (ManejoBosqueDetalleEntity detalle : o711.getListManejoBosqueDetalle()) {
                        cell = new PdfPCell(new Paragraph(
                                detalle.getDescripcionOrd() != null ? detalle.getDescripcionOrd().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createDuracionCicloManejoBosquePGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 50;

        // 7. MANEJO DEL BOSQUE ORDENAMIENTO INTERNO
        // 7.1 Actividades principales según ordenamiento 23 PGMFAMBAPO,PGMFAMBAPO
        ManejoBosqueEntity oManejoBosque = manejoBosqueRepository
                .ListarManejoBosque(idPlanManejo, "PGMFA", "PGMFAMBAPO", "PGMFAMBDSM", null, null).get(0);

        if (oManejoBosque != null) {
            // 7.1.2 duracion del ciclo 25 PGMFAMBAPO,PGMFAMBDPF
            ManejoBosqueEntity o712 = SerializationUtils.clone(oManejoBosque);

            if (o712 != null) {
                o712.setListManejoBosqueDetalle(o712.getListManejoBosqueDetalle().stream()
                        .filter(p -> p.getCodtipoManejoDet().contains("PGMFAMBDPF")).collect(Collectors.toList()));
                if (o712 != null && o712.getListManejoBosqueDetalle() != null) {
                    for (ManejoBosqueDetalleEntity detalle : o712.getListManejoBosqueDetalle()) {
                        cell = new PdfPCell(new Paragraph(
                                detalle.getDescripcionOrd() != null ? detalle.getDescripcionOrd().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createEspeciesAprovecharManejoBosquePGMFA(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 20;

        // 7. MANEJO DEL BOSQUE ORDENAMIENTO INTERNO
        // 7.1 Actividades principales según ordenamiento 23 PGMFAMBAPO,PGMFAMBAPO
        ManejoBosqueEntity oManejoBosque = manejoBosqueRepository
                .ListarManejoBosque(idPlanManejo, "PGMFA", "PGMFAMBAPO", "PGMFAMBDSM", null, null).get(0);

        cell = new PdfPCell(new Paragraph("Especie", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Linea de producción", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Diametros (cm)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (oManejoBosque != null) {
            // 7.1.2 especies a aprovechar 26 PGMFAMBAPO,PGMFAACPORESP
            ManejoBosqueEntity o712b = SerializationUtils.clone(oManejoBosque);
            if (o712b != null) {
                o712b.setListManejoBosqueDetalle(o712b.getListManejoBosqueDetalle().stream()
                        .filter(p -> p.getCodtipoManejoDet().contains("PGMFAACPORESP")).collect(Collectors.toList()));
                if (o712b != null) {
                    List<ManejoBosqueDetalleEntity> lstDetalle = o712b.getListManejoBosqueDetalle().stream()
                            .filter(m -> m.getCodtipoManejoDet().equals("PGMFAACPORESP"))
                            .collect(Collectors.toList());
                    if (lstDetalle != null) {
                        for (ManejoBosqueDetalleEntity detalle : lstDetalle) {
                            cell = new PdfPCell(new Paragraph(
                                    detalle.getEspecie() != null ? detalle.getEspecie().toString() : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle.getLineaProduccion() != null ? detalle.getLineaProduccion().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle.getNuDiametro() != null ? detalle.getNuDiametro().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createRedCaminosManejoBosquePGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 50;

        // 7.1.2 CAP 27
        // 7.2 aprovechamiento
        // 7.2.1 red de caminos 28 PGMFAAPRO,PGMFAMBIAT
        ManejoBosqueEntity oManejo2 = manejoBosqueRepository
                .ListarManejoBosque(idPlanManejo, "PGMFA", "PGMFAAPRO", "PGMFAMBIAT", null, null).get(0);

        if (oManejo2 != null) {
            ManejoBosqueEntity o721 = SerializationUtils.clone(oManejo2);

            if (o721 != null) {
                o721.setListManejoBosqueDetalle(o721.getListManejoBosqueDetalle().stream()
                        .filter(q -> q.getCodtipoManejoDet().contains("PGMFAMBIAT")).collect(Collectors.toList()));
                if (o721 != null && o721.getListManejoBosqueDetalle() != null) {
                    for (ManejoBosqueDetalleEntity detalle : o721.getListManejoBosqueDetalle()) {
                        cell = new PdfPCell(new Paragraph(
                                detalle.getDescripcionCamino() != null ? detalle.getDescripcionCamino().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createEspecificacionCaminosManejoBosquePGMFA(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 20;

        // 7.1.2 CAP 27
        // 7.2 aprovechamiento
        // 7.2.1 red de caminos 28 PGMFAAPRO,PGMFAMBIAT
        ManejoBosqueEntity oManejo2 = manejoBosqueRepository
                .ListarManejoBosque(idPlanManejo, "PGMFA", "PGMFAAPRO", "PGMFAMBIAT", null, null).get(0);

        cell = new PdfPCell(new Paragraph("Infraestructura vial", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Características Técnicas", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Métodos de construcción", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Mano de Obra (tipo y número)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Maquinaria (tipo y número", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (oManejo2 != null) {
            ManejoBosqueEntity o721b = SerializationUtils.clone(oManejo2);
            if (o721b != null) {
                o721b.setListManejoBosqueDetalle(o721b.getListManejoBosqueDetalle().stream()
                        .filter(p -> p.getCodtipoManejoDet().contains("PGMFAAPROCA")).collect(Collectors.toList()));
                if (o721b != null && o721b.getListManejoBosqueDetalle() != null) {
                    for (ManejoBosqueDetalleEntity detalle : o721b.getListManejoBosqueDetalle()) {
                        cell = new PdfPCell(new Paragraph(
                                detalle.getInfraestructura() != null ? detalle.getInfraestructura().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(detalle.getCaracteristicasTecnicas() != null
                                ? detalle.getCaracteristicasTecnicas().toString()
                                : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getMetodoConstruccion() != null ? detalle.getMetodoConstruccion().toString()
                                        : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getManoObra() != null ? detalle.getManoObra().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getMaquina() != null ? detalle.getMaquina().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createInfraestructuraEspecificacionesManejoBosque(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 20;

        cell = new PdfPCell(new Paragraph("Infraestructura", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Especificaciones", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Caminos principales", contenido));
        cell.setFixedHeight(80);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Adecuado sistema de drenaje de las aguas de lluvia Ancho de superficie de " +
                "rodaje entre 5 m y 6m (según volumen de transporte programado) Pendientes menores al 12% Obras de conservación "
                +
                "necesarias para minimizar la erosión y los daños al suelo y las aguas Al concluir la operación, asegurar el "
                +
                "mantenimiento apropiado , incluyendo la superficie de rodaje y las estructuras de drenaje De ser posible, "
                +
                "tener una capa de revestimiento de cascajo de al menos 5cm. de espesor.", contenido));
        cell.setFixedHeight(80);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Caminos Secundarios", contenido));
        cell.setFixedHeight(50);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph(
                "Pendientes menores al 14% Anchura carrozable de 3 a 4 m Utilización normalmente restringida " +
                        "a los períodos mas secos del año Contar con un eficiente sistema de drenaje Evitar atravesar cursos de agua "
                        +
                        "Los pasos de agua son funcionales final de la operación se clausuran y se toman medidas para evitar la erosión y restituir "
                        +
                        "las funciones y procesos del sistema natural de drenajes",
                contenido));
        cell.setFixedHeight(80);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Patios de trozas", contenido));
        cell.setFixedHeight(80);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph(
                " Ubicación, densidad y tamaño serán apropiados, en función al volumen de madera, " +
                        "la maquinaria disponible y las condiciones de sitio Localización próxima a las márgenes de los caminos y a un radio de distancia "
                        +
                        "de operación del tractor forestal de hasta 1 km. Dentro de lo posible, la pendiente en el patio no deberá superar el 5% y "
                        +
                        "drenarán directamente a los caminos ni a los arroyos circundantes deberán estar ubicados a más de 50 m de ríos o quebradas",
                contenido));
        cell.setFixedHeight(80);
        table.addCell(cell);

        return table;
    }

    public PdfPTable createOperacionCortaArrastreManejoBosquePGMFA(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 20;

        // 7.2 aprovechamiento
        // 7.2.1 red de caminos 28 PGMFAAPRO,PGMFAMBIAT
        ManejoBosqueEntity oManejo2 = manejoBosqueRepository
                .ListarManejoBosque(idPlanManejo, "PGMFA", "PGMFAAPRO", "PGMFAMBIAT", null, null).get(0);

        cell = new PdfPCell(new Paragraph("Operaciones", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Mano de Obra (tipo y número)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Equipos/Maquinaria (tipo y número)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (oManejo2 != null) {
            // 7.2.2 operaciones corta arrastre 31 PGMFAAPRO,PGMFAMBOCA
            ManejoBosqueEntity o722 = SerializationUtils.clone(oManejo2);

            if (o722 != null) {
                o722.setListManejoBosqueDetalle(o722.getListManejoBosqueDetalle().stream()
                        .filter(p -> p.getCodtipoManejoDet().contains("PGMFAMBOCA")).collect(Collectors.toList()));
                if (o722 != null && o722.getListManejoBosqueDetalle() != null) {
                    for (ManejoBosqueDetalleEntity detalle : o722.getListManejoBosqueDetalle()) {

                        cell = new PdfPCell(new Paragraph(
                                detalle.getDescripcionOrd() != null ? detalle.getDescripcionOrd().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getManoObra() != null ? detalle.getManoObra().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getMaquina() != null ? detalle.getMaquina().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getDescripcionOtro() != null ? detalle.getDescripcionOtro().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createEspecieProtegerFloraManejoBosque(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 20;

        // 7.3 especies a proteger
        // 7.3.a flora 32 PGMFAMBEP,PGMFAESPRFLO
        ManejoBosqueEntity oManejo3 = manejoBosqueRepository
                .ListarManejoBosque(idPlanManejo, "PGMFA", "PGMFAMBEP", "PGMFAESPRFLO", null, null).get(0);

        cell = new PdfPCell(new Paragraph("Especie", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Justificación", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (oManejo3 != null) {
            ManejoBosqueEntity o731a = SerializationUtils.clone(oManejo3);
            if (o731a != null) {
                o731a.setListManejoBosqueDetalle(o731a.getListManejoBosqueDetalle().stream()
                        .filter(p -> p.getCodtipoManejoDet().contains("PGMFAESPRFLO")).collect(Collectors.toList()));
                if (o731a != null && o731a.getListManejoBosqueDetalle() != null) {
                    for (ManejoBosqueDetalleEntity detalle : o731a.getListManejoBosqueDetalle()) {

                        cell = new PdfPCell(new Paragraph(
                                detalle.getEspecie() != null ? detalle.getEspecie().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getJustificacionEspecie() != null ? detalle.getJustificacionEspecie().toString()
                                        : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createProtegerFaunaManejoBosque(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
        PdfPCell cell;
        int size = 20;

        // 7.3 especies a proteger
        // 7.3.a flora 32 PGMFAMBEP,PGMFAESPRFLO
        ManejoBosqueEntity oManejo3 = manejoBosqueRepository
                .ListarManejoBosque(idPlanManejo, "PGMFA", "PGMFAMBEP", "PGMFAESPRFLO", null, null).get(0);

        cell = new PdfPCell(new Paragraph("Especie", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Justificación", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (oManejo3 != null) {
            // 7.3.b fauna 33 PGMFAMBEP,PGMFAESPRFAU
            ManejoBosqueEntity o731b = SerializationUtils.clone(oManejo3);

            if (o731b != null) {
                o731b.setListManejoBosqueDetalle(o731b.getListManejoBosqueDetalle().stream()
                        .filter(p -> p.getCodtipoManejoDet().contains("PGMFAESPRFAU")).collect(Collectors.toList()));
                if (o731b != null && o731b.getListManejoBosqueDetalle() != null) {
                    for (ManejoBosqueDetalleEntity detalle : o731b.getListManejoBosqueDetalle()) {

                        cell = new PdfPCell(new Paragraph(
                                detalle.getEspecie() != null ? detalle.getEspecie().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getJustificacionEspecie() != null ? detalle.getJustificacionEspecie().toString()
                                        : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createEspecieProtegerFauna(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);

        try {
            table.setWidthPercentage(95);

            // 7.3 especies a proteger
            // 7.3. Fauna
            ResultClassEntity fauna = new ResultClassEntity<>();
            ManejoBosqueDetalleEntity obj = new ManejoBosqueDetalleEntity();
            // List<ManejoBosqueDetalleEntity> listEspeciesFauna = new ArrayList<>();
            List<InfBasicaAereaDetalleDto> listaInfBasicaAerea = new ArrayList<>();
            fauna = informacionBasicaService.listarInfBasicaAerea("PGMFA", idPlanManejo, "PGMFAIBAMAB");

            setearRowsColspanData("Especie", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanData("Justificación", 1, 1, table, Element.ALIGN_CENTER);

            if (fauna.getData() != null) {
                listaInfBasicaAerea = (List<InfBasicaAereaDetalleDto>) fauna.getData();
                for (InfBasicaAereaDetalleDto element : listaInfBasicaAerea) {
                    if ((element.getNombreCientifico() != null && !element.getNombreCientifico().equals("")) ||
                            (element.getNombreComun() != null && !element.getNombreComun().equals(""))) {
                        setearRowsColspanData(element.getNombreCientifico(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(element.getJustificacion() != null ? element.getJustificacion() : "", 1,
                                1, table, Element.ALIGN_LEFT);
                    }

                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createEspecieProtegerFauna " + e.getMessage());
        }

        return table;
    }

    public PdfPTable createTratamientoSilviculturalPrevistoPGMFA_74(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(2);

        try {
            table.setWidthPercentage(95);

            // 7.4 Tratamientos previstos a aplicar

            List<ManejoBosqueEntity> listaManejoBosque = manejoBosqueRepository.ListarManejoBosque(idPlanManejo,
                    "PGMFA", "PGMFAMBTS", null, null, null);

            List<ManejoBosqueDetalleEntity> listaDetalleManejoBosque = new ArrayList<>();
            ManejoBosqueEntity manejoBosque = new ManejoBosqueEntity();

            setearRowsColspanStatic("Tratamiento Silvicultural", 1, 1, table, 0);
            setearRowsColspanStatic("Descripción del Tratamiento", 1, 1, table, 0);

            if (listaManejoBosque != null && !listaManejoBosque.isEmpty()) {

                listaManejoBosque = listaManejoBosque.stream()
                        .filter(p -> p.getIdPlanManejo() != null && p.getSubCodigoManejo().contains("PGMFAMBTS"))
                        .collect(Collectors.toList());

                if (!listaManejoBosque.isEmpty()) {
                    manejoBosque = listaManejoBosque.get(0);
                    listaDetalleManejoBosque = manejoBosque.getListManejoBosqueDetalle().stream()
                            .filter(d -> d.getCodtipoManejoDet().contains("PGMFATRASILT")
                                    || d.getCodtipoManejoDet().contains("PGMFATRASILR"))
                            .collect(Collectors.toList());

                    if (!listaDetalleManejoBosque.isEmpty()) {

                        for (ManejoBosqueDetalleEntity detalle : listaDetalleManejoBosque) {
                            setearRowsColspanData(detalle.getTratamientoSilvicultural(), 1, 1, table, 0);
                            setearRowsColspanData(detalle.getDescripcionTratamiento(), 1, 1, table, 0);
                        }

                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createTratamientoSilviculturalPrevistoPGMFA_74 " + e.getMessage());
        }

        return table;
    }

    public PdfPTable createTratamientoSilviculturalReforestacionPGMFA_74(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(2);

        try {
            table.setWidthPercentage(95);

            // 7.4 Reforestación

            List<ManejoBosqueEntity> listaManejoBosque = manejoBosqueRepository.ListarManejoBosque(idPlanManejo,
                    "PGMFA", null, null, null, null);

            List<ManejoBosqueDetalleEntity> listaDetalleManejoBosque = new ArrayList<>();
            ManejoBosqueEntity manejoBosque = new ManejoBosqueEntity();

            setearRowsColspanStatic("Item", 1, 1, table, 0);
            setearRowsColspanStatic("Descripción", 1, 1, table, 0);

            if (listaManejoBosque != null && !listaManejoBosque.isEmpty()) {

                listaManejoBosque = listaManejoBosque.stream()
                        .filter(p -> p.getIdPlanManejo() != null && p.getSubCodigoManejo().contains("PGMFAMBTS"))
                        .collect(Collectors.toList());

                if (!listaManejoBosque.isEmpty()) {
                    manejoBosque = listaManejoBosque.get(0);
                    listaDetalleManejoBosque = manejoBosque.getListManejoBosqueDetalle().stream()
                            .filter(d -> d.getCodtipoManejoDet().contains("PGMFATRASILR")).collect(Collectors.toList());

                    if (!listaDetalleManejoBosque.isEmpty()) {

                        for (ManejoBosqueDetalleEntity detalle : listaDetalleManejoBosque) {
                            setearRowsColspanData(detalle.getTratamientoSilvicultural(), 1, 1, table, 0);
                            setearRowsColspanData(detalle.getReforestacion(), 1, 1, table, 0);
                        }

                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createTratamientoSilviculturalReforestacionPGMFA_74 "
                    + e.getMessage());
        }

        return table;
    }

    public PdfPTable createProteccionBosquePGMFA1(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(2);

        try {
            table.setWidthPercentage(95);
            float[] medidaCeldas2 = { 1f, 1.3f };

            try {
                table.setWidths(medidaCeldas2);
            } catch (DocumentException e) {
                log.error("ArchivoPDFPGMFAServiceImpl - createProteccionBosquePGMFA1 - table");
            }

            setearRowsColspanStatic("SISTEMA DE DEMARCACIÓN", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("MODO DE IMPLEMENTACIÓN", 1, 1, table, Element.ALIGN_LEFT);

            List<ProteccionBosqueDetalleDto> lstProteccionBosque = proteccionBosqueRespository
                    .listarProteccionBosque(idPlanManejo, "PGMFA", "AMB");

            if (lstProteccionBosque != null && !lstProteccionBosque.isEmpty()) {
                lstProteccionBosque = lstProteccionBosque.stream()
                        .filter(p -> p.getCodPlanGeneralDet() != null && p.getCodPlanGeneralDet().equals("PGMFADEMA")
                                && p.getIdProBosqueDet() != null && p.getIdProBosqueDet() != 6)
                        .collect(Collectors.toList());

                if (lstProteccionBosque != null && !lstProteccionBosque.isEmpty()) {
                    for (ProteccionBosqueDetalleDto detalle : lstProteccionBosque) {
                        setearRowsColspanData(detalle.getTipoMarcacion(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getImplementacion(), 1, 1, table, Element.ALIGN_LEFT);
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createProteccionBosquePGMFA1");
        }

        return table;
    }

    public PdfPTable createProteccionBosquePGMFA2(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(9);

        try {
            table.setWidthPercentage(95);
            List<ProteccionBosqueDetalleDto> lstProteccionBosque = proteccionBosqueRespository
                    .listarProteccionBosque(idPlanManejo, "PGMFA", "AMB");

            if (lstProteccionBosque != null && !lstProteccionBosque.isEmpty()) {
                lstProteccionBosque = lstProteccionBosque.stream().filter(
                        p -> p.getSubCodPlanGeneralDet() != null && p.getSubCodPlanGeneralDet().equals("PGMFAIDIM"))
                        .collect(Collectors.toList());

                System.out.println(lstProteccionBosque);
                List<ProteccionBosqueImpactoActividadDto> listaActividadesHeader = new ArrayList<>();
                int cantidadActividades = 0;
                
                ProteccionBosqueImpactoDto item = lstProteccionBosque.get(0).getListImpacto().get(0);
                cantidadActividades = item.getListProteccionBosqueActividad().size();
                listaActividadesHeader = item.getListProteccionBosqueActividad();
                

                table = new PdfPTable(2 + cantidadActividades);
                table.setWidthPercentage(95);

                float[] values = new float[2 + cantidadActividades];
                int i = 0;
                values[i] = 110;
                i++;
                values[i] = 130;
                i++;

                for (int index = 0; index < cantidadActividades; index++) {
                    values[i] = 30;
                    i++;
                }

                table.setWidths(values);

                
                setearRowsColspanStatic("Factores Ambientales", 2, 1, table, Element.ALIGN_MIDDLE);
                setearRowsColspanStatic("Impactos Identificados", 2, 1, table, Element.ALIGN_MIDDLE);
                setearRowsColspanStatic("Actividades (causa)",1 , listaActividadesHeader.size() + 2, table,
                Element.ALIGN_CENTER);
                for (ProteccionBosqueImpactoActividadDto e : listaActividadesHeader) {
                    setearRowsColspanStaticVertical(e.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                }

                for (ProteccionBosqueDetalleDto e : lstProteccionBosque) {
                    setearRowsColspanData(e.getFactorAmbiental(), e.getListImpacto().size(), 1, table, Element.ALIGN_LEFT);
                    for(ProteccionBosqueImpactoDto impacto :  e.getListImpacto()){
                        setearRowsColspanData(impacto.getImpacto(), 1, 1, table, Element.ALIGN_LEFT);
                        for (ProteccionBosqueImpactoActividadDto x : impacto.getListProteccionBosqueActividad()) {
                            String accion = x.isAccion() ? "X" : "";
                            String detalle =x.getDetalle()  == null ? "":  x.getDetalle();
                            setearRowsColspanData(accion+"\n"+detalle, 1, 1, table, Element.ALIGN_LEFT);
                        }
                    }
                    
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createProteccionBosquePGMFA2");
        }

        return table;
    }

    public PdfPTable createProteccionBosquePGMFA3(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(95);
        try {
            List<ProteccionBosqueDetalleDto> lstProteccionBosque = proteccionBosqueRespository
                    .listarProteccionBosque(idPlanManejo, "PGMFA", "AMB");

            if (lstProteccionBosque != null && !lstProteccionBosque.isEmpty()) {
                lstProteccionBosque = lstProteccionBosque.stream().filter(
                        p -> p.getSubCodPlanGeneralDet() != null && p.getSubCodPlanGeneralDet().equals("PGMFAPRCO"))
                        .collect(Collectors.toList());
                setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Descripción del Impacto", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Medidas de Mitigación Ambiental", 1, 1, table, Element.ALIGN_LEFT);

                for (ProteccionBosqueDetalleDto e : lstProteccionBosque) {
                    setearRowsColspanData(e.getActividad(), e.getListProteccionBosqueActividad().size(), 1, table, Element.ALIGN_LEFT);
                    for(ProteccionBosqueDetalleActividadEntity item : e.getListProteccionBosqueActividad()){
                        setearRowsColspanData(item.getCodigo(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(item.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createProteccionBosquePGMFA3");
        }

        return table;
    }

    public PdfPTable createProteccionBosquePGMFA4(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        try {
            table.setWidthPercentage(95);
            List<ProteccionBosqueDetalleDto> lstProteccionBosque = proteccionBosqueRespository
                    .listarProteccionBosque(idPlanManejo, "PGMFA", "AMB");

            if (lstProteccionBosque != null && !lstProteccionBosque.isEmpty()) {
                lstProteccionBosque = lstProteccionBosque.stream().filter(
                        p -> p.getSubCodPlanGeneralDet() != null && p.getSubCodPlanGeneralDet().equals("PGMFAVISE"))
                        .collect(Collectors.toList());

                setearRowsColspanStatic("Contingencia", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Descripción del Impacto", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Medidas de Mitigación Ambiental", 1, 1, table, Element.ALIGN_LEFT);

                for (ProteccionBosqueDetalleDto e : lstProteccionBosque) {
                    setearRowsColspanData(e.getActividad(), e.getListProteccionBosqueActividad().size(), 1, table, Element.ALIGN_LEFT);
                    for(ProteccionBosqueDetalleActividadEntity item : e.getListProteccionBosqueActividad()){
                        setearRowsColspanData(item.getCodigo(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(item.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createProteccionBosquePGMFA3");
        }

        return table;
    }

    public PdfPTable createProteccionBosquePGMFA5(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        try {
            table.setWidthPercentage(95);
            List<ProteccionBosqueDetalleDto> lstProteccionBosque = proteccionBosqueRespository
                    .listarProteccionBosque(idPlanManejo, "PGMFA", "AMB");

            if (lstProteccionBosque != null && !lstProteccionBosque.isEmpty()) {
                lstProteccionBosque = lstProteccionBosque.stream().filter(
                        p -> p.getSubCodPlanGeneralDet() != null && p.getSubCodPlanGeneralDet().equals("PGMFACOAM"))
                        .collect(Collectors.toList());

                setearRowsColspanStatic("Contingencia", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Descripción del Impacto", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Medidas de Mitigación Ambiental", 1, 1, table, Element.ALIGN_LEFT);

                for (ProteccionBosqueDetalleDto e : lstProteccionBosque) {
                    setearRowsColspanData(e.getActividad(), e.getListProteccionBosqueActividad().size(), 1, table, Element.ALIGN_LEFT);
                    for(ProteccionBosqueDetalleActividadEntity item : e.getListProteccionBosqueActividad()){
                        setearRowsColspanData(item.getCodigo(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(item.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createProteccionBosquePGMFA3");
        }

        return table;
    }

    public PdfPTable createMonitoreoPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(95);
        try {
            // 9. Monitoreo 41

            List<MonitoreoEntity> lstMonitoreo = monitoreoRepository.listarMonitoreoPOCC(idPlanManejo, "PGMFA");

            setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Descripción del Monitoreo", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Responsable", 1, 1, table, Element.ALIGN_LEFT);

            if (lstMonitoreo != null && !lstMonitoreo.isEmpty() && lstMonitoreo.get(0).getIdMonitoreo() != null) {
                for (MonitoreoEntity monitoreo : lstMonitoreo) {
                    for (MonitoreoDetalleEntity detalle : monitoreo.getLstDetalle()) {
                        setearRowsColspanData(detalle.getActividad(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getResponsable(), 1, 1, table, Element.ALIGN_LEFT);
                    }
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createMonitoreoPGMFA");
        }
        return table;
    }

    public PdfPTable createParticipacionComunalPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(95);
        try {
            // 10. PARTICIPACION COMUNAL 42
            ParticipacionComunalEntity participacionRequest = new ParticipacionComunalEntity();
            participacionRequest.setCodTipoPartComunal("PGMFA");
            participacionRequest.setIdPlanManejo(idPlanManejo);
            participacionRequest.setIdPartComunal(null);
            ResultClassEntity<List<ParticipacionComunalEntity>> lstParticipacion = participacionComunalRepository
                    .ListarPorFiltroParticipacionComunal(participacionRequest);

            setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Responsable", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Seguimiento Actividades", 1, 1, table, Element.ALIGN_LEFT);

            if (lstParticipacion.getData() != null && !lstParticipacion.getData().isEmpty()) {
                for (ParticipacionComunalEntity detalle : lstParticipacion.getData()) {

                    setearRowsColspanData(detalle.getActividad(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getResponsable(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getSeguimientoActividad(), 1, 1, table, Element.ALIGN_LEFT);

                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createParticipacionComunalPGMFA");
        }
        return table;
    }

    public PdfPTable createCapacitacionPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(95);
        try {
            // 10. Capacitacion 32
            CapacitacionDto obj = new CapacitacionDto();
            obj.setIdPlanManejo(idPlanManejo);
            obj.setCodTipoCapacitacion("PGMFA");
            List<CapacitacionDto> lstCapacitacion = capacitacionRepository.ListarCapacitacion(obj);

            setearRowsColspanStatic("Temas o actividades", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Personal a capacitar", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Modalidad de capacitaci\u00F3n", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Lugar/Plataforma de capacitación", 1, 1, table, Element.ALIGN_LEFT);

            String temas = "";
            if (lstCapacitacion != null) {
                for (CapacitacionDto detalle : lstCapacitacion) {
                    if (detalle.getListCapacitacionDetalle() != null) {
                        for (CapacitacionDetalleEntity t : detalle.getListCapacitacionDetalle()) {
                            temas += t.getActividad() != null ? t.getActividad() + ",\n" : "";
                        }
                        temas = temas.substring(0, temas.length() - 2);
                    }
                    setearRowsColspanData(temas, 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getPersonaCapacitar(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getIdTipoModalidad(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(detalle.getLugar(), 1, 1, table, Element.ALIGN_LEFT);

                    // cell = new PdfPCell(new Paragraph(temas, contenido));
                    // table.addCell(cell);

                }
            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createCapacitacionPGMFA");
        }
        return table;
    }

    public PdfPTable createActividadSilviculturalOrganizPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(95);
        try {
            // 11. Organizacion para el desarrollo 32
            ResultClassEntity<ActividadSilviculturalDto> lstActSilviculturalOrg = actividadSilviculturalRepository
                    .ListarActividadSilviculturalFiltroTipo(idPlanManejo, "PGMFA");

            setearRowsColspanStatic("Actividad Realizada", 1, 1, table, Element.ALIGN_LEFT);
            setearRowsColspanStatic("Forma de Organización", 1, 1, table, Element.ALIGN_LEFT);

            if (lstActSilviculturalOrg.getData() != null) {
                if (lstActSilviculturalOrg.getData().getListaDetalle() != null
                        && !lstActSilviculturalOrg.getData().getListaDetalle().isEmpty()) {
                    for (ActividadSilviculturalDetalleDto detalle : lstActSilviculturalOrg.getData()
                            .getListaDetalle()) {

                        setearRowsColspanData(detalle.getActividad(), 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(detalle.getDescripcionDetalle().toString(), 1, 1, table,
                                Element.ALIGN_LEFT);
                    }
                }

            }
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createActividadSilviculturalOrganizPGMFA");
        }
        return table;
    }

    public PdfPTable createPotencialProduccionA(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(5);
        float[] medidaCeldas2 = { 1.2f, 1.4f, 0.40f, 0.60f, 0.60f };

        try {
            table.setWidthPercentage(95);
            table.setWidths(medidaCeldas2);
        } catch (DocumentException e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createPotencialProduccionA - table");
        }

        try {
            ResultEntity resultEntityInvEntity = new ResultEntity<>();
            ResumenPotencialMaderableDTO resumenPotencialMaderable = new ResumenPotencialMaderableDTO();
            List<PotencialMaderableValoresPromedioDTO> listaPotencialMaderableValoresPromedioDTOs = new ArrayList<>();

            resultEntityInvEntity = inventarioCensoForestalDetalleService.resultadosPotencialMaderable(idPlanManejo, "");
            if (resultEntityInvEntity != null && resultEntityInvEntity.getIsSuccess()) {
                resumenPotencialMaderable = (ResumenPotencialMaderableDTO) resultEntityInvEntity.getItem();
                listaPotencialMaderableValoresPromedioDTOs = resumenPotencialMaderable
                        .getPotencialMaderableValoresPromedioList();
            }

            setearRowsColspanStatic("Tipo de Bosque", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Especie", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Variable", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Total en el Tipo de Bosque", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Total por Ha", 1, 1, table, Element.ALIGN_CENTER);

            if (listaPotencialMaderableValoresPromedioDTOs != null
                    && !listaPotencialMaderableValoresPromedioDTOs.isEmpty()) {
                for (PotencialMaderableValoresPromedioDTO e : listaPotencialMaderableValoresPromedioDTOs) {

                    Integer fi = e.getPotencialMaderableValoresPromedioDetalleList() == null ? 1
                            : e.getPotencialMaderableValoresPromedioDetalleList().size();
                    Integer row = (3 * fi);
                    setearRowsColspanData(e.getNombreTipoBosque(), row, 1, table, Element.ALIGN_LEFT);

                    for (PotencialMaderableValoresPromedioDetalleDTO x : e
                            .getPotencialMaderableValoresPromedioDetalleList()) {
                        setearRowsColspanData(x.getNombreEspecie(), 3, 1, table, Element.ALIGN_LEFT);

                        setearRowsColspanData("N", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(x.getArbolesTipobosque()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(x.getArbolesHa()), 1, 1, table,
                                Element.ALIGN_RIGHT);

                        setearRowsColspanData("AB m2", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(x.getAreabasalTipobosque()), 1, 1,
                                table, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(x.getAreabasalHa()), 1, 1, table,
                                Element.ALIGN_RIGHT);

                        setearRowsColspanData("VP m3", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(x.getVolumenTipobosque()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(x.getVolumenHa()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                    }

                }

                setearRowsColspanStatic(" ", 3, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("TOTAL", 3, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData("N", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resumenPotencialMaderable.getTotalArbolesTipobosque()), 1, 1,
                        table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(resumenPotencialMaderable.getTotalArbolesHa()),
                        1, 1, table, Element.ALIGN_RIGHT);

                setearRowsColspanData("AB m2", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resumenPotencialMaderable.getTotalAreabasalTipobosque()), 1,
                        1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resumenPotencialMaderable.getTotalAreabasalHa()), 1, 1, table,
                        Element.ALIGN_RIGHT);

                setearRowsColspanData("VP m3", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resumenPotencialMaderable.getTotalVolumenTipobosque()), 1, 1,
                        table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(resumenPotencialMaderable.getTotalVolumenHa()),
                        1, 1, table, Element.ALIGN_RIGHT);

            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createPotencialProduccionA");
        }

        return table;
    }

    public PdfPTable createPotencialProduccionB(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        float[] medidaCeldas2 = { 1.2f, 1.4f, 0.40f, 0.60f, 0.60f };

        try {
            table.setWidthPercentage(95);
            table.setWidths(medidaCeldas2);
        } catch (DocumentException e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createPotencialProduccionB - table");
        }

        try {
            ResultEntity resultEntityInvEntity = new ResultEntity<>();
            ResumenPotencialMaderableDTO resumenPotencialMaderable = new ResumenPotencialMaderableDTO();
            List<PotencialMaderableValoresPromedioDTO> listaPotencialMaderableValoresPromedioDTOs = new ArrayList<>();

            resultEntityInvEntity = inventarioCensoForestalDetalleService.resultadosFustalMaderable(idPlanManejo, "");
            if (resultEntityInvEntity != null && resultEntityInvEntity.getIsSuccess()) {
                resumenPotencialMaderable = (ResumenPotencialMaderableDTO) resultEntityInvEntity.getItem();
                listaPotencialMaderableValoresPromedioDTOs = resumenPotencialMaderable
                        .getPotencialMaderableValoresPromedioList();
            }

            setearRowsColspanStatic("Tipo de Bosque", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Especie", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Variable", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Total en el Tipo de Bosque", 1, 1, table, Element.ALIGN_CENTER);
            setearRowsColspanStatic("Total por Ha", 1, 1, table, Element.ALIGN_CENTER);

            if (listaPotencialMaderableValoresPromedioDTOs != null
                    && !listaPotencialMaderableValoresPromedioDTOs.isEmpty()) {
                for (PotencialMaderableValoresPromedioDTO e : listaPotencialMaderableValoresPromedioDTOs) {

                    Integer fi = e.getPotencialMaderableValoresPromedioDetalleList() == null ? 1
                            : e.getPotencialMaderableValoresPromedioDetalleList().size();
                    Integer row = (2 * fi);
                    setearRowsColspanData(e.getNombreTipoBosque(), row, 1, table, Element.ALIGN_LEFT);

                    for (PotencialMaderableValoresPromedioDetalleDTO x : e
                            .getPotencialMaderableValoresPromedioDetalleList()) {
                        setearRowsColspanData(x.getNombreEspecie(), 2, 1, table, Element.ALIGN_LEFT);

                        setearRowsColspanData("N", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(x.getArbolesTipobosque()), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(x.getArbolesHa()), 1, 1, table,
                                Element.ALIGN_RIGHT);

                        setearRowsColspanData("AB m2", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(x.getAreabasalTipobosque()), 1, 1,
                                table, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(x.getAreabasalHa()), 1, 1, table,
                                Element.ALIGN_RIGHT);

                        /*
                         * setearRowsColspanData("VP m3" , 1, 1, table, Element.ALIGN_LEFT);
                         * setearRowsColspanData(convertBigDecimalToFourDecimals(x.getVolumenTipobosque(
                         * )) , 1, 1, table, Element.ALIGN_LEFT);
                         * setearRowsColspanData(convertBigDecimalToFourDecimals(x.getVolumenHa()) , 1,
                         * 1, table, Element.ALIGN_LEFT);
                         */
                    }

                }

                setearRowsColspanStatic(" ", 2, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("TOTAL", 2, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData("N", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resumenPotencialMaderable.getTotalArbolesTipobosque()), 1, 1,
                        table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(resumenPotencialMaderable.getTotalArbolesHa()),
                        1, 1, table, Element.ALIGN_RIGHT);

                setearRowsColspanData("AB m2", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resumenPotencialMaderable.getTotalAreabasalTipobosque()), 1,
                        1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(
                        convertBigDecimalToFourDecimalsSm(resumenPotencialMaderable.getTotalAreabasalHa()), 1, 1, table,
                        Element.ALIGN_RIGHT);

                /*
                 * setearRowsColspanData("VP m3" , 1, 1, table, Element.ALIGN_LEFT);
                 * setearRowsColspanData(convertBigDecimalToFourDecimals(
                 * resumenPotencialMaderable.getTotalVolumenTipobosque()) , 1, 1, table,
                 * Element.ALIGN_LEFT);
                 * setearRowsColspanData(convertBigDecimalToFourDecimals(
                 * resumenPotencialMaderable.getTotalVolumenHa()) , 1, 1, table,
                 * Element.ALIGN_LEFT);
                 */

            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createPotencialProduccionB");
        }

        return table;
    }

    public PdfPTable createRentabilidadTotales(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = null;
        try {

            PlanManejoEntity pme = new PlanManejoEntity();
            pme.setIdPlanManejo(idPlanManejo);
            pme.setCodigoParametro("PGMFA");
            List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository
                    .ListarRentabilidadManejoForestal(pme).getData();
            Map<Integer, Double> lstTotalesAnio = new HashMap<Integer, Double>();
            int i = 0;
            int anio = 0;
            if (lstRMF != null) {
                List<RentabilidadManejoForestalDto> lstTotales = lstRMF.stream()
                        .filter(p -> p.getIdTipoRubro() == 1 || p.getIdTipoRubro() == 2).collect(Collectors.toList());
                for (RentabilidadManejoForestalDto renta : lstTotales) {
                    List<RentabilidadManejoForestalDetalleEntity> lstListaDetalle = new ArrayList<>();
                    if (lstTotales.size() > 0) {
                        RentabilidadManejoForestalDto PGMFEVALI = lstTotales.get(i);
                        lstListaDetalle = PGMFEVALI.getListRentabilidadManejoForestalDetalle();
                    }
                    if (lstListaDetalle != null) {
                        for (RentabilidadManejoForestalDetalleEntity detalle : lstListaDetalle) {
                            double resultado = 0;
                            if (renta.getIdTipoRubro() == 1) {
                                if (lstTotalesAnio.containsKey(detalle.getAnio())) {
                                    resultado = lstTotalesAnio.get(detalle.getAnio());
                                }
                                resultado += detalle.getMonto();
                            } else {
                                if (lstTotalesAnio.containsKey(detalle.getAnio())) {
                                    resultado = lstTotalesAnio.get(detalle.getAnio());
                                }
                                resultado -= detalle.getMonto();
                            }
                            if (lstTotalesAnio.containsKey(detalle.getAnio())) {
                                lstTotalesAnio.replace(detalle.getAnio(), resultado);
                            } else {
                                lstTotalesAnio.put(detalle.getAnio(), resultado);
                            }

                            if (detalle.getAnio() > anio) {
                                anio = detalle.getAnio();
                            }
                        }
                    }

                    i++;
                }
            }

            if (anio > 0) {
                table = new PdfPTable(anio + 1);

                float[] values = new float[anio + 1];
                for (int j = 0; j < values.length; j++) {
                    if (j == 0) {
                        values[j] = 80;
                    } else {
                        values[j] = 15;
                    }
                }
                table.setWidths(values);
                table.setWidthPercentage(100);

                setearRowsColspanStatic(" ", 1, 1, table, Element.ALIGN_LEFT);

                String anioCabecera = "";
                for (int z = 1; z <= anio; z++) {
                    anioCabecera = "AÑO " + z;
                    setearRowsColspanStatic(anioCabecera, 1, 1, table, Element.ALIGN_LEFT);
                }

                if (lstRMF != null) {
                    setearRowsColspanStatic("Utilidad total: (Ingresos - Egresos)", 3, 1, table, Element.ALIGN_LEFT);

                    for (int l = 1; l <= anio; l++) {
                        if (lstTotalesAnio.containsKey(l)) {
                            setearRowsColspanStatic(convertDoubleToTwoDecimals(lstTotalesAnio.get(l)), 1, 1, table,
                                    Element.ALIGN_LEFT);
                        } else {
                            setearRowsColspanStatic("", 1, 1, table, Element.ALIGN_LEFT);
                        }
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createRentabilidadTotales");
        }

        return table;
    }

    public PdfPTable createRentabilidadIngresos(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = null;

        try {

            PlanManejoEntity pme = new PlanManejoEntity();
            pme.setIdPlanManejo(idPlanManejo);
            pme.setCodigoParametro("PGMFA");
            List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository
                    .ListarRentabilidadManejoForestal(pme).getData();
            int i = 0;
            int anio = 0;
            if (lstRMF != null) {
                List<RentabilidadManejoForestalDto> lstIngresos = lstRMF.stream().filter(p -> p.getIdTipoRubro() == 1)
                        .collect(Collectors.toList());
                for (RentabilidadManejoForestalDto renta : lstIngresos) {
                    List<RentabilidadManejoForestalDetalleEntity> lstListaDetalle = new ArrayList<>();
                    if (lstIngresos.size() > 0) {
                        RentabilidadManejoForestalDto PGMFEVALI = lstIngresos.get(i);
                        lstListaDetalle = PGMFEVALI.getListRentabilidadManejoForestalDetalle();
                    }
                    if (lstListaDetalle != null) {
                        for (RentabilidadManejoForestalDetalleEntity detalle : lstListaDetalle) {
                            if (detalle.getAnio() > anio) {
                                anio = detalle.getAnio();
                            }
                        }
                    }

                    i++;
                }
            }
            table = null;
            if (anio > 0) {
                table = new PdfPTable(anio + 1);

                float[] values = new float[anio + 1];
                for (int j = 0; j < values.length; j++) {
                    if (j == 0) {
                        values[j] = 80;
                    } else {
                        values[j] = 15;
                    }
                }

                table.setWidths(values);
                table.setWidthPercentage(100);

                setearRowsColspanStatic("Rubro", 1, 1, table, Element.ALIGN_LEFT);

                String anioCabecera = "";
                for (int z = 1; z <= anio; z++) {
                    anioCabecera = "AÑO " + z;
                    setearRowsColspanStatic(anioCabecera, 1, 1, table, Element.ALIGN_LEFT);
                }

                int contador3 = 0;
                if (lstRMF != null) {
                    List<RentabilidadManejoForestalDto> lstIngresos = lstRMF.stream()
                            .filter(p -> p.getIdTipoRubro() == 1).collect(Collectors.toList());
                    for (RentabilidadManejoForestalDto renta : lstIngresos) {

                        setearRowsColspanData(renta.getRubro(), 1, 1, table, Element.ALIGN_LEFT);

                        List<RentabilidadManejoForestalDetalleEntity> lstListaDetalle = new ArrayList<>();
                        if (lstIngresos.size() > 0) {
                            RentabilidadManejoForestalDto PGMFEVALI = lstIngresos.get(contador3);
                            lstListaDetalle = PGMFEVALI.getListRentabilidadManejoForestalDetalle();
                        }
                        if (lstListaDetalle != null) {
                            for (int l = 1; l <= anio; l++) {
                                int finalI = l;
                                List<RentabilidadManejoForestalDetalleEntity> lstDetalleAnios = lstListaDetalle.stream()
                                        .filter(a -> a.getAnio() == finalI).collect(Collectors.toList());
                                if (lstDetalleAnios.size() > 0) {
                                    for (RentabilidadManejoForestalDetalleEntity det : lstDetalleAnios) {
                                        setearRowsColspanData(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table,
                                                Element.ALIGN_LEFT);
                                    }
                                } else {
                                    setearRowsColspanData("", 1, 1, table, Element.ALIGN_LEFT);
                                }
                            }
                        }

                        contador3++;
                    }
                }

            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createRentabilidadIngresos");
        }

        return table;
    }

    public PdfPTable createRentabilidadEgresos(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = null;
        try {

            PlanManejoEntity pme = new PlanManejoEntity();
            pme.setIdPlanManejo(idPlanManejo);
            pme.setCodigoParametro("PGMFA");
            List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository
                    .ListarRentabilidadManejoForestal(pme).getData();
            int i = 0;
            int anio = 0;
            if (lstRMF != null) {
                List<RentabilidadManejoForestalDto> lstIngresos = lstRMF.stream().filter(p -> p.getIdTipoRubro() == 2)
                        .collect(Collectors.toList());
                for (RentabilidadManejoForestalDto renta : lstIngresos) {
                    List<RentabilidadManejoForestalDetalleEntity> lstListaDetalle = new ArrayList<>();
                    if (lstIngresos.size() > 0) {
                        RentabilidadManejoForestalDto PGMFEVALI = lstIngresos.get(i);
                        lstListaDetalle = PGMFEVALI.getListRentabilidadManejoForestalDetalle();
                    }
                    if (lstListaDetalle != null) {
                        for (RentabilidadManejoForestalDetalleEntity detalle : lstListaDetalle) {
                            if (detalle.getAnio() > anio) {
                                anio = detalle.getAnio();
                            }
                        }
                    }

                    i++;
                }
            }

            if (anio > 0) {
                table = new PdfPTable(anio + 1);

                float[] values = new float[anio + 1];
                for (int j = 0; j < values.length; j++) {
                    if (j == 0) {
                        values[j] = 80;
                    } else {
                        values[j] = 15;
                    }
                }
                table.setWidths(values);
                table.setWidthPercentage(100);
                int size = 30;

                setearRowsColspanStatic("Rubro", 1, 1, table, Element.ALIGN_LEFT);

                String anioCabecera = "";
                for (int z = 1; z <= anio; z++) {
                    anioCabecera = "AÑO " + z;
                    setearRowsColspanStatic(anioCabecera, 1, 1, table, Element.ALIGN_LEFT);
                }

                int contador3 = 0;
                if (lstRMF != null) {
                    List<RentabilidadManejoForestalDto> lstIngresos = lstRMF.stream()
                            .filter(p -> p.getIdTipoRubro() == 2).collect(Collectors.toList());
                    for (RentabilidadManejoForestalDto renta : lstIngresos) {
                        setearRowsColspanData(renta.getRubro(), 1, 1, table, Element.ALIGN_LEFT);

                        List<RentabilidadManejoForestalDetalleEntity> lstListaDetalle = new ArrayList<>();
                        if (lstIngresos.size() > 0) {
                            RentabilidadManejoForestalDto PGMFEVALI = lstIngresos.get(contador3);
                            lstListaDetalle = PGMFEVALI.getListRentabilidadManejoForestalDetalle();
                        }
                        if (lstListaDetalle != null) {
                            for (int l = 1; l <= anio; l++) {
                                int finalI = l;
                                List<RentabilidadManejoForestalDetalleEntity> lstDetalleAnios = lstListaDetalle.stream()
                                        .filter(a -> a.getAnio() == finalI).collect(Collectors.toList());
                                if (lstDetalleAnios.size() > 0) {
                                    for (RentabilidadManejoForestalDetalleEntity det : lstDetalleAnios) {
                                        setearRowsColspanData(convertDoubleToTwoDecimals(det.getMonto()), 1, 1, table,
                                                Element.ALIGN_LEFT);
                                    }
                                } else {
                                    setearRowsColspanData("", 1, 1, table, Element.ALIGN_LEFT);
                                }
                            }
                        }

                        contador3++;
                    }
                }

            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createRentabilidadEgresos");
        }

        return table;
    }

    public void programaInversionesTab13(Document document, Integer idPlanManejo) throws Exception {

        try {

            Paragraph preface = new Paragraph();
            createSubTitulo2(document, "13.1", "Flujo de Caja");
            createSubSubTitulo(document, "13.1.1", "Ingreso");

            PlanManejoEntity param = new PlanManejoEntity();
            param.setIdPlanManejo(idPlanManejo);
            param.setCodigoParametro("PGMFA");
            ResultClassEntity resultRenta = rentabilidadManejoForestalRepository
                    .ListarRentabilidadManejoForestal(param);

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

                listaAnioIngreso = new ArrayList<>();

                for (RentabilidadManejoForestalDto e : listaFlujoCajaIngreso) {
                    for (RentabilidadManejoForestalDetalleEntity el : e.getListRentabilidadManejoForestalDetalle()) {
                        listaAnioIngreso.add(el.getAnio());
                    }
                }

                listaAnioIngreso = listaAnioIngreso.stream().distinct().collect(Collectors.toList());
                Collections.sort(listaAnioIngreso);

                RentabilidadManejoForestalDto rentabilidadManejoForestalDto = new RentabilidadManejoForestalDto();
                rentabilidadManejoForestalDto.setRubro("TOTAL");
                RentabilidadManejoForestalDetalleEntity rentabilidadManejoForestalDetalleEntity = null;
                List<RentabilidadManejoForestalDetalleEntity> listRentabilidadManejoForestalDetalle = new ArrayList<>();
                for (Integer e : listaAnioIngreso) {
                    rentabilidadManejoForestalDetalleEntity = new RentabilidadManejoForestalDetalleEntity();
                    rentabilidadManejoForestalDetalleEntity.setAnio(e);
                    rentabilidadManejoForestalDetalleEntity.setMonto(
                            sumarColumna(listaFlujoCajaIngreso, e));
                    listRentabilidadManejoForestalDetalle.add(rentabilidadManejoForestalDetalleEntity);
                }

                rentabilidadManejoForestalDto
                        .setListRentabilidadManejoForestalDetalle(listRentabilidadManejoForestalDetalle);
                listaFlujoCajaIngreso.add(rentabilidadManejoForestalDto);

                // FIN FLUJO CAJA INGRESO

                // FLUJO CAJA EGRESO
                listaFlujoCajaEgreso = listaProgramaInversiones.stream()
                        .filter(c -> c.getIdTipoRubro().equals(2))
                        .collect(Collectors.toList());

                listaAnioEgreso = new ArrayList<>();

                for (RentabilidadManejoForestalDto e : listaFlujoCajaEgreso) {
                    for (RentabilidadManejoForestalDetalleEntity el : e.getListRentabilidadManejoForestalDetalle()) {
                        listaAnioEgreso.add(el.getAnio());
                    }
                }

                listaAnioEgreso = listaAnioEgreso.stream().distinct().collect(Collectors.toList());
                Collections.sort(listaAnioEgreso);

                rentabilidadManejoForestalDto = new RentabilidadManejoForestalDto();
                rentabilidadManejoForestalDto.setRubro("TOTAL");
                rentabilidadManejoForestalDetalleEntity = null;
                listRentabilidadManejoForestalDetalle = new ArrayList<>();
                for (Integer e : listaAnioEgreso) {
                    rentabilidadManejoForestalDetalleEntity = new RentabilidadManejoForestalDetalleEntity();
                    rentabilidadManejoForestalDetalleEntity.setAnio(e);
                    rentabilidadManejoForestalDetalleEntity.setMonto(sumarColumna(listaFlujoCajaEgreso, e));
                    listRentabilidadManejoForestalDetalle.add(rentabilidadManejoForestalDetalleEntity);
                }

                rentabilidadManejoForestalDto
                        .setListRentabilidadManejoForestalDetalle(listRentabilidadManejoForestalDetalle);
                listaFlujoCajaEgreso.add(rentabilidadManejoForestalDto);

                // FIN FLUJO CAJA EGRESO

                // NECESIDADES DE FINANCIAMIENTO
                if (listaProgramaInversiones != null && !listaProgramaInversiones.isEmpty()) {

                    listaNecesidadesFinanciamiento = listaProgramaInversiones.stream()
                            .filter(c -> c.getIdTipoRubro().equals(3))
                            .collect(Collectors.toList());

                }
            }

            PdfPTable table = new PdfPTable(1);
            float[] medidaCeldas = { 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Rubro", 1, table);

            if (listaFlujoCajaIngreso != null && !listaFlujoCajaIngreso.isEmpty()) {
                Integer columnas = listaAnioIngreso.size();

                table = new PdfPTable(columnas + 1);
                medidaCeldas = new float[columnas + 1];
                medidaCeldas[0] = 1.10f;
                for (Integer i = 1; i <= columnas; i++) {
                    medidaCeldas[i] = 0.50f;
                }
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);

                setearBodyStaticAnio("Rubro", 1, table);
                for (Integer anio : listaAnioIngreso) {
                    setearBodyStaticAnio("Año " + anio.toString(), 1, table);
                }

                for (RentabilidadManejoForestalDto element : listaFlujoCajaIngreso) {
                    setearBodyDataAnio(element.getRubro() == null ? "" : element.getRubro(), 1, table);
                    BigDecimal monto = BigDecimal.ZERO;
                    for (Integer anio : listaAnioIngreso) {
                        monto = BigDecimal.ZERO;
                        for (RentabilidadManejoForestalDetalleEntity e : element
                                .getListRentabilidadManejoForestalDetalle()) {
                            if (anio == e.getAnio()) {
                                monto = monto.add(new BigDecimal(e.getMonto(), MathContext.DECIMAL64));
                            }
                        }
                        setearBodyDataAnio(convertBigDecimalToFourDecimalsSm(monto), 1, table);
                    }
                }
            }

            document.add(table);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createSubSubTitulo(document, "13.1.2", "Egreso");

            table = new PdfPTable(1);
            medidaCeldas = new float[] { 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Rubro", 1, table);

            if (listaFlujoCajaEgreso != null && !listaFlujoCajaEgreso.isEmpty()) {
                Integer columnas = listaAnioEgreso.size();

                table = new PdfPTable(columnas + 1);
                medidaCeldas = new float[columnas + 1];
                medidaCeldas[0] = 1.10f;
                for (Integer i = 1; i <= columnas; i++) {
                    medidaCeldas[i] = 0.50f;
                }
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);

                setearBodyStaticAnio("Rubro", 1, table);
                for (Integer anio : listaAnioEgreso) {
                    setearBodyStaticAnio("Año " + anio.toString(), 1, table);
                }

                for (RentabilidadManejoForestalDto element : listaFlujoCajaEgreso) {
                    setearBodyDataAnio(element.getRubro() == null ? "" : element.getRubro(), 1, table);
                    BigDecimal monto = BigDecimal.ZERO;
                    for (Integer anio : listaAnioEgreso) {
                        monto = BigDecimal.ZERO;
                        for (RentabilidadManejoForestalDetalleEntity e : element
                                .getListRentabilidadManejoForestalDetalle()) {
                            if (anio == e.getAnio()) {
                                monto = monto.add(new BigDecimal(e.getMonto(), MathContext.DECIMAL64));
                            }
                        }
                        setearBodyDataAnio(convertBigDecimalToFourDecimalsSm(monto), 1, table);
                    }
                }
            }

            document.add(table);
            /*
             * preface = new Paragraph();
             * addEmptyLine(preface, 1);
             * preface.add(new Paragraph("        TOTALES ", subTituloTabla));
             * addEmptyLine(preface, 1);
             * document.add(preface);
             */
            createDescripcionSubTitulo(document, "TOTALES");

            table = new PdfPTable(1);
            medidaCeldas = new float[] { 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("", 1, table);

            if (listaFlujoCajaEgreso != null && !listaFlujoCajaEgreso.isEmpty() &&
                    listaFlujoCajaIngreso != null && !listaFlujoCajaIngreso.isEmpty()) {

                Integer columnas = listaAnioEgreso.size();
                table = new PdfPTable(columnas + 1);
                medidaCeldas = new float[columnas + 1];
                medidaCeldas[0] = 1.10f;
                for (Integer i = 1; i <= columnas; i++) {
                    medidaCeldas[i] = 0.50f;
                }
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);

                setearBodyStaticAnio("", 1, table);
                for (Integer anio : listaAnioEgreso) {
                    setearBodyStaticAnio("Año " + anio.toString(), 1, table);
                }

                RentabilidadManejoForestalDto totalIngreso = listaFlujoCajaIngreso
                        .get(listaFlujoCajaIngreso.size() - 1);
                RentabilidadManejoForestalDto totalEgreso = listaFlujoCajaEgreso.get(listaFlujoCajaEgreso.size() - 1);

                Double monto = 0.0;
                setearBodyDataAnio("Total (Ingresos - Egresos)", 1, table);

                for (Integer anio : listaAnioEgreso) {
                    monto = 0.0;

                    List<RentabilidadManejoForestalDetalleEntity> listaIngreso = totalIngreso
                            .getListRentabilidadManejoForestalDetalle().stream()
                            .filter(c -> c.getAnio() != null && c.getAnio().equals(anio))
                            .collect(Collectors.toList());

                    List<RentabilidadManejoForestalDetalleEntity> listaEgreso = totalEgreso
                            .getListRentabilidadManejoForestalDetalle().stream()
                            .filter(c -> c.getAnio() != null && c.getAnio().equals(anio))
                            .collect(Collectors.toList());

                    Double montoIngreso = listaIngreso != null && !listaIngreso.isEmpty()
                            ? listaIngreso.get(0).getMonto()
                            : 0.0;
                    Double montoEgreso = listaEgreso != null && !listaEgreso.isEmpty() ? listaEgreso.get(0).getMonto()
                            : 0.0;

                    monto = montoIngreso - montoEgreso;

                    setearBodyDataAnio(convertDoubleToFourDecimalsSm(monto), 1, table);
                }

                document.add(table);

            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - programaInversionesTab12 " + e.getMessage());
            e.printStackTrace();
        }

    }

    public PdfPTable createActCronogramaPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = null;
        try {

            CronogramaActividadEntity request = new CronogramaActividadEntity();
            request.setCodigoProceso("PGMFA");
            request.setIdPlanManejo(idPlanManejo);
            List<CronogramaActividadEntity> lstcrono = cronograma.listarCronogramaActividad(request).getData();

            int anio = 20;
            int j = 0;
            if (lstcrono != null) {
                for (CronogramaActividadEntity detalle1 : lstcrono) {
                    List<CronogramaActividadDetalleEntity> lstListaDetalle = new ArrayList<>();
                    if (lstcrono.size() > 0) {
                        CronogramaActividadEntity PGMFEVALI = lstcrono.get(j);
                        lstListaDetalle = PGMFEVALI.getDetalle();
                    }
                    if (lstListaDetalle != null) {
                        for (CronogramaActividadDetalleEntity detalle : lstListaDetalle) {
                            if (detalle.getAnio() > anio) {
                                /* anio = detalle.getAnio(); */
                            }
                        }
                    }
                }
            }

            table = new PdfPTable(1 + anio);

            float[] values = new float[anio + 1];
            for (int x = 0; x < values.length; x++) {
                if (x == 0) {
                    values[x] = 80;
                } else {
                    values[x] = 15;
                }
            }

            table.setWidths(values);
            table.setWidthPercentage(100);

            setearRowsColspanStatic("Actividad", 1, 1, table, Element.ALIGN_LEFT);

            String anioCabecera = "";
            for (int i = 1; i <= anio; i++) {
                anioCabecera = "AÑO " + i;
                setearRowsColspanStatic(anioCabecera, 1, 1, table, Element.ALIGN_LEFT);
            }

            if (lstcrono != null) {

                for (CronogramaActividadEntity detalle : lstcrono) {
                    setearRowsColspanData(detalle.getActividad(), 1, 1, table, Element.ALIGN_LEFT);

                    List<CronogramaActividadDetalleEntity> lstListaDetalle = detalle.getDetalle();

                    if (lstListaDetalle != null) {
                        for (int i = 1; i <= anio; i++) {
                            int finalI = i;
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == finalI && a.getMarcado() != null
                                            && a.getMarcado().equals(1))
                                    .collect(Collectors.toList());
                            setearRowsColspanData(lstDetalleMeses.size() > 0 ? "X" : "", 1, 1, table,
                                    Element.ALIGN_CENTER);
                        }
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createActCronogramaPGMFA");
        }

        return table;
    }

    public PdfPTable createAspectosCompPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);

        try {
            table.setWidthPercentage(95);

            // 15. ASPECTOS COMPLEMENTARIOS (47)
            //InformacionGeneralDEMAEntity aspectosComRequest = new InformacionGeneralDEMAEntity();
            //aspectosComRequest.setCodigoProceso("PGMFA");
            //aspectosComRequest.setIdPlanManejo(idPlanManejo);
            //ResultEntity<InformacionGeneralDEMAEntity> lstAspectos = infoGeneralDemaRepo
            //        .listarInformacionGeneralDema(aspectosComRequest);


            InformacionGeneralDto info = new InformacionGeneralDto();
            InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
            oip.setIdPlanManejo(idPlanManejo);
            var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
            if(listInfo!=null && !listInfo.isEmpty()){
                info = listInfo.get(0);
            }

            //if (lstAspectos.getData() != null) {
            //    for (InformacionGeneralDEMAEntity detalle : lstAspectos.getData()) {
                    setearRowsColspanData(info.getDetalle(), 1, 1, table, Element.ALIGN_LEFT);
            //    }
            //}
        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createAspectosCompPGMFA");
        }

        return table;
    }

    public static String toString(Object o) {
        if (o == null) {
            return "";
        }
        return o.toString();
    }

    public double redondearDecimales(double valorInicial, int numeroDecimales) {
        double parteEntera, resultado;
        resultado = valorInicial;
        parteEntera = Math.floor(resultado);
        resultado = (resultado - parteEntera) * Math.pow(10, numeroDecimales);
        resultado = Math.round(resultado);
        resultado = (resultado / Math.pow(10, numeroDecimales)) + parteEntera;
        return resultado;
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

    private String convertDoubleNoDecimals(Double d) {

        String data = "";
        if (d != null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.0f", d).toString();
        }
        return data;
    }

    private String convertBigDecimalNoDecimals(BigDecimal d) {

        String data = "";
        if (d != null) {
            d = d.setScale(0, BigDecimal.ROUND_HALF_EVEN);
            data = d.toString();
        }
        return data;
    }

    private String convertDoubleToTwoDecimals(Double d) {

        String data = "";
        if (d != null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.2f", d).toString();
        }
        return data;
    }

    private String convertBigDecimalToTwoDecimals(BigDecimal d) {

        String data = "";
        if (d != null) {
            d = d.setScale(2, BigDecimal.ROUND_HALF_EVEN);
            data = d.toString();
        }
        return data;
    }

    private String convertDoubleToFourDecimals(Double d) {

        String data = "";
        if (d != null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.4f", d).toString();
        }
        return data;
    }

    private String convertBigDecimalToFourDecimals(BigDecimal d) {

        String data = "";
        if (d != null) {
            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data = d.toString();
        }
        return data;
    }

    private void createDescripcionSubTitulo(Document document, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo = { 0.08f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder("", 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createDescripcionSubTitulo " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createDescripcionSubTitulo2(Document document, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(1);

            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder("", 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createDescripcionSubTitulo " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createDescripcionSubTitulo3(Document document, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(1);

            tableTitulo.setWidthPercentage(100);

            setearBodyDataTitleborder("", 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createDescripcionSubTitulo " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createSubTitulo(Document document, String numeroSubSubSeccion, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo = { 0.08f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createSubTitulo " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createSubTitulo2(Document document, String numeroSubSubSeccion, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo = { 0.10f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createSubTitulo2 " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void createSubSubTitulo(Document document, String numeroSubSubSeccion, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            float[] medidaCeldasTitulo = { 0.12f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createSubSubTitulo " + e.getMessage());
            e.printStackTrace();
        }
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

    private static void setearBodyStatic(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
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

    private static void setearRowsColspanData(String dato, Integer row, Integer colum, PdfPTable table,
            Integer alignHorizontal) {

        dato = dato != null ? dato : "";
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(5);
        c.setHorizontalAlignment(alignHorizontal);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearRowsColspanDataNoBorde(String dato, Integer row, Integer colum, PdfPTable table,
            Integer alignHorizontal) {

        /*
         * public static final int ALIGN_LEFT = 0;
         * public static final int ALIGN_CENTER = 1;
         * public static final int ALIGN_RIGHT = 2;
         * Element.ALIGN_LEFT
         * Element.ALIGN_CENTER
         */

        dato = dato != null ? dato : "";
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(5);
        c.setBorder(0);
        c.setHorizontalAlignment(alignHorizontal);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearRowsColspanStatic(String dato, Integer row, Integer colum, PdfPTable table,
            Integer alignHorizontal) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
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
    private static void setearRowsColspanStaticVertical(String dato, Integer row, Integer colum, PdfPTable table,
            Integer alignHorizontal) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        
        Color colorBody = new Color(242, 242, 242);

        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        c.setUseAscender(true);
        c.setRotation(90);
        table.addCell(c);
    }

    private String buscarTipoDocumento(List<ParametroValorEntity> lista, String codigo) {
        String data = "";
        if (codigo != null) {
            for (ParametroValorEntity e : lista) {
                if (e.getCodigo().equals(codigo)) {
                    data = e.getValor1();
                }
            }
        }
        return data;
    }

    private String obtenerCuenca(CuencaSubCuencaDto cuenca, String idCuenca) {
        String data = "";

        if (cuenca != null && cuenca.getData() != null && !cuenca.getData().isEmpty() && idCuenca != null) {
            List<CuencaSubCuencaDto.Data> d = cuenca.getData().stream()
                    .filter(c -> c.getIdCuenca() != null && c.getIdCuenca().equals(Integer.parseInt(idCuenca)))
                    .collect(Collectors.toList());

            if (d != null && !d.isEmpty()) {
                data = d.get(0).getCuenca();
            }
        }

        return data;
    }

    private String obtenerSubCuenca(CuencaSubCuencaDto cuenca, String idSubcuenca) {
        String data = "";

        if (cuenca != null && cuenca.getData() != null && !cuenca.getData().isEmpty() && idSubcuenca != null) {
            List<CuencaSubCuencaDto.Data> d = cuenca.getData().stream()
                    .filter(c -> c.getIdSubCuenca() != null && c.getIdSubCuenca().equals(Integer.parseInt(idSubcuenca)))
                    .collect(Collectors.toList());

            if (d != null && !d.isEmpty()) {
                data = d.get(0).getSubCuenca();
            }
        }

        return data;
    }

    private String buscarEspecieFauna(List<EspecieFaunaEntity> lista, Integer idFauna) {
        String data = "";
        if (lista != null && !lista.isEmpty() && idFauna != null) {
            for (EspecieFaunaEntity e : lista) {
                if (e.getIdEspecie() == idFauna) {
                    data = e.getAmenaza();
                }
            }
        }
        return data;
    }

    private Double sumaAreaGeometria(List<PlanManejoGeometriaEntity> lista) {
        Double sumaTotal = 0.0;
        for (PlanManejoGeometriaEntity e : lista) {
            if (e.getArea() != null) {
                sumaTotal += e.getArea();
            }

        }
        return sumaTotal;
    }

    private Double obtenerPorcentaje(Double numero, Double total) {
        Double d = 0.0;

        if (total > 0) {
            d = (numero / total) * 100;
        }

        d = Math.round(d * 100.0) / 100.0;

        return d;

    }

    private String obtenerTotal(List<VolumenComercialPromedioCabeceraDto> lista, Integer idBosque) {
        String suma = "";
        Double cont1 = 0.0;
        Double cont2 = 0.0;
        Double cont3 = 0.0;
        Double cont4 = 0.0;

        for (VolumenComercialPromedioCabeceraDto e : lista) {
            for (VolumenComercialPromedioEspecieDto lst : e.getListEspecie()) {
                if (lst.getIdTipoBosque() == idBosque) {
                    cont1 = cont1 + lst.getCantidadArb().doubleValue();
                    cont2 = cont2 + lst.getTotalArb().doubleValue();
                    cont3 = cont3 + lst.getVolumenComercialPromedio().doubleValue();
                    cont4 = cont4 + lst.getVolumenComercialPromedioTotal().doubleValue();
                }
            }
        }
        suma = String.valueOf(cont1 + cont2 + cont3 + cont4);
        return suma;

    }

    private void createTitulo(Document document, String numeroSubSubSeccion, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo = { 0.07f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(98);

            setearBodyDataTitle2(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitle2(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo2 " + e.getMessage());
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

    private void createTitulo2(Document document, String numeroSubSubSeccion, String descripcion) {

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo = { 0.09f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(98);

            setearBodyDataTitle2(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitle2(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo2 " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String convertDoubleToFourDecimalsSm(Double d) {

        String data = "";
        if (d != null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.0000");
            data = formatter.format(d);
        }
        return data;
    }

    private String convertDoubleToThreeDecimalsSm(Double d) {

        String data = "";
        if (d != null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.000");
            data = formatter.format(d);
        }
        return data;
    }

    private String convertBigDecimalToFourDecimalsSm(BigDecimal d) {

        String data = "";
        if (d != null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.0000");

            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data = formatter.format(d);
        }
        return data;
    }

    private String convertBigDecimalToThreeDecimals(BigDecimal d) {

        String data = "";
        if (d != null) {
            d = d.setScale(3, BigDecimal.ROUND_HALF_EVEN);
            data = d.toString();
        }
        return data;
    }

    private String convertBigDecimalToThreeDecimalsSm(BigDecimal d) {

        String data = "";
        if (d != null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.000");

            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data = formatter.format(d);
        }
        return data;
    }

    private String convertDoubleToThreeDecimals(Double d) {

        String data = "";
        if (d != null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.3f", d).toString();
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

    private static void setearBodyStaticAnio(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido5f));
        Color colorBody = new Color(242, 242, 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearBodyDataAnio(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido5f));
        c.setColspan(colum);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }
}
