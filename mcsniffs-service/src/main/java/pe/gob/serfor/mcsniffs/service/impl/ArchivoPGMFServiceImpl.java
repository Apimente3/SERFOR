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
import java.math.RoundingMode;
import java.nio.file.Files;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeResponse;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.CondicionMinima.ConsultaInfractorDto;
import pe.gob.serfor.mcsniffs.entity.Dto.CondicionMinima.ConsultarRegenteDto;
import pe.gob.serfor.mcsniffs.entity.Dto.CoreCentral.CuencaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.CoreCentral.ProductoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.DescargarPGMF.DescargarPGMFDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Generico.ParametroDto;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioEspecieDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioEspeciesAbundantesDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioForestalAnexo3DTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioForestalAnexo3DetalleDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.PotencialMaderableValoresPromedioDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.PotencialMaderableValoresPromedioDetalleDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.ResultadoInventarioAnexo3DTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.ResumenEspeciesAbundantesDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.ResumenPotencialMaderableDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.N313_HU03.InfBasicaAereaDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Objetivo.ObjetivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.*;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.ProyeccionCosecha.ProyeccionCosechaCabeceraDto;
import pe.gob.serfor.mcsniffs.entity.Dto.ProyeccionCosecha.ProyeccionCosechaDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenComercialPromedioCabeceraDto;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenComercialPromedioDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenComercialPromedioEspecieDto;
import pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio.VolumenCortaAnualPermisibleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.CapacitacionDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionAmbientalDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.InformacionGeneralDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ParcelaCorteDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.PlanManejoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.RentabilidadManejoForestalDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ResultadosEspeciesMuestreoDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.PotencialProdRecursoForestal.PotencialProduccionForestalEntity;
import pe.gob.serfor.mcsniffs.entity.SolicitudPlantacionForestal.AreaBloqueEntity;
import pe.gob.serfor.mcsniffs.entity.SolicitudPlantacionForestal.SolicitudPlantacionForestalDetalleEntity;
import pe.gob.serfor.mcsniffs.repository.ActividadSilviculturalRepository;
import pe.gob.serfor.mcsniffs.repository.ArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.CapacitacionRepository;
import pe.gob.serfor.mcsniffs.repository.CensoForestalListarRepository;
import pe.gob.serfor.mcsniffs.repository.CensoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.CronogramaActividesRepository;
import pe.gob.serfor.mcsniffs.repository.EvaluacionAmbientalRepository;
import pe.gob.serfor.mcsniffs.repository.GenericoRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionBasicaRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionBasicaUbigeoRepository;
import pe.gob.serfor.mcsniffs.repository.InformacionGeneralRepository;
import pe.gob.serfor.mcsniffs.repository.InventarioCensoForestalDetalleRepository;
import pe.gob.serfor.mcsniffs.repository.ManejoBosqueEspecieRepository;
import pe.gob.serfor.mcsniffs.repository.ManejoBosqueRepository;
import pe.gob.serfor.mcsniffs.repository.MonitoreoRepository;
import pe.gob.serfor.mcsniffs.repository.ObjetivoManejoRepository;
import pe.gob.serfor.mcsniffs.repository.OrdenamientoProteccionRepository;
import pe.gob.serfor.mcsniffs.repository.PGMFAbreviadoRepository;
import pe.gob.serfor.mcsniffs.repository.PGMFArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.ParticipacionComunalRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoGeometriaRepository;
import pe.gob.serfor.mcsniffs.repository.PlanManejoRepository;
import pe.gob.serfor.mcsniffs.repository.PotencialProduccionForestalRepository;
import pe.gob.serfor.mcsniffs.repository.RentabilidadManejoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitantePersonaRepository;
import pe.gob.serfor.mcsniffs.repository.util.FechaUtil;
import pe.gob.serfor.mcsniffs.service.ArchivoPGMFService;
import pe.gob.serfor.mcsniffs.service.InventarioCensoForestalDetalleService;
import pe.gob.serfor.mcsniffs.service.PlanManejoService;
import pe.gob.serfor.mcsniffs.service.client.CoreCentralFeignPideApi;
import pe.gob.serfor.mcsniffs.service.client.FeignPideApi;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoGeometriaService;
import pe.gob.serfor.mcsniffs.service.titulohabilitante.TituloHabilitanteService;

@Service("ArchivoPGMFService")
public class ArchivoPGMFServiceImpl implements ArchivoPGMFService {


    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ArchivoPGMFServiceImpl.class);

    @Autowired
    private InformacionGeneralRepository infoGeneralRepo;

    @Autowired
    private ObjetivoManejoRepository objetivoManejoRepository;

    @Autowired
    private OrdenamientoProteccionRepository ordenamientoProteccionRepository;

    @Autowired
    private PotencialProduccionForestalRepository potencialProduccionForestalRepository;

    @Autowired
    private CensoForestalRepository censoForestalRepository;

    @Autowired
    private FeignPideApi feignPideApi;

    @Autowired
    private CoreCentralFeignPideApi coreCentralFeignPideApi;

    @Autowired
    private EvaluacionAmbientalRepository evaluacionAmbientalRepository;

    @Autowired
    private MonitoreoRepository monitoreoRepository;

    @Autowired
    private ParticipacionComunalRepository participacionComunalRepository;

    @Autowired
    private CapacitacionRepository capacitacionRepository;

    @Autowired
    private PGMFAbreviadoRepository pgmfaBreviadoRepository;

    @Autowired
    private InformacionBasicaRepository informacionBasicaRepository;

    @Autowired
    private InformacionBasicaUbigeoRepository informacionBasicaUbigeoRepository;

    //@Autowired
    //private UnidadFisiograficaRepository unidadFisiograficaRepository;

    @Autowired
    private ManejoBosqueRepository manejoBosqueRepository;

    @Autowired
    private RentabilidadManejoForestalRepository rentabilidadManejoForestalRepository;

    @Autowired
    private CronogramaActividesRepository cronogramaActividadesRepository;

    @Autowired
    private PlanManejoRepository planManejoRepository;

    @Autowired
    private TituloHabilitantePersonaRepository planManejoTHRepository;

    @Autowired
    private PlanManejoGeometriaService planManejoGeometriaService;

    @Autowired
    private InventarioCensoForestalDetalleService inventarioCensoForestalDetalleService;

    @Autowired
    private ManejoBosqueEspecieRepository manejoBosqueEspecieRepository;

    @Autowired
    private InventarioCensoForestalDetalleRepository inventarioCensoForestalDetalleRepository;

    @Autowired
    private PGMFArchivoRepository repository;

    @Autowired
    private PlanManejoGeometriaRepository planManejoGeometriaRepository;

    @Autowired
    private ActividadSilviculturalRepository actividadSilviculturalRepository;

    @Autowired
    private CensoForestalListarRepository censoForestalListarRepository;

    @Autowired
    private ArchivoRepository archivoRepository;

    @Autowired
    private GenericoRepository genericoRepository;

    @Autowired
    private TituloHabilitanteService tituloHabilitanteService;

    @Autowired
    private PlanManejoService planManejoService;

    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
    Font titulo = new Font(Font.HELVETICA, 12f, Font.BOLD);
    Font subTitulo = new Font(Font.HELVETICA, 10f, Font.BOLD);
    static Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);
    static Font contenido5f = new Font(Font.HELVETICA, 5f, Font.COURIER);
    Font subTituloTabla = new Font(Font.HELVETICA, 9f, Font.COURIER);

    Font normal = new Font(Font.HELVETICA, 10f);

    @Override
    public ByteArrayResource archivoConsolidadoPGMF(DescargarPGMFDto obj, String token) throws Exception {
        try {
            File archivo = File.createTempFile("ConsolidadoPGMF", ".pdf");

            FileOutputStream os = new FileOutputStream(archivo);

            return createPDFSolPanFor(os, obj, token,archivo);
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - archivoConsolidadoPGMF"+e.getMessage());
            return null;
        }
    }

    public ByteArrayResource createPDFSolPanFor(FileOutputStream os, DescargarPGMFDto obj, String token, File archivo) throws Exception {
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        document.setMargins(60, 60, 70, 60);

        Document documentSec14 = new Document(PageSize.A4,40,40,40,40);
        documentSec14.setMargins(60, 60, 70, 60);
        Rectangle rectangle = new Rectangle(842.0F,595.0F);
        rectangle = new Rectangle(842.0F,595.0F);
        documentSec14.setPageSize(rectangle);

        try {

            String cabeceraPagina = "";
            String piePagina = "";
            PlanManejoEstadoEntity param = new PlanManejoEstadoEntity();
            param.setIdPlanManejo(obj.getIdPlanManejo());
            param.setCodigoProceso("PGMF");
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

            //InputStream inputStreamCaratula = archivo(obj.getIdPlanManejo(), "PGMFCONSCAR");
            //if (inputStreamCaratula!=null) {
            //    list.add(inputStreamCaratula);
            //}
            InputStream inputStreamCaratula = obtenerArchivoporCodigo(obj.getIdPlanManejo(), "PGMFCONSCAR");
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
                    new Phrase(piePagina+"\n", new Font(bf_courier)), true);
            footer.setBorder(Rectangle.TOP);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.setFooter(footer);

            archivo = File.createTempFile("ConsolidadoPGMF", ".pdf");
            os = new FileOutputStream(archivo);
            PdfWriter writer = PdfWriter.getInstance(document, os);
            document.setHeader(header);
            document.setFooter(footer);
            document.open();


            // SUB TITULO
            Paragraph preface = new Paragraph();
            preface.add(new Paragraph(
                    "Anexo: \n FORMATO DEL PLAN DEL GENERAL DE MANEJO FORESTAL (PGMF) PARA CONCESIONES FORESTALES CON FINES MADERABLES",
                    subTitulo));

            // 1. INFORMACION GENERAL
            //log.info("ArchivoPGMFServiceImpl - 1. INFORMACION GENERAL");
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("1.   INFORMACIÓN GENERAL", subTitulo));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable tableinfoGeneral = informacionGeneral(writer, obj, token);
            document.add(tableinfoGeneral);


            // 2. OBJETIVOS DEL MANJEO
            //log.info("ArchivoPGMFServiceImpl - 2.   OBJETIVOS DEL MANEJO");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("2.   OBJETIVOS DEL MANEJO", subTitulo));
            document.add(preface);
            createSubTitulo(document, "2.1", "Objetivo general");
            PdfPTable tableObjGene = objetivoGeneral(writer, obj);
            document.add(tableObjGene);
            document.add(new Paragraph("\r\n"));
            preface = new Paragraph();
            createSubTitulo(document, "2.2", "Objetivos específicos:");
            PdfPTable tableObjEspecificos = objetivoEspecifico(writer, obj);
            document.add(tableObjEspecificos);
            ampliarAnexo4SinRpta(document, obj,  "PGMFCFFMOBJMPO");

            // 3. INFORMACION BASICA UMF
            //log.info("ArchivoPGMFServiceImpl - 3. INFORMACION BASICA UMF");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("3.   INFORMACIÓN BÁSICA DE LA UMF", subTitulo));
            document.add(preface);
            createSubTitulo(document, "3.1", "Ubicación y extensión");
            createSubSubTitulo(document, "3.1.1", "Ubicación política de la Concesión: (Mapa 1)");
            PdfPTable tableUbiPolitica = ubicacionPolitica(writer, obj, token);
            document.add(tableUbiPolitica);

            createSubSubTitulo(document, "3.1.2", "Coordenadas UTM de la Concesión según contrato (Zona........WGS 84)");
            PdfPTable tableCoordUTM = coordenadasUTM(writer, obj);
            document.add(tableCoordUTM);


            createSubTitulo(document, "3.2", "Accesibilidad");
            accesibilidad(document, obj);

            createSubTitulo(document, "3.3", "Aspectos Físicos (Hidrografía y fisiografía)");
            aspectosFisicos(document, obj);

            createSubTitulo(document, "3.4", "Aspectos Biológicos");
            createSubSubTitulo(document, "3.4.1", "Fauna Silvestre");
            aspectosBiologicos(document, obj);

            createSubSubTitulo(document, "3.4.2", "Tipo de Bosque");
            aspectoTipoBosque(document, obj);


            createSubTitulo(document, "3.5", "Aspectos Socioeconómicos");
            aspectosSocioeconomicos(document, obj);

            createSubTitulo(document, "3.6", "Antecedentes de Uso e Identificación de Conflictos");
            antecedenteIdentifConflicto(document, obj);

            // 4. ORDENAMIENTO Y PROTECCION DE LA UMF
            //log.info("ArchivoPGMFServiceImpl - 4.   ORDENAMIENTO Y PROTECCION DE LA UMF");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("4.   ORDENAMIENTO Y PROTECCIÓN DE LA UMF", subTitulo));
            document.add(preface);
            createSubTitulo(document, "4.1", "Categorías de ordenamiento");
            ordenamientoTab4(document, obj);

            // 5. POTENCIAL DE PRODUCCION DEL RECURSO FORESTAL MADERABLE
            //log.info("ArchivoPGMFServiceImpl - 5. POTENCIAL DE PRODUCCION DEL RECURSO FORESTAL MADERABLE");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("5.   POTENCIAL DE PRODUCCIÓN DEL RECURSO FORESTAL MADERABLE", subTitulo));
            document.add(preface);
            createSubTitulo(document, "5.1", "Características del inventario forestal");
            createSubSubTitulo(document, "5.1.1", "Potencial maderable");
            potencialProduccionTab5(document, obj);

            // 6. MANEJO FORESTAL
            //log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("6.   MANEJO FORESTAL", subTitulo));
            document.add(preface);
            manejoForestalTab6(document, obj, token);

            // 7. EVALUACION DE IMPACTO AMBIENTAL
            //log.info("ArchivoPGMFServiceImpl - 7.   EVALUACIÓN DE IMPACTO AMBIENTAL");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("7.   EVALUACIÓN DE IMPACTO AMBIENTAL", subTitulo));
            document.add(preface);
            createSubTitulo(document, "7.1", "Análisis de impacto Ambiental");
            analisisImpactoAmbientalTab7(document, obj);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            document.newPage();

            createSubTitulo(document, "7.2", "Plan de Gestión Ambiental");
            createSubTituloAlign(document, "", "Identificación de los impactos ambientales generados por la implementación o desarrollo de las actividades necesarias para el aprovechamiento forestal. Deberá incluir para cada impacto identificado una propuesta de medida de mitigación; las cuales pueden ser de carácter preventivo-corrector. Asimismo, se incluye las actividades de vigilancia y seguimiento ambiental de las medidas identificadas. Finalmente desarrolla las acciones de contingencia respecto a accidentes o situaciones no programadas.");
            identificacionImpacAmbientalesTab7(document, obj);

            // 8. MONITOREO
            //log.info("ArchivoPGMFServiceImpl - 8.   MONITOREO");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("8.   MONITOREO", subTitulo));
            document.add(preface);
            createSubTitulo(document, "8.1", "Descripción del sistema de monitoreo");
            monitoreoTab8(document, obj);

            // 9. MONITOREO
            //log.info("ArchivoPGMFServiceImpl - 9.   PARTICIPACIÓN CIUDADANA");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("9.   PARTICIPACIÓN CIUDADANA", subTitulo));
            document.add(preface);
            createSubTitulo(document, "9.1", "En la Formulación del Plan de Manejo Forestal");
            participacionCiudadanaTab9(document, obj);

            // 10. MONITOREO
            //log.info("ArchivoPGMFServiceImpl - 10.   CAPACITACIÓN");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("10.   CAPACITACIÓN", subTitulo));
            document.add(preface);
            createSubTitulo2(document, "10.1", "Objetivos del Plan de Capacitación");
            capacitacionTab10(document, obj);

            // 11. ORGANIZACION DEL MANEJO
            //log.info("ArchivoPGMFServiceImpl - 11.   ORGANIZACIÓN DEL MANEJO");
            preface = new Paragraph();            addEmptyLine(preface, 1);

            preface.add(new Paragraph("11.   ORGANIZACIÓN DEL MANEJO", subTitulo));
            document.add(preface);
            //createTitulo(document, "11.", "ORGANIZACIÓN DEL MANEJO");
            createSubTitulo2(document, "11.1", "Funciones y responsabilidades del personal de la concesión:");
            organizacionTab11(document, obj);


            // 12. PROGRAMA DE INVERSIONES

            Rectangle two = new Rectangle(842.0F, 595.0F);
            document.setPageSize(two);
            document.setMargins(40, 40, 40, 40);
            document.newPage();

            //log.info("ArchivoPGMFServiceImpl - 12.   PROGRAMA DE INVERSIONES");
            createTitulo(document, "12.", "PROGRAMA DE INVERSIONES");
            programaInversionesTab12(document, obj);

            // 13. CRONOGRAMA DE ACTIVIDADES
            document.newPage();
            //log.info("ArchivoPGMFServiceImpl - 13.   CRONOGRAMA DE ACTIVIDADES");
            createTitulo(document, "13.", "CRONOGRAMA DE ACTIVIDADES");
            PdfPTable tableCronogramaActividades = cronogramaActividades(writer, obj);
            document.add(tableCronogramaActividades);


            // 14. CRONOGRAMA DE ACTIVIDADES
            document.newPage();
            document.add(new Paragraph("\r\n"));
            //log.info("ArchivoPGMFServiceImpl - 14.   ANEXOS");
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("14.   ANEXOS", subTitulo));
            document.add(preface);

            createSubTitulo2(document, "Anexo 1: ", "Mapas");
            preface = new Paragraph();

            document.close();
            os.flush();
            os.close();

            /*se  convierte el pdf generado para unir con otros pdf */
            byte[] fileContent = Files.readAllBytes(archivo.toPath());
            InputStream is = new ByteArrayInputStream(fileContent);
            list.add(is);

            InputStream inputStreamMapa = obtenerArchivoporCodigo(obj.getIdPlanManejo(), "TDOCSFMAPGE");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }

            inputStreamMapa = obtenerArchivoporCodigo(obj.getIdPlanManejo(), "TDOCSFMAPORDF");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }

            inputStreamMapa = obtenerArchivoporCodigo(obj.getIdPlanManejo(), "TDOCSFMAPDIVADM");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }

            /*Segunda parte */
            File sec14 = File.createTempFile("sec14", ".pdf");
            FileOutputStream os14 = new FileOutputStream(sec14);

            PdfWriter writerSec14 = PdfWriter.getInstance(documentSec14, os14);
            documentSec14.setHeader(header);
            documentSec14.setFooter(footer);
            documentSec14.open();

            createSubTitulo2(documentSec14, "Anexo 2:", "Lista de las Especies Inventariadas");
            anexosEspeciesInv(documentSec14, obj);

            createSubTitulo2(documentSec14, "Anexo 3:", "Cuadros de Resultados del Inventario Exploratorio");
            anexosResultadoInvExploratorio(documentSec14, obj);
            createSubTitulo2(documentSec14, "Anexo 4:", "Información Complementaria del Plan de Manejo Propuesto");
            pintarTablaAnexoComplementario(documentSec14, obj.getIdPlanManejo(),"PGMF","PGMFCFFMOBJMPO,PGMFCFFMIBUMFACNCSTF,PGMFCFFMIBUMFAFHFLCB,PGMFCFFMIBUMFAFHFISC,PGMFCFFMIBUMFABIOFS,PGMFCFFMIBUMFABIOTB,PGMFCFFMIBUMFASECOCP,PGMFCFFMIBUMFASECOIS,PGMFCFFMIBUMFAUICAUR,PGMFCFFMIBUMFAUICIMC,PGMFCFFMOPUMFCO,PGMFCFFMOPUMFDABBQ,PGMFCFFMOPUMFDABPC,PGMFCFFMPPRFMCIFRF,PGMFCFFMPPRFMRF,PGMFCFFMPPRFMPPRFFS,PGMFCFFMMFST,PGMFCFFMMFCC,PGMFCFFMMFEMDMC,PGMFCFFMMFEFP,PGMFCFFMMFCAPVCAP,PGMFCFFMMFESA,PGMFCFFMMFEPSTSA,PGMFCFFMMFEPSMEAD,PGMFCFFMMNT,PGMFCFFMCAP,PGMFCFFMOM");

            documentSec14.close();
            os14.flush();
            os14.close();
            /*fin segunda parte */

            /*se  convierte el pdf generado para unir con otros pdf */
            byte[] fileContentSec14 = Files.readAllBytes(sec14.toPath());
            InputStream isSec14 = new ByteArrayInputStream(fileContentSec14);
            list.add(isSec14);

            /*DOCUMENTOS PDF_SECCION Documentos Complementarios*/
            List<PlanManejoArchivoEntity> inputStreamDocComplement = obtenerArchivosAnexoComplementario(obj.getIdPlanManejo(),"PGMF","PGMFCFFMOBJMPO,PGMFCFFMIBUMFACNCSTF,PGMFCFFMIBUMFAFHFLCB,PGMFCFFMIBUMFAFHFISC,PGMFCFFMIBUMFABIOFS,PGMFCFFMIBUMFABIOTB,PGMFCFFMIBUMFASECOCP,PGMFCFFMIBUMFASECOIS,PGMFCFFMIBUMFAUICAUR,PGMFCFFMIBUMFAUICIMC,PGMFCFFMOPUMFCO,PGMFCFFMOPUMFDABBQ,PGMFCFFMOPUMFDABPC,PGMFCFFMPPRFMCIFRF,PGMFCFFMPPRFMRF,PGMFCFFMPPRFMPPRFFS,PGMFCFFMMFST,PGMFCFFMMFCC,PGMFCFFMMFEMDMC,PGMFCFFMMFEFP,PGMFCFFMMFCAPVCAP,PGMFCFFMMFESA,PGMFCFFMMFEPSTSA,PGMFCFFMMFEPSMEAD,PGMFCFFMMNT,PGMFCFFMCAP,PGMFCFFMOM");

            if (inputStreamDocComplement!=null) {
                for (PlanManejoArchivoEntity obj2 : inputStreamDocComplement) {
                    InputStream isSec14_3 = obtenerArchivoxIdArchivo(obj.getIdPlanManejo(),obj2.getIdArchivo());
                    list.add(isSec14_3);
                }
            }
            /**/
            // Documentos del regente
            InputStream inputStreamContratoTitular = obtenerArchivoporCodigo(obj.getIdPlanManejo(), "PGMF01C");
            if (inputStreamContratoTitular!=null) { list.add(inputStreamContratoTitular); }

            InputStream inputStreamCertificadoHabilidad = obtenerArchivoporCodigo(obj.getIdPlanManejo(), "PGMF01CR");
            if (inputStreamCertificadoHabilidad!=null) { list.add(inputStreamCertificadoHabilidad); }

            InputStream inputStreamRegistroRegente = obtenerArchivoporCodigo(obj.getIdPlanManejo(), "PGMFREGREGTR");
            if (inputStreamRegistroRegente!=null) { list.add(inputStreamRegistroRegente); }

            /*Se crea un nuevo documento para unir todos los pdfs*/
            File consolidadoPGMF = File.createTempFile("consolidado", ".pdf");
            OutputStream outputStream =  new FileOutputStream(consolidadoPGMF);

            mergePdf(list, outputStream);
            byte[] fileContent2 = Files.readAllBytes(consolidadoPGMF.toPath());

            return new ByteArrayResource(fileContent2);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createPDFSolPanFor"+e.getMessage());
            e.printStackTrace();
        } finally {
            document.close();
        }

        return new ByteArrayResource(null);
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
            //log.info("inputStream**** {}",inputStream.toString());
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

    private void anexosResultadoInvExploratorio(Document document, DescargarPGMFDto obj){
        //ResultadoInventarioAnexo3DTO

        try {

            ResultadoInventarioAnexo3DTO resultadoAnexoPotencial = new ResultadoInventarioAnexo3DTO();
            ResultEntity resultData = inventarioCensoForestalDetalleService.ListarInventarioForestalAnexo3(obj.getIdPlanManejo());

            if (resultData!=null && resultData.getItem()!=null) {
                resultadoAnexoPotencial = (ResultadoInventarioAnexo3DTO) resultData.getItem();
            }

            boolean sinBQPotencial = false;
            PdfPTable table = new PdfPTable(10);

            createDescripcionSubTitulo(document, "Volumen Potencial(+20cm Dap)");

            for (InventarioForestalAnexo3DTO element : resultadoAnexoPotencial.getInventarioForestalAnexo3()) {
                table = new PdfPTable(10);
                float[] medidaCeldas = {1.00f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f };
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);

                sinBQPotencial = false;
                if (element.getTxBloque() !=null && element.getTxBloque().equals("UMF")) {
                    sinBQPotencial = true;
                }

                if (!sinBQPotencial) {
                    setearRowsColspanStatic("Bloque quinquenal N°: " +(element.getTxBloque()==null ? "" : element.getTxBloque()), 1, 8, table);
                }else{
                    setearRowsColspanStatic("", 1, 8, table);
                }
                setearRowsColspanStatic("Área: "+(element.getAreaBloque()==null ? "" : convertBigDecimalToFourDecimalsSm(element.getAreaBloque())), 1, 2, table);
                setearRowsColspanStatic("Tipo de bosque / Esrato: "+(element.getTxTipoBosque()==null ? "" : element.getTxTipoBosque()), 1, 8, table);
                setearRowsColspanStatic("Área: "+(element.getAreaTipoBosque()==null ? "" : convertBigDecimalToFourDecimalsSm(element.getAreaTipoBosque())), 1, 2, table);


                setearRowsColspanStatic("Especie (Nombre Común): ", 2, 1, table);
                setearRowsColspanStatic("Var", 2, 1, table);

                setearRowsColspanStatic("Dap(cm)", 1, 6, table);

                setearRowsColspanStatic("Total en el tipo de bosque", 2, 1, table);
                setearRowsColspanStatic("Total por ha", 2, 1, table);

                setearRowsColspanStatic("20-30", 1, 1, table);
                setearRowsColspanStatic("30-40", 1, 1, table);
                setearRowsColspanStatic("40-50", 1, 1, table);
                setearRowsColspanStatic("50-60", 1, 1, table);
                setearRowsColspanStatic("60-70", 1, 1, table);
                setearRowsColspanStatic("70+", 1, 1, table);

                for (InventarioForestalAnexo3DetalleDTO x : element.getListInventarioForestalAnexo3DetalleDTO()) {
                    setearRowsColspanData(x.getNombreComun()==null ? "" : x.getNombreComun() , x.getInventarioEspecies().size(), 1, table);

                    for (InventarioEspecieDTO y : x.getInventarioEspecies()) {

                        setearRowsColspanData(y.getValor()==null ? "" : y.getValor() , 1, 1, table);

                        if(y.getValor()!=null && y.getValor().equals("Vp m3")){
                            setearRowsColspanData(convertBigDecimalToThreeDecimals(y.getValor20a30()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToThreeDecimals(y.getValor30a40()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToThreeDecimals(y.getValor40a50()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToThreeDecimals(y.getValor50a60()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToThreeDecimals(y.getValor60a70()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToThreeDecimals(y.getValor70amas()) , 1, 1, table);

                            setearRowsColspanData(convertBigDecimalToThreeDecimals(y.getValorTotalTipobosque()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToThreeDecimals(y.getValorSuma()) , 1, 1, table);
                        }else{
                            setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor20a30()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor30a40()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor40a50()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor50a60()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor60a70()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor70amas()) , 1, 1, table);

                            setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValorTotalTipobosque()) , 1, 1, table);
                            setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValorSuma()) , 1, 1, table);
                        }
                    }
                }
                setearRowsColspanData("Total" , 1, 1, table);
                setearRowsColspanData("N" , 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN20a30VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN30a40VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN40a50VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN50a60VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN60a70VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalN70amasVP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalNTipoBosqueVP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalNHAVP()), 1, 1, table);

                setearRowsColspanData("Total" , 1, 1, table);
                setearRowsColspanData("AB m2" , 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB20a30VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB30a40VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB40a50VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB50a60VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB60a70VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalAB70amasVP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalABTipoBosqueVP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoPotencial.getSumaTotalABHAVP()), 1, 1, table);

                setearRowsColspanData("Total" , 1, 1, table);
                setearRowsColspanData("Vp m3" , 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimals(resultadoAnexoPotencial.getSumaTotalV20a30VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimals(resultadoAnexoPotencial.getSumaTotalV30a40VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimals(resultadoAnexoPotencial.getSumaTotalV40a50VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimals(resultadoAnexoPotencial.getSumaTotalV50a60VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimals(resultadoAnexoPotencial.getSumaTotalV60a70VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimals(resultadoAnexoPotencial.getSumaTotalV70amasVP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimals(resultadoAnexoPotencial.getSumaTotalVTipoBosqueVP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimals(resultadoAnexoPotencial.getSumaTotalVHAVP()), 1, 1, table);

                document.add(table);

                Paragraph preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
            }
            ResultadoInventarioAnexo3DTO resultadoAnexoFustal = new ResultadoInventarioAnexo3DTO();
            resultData = inventarioCensoForestalDetalleService.ListarInventarioForestalFustalConcesion(obj.getIdPlanManejo());

            if (resultData!=null && resultData.getItem()!=null) {
                resultadoAnexoFustal = (ResultadoInventarioAnexo3DTO) resultData.getItem();
            }

            sinBQPotencial = false;
            table = new PdfPTable(6);

            createDescripcionSubTitulo(document, "Fustales (10.0 - 19.9cm Dap)");

            for (InventarioForestalAnexo3DTO element : resultadoAnexoFustal.getInventarioForestalAnexo3()) {
                table = new PdfPTable(6);
                float[] medidaCeldas = {1.00f, 0.20f, 0.20f, 0.20f, 0.20f, 0.20f};
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);

                sinBQPotencial = false;
                if (element.getTxBloque() !=null && element.getTxBloque().equals("UMF")) {
                    sinBQPotencial = true;
                }

                if (!sinBQPotencial) {
                    setearRowsColspanStatic("Bloque quinquenal N°: " +(element.getTxBloque()==null ? "" : element.getTxBloque()), 1, 4, table);
                }else{
                    setearRowsColspanStatic("", 1, 4, table);
                }
                setearRowsColspanStatic("Área: "+(element.getAreaBloque()==null ? "" : convertBigDecimalToFourDecimalsSm(element.getAreaBloque())), 1, 2, table);
                setearRowsColspanStatic("Tipo de bosque / Esrato: "+(element.getTxTipoBosque()==null ? "" : element.getTxTipoBosque()), 1, 4, table);
                setearRowsColspanStatic("Área: "+(element.getAreaTipoBosque()==null ? "" : convertBigDecimalToFourDecimalsSm(element.getAreaTipoBosque())), 1, 2, table);

                setearRowsColspanStatic("Especie (Nombre Común): ", 2, 1, table);
                setearRowsColspanStatic("Var", 2, 1, table);

                setearRowsColspanStatic("Dap(cm)", 1, 2, table);

                setearRowsColspanStatic("Total en el tipo de bosque", 2, 1, table);
                setearRowsColspanStatic("Total por ha", 2, 1, table);

                setearRowsColspanStatic("10-15", 1, 1, table);
                setearRowsColspanStatic("15-20", 1, 1, table);

                for (InventarioForestalAnexo3DetalleDTO x : element.getListInventarioForestalAnexo3DetalleDTO()) {
                    setearRowsColspanData(x.getNombreComun()==null ? "" : x.getNombreComun() , x.getInventarioEspecies().size(), 1, table);

                    for (InventarioEspecieDTO y : x.getInventarioEspecies()) {

                        setearRowsColspanData(y.getValor()==null ? "" : y.getValor() , 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor10a15()) , 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValor15a20()) , 1, 1, table);

                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValorTotalTipobosque()) , 1, 1, table);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getValorSuma()) , 1, 1, table);
                    }
                }
                setearRowsColspanData("Total" , 1, 1, table);
                setearRowsColspanData("N" , 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoFustal.getSumaTotalN10a15VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoFustal.getSumaTotalN15a20VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoFustal.getSumaTotalNTipoBosqueVP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoFustal.getSumaTotalNHAVP()), 1, 1, table);

                setearRowsColspanData("Total" , 1, 1, table);
                setearRowsColspanData("AB m2" , 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoFustal.getSumaTotalAB10a15VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoFustal.getSumaTotalAB15a20VP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoFustal.getSumaTotalABTipoBosqueVP()), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimals(resultadoAnexoFustal.getSumaTotalABHAVP()), 1, 1, table);

                document.add(table);

                Paragraph preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
            }
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - anexosResultadoInvExploratorio"+e.getMessage());
            e.printStackTrace();
        }
    }

    private void anexosEspeciesInv(Document document, DescargarPGMFDto obj){

        try {

            createDescripcionSubTitulo(document, "Ma = Especies encontradas en el inventario de la masa aprovechable: Dap de 10 cm a 20 cm.");

            List<CensoForestalEntity> listaResult = censoForestalListarRepository.ListarCensoForestalInv(obj.getIdPlanManejo(),"PGMF",null,null,10,20);
            List<CensoForestalDetalleEntity> lista = new ArrayList<>();
            if (listaResult!=null && !listaResult.isEmpty()) {

                lista = listaResult.get(0).getListCensoForestalDetalle();
            }
            PdfPTable table = new PdfPTable(4);
            float[] medidaCeldas = {1.20f, 1.20f, 1.20f, 1.20f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Nombre Común", 1, table);
            setearBodyStatic("Nombre Científico", 1, table);
            setearBodyStatic("Familia", 1, table);
            setearBodyStatic("GC(opcional)", 1, table);

            if (lista!=null && !lista.isEmpty()) {
                for (CensoForestalDetalleEntity e : lista) {
                    setearBodyData(e.getNombreComun() == null ? "" : e.getNombreComun(), 1, table);
                    setearBodyData(e.getNombreCientifico()== null ? "" : e.getNombreCientifico(), 1, table);
                    setearBodyData(e.getFamilia() == null ? "" : e.getFamilia(), 1, table);
                    setearBodyData(e.getNombreComercial() == null ? "" : e.getNombreComercial(), 1, table);
                }
            }


            document.add(table);
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);




            createDescripcionSubTitulo(document, "Ma = Especies encontradas en el inventario de la masa aprovechable: Dap a partir de 20 cm.");

            listaResult = censoForestalListarRepository.ListarCensoForestalInv(obj.getIdPlanManejo(),"PGMF",null,null,20,null);
            lista = new ArrayList<>();
            if (listaResult!=null && !listaResult.isEmpty()) {

                lista = listaResult.get(0).getListCensoForestalDetalle();
            }
            table = new PdfPTable(4);
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Nombre Común", 1, table);
            setearBodyStatic("Nombre Científico", 1, table);
            setearBodyStatic("Familia", 1, table);
            setearBodyStatic("GC(opcional)", 1, table);

            if (lista!=null && !lista.isEmpty()) {
                for (CensoForestalDetalleEntity e : lista) {
                    setearBodyData(e.getNombreComun() == null ? "" : e.getNombreComun(), 1, table);
                    setearBodyData(e.getNombreCientifico()== null ? "" : e.getNombreCientifico(), 1, table);
                    setearBodyData(e.getFamilia() == null ? "" : e.getFamilia(), 1, table);
                    setearBodyData(e.getNombreComercial() == null ? "" : e.getNombreComercial(), 1, table);
                }
            }

            document.add(table);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - anexosEspeciesInv"+e.getMessage());
            log.error(e.getMessage());
            e.printStackTrace();
        }


    }

    private InputStream analisisImpactoAmbientalTab14_1(DescargarPGMFDto obj, String idTipoDocumento) throws Exception {
        InputStream inputStream = null;
        Image imagen= null;
        PlanManejoArchivoEntity archivoAdjunto = new PlanManejoArchivoEntity();
        ArchivoEntity fileArchivoAdjunto = new ArchivoEntity();
        try {
            PlanManejoArchivoEntity e = new PlanManejoArchivoEntity();
            e.setIdPlanManejo(obj.getIdPlanManejo());
            e.setSubCodigoProceso("PGMFCFFMANEXO1");
            ResultClassEntity result = this.planManejoRepository.ListarPorFiltroPlanManejoArchivo(e);

            List<PlanManejoArchivoEntity> items = new ArrayList<>();

            if(result!=null && result.getSuccess() && result.getData()!=null){
                items = (List<PlanManejoArchivoEntity>) result.getData();

                for (PlanManejoArchivoEntity element : items) {
                    ResultClassEntity<ArchivoEntity> file = archivoRepository.obtenerArchivo(element.getIdArchivo());
                    if (file!=null && file.getSuccess() && file.getData()!=null && file.getData().getFile()!=null) {
                        if (element.getIdTipoDocumento().equals(idTipoDocumento)) {
                            fileArchivoAdjunto = file.getData();
                            archivoAdjunto = element;
                            if(!archivoAdjunto.getExtension().equals(".pdf")){
                                imagen = Image.getInstance(file.getData().getFile());
                                imagen.scaleAbsolute(350f, 350f);
                                imagen.setAlignment(Image.MIDDLE);
                            }
                        }
                    }
                }
            }
            if (archivoAdjunto!=null) {
                if (archivoAdjunto.getNombre()!=null &&
                        archivoAdjunto.getExtension().equals(".pdf")) {
                    inputStream = new ByteArrayInputStream(fileArchivoAdjunto.getFile());
                }else{
                    Document documentSec14 = new Document(PageSize.A4,40,40,40,40);
                    documentSec14.setMargins(60, 60, 70, 60);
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
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - analisisImpactoAmbientalTab14_1"+e.getMessage());
            e.printStackTrace();
        }

        return inputStream;

    }
    public PdfPTable informacionGeneral(PdfWriter writer, DescargarPGMFDto obj, String token) {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(4);

        try {


            InformacionGeneralDto info = new InformacionGeneralDto();
            List<InformacionGeneralDto> listInfo = new ArrayList<>();

            //TituloHabilitantePersona personaTitular = new TituloHabilitantePersona();
            //TituloHabilitantePersona personaRepLegal = new TituloHabilitantePersona();
            //List<TituloHabilitantePersona> listPersona = new ArrayList<>();

            InformacionGeneralDtoInput o = new InformacionGeneralDtoInput();
            o.setIdPlanManejo(obj.getIdPlanManejo());
            ResultClassEntity result = new ResultClassEntity<>();

            try {
                result = infoGeneralRepo.listarInformacionGeneral(o);

                if (result != null && result.getSuccess() && result.getData() != null) {
                    listInfo = (List<InformacionGeneralDto>)result.getData();
                    if(listInfo!=null && !listInfo.isEmpty()){
                        info = listInfo.get(0);
                        //Para guardar la nueva fecha de presentación.
                        info.setFechaPresentacion(new java.sql.Timestamp((new Timestamp(System.currentTimeMillis())).getTime()));
                        var result2 = infoGeneralRepo.guardar(info);
                    }
                }
            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - informacionGeneral - listarInformacionGeneral "+e.getMessage());
            }

            InformacionGeneralDto data = new InformacionGeneralDto();
            // ----------------//

            float[] medidaCeldas = { 0.80f, 1.20f, 0.80f, 1.20f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            //System.out.println("informacionGeneral 7");
            setearSubTitle("Del Contrato", 4, table); // ------------------------
            setearBodyStatic("Nombre del Titular:", 2, table);
            setearBodyData(info.getTipoDocTitular() == null ? "" :
                    info.getTipoDocTitular().equals("TDOCDNI") ? info.getTipoDocTitular()+" " + info.getApellidoPaternoTitular()+" "+info.getApellidoMaternoTitular() :
                            info.getNombreTitular() , 2, table);
            setearBodyStatic("Nombre del Representante Legal:", 2, table);
            setearBodyData(info.getTipoDocTitular()!=null && info.getTipoDocTitular().equals("TDOCRUC") ?
                    info.getNombreRepresentante() + " "+info.getApellidoPaternoRepresentante()+" "+info.getApellidoMaternoRepresentante()
                    : "", 2, table);
            setearBodyStatic("Número DNI:", 1, table);
            //System.out.println("informacionGeneral 8");
            setearBodyData(info.getTipoDocTitular().equals("TDOCDNI") ? info.getDocRepresentante() : info.getDocRepresentante()!=null ? info.getDocRepresentante() :  "", 1, table);
            setearBodyStatic("RUC:", 1, table);
            setearBodyData(info.getTipoDocTitular().equals("TDOCRUC") ? info.getDocumentoTitular() : "", 1, table);
            setearBodyStatic("Domicilio legal/Distrito:", 2, table);
            setearBodyData(info.getDomicilioLegal() == null ? "" : info.getDomicilioLegal() + " - " +info.getDistritoTitular(), 2, table);
            setearBodyStatic("N° de contrato de la concesión:", 2, table);
            setearBodyData(info.getTituloHabilitante() == null ? "" : info.getTituloHabilitante() , 2, table);
            setearBodyStatic("Departamento:", 1, table);
            setearBodyData(info.getDepartamentoTitular()== null ? "" : info.getDepartamentoTitular(), 1,table);
            setearBodyStatic("Provincia:", 1, table);
            setearBodyData(info.getProvinciaTitular() == null ? "" : info.getProvinciaTitular(), 1, table);
            setearSubTitle("Del Plan General del Manejo Forestal", 4, table); // ------------------------
            setearBodyStatic("Fecha de presentación del PGMF", 2, table);
            setearBodyData(info.getFechaPresentacion() == null ? ""
                    : FechaUtil.obtenerFechaString(new Date(), "dd/MM/yyyy"), 2, table);
            setearRowsColspanStatic("Duración del PGMF (años):", 2, 1, table);
            setearRowsColspanData(info.getDuracion() == null ? "" : info.getDuracion().toString(), 2, 1, table);
            setearBodyStatic("Fecha de inicio:", 1, table);
            System.out.println("informacionGeneral 9");
            setearBodyData(
                    info.getFechaInicio() == null ? "" : FechaUtil.obtenerFechaString(info.getFechaInicio(), "dd/MM/yyyy"),
                    1, table);
            setearBodyStatic("Fecha de finalización:", 1, table);
            setearBodyData(info.getFechaFin() == null ? "" : FechaUtil.obtenerFechaString(info.getFechaFin(), "dd/MM/yyyy"),
                    1, table);
            setearRowsColspanStatic("Área total de la concesión (ha):", 2, 1, table);
            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(info.getAreaTotal()), 2, 1,
                    table);
            setearBodyStatic("Área de bosque de producción forestal (ha):", 1, table);
            setearBodyData(convertBigDecimalToFourDecimalsSm(info.getAreaBosqueProduccion()),
                    1, table);
            setearBodyStatic("Área de protección (ha):", 1, table);
            setearBodyData(convertBigDecimalToFourDecimalsSm(info.getAreaProteccion()), 1, table);
            setearBodyStatic("N° Bloques Quinquenales (de ser el caso):", 2, table);
            setearBodyData(info.getBloquesQuinquenales(), 2,
                    table);
            setearBodyStatic("Potencial maderable (m3 totales):", 2, table);
            setearBodyData(convertBigDecimalToThreeDecimalsSm(info.getPotencialMaderable()), 2, table);
            setearBodyStatic("Volumen de corta anual permisible (m3)", 2, table);
            setearBodyData(convertBigDecimalToThreeDecimalsSm(info.getVolumenAnual()),
                    2, table);
            System.out.println("informacionGeneral 10");
            setearSubTitle("Del Regente Forestal del PGMF", 4, table); // ------------------------
            setearBodyStatic("Nombre del Regente Forestal del PGMF:", 2, table);
            setearBodyData(info.getNombreRegenteForestal(), 2, table);
            setearBodyStatic("Domicilio legal:", 2, table);
            System.out.println("informacionGeneral 11");
            setearBodyData(info.getDomicilioLegalRegente() == null ? "" : info.getDomicilioLegalRegente(), 2, table);
            setearBodyStatic("Contrato suscrito con el titular del título habilitante:", 2, table);
            setearBodyData(info.getContratoSuscritoTitularTituloHabilitante() == null ? ""
                    : info.getContratoSuscritoTitularTituloHabilitante(), 2, table);
            setearBodyStatic("Certificado de habilitación profesional del Regente Forestal:", 2, table);
            setearBodyData(info.getCertificadoHabilitacionRegente() == null ? ""
                    : info.getCertificadoHabilitacionRegente(), 2, table);
            System.out.println("informacionGeneral 12");
            setearBodyStatic("N° inscripción en el registro de regentes que conduce el SERFOR:", 2, table);
            setearBodyData(info.getNumeroInscripcionRegistroRegente(), 2,table);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - informacionGeneral"+e.getMessage());
            e.printStackTrace();
        }


        return table;
    }

    public PdfPTable objetivoGeneral(PdfWriter writer, DescargarPGMFDto obj) throws Exception {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(1);
        try {
            ObjetivoManejoEntity ome = new ObjetivoManejoEntity();
            ome.setPlanManejo(new PlanManejoEntity());
            ome.getPlanManejo().setIdPlanManejo(obj.getIdPlanManejo());
            ResultClassEntity resObjManejo = objetivoManejoRepository.obtenerObjetivoManejo(ome);

            ObjetivoManejoEntity dataObjetivo = new ObjetivoManejoEntity();

            if (resObjManejo != null && resObjManejo.getSuccess()) {
                dataObjetivo = (ObjetivoManejoEntity) objetivoManejoRepository.obtenerObjetivoManejo(ome).getData();
            }

            // ----------------//

            table.setWidthPercentage(95);

            setearBodyData(dataObjetivo.getGeneral() == null ? "" : dataObjetivo.getGeneral(), 1, table);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - objetivoGeneral "+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

    public PdfPTable objetivoEspecifico(PdfWriter writer, DescargarPGMFDto obj) throws Exception {
        // ------DATA-------//
        PdfPTable table = new PdfPTable(2);
        try {

            List<ObjetivoDto> lista = new ArrayList<>();

            ResultEntity<ObjetivoDto> result = objetivoManejoRepository.listarObjetivos("PGMF", obj.getIdPlanManejo());
            if (result != null && result.getIsSuccess()) {
                lista = (List<ObjetivoDto>) result.getData();

            }

            float[] medidaCeldas = { 0.10f,1.90f  };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            char c='A';
            for (ObjetivoDto item : lista) {

                setearBodyData( String.valueOf(c).toLowerCase()+".", 1, table);
                setearBodyData(item.getDescripcionDetalle()==null ? "" : item.getDescripcionDetalle() , 1, table);
                c++;
            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - objetivoEspecifico"+e.getMessage());
            e.printStackTrace();
        }


        return table;
    }


    public PdfPTable ubicacionPolitica(PdfWriter writer, DescargarPGMFDto obj, String token) throws Exception {
        PdfPTable table = new PdfPTable(4);
        try {
            CuencaDto dto = new CuencaDto();
            log.info("ArchivoPGMFServiceImpl - ubicacionPolitica - inicio");
            try {
                dto = coreCentralFeignPideApi.listarComboCuenca(token);
            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - ubicacionPolitica - listarComboCuenca"+e.getMessage());
            }
            log.info("ArchivoPGMFServiceImpl - ubicacionPolitica - fin");

            float[] medidaCeldas = { 0.80f, 0.80f, 0.80f, 0.80f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);
            table.setHeaderRows(1);
            setearBodyStatic("Departamento", 1, table);
            setearBodyStatic("Provincia", 1, table);
            setearBodyStatic("Distrito", 1, table);
            setearBodyStatic("Cuenca/Sub cuenca", 1, table);

            InformacionBasicaEntity ibe = new InformacionBasicaEntity();
            ibe.setIdPlanManejo(obj.getIdPlanManejo());
            ibe.setCodInfBasica("PGMF");
            ibe.setCodSubInfBasica("PGMFIBAM");

            List<InformacionBasicaUbigeoEntity> listaUbicacion = informacionBasicaUbigeoRepository
                    .ListarInformacionBasicaDistrito(ibe);

            if (listaUbicacion != null && !listaUbicacion.isEmpty()) {

                for (InformacionBasicaUbigeoEntity element : listaUbicacion) {
                    setearBodyData(element.getNombreDepartamento() == null ? "" : element.getNombreDepartamento(), 1,
                            table);
                    setearBodyData(element.getNombreProvincia() == null ? "" : element.getNombreProvincia(), 1, table);
                    setearBodyData(element.getNombreDistrito() == null ? "" : element.getNombreDistrito(), 1, table);
                    setearBodyData(element.getCuenca(), 1, table);
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - ubicacionpolitica "+e.getMessage());
            e.printStackTrace();
        }
        return table;
    }

    public PdfPTable coordenadasUTM(PdfWriter writer, DescargarPGMFDto obj) throws Exception {
        PdfPTable table = new PdfPTable(4);
        try {

            float[] medidaCeldas = { 0.50f, 0.50f, 0.50f, 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);
            table.setHeaderRows(1);
            setearBodyStatic("Punto", 1, table);
            setearBodyStatic("Este  (E)", 1, table);
            setearBodyStatic("Norte  (N)", 1, table);
            setearBodyStatic("Referencia", 1, table);

            ResultClassEntity result = tituloHabilitanteService.encontrarVerticesPorPlanManejo(obj.getIdPlanManejo(), "TPVERUMF");
            List<VerticeResponse> dtos = new ArrayList<>();

            if (result!=null && result.getSuccess()) {

                dtos = (List<VerticeResponse>) result.getData();
            }

            if(dtos != null && !dtos.isEmpty()){
                int i = 1;
                for (VerticeResponse e : dtos) {

                    for (Object x : e.getVertices()) {

                        LinkedHashMap object = (LinkedHashMap) x;
                        String este ="";
                        String norte="";

                        LinkedHashMap geometry = new LinkedHashMap<>();
                        geometry = (LinkedHashMap) object.get("geometry");

                        LinkedHashMap properties = new LinkedHashMap<>();
                        properties = (LinkedHashMap) object.get("properties");

                        List<Object> listaCoordinates = new ArrayList<>();

                        listaCoordinates = (List<Object>) geometry.get("coordinates");

                        String observaciones = properties.get("referencia")!=null ? properties.get("referencia").toString():"";


                        if (listaCoordinates!=null && listaCoordinates.size()>0) {
                            Double d = convertirObjectToDouble(listaCoordinates.get(0));
                            este = convertDoubleToFourDecimalsSm(d);
                        }
                        if (listaCoordinates!=null && listaCoordinates.size()>1) {
                            Double d = convertirObjectToDouble(listaCoordinates.get(1));
                            norte = convertDoubleToFourDecimalsSm(d);
                        }

                        setearBodyData(i+"", 1, table);
                        setearBodyData(este, 1, table);
                        setearBodyData(norte, 1, table);
                        setearBodyData(observaciones, 1, table);


                        i++;
                    }

                }
            }


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - coordenadasUTM"+e.getMessage());
            e.printStackTrace();
        }
        return table;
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

    public void accesibilidad(Document document, DescargarPGMFDto obj) throws Exception {

        try {

            ParametroDto parametroDto = new ParametroDto();
            parametroDto.setPrefijo("TSTM");
            List<ParametroEntity> lista = genericoRepository.listarParametroPorPrefijo(parametroDto);


            Paragraph preface = new Paragraph();

            createSubSubTitulo(document, "3.2.1", "Rutas o vías de acceso terrestre o fluvial a la concesión (Incluir en el mapa 1 y adjuntar el track en formato digital)");

            List<InfBasicaAereaDetalleDto> listaAccesibilidad = informacionBasicaRepository.listarInfoBasicaDetallePGMF(0, obj.getIdPlanManejo(), "PGMFCFFMIBUMFACRVATF");
            List<InfBasicaAereaDetalleDto> lstCaminoSTFT = informacionBasicaRepository.listarInfBasicaAerea("PGMF", obj.getIdPlanManejo(), "PGMFCFFMIBUMFACNCSTF");

            PdfPTable tableRutaAcceso = new PdfPTable(8);
            float[] medidaCeldasRutaAcceso = { 1.40f, 0.50f, 0.50f, 0.50f, 0.50f, 0.50f, 0.50f, 0.80f };
            try {
                tableRutaAcceso.setWidths(medidaCeldasRutaAcceso);
            } catch (DocumentException e) {
            }
            tableRutaAcceso.setWidthPercentage(95);

            setearRowsColspanStatic("Punto de referencia (carretera, río o quebrada, etc)\n" + "ó tramos", 2, 1,
                    tableRutaAcceso);
            setearRowsColspanStatic("Punto de inicio", 1, 2, tableRutaAcceso);
            setearRowsColspanStatic("Punto de llegada", 1, 2, tableRutaAcceso);
            setearRowsColspanStatic("Distancia\n(km)", 2, 1, tableRutaAcceso);
            setearRowsColspanStatic("Tiempo\n(horas)", 2, 1, tableRutaAcceso);
            setearRowsColspanStatic("Medio de transporte ", 2, 1, tableRutaAcceso);
            setearBodyStatic("Este", 1, tableRutaAcceso);
            setearBodyStatic("Norte", 1, tableRutaAcceso);
            setearBodyStatic("Este", 1, tableRutaAcceso);
            setearBodyStatic("Norte", 1, tableRutaAcceso);


            if (listaAccesibilidad != null && !listaAccesibilidad.isEmpty()) {

                for (InfBasicaAereaDetalleDto element : listaAccesibilidad) {
                    setearBodyData(element.getReferencia() == null ? "" : element.getReferencia(), 1, tableRutaAcceso);
                    setearBodyData(element.getCoordenadaEste() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaEste()), 1,
                            tableRutaAcceso);
                    setearBodyData(element.getCoordenadaNorte() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaNorte()), 1,
                            tableRutaAcceso);
                    setearBodyData(element.getCoordenadaEsteFin() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaEsteFin()),
                            1, tableRutaAcceso);
                    setearBodyData(
                            element.getCoordenadaNorteFin() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaNorteFin()), 1,
                            tableRutaAcceso);
                    setearBodyData(element.getDistanciaKm() == null ? "" : convertBigDecimalNoDecimals(element.getDistanciaKm()), 1,
                            tableRutaAcceso);
                    setearBodyData(element.getTiempo() == null ? "" : element.getTiempo(), 1, tableRutaAcceso);
                    setearBodyData(buscarCodigoParametro(lista, element.getIdMedioTransporte()+""), 1,
                            tableRutaAcceso);
                }
            }
            document.add(tableRutaAcceso);

            preface = new Paragraph();
            createSubSubTitulo(document, "3.2.2", "Necesidades de caminos para conectarse con los sistemas de transporte fluviales o terrestre");


            PdfPTable tableCaminoSTFT = new PdfPTable(1);
            float[] medidaCeldas = { 1.40f };
            try {
                tableCaminoSTFT.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            tableCaminoSTFT.setWidthPercentage(95);

            if (lstCaminoSTFT != null && !lstCaminoSTFT.isEmpty()) {

                for (InfBasicaAereaDetalleDto element : lstCaminoSTFT) {
                    if (element.getDescripcion() != null) {
                        setearBodyData(element.getDescripcion() == null ? "" : element.getDescripcion(), 1, tableCaminoSTFT);
                    }

                }
            }

            document.add(tableCaminoSTFT);



            ampliarAnexo4SinRpta(document, obj,  "PGMFCFFMIBUMFACNCSTF");
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - accesibilidad"+e.getMessage());
            e.printStackTrace();
        }


    }

    public void aspectosFisicos(Document document, DescargarPGMFDto obj) throws Exception {
        try {

            createSubSubTitulo(document, "3.3.1", "Ríos (principales y secundarias) Quebradas, lagunas (cochas) en el área. (Incluir en el mapa 1 del Anexo 1)");
            Paragraph preface = new Paragraph();


            List<InfBasicaAereaDetalleDto> lstAspectosFisicosTab = new ArrayList<>();
            List<InfBasicaAereaDetalleDto> lstAspectosFisicosTab1 = new ArrayList<>();
            List<InfBasicaAereaDetalleDto> lstAspectosFisicosTab2 = new ArrayList<>();
            List<InfBasicaAereaDetalleDto> lstAspectosFisicosTab3 = new ArrayList<>();
            List<InfBasicaAereaDetalleDto> lstAspectosFisicosTab4 = new ArrayList<>();

            lstAspectosFisicosTab = informacionBasicaRepository.listarInfBasicaAerea("PGMF",
                    obj.getIdPlanManejo(), "PGMFCFFMIBUMFAFHFRQL");

            lstAspectosFisicosTab2 = informacionBasicaRepository.listarInfBasicaAerea("PGMF",
                    obj.getIdPlanManejo(), "PGMFCFFMIBUMFAFHFUFA");

            lstAspectosFisicosTab3 = informacionBasicaRepository.listarInfBasicaAerea("PGMF",
                    obj.getIdPlanManejo(), "PGMFCFFMIBUMFAFHFLCB");

            lstAspectosFisicosTab4 = informacionBasicaRepository.listarInfBasicaAerea("PGMF",
                    obj.getIdPlanManejo(), "PGMFCFFMIBUMFAFHFISC");

            if (lstAspectosFisicosTab != null && !lstAspectosFisicosTab.isEmpty()) {
                lstAspectosFisicosTab1 = lstAspectosFisicosTab.stream()
                        .filter(c -> c.getCodSubInfBasicaDet()!=null && c.getCodSubInfBasicaDet().equals("PGMFCFFMIBUMFAFHFRQL"))
                        .collect(Collectors.toList());
            }

            if (lstAspectosFisicosTab3 != null && !lstAspectosFisicosTab3.isEmpty()) {
                lstAspectosFisicosTab3 = lstAspectosFisicosTab3.stream()
                        .filter(c -> c.getCodSubInfBasicaDet()!=null && c.getCodSubInfBasicaDet().equals("PGMFCFFMIBUMFAFHFLCB"))
                        .collect(Collectors.toList());
            }

            if (lstAspectosFisicosTab4 != null && !lstAspectosFisicosTab4.isEmpty()) {
                lstAspectosFisicosTab4 = lstAspectosFisicosTab4.stream()
                        .filter(c -> c.getCodSubInfBasicaDet()!=null && c.getCodSubInfBasicaDet().equals("PGMFCFFMIBUMFAFHFISC"))
                        .collect(Collectors.toList());
            }

            PdfPTable tableMorfologica = new PdfPTable(3);
            float[] medidaCeldasMorfologica = { 1.20f, 1.20f, 1.20f };
            try {
                tableMorfologica.setWidths(medidaCeldasMorfologica);
            } catch (DocumentException e) {
            }
            tableMorfologica.setWidthPercentage(95);

            setearBodyStatic("Ríos", 1, tableMorfologica);
            setearBodyStatic("Quebradas", 1, tableMorfologica);
            setearBodyStatic("Lagunas (cochas)", 1, tableMorfologica);

            if (lstAspectosFisicosTab1 != null && !lstAspectosFisicosTab1.isEmpty()) {

                for (InfBasicaAereaDetalleDto element : lstAspectosFisicosTab1) {
                    setearBodyData(element.getNombreRio() == null ? "" : element.getNombreRio(), 1, tableMorfologica);
                    setearBodyData(element.getNombreQuebrada() == null ? "" : element.getNombreQuebrada().toString(), 1,
                            tableMorfologica);
                    setearBodyData(element.getNombreLaguna() == null ? "" : element.getNombreLaguna().toString(), 1,
                            tableMorfologica);
                }
            }
            document.add(tableMorfologica);


            createSubSubTitulo(document, "3.3.2", "Principales unidades fisiográficas en el área (Incluir en el Mapa 1  del Anexo 1): Se debe de utilizar la “Guía de Inventario de la Flora y Vegetación (RM N° 097-2015-MINAM)");
            preface = new Paragraph();


            PdfPTable tableUnidadFisiografica = unidadesFisiograficas(lstAspectosFisicosTab2);
            document.add(tableUnidadFisiografica);

            createSubSubTitulo(document, "3.3.3", "Principales limitaciones por condiciones biofísicas del área");

            PdfPTable tableLimitacion = new PdfPTable(1);
            float[] medidaCeldasLimitacion = { 1.40f };
            try {
                tableLimitacion.setWidths(medidaCeldasLimitacion);
            } catch (DocumentException e) {
            }
            tableLimitacion.setWidthPercentage(95);

            if (lstAspectosFisicosTab3 != null && !lstAspectosFisicosTab3.isEmpty()) {

                for (InfBasicaAereaDetalleDto element : lstAspectosFisicosTab3) {
                    setearBodyData(element.getDescripcion() == null ? "" : element.getDescripcion(), 1, tableLimitacion);
                }
            }
            document.add(tableLimitacion);

            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMIBUMFAFHFLCB");

            createSubSubTitulo(document, "3.3.4", "Información de tipos de suelo del área de la concesión");

            PdfPTable tableTipoSuelo = new PdfPTable(1);
            float[] medidaCeldasTipoSuelo = { 1.40f };
            try {
                tableTipoSuelo.setWidths(medidaCeldasTipoSuelo);
            } catch (DocumentException e) {
            }
            tableTipoSuelo.setWidthPercentage(95);

            if (lstAspectosFisicosTab4 != null && !lstAspectosFisicosTab4.isEmpty()) {

                for (InfBasicaAereaDetalleDto element : lstAspectosFisicosTab4) {
                    setearBodyData(element.getDescripcion() == null ? "" : element.getDescripcion(), 1, tableTipoSuelo);
                }
            }
            document.add(tableTipoSuelo);

            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMIBUMFAFHFISC");

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - aspectosFisicos"+e.getMessage());
            e.printStackTrace();
        }


    }

    public PdfPTable unidadesFisiograficas(List<InfBasicaAereaDetalleDto> lista) throws Exception {
        PdfPTable table = new PdfPTable(3);
        try {


            lista = lista.stream()
                    .filter(c -> c.getCodInfBasicaDet()!=null && c.getCodInfBasicaDet().equals("PGMFCFFMIBUMFAFHFUFA"))
                    .collect(Collectors.toList());

            float[] medidaCeldas = { 1.40f, 0.50f, 0.50f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Unidades fisiográficas", 1, table);
            setearBodyStatic("Área (ha)", 1, table);
            setearBodyStatic("%", 1, table);


            BigDecimal sumaArea = BigDecimal.ZERO;
            BigDecimal sumaPorc = BigDecimal.ZERO;
            if (lista != null && !lista.isEmpty()) {
                BigDecimal areaTotal = calcularAreaTotalUnidadFisiografica(lista);
                for (InfBasicaAereaDetalleDto element : lista) {

                    BigDecimal porc = calcularAreaUnidadFisiografica(areaTotal, element.getAreaHa());
                    sumaPorc= sumaPorc.add(porc);
                    sumaArea = sumaArea.add(element.getAreaHa() == null ? BigDecimal.ZERO : element.getAreaHa());
                    setearBodyData(element.getUnidadFisiografica() == null ? "" : element.getUnidadFisiografica(), 1, table);
                    setearBodyData(convertBigDecimalToFourDecimalsSm(element.getAreaHa()), 1, table);
                    setearBodyData(convertBigDecimalToTwoDecimals(porc), 1, table);
                }
            }

            sumaPorc = sumaPorc.compareTo(new BigDecimal("100"))>0  ?  new BigDecimal("100") : sumaPorc;
            setearBodyData("Total UMF", 1, table);
            setearBodyData(convertBigDecimalToFourDecimalsSm(sumaArea), 1, table);
            setearBodyData(convertBigDecimalToTwoDecimals(sumaPorc), 1, table);


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - unidadesFisiograficas"+e.getMessage());
        }


        return table;
    }

    public void aspectosBiologicos(Document document, DescargarPGMFDto obj) throws Exception {
        // ----DATA---

        try {
            InfBasicaAereaDetalleDto param = new InfBasicaAereaDetalleDto();
            param.setCodInfBasica("PGMF");
            param.setIdPlanManejo(obj.getIdPlanManejo());
            param.setCodInfBasicaDet("PGMFCFFMIBUMFABIOFS");
            param.setPageNum(1);
            param.setPageSize(10);
            // ("PGMF",obj.getIdPlanManejo(),"PGMFCFFMIBUMFABIOFS",1,10);
            ResultClassEntity result = informacionBasicaRepository.listarPorFiltrosInfBasicaAerea(param);
            List<InfBasicaAereaDetalleDto> listFauna = (List<InfBasicaAereaDetalleDto>) result.getData();


            if (listFauna!=null && !listFauna.isEmpty()) {
                listFauna = listFauna.stream()
                        .filter(c -> c.getIdFauna()!=null && c.getIdFauna()>0)
                        .collect(Collectors.toList());
            }

            // ---TABLA---
            PdfPTable table = new PdfPTable(3);
            float[] medidaCeldas = { 1.35f, 1.15f, 1.50f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Nombre común", 1, table);
            setearBodyStatic("Nombre científico", 1, table);
            setearBodyStatic("Familia", 1, table);

            for (InfBasicaAereaDetalleDto e : listFauna) {
                setearBodyData(e.getNombreComun() == null ? "" : e.getNombreComun(), 1, table);
                setearBodyData(e.getNombreCientifico() == null ? "" : e.getNombreCientifico(), 1, table);
                setearBodyData(e.getFamilia() == null ? "" : e.getFamilia(), 1, table);
            }

            document.add(table);

            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMIBUMFABIOFS");
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - aspectosBiologicos"+e.getMessage());
            e.printStackTrace();
        }
    }


    public void aspectosSocioeconomicos(Document document, DescargarPGMFDto obj) throws Exception {

        try {
            Paragraph preface = new Paragraph();
            preface.add(new Paragraph("     3.5.1.  Caracterización de la Población", subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface);

            List<InfBasicaAereaDetalleDto> lstCaractPoblacion = new ArrayList<>();
            List<InfBasicaAereaDetalleDto> lstInfraServicio = new ArrayList<>();

            List<InfBasicaAereaDetalleDto> lstAspectoSocioEconomico = informacionBasicaRepository
                    .listarInfBasicaAerea("PGMF", obj.getIdPlanManejo(), "PGMFIBAMAS");

            if (lstAspectoSocioEconomico != null && !lstAspectoSocioEconomico.isEmpty()) {

                lstCaractPoblacion = lstAspectoSocioEconomico.stream()
                        .filter(c -> c.getCodSubInfBasicaDet()!=null && c.getCodSubInfBasicaDet().equals("TAB_1"))
                        .collect(Collectors.toList());

                lstInfraServicio = lstAspectoSocioEconomico.stream()
                        .filter(c -> c.getCodSubInfBasicaDet()!=null && c.getCodSubInfBasicaDet().equals("TAB_2"))
                        .collect(Collectors.toList());
            }

            PdfPTable tableCaractPoblacion = new PdfPTable(8);
            float[] medidaCeldasCaractPoblacion = { 1.20f, 1.35f, 1.00f, 0.60f, 0.70f, 0.50f, 0.50f, 1.35f };
            try {
                tableCaractPoblacion.setWidths(medidaCeldasCaractPoblacion);
            } catch (DocumentException e) {
            }
            tableCaractPoblacion.setWidthPercentage(95);

            setearRowsColspanStatic("Población aledaña o al interior de la concesión", 2, 1, tableCaractPoblacion);
            setearRowsColspanStatic("Nombre", 2, 1, tableCaractPoblacion);
            setearRowsColspanStatic("Ubicacion", 1, 3, tableCaractPoblacion);
            setearRowsColspanStatic("Área (ha)", 2, 1, tableCaractPoblacion);
            setearRowsColspanStatic("Nº de Familias", 2, 1, tableCaractPoblacion);
            setearRowsColspanStatic("Descripción de actividades que realizan", 2, 1, tableCaractPoblacion);

            setearRowsColspanStatic("Descripción", 1,  1, tableCaractPoblacion);
            setearRowsColspanStatic("Este", 1, 1, tableCaractPoblacion);
            setearRowsColspanStatic("Norte", 1, 1, tableCaractPoblacion);



            if (lstCaractPoblacion != null && !lstCaractPoblacion.isEmpty()) {
                String actividadRealizar = "";
                for (InfBasicaAereaDetalleDto element : lstCaractPoblacion) {
                    actividadRealizar = "";
                    setearBodyData(element.getDescripcion() == null ? "" : element.getDescripcion(), 1,
                            tableCaractPoblacion);
                    setearBodyData(element.getNombre() == null ? "" : element.getNombre(), 1, tableCaractPoblacion);
                    setearBodyData(element.getObservaciones()== null ? "" : element.getObservaciones(), 1, tableCaractPoblacion);
                    setearBodyData(element.getCoordenadaEste() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaEste()), 1,
                            tableCaractPoblacion);
                    setearBodyData(element.getCoordenadaNorte() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaNorte()), 1,
                            tableCaractPoblacion);
                    setearBodyData(element.getAreaHa() == null ? "" : convertBigDecimalToFourDecimals(element.getAreaHa()), 1,
                            tableCaractPoblacion);
                    setearBodyData(element.getNumeroFamilia() == null ? "" : element.getNumeroFamilia().toString(), 1,
                            tableCaractPoblacion);
                    actividadRealizar = "Subsistencia ";
                    if (element.getSubsistencia() != null && element.getSubsistencia())
                        actividadRealizar += "(X)";
                    else
                        actividadRealizar += "( )";
                    actividadRealizar += "\nPerennes ";
                    if (element.getPerenne() != null && element.getPerenne())
                        actividadRealizar += "(X)";
                    else
                        actividadRealizar += "( )";
                    actividadRealizar += "\nGanadería ";
                    if (element.getGanaderia() != null && element.getGanaderia())
                        actividadRealizar += "(X)";
                    else
                        actividadRealizar += "( )";
                    actividadRealizar += "\nCaza ";
                    if (element.getCaza() != null && element.getCaza())
                        actividadRealizar += "(X)";
                    else
                        actividadRealizar += "( )";
                    actividadRealizar += "\nPesca ";
                    if (element.getPesca() != null && element.getPesca())
                        actividadRealizar += "(X)";
                    else
                        actividadRealizar += "( )";
                    actividadRealizar += "\nMadera ";
                    if (element.getMadera() != null && element.getMadera())
                        actividadRealizar += "(X)";
                    else
                        actividadRealizar += "( )";
                    actividadRealizar += "\nOtros productos ";
                    if (element.getOtroProducto() != null && element.getOtroProducto())
                        actividadRealizar += "(X) : \n" + element.getJustificacion();
                    else
                        actividadRealizar += "( )";

                    setearBodyData(actividadRealizar, 1, tableCaractPoblacion);
                }
            }
            document.add(tableCaractPoblacion);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("     3.5.2.  Infraestructura de servicios (en la concesión o su entorno)",
                    subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface);

            PdfPTable tableInfraServicio = new PdfPTable(5);
            float[] medidaCeldasInfraServicion = { 1.20f, 1.40f, 0.60f, 0.60f, 1.20f };
            try {
                tableInfraServicio.setWidths(medidaCeldasInfraServicion);
            } catch (DocumentException e) {
            }
            tableInfraServicio.setWidthPercentage(95);

            setearRowsColspanStatic("Infraestructura", 2, 1, tableInfraServicio);
            setearRowsColspanStatic("Nombre", 2, 1, tableInfraServicio);
            setearRowsColspanStatic("Ubicación", 1, 2, tableInfraServicio);
            setearRowsColspanStatic("Acceso", 2, 1, tableInfraServicio);

            //setearRowsColspanStatic("Descripción", 1, 1, tableInfraServicio);
            setearRowsColspanStatic("Este", 1, 1, tableInfraServicio);
            setearRowsColspanStatic("Norte", 1, 1, tableInfraServicio);


            if (lstInfraServicio != null && !lstInfraServicio.isEmpty()) {
                for (InfBasicaAereaDetalleDto element : lstInfraServicio) {
                    setearBodyData(element.getDescripcion() == null ? "" : element.getDescripcion(), 1, tableInfraServicio);
                    setearBodyData(element.getNombre() == null ? "" : element.getNombre(), 1, tableInfraServicio);
                    //setearBodyData(element.getObservaciones() == null ? "" : element.getObservaciones(), 1, tableInfraServicio);
                    setearBodyData(element.getCoordenadaEste() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaEste()), 1,
                            tableInfraServicio);
                    setearBodyData(element.getCoordenadaNorte() == null ? "" : convertBigDecimalNoDecimals(element.getCoordenadaNorte()), 1,
                            tableInfraServicio);
                    setearBodyData(element.getAcceso() == null ? "" : element.getAcceso(), 1, tableInfraServicio);
                }
            }
            document.add(tableInfraServicio);

            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMIBUMFASECOIS");
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - aspectosSocioeconomicos"+e.getMessage());
            e.printStackTrace();
        }


    }

    public void antecedenteIdentifConflicto(Document document, DescargarPGMFDto obj) throws Exception {
        try {
            Paragraph preface = new Paragraph();
            preface.add(
                    new Paragraph("     3.6.1.  Antecedentes de uso de recursos anterior al otorgamiento de la concesión",
                            subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface);

            PdfPTable tableAntcedente = antecedenteUsoRecurso(obj);
            document.add(tableAntcedente);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMIBUMFAUICAUR");

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph(
                    "     3.6.2.  Identificación y manejo de conflictos de uso de la tierra y los recursos forestales",
                    subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface);

            PdfPTable tableManejoConflicto = identificacionConfilcto(obj);
            document.add(tableManejoConflicto);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMIBUMFAUICIMC");
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - antecedenteIdentifConflicto"+e.getMessage());
            e.printStackTrace();
        }

    }

    public void aspectoTipoBosque(Document document, DescargarPGMFDto obj) throws Exception {
        try {

            PlanManejoGeometriaEntity p = new PlanManejoGeometriaEntity();
            p.setIdPlanManejo(obj.getIdPlanManejo());
            p.setTipoGeometria("TGTIPBOSQ");
        /*     p.setCodigoSeccion("PGMFCFFMIBUMF");
            p.setCodigoSubSeccion("PGMFCFFMIBUMF"); */
            ResultClassEntity data = planManejoGeometriaRepository.listarPlanManejoGeometria(p);

            List<PlanManejoGeometriaEntity> objList = new ArrayList<PlanManejoGeometriaEntity>();

            if (data!=null && data.getSuccess() ) {
                objList = (List<PlanManejoGeometriaEntity>) data.getData();
            }

            Map<Object, List<PlanManejoGeometriaEntity>> itemsByTeam = new HashMap<Object, List<PlanManejoGeometriaEntity>>();
            itemsByTeam = objList.stream().collect(Collectors.groupingBy(item -> item.getNombreCapa()));


            PdfPTable table = new PdfPTable(3);
            float[] medidaCeldas = { 1.40f, 1.40f, 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Tipo Bosque", 1, table);
            setearBodyStatic("Área (ha)", 1, table);
            setearBodyStatic("%", 1, table);

            Double sumaTotal = 0.00;
            Double sumaTotalPorc = 0.00;
            for (Map.Entry<Object, List<PlanManejoGeometriaEntity>> entry : itemsByTeam.entrySet()) {
                sumaTotal = sumaTotal+sumaAreaGeometria(entry.getValue());
            }

            Double sumaTipoBosque = 0.00;
            Double porc = 0.0;
            for (Map.Entry<Object, List<PlanManejoGeometriaEntity>> entry : itemsByTeam.entrySet()) {

                sumaTipoBosque = sumaAreaGeometria(entry.getValue());
                porc = obtenerPorcentaje(sumaTipoBosque, sumaTotal);

                sumaTotalPorc+= porc;
                setearBodyData(entry.getKey().toString(), 1, table);
                setearBodyData(convertDoubleToFourDecimalsSm(sumaTipoBosque), 1, table);
                setearBodyData(convertDoubleToTwoDecimals(porc), 1, table);

            }

           /*  Double sumaTotal = sumaAreaGeometria(objList);
            Double sumaPorc = 0.0;
            Double porc = 0.0;
            for (PlanManejoGeometriaEntity e  : objList) {
                
                porc = obtenerPorcentaje(e.getArea(), sumaTotal);

                setearBodyData(e.getNombreCapa() == null ? "" : e.getNombreCapa(), 1, table);
                setearBodyData(convertDoubleToFourDecimalsSm(e.getArea()), 1, table);
                setearBodyData(convertDoubleToTwoDecimals(porc), 1, table);

                sumaPorc+=porc;
            } */

            setearBodyStatic("Total", 1, table);
            setearBodyStatic(convertDoubleToFourDecimalsSm(sumaTotal), 1, table);
            setearBodyStatic(convertDoubleToTwoDecimals(100.00), 1, table);


            document.add(table);
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - aspectoTipoBosque"+e.getMessage());
            e.printStackTrace();
        }

    }

    public PdfPTable antecedenteUsoRecurso(DescargarPGMFDto obj) throws Exception {

        PdfPTable table = new PdfPTable(4);
        try {

            float[] medidaCeldas = { 1.40f, 0.50f, 1.40f, 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Actividades", 1, table);
            setearBodyStatic("Marcar con un aspa\n( X )", 1, table);
            setearBodyStatic("Especies más extraídas", 1, table);
            setearBodyStatic("Observaciones", 1, table);

            List<InfBasicaAereaDetalleDto> lstResult = informacionBasicaRepository.listarInfBasicaAerea("PGMF",
                    obj.getIdPlanManejo(), "PGMFCFFMIBUMFAUICAUR");

            lstResult = lstResult.stream()
                    .filter(c -> c.getCodInfBasicaDet()!=null && c.getCodInfBasicaDet().equals("PGMFCFFMIBUMFAUICAUR"))
                    .collect(Collectors.toList());
            if (lstResult != null && !lstResult.isEmpty()) {


                for (InfBasicaAereaDetalleDto element : lstResult) {
                    setearBodyData(element.getActividad() == null ? "" : element.getActividad(), 1, table);
                    setearBodyData(element.getMarcar() == null ? "" : element.getMarcar() ? "X" : "", 1, table);
                    setearBodyData(element.getEspecieExtraida() == null ? "" : element.getEspecieExtraida(), 1, table);
                    setearBodyData(element.getObservaciones() == null ? "" : element.getObservaciones(), 1, table);
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - antecedenteUsoRecurso"+e.getMessage());
        }


        return table;
    }

    public PdfPTable identificacionConfilcto(DescargarPGMFDto obj) throws Exception {


        PdfPTable table = new PdfPTable(2);
        try {


            float[] medidaCeldas = { 1.40f, 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Conflicto", 1, table);
            setearBodyStatic("Propuesta de manejo o solución", 1, table);

            List<InfBasicaAereaDetalleDto> lstResult = informacionBasicaRepository.listarInfBasicaAerea("PGMF",
                    obj.getIdPlanManejo(), "PGMFCFFMIBUMFAUICIMC");

            lstResult = lstResult.stream()
                    .filter(c -> c.getCodInfBasicaDet()!=null && c.getCodInfBasicaDet().equals("PGMFCFFMIBUMFAUICIMC"))
                    .collect(Collectors.toList());

            if (lstResult != null && !lstResult.isEmpty()) {

                for (InfBasicaAereaDetalleDto element : lstResult) {
                    setearBodyData(element.getConflicto() == null ? "" : element.getConflicto(), 1, table);
                    setearBodyData(element.getSolucion() == null ? "" : element.getSolucion(), 1, table);
                }

            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - identificacionConfilcto"+e.getMessage());
        }



        return table;
    }

    public PdfPTable usoPotencial(DescargarPGMFDto obj) throws Exception {

        PdfPTable table = new PdfPTable(3);

        try {


            float[] medidaCeldas = { 1.40f, 1.40f, 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Categoría por Ordenamiento", 1, table);
            setearBodyStatic("Uso Potencial", 1, table);
            setearBodyStatic("Actividades a Realizar", 1, table);

            OrdenamientoProteccionEntity op = new OrdenamientoProteccionEntity();
            op.setIdPlanManejo(obj.getIdPlanManejo());
            op.setCodTipoOrdenamiento("PGMF");
            ResultEntity categorias = ordenamientoProteccionRepository.ListarOrdenamientoInternoDetalle(op);

            List<OrdenamientoProteccionEntity> listaOrdenamiento = new ArrayList<>();

            if (categorias != null && categorias.getIsSuccess()) {
                listaOrdenamiento = categorias.getData();
            }

            if (listaOrdenamiento!=null && !listaOrdenamiento.isEmpty() && listaOrdenamiento.get(0)!=null &&
                    listaOrdenamiento.get(0).getListOrdenamientoProteccionDet()!=null &&
                    !listaOrdenamiento.get(0).getListOrdenamientoProteccionDet().isEmpty()) {

                for (OrdenamientoProteccionDetalleEntity element : listaOrdenamiento.get(0).getListOrdenamientoProteccionDet()) {
                    if (element.getCategoria()!=null &&
                            (element.getCategoria().equals("SIN COBERTURA BOSCOSA") ||
                                    element.getCategoria().equals("CON COBERTURA BOSCOSA")) ) {
                        setearBodyData(element.getActividad() == null ? "" : element.getActividad(), 1, table);
                        setearBodyData(element.getUsoPotencial() == null ? "" : element.getUsoPotencial().toString(), 1, table);
                        setearBodyData(element.getActRealizar() == null ? "" : element.getActRealizar(), 1, table);
                    }

                }

            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - usoPotencial"+e.getMessage());
        }



        return table;
    }

    public PdfPTable sistemaManejo(Document document, DescargarPGMFDto obj) throws Exception {

        PdfPTable table = new PdfPTable(4);

        try {

            List<ManejoBosqueEntity> lista = manejoBosqueRepository.ListarManejoBosque(obj.getIdPlanManejo(), "PGMF", "PGMFCFFMMFST", null, null, null);
            ManejoBosqueDetalleEntity objDet = new ManejoBosqueDetalleEntity();
            if (lista != null && !lista.isEmpty()) {
                objDet = (ManejoBosqueDetalleEntity) lista.get(0).getListManejoBosqueDetalle().get(0);
            }


            float[] medidaCeldas = { 0.20f, 0.80f, 0.20f, 0.80f};
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyData(objDet.getCodOpcion() != null && objDet.getCodOpcion().equals("S") ? "X" : "", 1, table);
            setearBodyStatic("Sistema Policíclico Basado en la Regeneración Natural", 1, table);
            setearBodyData(objDet.getCodOpcion() != null && objDet.getCodOpcion().equals("N") ? "X" : "", 1, table);
            setearBodyStatic("Otro Sistema", 1, table);

            document.add(table);

            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            PdfPTable table2 = new PdfPTable(1);
            table2.setWidthPercentage(95);
            setearBodyStatic("Especificar", 1, table2);
            setearBodyData(objDet.getDescripcionOrd() == null ? "" : objDet.getDescripcionOrd(), 1, table2);

            document.add(table2);


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - sistemaManejo"+e.getMessage());
        }
        return table;
    }


    public PdfPTable practicasSilviculturales(DescargarPGMFDto obj) throws Exception {

        PdfPTable table = new PdfPTable(5);

        try {

            List<ManejoBosqueEntity> lista = manejoBosqueRepository.ListarManejoBosque(obj.getIdPlanManejo(), "PGMF", "PGMFCFFMMFEPSDIS", null, null, null);
            ManejoBosqueEntity objDet = new ManejoBosqueEntity();

            if(lista!=null && !lista.isEmpty()){
                objDet = lista.get(0);
            }


            float[] medidaCeldas = { 0.20f, 0.80f, 0.20f, 0.80f, 1f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyData(objDet.getTxObservacion() == null ? "" : objDet.getTxObservacion(), 5, table);


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - practicasSilviculturales"+e.getMessage());
        }

        return table;
    }

    public PdfPTable cicloCorta(DescargarPGMFDto obj, Document document) throws Exception {

        PdfPTable table = new PdfPTable(1);

        try {


            float[] medidaCeldas = { 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            List<ManejoBosqueEntity> lista = manejoBosqueRepository.ListarManejoBosque(obj.getIdPlanManejo(), "PGMF", "PGMFCFFMMFCC", null, null, null);

            if (lista != null && !lista.isEmpty()) {


                Paragraph preface = new Paragraph();
                addEmptyLine(preface, 1);
                preface.add(new Paragraph("     Duración mínima:  "+lista.get(0).getAnio().toString() + " años", subTituloTabla));
                document.add(preface);

                List<ManejoBosqueDetalleEntity> lstDetalle = lista.get(0).getListManejoBosqueDetalle();
                if (lstDetalle != null && !lstDetalle.isEmpty()) {
                    for (ManejoBosqueDetalleEntity element : lstDetalle) {
                        setearBodyData(element.getDescripcionOrd() == null ? "" : element.getDescripcionOrd(), 1, table);
                    }
                }

                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);

                document.add(table);

            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - cicloCorta"+e.getMessage());
        }

        return table;
    }

    public PdfPTable especiesManejo(DescargarPGMFDto obj, String token) throws Exception {
        PdfPTable table = new PdfPTable(5);
        try {

            float[] medidaCeldas = { 1.40f, 1.40f, 1.20f, 0.80f, 0.80f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Nombre común", 1, table);
            setearBodyStatic("Nombre científico", 1, table);
            setearBodyStatic("Línea de producción", 1, table);
            setearBodyStatic("DMC Normado\n(cm)", 1, table);
            setearBodyStatic("DMC Propuesto\n(cm)", 1, table);
            ProductoDto dto = new ProductoDto();
            log.info("ArchivoPGMFServiceImpl - especiesManejo - especiesManejo - inicio");
            try {
                dto = coreCentralFeignPideApi.listarPorFiltroTipoProducto(token, new PlanManejoDto());
            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - especiesManejo - especiesManejo "+e.getMessage());
            }
            log.info("ArchivoPGMFServiceImpl - especiesManejo - especiesManejo - fin");


            List<ManejoBosqueEntity> lista = manejoBosqueRepository.ListarManejoBosque(obj.getIdPlanManejo(), "PGMF", "PGMFCFFMMFEMDMC", null, null, null);

            List<ManejoBosqueEspecieEntity> listManejoBosqueEsp = new ArrayList<ManejoBosqueEspecieEntity>();

            ResultClassEntity resultManejoBosque = new ResultClassEntity<>();
            if (lista!=null && !lista.isEmpty()) {
                ManejoBosqueEntity manejoBosque = new ManejoBosqueEntity();
                manejoBosque.setIdPlanManejo(obj.getIdPlanManejo());
                manejoBosque.setIdManejoBosque(lista.get(0).getIdManejoBosque());
                manejoBosque.setCodigoAccion("MANEJAR");

                resultManejoBosque = manejoBosqueEspecieRepository.ListarManejoBosqueEspecie(manejoBosque);
                if (resultManejoBosque!=null &&  resultManejoBosque.getSuccess()) {
                    listManejoBosqueEsp = (List<ManejoBosqueEspecieEntity>) resultManejoBosque.getData();
                }
            }

            int i = 0;
            if (listManejoBosqueEsp != null && !listManejoBosqueEsp.isEmpty()) {

                for (ManejoBosqueEspecieEntity element : listManejoBosqueEsp) {
                    setearBodyData(element.getNombreComun() == null ? "" : element.getNombreComun(), 1, table);
                    setearBodyData(element.getNombreCientifico() == null ? "" : element.getNombreCientifico(), 1, table);
                    setearBodyData(obtenerLinea(dto, element.getCodigoProductos()), 1, table);
                    setearBodyData(convertBigDecimalNoDecimals(element.getDmc()), 1, table);
                    setearBodyData(convertBigDecimalNoDecimals(element.getDmcPropuesto()), 1, table);
                }
            }


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - especiesManejo "+e.getMessage());
            e.printStackTrace();
        }

        return table;

    }

    public PdfPTable especiesFlora(DescargarPGMFDto obj) throws Exception {

        PdfPTable table = new PdfPTable(3);
        try {
            float[] medidaCeldas = { 1.40f, 1.40f, 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Nombre común", 1, table);
            setearBodyStatic("Nombre científico", 1, table);
            setearBodyStatic("Justificación", 1, table);

            List<ManejoBosqueEntity> lista = manejoBosqueRepository.ListarManejoBosque(obj.getIdPlanManejo(), "PGMF", "PGMFCFFMMFEFP", null, null, null);

            List<ManejoBosqueEspecieEntity> listManejoBosqueEsp = new ArrayList<ManejoBosqueEspecieEntity>();

            ResultClassEntity resultManejoBosque = new ResultClassEntity<>();

            if (lista!=null && !lista.isEmpty()) {
                ManejoBosqueEntity manejoBosque = new ManejoBosqueEntity();
                manejoBosque.setIdPlanManejo(obj.getIdPlanManejo());
                manejoBosque.setIdManejoBosque(lista.get(lista.size()-1).getIdManejoBosque());
                manejoBosque.setCodigoAccion("PROTEGER");

                resultManejoBosque = manejoBosqueEspecieRepository.ListarManejoBosqueEspecie(manejoBosque);
                if (resultManejoBosque!=null &&  resultManejoBosque.getSuccess()) {
                    listManejoBosqueEsp = (List<ManejoBosqueEspecieEntity>) resultManejoBosque.getData();
                }
            }

            if (listManejoBosqueEsp != null && !listManejoBosqueEsp.isEmpty()) {
                for (ManejoBosqueEspecieEntity element : listManejoBosqueEsp) {
                    setearBodyData(element.getNombreComun() == null ? "" : element.getNombreComun(), 1, table);
                    setearBodyData(element.getNombreCientifico() == null ? "" : element.getNombreCientifico(), 1, table);
                    setearBodyData(element.getJustification() == null ? "" : element.getJustification(), 1,
                            table);
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - especiesFlora "+e.getMessage());
        }

        return table;
    }


    public void corteVcp(Document document, DescargarPGMFDto obj) throws Exception {

        try {



            // ------DATA-----
            ResultClassEntity result = censoForestalRepository.listarEspecieVolumenCortaAnualPermisible(obj.getIdPlanManejo(), "PGMF");
            List<VolumenCortaAnualPermisibleDto> listEspecie = new ArrayList<>();
            if (result != null && result.getSuccess() && result.getData() != null) {
                listEspecie = (List<VolumenCortaAnualPermisibleDto>) result.getData();
            }

            List<ParametroValorEntity> listaComboBloque = new ArrayList<>();


            ResultClassEntity resultBloqueQuinquenal = planManejoRepository.listarPorPlanManejoBloqueQuinquenal(obj.getIdPlanManejo());

            if (resultBloqueQuinquenal != null && resultBloqueQuinquenal.getSuccess()) {
                listaComboBloque = (List<ParametroValorEntity>) resultBloqueQuinquenal.getData();
            }

            boolean mostrarPrimeraOpcion = false;

            if (listaComboBloque!=null && !listaComboBloque.isEmpty()) {
                mostrarPrimeraOpcion = true;
            }

            ResultClassEntity resultBloque =  censoForestalRepository.listarVolumenComercialPromedio(obj.getIdPlanManejo(), "PGMF");
            List<VolumenComercialPromedioCabeceraDto> lista = new ArrayList<>();
            if (resultBloque != null && resultBloque.getSuccess()) {
                lista = (List<VolumenComercialPromedioCabeceraDto>) resultBloque.getData();
            }

            ResultClassEntity resultVolumenComerProm = censoForestalRepository
                    .listarVolumenComercialPromedio(obj.getIdPlanManejo(), "PGMF");
            ResultClassEntity resultEspVolumenComerProm = censoForestalRepository
                    .listarEspecieVolumenComercialPromedio(obj.getIdPlanManejo(), "PGMF");


            List<VolumenComercialPromedioCabeceraDto> lstHeader = new ArrayList<>();
            List<VolumenComercialPromedioEspecieDto> lstBody = new ArrayList<>();


            if (resultVolumenComerProm != null && resultVolumenComerProm.getSuccess() && resultEspVolumenComerProm != null
                    && resultEspVolumenComerProm.getSuccess()) {
                lstHeader = (ArrayList<VolumenComercialPromedioCabeceraDto>) resultVolumenComerProm.getData();
                lstBody = (ArrayList<VolumenComercialPromedioEspecieDto>) resultEspVolumenComerProm.getData();
            }

            if (resultEspVolumenComerProm != null && resultEspVolumenComerProm.getSuccess()) {
                lstBody = (ArrayList<VolumenComercialPromedioEspecieDto>) resultEspVolumenComerProm.getData();
            }

            Paragraph preface = new Paragraph();
            preface.add(new Paragraph("     Por Bloque:", subTituloTabla));

            BigDecimal sumCantidadArb661= BigDecimal.ZERO;
            BigDecimal sumTotalArb661 =  BigDecimal.ZERO;
            BigDecimal sumVolumenComercialPromedio661= BigDecimal.ZERO;
            BigDecimal sumVolumenComercialPromedioTotal661= BigDecimal.ZERO;

            if (lstBody!=null && !lstBody.isEmpty()) {
                for (VolumenComercialPromedioEspecieDto z : lstBody) {
                    sumCantidadArb661 = sumCantidadArb661.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getCantidadArb());
                    sumTotalArb661 = sumTotalArb661.add(z.getTotalArb()==null ? BigDecimal.ZERO : z.getTotalArb());
                    sumVolumenComercialPromedio661 = sumVolumenComercialPromedio661.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getVolumenComercialPromedio());
                    sumVolumenComercialPromedioTotal661 = sumVolumenComercialPromedioTotal661.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getVolumenComercialPromedioTotal());
                }
            }



            if (lista!=null && !lista.isEmpty()) {
                if (mostrarPrimeraOpcion) {

                    for (VolumenComercialPromedioCabeceraDto element : lista){
                        preface = new Paragraph();
                        addEmptyLine(preface, 1);
                        document.add(preface);

                        PdfPTable table2 = new PdfPTable(7);
                        float[] medidaCeldasb = { 1.0f,1.0f,1.0f,1.0f,1.0f,1.0f,1.0f };
                        try {
                            table2.setWidths(medidaCeldasb);
                        } catch (DocumentException e) {
                        }
                        table2.setWidthPercentage(95);


                        setearRowsColspanData("Bloque "+element.getBloque(), 1, 1, table2);
                        setearRowsColspanData("Área efectiva(ha): "+ convertBigDecimalToFourDecimalsSm(BigDecimal.valueOf(element.getToTalAreaHa())), 1, 3, table2);
                        setearRowsColspanData("Periodo de Aprovechamiento: "+
                                (element.getDetalle()!=null && !element.getDetalle().isEmpty() ? element.getDetalle().get(0).getPeriodoAprovechamiento() : ""), 1, 3, table2);

                        if (element.getDetalle()!=null && !element.getDetalle().isEmpty()) {
                            for (VolumenComercialPromedioDetalleDto y : element.getDetalle()  ) {
                                setearRowsColspanData("Tipo de Bosque: "+y.getTipoBosque(), 1, 5, table2);
                                setearRowsColspanData("Área (ha): "+ convertBigDecimalToFourDecimalsSm(BigDecimal.valueOf(y.getAreaHa())), 1, 2, table2);

                                setearRowsColspanData("Especie: ", 1, 2, table2);
                                setearRowsColspanData("DMC: ", 2, 1, table2);
                                setearRowsColspanData("N° Árboles: ", 1, 2, table2);
                                setearRowsColspanData("Vcp(m3): ", 1, 2, table2);
                                setearRowsColspanData("N. Común: ", 1, 1, table2);
                                setearRowsColspanData("N. Científico: ", 1, 1, table2);
                                setearRowsColspanData("ha: ", 1, 1, table2);
                                setearRowsColspanData("Total: ", 1, 1, table2);
                                setearRowsColspanData("ha: ", 1, 1, table2);
                                setearRowsColspanData("Total: ", 1, 1, table2);


                                List<VolumenComercialPromedioEspecieDto> listaEspecie = element.getListEspecie();
                                if (listaEspecie!=null && !listaEspecie.isEmpty()) {
                                    listaEspecie = listaEspecie.stream()
                                            .filter(c -> c.getIdTipoBosque()!=null && c.getIdTipoBosque()== y.getIdTipoBosque())
                                            .collect(Collectors.toList());

                                    BigDecimal sumCantidadArb= BigDecimal.ZERO;
                                    BigDecimal sumTotalArb =  BigDecimal.ZERO;
                                    BigDecimal sumVolumenComercialPromedio= BigDecimal.ZERO;
                                    BigDecimal sumVolumenComercialPromedioTotal= BigDecimal.ZERO;

                                    if (listaEspecie!=null && !listaEspecie.isEmpty()) {
                                        for (VolumenComercialPromedioEspecieDto z : listaEspecie) {

                                            sumCantidadArb = sumCantidadArb.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getCantidadArb());
                                            sumTotalArb = sumTotalArb.add(z.getTotalArb()==null ? BigDecimal.ZERO : z.getTotalArb());
                                            sumVolumenComercialPromedio = sumVolumenComercialPromedio.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getVolumenComercialPromedio());
                                            sumVolumenComercialPromedioTotal = sumVolumenComercialPromedioTotal.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getVolumenComercialPromedioTotal());

                                            setearRowsColspanData(z.getNombreComun()!=null ? z.getNombreComun() : "", 1, 1, table2);
                                            setearRowsColspanData(z.getNombreCientifico()!=null ? z.getNombreCientifico() : "", 1, 1, table2);
                                            setearRowsColspanData(z.getDMC()!=null ? z.getDMC().toString() : "", 1, 1, table2);
                                            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(z.getCantidadArb()) , 1, 1, table2);
                                            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(z.getTotalArb()), 1, 1, table2);
                                            setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(z.getVolumenComercialPromedio()), 1, 1, table2);
                                            setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(z.getVolumenComercialPromedioTotal()), 1, 1, table2);
                                        }
                                    }
                                    setearRowsColspanData("Total tipo de Bosque: "+y.getTipoBosque(), 1, 3, table2);
                                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumCantidadArb), 1, 1, table2);
                                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumTotalArb), 1, 1, table2);
                                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenComercialPromedio), 1, 1, table2);
                                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenComercialPromedioTotal), 1, 1, table2);
                                }


                            }
                        }
                        document.add(table2);
                        preface = new Paragraph();
                        addEmptyLine(preface, 1);
                        document.add(preface);
                    }

                    preface = new Paragraph();
                    // preface.add(new Paragraph(" Por Bloque:", subTituloTabla));
                    preface.add(new Paragraph("     Total UMF:", subTituloTabla));
                    addEmptyLine(preface, 1);
                    document.add(preface);

                    PdfPTable table2 = new PdfPTable(7);
                    float[] medidaCeldasb = { 1.0f,1.0f,1.0f,1.0f,1.0f,1.0f,1.0f };
                    try {
                        table2.setWidths(medidaCeldasb);
                    } catch (DocumentException e) {
                    }
                    table2.setWidthPercentage(95);

                    for (VolumenComercialPromedioCabeceraDto element : lista){
                        setearRowsColspanData("Bloque "+element.getBloquequinquenal(), 1, 4, table2);
                        setearRowsColspanData("Área Forestal Productiva (ha): "+convertBigDecimalToFourDecimalsSm(BigDecimal.valueOf(element.getToTalAreaHa())), 1, 3, table2);
                    }



                    for (VolumenComercialPromedioCabeceraDto element : lista){


                        List<VolumenComercialPromedioEspecieDto> lstEspecie = lstBody.stream()
                                .filter(c -> c.getBloque()!=null && c.getBloque()== element.getBloque())
                                .collect(Collectors.toList());

                        setearRowsColspanData("Especie: ", 1, 2, table2);
                        setearRowsColspanData("DMC: ", 2, 1, table2);
                        setearRowsColspanData("N° Árboles: ", 1, 2, table2);
                        setearRowsColspanData("Vcp(m3): ", 1, 2, table2);
                        setearRowsColspanData("N. Común: ", 1, 1, table2);
                        setearRowsColspanData("N. Científico: ", 1, 1, table2);
                        setearRowsColspanData("ha: ", 1, 1, table2);
                        setearRowsColspanData("Total: ", 1, 1, table2);
                        setearRowsColspanData("ha: ", 1, 1, table2);
                        setearRowsColspanData("Total: ", 1, 1, table2);

                        BigDecimal sumCantidadArb= BigDecimal.ZERO;
                        BigDecimal sumTotalArb =  BigDecimal.ZERO;
                        BigDecimal sumVolumenComercialPromedio= BigDecimal.ZERO;
                        BigDecimal sumVolumenComercialPromedioTotal= BigDecimal.ZERO;

                        for (VolumenComercialPromedioEspecieDto z : lstEspecie) {

                            sumCantidadArb = sumCantidadArb.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getCantidadArb());
                            sumTotalArb = sumTotalArb.add(z.getTotalArb()==null ? BigDecimal.ZERO : z.getTotalArb());
                            sumVolumenComercialPromedio = sumVolumenComercialPromedio.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getVolumenComercialPromedio());
                            sumVolumenComercialPromedioTotal = sumVolumenComercialPromedioTotal.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getVolumenComercialPromedioTotal());

                            setearRowsColspanData(z.getNombreComun()!=null ? z.getNombreComun() : "", 1, 1, table2);
                            setearRowsColspanData(z.getNombreCientifico()!=null ? z.getNombreCientifico() : "", 1, 1, table2);
                            setearRowsColspanData(z.getDMC()!=null ? z.getDMC().toString() : "", 1, 1, table2);
                            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(z.getCantidadArb()) , 1, 1, table2);
                            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(z.getTotalArb()) , 1, 1, table2);
                            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(z.getVolumenComercialPromedio()), 1, 1, table2);
                            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(z.getVolumenComercialPromedioTotal()), 1, 1, table2);
                        }
                        setearRowsColspanData("Total Bloque: "+element.getBloquequinquenal(), 1, 3, table2);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumCantidadArb), 1, 1, table2);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumTotalArb), 1, 1, table2);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumVolumenComercialPromedio), 1, 1, table2);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumVolumenComercialPromedioTotal), 1, 1, table2);


                    }

                    setearRowsColspanData("Total UMF ", 1, 3, table2);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumCantidadArb661), 1, 1, table2);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumTotalArb661), 1, 1, table2);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumVolumenComercialPromedio661), 1, 1, table2);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumVolumenComercialPromedioTotal661), 1, 1, table2);

                    document.add(table2);
                    preface = new Paragraph();
                    addEmptyLine(preface, 1);
                    document.add(preface);


                }else{

                    for (VolumenComercialPromedioCabeceraDto element : lista){
                        preface = new Paragraph();
                        addEmptyLine(preface, 1);
                        document.add(preface);

                        PdfPTable table2 = new PdfPTable(7);
                        float[] medidaCeldasb = { 1.0f,1.0f,1.0f,1.0f,1.0f,1.0f,1.0f };
                        try {
                            table2.setWidths(medidaCeldasb);
                        } catch (DocumentException e) {
                        }
                        table2.setWidthPercentage(95);



                        setearRowsColspanData("Área efectiva(ha): "+element.getToTalAreaHa(), 1, 4, table2);
                        setearRowsColspanData("Periodo de Aprovechamiento: "+
                                (element.getDetalle()!=null && !element.getDetalle().isEmpty() ? element.getDetalle().get(0).getPeriodoAprovechamiento() : ""), 1, 3, table2);

                        if (element.getDetalle()!=null && !element.getDetalle().isEmpty()) {
                            for (VolumenComercialPromedioDetalleDto y : element.getDetalle()  ) {
                                setearRowsColspanData("Tipo de Bosque: "+y.getTipoBosque(), 1, 5, table2);
                                setearRowsColspanData("Área (ha): "+ y.getAreaHa(), 1, 2, table2);

                                setearRowsColspanData("Especie: ", 1, 2, table2);
                                setearRowsColspanData("DMC: ", 2, 1, table2);
                                setearRowsColspanData("N° Árboles: ", 1, 2, table2);
                                setearRowsColspanData("Vcp(m3): ", 1, 2, table2);
                                setearRowsColspanData("N. Común: ", 1, 1, table2);
                                setearRowsColspanData("N. Científico: ", 1, 1, table2);
                                setearRowsColspanData("ha: ", 1, 1, table2);
                                setearRowsColspanData("Total: ", 1, 1, table2);
                                setearRowsColspanData("ha: ", 1, 1, table2);
                                setearRowsColspanData("Total: ", 1, 1, table2);


                                List<VolumenComercialPromedioEspecieDto> listaEspecie = element.getListEspecie();
                                if (listaEspecie!=null && !listaEspecie.isEmpty()) {
                                    listaEspecie = listaEspecie.stream()
                                            .filter(c -> c.getIdTipoBosque()!=null && c.getIdTipoBosque()== y.getIdTipoBosque())
                                            .collect(Collectors.toList());

                                    BigDecimal sumCantidadArb= BigDecimal.ZERO;
                                    BigDecimal sumTotalArb =  BigDecimal.ZERO;
                                    BigDecimal sumVolumenComercialPromedio= BigDecimal.ZERO;
                                    BigDecimal sumVolumenComercialPromedioTotal= BigDecimal.ZERO;

                                    if (listaEspecie!=null && !listaEspecie.isEmpty()) {
                                        for (VolumenComercialPromedioEspecieDto z : listaEspecie) {

                                            sumCantidadArb = sumCantidadArb.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getCantidadArb());
                                            sumTotalArb = sumTotalArb.add(z.getTotalArb()==null ? BigDecimal.ZERO : z.getTotalArb());
                                            sumVolumenComercialPromedio = sumVolumenComercialPromedio.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getVolumenComercialPromedio());
                                            sumVolumenComercialPromedioTotal = sumVolumenComercialPromedioTotal.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getVolumenComercialPromedioTotal());

                                            setearRowsColspanData(z.getNombreComun()!=null ? z.getNombreComun() : "", 1, 1, table2);
                                            setearRowsColspanData(z.getNombreCientifico()!=null ? z.getNombreCientifico() : "", 1, 1, table2);
                                            setearRowsColspanData(z.getDMC()!=null ? z.getDMC().toString() : "", 1, 1, table2);
                                            setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(z.getCantidadArb()) , 1, 1, table2);
                                            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(z.getTotalArb()), 1, 1, table2);
                                            setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(z.getVolumenComercialPromedio()), 1, 1, table2);
                                            setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(z.getVolumenComercialPromedioTotal()), 1, 1, table2);
                                        }
                                    }
                                    setearRowsColspanData("Total tipo de Bosque: "+y.getTipoBosque(), 1, 3, table2);
                                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumCantidadArb), 1, 1, table2);
                                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumTotalArb), 1, 1, table2);
                                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenComercialPromedio), 1, 1, table2);
                                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenComercialPromedioTotal), 1, 1, table2);
                                }


                            }
                        }
                        document.add(table2);
                        preface = new Paragraph();
                        addEmptyLine(preface, 1);
                        document.add(preface);
                    }

                    preface = new Paragraph();
                    preface.add(new Paragraph("     Total UMF:", subTituloTabla));
                    addEmptyLine(preface, 1);
                    document.add(preface);

                    PdfPTable table2 = new PdfPTable(7);
                    float[] medidaCeldasb = { 1.0f,1.0f,1.0f,1.0f,1.0f,1.0f,1.0f };
                    try {
                        table2.setWidths(medidaCeldasb);
                    } catch (DocumentException e) {
                    }
                    table2.setWidthPercentage(95);

                    for (VolumenComercialPromedioCabeceraDto element : lista){
                        setearRowsColspanData("Área Forestal Productiva UMF (ha): "+convertBigDecimalToFourDecimalsSm(BigDecimal.valueOf(element.getToTalAreaHa())), 1, 7, table2);
                    }

                    for (VolumenComercialPromedioCabeceraDto element : lista){


                        List<VolumenComercialPromedioEspecieDto> lstEspecie = lstBody.stream()
                                .filter(c -> c.getBloque()!=null && c.getBloque()== element.getBloque())
                                .collect(Collectors.toList());

                        setearRowsColspanData("Especie: ", 1, 2, table2);
                        setearRowsColspanData("DMC: ", 2, 1, table2);
                        setearRowsColspanData("N° Árboles: ", 1, 2, table2);
                        setearRowsColspanData("Vcp(m3): ", 1, 2, table2);
                        setearRowsColspanData("N. Común: ", 1, 1, table2);
                        setearRowsColspanData("N. Científico: ", 1, 1, table2);
                        setearRowsColspanData("ha: ", 1, 1, table2);
                        setearRowsColspanData("Total: ", 1, 1, table2);
                        setearRowsColspanData("ha: ", 1, 1, table2);
                        setearRowsColspanData("Total: ", 1, 1, table2);

                        BigDecimal sumCantidadArb= BigDecimal.ZERO;
                        BigDecimal sumTotalArb =  BigDecimal.ZERO;
                        BigDecimal sumVolumenComercialPromedio= BigDecimal.ZERO;
                        BigDecimal sumVolumenComercialPromedioTotal= BigDecimal.ZERO;

                        for (VolumenComercialPromedioEspecieDto z : lstEspecie) {

                            sumCantidadArb = sumCantidadArb.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getCantidadArb());
                            sumTotalArb = sumTotalArb.add(z.getTotalArb()==null ? BigDecimal.ZERO : z.getTotalArb());
                            sumVolumenComercialPromedio = sumVolumenComercialPromedio.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getVolumenComercialPromedio());
                            sumVolumenComercialPromedioTotal = sumVolumenComercialPromedioTotal.add(z.getCantidadArb()==null ? BigDecimal.ZERO : z.getVolumenComercialPromedioTotal());

                            setearRowsColspanData(z.getNombreComun()!=null ? z.getNombreComun() : "", 1, 1, table2);
                            setearRowsColspanData(z.getNombreCientifico()!=null ? z.getNombreCientifico() : "", 1, 1, table2);
                            setearRowsColspanData(z.getDMC()!=null ? z.getDMC().toString() : "", 1, 1, table2);
                            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(z.getCantidadArb()) , 1, 1, table2);
                            setearRowsColspanData(z.getTotalArb()!=null ? z.getTotalArb().toString() : "", 1, 1, table2);
                            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(z.getVolumenComercialPromedio()), 1, 1, table2);
                            setearRowsColspanData(convertBigDecimalToFourDecimalsSm(z.getVolumenComercialPromedioTotal()), 1, 1, table2);
                        }
                    }

                    setearRowsColspanData("Total UMF ", 1, 3, table2);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumCantidadArb661), 1, 1, table2);
                    setearRowsColspanData(sumTotalArb661+"", 1, 1, table2);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumVolumenComercialPromedio661), 1, 1, table2);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumVolumenComercialPromedioTotal661), 1, 1, table2);

                    document.add(table2);
                    preface = new Paragraph();
                    addEmptyLine(preface, 1);
                    document.add(preface);

                }
            }


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - corteVcp "+e.getMessage());
        }

    }

    public PdfPTable corteVcap(DescargarPGMFDto obj) throws Exception {
        PdfPTable table = new PdfPTable(6);
        try {

            // ------DATA-----
            ResultClassEntity result = censoForestalRepository
                    .listarEspecieVolumenCortaAnualPermisible(obj.getIdPlanManejo(), "PGMF");
            List<VolumenCortaAnualPermisibleDto> listEspecie = new ArrayList<>();
            if (result != null && result.getSuccess() && result.getData() != null) {
                listEspecie = (List<VolumenCortaAnualPermisibleDto>) result.getData();
            }

            List<VolumenComercialPromedioCabeceraDto> listaTotalBloque = new ArrayList<>();
            ResultClassEntity resultBloque =  censoForestalRepository.listarVolumenComercialPromedio(obj.getIdPlanManejo(), "PGMF");
            List<VolumenComercialPromedioCabeceraDto> lista = new ArrayList<>();
            if (resultBloque != null && resultBloque.getSuccess()) {
                listaTotalBloque = (List<VolumenComercialPromedioCabeceraDto>) resultBloque.getData();
            }


            List<ParametroValorEntity> listaComboBloque = new ArrayList<>();
            ResultClassEntity resultBloqueQuinquenal = planManejoRepository.listarPorPlanManejoBloqueQuinquenal(obj.getIdPlanManejo());

            if (resultBloqueQuinquenal != null && resultBloqueQuinquenal.getSuccess()) {
                listaComboBloque = (List<ParametroValorEntity>) resultBloqueQuinquenal.getData();
            }

            boolean mostrarPrimeraOpcion = false;

            if (listaComboBloque!=null && !listaComboBloque.isEmpty()) {
                mostrarPrimeraOpcion = true;
            }

            BigDecimal sumAreaha2= BigDecimal.ZERO;
            BigDecimal sumVolumenComercialPromedio2 =  BigDecimal.ZERO;
            BigDecimal sumVolumenComercialPromedioPonderado2= BigDecimal.ZERO;
            BigDecimal sumVolumenCortaAnualPermisible2= BigDecimal.ZERO;

            if (listEspecie!=null && !listEspecie.isEmpty()) {
                for (VolumenCortaAnualPermisibleDto e : listEspecie) {
                    sumAreaha2 = sumAreaha2.add(e.getAreaHa()==null ? BigDecimal.ZERO : e.getAreaHa());
                    sumVolumenComercialPromedio2 = sumVolumenComercialPromedio2.add(e.getVolumenComercialPromedio()==null ? BigDecimal.ZERO : e.getVolumenComercialPromedio());
                    sumVolumenComercialPromedioPonderado2 = sumVolumenComercialPromedioPonderado2.add(e.getVolumenComercialPromedioPonderado()==null ? BigDecimal.ZERO : e.getVolumenComercialPromedioPonderado());
                    sumVolumenCortaAnualPermisible2 = sumVolumenCortaAnualPermisible2.add(e.getVolumenCortaAnualPermisible()==null ? BigDecimal.ZERO : e.getVolumenCortaAnualPermisible());
                }
            }
            // ---TABLA----

            float[] medidaCeldas = { 0.80f, 0.50f, 0.50f, 0.50f, 0.50f, 0.50f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            if (mostrarPrimeraOpcion) {



                for (VolumenComercialPromedioCabeceraDto element: listaTotalBloque) {

                    setearRowsColspanStatic("Tipo de bosque", 2, 1, table);
                    setearRowsColspanStatic("AFP", 1, 2, table);
                    setearRowsColspanStatic("Vcp\n(m3/ha)", 2, 1, table);
                    setearRowsColspanStatic("Vcp pond.\n(m3)", 2, 1, table);
                    setearRowsColspanStatic("VCAP\n(m3)", 2, 1, table);
                    setearBodyStatic("Ha", 1, table);
                    setearBodyStatic("%", 1, table);

                    List<VolumenCortaAnualPermisibleDto> listVolumenCortaAnualPermisibleDtos = new ArrayList<>();
                    listVolumenCortaAnualPermisibleDtos = listEspecie
                            .stream()
                            .filter(c -> c.getBloque()!=null && c.getBloque()==element.getBloque())
                            .collect(Collectors.toList());

                    BigDecimal sumAreaha= BigDecimal.ZERO;
                    BigDecimal sumVolumenComercialPromedio =  BigDecimal.ZERO;
                    BigDecimal sumVolumenComercialPromedioPonderado= BigDecimal.ZERO;
                    BigDecimal sumVolumenCortaAnualPermisible= BigDecimal.ZERO;

                    for (VolumenCortaAnualPermisibleDto e : listVolumenCortaAnualPermisibleDtos) {
                        setearBodyData(e.getTipoBosque() == null ? "" : e.getTipoBosque(), 1, table);
                        setearBodyData(convertBigDecimalToFourDecimalsSm(e.getAreaHa()), 1, table);
                        setearBodyData(convertBigDecimalToFourDecimalsSm(e.getPorcentaje()), 1, table);
                        setearBodyData(convertBigDecimalToThreeDecimalsSm(e.getVolumenComercialPromedio()), 1, table);
                        setearBodyData(convertBigDecimalToThreeDecimalsSm(e.getVolumenComercialPromedioPonderado()), 1, table);
                        setearBodyData(convertBigDecimalToThreeDecimalsSm(e.getVolumenCortaAnualPermisible()), 1, table);

                        sumAreaha = sumAreaha.add(e.getAreaHa()==null ? BigDecimal.ZERO : e.getAreaHa());
                        sumVolumenComercialPromedio = sumVolumenComercialPromedio.add(e.getVolumenComercialPromedio()==null ? BigDecimal.ZERO : e.getVolumenComercialPromedio());
                        sumVolumenComercialPromedioPonderado = sumVolumenComercialPromedioPonderado.add(e.getVolumenComercialPromedioPonderado()==null ? BigDecimal.ZERO : e.getVolumenComercialPromedioPonderado());
                        sumVolumenCortaAnualPermisible = sumVolumenCortaAnualPermisible.add(e.getVolumenCortaAnualPermisible()==null ? BigDecimal.ZERO : e.getVolumenCortaAnualPermisible());

                    }

                    setearRowsColspanData("Total Bloque: "+element.getBloquequinquenal(), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumAreaha), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToTwoDecimals(new BigDecimal("100")), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenComercialPromedio), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenComercialPromedioPonderado), 1, 1, table);
                    setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenCortaAnualPermisible), 1, 1, table);

                }


                setearRowsColspanData("Total UMF ", 1, 1, table);
                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumAreaha2), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToTwoDecimals(new BigDecimal("100")), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenComercialPromedio2), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenComercialPromedioPonderado2), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenCortaAnualPermisible2), 1, 1, table);

            }else{

                for (VolumenComercialPromedioCabeceraDto element: listaTotalBloque) {

                    setearRowsColspanStatic("Tipo de bosque", 2, 1, table);
                    setearRowsColspanStatic("AFP", 1, 2, table);
                    setearRowsColspanStatic("Vcp\n(m3/ha)", 2, 1, table);
                    setearRowsColspanStatic("Vcp pond.\n(m3)", 2, 1, table);
                    setearRowsColspanStatic("VCAP\n(m3)", 2, 1, table);
                    setearBodyStatic("Ha", 1, table);
                    setearBodyStatic("%", 1, table);

                    List<VolumenCortaAnualPermisibleDto> listVolumenCortaAnualPermisibleDtos = new ArrayList<>();
                    listVolumenCortaAnualPermisibleDtos = listEspecie
                            .stream()
                            .filter(c -> c.getBloque()!=null && c.getBloque()==element.getBloque())
                            .collect(Collectors.toList());

                    BigDecimal sumAreaha= BigDecimal.ZERO;
                    BigDecimal sumVolumenComercialPromedio =  BigDecimal.ZERO;
                    BigDecimal sumVolumenComercialPromedioPonderado= BigDecimal.ZERO;
                    BigDecimal sumVolumenCortaAnualPermisible= BigDecimal.ZERO;

                    for (VolumenCortaAnualPermisibleDto e : listVolumenCortaAnualPermisibleDtos) {
                        setearBodyData(e.getTipoBosque() == null ? "" : e.getTipoBosque(), 1, table);
                        setearBodyData(convertBigDecimalToFourDecimalsSm(e.getAreaHa()), 1, table);
                        setearBodyData(convertBigDecimalToFourDecimalsSm(e.getPorcentaje()), 1, table);
                        setearBodyData(convertBigDecimalToThreeDecimalsSm(e.getVolumenComercialPromedio()), 1, table);
                        setearBodyData(convertBigDecimalToThreeDecimalsSm(e.getVolumenComercialPromedioPonderado()), 1, table);
                        setearBodyData(convertBigDecimalToThreeDecimalsSm(e.getVolumenCortaAnualPermisible()), 1, table);

                        sumAreaha = sumAreaha.add(e.getAreaHa()==null ? BigDecimal.ZERO : e.getAreaHa());
                        sumVolumenComercialPromedio = sumVolumenComercialPromedio.add(e.getVolumenComercialPromedio()==null ? BigDecimal.ZERO : e.getVolumenComercialPromedio());
                        sumVolumenComercialPromedioPonderado = sumVolumenComercialPromedioPonderado.add(e.getVolumenComercialPromedioPonderado()==null ? BigDecimal.ZERO : e.getVolumenComercialPromedioPonderado());
                        sumVolumenCortaAnualPermisible = sumVolumenCortaAnualPermisible.add(e.getVolumenCortaAnualPermisible()==null ? BigDecimal.ZERO : e.getVolumenCortaAnualPermisible());

                    }
                }

                setearRowsColspanData("Total UMF ", 1, 3, table);
                setearRowsColspanData(convertBigDecimalToFourDecimalsSm(sumAreaha2), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToTwoDecimals(new BigDecimal("100")), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenComercialPromedio2), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenComercialPromedioPonderado2), 1, 1, table);
                setearRowsColspanData(convertBigDecimalToThreeDecimalsSm(sumVolumenCortaAnualPermisible2), 1, 1, table);

            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - corteVcap "+e.getMessage());
        }


        return table;
    }

    public void proyeccionCosecha(DescargarPGMFDto obj, Document document) throws Exception {

        try {
            InventarioCensoForestalEntity inventarioCensoForestalEntity = new InventarioCensoForestalEntity();
            inventarioCensoForestalEntity.setIdPlanManejo(obj.getIdPlanManejo());
            inventarioCensoForestalEntity.setCodigoGeneral("PGMF");
            inventarioCensoForestalEntity.setSubCodigoGeneral("PGMFCFFMMFPC");
            inventarioCensoForestalEntity.setIdInvenCensoForestal(null);
            ResultEntity resultadoInventario = inventarioCensoForestalDetalleRepository.ListarInvenCensoFore(inventarioCensoForestalEntity);

            List<InventarioCensoForestalEntity> lista = new ArrayList<InventarioCensoForestalEntity>();
            InventarioCensoForestalEntity inventario =  new InventarioCensoForestalEntity();
            if (resultadoInventario!=null && resultadoInventario.getIsSuccess()) {
                lista = resultadoInventario.getData();

                if (lista!=null && !lista.isEmpty()) {
                    inventario = lista.get(0);
                }

            }


            Paragraph preface = new Paragraph();

            preface.add(new Paragraph("     Intensidad de cosecha: "+(inventario.getIntenCosecha()==null ? "" :inventario.getIntenCosecha()) ,subTituloTabla));
            preface.add(new Paragraph("     Porcentaje de semilleros (%): "+ (inventario.getPorceSemill()==null ? "" :convertBigDecimalToTwoDecimals(inventario.getPorceSemill())) ,subTituloTabla));
            preface.add(new Paragraph("     Porcentaje de aprovechables (%): "+(inventario.getPorceAprove()==null ? "" :convertBigDecimalToTwoDecimals(inventario.getPorceAprove())) ,subTituloTabla));
            preface.add(new Paragraph("     DMC promedio: "+(inventario.getDcmPromedio()==null ? "" :inventario.getDcmPromedio()),subTituloTabla));
            preface.add(new Paragraph("     Tasa de incremento de crecimiento - TIC: "+(inventario.getTicIncremento()==null ? "" :inventario.getTicIncremento()),subTituloTabla));

            addEmptyLine(preface, 1);
            document.add(preface);


            ResultClassEntity resultProyCosecha = censoForestalRepository.ListarProyeccionCosecha(obj.getIdPlanManejo(),"PGMF","PGMFCFFMMFPC");
            List<ProyeccionCosechaCabeceraDto> listaCosecha = new ArrayList<ProyeccionCosechaCabeceraDto>();
            ProyeccionCosechaCabeceraDto columnas = new ProyeccionCosechaCabeceraDto();

            PdfPTable table =null;
            if (resultProyCosecha!=null && resultProyCosecha.getSuccess()) {
                listaCosecha = (List<ProyeccionCosechaCabeceraDto>) resultProyCosecha.getData();

                if (listaCosecha!=null && !listaCosecha.isEmpty()) {
                    columnas = listaCosecha.get(0);
                }
            }

            if (columnas!=null && columnas.getDetalle()!=null && !columnas.getDetalle().isEmpty()) {


                table = new PdfPTable(2+columnas.getDetalle().size());


                table.setWidthPercentage(95);

                setearRowsColspanStatic("Clase diamétrica", 2,1, table);
                setearRowsColspanStatic("N°/Arb/ha",2, 1, table);
                setearRowsColspanStatic("Cosechas",1, columnas.getDetalle().size(), table);

                for (ProyeccionCosechaDetalleDto x : columnas.getDetalle()) {
                    setearRowsColspanStatic("Año "+x.getAnio(), 1, 1, table);
                }


                for (ProyeccionCosechaCabeceraDto x : listaCosecha) {
                    if(x.getClaseDiametrica()!=null && !x.getClaseDiametrica().equals("")){
                        setearBodyData(x.getClaseDiametrica() == null ? "" : x.getClaseDiametrica(), 1, table);
                        setearBodyData(x.getNHa() == null ? "" : convertBigDecimalToFourDecimals(x.getNHa()), 1, table);
                        for (ProyeccionCosechaDetalleDto e : x.getDetalle()) {
                            setearBodyData(e.getCosecha() == null ? "" : convertBigDecimalToFourDecimals(e.getCosecha()), 1, table);
                        }
                    }
                }

                setearRowsColspanStatic("Árboles a cortar(%)", 1, 2, table);
                for (ProyeccionCosechaDetalleDto x : columnas.getDetalle()) {
                    setearRowsColspanStatic(x.getArbolesCor() == null ? "" : convertBigDecimalToFourDecimals(x.getArbolesCor()), 1, 1, table);
                }

                setearRowsColspanStatic("Árboles semilleros (%)", 1, 2, table);
                for (ProyeccionCosechaDetalleDto x : columnas.getDetalle()) {
                    setearRowsColspanStatic(x.getArbolesSem() == null ? "" : convertBigDecimalToFourDecimals(x.getArbolesSem()), 1, 1, table);
                }


                document.add(table);

            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - proyeccionCosecha "+e.getMessage());
        }



    }

    public PdfPTable especificacionesAprovechamiento(DescargarPGMFDto obj) throws Exception {

        PdfPTable table = new PdfPTable(4);
        try {

            float[] medidaCeldas = { 1.20f, 1.40f, 1.40f, 1.40f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Operaciones", 1, table);
            setearBodyStatic("Método y diseño", 1, table);
            setearBodyStatic("Personal (tipo y número)", 1, table);
            setearBodyStatic("Maquinaria y equipos (tipo y número)", 1, table);

            List<ManejoBosqueEntity> lista = manejoBosqueRepository.ListarManejoBosque(obj.getIdPlanManejo(), "PGMF", "PGMFCFFMMFESA", null, null, null);

            if (lista != null && !lista.isEmpty()) {
                List<ManejoBosqueDetalleEntity> lstEspecSistAprov = lista.get(0).getListManejoBosqueDetalle();

                if (lstEspecSistAprov != null && !lstEspecSistAprov.isEmpty()) {
                    for (ManejoBosqueDetalleEntity element : lstEspecSistAprov) {
                        setearBodyStatic(
                                element.getTratamientoSilvicultural() == null ? "" : element.getTratamientoSilvicultural(),
                                1, table);
                        setearBodyData(element.getMetodoConstruccion() == null ? "" : element.getMetodoConstruccion(), 1,
                                table);
                        setearBodyData(element.getManoObra() == null ? "" : element.getManoObra(), 1, table);
                        setearBodyData(element.getMaquina() == null ? "" : element.getMaquina(), 1, table);
                    }
                }
            }
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - especificacionesAprovechamiento "+e.getMessage());
        }

        return table;
    }

    public void ordenamientoTab4(Document document, DescargarPGMFDto obj) throws Exception {
        // ------DATA-------//

        try {

            List<OrdenamientoProteccionDetalleEntity> list3 = new ArrayList<>();
            List<OrdenamientoProteccionDetalleEntity> list2 = new ArrayList<>();
            List<OrdenamientoProteccionDetalleEntity> listBloquesQuincenales = new ArrayList<>();
            List<OrdenamientoProteccionDetalleEntity> listaParcelaCorta1 = new ArrayList<>();
            List<OrdenamientoProteccionDetalleEntity> listaParcelaCorta2 = new ArrayList<>();
            //List<OrdenamientoProteccionDetalleEntity> listUbicacionMarcador = new ArrayList<>();
            List<VerticeResponse> listUbicacionMarcador = new ArrayList<>();
            List<OrdenamientoProteccionDetalleEntity> listSenalizacion = new ArrayList<>();
            List<OrdenamientoProteccionDetalleEntity> listDemarcacion = new ArrayList<>();
            List<OrdenamientoProteccionDetalleEntity> listVigilancia = new ArrayList<>();

            List<PlanManejoGeometriaDivisionAdmResponse> listTipoBosque = new ArrayList<>();
            List<PlanManejoGeometriaDivisionAdmResponse> listTipoBosqueY = new ArrayList<>();
            List<PlanManejoGeometriaDivisionAdmResponse> listTipoBosqueSo = new ArrayList<>();
            List<PlanManejoDivAdminDto> obtenerDatosPGMFDivAdmin = new ArrayList<>();
            ResultClassEntity data = new ResultClassEntity<>();
            ResultClassEntity resultTipoBosque = new ResultClassEntity<>();
            ResultClassEntity resultTipoBosqueY = new ResultClassEntity<>();
            ResultClassEntity resultTipoBosqueSo = new ResultClassEntity<>();
            ResultEntity categorias = new ResultEntity<>();

            List<PlanManejoGeometriaEntity> objList = new ArrayList<PlanManejoGeometriaEntity>();
            BigDecimal areaTotalUMF = BigDecimal.ZERO;
            try {

                obtenerDatosPGMFDivAdmin =   infoGeneralRepo.obtenerDatosPGMFDivAdmin(obj.getIdPlanManejo());


                OrdenamientoProteccionEntity op = new OrdenamientoProteccionEntity();
                op.setIdPlanManejo(obj.getIdPlanManejo());
                op.setCodTipoOrdenamiento("PGMF");
                categorias = ordenamientoProteccionRepository.ListarOrdenamientoInternoDetalle(op);

                PlanManejoGeometriaTipoBosqueDto pgtb = new PlanManejoGeometriaTipoBosqueDto();
                pgtb.setIdPlanManejo(obj.getIdPlanManejo());
                pgtb.setCodigoTipoGeometria("TPQUIN");
                resultTipoBosque = planManejoGeometriaService.listarTipoBosquePorBQyCatOrden(pgtb);

                resultTipoBosqueY = planManejoGeometriaService.listarTipoBosquePorBQParcelayCatOrden(pgtb);

                pgtb.setCodigoTipoGeometria("TPPARC");
                resultTipoBosqueSo = planManejoGeometriaService.listarTipoBosquePorBQParcelayCatOrden(pgtb);


                PlanManejoGeometriaEntity p = new PlanManejoGeometriaEntity();
                p.setIdPlanManejo(obj.getIdPlanManejo());
                p.setCodigoSeccion("PGMFCFFMOPUMF,PGMFCFFMIBUMF,PGMFCFFMOPUMF");
                p.setCodigoSubSeccion("PGMFCFFMOPUMF,PGMFCFFMIBUMF,PGMFCFFMOPUMFCO");
                data = planManejoGeometriaRepository.listarPlanManejoGeometria(p);


                //ResultClassEntity datosPGMF = infoGeneralRepo.obtenerDatosPGMF(obj.getIdPlanManejo());
                //PlanManejoGeometriaDatosDto planManejoGeometriaDatosDto = (PlanManejoGeometriaDatosDto) datosPGMF.getData();
                //reaTotalUMF = obj.getAreaTotalConcesion();

            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - ordenamientoTab4 listarTipoBosquePorBQoPC"+e.getMessage());
            }


            Boolean mostrarParcelaCorta = false;
            Boolean mostrarPrimeraOpcion = false;

            try {

                if (data!=null && data.getSuccess() ) {
                    objList = (List<PlanManejoGeometriaEntity>) data.getData();

                    objList = objList
                            .stream()
                            .filter(c -> c.getTipoGeometria()!=null && c.getTipoGeometria().equals("TPQUIN"))
                            .collect(Collectors.toList());

                    PlanManejoGeometriaEntity dEntity = objList!=null && !objList.isEmpty() ? objList.get(0) : new PlanManejoGeometriaEntity();

                    if (dEntity.getTipoGeometria()!=null && (dEntity.getTipoGeometria().equals("TPQUIN") ||
                            dEntity.getTipoGeometria().equals("TPPARC") ||
                            dEntity.getTipoGeometria().equals("TPFCORTA") ||
                            dEntity.getTipoGeometria().equals("TPVERTPARC")) ) {
                        mostrarParcelaCorta = true;
                    }

                }

            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - ordenamientoTab4 mostrarParcelaCorta"+e.getMessage());
            }




            Map<Object, List<OrdenamientoProteccionDetalleEntity>> itemsByTeam = new HashMap<Object, List<OrdenamientoProteccionDetalleEntity>>();


            if (categorias != null && categorias.getIsSuccess()) {

                List<OrdenamientoProteccionEntity> listaOrdenamiento = new ArrayList<OrdenamientoProteccionEntity>();
                List<OrdenamientoProteccionEntity> listaOrdenamiento2 = new ArrayList<OrdenamientoProteccionEntity>();
                ResultClassEntity refes = tituloHabilitanteService.encontrarVerticesPorPlanManejo(obj.getIdPlanManejo(), "TPVERUMF");
                if(refes.getSuccess()){
                    listUbicacionMarcador = (List<VerticeResponse>) refes.getData();
                }
                if (categorias.getData()!=null) {
                    listaOrdenamiento2 = categorias.getData();
                    Integer maxId=0;
                    for (OrdenamientoProteccionEntity e : listaOrdenamiento2) {
                        if (maxId<e.getIdOrdenamientoProteccion()) {
                            maxId= e.getIdOrdenamientoProteccion();
                        }
                    }

                    for (OrdenamientoProteccionEntity e : listaOrdenamiento2) {
                        if (e.getIdOrdenamientoProteccion() == maxId) {
                            listaOrdenamiento.add(e);
                        }
                    }
                }

                try {

                    if (listaOrdenamiento!=null && !listaOrdenamiento.isEmpty() && listaOrdenamiento.get(0) !=null
                            && listaOrdenamiento.get(0).getListOrdenamientoProteccionDet()!=null
                            && !listaOrdenamiento.get(0).getListOrdenamientoProteccionDet().isEmpty()) {

                        list3 = listaOrdenamiento.get(0).getListOrdenamientoProteccionDet()
                                .stream()
                                .filter(c -> c.getCodigoTipoOrdenamientoDet()!=null && c.getCodigoTipoOrdenamientoDet().equals("PGMFCFFMOPUMFCO"))
                                .collect(Collectors.toList());

                        if (list3!=null && !list3.isEmpty()) {
                            itemsByTeam = list3.stream().collect(Collectors.groupingBy(item -> item.getCategoria()));
                        }

                        // 4.2.1 DIVISION ADMINISTRATIVA
                        list2 = listaOrdenamiento.get(0)
                                .getListOrdenamientoProteccionDet().stream()
                                .filter(c -> c.getCodigoTipoOrdenamientoDet()!=null && c.getCodigoTipoOrdenamientoDet().equals("PGMFCFFMOPUMFDABBQ")
                                        && c.getCategoria() != null && c.getCategoria().equals("A"))
                                .collect(Collectors.toList());

                        listBloquesQuincenales = listaOrdenamiento.get(0)
                                .getListOrdenamientoProteccionDet().stream()
                                .filter(c -> c.getCodigoTipoOrdenamientoDet()!=null && c.getCodigoTipoOrdenamientoDet().equals("PGMFCFFMOPUMFDABBQ")
                                        && c.getCategoria() != null && c.getCategoria().equals("B"))
                                .collect(Collectors.toList());

                        // 4.2.2 PARCELAS DE CORTA
                        listaParcelaCorta1 = listaOrdenamiento.get(0)
                                .getListOrdenamientoProteccionDet().stream()
                                .filter(c -> c.getCodigoTipoOrdenamientoDet()!=null && c.getCodigoTipoOrdenamientoDet().equals("PGMFCFFMOPUMFDABPC") &&
                                        c.getDescripcion().equals("OPCION1"))
                                .collect(Collectors.toList());
                        listaParcelaCorta1 = calcularAreaTotalParcela(listaParcelaCorta1);

                        System.out.println("ordenamientoTab4 7");
                        listaParcelaCorta2 = listaOrdenamiento.get(0)
                                .getListOrdenamientoProteccionDet().stream()
                                .filter(c -> c.getCodigoTipoOrdenamientoDet()!=null && c.getCodigoTipoOrdenamientoDet().equals("PGMFCFFMOPUMFDABPC") &&
                                        c.getDescripcion().equals("OPCION2"))
                                .collect(Collectors.toList());
                        listaParcelaCorta2 = calcularAreaTotalParcela(listaParcelaCorta2);

                        // 4.3 PROTECCION Y VIGILANCIA
                        // 4.3.1
//                        listUbicacionMarcador = listaOrdenamiento.get(0)
//                                .getListOrdenamientoProteccionDet().stream()
//                                .filter(c -> c.getCodigoTipoOrdenamientoDet()!=null && c.getCodigoTipoOrdenamientoDet().equals("PGMFCFFMOPUMFPVUMV"))
//                                .collect(Collectors.toList());

                        // 4.3.2
                        listSenalizacion = listaOrdenamiento.get(0)
                                .getListOrdenamientoProteccionDet().stream()
                                .filter(c -> c.getCodigoTipoOrdenamientoDet()!=null && c.getCodigoTipoOrdenamientoDet().equals("PGMFCFFMOPUMFPVS"))
                                .collect(Collectors.toList());

                        // 4.3.3
                        listDemarcacion = listaOrdenamiento.get(0)
                                .getListOrdenamientoProteccionDet().stream()
                                .filter(c -> c.getCodigoTipoOrdenamientoDet()!=null && c.getCodigoTipoOrdenamientoDet().equals("PGMFCFFMOPUMFPVDML"))
                                .collect(Collectors.toList());
                        System.out.println("ordenamientoTab4 8");
                        // 4.3.4
                        listVigilancia = listaOrdenamiento.get(0)
                                .getListOrdenamientoProteccionDet().stream()
                                .filter(c -> c.getCodigoTipoOrdenamientoDet()!=null && c.getCodigoTipoOrdenamientoDet().equals("PGMFCFFMOPUMFPVVUMF"))
                                .collect(Collectors.toList());
                        System.out.println(listVigilancia);
                    }

                } catch (Exception e) {
                    log.error("ArchivoPGMFServiceImpl - ordenamientoTab4   DIVISION ADMINISTRATIVA"+e.getMessage());
                }




            }

            try {

                if(resultTipoBosque!=null && resultTipoBosque.getData()!=null){
                    listTipoBosque = (List<PlanManejoGeometriaDivisionAdmResponse>) resultTipoBosque.getData();


                    try {
                        Collections.sort(listTipoBosque, new Comparator<PlanManejoGeometriaDivisionAdmResponse>() {
                            @Override
                            public int compare(PlanManejoGeometriaDivisionAdmResponse pc1, PlanManejoGeometriaDivisionAdmResponse pc2) {

                                String numbersOnly = pc1.getNombre().replaceAll("[^0-9]", "");
                                String numbersOnly2 = pc2.getNombre().replaceAll("[^0-9]", "");
                                int num1 = Integer.parseInt(numbersOnly);
                                int num2 = Integer.parseInt(numbersOnly2);

                                return Integer.compare(num1, num2);
                            }
                        });
                    } catch (Exception e) {
                        System.out.println(e);
                    }
                }

                if(resultTipoBosqueY!=null && resultTipoBosqueY.getData()!=null){

                    listTipoBosqueY = (List<PlanManejoGeometriaDivisionAdmResponse>) resultTipoBosqueY.getData();
                    if (listTipoBosqueY!=null && !listTipoBosqueY.isEmpty()) {
                        mostrarPrimeraOpcion = true;
                    }
                }

                if(resultTipoBosqueSo!=null && resultTipoBosqueSo.getData()!=null){
                    listTipoBosqueSo = (List<PlanManejoGeometriaDivisionAdmResponse>) resultTipoBosqueSo.getData();
                }

            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - ordenamientoTab4   listTipoBosqueSo"+e.getMessage());
            }


            InformacionGeneralDto info = new InformacionGeneralDto();
            try {


                List<InformacionGeneralDto> listInfo = new ArrayList<>();

                InformacionGeneralDtoInput o = new InformacionGeneralDtoInput();
                o.setIdPlanManejo(obj.getIdPlanManejo());

                ResultClassEntity result = infoGeneralRepo.listarInformacionGeneral(o);

                if (result != null && result.getSuccess() && result.getData() != null) {
                    listInfo = (List<InformacionGeneralDto>)result.getData();
                    if(listInfo!=null && !listInfo.isEmpty()){
                        info = listInfo.get(0);
                    }
                }

            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - ordenamientoTab4   listarInformacionGeneral"+e.getMessage());
            }


            PdfPTable table = new PdfPTable(3);

            try {
                // ----------------//

                table = new PdfPTable(3);
                float[] medidaCeldas = { 1.8f, 0.60f, 0.60f };
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);

                setearBodyStatic("Denominación o Espacios", 1, table);
                setearBodyStatic("Superficie Aproximada (ha)", 1, table);
                setearBodyStatic("%", 1, table);

                Double totalSuperficie = 0.0, totalPorc=0.0;

                BigDecimal totalAreaHa = BigDecimal.ZERO;

                for (Map.Entry<Object, List<OrdenamientoProteccionDetalleEntity>> entry : itemsByTeam.entrySet()) {
                    totalAreaHa = totalAreaHa.add(calcularAreaTotalOrdenamientoProteccion(entry.getValue()));
                }

                for (Map.Entry<Object, List<OrdenamientoProteccionDetalleEntity>> entry : itemsByTeam.entrySet()) {
                    setearBodyStatic(entry.getKey().toString(), 3, table);

                    BigDecimal porc = BigDecimal.ZERO;
                    for (OrdenamientoProteccionDetalleEntity f : entry.getValue()) {

                        porc = calcularAreaUnidadFisiografica(totalAreaHa, f.getAreaHA());
                        setearBodyData(f.getActividad()  == null ? "" : f.getActividad(), 1, table);
                        setearBodyData(f.getAreaHA() == null ? "" : convertBigDecimalToFourDecimalsSm(f.getAreaHA()), 1, table);
                        setearBodyData(convertBigDecimalToTwoDecimals(porc), 1, table);

                        totalSuperficie += f.getAreaHA()==null ? 0.00 : f.getAreaHA().doubleValue();
                        totalPorc += porc==null ? 0.00 : porc.doubleValue();
                    }
                }

                setearRowsColspanStatic("TOTAL", 1, 1, table);
                setearBodyStatic(convertDoubleToFourDecimalsSm(totalSuperficie), 1, table);
                setearBodyStatic(convertDoubleToTwoDecimals(100.00), 1, table);



                document.add(table);
                ampliarAnexo4SinRpta(document, obj, "PGMFCFFMOPUMFCO");

            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - ordenamientoTab4   4.1"+e.getMessage());
            }




            // -------------------------------------------------------------


            Paragraph preface = new Paragraph();

            createSubTitulo(document, "4.2", "División administrativa del bosque");

            try {

                table = new PdfPTable(2);
                float[] medidaCeldas23 = { 1.0f, 0.40f};
                try {
                    table.setWidths(medidaCeldas23);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);
                table.setHeaderRows(1);

                setearBodyStatic("Tipo de División Administrativa", 1, table);
                setearBodyStatic("Área(ha)", 1, table);
                BigDecimal sumaA = BigDecimal.ZERO;
                if (obtenerDatosPGMFDivAdmin!=null && !obtenerDatosPGMFDivAdmin.isEmpty()) {
                    //areaTotalUMF = obtenerDatosPGMFDivAdmin.get(0).getArea();
                    for (PlanManejoDivAdminDto e : obtenerDatosPGMFDivAdmin) {
                        setearBodyData(e.getTipo() == null ? "" : e.getTipo(), 1, table);
                        setearBodyData(convertBigDecimalToFourDecimalsSm(e.getArea()), 1, table);
                        sumaA= sumaA.add(e.getArea()==null ? BigDecimal.ZERO : e.getArea());
                    }
                }

                setearBodyStatic("Total", 1, table);
                setearBodyStatic(convertBigDecimalToFourDecimalsSm(sumaA), 1, table);

                document.add(table);
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);

            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - ordenamientoTab4   4.2 "+e.getMessage());
            }

            Double sumaArea=0.0;
            Double sumaAreaPorc=0.0;
            Double sumaAreaTotal=0.0;
            Double totalBosque=0.0;
            Double totalPorcBosque=0.0;

            try {


                createSubSubTitulo(document, "4.2.1", "Bloques quinquenales (opcional)");

                if (list2!=null && !list2.isEmpty()) {
                    table = new PdfPTable(3);
                    float[] medidaCeldas2 = { 1.20f, 0.20f, 1.60f };
                    try {
                        table.setWidths(medidaCeldas2);
                    } catch (DocumentException e) {
                    }
                    table.setWidthPercentage(95);

                    setearBodyDataSborder("Número: ", 1, 1, table);
                    setearBodyData(list2.size() == 0 || list2.get(0).getDescripcion() == null ? "" : list2.get(0).getDescripcion(),
                            1, table);
                    setearBodyDataSborder(" ", 1, 1, table);
                    setearBodyDataSborder(" ", 1, 3, table);
                    setearBodyDataSborder("Periodo de aprovechamiento (años): ", 1, 1, table);
                    setearBodyData(list2.size() == 0 || list2.get(0).getObservacion() == null ? "" : list2.get(0).getObservacion(),
                            1, table);
                    setearBodyDataSborder(" ", 1, 1, table);

                    document.add(table);
                }



                if (listTipoBosque!=null && !listTipoBosque.isEmpty()) {

                    preface = new Paragraph();
                    addEmptyLine(preface, 1);
                    preface.add(new Paragraph("     Área forestal productiva (AFP) en los bloques quinquenales (opcional)",
                            subTituloTabla));
                    addEmptyLine(preface, 1);
                    document.add(preface);

                    table = new PdfPTable(4);
                    float[] medidaCeldas3 = { 0.50f, 1.50f, 0.50f, 0.50f };
                    try {
                        table.setWidths(medidaCeldas3);
                    } catch (DocumentException e) {
                    }
                    table.setWidthPercentage(95);

                    setearRowsColspanStatic("Bloque", 2, 1, table);
                    setearRowsColspanStatic("Tipo de Bosque", 2, 1, table);
                    setearRowsColspanStatic("AFP", 1, 2, table);
                    setearBodyStatic("Ha", 1, table);
                    setearBodyStatic("%", 1, table);

                    Double sumaTotalHa=0.00;
                    Double sumaTotalHaPorc=0.00;

                    sumaTotalHa = sumaAreaPorcentajeBosque2(listTipoBosque);



                    for (PlanManejoGeometriaDivisionAdmResponse e : listTipoBosque) {



                        Map<Object, List<TipoBosqueEntity>> itemsByTeam2 = new HashMap<Object, List<TipoBosqueEntity>>();
                        itemsByTeam2 = e.getTipoBosque().stream().collect(Collectors.groupingBy(item -> item.getDescripcion()));

                        setearRowsColspanData(e.getNombre() == null ? "" : e.getNombre(), (e.getNombre() == null ? 0 : itemsByTeam2.entrySet().size()), 1, table);

                        for (Map.Entry<Object, List<TipoBosqueEntity>> entry : itemsByTeam2.entrySet()) {

                            setearRowsColspanData(entry.getKey().toString(),  1, 1, table);
                            Double sumaTipoBosque = 0.00;
                            for (TipoBosqueEntity y : entry.getValue()) {
                                sumaTipoBosque+= (y.getArea()/10000);
                            }
                            sumaAreaPorc = obtenerPorcentaje(sumaTipoBosque, sumaTotalHa);

                            setearRowsColspanDataRight(convertDoubleToFourDecimalsSm(sumaTipoBosque), 1, 1, table);
                            setearRowsColspanDataRight(convertDoubleToTwoDecimals(sumaAreaPorc), 1 , 1, table);

                        }

                    }

                    Double totalPorcentajeQuinquenal = sumaTotalHa*100.00/areaTotalUMF.doubleValue();
                    Double totalAreaNoProductiva = areaTotalUMF.doubleValue()-sumaTotalHa;
                    Double porcentajeAreaNoProductiva = obtenerPorcentaje(totalAreaNoProductiva, areaTotalUMF.doubleValue());

                    setearRowsColspanStatic("Total", 3, 1, table);

                    setearRowsColspanStatic("Total AFP de los Bosques", 1, 1, table);
                    setearRowsColspanStaticRight(convertDoubleToFourDecimalsSm(sumaTotalHa), 1, 1, table);
                    setearRowsColspanStaticRight(convertDoubleToTwoDecimals(totalPorcentajeQuinquenal), 1, 1, table);

                    setearRowsColspanStatic("Total áreas no productivas", 1, 1, table);
                    setearRowsColspanStaticRight(convertDoubleToFourDecimalsSm(totalAreaNoProductiva), 1, 1, table);
                    setearRowsColspanStaticRight(convertDoubleToTwoDecimals(porcentajeAreaNoProductiva), 1, 1, table);

                    setearRowsColspanStatic("Área total de la concesión", 1, 1, table);
                    setearRowsColspanStaticRight(convertBigDecimalToFourDecimalsSm(areaTotalUMF), 1, 1, table);
                    setearRowsColspanStaticRight("100.00", 1, 1, table);

                    document.add(table);
                    ampliarAnexo4SinRpta(document, obj, "PGMFCFFMOPUMFDABBQ");
                }


            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - ordenamientoTab4   4.2.1 "+e.getMessage());
            }


            try {

                createSubSubTitulo(document, "4.2.2", "Área forestal productiva (AFP) en las PC por cada bloque quinquenal (primera opción) y/o parcelas de corta establecidas indistintamente en el área de la UMF (segunda opción)");


                if (mostrarPrimeraOpcion) {

                    Collections.sort(listTipoBosqueY, Comparator.comparing(PlanManejoGeometriaDivisionAdmResponse::getNombre));

                    for (PlanManejoGeometriaDivisionAdmResponse e : listTipoBosqueY) {

                        if (e.getParcela()!=null && !e.getParcela().isEmpty()) {
                            Double sumaTotal=0.0;
                            Double sumaTotalPorc=0.0;

                            preface.add(new Paragraph("         "+e.getNombre(), subTituloTabla));
                            addEmptyLine(preface, 1);
                            document.add(preface);

                            float[] medidaCeldas5 = {  1.50f, 0.50f, 0.50f, 0.50f};
                            table = new PdfPTable(4);
                            table.setWidths(medidaCeldas5);
                            table.setWidthPercentage(95);

                            /*  setearRowsColspanStatic("Bloque", 2, 1, table); */
                            setearRowsColspanStatic("PC", 2, 1, table);
                            setearRowsColspanStatic("Tipo de Bosque", 2, 1, table);
                            setearRowsColspanStatic("AFP", 1, 2, table);
                            setearBodyStatic("Ha", 1, table);
                            setearBodyStatic("%", 1, table);


                            sumaAreaTotal=sumaAreaPorcentajeParcela(e.getParcela());



                            for (ParcelaCorteDto x : e.getParcela()) {

                                Map<Object, List<TipoBosqueEntity>> itemsByTipoBosques = new HashMap<Object, List<TipoBosqueEntity>>();
                                itemsByTipoBosques = x.getTipoBosques().stream().collect(Collectors.groupingBy(item -> item.getDescripcion()));

                                setearRowsColspanData(x.getDescripcion() == null ? "" : x.getDescripcion(), itemsByTipoBosques.entrySet().size() , 1, table);

                                for (Map.Entry<Object, List<TipoBosqueEntity>> entry : itemsByTipoBosques.entrySet()) {

                                    Double area = 0.00;

                                    for (TipoBosqueEntity y : entry.getValue()) {
                                        area += (y.getArea()/10000);

                                    }
                                    setearRowsColspanData(entry.getKey().toString(), 1, 1, table);
                                    Double porc = obtenerPorcentaje(area, sumaAreaTotal);
                                    setearBodyData(convertDoubleToFourDecimalsSm(area), 1, table);
                                    setearBodyData(convertDoubleToTwoDecimals(porc), 1, table);
                                    sumaTotal+=area;
                                }

                            }

                            setearRowsColspanStatic("Total", 1, 2, table);
                            setearBodyData(convertDoubleToFourDecimalsSm(sumaTotal), 1,  table);
                            setearBodyData("100.00", 1, table);
                            document.add(table);

                            preface = new Paragraph();
                            addEmptyLine(preface, 1);
                            document.add(preface);
                        }
                    }
                }
                else{
                    if(listTipoBosqueSo!=null && !listTipoBosqueSo.isEmpty()){

                        try {
                            Collections.sort(listTipoBosqueSo, new Comparator<PlanManejoGeometriaDivisionAdmResponse>() {
                                @Override
                                public int compare(PlanManejoGeometriaDivisionAdmResponse pc1, PlanManejoGeometriaDivisionAdmResponse pc2) {

                                    String numbersOnly = pc1.getNombre().replaceAll("[^0-9]", "");
                                    String numbersOnly2 = pc2.getNombre().replaceAll("[^0-9]", "");
                                    int num1 = Integer.parseInt(numbersOnly);
                                    int num2 = Integer.parseInt(numbersOnly2);

                                    return Integer.compare(num1, num2);
                                }
                            });
                        } catch (Exception e) {

                        }



                        preface = new Paragraph();
                        addEmptyLine(preface, 1);
                        preface.add(new Paragraph("     Segunda Opción", subTituloTabla));
                        addEmptyLine(preface, 1);
                        document.add(preface);

                        float[] medidaCeldas3 = { 0.50f, 1.50f, 0.50f, 0.50f };

                        table = new PdfPTable(4);
                        table.setWidths(medidaCeldas3);
                        table.setWidthPercentage(95);

                        setearRowsColspanStatic("PC", 2, 1, table);
                        setearRowsColspanStatic("Tipo de Bosque", 2, 1, table);
                        setearRowsColspanStatic("AFP", 1, 2, table);
                        setearBodyStatic("Ha", 1, table);
                        setearBodyStatic("%", 1, table);

                        sumaArea=0.0;
                        sumaAreaTotal= sumaAreaPorcentajeBosque(listTipoBosqueSo);

                        Double sumaTotalPorc=0.00;
                        for (PlanManejoGeometriaDivisionAdmResponse e : listTipoBosqueSo) {

                            List<TipoBosqueEntity>  listaB = new ArrayList<>();
                            if (e.getTipoBosque() != null && !e.getTipoBosque().isEmpty()) {
                                listaB =  e.getTipoBosque().stream()
                                        .filter(c -> c.getArea()!=null && c.getArea()>0.00)
                                        .collect(Collectors.toList());
                            }


                            setearRowsColspanData(e.getNombre() == null ? "" : e.getNombre(), (listaB != null && !listaB.isEmpty() ? listaB.size():1), 1, table);

                            if (listaB != null && !listaB.isEmpty()) {

                                for (TipoBosqueEntity x : listaB) {
                                    Double porc= obtenerPorcentaje(x.getArea(), sumaAreaTotal);
                                    sumaTotalPorc+=porc;

                                    setearRowsColspanData(x.getDescripcion()!=null ? x.getDescripcion():"", 1, 1, table);
                                    setearBodyData(convertDoubleToFourDecimals(x.getArea()), 1, table);
                                    setearBodyData(convertDoubleToTwoDecimals(porc), 1, table);
                                }
                            }else{
                                setearRowsColspanData("", 1, 1, table);
                                setearBodyData("", 1, table);
                                setearBodyData("", 1, table);
                            }

                        }
                        sumaTotalPorc = sumaTotalPorc>99.00 ? 100.00 : sumaTotalPorc;
                        setearRowsColspanData("Total UMF", 1, 2, table);
                        setearBodyData( convertDoubleToFourDecimalsSm(sumaAreaTotal), 1, table);
                        setearBodyData( convertDoubleToTwoDecimals(sumaTotalPorc), 1, table);

                        document.add(table);
                    }
                }

                ampliarAnexo4SinRpta(document, obj, "PGMFCFFMOPUMFDABPC");

            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - ordenamientoTab4   4.2.2 "+e.getMessage());
            }



            createSubSubTitulo(document, "4.2.3", "Frentes de corta:");
/*             preface = new Paragraph();        
            preface.add(new Paragraph(
                    "Se debe señalar si el aprovechamiento se realiza en más de un frente de corta de la UMF. Los frentes de corta deben delimitarse en el Mapa 3 del Anexo 1 y proponerse respetando el principio de sostenibilidad del ciclo de corta. ",
                    subTituloTabla)); */
            createSubSubTitulo(document, "", "Se debe señalar si el aprovechamiento se realiza en más de un frente de corta de la UMF. Los frentes de corta deben delimitarse en el Mapa 3 del Anexo 1 y proponerse respetando el principio de sostenibilidad del ciclo de corta.");

            createSubTitulo(document, "4.3", "Protección y vigilancia:");
            createSubSubTitulo(document, "4.3.1", "Ubicación y marcado de vértices:");

            table = new PdfPTable(6);
            table.setWidthPercentage(95);

            setearBodyStatic("Vértice", 1, table);
            setearBodyStatic("Este", 1, table);
            setearBodyStatic("Norte", 1, table);
            setearBodyStatic("Zona UTM", 1, table);
            setearBodyStatic("Material", 1, table);
            setearBodyStatic("Observación", 1, table);

            Integer rowIndex = 1;
            for (VerticeResponse e : listUbicacionMarcador) {
                if (e.getVertices() != null && !e.getVertices().isEmpty()) {
                    ArrayList<Double> coordinatesGeoDto = obtenerCoordinatesDesdeProperties(e);
                    Map<String, Object> vertex = (Map<String, Object>) e.getVertices().get(0);
                    if (vertex.containsKey("properties")) {
                        Map<String, Object> properties = (Map<String, Object>) vertex.get("properties");
                        String zontUTM = "";
                        int srid = (int) properties.get("srid");
                        if (srid == 32717) {
                            zontUTM = "17S";
                        } else if (srid == 32718) {
                            zontUTM = "18S";
                        } else if (srid == 32719) {
                            zontUTM = "19S";
                        } else {
                            zontUTM = "Sin Zona";
                        }

                        setearBodyData(rowIndex.toString(), 1, table);
                        setearBodyData(coordinatesGeoDto.get(0) == null ? "" : convertBigDecimalToFourDecimals(BigDecimal.valueOf(coordinatesGeoDto.get(0))), 1, table);
                        setearBodyData(coordinatesGeoDto.get(1) == null ? "" : convertBigDecimalToFourDecimals(BigDecimal.valueOf(coordinatesGeoDto.get(1))), 1, table);
                        setearBodyData(zontUTM, 1, table);
                        setearBodyData(properties.get("descripcion") == null ? "" : properties.get("descripcion").toString(), 1, table);
                        setearBodyData(properties.get("observacion") == null ? "" : properties.get("observacion").toString(), 1, table);
                    }
                    rowIndex++;
                }
            }

            document.add(table);
            createSubSubTitulo(document, "4.3.2", "Señalización");

            table = new PdfPTable(6);
            table.setWidthPercentage(95);

            setearBodyStatic("Lugar", 1, table);
            setearBodyStatic("Este", 1, table);
            setearBodyStatic("Norte", 1, table);
            setearBodyStatic("Zona UTM", 1, table);
            setearBodyStatic("Material", 1, table);
            setearBodyStatic("Observación", 1, table);

            for (OrdenamientoProteccionDetalleEntity e : listSenalizacion) {
                setearBodyData(e.getVerticeBloque() == null ? "" : e.getVerticeBloque(), 1, table);
                setearBodyData(e.getCoordenadaEste() == null ? "" : convertBigDecimalToFourDecimals(e.getCoordenadaEste()), 1, table);
                setearBodyData(e.getCoordenadaNorte() == null ? "" : convertBigDecimalToFourDecimals(e.getCoordenadaNorte()), 1, table);
                setearBodyData(e.getZonaUTM() == null ? "" : e.getZonaUTM().toString(), 1, table);
                setearBodyData(e.getDescripcion() == null ? "" : e.getDescripcion(), 1, table);
                setearBodyData(e.getObservacion() == null ? "" : e.getObservacion(), 1, table);
            }

            document.add(table);

            createSubSubTitulo(document, "4.3.3", "Demarcación y mantenimiento de linderos");

            table = new PdfPTable(3);
            table.setWidthPercentage(95);

            setearBodyStatic("Sector del lindero", 1, table);
            setearBodyStatic("Riesgo identificado", 1, table);
            setearBodyStatic("Longitud del lindero a marcar y mantener(km)", 1, table);

            for (OrdenamientoProteccionDetalleEntity e : listDemarcacion) {
                setearBodyData(e.getActividad() == null ? "" : e.getActividad(), 1, table);
                setearBodyData(e.getDescripcion() == null ? "" : e.getDescripcion(), 1, table);
                setearBodyData(e.getObservacion() == null ? "" : e.getObservacion(), 1, table);
            }

            document.add(table);

            createSubSubTitulo(document, "4.3.4", "Vigilancia de la UMF");

            table = new PdfPTable(3);
            table.setWidthPercentage(95);

            setearBodyStatic("Identificación de riesgos y vulnerabilidad", 1, table);
            setearBodyStatic("Actividades de vigilancia", 1, table);
            setearBodyStatic("Infraestructura y personal requerido", 1, table);

            for (OrdenamientoProteccionDetalleEntity e : listVigilancia) {
                setearBodyData(e.getActividad() == null ? "" : e.getActividad(), 1, table);
                setearBodyData(e.getDescripcion() == null ? "" : e.getDescripcion(), 1, table);
                setearBodyData(e.getObservacion() == null ? "" : e.getObservacion(), 1, table);
            }

            document.add(table);

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - ordenamientoTab4 "+e.getMessage());
            e.printStackTrace();
        }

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

    public void potencialProduccionTab5(Document document, DescargarPGMFDto obj) throws Exception {
        try {

            // ------DATA-------//
            PotencialProduccionForestalEntity tab1 = new PotencialProduccionForestalEntity();
            PotencialProduccionForestalEntity tab2 = new PotencialProduccionForestalEntity();

            List<PotencialProduccionForestalEntity> listaProduccionForestal = potencialProduccionForestalRepository
                    .ListarPotencialProducForestal(obj.getIdPlanManejo(), "PGMF", null, null);

            List<PotencialProduccionForestalEntity> respProdTab1 = listaProduccionForestal.stream()
                    .filter(c -> c.getCodigoSubTipoPotencialProdForestal().equals("PGMFCFFMPPRFMCIFPM"))
                    .collect(Collectors.toList());

            List<PotencialProduccionForestalEntity> respProdTab2 = listaProduccionForestal.stream()
                    .filter(c -> c.getCodigoSubTipoPotencialProdForestal().equals("PGMFCFFMPPRFMCIFRF"))
                    .collect(Collectors.toList());

            List<PotencialProduccionForestalEntity> respProdTab5p4 = listaProduccionForestal.stream()
                    .filter(c -> c.getCodigoSubTipoPotencialProdForestal().equals("PGMFCFFMPPRFMPPRFFS"))
                    .collect(Collectors.toList());



            if (respProdTab1 != null && !respProdTab1.isEmpty()) {
                for (PotencialProduccionForestalEntity e : respProdTab1) {
                    tab1 = e;
                }
            }

            if (respProdTab2 != null && !respProdTab2.isEmpty()) {
                for (PotencialProduccionForestalEntity e : respProdTab2) {
                    tab2 = e;
                }
            }

            Map<Object, List<PotencialProduccionForestalDto>> itemsByTeam = new HashMap<Object, List<PotencialProduccionForestalDto>>();

            if (respProdTab5p4!=null && !respProdTab5p4.isEmpty()) {
                List<PotencialProduccionForestalDto> listaDetRespProdtab5p4 = respProdTab5p4.get(0).getListPotencialProduccion();
                itemsByTeam = listaDetRespProdtab5p4.stream().collect(Collectors.groupingBy(item -> item.getIdEspecie()));
            }





            List<PotencialProduccionForestalEntity> listaProduccionTab3 = new ArrayList<>();
            PotencialProduccionForestalEntity prodTab3 = new PotencialProduccionForestalEntity();

            List<ResultadosEspeciesMuestreoDto> resForEsp = censoForestalRepository
                    .ResultadosEspecieMuestreo(obj.getIdPlanManejo(), "PGMF", null);

            List<PotencialProduccionForestalEntity> resProTab3 = listaProduccionForestal.stream()
                    .filter(c -> c.getCodigoSubTipoPotencialProdForestal().equals("PGMFCFFMPPRFMRPMB"))
                    .collect(Collectors.toList());

            if (resProTab3 != null && !resProTab3.isEmpty()) {
                if (resProTab3 != null && !resProTab3.isEmpty() && resProTab3.get(0) != null) {
                    listaProduccionTab3 = resProTab3;
                    prodTab3 = listaProduccionTab3.get(0);
                }

            }

            /*obtener listado 5.2 */
            ResultEntity resultEspeciesAbun = null;
            ResultEntity resultPotencialMad = null;
            ResumenPotencialMaderableDTO resumenPotencialMaderable = new ResumenPotencialMaderableDTO();
            ResumenEspeciesAbundantesDTO resumenEspeciesAbundantesDTO = new ResumenEspeciesAbundantesDTO();
            try {
                resultPotencialMad = inventarioCensoForestalDetalleService.resultadosPotencialMaderable(obj.getIdPlanManejo(), "");
                resultEspeciesAbun = inventarioCensoForestalDetalleService.resultadosEspeciesAbundantes(obj.getIdPlanManejo(),"P");

            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - potencialProduccionTab5 - resultadosPotencialMaderable"+e.getMessage());
                e.printStackTrace();
            }

            if (resultPotencialMad!=null && resultPotencialMad.getIsSuccess()) {
                resumenPotencialMaderable = (ResumenPotencialMaderableDTO) resultPotencialMad.getItem();
            }

            if (resultEspeciesAbun!=null && resultEspeciesAbun.getIsSuccess()) {
                resumenEspeciesAbundantesDTO = (ResumenEspeciesAbundantesDTO) resultEspeciesAbun.getItem();
            }


            //List<ResultadosEspeciesMuestreoDto> lista53 = new ArrayList<>();

            ResultEntity resFus = inventarioCensoForestalDetalleService.resultadosFustalMaderable(obj.getIdPlanManejo(), "");
            ResumenPotencialMaderableDTO resumenPotencialMaderableFus = new ResumenPotencialMaderableDTO();

            if (resFus != null && resFus.getIsSuccess()) {
                resumenPotencialMaderableFus = (ResumenPotencialMaderableDTO)resFus.getItem();

            }

            ResultEntity reseEspAbu = inventarioCensoForestalDetalleService.resultadosEspeciesAbundantes(obj.getIdPlanManejo(), "F");
            ResumenEspeciesAbundantesDTO resumenEspeciesAbundantes = new ResumenEspeciesAbundantesDTO();


            if (reseEspAbu != null && reseEspAbu.getIsSuccess()) {
                resumenEspeciesAbundantes = (ResumenEspeciesAbundantesDTO)reseEspAbu.getItem();
            }

//            List<AprovechamientoRFNMDto> listaPotencialProduccion = censoForestalRepository
//                    .ResultadosAprovechamientoRFNM(obj.getIdPlanManejo(), "PGMF");

            // ----------------//

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(95);

            setearBodyStatic("Diseño", 1, table);
            setearRowsColspanData(tab1.getDisenio() == null ? "" : tab1.getDisenio(), 1, 3, table);
            setearBodyStatic("Diámetro mínimo de inventario (cm)", 1, table);
            setearBodyData(
                    tab1.getDiametroMinimoInventariadaCM() == null ? "" : convertDoubleNoDecimals(tab1.getDiametroMinimoInventariadaCM()),
                    1, table);
            setearBodyStatic("Intensidad de muestreo (%)", 1, table);
            setearBodyData(
                    tab1.getIntensidadMuestreoPorcentaje() == null ? "" : convertDoubleToTwoDecimals(tab1.getIntensidadMuestreoPorcentaje()),
                    1, table);
            setearBodyStatic("Tamaño de parcela (ha)", 1, table);
            setearBodyData(tab1.getTamanioParcela() == null ? "" : convertDoubleToFourDecimals(tab1.getTamanioParcela()), 1, table);
            setearBodyStatic("Distancia entre parcelas (km)", 1, table);
            setearBodyData(tab1.getDistanciaParcela() == null ? "" : convertDoubleToTwoDecimals(tab1.getDistanciaParcela()), 1, table);
            setearBodyStatic("N° Unidades de muestreo", 1, table);
            setearBodyData(tab1.getNroParcela() == null ? "" : tab1.getNroParcela().toString(), 1, table);
            setearBodyStatic("Area total inventariada (ha)", 1, table);
            setearBodyData(tab1.getTotalAreaInventariada() == null ? "" : convertDoubleToFourDecimals(tab1.getTotalAreaInventariada()), 1,
                    table);
            setearBodyStatic("Método de muestreo:", 1, table);
            setearRowsColspanData(tab1.getMetodoMuestreo() == null ? "" : tab1.getMetodoMuestreo(), 1, 3, table);

            document.add(table);

            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("        5.1.2  Regeneración de fustales ", subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface);

            table = new PdfPTable(4);
            table.setWidthPercentage(95);

            setearBodyStatic("Diseño", 1, table);
            setearRowsColspanData(tab2.getDisenio() == null ? "" : tab2.getDisenio(), 1, 3, table);
            setearBodyStatic("Rango diamétrico (cm):", 1, table);
            setearBodyData(tab2.getRangoDiametroCM() == null ? "" : tab2.getRangoDiametroCM().toString(), 1, table);
            setearBodyStatic("Intensidad de muestreo (%):", 1, table);
            setearBodyData(
                    tab2.getIntensidadMuestreoPorcentaje() == null ? "" : convertDoubleToFourDecimals(tab2.getIntensidadMuestreoPorcentaje()),
                    1, table);
            setearBodyStatic("Tamaño de parcela (m):", 1, table);
            setearBodyData(tab2.getTamanioParcela() == null ? "" : convertDoubleToFourDecimals(tab2.getTamanioParcela()), 1, table);
            setearBodyStatic("Área muestreada (ha):", 1, table);
            setearBodyData(tab2.getAreaMuestreada() == null ? "" : convertDoubleToFourDecimals(tab2.getAreaMuestreada()), 1, table);

            document.add(table);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMPPRFMCIFRF");

            createSubTitulo(document, "5.2", "Resultados para el potencial maderable");

            table = new PdfPTable(3);

            float[] medidaCeldas = { 1.5f, 0.60f, 0.90f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }

            table.setWidthPercentage(95);

            setearBodyDataSborder("a)	Lista de especies inventariadas:    Ver Anexo2", 1, 3, table);
            setearBodyDataSborder("b)	Error de muestreo (%) sobre el volumen:  ", 1, 1, table);
            setearBodyData(prodTab3.getErrorMuestreo() == null ? "" : convertBigDecimalToFourDecimals(prodTab3.getErrorMuestreo()), 1, table);
            setearBodyDataSborder(" ", 1, 1, table);
            setearBodyDataSborder(
                    "c)	Promedios del número de árboles, (N), el área basal (AB) y el volumen comercial (Vc) por especie y clases diamétricas, por hectárea y total, para cada tipo de bosque diferenciado (Anexo 3)",
                    1, 3, table);
            setearBodyDataSborder(
                    "d)	Resumen de valores promedio, por hectárea y total, para las variables principales, por tipo de bosque:",
                    1, 3, table);
            document.add(table);

            table = new PdfPTable(5);
            table.setWidthPercentage(95);

            setearBodyStatic("Tipo de Bosque", 1, table);
            setearBodyStatic("Especie", 1, table);
            setearBodyStatic("Variable", 1, table);
            setearBodyStatic("Total en el tipo de bosque", 1, table);
            setearBodyStatic("Total por Ha", 1, table);

            Double totalN = 0.0;
            Double totalNHa = 0.00, totalAb = 0.00, totalAbHa = 0.00, totalVp = 0.00, totalVpHa = 0.00;

            if (resumenPotencialMaderable!=null && resumenPotencialMaderable.getPotencialMaderableValoresPromedioList()!=null &&
                    !resumenPotencialMaderable.getPotencialMaderableValoresPromedioList().isEmpty()) {

                for (PotencialMaderableValoresPromedioDTO e : resumenPotencialMaderable.getPotencialMaderableValoresPromedioList()) {

                    Integer rows = e.getPotencialMaderableValoresPromedioDetalleList().size() * 3;

                    setearRowsColspanData(e.getNombreTipoBosque() == null ? "" : e.getNombreTipoBosque(), rows, 1, table);
                    for (PotencialMaderableValoresPromedioDetalleDTO det : e.getPotencialMaderableValoresPromedioDetalleList()) {

                        setearRowsColspanDataLeft(det.getNombreEspecie()== null ? "" : det.getNombreEspecie(), 3, 1, table);

                        setearRowsColspanData("N", 1, 1, table);

                        setearRowsColspanDataRight(convertBigDecimalToThreeDecimalsSm(det.getArbolesTipobosque()), 1, 1,table);
                        totalN += det.getArbolesTipobosque()==null ? 0.00 : det.getArbolesTipobosque().doubleValue();

                        setearRowsColspanDataRight(convertBigDecimalToThreeDecimalsSm(det.getArbolesHa()), 1, 1,table);
                        totalNHa += det.getArbolesHa()==null ? 0.00 : det.getArbolesHa().doubleValue();

                        setearRowsColspanData("AB m2", 1, 1, table);
                        setearRowsColspanDataRight(convertBigDecimalToThreeDecimalsSm(det.getAreabasalTipobosque()), 1, 1,table);
                        totalAb += det.getAreabasalTipobosque()==null ? 0.00 : det.getAreabasalTipobosque().doubleValue();

                        setearRowsColspanDataRight(convertBigDecimalToThreeDecimalsSm(det.getAreabasalHa()), 1, 1,table);
                        totalAbHa += det.getAreabasalHa()==null ? 0.00 : det.getAreabasalHa().doubleValue();

                        setearRowsColspanData("Vp m3", 1, 1, table);
                        setearRowsColspanDataRight(convertBigDecimalToThreeDecimalsSm(det.getVolumenTipobosque()), 1, 1,table);
                        totalVp += det.getVolumenTipobosque()==null ? 0.00 : det.getVolumenTipobosque().doubleValue();

                        setearRowsColspanDataRight(convertBigDecimalToThreeDecimalsSm(det.getVolumenHa()), 1, 1,table);
                        totalVpHa += det.getVolumenHa()==null ? 0.00 : det.getVolumenHa().doubleValue();
                    }
                }

            }


            setearRowsColspanStatic(" ", 3, 1, table);
            setearRowsColspanStatic("TOTAL", 3, 1, table);
            setearBodyStatic("N", 1, table);
            setearBodyStaticRight(convertDoubleToThreeDecimalsSm(totalN), 1, table);
            setearBodyStaticRight(convertDoubleToThreeDecimalsSm(totalNHa), 1, table);
            setearBodyStatic("AB m2", 1, table);
            setearBodyStaticRight(convertDoubleToThreeDecimalsSm(totalAb), 1, table);
            setearBodyStaticRight(convertDoubleToThreeDecimalsSm(totalAbHa), 1, table);
            setearBodyStatic("Vp m3", 1, table);
            setearBodyStaticRight(convertDoubleToThreeDecimalsSm(totalVp), 1, table);
            setearBodyStaticRight(convertDoubleToThreeDecimalsSm(totalVpHa), 1, table);

            document.add(table);
            preface = new Paragraph();
            addEmptyLine(preface,1);
            document.add(preface);


            table = new PdfPTable(1);
            table.setWidthPercentage(90);
            setearBodyDataSborder("e)	Especies más abundantes (N 1/ha, y en porcentaje) en el potencial maderable:", 1, 1,
                    table);
            document.add(table);

            table = new PdfPTable(3);
            table.setWidthPercentage(95);

            float[] medidaCeldas2 = { 2f, 0.50f, 0.50f };
            try {
                table.setWidths(medidaCeldas2);
            } catch (DocumentException e) {
            }

            setearBodyStatic("Especies", 1, table);
            setearBodyStatic("N", 1, table);
            setearBodyStatic("%", 1, table);


            Double totalNe = 0.00, totalPorc = 0.00;

            if (resumenEspeciesAbundantesDTO!=null && resumenEspeciesAbundantesDTO.getInventarioEspeciesAbundantesList()!=null &&
                    !resumenEspeciesAbundantesDTO.getInventarioEspeciesAbundantesList().isEmpty()) {

                for (InventarioEspeciesAbundantesDTO e : resumenEspeciesAbundantesDTO.getInventarioEspeciesAbundantesList()) {
                    setearBodyData(e.getNombreEspecie() == null ? "" : e.getNombreEspecie(), 1, table);
                    setearRowsColspanDataRight(e.getTotalArbolesHa() == null ? "" : convertBigDecimalToFourDecimals(e.getTotalArbolesHa()), 1, 1, table);
                    setearRowsColspanDataRight(e.getPorcentajeArboles() == null ? "" : convertBigDecimalToTwoDecimals(e.getPorcentajeArboles()), 1, 1, table);

                    totalNe += e.getTotalArbolesHa()==null ? 0.00 : e.getTotalArbolesHa().doubleValue();
                    totalPorc += e.getPorcentajeArboles()==null ? 0.00 : e.getPorcentajeArboles().doubleValue();
                }
                setearRowsColspanDataRight("TOTAL", 1, 1, table);
                setearRowsColspanDataRight(convertDoubleToFourDecimals(totalNe), 1, 1, table);
                setearRowsColspanDataRight(convertDoubleToTwoDecimals(totalPorc), 1, 1, table);



            }
            document.add(table);

            createSubTitulo(document, "5.3", "Resultados para los fustales");

            table = new PdfPTable(1);
            table.setWidthPercentage(95);
            setearBodyDataSborder("a)	Lista de especies inventariadas (Anexo 2).", 1, 1, table);
            setearBodyDataSborder(
                    "b)	Promedios de número de árboles, (N), área basal (AB) y volumen por clase diamétrica y especie para cada tipo de bosque diferenciado (Anexo 3).",
                    1, 1, table);
            setearBodyDataSborder(
                    "c)	Resumen de valores promedio, por hectárea y total, para las variables principales, por tipo de bosque:",
                    1, 1, table);
            document.add(table);

            table = new PdfPTable(7);
            table.setWidthPercentage(90);

            setearRowsColspanStatic("Tipo de Bosque", 2, 1, table);
            setearRowsColspanStatic("Especie", 2, 1, table);
            setearRowsColspanStatic("Variable", 2, 1, table);
            setearRowsColspanStatic("DAP(cm)", 1, 2, table);
            setearRowsColspanStatic("Total por Ha", 2, 1, table);
            setearRowsColspanStatic("Total en el Tipo de Bosque", 2, 1, table);
            setearBodyStaticCenter("10 - 15", 1, table);
            setearBodyStaticCenter("15 - 20", 1, table);



            if (resumenPotencialMaderableFus!=null && resumenPotencialMaderableFus.getPotencialMaderableValoresPromedioList()!=null &&
                    !resumenPotencialMaderableFus.getPotencialMaderableValoresPromedioList().isEmpty()) {
                for (PotencialMaderableValoresPromedioDTO e : resumenPotencialMaderableFus.getPotencialMaderableValoresPromedioList()) {

                    if (e.getPotencialMaderableValoresPromedioDetalleList()!=null && !e.getPotencialMaderableValoresPromedioDetalleList().isEmpty()) {
                        int es = e.getPotencialMaderableValoresPromedioDetalleList().size();
                        setearRowsColspanData(e.getNombreTipoBosque(), (es*2), 1, table);

                        for (PotencialMaderableValoresPromedioDetalleDTO y : e.getPotencialMaderableValoresPromedioDetalleList()) {

                            setearRowsColspanDataLeft(y.getNombreEspecie(), 2, 1, table);
                            setearRowsColspanData("N", 1, 1, table);
                            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(y.getN10a15()), 1, 1, table);
                            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(y.getN15a20()), 1, 1, table);
                            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(y.getArbolesHa()), 1, 1, table);
                            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(y.getArbolesTipobosque()), 1, 1, table);

                            setearRowsColspanData("AB m2", 1, 1, table);
                            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(y.getAb10a15()), 1, 1, table);
                            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(y.getAb15a20()), 1, 1, table);
                            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(y.getAreabasalHa()), 1, 1, table);
                            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(y.getAreabasalTipobosque()), 1, 1, table);
                        }
                    }


                }

            }

            setearRowsColspanData("Total", 1, 2, table);
            setearRowsColspanData("N", 1, 1, table);
            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(resumenPotencialMaderableFus.getTotalN10a15()), 1, 1, table);
            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(resumenPotencialMaderableFus.getTotalN15a20()), 1, 1, table);
            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(resumenPotencialMaderableFus.getTotalArbolesHa()), 1, 1, table);
            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(resumenPotencialMaderableFus.getTotalArbolesTipobosque()), 1, 1, table);

            setearRowsColspanData("Total", 1, 2, table);
            setearRowsColspanData("AB m2", 1, 1, table);
            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(resumenPotencialMaderableFus.getTotalAb10a15()), 1, 1, table);
            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(resumenPotencialMaderableFus.getTotalAb15a20()), 1, 1, table);
            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(resumenPotencialMaderableFus.getTotalAreabasalHa()), 1, 1, table);
            setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(resumenPotencialMaderableFus.getTotalAreabasalTipobosque()), 1, 1, table);


            document.add(table);


            preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            table = new PdfPTable(1);
            table.setWidthPercentage(95);
            setearBodyDataSborder("d)	Especies más abundantes (N/ha. y en porcentaje) por grupo comercial (opcional):", 1,
                    1, table);
            document.add(table);

            table = new PdfPTable(3);
            float[] medidaCeldas3 = { 2f, 0.65f, 0.65f};
            try {
                table.setWidths(medidaCeldas3);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Especie", 1, table);
            setearBodyStaticRight("N°", 1, table);
            setearBodyStaticRight("%", 1, table);

            BigDecimal totalArboles = BigDecimal.ZERO;
            if (resumenEspeciesAbundantes!=null && resumenEspeciesAbundantes.getInventarioEspeciesAbundantesList()!=null &&
                    !resumenEspeciesAbundantes.getInventarioEspeciesAbundantesList().isEmpty()) {
                for (InventarioEspeciesAbundantesDTO e : resumenEspeciesAbundantes.getInventarioEspeciesAbundantesList()) {
                    setearRowsColspanDataLeft(e.getNombreEspecie(), 1, 1, table);
                    setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(e.getTotalArbolesHa()), 1, 1, table);
                    setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(e.getPorcentajeArboles()), 1, 1, table);
                    totalArboles = totalArboles.add(e.getTotalArbolesHa()!=null ? e.getTotalArbolesHa() : BigDecimal.ZERO);
                }
                setearRowsColspanData("Total", 1, 1, table);
                setearRowsColspanDataRight(convertBigDecimalToFourDecimalsSm(totalArboles), 1, 1, table);
                setearRowsColspanDataRight(convertBigDecimalToTwoDecimals(new BigDecimal("100")), 1, 1, table);
            }



            document.add(table);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMPPRFMRF");

            createSubTitulo(document, "5.4", "Potencial de producción de recursos forestales no maderables y fauna silvestre (opcional)");

            for (Map.Entry<Object, List<PotencialProduccionForestalDto>> entry : itemsByTeam.entrySet()) {

                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);

                table = new PdfPTable(5);
                float[] medidaCeldas4 = { 0.5f, 0.5f,0.5f,0.5f,0.5f};

                Double totalArea = 0.0,  totalIndHa=0.0, totalVolumen =0.0;
                Integer totalInd = 0;

                try {
                    table.setWidths(medidaCeldas4);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);

                setearBodyStatic("Especie (flora o fauna): " +(entry.getValue()!=null && !entry.getValue().isEmpty() ? entry.getValue().get(0).getEspecie(): "") , 2, table);
                setearBodyStatic("Productos a aprovechar: " +(entry.getValue()!=null && !entry.getValue().isEmpty() ? entry.getValue().get(0).getVariable(): "") , 3, table);
                setearBodyStatic("Sector", 1, table);
                setearBodyStatic("Área (ha)", 1, table);
                setearBodyStatic("Nº total individuos", 1, table);
                setearBodyStatic("Individuos/ha", 1, table);
                setearBodyStatic("Volumen, peso o número aprovechable", 1, table);

                if (entry.getValue()!=null && !entry.getValue().isEmpty()) {

                    for (PotencialProduccionForestalDto e : entry.getValue()) {

                        Double indHa= calcularIndEntreArea(e.getNroIndividuos(), e.getAreaMuestreadaHa());

                        setearBodyData(e.getSector() == null ? "" : e.getSector(), 1, table);
                        setearBodyData(e.getAreaMuestreadaHa() == null ? "" : convertBigDecimalToFourDecimals(e.getAreaMuestreadaHa()), 1, table);
                        setearBodyData(e.getNroIndividuos() == null ? "" : e.getNroIndividuos().toString(), 1, table);
                        setearBodyData(convertDoubleToFourDecimals(indHa), 1, table);
                        setearBodyData(e.getTotalVolumenComercial() == null ? "" : convertBigDecimalToFourDecimals(e.getTotalVolumenComercial()), 1, table);


                        totalArea += e.getAreaMuestreadaHa()==null ? 0.00 : e.getAreaMuestreadaHa().doubleValue();
                        totalInd += e.getNroIndividuos()==null ? 0 : e.getNroIndividuos();
                        totalIndHa += indHa ==null ? 0.00 : indHa;
                        totalVolumen += e.getTotalVolumenComercial()==null ? 0.00 : e.getTotalVolumenComercial().doubleValue();
                    }
                }

                setearRowsColspanStatic("TOTAL", 1, 1, table);
                setearBodyStatic(convertDoubleToFourDecimals(totalArea), 1, table);
                setearBodyStatic(totalInd.toString(), 1, table);
                setearBodyStatic(convertDoubleToFourDecimals(totalIndHa), 1, table);
                setearBodyStatic(convertDoubleToFourDecimals(totalVolumen), 1, table);


                document.add(table);
                ampliarAnexo4SinRpta(document, obj, "PGMFCFFMPPRFMPPRFFS");
            }



        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - potencialProduccionTab5 "+e.getMessage());
            e.printStackTrace();
        }

    }

    public void manejoForestalTab6(Document document, DescargarPGMFDto obj, String token) throws Exception {

        try {

            Paragraph preface = new Paragraph();

            log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL - 6.1");
            createSubTitulo(document, "6.1", "Uso Potencial por Categoría de Ordenamiento");
            createDescripcionSubTitulo(document,"En este cuadro se precisará la información teniendo en cuenta las categorías de ordenamiento señaladas en el acápite 4.1");


            PdfPTable tableUsoPotencial = usoPotencial(obj);
            document.add(tableUsoPotencial);

            log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL - 6.2");
            createSubTitulo(document, "6.2", "Sistema de manejo");
            sistemaManejo(document, obj);
            /* document.add(tableSistemaManejo); */
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMMFST");

            log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL - 6.3");
            createSubTitulo(document, "6.3", "Ciclo de corta");
            cicloCorta(obj, document);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMMFCC");

            log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL - 6.4");
            createSubTitulo(document, "6.4", "Especies a manejar y diámetros mínimos de corta");

            PdfPTable tableEspeciesManejo = especiesManejo(obj, token);
            document.add(tableEspeciesManejo);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMMFEMDMC");

            log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL - 6.5");
            createSubTitulo(document, "6.5", "Especies de flora a proteger");
            PdfPTable tableEspeciesFlora = especiesFlora(obj);
            document.add(tableEspeciesFlora);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMMFEFP");

            log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL - 6.6");
            createSubTitulo(document, "6.6", "Corta anual permisible (CAP)");
            createSubSubTitulo(document, "6.6.1", "Volumen comercial promedio por hectárea (Vcp)");

            createDescripcionSubTitulo(document, "Número de árboles y Vcp de especies comerciales incluidas en el cálculo de la VCAP para cada bloque quinquenal de la UMF, por hectárea, total y para los árboles por encima del diámetro mínimo de corta  (> DMC)");
            corteVcp(document, obj);

            log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL - 6.6.2");
            createSubSubTitulo(document, "6.6.2", "Volumen de corta anual permisible (VCAP) para la UMF");
            PdfPTable tableCorteVcap = corteVcap(obj);
            document.add(tableCorteVcap);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMMFCAPVCAP");

            log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL - 6.7");
            createSubTitulo(document, "6.7", "Proyección de cosecha");          

/*             preface.add(new Paragraph(
                    "     En base a los principales parámetros de manejo (valor referencial de crecimiento del árbol, ciclo de corta, DMC, IC)",
                    subTituloTabla));
            preface.add(new Paragraph(
                    "     y los resultados o referencias de la dinámica poblacional señalados en el ítem 6.6.7 de los lineamientos del",
                    subTituloTabla));
            preface.add(new Paragraph("     PGMF, realizar la proyección de cosecha:", subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface);
            PdfPTable tableProyeccionCosecha = proyeccionCosecha(obj);
            document.add(tableProyeccionCosecha); */

            proyeccionCosecha(obj,document);

            log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL - 6.8");
            createSubTitulo(document, "6.8", "Especificaciones sobre el sistema de aprovechamiento");
            PdfPTable tableEspecificacionesAprovechamiento = especificacionesAprovechamiento(obj);
            document.add(tableEspecificacionesAprovechamiento);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMMFESA");
            // 6.9
            // ----DATA---
            List<ManejoBosqueDetalleEntity> ObjSubCodTipManA = new ArrayList<>();
            List<ActividadSilviculturalDetalleDto> ObjSubCodTipManB = new ArrayList<>();
            List<ManejoBosqueDetalleEntity> objAreasDeg = new ArrayList<>();

            ObjSubCodTipManB = actividadSilviculturalRepository.ListarActividadSilvicultural(obj.getIdPlanManejo(),"PGMF");

            List<ManejoBosqueEntity> listaEspecImport = manejoBosqueRepository.ListarManejoBosque(obj.getIdPlanManejo(),"PGMF", "PGMFCFFMMFEPSTSA", null, null, null);
            if (listaEspecImport != null && !listaEspecImport.isEmpty()) {
                List<ManejoBosqueDetalleEntity> listaObjEspecImpor = listaEspecImport.get(0).getListManejoBosqueDetalle();
                ObjSubCodTipManA = listaObjEspecImpor.stream()
                        .filter(c -> c.getSubCodtipoManejoDet() != null && !c.getSubCodtipoManejoDet().equals("B"))
                        .collect(Collectors.toList());
    
           /*      ObjSubCodTipManB = listaObjEspecImpor.stream()
                        .filter(c -> c.getSubCodtipoManejoDet() != null && c.getSubCodtipoManejoDet().equals("B"))
                        .collect(Collectors.toList()); */
            }

            List<ManejoBosqueEntity> manejoAreasDegradadas = manejoBosqueRepository.ListarManejoBosque(obj.getIdPlanManejo(), "PGMF", "PGMFCFFMMFEPSMEAD", null, null, null);
            if (manejoAreasDegradadas != null && !manejoAreasDegradadas.isEmpty()) {
                objAreasDeg = manejoAreasDegradadas.get(0).getListManejoBosqueDetalle();
            }

            // -----
            log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL - 6.9");
            createSubTitulo(document, "6.9", "Especificaciones sobre Prácticas Silviculturales");
            createSubSubTitulo(document, "6.9.1", "Necesidad y Diseño de Inversiones Silviculturales");
            PdfPTable tablePracSilvi = practicasSilviculturales(obj);
            document.add(tablePracSilvi);

            log.info("ArchivoPGMFServiceImpl - 6.   MANEJO FORESTAL - 6.9.2");
            createSubSubTitulo(document, "6.9.2", "Tratamientos Silviculturales a Aplicar");

            preface.add(new Paragraph("Escala:"+
                    (listaEspecImport!=null && !listaEspecImport.isEmpty() && listaEspecImport.get(0).getCodigoEscala()!=null &&
                            listaEspecImport.get(0).getCodigoEscala().equals("ESCTRASILPIL")? "Piloto":"Operacional")
                    , contenido));

            preface.add(new Paragraph("(ha/año):"+
                    (listaEspecImport!=null && !listaEspecImport.isEmpty() && listaEspecImport.get(0).getAnio()!=null?
                            listaEspecImport.get(0).getAnio():""), contenido));

            preface.add(new Paragraph("Especies más importantes a Favorecer:", contenido));

            addEmptyLine(preface, 1);
            document.add(preface);

            PdfPTable table = new PdfPTable(3);
            float[] medidaCeldas = { 0.40f, 1.30f, 1.30f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("N°", 1, table);
            setearBodyStatic("Nombre Científico", 1, table);
            setearBodyStatic("Nombre Común", 1, table);

            Integer index = 1;
            for (ManejoBosqueDetalleEntity e : ObjSubCodTipManA) {
                setearBodyData(index.toString(), 1, table);
                setearBodyData(e.getEspecie() == null ? "" : e.getEspecie(), 1, table);
                setearBodyData(e.getDescripcionOtro() == null ? "" : e.getDescripcionOtro(), 1, table);
                index++;
            }

            document.add(table);

            preface = new Paragraph();

            preface.add(new Paragraph(
                    "Las Especies Declaradas Deberán estar Identificadas (a través de muestras botánicas) por el Regente.",
                    contenido));
            addEmptyLine(preface, 2);
            document.add(preface);

            table = new PdfPTable(2);
            float[] medidaCeldas2 = { 1.80f, 0.20f };
            try {
                table.setWidths(medidaCeldas2);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic(" Tratamientos silviculturales posibles de aplicar ", 2, table);

            for (ActividadSilviculturalDetalleDto e : ObjSubCodTipManB) {
                setearBodyData(e.getActividad() == null ? "" : e.getActividad(), 1, table);
                if (e.getAccion() != null)
                    setearBodyData(e.getAccion() == true ? "X" : "", 1, table);
                else
                    setearBodyData("", 1, table);
            }

            document.add(table);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMMFEPSTSA");

            createSubSubTitulo(document, "6.9.3", "Manejo o Enriquecimiento en Áreas degradadas");

            table = new PdfPTable(2);
            float[] medidaCeldas3 = { 1.40f, 0.60f };
            try {
                table.setWidths(medidaCeldas3);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic(" El objetivo principal es la recuperacion del bosque a través de las siguientes acciones:", 2,
                    table);

            for (ManejoBosqueDetalleEntity e : objAreasDeg) {
                setearBodyData(e.getTratamientoSilvicultural() == null ? "" : e.getTratamientoSilvicultural(), 1, table);
                setearBodyData(e.getDescripcionOtro() == null ? "" : e.getDescripcionOtro(), 1, table);
            }

            document.add(table);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMMFEPSMEAD");

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - manejoForestalTab6 "+e.getMessage());
            e.printStackTrace();
        }
    }

    private void analisisImpactoAmbientalTab7(Document document, DescargarPGMFDto obj) throws Exception {
        try {
            List<PlanManejoArchivoDto> items = this.planManejoRepository.listarPlanManejoConArchivoListar(obj.getIdPlanManejo(), null, "EIA","PGMFCFFMEIAAIA",null);
            if(!items.isEmpty()){
                PlanManejoArchivoDto item = items.get(0);
                Image imagen = Image.getInstance(item.getDocumento());
                imagen.scaleAbsolute(350f, 350f);
                imagen.setAlignment(Image.MIDDLE);
                document.add(imagen);
            }
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - analisisImpactoAmbientalTab7 "+e.getMessage());
            e.printStackTrace();
        }


    }
    /*prueba */
/*     private void analisisImpactoAmbientalTab7(Document document, DescargarPGMFDto obj) throws Exception {
        try {
            byte[] bytes = Files.readAllBytes(Paths.get("C:/Users/pc/Desktop/temp/prueba.png"));
            Image imagen = Image.getInstance(bytes);
            imagen.scaleAbsolute(826, 1000);
            imagen.setAlignment(Image.MIDDLE);
            document.add(imagen);
        
         
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - analisisImpactoAmbientalTab7 "+e.getMessage());
            e.printStackTrace();
        }


    } */

    public void identificacionImpacAmbientalesTab7(Document document, DescargarPGMFDto obj) throws Exception {
        // ------DATA-------//
        try {

            EvaluacionAmbientalActividadEntity ev = new EvaluacionAmbientalActividadEntity();
            ev.setIdPlanManejo(obj.getIdPlanManejo());
            ev.setTipoActividad("FACTOR");

            List<EvaluacionAmbientalActividadEntity> listaFactor = evaluacionAmbientalRepository
                    .listarEvaluacionActividadFiltro(ev);

            EvaluacionAmbientalAprovechamientoEntity eval = new EvaluacionAmbientalAprovechamientoEntity();
            eval.setIdPlanManejo(obj.getIdPlanManejo());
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
            evalDto.setIdPlanManejo(obj.getIdPlanManejo());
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
            setearRowsColspanStatic("IDENTIFICACION DE IMPACTOS AMBIENTALES", 1, (dina + 3), table);
            setearRowsColspanStatic("Factores Ambientales", 3, 1, table);
            setearRowsColspanStatic("Caracterización de Impactos", 3, 1, table);
            setearRowsColspanStatic("Actividades", 1, dina, table);
            setearRowsColspanStatic("Medidas de Mitigación", 3, 1, table);
            setearRowsColspanStatic("Pre Aprovechamiento", 1, numPre, table);
            setearRowsColspanStatic("Aprovechamiento", 1, numAprov, table);
            setearRowsColspanStatic("Post Aprovechamiento", 1, numPost, table);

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
                        setearRowsColspanData(e.getNombreActividad(), 3, 1, table);
                    // setearRowsColspanStatic(e.getMedidasControl()==null?"":e.getMedidasControl(),1,1,table);
                    setearRowsColspanStatic(info[i], 1, 1, table);
                    i++;
                    if (i == 3)
                        i = 0;

                    if (listaPreAprovechamiento.size() == 0) {
                        setearBodyData("", 1, table);
                    } else {
                        for (EvaluacionAmbientalAprovechamientoEntity det : listaPreAprovechamiento) {
                            setearRowsColspanData(getRespuestaImpactAmb(e, listaRespuesta, det.getIdEvalAprovechamiento()),
                                    1, 1, table);
                        }
                    }

                    if (listaAprovechamiento.size() == 0) {
                        setearBodyData("", 1, table);
                    } else {
                        for (EvaluacionAmbientalAprovechamientoEntity det : listaAprovechamiento) {
                            setearRowsColspanData(getRespuestaImpactAmb(e, listaRespuesta, det.getIdEvalAprovechamiento()),
                                    1, 1, table);
                        }
                    }

                    if (listaPostAprovechamiento.size() == 0) {
                        setearBodyData("", 1, table);
                    } else {
                        for (EvaluacionAmbientalAprovechamientoEntity det : listaPostAprovechamiento) {
                            setearRowsColspanData(getRespuestaImpactAmb(e, listaRespuesta, det.getIdEvalAprovechamiento()),
                                    1, 1, table);
                        }
                    }

                    setearBodyData(e.getMedidasMonitoreo() == null ? "" : e.getMedidasMonitoreo(), 1, table);
                    cont++;
                }
            }

            document.add(table);

            Rectangle vert = new Rectangle(595.0F, 842.0F);
            document.setPageSize(vert);
            document.setMargins(60, 60, 40, 40);
            document.newPage();
            Paragraph preface = new Paragraph();

            createSubSubTitulo(document, "7.2.1", "Plan de acción preventivo-corrector:");

            table = new PdfPTable(3);
            float[] medidaCeldas = { 0.75f, 0.75f, 1.50f };
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearBodyStatic("Actividades", 1, table);
            setearBodyStatic("Descripción del Impacto", 1, table);
            setearBodyStatic("Medidas de Control Ambiental", 1, table);

            for (EvaluacionAmbientalAprovechamientoEntity e : listaActividadesTab2) {
                setearBodyData(e.getNombreAprovechamiento() == null ? "" : e.getNombreAprovechamiento(), 1, table);
                setearBodyData(e.getImpacto() == null ? "" : e.getImpacto(), 1, table);
                setearBodyData(e.getMedidasControl() == null ? "" : e.getMedidasControl(), 1, table);
            }

            document.add(table);

            createSubSubTitulo(document, "7.2.2", "Plan de Vigilancia y Seguimiento:");

            table = new PdfPTable(5);

            table.setWidthPercentage(95);

            setearBodyStatic("Descripción del Impacto", 1, table);
            setearBodyStatic("Medidas de Control Ambiental", 1, table);
            setearBodyStatic("Medidas de Monitoreo", 1, table);
            setearBodyStatic("Frecuencia", 1, table);
            setearBodyStatic("Responsable", 1, table);

            for (EvaluacionAmbientalAprovechamientoEntity e : listaActividadesTab3) {
                setearBodyData(e.getImpacto() == null ? "" : e.getImpacto(), 1, table);
                setearBodyData(e.getMedidasControl() == null ? "" : e.getMedidasControl(), 1, table);
                setearBodyData(e.getMedidasMonitoreo() == null ? "" : e.getMedidasMonitoreo(), 1, table);
                setearBodyData(e.getFrecuencia() == null ? "" : e.getFrecuencia(), 1, table);
                setearBodyData(e.getResponsable() == null ? "" : e.getResponsable(), 1, table);
            }

            document.add(table);

            createSubSubTitulo(document, "7.2.3", "Plan de contingencia ambiental (de ser el caso):");

            table = new PdfPTable(3);
            float[] medidaCeldas2 = { 1.50f, 0.75f, 0.75f };
            try {
                table.setWidths(medidaCeldas2);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            setearRowsColspanStatic("Plan de contingencia ambiental", 1, 3, table);
            setearBodyStatic("Contingencia (Ejm.)", 1, table);
            setearBodyStatic("Acciones a realizar", 1, table);
            setearBodyStatic("Responsable", 1, table);

            for (EvaluacionAmbientalAprovechamientoEntity e : listaActividadesTab4) {
                setearBodyData(e.getContingencia() == null ? "" : e.getContingencia(), 1, table);
                setearBodyData(e.getAcciones() == null ? "" : e.getAcciones(), 1, table);
                setearBodyData(e.getResponsableSecundario() == null ? "" : e.getResponsableSecundario(), 1, table);
            }

            document.add(table);
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - identificacionImpacAmbientalesTab7 "+e.getMessage());
            e.printStackTrace();
        }

    }

    public void monitoreoTab8(Document document, DescargarPGMFDto obj) throws Exception {
        try {
            String descripcionMonitoreo = "";
            List<MonitoreoEntity> listaMonitoreoTab2 = new ArrayList<>();

            List<MonitoreoEntity> listaMonitoreo = monitoreoRepository.listarMonitoreoPOCC(obj.getIdPlanManejo(), "PGMF");
            if (listaMonitoreo != null && !listaMonitoreo.isEmpty()) {

                List<MonitoreoEntity> listaMonitoreoTab1 = listaMonitoreo.stream()
                        .filter(c -> c.getMonitoreo().equals("TXTCabecera"))
                        .collect(Collectors.toList());

                List<MonitoreoEntity> respListaMonitoreoTab2 = listaMonitoreo.stream()
                        .filter(c -> !c.getMonitoreo().equals("TXTCabecera"))
                        .collect(Collectors.toList());

                if (listaMonitoreoTab1 != null && !listaMonitoreoTab1.isEmpty()) {

                    descripcionMonitoreo = listaMonitoreoTab1.get(0).getDescripcion();
                }

                if (respListaMonitoreoTab2 != null && !respListaMonitoreoTab2.isEmpty()) {
                    listaMonitoreoTab2 = respListaMonitoreoTab2;
                }
            }

            PdfPTable table = new PdfPTable(1);
            table.setWidthPercentage(95);
            setearBodyData(descripcionMonitoreo, 1, table);

            document.add(table);

            Paragraph preface = new Paragraph();
            createSubTitulo(document, "8.2", "Descripciones de las acciones de monitoreo");

            createDescripcionSubTitulo(document, "En este ítem actividades de aprovechamiento, silviculturales, impactos de flora y fauna silvestre, administrativo, entre otros.");

            table = new PdfPTable(3);
            setearBodyStatic("Monitoreo", 1, table);
            setearBodyStatic("Operaciones", 1, table);
            setearBodyStatic("Descripción", 1, table);

            for (MonitoreoEntity e : listaMonitoreoTab2) {

                setearBodyStatic(e.getMonitoreo(), 1, table);

                String dato = "";
                for (MonitoreoDetalleEntity i : e.getLstDetalle()) {
                    dato = dato + i.getOperacion() + "\n";
                }

                setearBodyData(dato, 1, table);
                setearBodyData(e.getDescripcion(), 1, table);
            }
            document.add(table);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMMNT");
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - monitoreoTab8 "+e.getMessage());
            e.printStackTrace();
        }



    }

    public void participacionCiudadanaTab9(Document document, DescargarPGMFDto obj) throws Exception {
        try {

            Integer idPlanManejo = obj.getIdPlanManejo();
            ParticipacionComunalParamEntity pcp = new ParticipacionComunalParamEntity();
            pcp.setIdPlanManejo(idPlanManejo);
            pcp.setCodTipoPartComunal("PGMFFO");
            pcp.setIdPartComunal(null);

            List<ParticipacionComunalEntity> listaFormulacion = new ArrayList<>();
            List<ParticipacionComunalEntity> listaFormulacion2 = new ArrayList<>();
            List<ParticipacionComunalEntity> listaFormulacion3 = new ArrayList<>();
            List<ParticipacionComunalEntity> listaFormulacion4 = new ArrayList<>();

            List<ParticipacionComunalDetEntity> lstListaDetalle = new ArrayList<>();

            ResultEntity formulacion = participacionComunalRepository.listarParticipacionComunalCaberaDetalle(pcp);
            if (formulacion != null && formulacion.getIsSuccess()) {
                listaFormulacion = (ArrayList<ParticipacionComunalEntity>) formulacion
                        .getData();
            }

            ParticipacionComunalParamEntity pcp2 = new ParticipacionComunalParamEntity();
            pcp2.setIdPlanManejo(idPlanManejo);
            pcp2.setCodTipoPartComunal("PGMFIM");
            pcp2.setIdPartComunal(null);
            ResultEntity implementacion = participacionComunalRepository.listarParticipacionComunalCaberaDetalle(pcp2);
            if (implementacion != null && implementacion.getIsSuccess()) {
                listaFormulacion2 = (ArrayList<ParticipacionComunalEntity>) implementacion
                        .getData();
            }

            ParticipacionComunalParamEntity pcp3 = new ParticipacionComunalParamEntity();
            pcp3.setIdPlanManejo(idPlanManejo);
            pcp3.setCodTipoPartComunal("PGMFCO");
            pcp3.setIdPartComunal(null);
            ResultEntity comites = participacionComunalRepository.listarParticipacionComunalCaberaDetalle(pcp3);
            if (comites != null && comites.getIsSuccess()) {
                listaFormulacion3 = (ArrayList<ParticipacionComunalEntity>) comites
                        .getData();
            }

            ParticipacionComunalParamEntity pcp4 = new ParticipacionComunalParamEntity();
            pcp4.setIdPlanManejo(idPlanManejo);
            pcp4.setCodTipoPartComunal("PGMFRE");
            pcp4.setIdPartComunal(null);
            ResultEntity reconocimiento = participacionComunalRepository.listarParticipacionComunalCaberaDetalle(pcp4);
            if (reconocimiento != null && reconocimiento.getIsSuccess()) {
                listaFormulacion4 = (ArrayList<ParticipacionComunalEntity>) reconocimiento
                        .getData();
            }

            lstListaDetalle = new ArrayList<>();
            if (listaFormulacion != null && !listaFormulacion.isEmpty() && listaFormulacion.get(0) != null &&
                    listaFormulacion.get(0).getLstDetalle() != null && !listaFormulacion.get(0).getLstDetalle().isEmpty()) {
                lstListaDetalle = listaFormulacion.get(0).getLstDetalle();
            }

            PdfPTable table = new PdfPTable(1);
            table.setWidthPercentage(95);

            setearBodyStatic("Actividades", 1, table);

            for (ParticipacionComunalDetEntity e : lstListaDetalle) {
                setearBodyData(e.getActividad() == null ? "" : e.getActividad(), 1, table);
            }
            document.add(table);

            lstListaDetalle = new ArrayList<>();
            if (listaFormulacion2 != null && !listaFormulacion2.isEmpty() && listaFormulacion2.get(0) != null &&
                    listaFormulacion2.get(0).getLstDetalle() != null
                    && !listaFormulacion2.get(0).getLstDetalle().isEmpty()) {
                lstListaDetalle = listaFormulacion2.get(0).getLstDetalle();
            }

            Paragraph preface = new Paragraph();
            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("     9.2  En la implementación del Plan de Manejo Forestal", subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface);

            table = new PdfPTable(1);
            table.setWidthPercentage(95);
            setearBodyStatic("Actividades", 1, table);

            for (ParticipacionComunalDetEntity e : lstListaDetalle) {
                setearBodyData(e.getActividad() == null ? "" : e.getActividad(), 1, table);
            }
            document.add(table);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("     9.3  En los Comités de Gestión de Bosques", subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface);

            lstListaDetalle = new ArrayList<>();
            if (listaFormulacion3 != null && !listaFormulacion3.isEmpty() && listaFormulacion3.get(0) != null &&
                    listaFormulacion3.get(0).getLstDetalle() != null
                    && !listaFormulacion3.get(0).getLstDetalle().isEmpty()) {
                lstListaDetalle = listaFormulacion3.get(0).getLstDetalle();
            }

            table = new PdfPTable(1);
            table.setWidthPercentage(95);
            setearBodyStatic("Actividades", 1, table);

            for (ParticipacionComunalDetEntity e : lstListaDetalle) {
                setearBodyData(e.getActividad() == null ? "" : e.getActividad(), 1, table);
            }
            document.add(table);

            preface = new Paragraph();
            addEmptyLine(preface, 1);
            preface.add(new Paragraph("     9.4  Plan de Relacionamiento Comunitario", subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface);

            lstListaDetalle = new ArrayList<>();
            if (listaFormulacion4 != null && !listaFormulacion4.isEmpty() && listaFormulacion4.get(0) != null &&
                    listaFormulacion4.get(0).getLstDetalle() != null
                    && !listaFormulacion4.get(0).getLstDetalle().isEmpty()) {
                lstListaDetalle = listaFormulacion4.get(0).getLstDetalle();
            }

            if(!lstListaDetalle.isEmpty()){
                table = new PdfPTable(4);
                table.setWidthPercentage(95);
                setearBodyStatic("Mecanismos de Participación", 1, table);
                setearBodyStatic("Metodología", 1, table);
                setearBodyStatic("Lugar", 1, table);
                setearBodyStatic("Fecha", 1, table);

                for (ParticipacionComunalDetEntity e : lstListaDetalle) {
                    setearBodyData(e.getActividad() == null ? "" : e.getActividad(), 1, table);
                    setearBodyData(e.getMetodologia() == null ? "" : e.getMetodologia(), 1, table);
                    setearBodyData(e.getLugar() == null ? "" : e.getLugar(), 1, table);
                    setearBodyData(FechaUtil.obtenerFechaString(e.getFecha(), "dd/MM/yyyy"), 1, table);
                }
                document.add(table);
            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - participacionCiudadanaTab9 "+e.getMessage());
            e.printStackTrace();
        }



    }

    public void organizacionTab11(Document document, DescargarPGMFDto obj) throws Exception {

        try {

            Integer idPlanManejo = obj.getIdPlanManejo();

            OrganizacionManejoEntity organizacionManejoEntity = new OrganizacionManejoEntity();
            organizacionManejoEntity.setIdPGMF(idPlanManejo);
            ResultClassEntity<List<OrganizacionManejoEntity>> result = pgmfaBreviadoRepository
                    .OrganizacionManejo(organizacionManejoEntity);

            List<OrganizacionManejoEntity> listaFuncionesTab1Cab = new ArrayList<>();
            List<OrganizacionManejoEntity> listaFuncionesTab2 = new ArrayList<>();
            List<OrganizacionManejoEntity> listaFuncionesTab3 = new ArrayList<>();

            if (result != null && result.getSuccess()) {

                List<OrganizacionManejoEntity> listaFunciones = result.getData();

                List<OrganizacionManejoEntity> listaFuncionesTab1 = listaFunciones.stream()
                        .filter(c -> c.getTipo().equals("FUNRESP"))
                        .collect(Collectors.toList());

                listaFuncionesTab1Cab = listaFuncionesTab1.stream()
                        .filter(c -> c.getEsCabecera())
                        .collect(Collectors.toList());

                for (OrganizacionManejoEntity e : listaFuncionesTab1Cab) {

                    List<OrganizacionManejoEntity> listaDetalle = listaFuncionesTab1.stream()
                            .filter(c -> !c.getEsCabecera() && c.getSubTipo().equals(e.getSubTipo()))
                            .collect(Collectors.toList());

                    e.setListaDetalle(listaDetalle);
                }

                listaFuncionesTab2 = listaFunciones.stream()
                        .filter(c -> c.getTipo().equals("REQPERS"))
                        .collect(Collectors.toList());

                listaFuncionesTab3 = listaFunciones.stream()
                        .filter(c -> c.getTipo().equals("REQMAQU"))
                        .collect(Collectors.toList());
            }

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(95);
            setearBodyStatic("Nivel", 1, table);
            setearBodyStatic("Función", 1, table);
            setearBodyStatic("Responsabilidades", 1, table);
            setearBodyStatic("Número", 1, table);

            String funcion = "";
            String responsabilidades = "";
            String numero = "";

            for (OrganizacionManejoEntity e : listaFuncionesTab1Cab) {

                setearBodyData(e.getNombreSubTipo() == null ? "" : e.getNombreSubTipo(), 1, table);

                funcion = "";
                responsabilidades = "";
                numero = "";

                for (OrganizacionManejoEntity j : e.getListaDetalle()) {

                    funcion += "\n" + (j.getFuncion() == null || j.getFuncion().equals("") ? "" : "- " + j.getFuncion());
                    responsabilidades += "\n" + (j.getDescripcion() == null || j.getDescripcion().equals("") ? ""
                            : "- " + j.getDescripcion());
                    numero += "\n" + (j.getNumero() == null || j.getNumero().equals(0) ? "" : "- " + j.getNumero());
                }
                setearBodyData(funcion, 1, table);
                setearBodyData(responsabilidades, 1, table);
                setearBodyData(numero, 1, table);
            }
            document.add(table);

            createSubTitulo2(document, "11.2", "Requerimientos de personal por actividad de manejo");
            Paragraph preface = new Paragraph();

            table = new PdfPTable(3);
            table.setWidthPercentage(95);
            setearRowsColspanStatic("Tipo de Actividad", 2, 1, table);
            setearRowsColspanStatic("Personal", 1, 2, table);
            setearRowsColspanStatic("Función", 1, 1, table);
            setearRowsColspanStatic("Número", 1, 1, table);

            List<OrganizacionManejoEntity> listPadre112 = listaFuncionesTab2.stream().filter(x->x.getIdManejoPadre() == null).collect(Collectors.toList());
            List<OrganizacionManejoEntity> listHijo112 = listaFuncionesTab2.stream().filter(x->x.getIdManejoPadre() != null).collect(Collectors.toList());


            for (OrganizacionManejoEntity e : listPadre112) {
            int counter = listHijo112.stream().filter(h-> Objects.equals(h.getIdManejoPadre(), e.getId())).collect(Collectors.toList()).size();
                setearBodyRowsColspanStatic(e.getTipoActividad() == null ? "" : e.getTipoActividad(), counter, 1, table);
                for(OrganizacionManejoEntity h : listHijo112){
                    if(Objects.equals(h.getIdManejoPadre(), e.getId())){
                        setearBodyData(h.getFuncion() == null ? "" : h.getFuncion(), 1, table);
                        setearBodyData(h.getNumero() == null || h.getNumero().equals(0) ? "" : h.getNumero().toString(), 1,
                                table);
                    }
                }
            }
            document.add(table);

            createSubTitulo2(document, "11.3", "Requerimientos de maquinaria y equipos");

            table = new PdfPTable(4);
            table.setWidthPercentage(95);
            setearRowsColspanStatic("Tipo de Actividad", 1, 1, table);
            setearRowsColspanStatic("Maquinaria /Equipo", 1, 1, table);
            setearRowsColspanStatic("Número", 1, 1, table);
            setearRowsColspanStatic("Unidad Medida", 1, 1, table);

            List<OrganizacionManejoEntity> listPadre113 = listaFuncionesTab3.stream().filter(x->x.getIdManejoPadre() == null).collect(Collectors.toList());
            List<OrganizacionManejoEntity> listHijo113 = listaFuncionesTab3.stream().filter(x->x.getIdManejoPadre() != null).collect(Collectors.toList());


            for (OrganizacionManejoEntity e : listPadre113) {
                int counter = listHijo113.stream().filter(h-> Objects.equals(h.getIdManejoPadre(), e.getId())).collect(Collectors.toList()).size();
                setearBodyRowsColspanStatic(e.getTipoActividad() == null ? "" : e.getTipoActividad(), counter, 1, table);
                for(OrganizacionManejoEntity h : listHijo113){
                    if(Objects.equals(h.getIdManejoPadre(), e.getId())){
                        setearBodyData(h.getMaquinaEquipo() == null ? "" : h.getMaquinaEquipo(), 1, table);
                        String unidad=h.getMedidaMonitoreo() == null  ? "" : h.getMedidaMonitoreo();
                        String numero2=h.getNumero() == null || h.getNumero().equals(0) ? "" : h.getNumero().toString();
                        setearBodyData(numero2 , 1, table);
                        setearBodyData(unidad , 1, table);
                    }
                }
            }

//            for (OrganizacionManejoEntity e : listaFuncionesTab3) {
//                if(!e.getTipoActividad().equals("")){
//                    setearBodyData(e.getTipoActividad() == null ? "" : e.getTipoActividad(), 1, table);
//                }
//
//                if(!e.getMaquinaEquipo().equals("")){
//                    setearBodyData(e.getMaquinaEquipo() == null ? "" : e.getMaquinaEquipo(), 1, table);
//                    String unidad=e.getMedidaMonitoreo() == null  ? "" : e.getMedidaMonitoreo();
//                    String numero2=e.getNumero() == null || e.getNumero().equals(0) ? "" : e.getNumero().toString();
//                    setearBodyData(numero2 , 1, table);
//                    setearBodyData(unidad , 1, table);
//                }
//            }
            document.add(table);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMOM");

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - organizacionTab11 "+e.getMessage());
            e.printStackTrace();
        }

    }

    public void capacitacionTab10(Document document, DescargarPGMFDto obj) throws Exception {

        try {

            Integer idPlanManejo = obj.getIdPlanManejo();

            CapacitacionDto capacitacionDto = new CapacitacionDto();
            capacitacionDto.setIdPlanManejo(idPlanManejo);
            capacitacionDto.setCodTipoCapacitacion("PGMFOBJ");

            List<CapacitacionDto> listaC = new ArrayList<>();

            List<CapacitacionDto> listaCapacitacion = capacitacionRepository.ListarCapacitacion(capacitacionDto);

            CapacitacionDto actividadPlanDto = new CapacitacionDto();
            actividadPlanDto.setIdPlanManejo(idPlanManejo);
            actividadPlanDto.setCodTipoCapacitacion("PGMF");

            List<CapacitacionDto> listaActividadPlan = capacitacionRepository.ListarCapacitacion(actividadPlanDto);

            if (listaCapacitacion != null && !listaCapacitacion.isEmpty()) {
                listaC = listaCapacitacion;
            }

            PdfPTable table = new PdfPTable(1);
            String dato = "";
            for (CapacitacionDto e : listaC) {
                dato = dato + "- " + e.getTema() + "\n\n";
            }
            setearBodyData(dato, 1, table);
            document.add(table);

            createSubTitulo2(document, "10.2", "Actividades Previstas en el Plan de UMF");


            table = new PdfPTable(4);
            setearBodyStatic("Temas o Actividades", 1, table);
            setearBodyStatic("Personal por Capacitar", 1, table);
            setearBodyStatic("Modalidad de Capacitación", 1, table);
            setearBodyStatic("Lugar de Capacitación", 1, table);

            String temaActividades = "";
            for (CapacitacionDto e : listaActividadPlan) {
                temaActividades = e.getTema() == null ? "" : e.getTema();

                if (e.getListCapacitacionDetalle() != null && !e.getListCapacitacionDetalle().isEmpty()) {

                    for (CapacitacionDetalleEntity j : e.getListCapacitacionDetalle()) {
                        temaActividades += "\n" + "- " + j.getActividad();
                    }
                }
                setearBodyData(temaActividades, 1, table);
                setearBodyData(e.getPersonaCapacitar() == null ? "" : e.getPersonaCapacitar(), 1, table);
                setearBodyData(e.getResponsable() == null ? "" : e.getResponsable(), 1, table);
                setearBodyData(e.getLugar() == null ? "" : e.getLugar(), 1, table);
            }

            document.add(table);
            ampliarAnexo4SinRpta(document, obj, "PGMFCFFMCAP");
        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - capacitacionTab10 "+e.getMessage());
            e.printStackTrace();
        }

    }

    public void programaInversionesTab12(Document document, DescargarPGMFDto obj) throws Exception {

        try {

            Paragraph preface = new Paragraph();
            createSubTitulo2(document, "12.1", "Flujo de Caja");
            createSubSubTitulo(document, "12.1.1", "Ingreso");

            PlanManejoEntity param = new PlanManejoEntity();
            param.setIdPlanManejo(obj.getIdPlanManejo());
            param.setCodigoParametro("PGMF");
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

            createSubSubTitulo(document, "12.1.2", "Egreso");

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
          /*   preface = new Paragraph();
            addEmptyLine(preface, 1);            
            preface.add(new Paragraph("        TOTALES ", subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface); */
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

                RentabilidadManejoForestalDto totalIngreso = listaFlujoCajaIngreso.get(listaFlujoCajaIngreso.size()-1);
                RentabilidadManejoForestalDto totalEgreso = listaFlujoCajaEgreso.get(listaFlujoCajaEgreso.size()-1);

                Double monto = 0.0;
                setearBodyDataAnio("Total (Ingresos - Egresos)", 1, table);

                for (Integer anio : listaAnioEgreso) {
                    monto = 0.0;

                    List<RentabilidadManejoForestalDetalleEntity> listaIngreso=  totalIngreso.getListRentabilidadManejoForestalDetalle().stream()
                            .filter(c -> c.getAnio()!=null && c.getAnio().equals(anio))
                            .collect(Collectors.toList());

                    List<RentabilidadManejoForestalDetalleEntity> listaEgreso=  totalEgreso.getListRentabilidadManejoForestalDetalle().stream()
                            .filter(c -> c.getAnio()!=null && c.getAnio().equals(anio))
                            .collect(Collectors.toList());

                    Double montoIngreso = listaIngreso!=null && !listaIngreso.isEmpty() ? listaIngreso.get(0).getMonto() : 0.0;
                    Double montoEgreso = listaEgreso!=null && !listaEgreso.isEmpty() ? listaEgreso.get(0).getMonto() : 0.0;

                    monto = montoIngreso-montoEgreso;

                    setearBodyDataAnio(convertDoubleToFourDecimalsSm(monto), 1, table);
                }

                document.add(table);

            }


            createSubTitulo2(document, "12.2", "Necesidades de Financiamiento");

            table = new PdfPTable(1);
            medidaCeldas = new float[] { 1.40f };

            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }
            table.setWidthPercentage(95);

            if (listaNecesidadesFinanciamiento != null && !listaNecesidadesFinanciamiento.isEmpty()) {
                for (RentabilidadManejoForestalDto eleement : listaNecesidadesFinanciamiento) {
                    setearBodyData(eleement.getDescripcion(), 1, table);
                }

            }

            document.add(table);


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - programaInversionesTab12 "+e.getMessage());
            e.printStackTrace();
        }


    }

    public PdfPTable cronogramaActividades(PdfWriter writer, DescargarPGMFDto obj) throws Exception {

        PdfPTable table = new PdfPTable(4);

        try {
            // ------DATA-------//
            CronogramaActividadEntity request = new CronogramaActividadEntity();
            request.setIdPlanManejo(obj.getIdPlanManejo());
            request.setCodigoProceso("PGMF");
            ResultEntity<CronogramaActividadEntity> resultCronograma = cronogramaActividadesRepository
                    .listarCronogramaActividad(request);
            List<CronogramaActividadEntity> listaCronogramaPlan = new ArrayList<>();
            List<CronogramaActividadEntity> listaCronogramaAprov = new ArrayList<>();

            if (resultCronograma != null && resultCronograma.getIsSuccess()) {

                List<CronogramaActividadEntity> listaCronograma = resultCronograma.getData();

                System.out.println(listaCronograma);

                listaCronogramaPlan = listaCronograma.stream()
                        .filter(c -> c.getCodigoActividad().equals("PLANIFICACION"))
                        .collect(Collectors.toList());

                listaCronogramaAprov = listaCronograma.stream()
                        .filter(c -> c.getCodigoActividad().equals("APROVECHAMIENTO"))
                        .collect(Collectors.toList());
            }

            // ----------------//
            Integer meses = 12;
            Integer añoMax = 20;

            table = new PdfPTable(meses + añoMax);
            float[] medidaCeldas = new float[meses + añoMax];
            medidaCeldas[0] = 5f;
            for (int i = 1; i < meses + añoMax; i++) {
                medidaCeldas[i] = 0.75f;
            }
            try {
                table.setWidths(medidaCeldas);
            } catch (DocumentException e) {
            }

            table.setWidthPercentage(95);

            setearRowsColspanStatic("Actividad", 3, 1, table);
            setearRowsColspanStatic("AÑO 1", 1, meses, table);
            setearRowsColspanStatic("AÑOS", 1, añoMax - 1, table);
            setearRowsColspanStatic("Meses", 1, meses, table);

            for (int i = 2; i <= añoMax; i++) {
                setearRowsColspanStatic(("" + i), 2, 1, table);
            }
            for (int i = 1; i <= meses; i++) {
                setearBodyStatic(("" + i), 1, table);
            }

            setearBodyStatic("Fase de Planificación", meses + añoMax, table);

            for (CronogramaActividadEntity e : listaCronogramaPlan) {
                setearBodyData(e.getActividad() == null ? "" : e.getActividad(), 1, table);

                for (int i = 1; i <= añoMax; i++) {

                    if (i == 1) {
                        for (int j = 1; j <= meses; j++) {
                            Boolean completado = false;
                            for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                                if (f.getAnio() != null && f.getAnio() == 1 && f.getMes() == j) {
                                    setearBodyData("X", 1, table);
                                    completado = true;
                                }
                            }
                            if (!completado)
                                setearBodyData(" ", 1, table);
                        }
                    } else {
                        Boolean completado = false;
                        for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                            if (f.getAnio() != null && f.getAnio() == i) {
                                setearBodyData("X", 1, table);
                                completado = true;
                            }
                        }
                        if (!completado)
                            setearBodyData(" ", 1, table);
                    }
                }
            }

            setearBodyStatic("Fase de Aprovechamiento", meses + añoMax, table);

            for (CronogramaActividadEntity e : listaCronogramaAprov) {
                setearBodyData(e.getActividad() == null ? "" : e.getActividad(), 1, table);

                for (int i = 1; i <= añoMax; i++) {

                    if (i == 1) {
                        for (int j = 1; j <= meses; j++) {
                            Boolean completado = false;
                            for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                                if (f.getAnio() != null && f.getAnio() == 1 && f.getMes() != null && f.getMes() == j) {
                                    setearBodyData("X", 1, table);
                                    completado = true;
                                    break;
                                }
                            }
                            if (!completado)
                                setearBodyData(" ", 1, table);
                        }
                    } else {
                        Boolean completado = false;
                        for (CronogramaActividadDetalleEntity f : e.getDetalle()) {
                            if (f.getAnio() != null && f.getAnio() == i) {
                                setearBodyData("X", 1, table);
                                completado = true;
                                break;
                            }
                        }
                        if (!completado)
                            setearBodyData(" ", 1, table);
                    }
                }
            }



        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - cronogramaActividades "+e.getMessage());
            e.printStackTrace();
        }

        return table;
    }

//----------------------------------------------------------------



    // -------------------------------------------------------------------------
    private static void setearCellcabezera(String dato, Integer colum, PdfPTable table) {

        Font title = new Font(Font.HELVETICA, 12, Font.BOLD);
        PdfPCell c = new PdfPCell(new Phrase(dato, title));
        Color colorHeader = new Color(189, 214, 238);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setColspan(colum);
        c.setBackgroundColor(colorHeader);
        c.setPadding(5);
        table.addCell(c);
        c.setMinimumHeight(20);
        table.setHeaderRows(1);
    }

    private static void setearSubTitle(String dato, Integer colum, PdfPTable table) {
        Font subTitle = new Font(Font.HELVETICA, 9, Font.BOLD);
        Color colorSubTitle = new Color(242, 242, 242);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTitle));
        c.setColspan(colum);
        c.setBackgroundColor(colorSubTitle);
        c.setPadding(5);
        table.addCell(c);
        c.setMinimumHeight(20);
        table.setHeaderRows(1);
    }

    private static void setearBodyStatic(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        Color colorBody = new Color(242, 242, 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        table.addCell(c);
    }

    private static void setearBodyStaticRight(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        Color colorBody = new Color(242, 242, 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        table.addCell(c);
    }

    private static void setearBodyStaticLeft(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        Color colorBody = new Color(242, 242, 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        table.addCell(c);
    }

    private static void setearBodyStaticCenter(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        Color colorBody = new Color(242, 242, 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        table.addCell(c);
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

    private static void setearBodyData(String dato, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        c.setColspan(colum);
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

    private static void setearBodyDataPreface(Paragraph preface, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(preface);
        c.setColspan(colum);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void addEmptyLine(Paragraph paragraph, int number) {
        for (int i = 0; i < number; i++) {
            paragraph.add(new Paragraph(" "));
        }
    }

    private static void setearRowsColspanStatic(String dato, Integer row, Integer colum, PdfPTable table) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        Color colorBody = new Color(242, 242, 242);

        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        table.addCell(c);
    }

    private static void setearBodyRowsColspanStatic(String dato, Integer row, Integer colum, PdfPTable table) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        Color colorBody = new Color(242, 242, 242);

        c.setPadding(5);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        table.addCell(c);
    }

    private static void setearRowsColspanStaticRight(String dato, Integer row, Integer colum, PdfPTable table) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        Color colorBody = new Color(242, 242, 242);

        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);

        table.addCell(c);
    }

    private static void setearRowsColspanData(String dato, Integer row, Integer colum, PdfPTable table) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearRowsColspanDataRight(String dato, Integer row, Integer colum, PdfPTable table) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearRowsColspanDataLeft(String dato, Integer row, Integer colum, PdfPTable table) {

        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearBodyStaticLetraPequenio(String dato, Integer colum, PdfPTable table) {
        Font pequenio = new Font(Font.HELVETICA, 6,
                Font.BOLD);
        PdfPCell c = new PdfPCell(new Phrase(dato, pequenio));
        Color colorBody = new Color(242, 242, 242);
        c.setColspan(colum);
        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearDataStaticLetraPequenio(String dato, Integer colum, PdfPTable table) {
        Font pequenio = new Font(Font.HELVETICA, 6,
                Font.BOLD);
        PdfPCell c = new PdfPCell(new Phrase(dato, pequenio));
        c.setColspan(colum);
        c.setPadding(5);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearBodyDataSborder(String dato, Integer row, Integer colum, PdfPTable table) {
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
        c.setRowspan(row);
        c.setColspan(colum);
        c.setPadding(5);
        c.setBorder(0);
        c.setMinimumHeight(20);
        table.addCell(c);
    }


    private static void setearBodyDataTitleborder(String dato, Integer row, Integer colum, PdfPTable table) {
        Font subTituloTabla = new Font(Font.HELVETICA, 9f, Font.COURIER);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTituloTabla));
        c.setRowspan(row);
        c.setColspan(colum);
        c.setPadding(5);
        c.setBorder(0);
        c.setMinimumHeight(22);
        table.addCell(c);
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

    private static void setearBodyDataTitleborderAlign(String dato, Integer row, Integer colum, PdfPTable table) {
        Font subTituloTabla = new Font(Font.HELVETICA, 9f, Font.COURIER);
        PdfPCell c = new PdfPCell(new Phrase(dato, subTituloTabla));
        c.setRowspan(row);
        c.setColspan(colum);
        c.setPadding(5);
        c.setBorder(0);
        c.setMinimumHeight(22);
        c.setHorizontalAlignment(Element.ALIGN_JUSTIFIED);
        c.setVerticalAlignment(Element.ALIGN_JUSTIFIED);
        table.addCell(c);
    }

    private Integer sumaTotalArbolesExistentes(List<SolicitudPlantacionForestalDetalleEntity> listaEsp) {
        Integer suma = 0;
        for (SolicitudPlantacionForestalDetalleEntity element : listaEsp) {
            suma += element.getTotalArbolesExistentes();
        }
        return suma;
    }

    public static String sumAreaTotalHa(List<AreaBloqueEntity> data) {

        String numero = "";
        BigDecimal suma = new BigDecimal(0);

        for (AreaBloqueEntity e : data) {
            suma = suma.add(e.getArea() == null ? new BigDecimal(0) : e.getArea());
        }
        BigDecimal total = suma.setScale(4, RoundingMode.HALF_UP);

        return numero = total.toString();
    }

    public static String sumaAreaHa(List<OrdenamientoProteccionDetalleEntity> lista) {
        String numero = "";
        BigDecimal cont = new BigDecimal(0);

        for (OrdenamientoProteccionDetalleEntity e : lista) {
            cont = cont.add(e.getAreaHA() == null ? new BigDecimal(0) : e.getAreaHA());
        }
        BigDecimal total = cont.setScale(4, RoundingMode.HALF_UP);
        return numero = total.toString();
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

    private List<OrdenamientoProteccionDetalleEntity> calcularAreaTotalParcela(
            List<OrdenamientoProteccionDetalleEntity> lista) {
        BigDecimal bdSumaArea = BigDecimal.ZERO;
        for (OrdenamientoProteccionDetalleEntity e : lista) {
            bdSumaArea = bdSumaArea.add(e.getAreaHA());
        }
        for (OrdenamientoProteccionDetalleEntity e : lista) {
            if (e.getAreaHA() != null) {
                e.setAreaHAPorcentaje(
                        e.getAreaHA().multiply(new BigDecimal(100)).divide(bdSumaArea, 2, RoundingMode.HALF_UP));
            }
        }
        return lista;
    }

    private String marcarObjetivoEspecifico(String value, List<ObjetivoEspecificoManejoEntity> list) {
        String data = "";

        for (ObjetivoEspecificoManejoEntity e : list) {
            if (e.getIdTipoObjEspecifico().equals(value)) {
                data = "X";
                break;
            }
        }
        return data;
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

    private Double sumaAreaBosque(List<TipoBosqueEntity> lista){
        Double suma = 0.0;

        if(lista!=null && !lista.isEmpty()){
            for (TipoBosqueEntity e : lista) {
                suma += e.getArea();
            }
        }

        suma = Math.round(suma*100.0)/100.0;
        return suma;
    }

    private Double sumaAreaPorcentajeBosque(List<PlanManejoGeometriaDivisionAdmResponse> listTipoBosque){

        Double sumaTotal = 0.0;
        for (PlanManejoGeometriaDivisionAdmResponse e : listTipoBosque) {
            for (TipoBosqueEntity x : e.getTipoBosque()) {
                if(x.getArea()!=null){
                    sumaTotal += x.getArea();
                }
            }
        }
        sumaTotal = Math.round(sumaTotal*100.0)/100.0;
        return sumaTotal;
    }


    private Double sumaAreaPorcentajeBosque2(List<PlanManejoGeometriaDivisionAdmResponse> listTipoBosque){

        Double sumaTotal = 0.0;
        for (PlanManejoGeometriaDivisionAdmResponse e : listTipoBosque) {
            for (TipoBosqueEntity x : e.getTipoBosque()) {
                if(x.getArea()!=null){
                    sumaTotal += (x.getArea()/10000);
                }
            }
        }
        /*  sumaTotal = Math.round(sumaTotal*100.0)/100.0; */
        return sumaTotal;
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


    private Double sumaAreaPorcentajeParcela(List<ParcelaCorteDto> listParcela){
        Double sumaTotal = 0.0;
        for (ParcelaCorteDto e : listParcela) {
            for (TipoBosqueEntity x : e.getTipoBosques()) {
                if(x.getArea()!=null){
                    sumaTotal += x.getArea()/10000;
                }
            }
        }
        sumaTotal = Math.round(sumaTotal*100.0)/100.0;

        return sumaTotal;
    }

    private Double sumaAreaGeometria(List<PlanManejoGeometriaEntity> lista){
        Double sumaTotal = 0.0;
        for (PlanManejoGeometriaEntity e : lista) {
            if (e.getArea()!=null) {
                sumaTotal += e.getArea();
            }

        }
        return sumaTotal;
    }


    private Double calcularIndEntreArea(Integer individuo, BigDecimal area){

        if (individuo!=null && individuo>0 &&  area!=null && area.compareTo(BigDecimal.ZERO)==1 ) {

            BigDecimal ind = new BigDecimal(individuo);

            BigDecimal resul = ind.divide(area, 3, BigDecimal.ROUND_HALF_UP);


            return resul.doubleValue();
        }else{

            return 0.0;
        }
    }

    private String obtenerCuenca(CuencaDto cuenca, String idCuenca){
        String data ="";

        try {
            if (cuenca!=null && cuenca.getData()!=null && !cuenca.getData().isEmpty()) {
                List<CuencaDto.Data> d = cuenca.getData().stream()
                        .filter(c -> c.getCodigo().equals(idCuenca))
                        .collect(Collectors.toList());

                if (d!=null && !d.isEmpty()) {
                    data = d.get(0).getValor();
                }
            }
        } catch (Exception e) {
            data ="";
        }



        return data;
    }

    private String obtenerLinea(ProductoDto cuenca, String idProducto){
        String data ="";

        try {
            idProducto = idProducto.replaceAll("\\[", "");
            idProducto = idProducto.replaceAll("\\]", "");
            String [] parts = idProducto.split(",");

            if (parts!=null) {
                for (String string : parts) {

                    List<ProductoDto.Data> d = cuenca.getData().stream()
                            .filter(c -> c.getIdTipoProducto().equals(Integer.parseInt(string)))
                            .collect(Collectors.toList());

                    if (d!=null && !d.isEmpty()) {
                        data += d.get(0).getTipoProducto()+", ";
                    }
                }
            }

            if (data.length()>2) {
                data = data.substring(0, data.length()-2);
            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - obtenerLinea "+e.getMessage());
            data="";
        }
        return data;
    }

    private BigDecimal calcularAreaTotalUnidadFisiografica(List<InfBasicaAereaDetalleDto> lista){
        BigDecimal sumaTotal = BigDecimal.ZERO;
        for (InfBasicaAereaDetalleDto e : lista) {
            if (e.getAreaHa()!=null) {
                sumaTotal = sumaTotal.add(e.getAreaHa());
            }
        }
        return sumaTotal;
    }

    private BigDecimal calcularAreaTotalOrdenamientoProteccion(List<OrdenamientoProteccionDetalleEntity> lista){
        BigDecimal sumaTotal = BigDecimal.ZERO;
        for (OrdenamientoProteccionDetalleEntity e : lista) {
            if (e.getAreaHA()!=null) {
                sumaTotal = sumaTotal.add(e.getAreaHA());
            }
        }
        return sumaTotal;
    }

    private BigDecimal calcularAreaUnidadFisiografica(BigDecimal suma, BigDecimal area){
        BigDecimal resul = BigDecimal.ZERO;
        if (area!=null && suma.compareTo(BigDecimal.ZERO)>0) {
            area = area.multiply(new BigDecimal(100));
            resul = area.divide(suma, 2, BigDecimal.ROUND_HALF_UP);
        }
        return resul;
    }


    public void ampliarAnexo4SinRpta(Document document, DescargarPGMFDto obj, String codigoTipoPGMF) throws Exception {

        try {

            ResultEntity<?> data = repository.listarDetalleArchivo(obj.getIdPlanManejo(),"PGMF");
            List<PGMFArchivoEntity> lstresult = new ArrayList<>();

            if (data!=null && data.getIsSuccess()) {
                lstresult = (List<PGMFArchivoEntity>) data.getData();
            }

            lstresult = lstresult.stream()
                    .filter(c -> c.getCodigoSubTipoPGMF()!=null && c.getCodigoSubTipoPGMF().equals(codigoTipoPGMF))
                    .collect(Collectors.toList());

            PGMFArchivoEntity pg = new PGMFArchivoEntity();
            String respuesta = "N";
            if (lstresult!=null && !lstresult.isEmpty()) {
                pg = lstresult.get(0);
                respuesta = "S";
            }

            Paragraph preface = new Paragraph();
            preface.add(new Paragraph("      Se amplía información en el Anexo4: "+ (respuesta.equals("S")?"SI":"NO"), subTituloTabla));
            addEmptyLine(preface, 1);
            document.add(preface);

        }catch(Exception e){
            e.printStackTrace();
        }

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

    private String convertDoubleToTwoDecimals(Double d){

        String data = "";
        if (d!=null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.2f", d).toString();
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

    private String convertDoubleToFourDecimals(Double d){

        String data = "";
        if (d!=null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.4f", d).toString();
        }
        return data;
    }


    private String convertDoubleToFourDecimalsSm(Double d){

        String data = "";
        if (d!=null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.0000");
            data = formatter.format(d);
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



    private String convertBigDecimalToFourDecimals(BigDecimal d){
        String data = "";
        if (d!=null) {
            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data  = d.toString();
        }
        return data;
    }

    private String convertBigDecimalToFourDecimalsOrInteger(BigDecimal d){
        BigDecimal roundedNumber = d.stripTrailingZeros();
        if (roundedNumber.scale() > 0) {
            // Si el número tiene decimales, se redondea a 4 decimales
            return roundedNumber.setScale(4, RoundingMode.HALF_UP).toString();
        } else {
            // Si el número es entero, se devuelve tal cual
            return roundedNumber.toBigInteger().toString();
        }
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

    private String convertBigDecimalToThreeDecimals(BigDecimal d){

        String data = "";
        if (d!=null) {
            d = d.setScale(3, BigDecimal.ROUND_HALF_EVEN);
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
            log.error("ArchivoPGMFServiceImpl - createDescripcionSubTitulo "+e.getMessage());
            e.printStackTrace();
        }
    }

    private String buscarCodigoParametro(List<ParametroEntity> lista, String valorSecundario){

        String data = "";
        try {

            lista = lista.stream()
                    .filter(c -> c.getValorSecundario()!=null && c.getValorSecundario().equals(valorSecundario))
                    .collect(Collectors.toList());

            if (lista!=null && !lista.isEmpty()) {
                data = lista.get(0).getValorPrimario();
            }

        } catch (Exception e) {
            data = "";
        }
        return data;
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
            log.error("ArchivoPGMFServiceImpl - createSubTitulo "+e.getMessage());
            e.printStackTrace();
        }
    }

    private void createSubTitulo2(Document document, String numeroSubSubSeccion, String descripcion){

        try {

            PdfPTable tableTitulo = new PdfPTable(2);
            tableTitulo.setHorizontalAlignment(Element.ALIGN_LEFT);
            float[] medidaCeldasTitulo= {  0.10f, 1.40f };
            try {
                tableTitulo.setWidths(medidaCeldasTitulo);
            } catch (DocumentException e) {
            }
            tableTitulo.setWidthPercentage(95);

            setearBodyDataTitleborder(numeroSubSubSeccion, 1, 1, tableTitulo);
            setearBodyDataTitleborder(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo2 "+e.getMessage());
            e.printStackTrace();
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

    private void createSubTituloAlign(Document document, String numeroSubSubSeccion, String descripcion){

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
            setearBodyDataTitleborderAlign(descripcion, 1, 1, tableTitulo);
            document.add(tableTitulo);


        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createSubTitulo2 "+e.getMessage());
            e.printStackTrace();
        }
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
            log.error("ArchivoPGMFServiceImpl - createSubSubTitulo "+e.getMessage());
            e.printStackTrace();
        }
    }

}
