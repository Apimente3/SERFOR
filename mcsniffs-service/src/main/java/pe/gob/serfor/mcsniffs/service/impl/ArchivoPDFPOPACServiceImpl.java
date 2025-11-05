package pe.gob.serfor.mcsniffs.service.impl;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.*;
import org.apache.logging.log4j.LogManager;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.VerticeResponse;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.CoreCentral.CuencaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.RecursosForestalesMaderablesDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.RecursosForestalesMaderablesParcelaDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.RecursosForestalesMaderablesParcelaDetalleDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.N313_HU03.InfBasicaAereaDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Objetivo.ObjetivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.TipoBosquesResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.*;
import pe.gob.serfor.mcsniffs.repository.*;
import pe.gob.serfor.mcsniffs.service.*;
import pe.gob.serfor.mcsniffs.service.client.CoreCentralFeignPideApi;
import pe.gob.serfor.mcsniffs.service.client.FeignPideApi;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoGeometriaService;
import pe.gob.serfor.mcsniffs.service.util.DocUtil;

import java.awt.*;
import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Service("ArchivoPDFPOPACService")
public class ArchivoPDFPOPACServiceImpl implements ArchivoPDFPOPACService {

    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(ArchivoPDFPOPACServiceImpl.class);

    @Autowired
    private PlanManejoRepository planManejoRepository;

    @Autowired
    TituloHabilitantePersonaRepository planManejoTHRepository;

    @Autowired
    private InformacionGeneralDemaRepository infoGeneralDemaRepo;

    @Autowired
    InformacionGeneralRepository infoGeneralRepo;

    @Autowired
    private ActividadSilviculturalRepository actividadSilviculturalRepository;

    @Autowired
    private CronogramaActividesRepository cronograma;

    @Autowired
    CensoForestalRepository censoForestalDetalleRepo;

    @Autowired
    ZonificacionRepository zonificacionRepository;

    @Autowired
    private ObjetivoManejoService objetivoservice;

    @Autowired
    private InformacionBasicaRepository informacionBasicaRepository;

    @Autowired
    private ActividadAprovechamientoRepository actividadAprovechamientoRepository;

    @Autowired
    private ProteccionBosqueRepository proteccionBosqueRespository;

    @Autowired
    private MonitoreoRepository monitoreoRepository;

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
    private OrdenamientoProteccionRepository ordenamientoProteccionRepository;

    @Autowired
    private CensoForestalRepository censoForestalRepository;
    @Autowired
    private SistemaManejoForestalService sistemaManejoForestalService;

    @Autowired
    private PlanManejoGeometriaRepository planManejoGeometriaRepository;

    //@Autowired
    //private InformacionGeneralPopacService servicio;

    @Autowired
    private CoreCentralFeignPideApi coreCentralFeignPideApi;

    @Autowired
    private InventarioCensoForestalDetalleService service;

    @Autowired
    PlanManejoGeometriaService serviceGeometria;

    @Autowired
    private FeignPideApi feignPideApi;

    @Autowired
    private InventarioCensoForestalDetalleService inventarioCensoForestalDetalleService;

    @Autowired
    private PlanManejoService planManejoService;

    @Autowired
    private PlanManejoGeometriaService planManejoGeometriaService;

    @Autowired
    PlanManejoGeometriaService servicioPlanManejoGeometria;

    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
    Font titulo = new Font(Font.HELVETICA, 11f, Font.BOLD);
    Font subTitulo = new Font(Font.HELVETICA, 10f, Font.BOLD);
    static Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);
    Font cabecera = new Font(Font.HELVETICA, 9f, Font.BOLD);
    Font cabeceraPeque = new Font(Font.HELVETICA, 7f, Font.BOLD);
    Font subTituloTabla = new Font(Font.HELVETICA, 10f, Font.COURIER);
    Font subTitulo2 = new Font(Font.HELVETICA, 10f, Font.COURIER);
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
    public ByteArrayResource consolidadoPOPAC_PDF(Integer idPlanManejo, String token) throws Exception {
        File archivo = File.createTempFile("consolidadoPOPAC", ".pdf");
        FileOutputStream os = new FileOutputStream(archivo);
        return createPdfPOPAC(os, idPlanManejo, token, archivo);
    }

    public ByteArrayResource createPdfPOPAC(FileOutputStream os, Integer idPlanManejo, String token, File archivo) {
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        document.setMargins(60, 60, 40, 40);

        Document documentSec14 = new Document(PageSize.A4, 40, 40, 40, 40);
        documentSec14.setMargins(60, 60, 40, 40);
        Rectangle rectangle = new Rectangle(842.0F, 595.0F);
        rectangle = new Rectangle(842.0F, 595.0F);
        documentSec14.setPageSize(rectangle);
        Paragraph preface = new Paragraph();
        PdfPTable tableGlobal = null;

        try {
            String cabeceraPagina = "";
            String piePagina = "";
            PlanManejoEstadoEntity param = new PlanManejoEstadoEntity();
            param.setIdPlanManejo(idPlanManejo);
            param.setCodigoProceso("POPAC");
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

            InputStream inputStreamCaratula = obtenerArchivoporCodigo(idPlanManejo, "POPACCONSCAR");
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

            archivo = File.createTempFile("ConsolidadoPO_CCNN", ".pdf");
            os = new FileOutputStream(archivo);

            PdfWriter writer = PdfWriter.getInstance(document, os);
            //PdfPTable tableGlobal = null;
            //Paragraph preface = new Paragraph();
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

            Paragraph titlePara1 = new Paragraph("PLAN OPERATIVO DE COMUNIDADES NATIVAS", titulo);

            titlePara1.setAlignment(Element.ALIGN_CENTER);
            document.add(new Paragraph("\r\n\r\n"));
            document.add(new Paragraph(titlePara1));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("1. INFORMACION GENERAL", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table0 = createCodigoPlanManejo(writer, idPlanManejo);
            document.add(table0);
            document.add(new Paragraph("\r\n"));
            PdfPTable table1 = createTableInformacionGeneralPopac(writer, idPlanManejo, token);
            document.add(table1);
            document.add(new Paragraph("\r\n\r\n"));
            document.add(new Paragraph("\t\t2. RESUMEN DE ACTIVIDADES Y RECOMENDACIONES DEL PO ANTERIOR ", subTitulo));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t2.1. Resumen Actividades", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table222 = createResumenActividades(writer, idPlanManejo);
            document.add(table222);
            document.add(new Paragraph("\r\n"));
            PdfPTable table333 = createResumenActividadFrenteCortaPOCC(writer, idPlanManejo);
            document.add(table333);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t2.2. Balance de las actividades pasadas", subTitulo));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\tAspectos Positivos", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table4 = createResumenActividadesPositivos(writer, idPlanManejo);
            document.add(table4);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\tAspectos Negativos", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table5 = createResumenActividadesNegativos(writer, idPlanManejo);
            document.add(table5);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\tRecomendaciones", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table6 = createResumenActividadesRecomendaciones(writer, idPlanManejo);
            document.add(table6);

            document.add(new Paragraph("\r\n\r\n"));
            document.add(new Paragraph("3. OBJETIVOS", subTitulo));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("3.1 Objetivos Especificos (marca con 'x')", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table3 = createObjetivoEspecifico(writer, idPlanManejo);
            document.add(table3);

            document.add(new Paragraph("\r\n\r\n"));
            document.add(new Paragraph("4. INFORMACIÓN BÁSICA DEL ÁREA DE APROVECHAMIENTO ANUAL", subTitulo));
            document.add(new Paragraph("\r\n"));
            /*
             * document.add(new Paragraph(
             * "Se deben presentar como anexos los mapas del anexo 1 y 2 conteniendo la siguiente información,"
             * +
             * " de acuerdo al nivel de planificación o escala de aprovechamiento",
             * subTitulo));
             * document.add(new Paragraph("\r\n"));
             */

            document.add(new Paragraph("4.1. Ubicación y extensión del área de aprovechamiento", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table55 = createInfBasicaUbicacion(writer, idPlanManejo, token);
            document.add(table55);

            document.add(new Paragraph("\r\n"));
            document.add(
                    new Paragraph("\t\t4.2 Coordenadas UTM del área de aprovechamiento anual (Mapa 01)", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table9 = createInfBasicaCoor(writer, idPlanManejo);
            document.add(table9);

            document.add(new Paragraph("\r\n"));
            createSubTitulo(document, "4.3", "Tipos de bosque");
            createInfBasicaTipoBosque(document, idPlanManejo);

            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("4.4. Accesibilidad\n" +
                    "\n" +
                    "\t\ta) Rutas o vías de acceso y otra infraestructura en el área de aprovechamiento anual\n",
                    subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table8 = createInfBasica4(writer, idPlanManejo);
            document.add(table8);
            document.add(new Paragraph("\t\tb) Sistema de transporte de madera a utilizar\n", subTitulo));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t" + createInfBasica5(idPlanManejo), subTitulo2));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph(
                    "\t\tc) Medios de transporte a utilizar entre la PCA y el destino de la madera\n", subTitulo));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t" + createInfBasica6(idPlanManejo), subTitulo2));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t5. ACTIVIDADES DE APROVECHAMIENTO", subTitulo));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t5.1.\tDelimitación del área de aprovechamiento anual ", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table999 = createActAprovDeli(writer, idPlanManejo);
            document.add(table999);
            document.add(new Paragraph("\t\tDistancia entre trochas de orientacion (m) ", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table99 = createActAprovDeliDistancia(writer, idPlanManejo);
            document.add(table99);
            document.add(new Paragraph("\t\t5.2. Censo comercial ", subTitulo2));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t5.2.1.\tMetodología ", subTitulo2));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph(
                    "\t\tMetodología utilizada como: tamaño de fajas, distanciamiento entre fajas, otros. ",
                    subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table200 = createEspeciesAprove1(writer, idPlanManejo);
            document.add(table200);
            document.add(new Paragraph("\t\tCuadro de especies censadas", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table100 = createEspeciesAprove(writer, idPlanManejo);
            document.add(table100);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t5.2.2.\tResultados ", subTitulo2));
            document.add(new Paragraph("\r\n"));

            PdfPTable table101 = createCensoResultadosAprov(writer, idPlanManejo);
            document.add(table101);
            document.add(new Paragraph("\r\n"));
            PdfPTable table102 = createCensoResultadosAprovTabla(writer, idPlanManejo);
            document.add(table102);

            // createSubSubTitulo(document, "6.1.6", "Resultados de recursos forestales
            // maderables");
            createActividadAprovechamientoRecursosMPOCC(document, idPlanManejo);

            document.add(new Paragraph("\t\t5.3 Planificación y construcción de infraestructura de aprovechamiento ",
                    subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table103 = createActAprovPlani(writer, idPlanManejo);
            document.add(table103);
            document.add(new Paragraph("\r\n\r\n"));
            document.add(new Paragraph("\t\t5.4. Operaciones de corta", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table104 = createActAprovPOACOperaCorta(writer, idPlanManejo);
            document.add(table104);
            document.add(new Paragraph("\r\n\r\n"));
            document.add(new Paragraph("\t\t5.5.\tOperaciones de arrastre y transporte", subTitulo2));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t5.5.1.\tOperaciones de arrastre", subTitulo2));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t" + createActAprovMarcado1(idPlanManejo), subTitulo2));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t" + createActAprovMarcado2(idPlanManejo), subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table105 = createActAprovPOACArras(writer, idPlanManejo);
            document.add(table105);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t5.5.2.\tOperaciones de Transporte", subTitulo2));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t" + createActAprovMarcado3(idPlanManejo), subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table106 = createActAprovPOACTrans(writer, idPlanManejo);
            document.add(table106);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t5.6.\tProcesamiento Local", subTitulo2));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\r\n"));
            PdfPTable table107 = createActAprovPOACProce(writer, idPlanManejo);
            document.add(table107);
            createSubSubTitulo(document, "5.7", "Carga de Censo no maderable");
            createInventarioFinesAprovechamientoNoMaderables_5_7(document, idPlanManejo);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t6. ACTIVIDADES SILVICULTURALES", subTitulo));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t6.1 Aplicación de Tratamientos Silviculturales", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table108 = createActividadSilviculturalAplicacionPOAC(writer, idPlanManejo);
            document.add(table108);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t6.2 Reforestación", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table109 = createActividadSilviculturalReforestacionPOAC(writer, idPlanManejo);
            document.add(table109);

            document.add(new Paragraph("\r\n\r\n"));
            document.add(new Paragraph("\t\t7. PROTECCIÓN DEL BOSQUE", subTitulo));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t7.1 Demarcación y mantenimiento de linderos", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table110 = createProteccionBosquePOAC0(writer, idPlanManejo);
            document.add(table110);
            document.add(new Paragraph("\r\n"));
            PdfPTable table111 = createProteccionBosquePOAC1(writer, idPlanManejo);
            document.add(table111);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t7.2 \tEvaluación de Impacto Ambiental", subTitulo2));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t7.2.1.\tModelo de Matriz de identificación de Impactos Ambientales",
                    subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table112 = createProteccionBosquePOAC2(writer, idPlanManejo);
            document.add(table112);

            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t7.2.2.\tPlan de gestión ambiental", subTitulo2));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t* Programa preventivo - corrector", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table113 = createProteccionBosquePOAC3(writer, idPlanManejo);
            document.add(table113);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t* Programa de Vigilancia y Seguimiento", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table114 = createProteccionBosquePOAC4(writer, idPlanManejo);
            document.add(table114);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t* Programas de Contingencias Ambientales", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table115 = createProteccionBosquePOAC5(writer, idPlanManejo);
            document.add(table115);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t8. MONITOREO", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table116 = createMonitoreoPOAC(writer, idPlanManejo);
            document.add(table116);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t9. PARTICIPACIÓN COMUNAL", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table117 = createParticipacionComunalPOAC(writer, idPlanManejo);
            document.add(table117);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t10. CAPACITACIÓN", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table118 = createCapacitacionPOAC(writer, idPlanManejo);
            document.add(table118);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t11. ORGANIZACIÓN PARA EL DESARROLLO DE LA ACTIVIDAD", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table119 = createActividadSilviculturalOrganizPOAC(writer, idPlanManejo);
            document.add(table119);

            Rectangle two = new Rectangle(842.0F, 595.0F);
            document.setPageSize(two);
            document.setMargins(40, 40, 40, 40);
            document.newPage();

            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\t12. RENTABILIDAD DEL PLAN FORESTAL", subTitulo));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph(
                    "\t\tPresentar el flujo de caja o balance mensual de ingresos y costos de las actividades de manejo\n"
                            +
                            "forestal, previstas en el POA. ",
                    contenido));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\tINGRESOS", subTitulo2));
            document.add(new Paragraph("\r\n\r\n"));
            PdfPTable table30 = createRentabilidadIngresos(writer, idPlanManejo);
            document.add(table30);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("\t\tEGRESOS", subTitulo2));
            document.add(new Paragraph("\r\n"));
            PdfPTable table31 = createRentabilidadEgresos(writer, idPlanManejo);
            document.add(table31);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("UTILIDAD TOTAL", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable tableUtilidadTotal = createRentabilidadUtilidad(writer, idPlanManejo);
            document.add(tableUtilidadTotal);

            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("RENTABILIDAD TOTAL", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable tableRentabilidadTotal = createRentabilidadTotal(writer, idPlanManejo);
            document.add(tableRentabilidadTotal);
            document.add(new Paragraph("\r\n"));

            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("13.\tCRONOGRAMA DE ACTIVIDADES", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table34 = createCronogramaActividadesPOPACAnios(writer, idPlanManejo);
            document.add(table34);

            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("14: ASPECTOS COMPLEMENTARIOS", subTitulo));
            document.add(new Paragraph("\r\n"));
            PdfPTable table37 = createAspectosCompPGMFA(writer, idPlanManejo);
            document.add(table37);
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("15: ANEXOS", subTitulo));
            document.add(new Paragraph("\r\n"));
            document.add(new Paragraph("Anexo 1:", subTitulo));
            document.add(new Paragraph("\r\n"));

            document.close();
            os.flush();
            os.close();

            byte[] fileContent = Files.readAllBytes(archivo.toPath());
            InputStream is = new ByteArrayInputStream(fileContent);
            //List<InputStream> list = new ArrayList<InputStream>();
            list.add(is);

            InputStream inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "POPACANAN1MAPA1");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }

            inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "POPACANAN1MAPA2");
            if (inputStreamMapa!=null) { list.add(inputStreamMapa); }

            File sec14 = File.createTempFile("sec14", ".pdf");
            FileOutputStream os14 = new FileOutputStream(sec14);

            PdfWriter writerSec14 = PdfWriter.getInstance(documentSec14, os14);
            documentSec14.open();

            documentSec14.add(new Paragraph("\t\tAnexos 2: Censo Comercial", subTitulo));
            documentSec14.add(new Paragraph("\r\n"));
            PdfPTable table344 = createAnexos2(writer, idPlanManejo);
            documentSec14.add(table344);
            documentSec14.add(new Paragraph("\r\n"));
            createSubTitulo(documentSec14, "", "Anexo 4: Aprovechamiento de recursos no maderables");
            anexosResultadoAnexo4(documentSec14, idPlanManejo);

            createSubSubTitulo(documentSec14, "", "Anexo 5");
            createSubSubTitulo(documentSec14, "", "Listado de archivos adjuntos donde se ha activado el check para adjuntar anexo");

            pintarTablaAnexoComplementario(documentSec14, idPlanManejo,"POPAC","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");


            documentSec14.close();
            os14.flush();
            os14.close();

            /* se convierte el pdf generado para unir con otros pdf */
            byte[] fileContentSec14 = Files.readAllBytes(sec14.toPath());
            InputStream isSec14 = new ByteArrayInputStream(fileContentSec14);
            list.add(isSec14);

            /*DOCUMENTOS PDF_SECCION Documentos Complementarios*/
            List<PlanManejoArchivoEntity> inputStreamDocComplement = obtenerArchivosAnexoComplementario(idPlanManejo,"POPAC","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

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

    private InputStream analisisImpactoAmbientalTab16_1(Integer idPlanManejo, String idTipoDocumento) throws Exception {
        InputStream inputStream = null;
        Image imagen = null;
        try {

            ResultClassEntity<List<PlanManejoArchivoDto>> result = planManejoService
                    .listarPlanManejoListar(idPlanManejo, null, idTipoDocumento, "POPAC", null);

            List<PlanManejoArchivoDto> data = new ArrayList<>();
            PlanManejoArchivoDto o = new PlanManejoArchivoDto();

            if (result != null && result.getSuccess() && result.getData() != null) {
                data = (List<PlanManejoArchivoDto>) result.getData();
                data = data.stream().filter(t -> t.getTipoDocumento().equals(idTipoDocumento))
                        .collect(Collectors.toList());
                o = data.size() > 0 ? data.get(0) : null;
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

    public PdfPTable createCodigoPlanManejo(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        float[] values = new float[2];
        values[0] = 40;
        values[1] = 150;
        table.setWidths(values);
        PdfPCell cell;
        int size = 20;

        cell = new PdfPCell(new Paragraph("Plan Operativo N°: ", subTitulo));
        cell.setFixedHeight(size);
        cell.setBorder(0);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph(idPlanManejo.toString(), subTitulo2));
        cell.setFixedHeight(size);
        cell.setBorder(0);
        table.addCell(cell);
        return table;
    }


    public PdfPTable createTableInformacionGeneralPopac(PdfWriter writer, Integer idPlanManejo, String token)
            throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(2);// Genera una tabla de dos columnas
        PdfPCell cell;
        int size = 25;
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo2 = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        // 1 - Información general
        //InformacionGeneralDEMAEntity o = new InformacionGeneralDEMAEntity();
        //o.setIdPlanManejo(idPlanManejo);
        //o.setCodigoProceso("POPAC");
        //o = infoGeneralDemaRepo.listarInformacionGeneralDema(o).getData() != null
        //        ? infoGeneralDemaRepo.listarInformacionGeneralDema(o).getData().size() > 0
        //                ? infoGeneralDemaRepo.listarInformacionGeneralDema(o).getData().get(0)
        //                : null
        //        : null;

        //ResultClassEntity resultClassEntity = servicio.obtenerPorPlanManejo(idPlanManejo);
        //InformacionGeneralPopacResponse dto = new InformacionGeneralPopacResponse();
        //String comunidad = "";
        //if (resultClassEntity.getData() != null) {
        //    dto = (InformacionGeneralPopacResponse) resultClassEntity.getData();
        //}

        /* Obtener el nombre del regente */
        //String nombreCompletoRegente = "";
        //String licenciaRegente = "";
        /*if (o != null && o.getRegente() != null) {

            try {
                ConsultaInfractorDto dtoInfra = new ConsultaInfractorDto();
                ConsultarRegenteDto consulregente = feignPideApi.consultarRegente(token, dtoInfra);

                if (consulregente != null && consulregente.getDataService() != null) {
                    for (ConsultarRegenteDto.Regente i : consulregente.getDataService()) {
                        if (i.getId().equals(o.getRegente().getIdRegente())) {
                            nombreCompletoRegente = i.getNombres() + " " + i.getApellidos();
                            licenciaRegente = i.getNumeroLicencia();
                            break;
                        }
                    }
                }
            } catch (Exception e) {
                log.error("ArchivoPGMFServiceImpl - informacionGeneral - consultarRegente " + e.getMessage());
            }
        }*/

        InformacionGeneralDto info = new InformacionGeneralDto();
        InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
        oip.setIdPlanManejo(idPlanManejo);
        var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
        if(listInfo!=null && !listInfo.isEmpty()){
            info = listInfo.get(0);
        }

        cell = new PdfPCell(new Paragraph("1.1 Del Titular del Permiso", subTitulo));
        cell.setColspan(2);
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("Nombre de la comunidad: ", contenido));
        cell.setFixedHeight(40);
        table.addCell(cell);
        if (info != null) {
            cell = new PdfPCell(
                    new Paragraph(info.getNombreTitular() != null ? info.getNombreTitular() : "", contenido));
        } else {
            cell = new PdfPCell(new Paragraph("", contenido));
        }
        cell.setFixedHeight(40);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("Nombre del Jefe  o representante legal: ", subTitulo2));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (info != null) {
            cell = new PdfPCell(new Paragraph(
                    toString(info.getNombreRepresentante() != null ? info.getNombreRepresentante() : ""),
                    contenido));
        } else {
            cell = new PdfPCell(new Paragraph("", contenido));
        }
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1.2. Del aprovechamiento", subTitulo));
        cell.setColspan(2);
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("Nombre de la empresa o extractor: ", subTitulo2));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getNombreEmpresaContTercero() != null ? info.getNombreEmpresaContTercero()  : "", contenido));
        } else {
            cell = new PdfPCell(new Paragraph("", contenido));
        }
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("Departamento: ", subTitulo2));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getDepartamentoTH(), contenido));
        } else {
            cell = new PdfPCell(new Paragraph("", contenido));
        }
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("Provincia: ", subTitulo2));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getProvinciaTH(), contenido));
        } else {
            cell = new PdfPCell(new Paragraph("", contenido));
        }
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Distrito: ", subTitulo2));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getDistritoTH(), contenido));
        } else {
            cell = new PdfPCell(new Paragraph("", contenido));
        }
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("Ing. Forestal que elaboró el PO: ", subTitulo2));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getNombreRegenteForestal(), contenido));
        } else {
            cell = new PdfPCell(new Paragraph("", contenido));
        }
        cell.setFixedHeight(size);
        table.addCell(cell);
        /*
         * cell = new PdfPCell(new
         * Paragraph("Certificado de habilitación del Ing Forestal: ", subTitulo2));
         * cell.setFixedHeight(size);
         * table.addCell(cell);
         * List<PlanManejoArchivoDto> listarPlanManejoListar =
         * planManejoRepository.listarPlanManejoListar(idPlanManejo,
         * null, "POACIGCH", "POPAC", null);
         * if (listarPlanManejoListar.size() > 0) {
         * for (PlanManejoArchivoDto detalle : listarPlanManejoListar) {
         * cell = new PdfPCell(new Paragraph(detalle.getNombre() != null ?
         * detalle.getNombre() : "", contenido));
         * }
         * } else {
         * cell = new PdfPCell(new Paragraph("", contenido));
         * }
         * cell.setFixedHeight(size);
         * table.addCell(cell);
         */

        cell = new PdfPCell(
                new Paragraph("N° de Inscripción de Registro de Regente ", subTitulo2));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (info != null ) {
            cell = new PdfPCell(new Paragraph(info.getNumeroInscripcionRegistroRegente(), contenido));
        } else {
            cell = new PdfPCell(new Paragraph("", contenido));
        }
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("Año del PO: ", subTitulo2));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (info != null) {
            cell = new PdfPCell(new Paragraph(info.getDuracion() != null ? info.getDuracion().toString() : "", contenido));
        } else {
            cell = new PdfPCell(new Paragraph("", contenido));
        }
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("Fecha presentación del PO: ", subTitulo2));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (info != null) {
            cell = new PdfPCell(new Paragraph(
                    info.getFechaPresentacion() != null ? formatter.format(info.getFechaPresentacion()) : "",
                    contenido));
        } else {
            cell = new PdfPCell(new Paragraph("", contenido));
        }
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("Área de aprovechamiento: ", subTitulo2));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (info != null) {
            cell = new PdfPCell(new Paragraph(
                    info.getAreaTotal() != null ? convertBigDecimalToFourDecimalsSm(info.getAreaTotal()) : "", contenido));
        } else {
            cell = new PdfPCell(new Paragraph("", contenido));
        }
        cell.setFixedHeight(size);
        table.addCell(cell);

        return table;
    }
    /*
    public PdfPTable createObjetivoGeneral(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(1);// Genera una tabla de dos columnas
        PdfPCell cell;
        int size = 25;
        Font contenido = new Font(Font.HELVETICA, 11f, Font.COURIER);

        // 2 - Objetivos de Manejo
        ObjetivoManejoEntity objetivo = new ObjetivoManejoEntity();
        ResultEntity<ObjetivoDto> lstObjetivos = objetivoservice.listarObjetivos("POPAC", idPlanManejo);

        int contador = 0;
        if (lstObjetivos.getData().size() > 0) {
            for (ObjetivoDto ob : lstObjetivos.getData()) {
                if (contador == 0) {
                    cell = new PdfPCell(
                            new Paragraph(ob.getDescripcion() != null ? ob.getDescripcion() : "", contenido));
                    cell.setFixedHeight(70);
                    table.addCell(cell);
                } else {
                    break;
                }

                contador++;
            }
        }

        return table;
    }*/
    /*
    public PdfPTable createObjetivoGeneralSN(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(1);// Genera una tabla de dos columnas
        PdfPCell cell;
        int size = 25;
        Font contenido = new Font(Font.HELVETICA, 11f, Font.COURIER);

        // 2 - Objetivos de Manejo
        ObjetivoManejoEntity objetivo = new ObjetivoManejoEntity();
        ResultEntity<ObjetivoDto> lstObjetivos = objetivoservice.listarObjetivos("POPAC", idPlanManejo);
        String observacionS = "", observacionN = "";
        int contador = 0;
        if (lstObjetivos.getData().size() > 0) {
            for (ObjetivoDto ob : lstObjetivos.getData()) {
                if (contador == 0) {
                    observacionS = ob.getObservacionCabera().equals("S") ? "(X)" : "()";
                    observacionN = ob.getObservacionCabera().equals("N") ? "(X)" : "()";
                    cell = new PdfPCell(
                            new Paragraph("Ampliar información que sustente la elección del objetivo específico: SI "
                                    + observacionS + "\t\t\t NO " + observacionN, contenido));
                    cell.setFixedHeight(40);
                    cell.setBorder(0);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(
                            ob.getDetalleCabera() != null ? ob.getDetalleCabera().toString() : "", contenido));
                    cell.setFixedHeight(80);
                    table.addCell(cell);
                } else {
                    break;
                }

                contador++;
            }
        }

        return table;
    }*/

    public PdfPTable createObjetivoEspecifico(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        float[] values = new float[3];
        values[0] = 110;
        values[1] = 30;
        values[2] = 130;
        table.setWidths(values);
        PdfPCell cell;
        int size = 40;
        Font titulo = new Font(Font.HELVETICA, 11f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font contenido = new Font(Font.HELVETICA, 10f, Font.COURIER);
        // 2 - Objetivos de Manejo
        ResultEntity<ObjetivoDto> lstObjetivos = objetivoservice.listarObjetivos("POPAC", idPlanManejo);

        cell = new PdfPCell(new Paragraph("Productos a obtener del manejo ", titulo));
        cell.setColspan(3);
        cell.setFixedHeight(20);
        table.addCell(cell);

        if (lstObjetivos.getData().size() > 0) {
            java.util.List<ObjetivoDto> maderables = lstObjetivos.getData().stream()
                    .filter(m -> m.getDetalle().equals("Maderable"))
                    .collect(Collectors.toList());
            if (maderables.size() > 0) {
                cell = new PdfPCell(new Paragraph("Maderable", subTitulo));
                cell.setRowspan(maderables.size());
                cell.setFixedHeight(size);
                table.addCell(cell);
                String marcaM = "";
                for (ObjetivoDto obM : maderables) {
                    if (obM.getActivo().equals("A")) {
                        marcaM = "(X)";
                    } else {
                        marcaM = "";
                    }
                    cell = new PdfPCell(new Paragraph(marcaM, contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                    cell = new PdfPCell(new Paragraph(obM.getDescripcionDetalle(), contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                }
            }

            List<ObjetivoDto> NMaderables = lstObjetivos.getData().stream()
                    .filter(m -> m.getDetalle().equals("No Maderable"))
                    .collect(Collectors.toList());
            if (NMaderables.size() > 0) {
                cell = new PdfPCell(new Paragraph("No Maderable", subTitulo));
                cell.setRowspan(NMaderables.size());
                cell.setFixedHeight(size);
                table.addCell(cell);
                String marcaNM = "";
                for (ObjetivoDto obNM : NMaderables) {
                    if (obNM.getActivo().equals("A")) {
                        marcaNM = "(X)";
                    } else {
                        marcaNM = "";
                    }
                    cell = new PdfPCell(new Paragraph(marcaNM, contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                    cell = new PdfPCell(new Paragraph(obNM.getDescripcionDetalle(), contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                }
            }
        }

        return table;
    }

    public PdfPTable createInfBasica1(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 3 -INFORMACION BASICA DEL AREA DE MANEJO
        // 3.1
        List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository
                .listarInfBasicaAerea("POPAC", idPlanManejo, "POPACINFBAAFUEAA");

        cell = new PdfPCell(new Paragraph("Vertice", cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Coordenadas UTM", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Este", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Norte", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (lstInfoAreaAcreditacionTerritorio != null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAcreditacionTerritorio) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getPuntoVertice() != null ? detalle.getPuntoVertice() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getCoordenadaEste() != null ? detalle.getCoordenadaEste().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getCoordenadaNorte() != null ? detalle.getCoordenadaNorte().toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getReferencia() != null ? detalle.getReferencia() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createInfBasica2(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 3 -INFORMACION BASICA DEL AREA DE MANEJO
        // 3.2
        List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository
                .listarInfBasicaAerea("POPAC", idPlanManejo, "POPACINFBASUUMF");

        cell = new PdfPCell(new Paragraph("Anexo", cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Vertice", cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Coordenadas UTM", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(40);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Este", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Norte", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (lstInfoAreaAcreditacionTerritorio != null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAcreditacionTerritorio) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getDescripcion() != null ? detalle.getDescripcion() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getPuntoVertice() != null ? detalle.getPuntoVertice() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getCoordenadaEste() != null ? detalle.getCoordenadaEste().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getCoordenadaNorte() != null ? detalle.getCoordenadaNorte().toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getReferencia() != null ? detalle.getReferencia() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createInfBasica3(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 3 -INFORMACION BASICA DEL AREA DE MANEJO
        // 3.3
        List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository
                .listarInfBasicaAerea("POPAC", idPlanManejo, "POPACINFBAZIUMF");

        cell = new PdfPCell(new Paragraph("Zonificación de la UMF", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(4);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Categoría", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Area (ha)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("%", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        size = 40;
        double totalArea = 0.00, totalPorc = 0.00;
        double numero, numeroPor;
        // System.out.printf("El número originalmente es: %f\n", numero);
        double parteDecimal, parteDecimalPor; // Lo que sobra de dividir al número entre 1
        double parteEntera, parteEnteraPor; // Le quitamos la parte decimal usando una resta
        // System.out.printf("Parte entera: %f. Parte decimal: %f\n", parteEntera,
        // parteDecimal);
        if (lstInfoAreaAcreditacionTerritorio != null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAcreditacionTerritorio) {
                if (!detalle.getCodSubInfBasicaDet().equals("POPACINFBAZIUMFTOT")
                        && !detalle.getCodSubInfBasicaDet().equals("PMFICINFBAZIUMFTOT")) {
                    totalArea += detalle.getAreaHa() != null ? detalle.getAreaHa().doubleValue() : 0.00;
                    totalPorc += detalle.getAreaHaPorcentaje() != null ? detalle.getAreaHaPorcentaje().doubleValue()
                            : 0.00;

                    cell = new PdfPCell(
                            new Paragraph(detalle.getActividad() != null ? detalle.getActividad() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getAreaHa() != null
                            ? String.valueOf(redondearDecimales(detalle.getAreaHa().doubleValue(), 3))
                            : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(detalle.getAreaHaPorcentaje() != null
                            ? String.valueOf(redondearDecimales(detalle.getAreaHaPorcentaje().doubleValue(), 3))
                            : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(
                            detalle.getObservaciones() != null ? detalle.getObservaciones() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                }
            }
            cell = new PdfPCell(new Paragraph("Total área de zonificación", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(redondearDecimales(totalArea, 3), contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(redondearDecimales(totalPorc, 3), contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
        }

        return table;
    }

    public PdfPTable createInfBasica4(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 40;

        // 4 -INFORMACION BASICA DEL AREA DE MANEJO
        // 4.4
        List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository
                .listarInfBasicaAerea("POPAC", idPlanManejo, "POPACINFBAAFA");

        size = 70;
        if (lstInfoAreaAcreditacionTerritorio != null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAcreditacionTerritorio) {
                cell = new PdfPCell(
                        new Paragraph(detalle.getActividad() != null ? detalle.getActividad() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }
        return table;
    }

    public PdfPTable createInfBasica5(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 40;

        // 3 -INFORMACION BASICA DEL AREA DE MANEJO
        // 3.4
        List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository
                .listarInfBasicaAerea("POPAC", idPlanManejo, "POPACINFBAAFA");

        size = 70;
        if (lstInfoAreaAcreditacionTerritorio != null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAcreditacionTerritorio) {
                cell = new PdfPCell(
                        new Paragraph(detalle.getActividad() != null ? detalle.getActividad() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }
        return table;
    }

    public String createInfBasica5(Integer idPlanManejo) throws Exception {

        String response = "";

        List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository
                .listarInfBasicaAerea("POPAC", idPlanManejo, "POPACINFBAAFA");

        String fluvial = "FLU";
        String terrestre = "TER";
        String mixto = "MIX";
        if (lstInfoAreaAcreditacionTerritorio != null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAcreditacionTerritorio) {
                if (detalle.getDescripcion() != null) {
                    if (detalle.getDescripcion().contains(fluvial)) {
                        response = "Fluvial (X)  ";
                    } else {
                        response = "Fluvial ()  ";
                    }
                    if (detalle.getDescripcion().contains(terrestre)) {
                        response += "Terrestre (X) ";
                    } else {
                        response += "Terrestre () ";
                    }

                    if (detalle.getDescripcion().contains(mixto)) {
                        response += "Mixto (fluvial y terrestre) (X) ";
                    } else {
                        response += "Mixto (fluvial y terrestre) () ";
                    }
                } else {
                    response = "Fluvial ()    Terrestre ()    Mixto (fluvial y terrestre) ()";
                }
            }

        } else {
            response = "Fluvial ()    Terrestre ()    Mixto (fluvial y terrestre) ()";
        }
        return response;
    }

    public String createInfBasica6(Integer idPlanManejo) throws Exception {

        String response = "";

        List<InfBasicaAereaDetalleDto> lstInfoAreaAcreditacionTerritorio = informacionBasicaRepository
                .listarInfBasicaAerea("POPAC", idPlanManejo, "POPACINFBAAFA");

        String flotacion = "FLO";
        String chatas = "CHA";
        String camion = "CAM";
        String otro = "OTRO";
        if (lstInfoAreaAcreditacionTerritorio != null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaAcreditacionTerritorio) {
                if (detalle.getMedioTransporte() != null) {
                    if (detalle.getMedioTransporte().contains(flotacion)) {
                        response = "Flotación (X)  ";
                    } else {
                        response = "Flotación ()  ";
                    }
                    if (detalle.getMedioTransporte().contains(chatas)) {
                        response += "Chatas (X) ";
                    } else {
                        response += "Chatas () ";
                    }

                    if (detalle.getMedioTransporte().contains(camion)) {
                        response += "Camión (X)";
                    } else {
                        response += "Camión ()";
                    }

                    if (detalle.getMedioTransporte().contains(otro)) {
                        if (detalle.getJustificacion() != null && !detalle.getJustificacion().isEmpty()) {
                            response += "\r\nOtros (X): " + detalle.getJustificacion();
                        } else {
                            response += "\r\nOtros (X) ";
                        }
                    } else {
                        response += "\r\nOtros () ";
                    }
                } else {
                    response = "Flotación ()    Chatas ()    Camión ()    Otros ()";
                }
            }

        } else {
            response = "Flotación ()    Chatas ()    Camión ()    Otros ()";
        }
        return response;
    }

    public PdfPTable createAspectosFisicos1(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        PdfPTable table1 = new PdfPTable(1);
        PdfPTable table2 = new PdfPTable(1);
        PdfPTable table3 = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 4- ASPECTOS FISICOS POPACAF
        List<InfBasicaAereaDetalleDto> lstInfoBasica = informacionBasicaRepository.listarInfBasicaAerea("POPAC",
                idPlanManejo, "POPACINFBAAFHUMF");

        cell = new PdfPCell(new Paragraph("Hidrografia de la UMF", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(3);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Rio", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Quebrada", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Cocha", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        String comunidad = "";
        if (lstInfoBasica != null) {

            for (InfBasicaAereaDetalleDto detalle1 : lstInfoBasica) {
                comunidad = detalle1.getComunidad() != null ? detalle1.getComunidad() : "";
            }
            if (!comunidad.equals("NO HAY DATA EN EL PLAN PADRE")) {
                // 4.1 - HIDROGRAFIA 9 POPACAF POPACAFHUMF
                List<InfBasicaAereaDetalleDto> lstInfoBasicaHID = lstInfoBasica.stream()
                        .filter(p -> p.getCodInfBasicaDet().equals("POPACINFBAAFHUMF"))
                        .collect(Collectors.toList());
                if (lstInfoBasicaHID != null) {
                    List<InfBasicaAereaDetalleDto> lstInfoBasicaHIDDet = lstInfoBasica.stream()
                            .filter(p -> p.getDescripcion() != null).collect(Collectors.toList());

                    if (lstInfoBasicaHIDDet != null) {
                        List<InfBasicaAereaDetalleDto> lstInfoBasicaRio = lstInfoBasicaHIDDet.stream()
                                .filter(p -> p.getDescripcion().equals("Rio")).collect(Collectors.toList());
                        if (lstInfoBasicaRio != null) {
                            for (InfBasicaAereaDetalleDto detalle : lstInfoBasicaRio) {
                                cell = new PdfPCell(new Paragraph(
                                        detalle.getNombreRio() != null ? detalle.getNombreRio() : "", contenido));
                                cell.setFixedHeight(size);
                                table1.addCell(cell);
                            }

                        } else {
                            cell = new PdfPCell(new Paragraph("", contenido));
                            cell.setFixedHeight(size);
                            table1.addCell(cell);
                            // size=20;
                        }

                        List<InfBasicaAereaDetalleDto> lstInfoBasicaQuebrada = lstInfoBasicaHIDDet.stream()
                                .filter(p -> p.getDescripcion().equals("Quebradas")).collect(Collectors.toList());
                        if (lstInfoBasicaQuebrada != null) {
                            for (InfBasicaAereaDetalleDto detalle : lstInfoBasicaQuebrada) {
                                cell = new PdfPCell(new Paragraph(
                                        detalle.getNombreQuebrada() != null ? detalle.getNombreQuebrada() : "",
                                        contenido));
                                cell.setFixedHeight(size);
                                table2.addCell(cell);
                            }
                        } else {
                            cell = new PdfPCell(new Paragraph("", contenido));
                            cell.setFixedHeight(size);
                            table2.addCell(cell);
                        }

                        List<InfBasicaAereaDetalleDto> lstInfoBasicaCocha = lstInfoBasicaHIDDet.stream()
                                .filter(p -> p.getDescripcion().equals("Cochas")).collect(Collectors.toList());
                        if (lstInfoBasicaCocha != null) {
                            for (InfBasicaAereaDetalleDto detalle : lstInfoBasicaCocha) {
                                cell = new PdfPCell(new Paragraph(
                                        detalle.getNombreLaguna() != null ? detalle.getNombreLaguna() : "", contenido));
                                cell.setFixedHeight(size);
                                table3.addCell(cell);
                            }
                        } else {
                            cell = new PdfPCell(new Paragraph("", contenido));
                            cell.setFixedHeight(size);
                            table3.addCell(cell);
                        }

                        if (lstInfoBasicaRio.size() > lstInfoBasicaQuebrada.size()) {
                            size = size * lstInfoBasicaRio.size();
                        } else if (lstInfoBasicaRio.size() < lstInfoBasicaQuebrada.size()) {
                            size = size * lstInfoBasicaQuebrada.size();
                        } else {
                            size = size * lstInfoBasicaCocha.size();
                        }

                        // cell = new PdfPCell(table1);
                        // cell.setFixedHeight(size);
                        table.addCell(table1);

                        // cell = new PdfPCell(table2);
                        // cell.setFixedHeight(size);
                        table.addCell(table2);

                        // cell = new PdfPCell(table3);
                        // cell.setFixedHeight(size);
                        table.addCell(table3);
                    }
                }
            }

        }

        return table;
    }

    public PdfPTable createAspectosFisicos2(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 4- ASPECTOS FISICOS POPACAF
        List<InfBasicaAereaDetalleDto> lstInfoBasica = informacionBasicaRepository.listarInfBasicaAerea("POPAC",
                idPlanManejo, "POPACINFBAAFFUMF");

        cell = new PdfPCell(new Paragraph("Fisiografía de la UMF", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(4);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Unidad Fisiográfica", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Área", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("%", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        int i = 0;
        double totalArea = 0.00, totalPorc = 100.00;
        String comunidad = "";
        if (lstInfoBasica != null) {

            for (InfBasicaAereaDetalleDto detalle1 : lstInfoBasica) {
                comunidad = detalle1.getComunidad() != null ? detalle1.getComunidad() : "";
            }
            if (!comunidad.equals("NO HAY DATA EN EL PLAN PADRE")) {
                // 4.2 - FISIOGRAFIA 10 POPACAF POPACAFFUMF
                List<InfBasicaAereaDetalleDto> lstInfoBasicaFIS = lstInfoBasica.stream()
                        .filter(p -> p.getCodSubInfBasicaDet().equals("POPACINFBAAFFUMF"))
                        .collect(Collectors.toList());
                if (lstInfoBasicaFIS != null) {
                    for (InfBasicaAereaDetalleDto detalle : lstInfoBasicaFIS) {

                        cell = new PdfPCell(new Paragraph(
                                detalle.getDescripcion() != null ? detalle.getDescripcion() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(detalle.getAreaHa() != null
                                ? String.valueOf(redondearDecimales(detalle.getAreaHa().doubleValue(), 3))
                                : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        totalArea += detalle.getAreaHa() != null ? detalle.getAreaHa().doubleValue() : 0.00;
                        // totalPorc+=detalle.getAreaHaPorcentaje().doubleValue();
                        cell = new PdfPCell(new Paragraph(detalle.getAreaHaPorcentaje() != null
                                ? String.valueOf(redondearDecimales(detalle.getAreaHaPorcentaje().doubleValue(), 3))
                                : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getObservaciones() != null ? detalle.getObservaciones() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }

                    cell = new PdfPCell(new Paragraph("Total UMF", cabecera));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(String.valueOf(redondearDecimales(totalArea, 3)), contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(String.valueOf(redondearDecimales(totalPorc, 3)), contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph("", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                }
            }

        }

        return table;
    }

    public PdfPTable createAspectosBiologicos1(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 5 - ASPECTOS BIOLOGICOS
        // 5.1 - FAUNA 11 POPACABFS
        List<InfBasicaAereaDetalleDto> lstInfoBasicaFAU = informacionBasicaRepository.listarInfBasicaAerea("POPAC",
                idPlanManejo, "POPACINFBAABFS");

        cell = new PdfPCell(new Paragraph("Nombre \n Comun", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Nombre \n nativo", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Nombre \n Científico", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Categoría \nde amenaza", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Apendice \n CITES", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        size = 60;
        if (lstInfoBasicaFAU != null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoBasicaFAU) {

                cell = new PdfPCell(
                        new Paragraph(detalle.getNombreComun() != null ? detalle.getNombreComun() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getNombreLaguna() != null ? detalle.getNombreLaguna() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getNombreCientifico() != null ? detalle.getNombreCientifico() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getZonaVida() != null ? detalle.getZonaVida() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getEpoca() != null ? detalle.getEpoca() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getDescripcion() != null ? detalle.getDescripcion() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createAspectosBiologicos2(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 5.2
        List<InfBasicaAereaDetalleDto> lstInfoAreaTipoBosque = informacionBasicaRepository.listarInfBasicaAerea("POPAC",
                idPlanManejo, "POPACINFBAABTB");

        cell = new PdfPCell(new Paragraph("Tipo de Bosque", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Área (ha)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("%", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripcion", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        int i = 1;
        size = 40;
        double totalArea = 0.00, totalPorc = 100.00;
        if (lstInfoAreaTipoBosque != null) {
            for (InfBasicaAereaDetalleDto detalle : lstInfoAreaTipoBosque) {

                cell = new PdfPCell(new Paragraph(detalle.getNombre() != null ? detalle.getNombre() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getAreaHa() != null
                        ? String.valueOf(redondearDecimales(detalle.getAreaHa().doubleValue(), 3))
                        : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                totalArea += detalle.getAreaHa() != null ? detalle.getAreaHa().doubleValue() : 0.00;
                cell = new PdfPCell(new Paragraph(detalle.getAreaHaPorcentaje() != null
                        ? String.valueOf(redondearDecimales(detalle.getAreaHaPorcentaje().doubleValue(), 3))
                        : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getDescripcion() != null ? detalle.getDescripcion() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
            cell = new PdfPCell(new Paragraph("Total UMF", cabecera));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(String.valueOf(redondearDecimales(totalArea, 3)), contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(String.valueOf(redondearDecimales(totalPorc, 3)), contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
        }

        return table;
    }

    public PdfPTable createInfoSocio1(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 6 - INFORMACION SOCIOECONOMICA
        // 6.1 - CARACTERIZACION 13 POPACISCC
        List<InformacionBasicaEntity> lstInfoBasicaCC = informacionBasicaRepository
                .listarInformacionSocioeconomica(idPlanManejo, "POPAC", "POPACISCC");

        cell = new PdfPCell(new Paragraph("Caracterización de la población en la UMF y su entorno", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Tipo de Población", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Actividades Principales", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Principales productos comercializados", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Ubicación", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Dentro de la UMF", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("En el entorno de la UMF", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        int contador = 0;
        size = 40;
        if (lstInfoBasicaCC != null) {
            for (InformacionBasicaEntity detalle : lstInfoBasicaCC) {

                List<InformacionBasicaDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstInfoBasicaCC.size() > 0) {
                    InformacionBasicaEntity PGMFEVALI = lstInfoBasicaCC.get(contador);
                    lstListaDetalle = PGMFEVALI.getListInformacionBasicaDet();
                }

                if (lstListaDetalle != null) {
                    for (InformacionBasicaDetalleEntity detalle2 : lstListaDetalle) {
                        cell = new PdfPCell(new Paragraph(
                                detalle.getComunidad() != null ? detalle.getComunidad() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle2.getActividad() != null ? detalle2.getActividad() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle2.getObservaciones() != null ? detalle2.getObservaciones() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        if (!detalle2.getDescripcion().equals("") || detalle2.getDescripcion() != null) {
                            cell = new PdfPCell(
                                    new Paragraph(detalle2.getDescripcion().equals("DUMF") ? "X" : "", contenido));
                        } else {
                            cell = new PdfPCell(new Paragraph("", contenido));
                        }
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        if (!detalle2.getDescripcion().equals("") || detalle2.getDescripcion() != null) {
                            cell = new PdfPCell(
                                    new Paragraph(detalle2.getDescripcion().equals("EUMF") ? "X" : "", contenido));
                        } else {
                            cell = new PdfPCell(new Paragraph("", contenido));
                        }
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
                contador++;
            }
        }

        return table;
    }

    public PdfPTable createInfoSocio2(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 6.2 - INFRAESTRUCTURA 14 POPACISIS
        List<InformacionBasicaEntity> lstInfoBasicaIS = informacionBasicaRepository
                .listarInformacionSocioeconomica(idPlanManejo, "POPAC", "POPACISIS");

        cell = new PdfPCell(new Paragraph("Infraestructura de la UMF y su entorno", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Infraestructura", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Nombre", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Coordenadas UTM", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Este", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Norte", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        size = 40;
        int contador = 0;
        if (lstInfoBasicaIS != null) {
            for (InformacionBasicaEntity detalle : lstInfoBasicaIS) {

                List<InformacionBasicaDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstInfoBasicaIS.size() > 0) {
                    InformacionBasicaEntity PGMFEVALI = lstInfoBasicaIS.get(contador);
                    lstListaDetalle = PGMFEVALI.getListInformacionBasicaDet();
                }

                if (lstListaDetalle != null) {
                    for (InformacionBasicaDetalleEntity detalle2 : lstListaDetalle) {

                        cell = new PdfPCell(new Paragraph(
                                detalle2.getActividad() != null ? detalle2.getActividad().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle2.getDescripcion() != null ? detalle2.getDescripcion().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        if (detalle2.getCoordenadaEsteIni() != null
                                && detalle2.getCoordenadaEsteIni().doubleValue() > 0) {
                            // parteDecimal = detalle2.getCoordenadaEsteIni().doubleValue() % 1;
                            // parteEntera = detalle2.getCoordenadaEsteIni().doubleValue() - parteDecimal;
                            cell = new PdfPCell(
                                    new Paragraph(
                                            detalle2.getCoordenadaEsteIni() != null ? String.valueOf(redondearDecimales(
                                                    detalle2.getCoordenadaEsteIni().doubleValue(), 1)) : "",
                                            contenido));
                        } else {
                            cell = new PdfPCell(new Paragraph("", contenido));
                        }
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        if (detalle2.getCoordenadaNorteIni() != null
                                && detalle2.getCoordenadaNorteIni().doubleValue() > 0) {
                            // parteDecimal2 = detalle2.getCoordenadaNorteIni().doubleValue() % 1;
                            // parteEntera2 = detalle2.getCoordenadaNorteIni().doubleValue() -
                            // parteDecimal2;
                            cell = new PdfPCell(
                                    new Paragraph(
                                            detalle2.getCoordenadaEsteIni() != null ? String.valueOf(redondearDecimales(
                                                    detalle2.getCoordenadaNorteIni().doubleValue(), 1)) : "",
                                            contenido));
                        } else {
                            cell = new PdfPCell(new Paragraph("", contenido));
                        }
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle2.getObservaciones() != null ? detalle2.getObservaciones().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
                contador++;
            }
        }

        return table;
    }

    public PdfPTable createInfoSocio3(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 6.3 - ANTECEDENTES 15 POPACISAUEC
        List<InformacionBasicaEntity> lstInfoBasicaAUEC = informacionBasicaRepository
                .listarInformacionSocioeconomica(idPlanManejo, "POPAC", "POPACISAUEC");

        cell = new PdfPCell(new Paragraph(
                "Antecedentes de uso anterior e identificación de conflictos y propuestas de solución", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Actividad", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Especies extraídas", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Identificación de conflictos", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Propuesta de solución al conflicto", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        int contador = 0;
        size = 60;
        String especies = "";
        if (lstInfoBasicaAUEC != null) {
            for (InformacionBasicaEntity detalle : lstInfoBasicaAUEC) {

                List<InformacionBasicaDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstInfoBasicaAUEC.size() > 0) {
                    InformacionBasicaEntity PGMFEVALI = lstInfoBasicaAUEC.get(contador);
                    lstListaDetalle = PGMFEVALI.getListInformacionBasicaDet();
                }

                if (lstListaDetalle != null) {
                    for (InformacionBasicaDetalleEntity detalle2 : lstListaDetalle) {

                        especies += detalle2.getActividad() != null ? detalle2.getActividad().toString() + "\n" : "\n";

                    }
                }

                cell = new PdfPCell(new Paragraph(
                        detalle.getComunidad() != null ? detalle.getComunidad().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(especies, contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getProvincia() != null ? detalle.getProvincia().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getDistrito() != null ? detalle.getDistrito().toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getDepartamento() != null ? detalle.getDepartamento().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                contador++;
                especies = "";
            }
        }

        return table;
    }

    public PdfPTable createOrdenamiento1(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        PdfPCell cell;
        int size = 20;

        // 7 - ORDENAMIENTO Y PROTECCION
        OrdenamientoProteccionEntity req = new OrdenamientoProteccionEntity();
        req.setIdPlanManejo(idPlanManejo);
        req.setCodTipoOrdenamiento("POPAC");
        List<OrdenamientoProteccionEntity> lstOrdenProt = ordenamientoProteccionRepository
                .ListarOrdenamientoInternoDetalle(req).getData();

        cell = new PdfPCell(new Paragraph("Superficie y Ubicación de los bloques", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(6);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Bloque", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Punto", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Coordenadas UTM de la PC", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Este", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Norte", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        int contador = 0;
        String especies = "";
        if (lstOrdenProt != null) {
            String justificacion = "";
            if (lstOrdenProt.size() > 0) {
                for (OrdenamientoProteccionEntity detalle2 : lstOrdenProt) {
                    // 7.1 - SUPERFICIE Y UBICACION BLOQUES 16 POPACOPSUB
                    List<OrdenamientoProteccionDetalleEntity> lstDetBloq = new ArrayList<>();
                    if (lstOrdenProt.size() > 0) {
                        OrdenamientoProteccionEntity PGMFEVALI = lstOrdenProt.get(contador);
                        lstDetBloq = PGMFEVALI.getListOrdenamientoProteccionDet();
                    }
                    justificacion = detalle2.getJustificacion() != null ? detalle2.getJustificacion().toString() : "";
                    if (!justificacion.equals("NO HAY DATA EN EL PLAN PADRE")) {
                        List<OrdenamientoProteccionDetalleEntity> lstDetBloq2 = lstDetBloq.stream()
                                .filter(a -> a.getCodigoTipoOrdenamientoDet().equals("POPACOPSUB"))
                                .collect(Collectors.toList());
                        if (lstDetBloq2.size() > 0) {
                            for (OrdenamientoProteccionDetalleEntity detalle : lstDetBloq2) {

                                cell = new PdfPCell(new Paragraph(
                                        detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "",
                                        contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                                cell = new PdfPCell(new Paragraph(
                                        detalle.getVerticeBloque() != null ? detalle.getVerticeBloque().toString() : "",
                                        contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                                cell = new PdfPCell(new Paragraph(
                                        detalle.getCoordenadaEste() != null ? detalle.getCoordenadaEste().toString()
                                                : "",
                                        contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                                cell = new PdfPCell(new Paragraph(
                                        detalle.getCoordenadaNorte() != null ? detalle.getCoordenadaNorte().toString()
                                                : "",
                                        contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                                cell = new PdfPCell(new Paragraph(
                                        detalle.getObservacion() != null ? detalle.getObservacion().toString() : "",
                                        contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                                contador++;
                            }
                        }
                    }
                }
            }
        }

        return table;
    }

    public PdfPTable createOrdenamiento2(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        PdfPCell cell;
        int size = 20;

        // 7 - ORDENAMIENTO Y PROTECCION
        OrdenamientoProteccionEntity req = new OrdenamientoProteccionEntity();
        req.setIdPlanManejo(idPlanManejo);
        req.setCodTipoOrdenamiento("POPAC");
        List<OrdenamientoProteccionEntity> lstOrdenProt = ordenamientoProteccionRepository
                .ListarOrdenamientoInternoDetalle(req).getData();

        cell = new PdfPCell(new Paragraph("Superficie y Ubicación de los bloques", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(6);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Bloque", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Punto", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Coordenadas UTM de la PC", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Este", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Norte", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        int contador = 0;
        String justificacion = "";
        String especies = "";
        if (lstOrdenProt != null) {
            for (OrdenamientoProteccionEntity detalle2 : lstOrdenProt) {
                // 7.2 - SUPERFICIE Y UBICACION BLOQUES 16 PFMICOPSUB
                List<OrdenamientoProteccionDetalleEntity> lstDetBloq = new ArrayList<>();
                if (lstOrdenProt.size() > 0) {
                    OrdenamientoProteccionEntity PGMFEVALI = lstOrdenProt.get(contador);
                    lstDetBloq = PGMFEVALI.getListOrdenamientoProteccionDet();
                }
                justificacion = detalle2.getJustificacion() != null ? detalle2.getJustificacion().toString() : "";
                if (!justificacion.equals("NO HAY DATA EN EL PLAN PADRE")) {
                    List<OrdenamientoProteccionDetalleEntity> lstDetBloq2 = lstDetBloq.stream()
                            .filter(a -> a.getCodigoTipoOrdenamientoDet().equals("POPACOPSUAAPB"))
                            .collect(Collectors.toList());
                    if (lstDetBloq2.size() > 0) {
                        for (OrdenamientoProteccionDetalleEntity detalle : lstDetBloq2) {

                            cell = new PdfPCell(new Paragraph(
                                    detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle.getVerticeBloque() != null ? detalle.getVerticeBloque().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle.getCoordenadaEste() != null ? detalle.getCoordenadaEste().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle.getCoordenadaNorte() != null ? detalle.getCoordenadaNorte().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle.getObservacion() != null ? detalle.getObservacion().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            contador++;
                        }
                    }
                }

            }
        }

        return table;
    }

    public PdfPTable createOrdenamiento3(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        PdfPCell cell;
        int size = 20;

        // 7 - ORDENAMIENTO Y PROTECCION
        OrdenamientoProteccionEntity req = new OrdenamientoProteccionEntity();
        req.setIdPlanManejo(idPlanManejo);
        req.setCodTipoOrdenamiento("POPAC");
        List<OrdenamientoProteccionEntity> lstOrdenProt = ordenamientoProteccionRepository
                .ListarOrdenamientoInternoDetalle(req).getData();

        cell = new PdfPCell(new Paragraph("Superficie y Ubicación de los bloques", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(6);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Bloque", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Punto", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Coordenadas UTM de la PC", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Observaciones", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Este", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Norte", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        int contador = 0;
        String especies = "";
        String justificacion = "";
        if (lstOrdenProt != null) {
            for (OrdenamientoProteccionEntity detalle2 : lstOrdenProt) {
                // 7.3 - SUPERFICIE Y UBICACION BLOQUES 16 PFMICOPSUB
                List<OrdenamientoProteccionDetalleEntity> lstDetBloq = new ArrayList<>();
                if (lstOrdenProt.size() > 0) {
                    OrdenamientoProteccionEntity PGMFEVALI = lstOrdenProt.get(contador);
                    lstDetBloq = PGMFEVALI.getListOrdenamientoProteccionDet();
                }
                justificacion = detalle2.getJustificacion() != null ? detalle2.getJustificacion().toString() : "";
                if (!justificacion.equals("NO HAY DATA EN EL PLAN PADRE")) {
                    List<OrdenamientoProteccionDetalleEntity> lstDetBloq2 = lstDetBloq.stream()
                            .filter(a -> a.getCodigoTipoOrdenamientoDet().equals("POPACOPSUPCAO"))
                            .collect(Collectors.toList());
                    if (lstDetBloq2.size() > 0) {
                        for (OrdenamientoProteccionDetalleEntity detalle : lstDetBloq2) {

                            cell = new PdfPCell(new Paragraph(
                                    detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle.getVerticeBloque() != null ? detalle.getVerticeBloque().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle.getCoordenadaEste() != null ? detalle.getCoordenadaEste().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle.getCoordenadaNorte() != null ? detalle.getCoordenadaNorte().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle.getObservacion() != null ? detalle.getObservacion().toString() : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);

                        }
                    }
                }
                contador++;
            }
        }

        return table;
    }

    public PdfPTable createOrdenamiento4(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 60;

        // 7.4 - MEDIDAS DE PROTECCION 19
        SistemaManejoForestalDto manejo = sistemaManejoForestalService.obtener(idPlanManejo, "POPAC").getData();

        cell = new PdfPCell(new Paragraph("Medidas", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        int contador = 0;
        String especies = "";
        if (manejo != null) {

            for (SistemaManejoForestalDetalleEntity detalle : manejo.getDetalle()) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getActividades() != null ? detalle.getActividades().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getDescripcionSistema() != null ? detalle.getDescripcionSistema().toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createSistManejo1(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 9 - Sistema de manejo forestal
        // 9.0 - Uso Potencial 25 POPACSMFUMCZUMF
        List<ManejoBosqueEntity> lstMB_zumf = manejoBosqueRepository.ListarManejoBosque(idPlanManejo, "POPAC",
                "POPACSMFUMCZUMF", null, null, null);

        cell = new PdfPCell(new Paragraph(
                "Uso potencial y actividades a realizar según la categoría de zonificación de la UMF", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(3);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Categoría de \nzonificación de la UMF", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Uso \nPotencial", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Actividades \na realizar", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        int contador = 0;
        size = 50;
        double totalArea = 0.00;
        if (lstMB_zumf != null) {
            for (ManejoBosqueEntity detalle : lstMB_zumf) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_zumf.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_zumf.get(0);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    for (ManejoBosqueDetalleEntity detalle2 : lstListaDetalle) {
                        totalArea += detalle2.getNuTotalVcp() != null ? detalle2.getNuTotalVcp().doubleValue() : 0.00;
                        cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null
                                ? detalle2.getTratamientoSilvicultural().toString()
                                : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(detalle2.getNuTotalVcp() != null
                                ? String.valueOf(redondearDecimales(detalle2.getNuTotalVcp().doubleValue(), 2))
                                : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle2.getActividad() != null ? detalle2.getActividad().toString() : "", contenido));
                        cell.setFixedHeight(size);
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

        return table;
    }

    public PdfPTable createSistManejo2(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 50;

        // 9.1 - MF con fines maderables POPACSMFUMMFFM
        // 9.1.1 sistema maderable 26 POPACSMFUMMFFMSMFCFM
        List<ManejoBosqueEntity> lstMB_FM = manejoBosqueRepository.ListarManejoBosque(idPlanManejo, "POPAC",
                "POPACSMFUMMFFM", "POPACSMFUMMFFMSMFCFM", null, null);

        int contador = 0;
        if (lstMB_FM != null) {
            for (ManejoBosqueEntity detalle : lstMB_FM) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_FM.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_FM.get(0);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream()
                            .filter(p -> p.getSubCodtipoManejoDet().equals("POPACSMFUMMFFMSMFCFM"))
                            .collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null
                                    ? detalle2.getTratamientoSilvicultural().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);

                        }
                    }
                }
            }
        }

        return table;
    }

    public PdfPTable createSistManejo3(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 50;

        // 9.1.2 ciclo corte 27 POPACSMFUMMFFMCC
        List<ManejoBosqueEntity> lstMB_CC = manejoBosqueRepository.ListarManejoBosque(idPlanManejo, "POPAC",
                "POPACSMFUMMFFM", "POPACSMFUMMFFMCC", null, null);

        int contador = 0;
        if (lstMB_CC != null) {
            for (ManejoBosqueEntity detalle : lstMB_CC) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_CC.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_CC.get(0);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream()
                            .filter(p -> p.getSubCodtipoManejoDet().equals("POPACSMFUMMFFMCC"))
                            .collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null
                                    ? detalle2.getTratamientoSilvicultural().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }
                }
            }
        }

        return table;
    }

    public PdfPTable createSistManejo4(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 9.1.3 actividades 28 POPACSMFUMMFFMAAEUFM
        List<ManejoBosqueEntity> lstMB_AA = manejoBosqueRepository.ListarManejoBosque(idPlanManejo, "POPAC",
                "POPACSMFUMMFFM", "POPACSMFUMMFFMAAEUFM", null, null);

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
        int contador = 0;
        if (lstMB_AA != null) {
            for (ManejoBosqueEntity detalle : lstMB_AA) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_AA.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_AA.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream()
                            .filter(p -> p.getSubCodtipoManejoDet().equals("POPACSMFUMMFFMAAEUFM"))
                            .collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null
                                    ? detalle2.getTratamientoSilvicultural().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionTratamiento() != null
                                    ? detalle2.getDescripcionTratamiento().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle2.getDescripcionCamino() != null ? detalle2.getDescripcionCamino().toString()
                                            : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionManoObra() != null
                                    ? detalle2.getDescripcionManoObra().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle2.getDescripcionOtro() != null ? detalle2.getDescripcionOtro().toString()
                                            : "",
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

    public PdfPTable createSistManejo5(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 50;

        // 9.2 - MF con fines no maderables POPACSMFUMMFFNM
        // 9.2.1 sistema no maderable 29 POPACSMFUMMFFNMSMFNM
        List<ManejoBosqueEntity> lstMB_FNM = manejoBosqueRepository.ListarManejoBosque(idPlanManejo, "POPAC",
                "POPACSMFUMMFFNM", "POPACSMFUMMFFNMSMFNM", null, null);
        int contador = 0;
        if (lstMB_FNM != null) {
            for (ManejoBosqueEntity detalle : lstMB_FNM) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_FNM.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_FNM.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream()
                            .filter(p -> p.getSubCodtipoManejoDet().equals("POPACSMFUMMFFNMSMFNM"))
                            .collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null
                                    ? detalle2.getTratamientoSilvicultural().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }
                }
            }
        }

        return table;
    }

    public PdfPTable createSistManejo6(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 50;

        // 9.2.2 ciclo aprov 30 POPACSMFUMMFFNMCAPRO
        List<ManejoBosqueEntity> lstMB_CA = manejoBosqueRepository.ListarManejoBosque(idPlanManejo, "POPAC",
                "POPACSMFUMMFFNM", "POPACSMFUMMFFNMCAPRO", null, null);

        int contador = 0;
        if (lstMB_CA != null) {
            for (ManejoBosqueEntity detalle : lstMB_CA) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_CA.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_CA.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream()
                            .filter(p -> p.getSubCodtipoManejoDet().equals("POPACSMFUMMFFNMCAPRO"))
                            .collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null
                                    ? detalle2.getTratamientoSilvicultural().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        }
                    }
                }
            }
        }

        return table;
    }

    public PdfPTable createSistManejo7(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 9.2.3 actividades 31 POPACSMFUMMFFNMAAEFN
        List<ManejoBosqueEntity> lstMB_AANM = manejoBosqueRepository.ListarManejoBosque(idPlanManejo, "POPAC",
                "POPACSMFUMMFFNM", "POPACSMFUMMFFNMAAEFN", null, null);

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
        int contador = 0;
        if (lstMB_AANM != null) {
            for (ManejoBosqueEntity detalle : lstMB_AANM) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_AANM.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_AANM.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream()
                            .filter(p -> p.getSubCodtipoManejoDet().equals("POPACSMFUMMFFNMAAEFN"))
                            .collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null
                                    ? detalle2.getTratamientoSilvicultural().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionTratamiento() != null
                                    ? detalle2.getDescripcionTratamiento().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle2.getDescripcionCamino() != null ? detalle2.getDescripcionCamino().toString()
                                            : "",
                                    contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(detalle2.getDescripcionManoObra() != null
                                    ? detalle2.getDescripcionManoObra().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle2.getDescripcionOtro() != null ? detalle2.getDescripcionOtro().toString()
                                            : "",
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

    public PdfPTable createSistManejo8(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;
        // 9.3 - Labores silviculturales POPACSMFUMLS
        // 9.3.1 act obligatorias 32 OBLI
        List<ManejoBosqueEntity> lstMB_LSOB = manejoBosqueRepository.ListarManejoBosque(idPlanManejo, "POPAC",
                "POPACSMFUMLS", null, null, null);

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
        size = 40;
        int contador = 0;
        if (lstMB_LSOB != null) {
            for (ManejoBosqueEntity detalle : lstMB_LSOB) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_LSOB.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_LSOB.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream()
                            .filter(p -> p.getActividad().equals("OBLI")).collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null
                                    ? detalle2.getTratamientoSilvicultural().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle2.getDescripcionOtro() != null ? detalle2.getDescripcionOtro().toString()
                                            : "",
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

    public PdfPTable createSistManejo9(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;
        // 9.3.2 act opcionales 33 OPC
        List<ManejoBosqueEntity> lstMB_LSOP = manejoBosqueRepository.ListarManejoBosque(idPlanManejo, "POPAC",
                "POPACSMFUMLS", null, null, null);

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
        size = 40;
        int contador = 0;
        if (lstMB_LSOP != null) {
            for (ManejoBosqueEntity detalle : lstMB_LSOP) {
                List<ManejoBosqueDetalleEntity> lstListaDetalle = new ArrayList<>();
                if (lstMB_LSOP.size() > 0) {
                    ManejoBosqueEntity PGMFEVALI = lstMB_LSOP.get(contador);
                    lstListaDetalle = PGMFEVALI.getListManejoBosqueDetalle();
                }

                if (lstListaDetalle != null) {
                    List<ManejoBosqueDetalleEntity> lstPlanAccion = lstListaDetalle.stream()
                            .filter(p -> p.getActividad().equals("OPC")).collect(Collectors.toList());
                    if (lstPlanAccion != null) {
                        for (ManejoBosqueDetalleEntity detalle2 : lstPlanAccion) {
                            cell = new PdfPCell(new Paragraph(detalle2.getTratamientoSilvicultural() != null
                                    ? detalle2.getTratamientoSilvicultural().toString()
                                    : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            cell = new PdfPCell(new Paragraph(
                                    detalle2.getDescripcionOtro() != null ? detalle2.getDescripcionOtro().toString()
                                            : "",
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

    public PdfPTable createPlanAccionEvaluacionImpactoAmbiental(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        cell = new PdfPCell(new Paragraph("Acción preventivo corrector", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(3);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Actividades", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción del Impacto", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Medidas de control ambiental", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        // 10.1.1 acciones preventivo-corrector 35
        EvaluacionAmbientalAprovechamientoEntity eaae = new EvaluacionAmbientalAprovechamientoEntity();
        eaae.setIdPlanManejo(idPlanManejo);
        eaae.setTipoAprovechamiento("");
        List<EvaluacionAmbientalAprovechamientoEntity> lstEvaluacion = evaluacionAmbientalRepository
                .listarEvaluacionAprovechamientoFiltro(eaae);
        size = 60;
        if (lstEvaluacion != null) {
            List<EvaluacionAmbientalAprovechamientoEntity> lstPlanAccion = lstEvaluacion.stream()
                    .filter(p -> !p.getTipoAprovechamiento().equals("CONTIN")).collect(Collectors.toList());
            if (lstPlanAccion.size() > 0) {
                for (EvaluacionAmbientalAprovechamientoEntity detalle : lstPlanAccion) {
                    cell = new PdfPCell(new Paragraph(
                            detalle.getNombreAprovechamiento() != null ? detalle.getNombreAprovechamiento().toString()
                                    : "",
                            contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(
                            detalle.getImpacto() != null ? detalle.getImpacto().toString() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(
                            detalle.getMedidasControl() != null ? detalle.getMedidasControl().toString() : "",
                            contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                }
            }
        }
        return table;
    }

    public PdfPTable createPlanVigilanciaEvaluacionImpactoAmbiental(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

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
        cell = new PdfPCell(new Paragraph("Responsable", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        size = 60;
        // Plan de Accion Preventivo-Corrector 18 POAPRO
        EvaluacionAmbientalAprovechamientoEntity eaae = new EvaluacionAmbientalAprovechamientoEntity();
        eaae.setIdPlanManejo(idPlanManejo);
        eaae.setTipoAprovechamiento("");
        List<EvaluacionAmbientalAprovechamientoEntity> lstEvaluacion = evaluacionAmbientalRepository
                .listarEvaluacionAprovechamientoFiltro(eaae);
        String cadena = "";
        if (lstEvaluacion != null) {
            List<EvaluacionAmbientalAprovechamientoEntity> lstPlanAccion = lstEvaluacion.stream()
                    .filter(p -> !p.getTipoAprovechamiento().equals("CONTIN")
                            && (!p.getImpacto().equals("") || p.getImpacto() != null))
                    .collect(Collectors.toList());

            if (lstPlanAccion != null) {
                // 10.1.2 plan igilancia seguimiento 36
                /*
                 * List<EvaluacionAmbientalAprovechamientoEntity> lstPlanVigilancia =
                 * lstPlanAccion.stream()
                 * .filter(p-> !p.getImpacto().trim().equals("")).collect(Collectors.toList());
                 * if(lstPlanVigilancia!=null) {
                 */
                for (EvaluacionAmbientalAprovechamientoEntity detalle : lstPlanAccion) {
                    cadena = detalle.getImpacto() != null ? detalle.getImpacto().toString() : "";
                    if (!cadena.equals("")) {
                        cell = new PdfPCell(new Paragraph(
                                detalle.getImpacto() != null ? detalle.getImpacto().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getMedidasControl() != null ? detalle.getMedidasControl().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getMedidasMonitoreo() != null ? detalle.getMedidasMonitoreo().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getFrecuencia() != null ? detalle.getFrecuencia().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getResponsable() != null ? detalle.getResponsable().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }

                }
                // }
            }
        }
        return table;
    }

    public PdfPTable createPlanContingenciaEvaluacionImpactoAmbiental(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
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
        size = 60;
        // 10.2 Plan de Accion Preventivo-Corrector 18 POAPRO
        EvaluacionAmbientalAprovechamientoEntity eaae = new EvaluacionAmbientalAprovechamientoEntity();
        eaae.setIdPlanManejo(idPlanManejo);
        eaae.setTipoAprovechamiento("CONTIN");
        List<EvaluacionAmbientalAprovechamientoEntity> lstEvaluacion = evaluacionAmbientalRepository
                .listarEvaluacionAprovechamientoFiltro(eaae);
        /*
         * if(lstEvaluacion!=null){
         * List<EvaluacionAmbientalAprovechamientoEntity> lstPlanContingencia =
         * lstEvaluacion.stream()
         * .filter(p->p.getTipoAprovechamiento().equals("CONTIN")).collect(Collectors.
         * toList());
         */
        if (lstEvaluacion != null) {
            for (EvaluacionAmbientalAprovechamientoEntity detalle : lstEvaluacion) {
                cell = new PdfPCell(new Paragraph(
                        detalle.getContingencia() != null ? detalle.getContingencia().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getAcciones() != null ? detalle.getAcciones().toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getResponsableSecundario() != null ? detalle.getResponsableSecundario().toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }
        // }
        return table;
    }

    public PdfPTable createActividadSilviculturalOrganizPOPAC1(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 11 - Organizacion para el desarrollo
        ResultClassEntity<ActividadSilviculturalDto> lstOrganizacion = actividadSilviculturalRepository
                .ListarActividadSilviculturalFiltroTipo(idPlanManejo, "POPAC");

        cell = new PdfPCell(new Paragraph("Actividad realizada", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Forma de organización", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        size = 50;
        if (lstOrganizacion.getData() != null) {
            // 11.1 aprovechamiento maderable 38
            List<ActividadSilviculturalDetalleEntity> lstOrgAM = lstOrganizacion.getData().getDetalle().stream()
                    .filter(a -> a.getObservacionDetalle().equals("MAD")).collect(Collectors.toList());

            for (ActividadSilviculturalDetalleEntity detalle : lstOrgAM) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getActividad() != null ? detalle.getActividad().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getDescripcionDetalle() != null ? detalle.getDescripcionDetalle().toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createActividadSilviculturalOrganizPOPAC2(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 11 - Organizacion para el desarrollo
        ResultClassEntity<ActividadSilviculturalDto> lstOrganizacion = actividadSilviculturalRepository
                .ListarActividadSilviculturalFiltroTipo(idPlanManejo, "POPAC");

        cell = new PdfPCell(new Paragraph("Actividad realizada", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Forma de organización", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        size = 50;
        if (lstOrganizacion.getData() != null) {
            // 11.2 aprovechamiento no maderable 39
            List<ActividadSilviculturalDetalleEntity> lstOrgANM = lstOrganizacion.getData().getDetalle().stream()
                    .filter(a -> a.getObservacionDetalle().equals("NMAD")).collect(Collectors.toList());

            for (ActividadSilviculturalDetalleEntity detalle : lstOrgANM) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getActividad() != null ? detalle.getActividad().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getDescripcionDetalle() != null ? detalle.getDescripcionDetalle().toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createCronogramaActividadesPOPACAnios(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(37);
        table.setWidthPercentage(100);
        PdfPCell cell;
        float[] values = new float[37];
        for (int i = 0; i < values.length; i++) {
            if (i == 0) {
                values[i] = 80;
            } else {
                values[i] = 15;
            }
        }

        table.setWidths(values);
        int size = 30;

        Paragraph titlePara1 = new Paragraph(
                "PLAN OPERATIVO (PO) EN BOSQUES DE COMUNIDADES NATIVAS Y/O CAMPESINAS CON FINES DE COMERCIALIZACION A ALTA ESCALA",
                cabecera);
        titlePara1.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara1);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setColspan(37);
        cell.setFixedHeight(30);
        table.addCell(cell);

        Paragraph titlePara2 = new Paragraph("Actividad", cabecera);
        titlePara2.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara2);
        cell.setRowspan(3);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara3 = new Paragraph("Años", cabecera);
        titlePara3.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara3);
        cell.setColspan(36);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);

        Paragraph titlePara4 = new Paragraph("1", cabecera);
        titlePara4.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara4);
        cell.setColspan(12);
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara5 = new Paragraph("2", cabecera);
        titlePara5.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara5);
        cell.setColspan(12);
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara6 = new Paragraph("3", cabecera);
        titlePara6.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara6);
        cell.setColspan(12);
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        // 13. Cronograma de Actividades 36
        CronogramaActividadEntity request = new CronogramaActividadEntity();
        request.setCodigoProceso("POPAC");
        request.setIdPlanManejo(idPlanManejo);
        request.setIdCronogramaActividad(null);
        request.setCodigoActividad("POPACAEM");
        List<CronogramaActividadEntity> lstcrono1 = cronograma.listarCronogramaActividad(request).getData();

        String actividad = "";
        String marca = "";
        if (lstcrono1 != null) {
            // List<CronogramaActividadDetalleEntity> lstcrono =
            // detalle.getDetalle().stream().filter(a -> a.getAnio() ==
            // 1).collect(Collectors.toList());
            List<CronogramaActividadEntity> lstcrono = lstcrono1.stream()
                    .filter(a -> a.getCodigoActividad().equals("POPACAEM")).collect(Collectors.toList());

            if (lstcrono != null) {
                for (CronogramaActividadEntity detalle : lstcrono) {
                    actividad = detalle.getActividad() != null ? detalle.getActividad().toString() : "";

                    if (!actividad.equals("NO HAY DATA EN EL PLAN PADRE")) {
                        cell = new PdfPCell(new Paragraph(
                                detalle.getActividad() != null ? detalle.getActividad().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        List<CronogramaActividadDetalleEntity> lstDetalle = detalle.getDetalle().stream()
                                .filter(a -> a.getAnio() == 1).collect(Collectors.toList());
                        if (lstDetalle != null) {
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 1 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses2 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 2 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses2.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeseS3 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 3 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeseS3.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses4 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 4 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses4.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses5 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 5 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses5.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses6 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 6 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses6.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses7 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 7 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses7.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses8 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 8 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses8.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses9 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 9 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses9.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses10 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 10 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses10.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses11 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 11 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses11.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses12 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 1 && a.getMes() == 12 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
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
                        List<CronogramaActividadDetalleEntity> lstDetalle2 = detalle.getDetalle().stream()
                                .filter(a -> a.getAnio() == 2).collect(Collectors.toList());
                        if (lstDetalle2 != null) {
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 1 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses2 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 2 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses2.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeseS3 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 3 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeseS3.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses4 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 4 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses4.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses5 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 5 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses5.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses6 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 6 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses6.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses7 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 7 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses7.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses8 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 8 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses8.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses9 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 9 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses9.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses10 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 10 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses10.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses11 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 11 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses11.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses12 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 2 && a.getMes() == 12 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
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
                        List<CronogramaActividadDetalleEntity> lstDetalle3 = detalle.getDetalle().stream()
                                .filter(a -> a.getAnio() == 3).collect(Collectors.toList());
                        if (lstDetalle3 != null) {
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 1 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses1.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses2 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 2 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses2.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeseS3 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 3 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeseS3.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses4 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 4 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses4.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses5 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 5 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses5.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses6 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 6 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses6.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses7 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 7 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses7.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses8 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 8 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses8.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses9 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 9 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses9.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses10 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 10 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses10.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses11 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 11 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
                            cell = new PdfPCell(new Paragraph(lstDetalleMeses11.size() > 0 ? "X" : "", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                            List<CronogramaActividadDetalleEntity> lstDetalleMeses12 = detalle.getDetalle().stream()
                                    .filter(a -> a.getAnio() == 3 && a.getMes() == 12 && a.getMarcado() == 1)
                                    .collect(Collectors.toList());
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
        }

        return table;
    }

    public PdfPTable createRentabilidadIngresos(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(37);// Genera una tabla de dos columnas
        PdfPCell cell;
        float[] values = new float[37];
        for (int i = 0; i < values.length; i++) {
            if (i == 0) {
                values[i] = 100;
            } else {
                values[i] = 40;
            }
        }
        table.setWidths(values);
        table.setWidthPercentage(100);
        int size = 30;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 7f, Font.COURIER);

        Paragraph titlePara2 = new Paragraph("RUBRO", cabecera);
        titlePara2.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara2);
        cell.isUseAscender();
        cell.setRowspan(2);
        cell.setFixedHeight(size);
        table.addCell(cell);

        Paragraph titlePara4 = new Paragraph("Año 1", cabecera);
        titlePara4.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara4);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara5 = new Paragraph("Año 2", cabecera);
        titlePara5.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara5);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setColspan(12);
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara6 = new Paragraph("Año 3", cabecera);
        titlePara6.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara6);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setColspan(12);
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        String descripcion = "", codigoRentabilidad = "";
        int i = 0;
        PlanManejoEntity pme = new PlanManejoEntity();
        pme.setIdPlanManejo(idPlanManejo);
        pme.setCodigoParametro("POPAC");
        List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository
                .ListarRentabilidadManejoForestal(pme).getData();
        if (lstRMF != null) {
            for (RentabilidadManejoForestalDto renta1 : lstRMF) {
                descripcion = renta1.getDescripcion() != null ? renta1.getDescripcion().toString() : "";
                codigoRentabilidad = renta1.getCodigoRentabilidad() != null ? renta1.getCodigoRentabilidad().toString()
                        : "";
            }
            if (!descripcion.equals("NO HAY DATA EN EL PLAN PADRE") && codigoRentabilidad.equals("POPAC")) {
                List<RentabilidadManejoForestalDto> lstIngresos = lstRMF.stream()
                        .filter(p -> p.getIdTipoRubro() == 1).collect(Collectors.toList());

                if (lstIngresos.size() > 0) {
                    for (RentabilidadManejoForestalDto renta : lstIngresos) {
                        cell = new PdfPCell(
                                new Paragraph(renta.getRubro() != null ? renta.getRubro() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                        List<RentabilidadManejoForestalDetalleEntity> lstListaDetalle = new ArrayList<>();
                        if (lstIngresos.size() > 0) {
                            RentabilidadManejoForestalDto PGMFEVALI = lstIngresos.get(i);
                            lstListaDetalle = PGMFEVALI.getListRentabilidadManejoForestalDetalle();
                        }

                        List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle = lstListaDetalle.stream()
                                .filter(p -> p.getAnio() == 1).collect(Collectors.toList());

                        if (lstIngresosDetalle != null) {
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 1).collect(Collectors.toList());
                            if (lstIngresosMes1.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 2).collect(Collectors.toList());
                            if (lstIngresosMes2.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 3).collect(Collectors.toList());
                            if (lstIngresosMes3.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 4).collect(Collectors.toList());
                            if (lstIngresosMes4.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 5).collect(Collectors.toList());
                            if (lstIngresosMes5.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 6).collect(Collectors.toList());
                            if (lstIngresosMes6.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 7).collect(Collectors.toList());
                            if (lstIngresosMes7.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 8).collect(Collectors.toList());
                            if (lstIngresosMes8.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 9).collect(Collectors.toList());
                            if (lstIngresosMes9.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 1 && p.getMes() == 10)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes10.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 1 && p.getMes() == 11)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes11.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 1 && p.getMes() == 12)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes12.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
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
                        List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle2 = lstListaDetalle.stream()
                                .filter(p -> p.getAnio() == 2).collect(Collectors.toList());

                        if (lstIngresosDetalle2.size() > 0) {

                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 1).collect(Collectors.toList());
                            if (lstIngresosMes1.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 2).collect(Collectors.toList());
                            if (lstIngresosMes2.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 3).collect(Collectors.toList());
                            if (lstIngresosMes3.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 4).collect(Collectors.toList());
                            if (lstIngresosMes4.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 5).collect(Collectors.toList());
                            if (lstIngresosMes5.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 6).collect(Collectors.toList());
                            if (lstIngresosMes6.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 7).collect(Collectors.toList());
                            if (lstIngresosMes7.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 8).collect(Collectors.toList());
                            if (lstIngresosMes8.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 9).collect(Collectors.toList());
                            if (lstIngresosMes9.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 2 && p.getMes() == 10)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes10.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 2 && p.getMes() == 11)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes11.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 2 && p.getMes() == 12)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes12.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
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
                        List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle3 = lstListaDetalle.stream()
                                .filter(p -> p.getAnio() == 3).collect(Collectors.toList());

                        if (lstIngresosDetalle3.size() > 0) {

                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 1).collect(Collectors.toList());
                            if (lstIngresosMes1.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 2).collect(Collectors.toList());
                            if (lstIngresosMes2.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 3).collect(Collectors.toList());
                            if (lstIngresosMes3.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 4).collect(Collectors.toList());
                            if (lstIngresosMes4.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 5).collect(Collectors.toList());
                            if (lstIngresosMes5.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 6).collect(Collectors.toList());
                            if (lstIngresosMes6.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 7).collect(Collectors.toList());
                            if (lstIngresosMes7.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 8).collect(Collectors.toList());
                            if (lstIngresosMes8.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 9).collect(Collectors.toList());
                            if (lstIngresosMes9.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 3 && p.getMes() == 10)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes10.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 3 && p.getMes() == 11)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes11.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 3 && p.getMes() == 12)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes12.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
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
            }

        }

        return table;
    }

    public PdfPTable createRentabilidadEgresos(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(37);// Genera una tabla de dos columnas
        PdfPCell cell;
        float[] values = new float[37];
        for (int i = 0; i < values.length; i++) {
            if (i == 0) {
                values[i] = 100;
            } else {
                values[i] = 40;
            }
        }
        table.setWidths(values);
        table.setWidthPercentage(100);
        int size = 30;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 7f, Font.COURIER);

        Paragraph titlePara2 = new Paragraph("RUBRO", cabecera);
        titlePara2.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara2);
        cell.setRowspan(2);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);

        Paragraph titlePara4 = new Paragraph("Año 1", cabecera);
        titlePara4.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara4);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara5 = new Paragraph("Año 2", cabecera);
        titlePara5.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara5);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara6 = new Paragraph("Año 3", cabecera);
        titlePara6.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara6);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        int i = 0;
        String descripcion = "", codigoRentabilidad = "";
        PlanManejoEntity pme = new PlanManejoEntity();
        pme.setIdPlanManejo(idPlanManejo);
        pme.setCodigoParametro("POPAC");
        List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository
                .ListarRentabilidadManejoForestal(pme).getData();

        if (lstRMF != null) {

            for (RentabilidadManejoForestalDto renta1 : lstRMF) {
                descripcion = renta1.getDescripcion() != null ? renta1.getDescripcion().toString() : "";
                codigoRentabilidad = renta1.getCodigoRentabilidad() != null ? renta1.getCodigoRentabilidad().toString()
                        : "";
            }
            if (!descripcion.equals("NO HAY DATA EN EL PLAN PADRE") && codigoRentabilidad.equals("POPAC")) {
                List<RentabilidadManejoForestalDto> lstIngresos = lstRMF.stream()
                        .filter(p -> p.getIdTipoRubro() == 2).collect(Collectors.toList());

                if (lstIngresos.size() > 0) {

                    for (RentabilidadManejoForestalDto renta : lstIngresos) {
                        cell = new PdfPCell(
                                new Paragraph(renta.getRubro() != null ? renta.getRubro() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                        List<RentabilidadManejoForestalDetalleEntity> lstListaDetalle = new ArrayList<>();
                        if (lstIngresos.size() > 0) {
                            RentabilidadManejoForestalDto PGMFEVALI = lstIngresos.get(i);
                            lstListaDetalle = PGMFEVALI.getListRentabilidadManejoForestalDetalle();
                        }

                        List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle = lstListaDetalle.stream()
                                .filter(p -> p.getAnio() == 1).collect(Collectors.toList());

                        if (lstIngresosDetalle != null) {
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 1).collect(Collectors.toList());
                            if (lstIngresosMes1.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 2).collect(Collectors.toList());
                            if (lstIngresosMes2.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 3).collect(Collectors.toList());
                            if (lstIngresosMes3.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 4).collect(Collectors.toList());
                            if (lstIngresosMes4.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 5).collect(Collectors.toList());
                            if (lstIngresosMes5.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 6).collect(Collectors.toList());
                            if (lstIngresosMes6.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 7).collect(Collectors.toList());
                            if (lstIngresosMes7.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 8).collect(Collectors.toList());
                            if (lstIngresosMes8.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 1 && p.getMes() == 9).collect(Collectors.toList());
                            if (lstIngresosMes9.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 1 && p.getMes() == 10)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes10.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 1 && p.getMes() == 11)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes11.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 1 && p.getMes() == 12)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes12.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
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
                        List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle2 = lstListaDetalle.stream()
                                .filter(p -> p.getAnio() == 2).collect(Collectors.toList());

                        if (lstIngresosDetalle2 != null) {
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 1).collect(Collectors.toList());
                            if (lstIngresosMes1.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 2).collect(Collectors.toList());
                            if (lstIngresosMes2.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 3).collect(Collectors.toList());
                            if (lstIngresosMes3.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 4).collect(Collectors.toList());
                            if (lstIngresosMes4.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 5).collect(Collectors.toList());
                            if (lstIngresosMes5.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 6).collect(Collectors.toList());
                            if (lstIngresosMes6.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 7).collect(Collectors.toList());
                            if (lstIngresosMes7.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 8).collect(Collectors.toList());
                            if (lstIngresosMes8.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 2 && p.getMes() == 9).collect(Collectors.toList());
                            if (lstIngresosMes9.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 2 && p.getMes() == 10)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes10.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 2 && p.getMes() == 11)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes11.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 2 && p.getMes() == 12)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes12.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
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

                        List<RentabilidadManejoForestalDetalleEntity> lstIngresosDetalle3 = lstListaDetalle.stream()
                                .filter(p -> p.getAnio() == 3).collect(Collectors.toList());

                        if (lstIngresosDetalle3 != null) {

                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes1 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 1).collect(Collectors.toList());
                            if (lstIngresosMes1.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes1) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes2 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 2).collect(Collectors.toList());
                            if (lstIngresosMes2.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes2) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes3 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 3).collect(Collectors.toList());
                            if (lstIngresosMes3.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes3) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes4 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 4).collect(Collectors.toList());
                            if (lstIngresosMes4.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes4) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes5 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 5).collect(Collectors.toList());
                            if (lstIngresosMes5.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes5) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes6 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 6).collect(Collectors.toList());
                            if (lstIngresosMes6.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes6) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes7 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 7).collect(Collectors.toList());
                            if (lstIngresosMes7.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes7) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes8 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 8).collect(Collectors.toList());
                            if (lstIngresosMes8.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes8) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes9 = lstListaDetalle.stream()
                                    .filter(p -> p.getAnio() == 3 && p.getMes() == 9).collect(Collectors.toList());
                            if (lstIngresosMes9.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes9) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes10 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 3 && p.getMes() == 10)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes10.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes10) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes11 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 2 && p.getMes() == 11)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes11.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes11) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                            List<RentabilidadManejoForestalDetalleEntity> lstIngresosMes12 = lstListaDetalle
                                    .stream().filter(p -> p.getAnio() == 3 && p.getMes() == 12)
                                    .collect(Collectors.toList());
                            if (lstIngresosMes12.size() > 0) {
                                for (RentabilidadManejoForestalDetalleEntity det : lstIngresosMes12) {
                                    cell = new PdfPCell(new Paragraph(
                                            det.getMonto() != null ? det.getMonto().toString() : "", contenido));
                                    cell.setFixedHeight(size);
                                    table.addCell(cell);
                                }
                            } else {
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
            }

        }

        return table;
    }

    public PdfPTable createEvaluacionAmbientalA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        EvaluacionAmbientalActividadEntity actividadEntity = new EvaluacionAmbientalActividadEntity();
        actividadEntity.setIdPlanManejo(idPlanManejo);
        actividadEntity.setTipoActividad("FACTOR");
        List<EvaluacionAmbientalActividadEntity> lista = evaluacionAmbientalRepository
                .listarEvaluacionActividadFiltro(actividadEntity);
        String actividad = "";
        int cantAprove = 0, preApro = 0, aprove = 0, postAprov = 0;
        PdfPTable table = null;
        PdfPTable table1 = null;
        PdfPTable table2 = null;
        PdfPTable table3 = null;
        if (lista != null) {
            EvaluacionAmbientalAprovechamientoEntity aprovechamientoEntity = new EvaluacionAmbientalAprovechamientoEntity();
            aprovechamientoEntity.setIdPlanManejo(idPlanManejo);
            aprovechamientoEntity.setTipoAprovechamiento("");
            List<EvaluacionAmbientalAprovechamientoEntity> listaAprovecha = evaluacionAmbientalRepository
                    .listarEvaluacionAprovechamientoFiltro(aprovechamientoEntity);
            if (listaAprovecha.size() > 0) {

                List<EvaluacionAmbientalAprovechamientoEntity> lstPreApro = listaAprovecha.stream()
                        .filter(p -> p.getTipoAprovechamiento().equals("PREAPR")).collect(Collectors.toList());
                if (lstPreApro.size() == 0) {
                    cantAprove++;
                } else {
                    cantAprove += lstPreApro.size();
                    preApro = lstPreApro.size();
                }
                List<EvaluacionAmbientalAprovechamientoEntity> lstApro = listaAprovecha.stream()
                        .filter(p -> p.getTipoAprovechamiento().equals("APROVE")).collect(Collectors.toList());
                if (lstApro.size() == 0) {
                    cantAprove++;
                } else {
                    cantAprove += lstApro.size();
                    aprove = lstApro.size();
                }
                List<EvaluacionAmbientalAprovechamientoEntity> lstPostApro = listaAprovecha.stream()
                        .filter(p -> p.getTipoAprovechamiento().equals("POSTAP")).collect(Collectors.toList());
                if (lstPostApro.size() == 0) {
                    cantAprove++;
                } else {
                    cantAprove += lstPostApro.size();
                    postAprov = lstPostApro.size();
                }
            }

            table = new PdfPTable(cantAprove + 3);
            table1 = new PdfPTable(preApro);
            table2 = new PdfPTable(aprove);
            table3 = new PdfPTable(postAprov);
            PdfPCell cell;
            table.setWidthPercentage(100);
            float[] values = new float[cantAprove + 3];
            for (int j = 0; j < values.length; j++) {
                if (j == 0) {
                    values[j] = 80;
                } else if (j > 0 && j < values.length - 2) {
                    values[j] = 60;
                } else {
                    values[j] = 40;
                }
            }

            cell = new PdfPCell(new Paragraph(
                    "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tIDENTIFICACIÓN DE IMPACTOS AMBIENTALES", cabecera));
            cell.setFixedHeight(40);
            cell.setColspan(cantAprove + 3);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Factores \nambientales", cabeceraPeque));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Caracterización \nde impactos", cabeceraPeque));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tActividades", cabeceraPeque));
            cell.setFixedHeight(40);
            cell.setColspan(cantAprove);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Medidas \n\t\tde\n Mitigación", cabeceraPeque));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
            table.addCell(cell);

            List<EvaluacionAmbientalAprovechamientoEntity> lstPreApro = listaAprovecha.stream()
                    .filter(p -> p.getTipoAprovechamiento().equals("PREAPR")).collect(Collectors.toList());
            List<EvaluacionAmbientalAprovechamientoEntity> lstApro = listaAprovecha.stream()
                    .filter(p -> p.getTipoAprovechamiento().equals("APROVE")).collect(Collectors.toList());
            List<EvaluacionAmbientalAprovechamientoEntity> lstPostApro = listaAprovecha.stream()
                    .filter(p -> p.getTipoAprovechamiento().equals("POSTAP")).collect(Collectors.toList());
            if (lstPreApro.size() > 0) {
                cell = new PdfPCell(new Paragraph("\t\t\t\t\t\tPre \n\t\t\t\t\t\tAprovechamiento", cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(lstPreApro.size());
                table.addCell(cell);
            } else {
                cell = new PdfPCell(new Paragraph("\t\t\t\t\t\tPre \n\t\t\t\t\t\tAprovechamiento", cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(1);
                table.addCell(cell);
            }

            if (lstApro.size() > 0) {
                cell = new PdfPCell(new Paragraph("\t\t\t\tAprovechamiento", cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(lstApro.size());
                table.addCell(cell);
            } else {
                cell = new PdfPCell(new Paragraph("\t\t\t\tAprovechamiento", cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(1);
                table.addCell(cell);
            }

            if (lstPostApro.size() > 0) {
                cell = new PdfPCell(new Paragraph("\t\t\t\t\t\tPost \n\t\t\t\t\t\tAprovechamiento", cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(lstPostApro.size());
                table.addCell(cell);
            } else {
                cell = new PdfPCell(new Paragraph("\t\t\t\t\t\tPost \n\t\t\t\t\t\tAprovechamiento", cabecera));
                cell.setFixedHeight(40);
                cell.setColspan(1);
                table.addCell(cell);
            }

            if (lstPreApro.size() > 0) {
                for (EvaluacionAmbientalAprovechamientoEntity detalle1 : lstPreApro) {
                    cell = new PdfPCell(new Paragraph(
                            detalle1.getNombreAprovechamiento() != null ? detalle1.getNombreAprovechamiento().toString()
                                    : "",
                            cabeceraPeque));
                    cell.setFixedHeight(40);
                    table.addCell(cell);
                }
            } else {
                cell = new PdfPCell(new Paragraph("", cabeceraPeque));
                cell.setFixedHeight(40);
                table.addCell(cell);
            }

            if (lstApro.size() > 0) {
                for (EvaluacionAmbientalAprovechamientoEntity detalle1 : lstApro) {
                    cell = new PdfPCell(new Paragraph(
                            detalle1.getNombreAprovechamiento() != null ? detalle1.getNombreAprovechamiento().toString()
                                    : "",
                            cabeceraPeque));
                    cell.setFixedHeight(40);
                    table.addCell(cell);
                }
            } else {
                cell = new PdfPCell(new Paragraph("", cabeceraPeque));
                cell.setFixedHeight(40);
                table.addCell(cell);
            }

            if (lstPostApro.size() > 0) {
                for (EvaluacionAmbientalAprovechamientoEntity detalle1 : lstPostApro) {
                    cell = new PdfPCell(new Paragraph(
                            detalle1.getNombreAprovechamiento() != null ? detalle1.getNombreAprovechamiento().toString()
                                    : "",
                            cabeceraPeque));
                    cell.setFixedHeight(40);
                    table.addCell(cell);
                }
            } else {
                cell = new PdfPCell(new Paragraph("", cabeceraPeque));
                cell.setFixedHeight(40);
                table.addCell(cell);
            }

            /***********************************************************
             * CONTENIDO
             **********************************************************************************/

            String actividadCell = "", aprovechaCell = "", medidasMiti = "";
            int cantidad = cantAprove + 3;
            int cont = 0;
            int contadoCero = 0;
            EvaluacionAmbientalDto eval = new EvaluacionAmbientalDto();
            eval.setIdPlanManejo(idPlanManejo);
            List<EvaluacionAmbientalDto> listaEvaluacion = evaluacionAmbientalRepository
                    .listarEvaluacionAmbiental(eval);

            if (listaEvaluacion.size() > 0) {
                for (EvaluacionAmbientalDto evaluacionList : listaEvaluacion) {
                    if (cont == cantidad) {
                        cont = 0;
                    }
                    if (cont <= 0) {
                        if (contadoCero == 3) {
                            contadoCero = 0;
                        }
                        if (contadoCero == 0) {
                            actividadCell = evaluacionList.getNombreActividad();
                            cell = new PdfPCell(new Paragraph(
                                    evaluacionList.getNombreActividad() != null ? evaluacionList.getNombreActividad()
                                            : "",
                                    contenido));
                            cell.setFixedHeight(50);
                            cell.setRowspan(3);
                            table.addCell(cell);
                        }
                        contadoCero++;
                        cont++;
                    }
                    if (cont == 1) {
                        aprovechaCell = evaluacionList.getMedidasControl();
                        cell = new PdfPCell(new Paragraph(
                                evaluacionList.getMedidasControl() != null ? evaluacionList.getMedidasControl() : "",
                                contenido));
                        cell.setFixedHeight(50);
                        table.addCell(cell);
                        cont++;
                    }
                    if (cont > 1 && cont < cantidad - 1) {
                        // List<RentabilidadManejoForestalDto> lstIngresos= lstRMF.stream().filter(p->
                        // p.getIdTipoRubro()==1).collect(Collectors.toList());

                        cell = new PdfPCell(
                                new Paragraph(evaluacionList.getValorEvaluacion().equals("N") ? "" : "X", contenido));
                        cell.setFixedHeight(50);
                        table.addCell(cell);

                        cont++;
                    }
                    if (cont >= cantidad - 1) {
                        medidasMiti = evaluacionList.getMedidasMitigacion();
                        cell = new PdfPCell(new Paragraph(
                                evaluacionList.getMedidasMitigacion() != null ? evaluacionList.getMedidasMitigacion()
                                        : "",
                                contenido));
                        cell.setFixedHeight(50);
                        table.addCell(cell);
                        cont++;
                    }

                }

            }

        } else {
            table = new PdfPTable(6);
            PdfPCell cell;
            float[] values = new float[6];
            for (int j = 0; j < values.length; j++) {
                if (j == 0) {
                    values[j] = 80;
                } else if (j > 0 && j < values.length - 2) {
                    values[j] = 60;
                } else {
                    values[j] = 40;
                }
            }

            cell = new PdfPCell(new Paragraph("IDENTIFICACIÓN DE IMPACTOS AMBIENTALES", cabecera));
            cell.setFixedHeight(40);
            cell.setColspan(6);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Factores \n ambientales", cabecera));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Caracterización \nde impactos", cabecera));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Actividades", cabecera));
            cell.setFixedHeight(40);
            cell.setColspan(cantAprove);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Medidas \nde Mitigación", cabecera));
            cell.setFixedHeight(40);
            cell.setRowspan(3);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Pre \nAprovechamiento", cabecera));
            cell.setFixedHeight(40);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Aprovechamiento", cabecera));
            cell.setFixedHeight(40);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("Post \nAprovechamiento", cabecera));
            cell.setFixedHeight(40);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("", cabecera));
            cell.setFixedHeight(40);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("", cabecera));
            cell.setFixedHeight(40);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph("", cabecera));
            cell.setFixedHeight(40);
            table.addCell(cell);
        }

        return table;

    }

    public PdfPTable createAspectosCompPGMFA(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        PdfPCell cell;
        int size = 50;

        // 15. ASPECTOS COMPLEMENTARIOS (47)
        //InformacionGeneralDEMAEntity aspectosComRequest = new InformacionGeneralDEMAEntity();
        //aspectosComRequest.setCodigoProceso("POPAC");
        //aspectosComRequest.setIdPlanManejo(idPlanManejo);
        //ResultEntity<InformacionGeneralDEMAEntity> lstAspectos = infoGeneralDemaRepo
        //        .listarInformacionGeneralDema(aspectosComRequest);

        //if (lstAspectos.getData() != null) {
        //    for (InformacionGeneralDEMAEntity detalle : lstAspectos.getData()) {

        InformacionGeneralDto info = new InformacionGeneralDto();
        InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
        oip.setIdPlanManejo(idPlanManejo);
        var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
        if(listInfo!=null && !listInfo.isEmpty()){
            info = listInfo.get(0);
        }

                cell = new PdfPCell(
                        new Paragraph(info.getDetalle() != null ? info.getDetalle() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
        //    }
        //}

        return table;
    }

    public PdfPTable createAnexos5(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(10);// Genera una tabla de dos columnas
        PdfPCell cell;
        table.setWidthPercentage(100);
        int size = 40;

        // Anexo 5
        List<Anexo2Dto> lstLista = censoForestalRepository.ResultadosPOConcesionesAnexos2(idPlanManejo, "POPAC", null,
                null);

        cell = new PdfPCell(new Paragraph("N° \nFaja", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("N° Árbol\n(código)", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Especie", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("DAP \n (cm)", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Altura\n comercial \n(m)", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Calidad \n fuste", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Coordenadas UTM ", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Vc(m3) ", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Árbol Aprovechable /Semillero ", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("E", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("N", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (lstLista != null) {
            for (Anexo2Dto detalle : lstLista) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getNumeroFaja() != null ? detalle.getNumeroFaja().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getnArbol() != null ? detalle.getnArbol() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getNombreEspecies() != null ? detalle.getNombreEspecies().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getDap() != null ? detalle.getDap().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getAlturaComercial() != null ? detalle.getAlturaComercial().toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getCalidadFuste() != null ? detalle.getCalidadFuste().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getEste() != null ? detalle.getEste().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getNorte() != null ? detalle.getNorte().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getVolumen() != null ? detalle.getVolumen().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getCategoria() != null ? detalle.getCategoria().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createAnexos7(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(7);// Genera una tabla de dos columnas
        PdfPCell cell;
        table.setWidthPercentage(100);
        int size = 40;

        // Anexo 7
        List<Anexo2Dto> listaAnexo7 = censoForestalRepository.ResultadosAnexo7NoMaderable(idPlanManejo, "POPAC");

        cell = new PdfPCell(new Paragraph("N° \nFaja", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("N° Árbol\n(código)", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Especie", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Coordenadas UTM ", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("C* ", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Árbol o individuo Semillero ", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("E", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("N", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (listaAnexo7 != null) {

            for (Anexo2Dto detalle : listaAnexo7) {

                cell = new PdfPCell(
                        new Paragraph(detalle.getNumeroFaja() != null ? detalle.getNumeroFaja() : "", contenido));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getnArbol() != null ? detalle.getnArbol().toString() : "", contenido));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getNombreEspecies() != null ? detalle.getNombreEspecies().toString() : "", contenido));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getEste() != null ? detalle.getEste().toString() : "", contenido));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getNorte() != null ? detalle.getNorte().toString() : "", contenido));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle.getC() != null ? detalle.getC().toString() : "", contenido));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getCategoria() != null ? detalle.getCategoria().toString() : "", contenido));
                cell.setFixedHeight(25);
                table.addCell(cell);

            }
        }

        return table;
    }

    public PdfPTable createAnexos8(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        PdfPCell cell;
        table.setWidthPercentage(100);
        int size = 40;

        // Anexo 8
        List<ListaEspecieDto> listaAnexo8 = censoForestalRepository.ListaEspeciesInventariadasMaderables(idPlanManejo,
                "POPAC");

        cell = new PdfPCell(new Paragraph("Nombre común", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Nombre nativo", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Nombre Científico", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (listaAnexo8 != null) {

            for (ListaEspecieDto detalle : listaAnexo8) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getTextNombreComun() != null ? detalle.getTextNombreComun() : "", contenido));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getNombreNativo() != null ? detalle.getNombreNativo().toString() : "", contenido));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getTextNombreCientifico() != null ? detalle.getTextNombreCientifico().toString() : "",
                        contenido));
                cell.setFixedHeight(25);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createRentabilidadUtilidad(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(37);// Genera una tabla de dos columnas
        PdfPCell cell;
        float[] values = new float[37];
        for (int i = 0; i < values.length; i++) {
            if (i == 0) {
                values[i] = 100;
            } else {
                values[i] = 40;
            }
        }
        table.setWidths(values);
        table.setWidthPercentage(100);
        int size = 30;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 7f, Font.COURIER);

        Paragraph titlePara2 = new Paragraph("TOTAL", cabecera);
        titlePara2.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara2);
        cell.setRowspan(2);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);

        Paragraph titlePara4 = new Paragraph("Año 1", cabecera);
        titlePara4.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara4);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara5 = new Paragraph("Año 2", cabecera);
        titlePara5.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara5);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara6 = new Paragraph("Año 3", cabecera);
        titlePara6.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara6);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        // int i=0;
        String descripcion = "", codigoRentabilidad = "";
        PlanManejoEntity pme = new PlanManejoEntity();
        pme.setIdPlanManejo(idPlanManejo);
        pme.setCodigoParametro("POPAC");
        List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository
                .ListarRentabilidadManejoForestal(pme).getData();

        if (lstRMF != null) {

            for (RentabilidadManejoForestalDto renta1 : lstRMF) {
                descripcion = renta1.getDescripcion() != null ? renta1.getDescripcion().toString() : "";
                codigoRentabilidad = renta1.getCodigoRentabilidad() != null ? renta1.getCodigoRentabilidad().toString()
                        : "";
            }
            if (!descripcion.equals("NO HAY DATA EN EL PLAN PADRE") && codigoRentabilidad.equals("POPAC")) {

                List<RentabilidadManejoForestalDto> lstIngresos = lstRMF.stream().filter(p -> p.getIdTipoRubro() == 1)
                        .collect(Collectors.toList());
                List<RentabilidadManejoForestalDto> lstEgresos = lstRMF.stream().filter(p -> p.getIdTipoRubro() == 2)
                        .collect(Collectors.toList());

                double totalesIngresos[] = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
                double totalesEgresos[] = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
                double totalesEgresosFinales[] = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };

                for (int index = 0; index < lstIngresos.size(); index++) {
                    RentabilidadManejoForestalDto ingresos = lstIngresos.get(index);
                    if (ingresos.getCodigoRentabilidad().equals("POPAC")) {
                        List<RentabilidadManejoForestalDetalleEntity> listDetalleIngresos = ingresos
                                .getListRentabilidadManejoForestalDetalle();
                        for (int jj = 1; jj <= 3; jj++) {
                            int finalJj = jj;
                            for (int jndex = 1; jndex <= 12; jndex++) {
                                int finalJndex = jndex;
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMesi = listDetalleIngresos
                                        .stream().filter(p -> p.getAnio() == finalJj && p.getMes() == finalJndex)
                                        .collect(Collectors.toList());
                                int indice = 12 * (jj - 1) + (jndex - 1);
                                if (lstIngresosMesi.size() > 0) {
                                    RentabilidadManejoForestalDetalleEntity det = lstIngresosMesi.get(0);
                                    totalesIngresos[indice] = totalesIngresos[indice]
                                            + (det.getMonto() != null ? det.getMonto() : 0);
                                    totalesEgresosFinales[indice] = totalesEgresosFinales[indice]
                                            + (det.getMonto() != null ? det.getMonto() : 0);
                                } else {
                                    totalesIngresos[indice] = totalesIngresos[indice] + 0;
                                    totalesEgresosFinales[indice] = totalesEgresosFinales[indice] + 0;
                                }
                            }
                        }
                    } else {
                        totalesIngresos = null;
                        totalesEgresos = null;
                        totalesEgresosFinales = null;

                    }
                }

                for (int index = 0; index < lstEgresos.size(); index++) {
                    RentabilidadManejoForestalDto egresos = lstEgresos.get(index);
                    if (egresos.getCodigoRentabilidad().equals("POPAC")) {
                        List<RentabilidadManejoForestalDetalleEntity> listDetalleEgresos = egresos
                                .getListRentabilidadManejoForestalDetalle();
                        for (int jj = 1; jj <= 3; jj++) {
                            int finalJj = jj;
                            for (int jndex = 1; jndex <= 12; jndex++) {
                                int finalJndex = jndex;
                                List<RentabilidadManejoForestalDetalleEntity> lstEgresosMesi = listDetalleEgresos
                                        .stream().filter(p -> p.getAnio() == finalJj && p.getMes() == finalJndex)
                                        .collect(Collectors.toList());
                                int indice = 12 * (jj - 1) + (jndex - 1);
                                if (lstEgresosMesi.size() > 0) {
                                    RentabilidadManejoForestalDetalleEntity det = lstEgresosMesi.get(0);
                                    totalesEgresos[indice] = totalesEgresos[indice]
                                            + (det.getMonto() != null ? det.getMonto() : 0);
                                    totalesEgresosFinales[indice] = totalesEgresosFinales[indice]
                                            - (det.getMonto() != null ? det.getMonto() : 0);
                                } else {
                                    totalesEgresos[indice] = totalesEgresos[indice] + 0;
                                    totalesEgresosFinales[indice] = totalesEgresosFinales[indice] - 0;
                                }
                            }
                        }
                    } else {
                        totalesIngresos = null;
                        totalesEgresos = null;
                        totalesEgresosFinales = null;

                    }
                }

                if (totalesEgresosFinales != null) {
                    cell = new PdfPCell(new Paragraph("Utilidad total: (Ingresos - Egresos)", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                    for (double ingre : totalesEgresosFinales) {
                        cell = new PdfPCell(new Paragraph(String.valueOf(ingre), contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }

        }
        return table;
    }

    public PdfPTable createRentabilidadTotal(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(37);// Genera una tabla de dos columnas
        PdfPCell cell;
        float[] values = new float[37];
        for (int i = 0; i < values.length; i++) {
            if (i == 0) {
                values[i] = 100;
            } else {
                values[i] = 40;
            }
        }
        table.setWidths(values);
        table.setWidthPercentage(100);
        int size = 30;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 7f, Font.COURIER);

        Paragraph titlePara2 = new Paragraph("TOTAL", cabecera);
        titlePara2.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara2);
        cell.setRowspan(2);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);

        Paragraph titlePara4 = new Paragraph("Año 1", cabecera);
        titlePara4.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara4);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara5 = new Paragraph("Año 2", cabecera);
        titlePara5.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara5);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);
        Paragraph titlePara6 = new Paragraph("Año 3", cabecera);
        titlePara6.setAlignment(Element.ALIGN_CENTER);
        cell = new PdfPCell(titlePara6);
        cell.setColspan(12);
        cell.setVerticalAlignment(3);
        cell.isUseAscender();
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        cell = new PdfPCell(new Paragraph("1", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("2", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("3", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("4", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("5", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("6", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("7", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("8", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("9", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("10", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("11", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("12", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        // int i=0;
        String descripcion = "", codigoRentabilidad = "";
        PlanManejoEntity pme = new PlanManejoEntity();
        pme.setIdPlanManejo(idPlanManejo);
        pme.setCodigoParametro("POPAC");
        List<RentabilidadManejoForestalDto> lstRMF = (List<RentabilidadManejoForestalDto>) rentabilidadManejoForestalRepository
                .ListarRentabilidadManejoForestal(pme).getData();

        if (lstRMF != null) {

            for (RentabilidadManejoForestalDto renta1 : lstRMF) {
                descripcion = renta1.getDescripcion() != null ? renta1.getDescripcion().toString() : "";
                codigoRentabilidad = renta1.getCodigoRentabilidad() != null ? renta1.getCodigoRentabilidad().toString()
                        : "";
            }
            if (!descripcion.equals("NO HAY DATA EN EL PLAN PADRE") && codigoRentabilidad.equals("POPAC")) {

                List<RentabilidadManejoForestalDto> lstIngresos = lstRMF.stream().filter(p -> p.getIdTipoRubro() == 1)
                        .collect(Collectors.toList());
                List<RentabilidadManejoForestalDto> lstEgresos = lstRMF.stream().filter(p -> p.getIdTipoRubro() == 2)
                        .collect(Collectors.toList());

                double totalesIngresos[] = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
                double totalesEgresos[] = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
                double totalesEgresosFinales[] = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
                double totalesEgresosFinalesPorc[] = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
                        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };

                for (int index = 0; index < lstIngresos.size(); index++) {
                    RentabilidadManejoForestalDto ingresos = lstIngresos.get(index);
                    if (ingresos.getCodigoRentabilidad().equals("POPAC")) {
                        List<RentabilidadManejoForestalDetalleEntity> listDetalleIngresos = ingresos
                                .getListRentabilidadManejoForestalDetalle();
                        for (int jj = 1; jj <= 3; jj++) {
                            int finalJj = jj;
                            for (int jndex = 1; jndex <= 12; jndex++) {
                                int finalJndex = jndex;
                                List<RentabilidadManejoForestalDetalleEntity> lstIngresosMesi = listDetalleIngresos
                                        .stream().filter(p -> p.getAnio() == finalJj && p.getMes() == finalJndex)
                                        .collect(Collectors.toList());
                                int indice = 12 * (jj - 1) + (jndex - 1);
                                if (lstIngresosMesi.size() > 0) {
                                    RentabilidadManejoForestalDetalleEntity det = lstIngresosMesi.get(0);
                                    totalesIngresos[indice] = totalesIngresos[indice]
                                            + (det.getMonto() != null ? det.getMonto() : 0);
                                    totalesEgresosFinales[indice] = totalesEgresosFinales[indice]
                                            + (det.getMonto() != null ? det.getMonto() : 0);
                                } else {
                                    totalesIngresos[indice] = totalesIngresos[indice] + 0;
                                    totalesEgresosFinales[indice] = totalesEgresosFinales[indice] + 0;
                                }
                            }
                        }
                    } else {
                        totalesIngresos = null;
                        totalesEgresos = null;
                        totalesEgresosFinales = null;
                        totalesEgresosFinalesPorc = null;

                    }

                }

                for (int index = 0; index < lstEgresos.size(); index++) {
                    RentabilidadManejoForestalDto egresos = lstEgresos.get(index);
                    List<RentabilidadManejoForestalDetalleEntity> listDetalleEgresos = egresos
                            .getListRentabilidadManejoForestalDetalle();
                    if (egresos.getCodigoRentabilidad().equals("POPAC")) {
                        for (int jj = 1; jj <= 3; jj++) {
                            int finalJj = jj;
                            for (int jndex = 1; jndex <= 12; jndex++) {
                                int finalJndex = jndex;
                                List<RentabilidadManejoForestalDetalleEntity> lstEgresosMesi = listDetalleEgresos
                                        .stream().filter(p -> p.getAnio() == finalJj && p.getMes() == finalJndex)
                                        .collect(Collectors.toList());
                                int indice = 12 * (jj - 1) + (jndex - 1);
                                if (lstEgresosMesi.size() > 0) {
                                    RentabilidadManejoForestalDetalleEntity det = lstEgresosMesi.get(0);
                                    totalesEgresos[indice] = totalesEgresos[indice]
                                            + (det.getMonto() != null ? det.getMonto() : 0);
                                    totalesEgresosFinales[indice] = totalesEgresosFinales[indice]
                                            - (det.getMonto() != null ? det.getMonto() : 0);
                                    totalesEgresosFinalesPorc[indice] = (totalesEgresosFinales[indice]
                                            / totalesEgresos[indice]) * 100;
                                } else {
                                    totalesEgresos[indice] = totalesEgresos[indice] + 0;
                                    totalesEgresosFinales[indice] = totalesEgresosFinales[indice] - 0;
                                    totalesEgresosFinalesPorc[indice] = totalesEgresosFinalesPorc[indice] + 0;
                                }
                            }
                        }
                    } else {
                        totalesIngresos = null;
                        totalesEgresos = null;
                        totalesEgresosFinales = null;
                        totalesEgresosFinalesPorc = null;

                    }
                }

                if (totalesEgresosFinalesPorc != null) {
                    cell = new PdfPCell(new Paragraph("Rentabilidad (%): (Utilidad total/Egresos) x100", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    for (double ingre : totalesEgresosFinalesPorc) {
                        // for (int i=0;i<38;i++) {
                        if(String.valueOf(ingre).equals("NaN")){
                            cell = new PdfPCell(
                                    new Paragraph(" - " + " %", contenido));
                        }
                        else{
                            cell = new PdfPCell(
                                    new Paragraph(String.valueOf(redondearDecimales(ingre, 3)) + " %", contenido));
                        }
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }

            }

        }
        return table;
    }

    public PdfPTable createResumenActividades(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 2 - Resumen de actividades 2
        // 2.1
        ResumenActividadPoEntity resumenRequest = new ResumenActividadPoEntity();
        resumenRequest.setCodTipoResumen("POPAC");
        resumenRequest.setIdPlanManejo(idPlanManejo);
        List<ResumenActividadPoEntity> lstResumen = resumenActividadPoRepository
                .ListarResumenActividad_Detalle(resumenRequest);
        if (lstResumen != null && !lstResumen.isEmpty()) {
            List<ResumenActividadPoEntity> listPGMFEVALI = lstResumen.stream()
                    .filter(eval -> eval.getCodigoSubResumen() != null && eval.getCodigoSubResumen().equals("POPACRA"))
                    .collect(Collectors.toList());
            if (listPGMFEVALI != null && !listPGMFEVALI.isEmpty()) {
                for (ResumenActividadPoEntity resumen : listPGMFEVALI) {

                    cell = new PdfPCell(new Paragraph("Nro PC", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(resumen.getNroPcs() != null ? resumen.getNroPcs().toString() : "",
                            contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                    cell = new PdfPCell(new Paragraph("Área (ha)", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(resumen.getAreaHa() != null
                            ? convertBigDecimalToFourDecimalsSm(BigDecimal.valueOf(resumen.getAreaHa()))
                            : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                }
            }
        }
        return table;
    }

    public PdfPTable createResumenActividadFrenteCortaPOCC(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 2 - Resumen de actividades 2
        // 2.1
        ResumenActividadPoEntity resumenRequest = new ResumenActividadPoEntity();
        resumenRequest.setCodTipoResumen("POPAC");
        resumenRequest.setIdPlanManejo(idPlanManejo);
        List<ResumenActividadPoEntity> lstResumen = resumenActividadPoRepository
                .ListarResumenActividad_Detalle(resumenRequest);

        cell = new PdfPCell(new Paragraph("Actividades", titulo));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Indicadores", titulo));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Programado", titulo));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Realizado", titulo));
        cell.setFixedHeight(size);
        table.addCell(cell);
        String actividad1 = "", actividad2 = "";
        Integer contador1 = 0;
        if (lstResumen != null && !lstResumen.isEmpty()) {
            List<ResumenActividadPoEntity> listPGMFEVALI = lstResumen.stream()
                    .filter(eval -> eval.getCodigoSubResumen() != null && eval.getCodigoSubResumen().equals("POPACRA"))
                    .collect(Collectors.toList());
            List<ResumenActividadPoDetalleEntity> lstListaDetalle = new ArrayList<>();
            if (listPGMFEVALI.size() > 0) {
                ResumenActividadPoEntity PGMFEVALI = listPGMFEVALI.get(0);
                lstListaDetalle = PGMFEVALI.getListResumenActividadDetalle();
            }

            List<String> listActividades = new ArrayList<>();

            if (lstListaDetalle != null && !lstListaDetalle.isEmpty()) {
                for (ResumenActividadPoDetalleEntity resumen : lstListaDetalle) {
                    actividad1 = resumen.getActividad() != null ? resumen.getActividad() : "";
                    listActividades.add(actividad1);
                }
            }

            if (lstListaDetalle != null && !lstListaDetalle.isEmpty()) {
                for (ResumenActividadPoDetalleEntity resumen : lstListaDetalle) {
                    actividad1 = resumen.getActividad() != null ? resumen.getActividad() : "";

                    List<String> listActividadesFor = listActividades.stream()
                            .filter(q -> q.equals(resumen.getActividad())).collect(Collectors.toList());
                    if (!actividad1.equals(actividad2)) {
                        actividad2 = actividad1;
                        cell = new PdfPCell(
                                new Paragraph(resumen.getActividad() != null ? resumen.getActividad() : "", contenido));
                        cell.setRowspan(listActividadesFor.size());
                        table.addCell(cell);
                    }

                    cell = new PdfPCell(
                            new Paragraph(resumen.getIndicador() != null ? resumen.getIndicador() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                    cell = new PdfPCell(
                            new Paragraph(resumen.getProgramado() != null ? resumen.getProgramado() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                    cell = new PdfPCell(
                            new Paragraph(resumen.getRealizado() != null ? resumen.getRealizado() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                }
            }
        }
        return table;
    }

    public PdfPTable createResumenActividadesR(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 30;

        // 2 - Resumen de actividades 2
        // 2.1
        ResumenActividadPoEntity resumenRequest = new ResumenActividadPoEntity();
        resumenRequest.setCodTipoResumen("POPAC");
        resumenRequest.setIdPlanManejo(idPlanManejo);
        List<ResumenActividadPoEntity> lstResumen = resumenActividadPoRepository
                .ListarResumenActividad_Detalle(resumenRequest);

        if (lstResumen != null && !lstResumen.isEmpty()) {
            List<ResumenActividadPoEntity> listPGMFEVALI = lstResumen.stream()
                    .filter(eval -> eval.getCodigoSubResumen() != null && eval.getCodigoSubResumen().equals("POPACRPA"))
                    .collect(Collectors.toList());
            List<ResumenActividadPoDetalleEntity> lstListaDetalle = new ArrayList<>();
            if (listPGMFEVALI.size() > 0) {
                ResumenActividadPoEntity PGMFEVALI = listPGMFEVALI.get(0);
                lstListaDetalle = PGMFEVALI.getListResumenActividadDetalle();
            }

            if (lstListaDetalle != null && !lstResumen.isEmpty()) {
                for (ResumenActividadPoDetalleEntity resumen : lstListaDetalle) {

                    cell = new PdfPCell(
                            new Paragraph(resumen.getResumen() != null ? resumen.getResumen() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                }
            }
        }
        return table;
    }

    public PdfPTable createInfBasicaUbicacion(PdfWriter writer, Integer idPlanManejo, String token) throws Exception {

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;
        // 4 - INFORMACIÓN BASICA DE LA PARCELA DE CORTA (PC)
        // 4.1 -- 4
        List<InfBasicaAereaDetalleDto> items = informacionBasicaRepository.listarInfBasicaAerea("POPAC",
                idPlanManejo, "POPACINFBAAFUEAA");
        if (items.size() > 0) {
            InfBasicaAereaDetalleDto item = items.get(0);
            GeometriaEspacialRequest parametros = new GeometriaEspacialRequest();
            parametros.setTipoGeometria("TPPARC");
            parametros.setIdPlanManejo(idPlanManejo);
            ResultClassEntity respuestaParcela = this.servicioPlanManejoGeometria
                    .encontrarGeometrias(parametros);
            Double areaTotal = 0D;
            String parcelasTotal = "";
            if (respuestaParcela.getSuccess() == true) {
                Map<String, Object> itemParcela = (Map<String, Object>) respuestaParcela
                        .getData();
                PlanManejoGeometriaResponse geometriaResponse = (PlanManejoGeometriaResponse) itemParcela
                        .get("TPPARC");
                areaTotal = geometriaResponse.getFeatures().stream().mapToDouble(t -> t.getArea()).sum()
                        / 10000;
                parcelasTotal = geometriaResponse.getFeatures().stream().map(t -> t.getNombre())
                        .collect(Collectors.joining(", "));
            }
            String parcelas = "Número de la(s) parcela(s): " + parcelasTotal;
            String areaParcelas = "Área total (Ha): " + this.convertDoubleToFourDecimalsSm(areaTotal);// convertBigDecimalToFourDecimalsSm
            String departamento = "Departamento: " + item.getNombreDepartamento();
            String provincia = "Provincia: " + item.getNombreProvincia();
            String distrito = "Distrito: " + item.getNombreDistrito();
            String cuenca = "Cuenca/Subcuenca: " + item.getCuenca();

            cell = new PdfPCell(new Paragraph(parcelas, contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(areaParcelas, contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(departamento, contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(provincia, contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(distrito, contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(cuenca, contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
        }

        return table;

    }

    public PdfPTable createInfBasicaPC(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 20;

        // 4.2 --6
        GeometriaEspacialRequest parametros = new GeometriaEspacialRequest();
        parametros.setTipoGeometria("TPPARC");
        parametros.setIdPlanManejo(idPlanManejo);
        ResultClassEntity respuestaParcela = this.servicioPlanManejoGeometria.encontrarGeometrias(parametros);
        if (respuestaParcela.getSuccess() == true) {
            Map<String, Object> itemParcela = (Map<String, Object>) respuestaParcela
                    .getData();
            PlanManejoGeometriaResponse geometriaResponse = (PlanManejoGeometriaResponse) itemParcela
                    .get("TPPARC");
            var parcelasTotal = geometriaResponse.getFeatures().stream()
                    .map(t -> t.getProperties().get("pc").toString())
                    .collect(Collectors.joining(", "));
            respuestaParcela = this.servicioPlanManejoGeometria.encontrarVerticesPorPropiedad(idPlanManejo,
                    "TPVERTPARC", "pc", parcelasTotal);
            if (respuestaParcela.getSuccess() == true) {

            }
        }

        cell = new PdfPCell(new Paragraph("Anexo o Sector", cabecera));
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

        return table;
    }

    public PdfPTable createActAprovDeli(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        float[] values = new float[3];
        values[0] = 110;
        values[1] = 30;
        values[2] = 130;
        table.setWidths(values);
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        // 5.1
        ActividadAprovechamientoParam actAprov = new ActividadAprovechamientoParam();
        actAprov.setIdPlanManejo(idPlanManejo);
        actAprov.setCodActvAprove("POPAC");
        ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository
                .ListarActvidadAprovechamiento(actAprov);

        cell = new PdfPCell(new Paragraph("Sistema de Demarcación", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Modo de Implementación", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (lstAprovechamiento != null) {
            List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                    .filter(eval -> eval.getCodSubActvAprove().equals("POPACAADAAA")).collect(Collectors.toList());

            List<ActividadAprovechamientoDetEntity> lstListaDetalle = new ArrayList<>();
            if (lstListaFil.size() > 0) {
                ActividadAprovechamientoEntity PGMFEVALI = lstListaFil.get(0);
                lstListaDetalle = PGMFEVALI.getLstactividadDet();
            }
            if (lstListaDetalle != null) {
                List<ActividadAprovechamientoDetEntity> lstListaDet = lstListaDetalle.stream()
                        .filter(eval -> eval.getCodActvAproveDet().equals("POPACAADAAA")).collect(Collectors.toList());
                String estado = "";

                if (lstListaDet != null) {
                    for (ActividadAprovechamientoDetEntity detalle : lstListaDet) {
                        if (detalle.getDetalle().equals("S")) {
                            estado = "X";
                        } else {
                            estado = "";
                        }
                        cell = new PdfPCell(new Paragraph(
                                detalle.getOperaciones() != null ? detalle.getOperaciones().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(estado, contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                    }
                }
            }

        }

        return table;
    }

    public PdfPTable createActAprovDeliDistancia(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 40;

        // 5.1
        ActividadAprovechamientoParam actAprov = new ActividadAprovechamientoParam();
        actAprov.setIdPlanManejo(idPlanManejo);
        actAprov.setCodActvAprove("POPAC");
        ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository
                .ListarActvidadAprovechamiento(actAprov);

        if (lstAprovechamiento != null) {
            List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                    .filter(eval -> eval.getCodSubActvAprove().equals("POPACAADAAA")).collect(Collectors.toList());

            if (!lstListaFil.isEmpty()) {
                for (ActividadAprovechamientoEntity detalle : lstListaFil) {
                    cell = new PdfPCell(
                            new Paragraph(detalle.getTrochas() != null ? detalle.getTrochas() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                }
            }

        }

        return table;
    }

    public PdfPTable createEspeciesAprove1(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(1);// Genera una tabla de dos columnas
        table.setWidthPercentage(100);
        PdfPCell cell;
        int size = 50;
        Font cabecera = new Font(Font.HELVETICA, 8f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);

        // 5.1
        ActividadAprovechamientoParam actAprov = new ActividadAprovechamientoParam();
        actAprov.setIdPlanManejo(idPlanManejo);
        actAprov.setCodActvAprove("POPAC");
        ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository
                .ListarActvidadAprovechamiento(actAprov);

        List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                .filter(eval -> eval.getCodSubActvAprove().equals("POPACAACC")).collect(Collectors.toList());
        if (!lstListaFil.isEmpty()) {
            for (ActividadAprovechamientoEntity detalle : lstListaFil) {
                cell = new PdfPCell(
                        new Paragraph(detalle.getMetodologia() != null ? detalle.getMetodologia() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createEspeciesAprove(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 8f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);

        List<ActividadAprovechamientoEspecieEntity> lsEspeciesRegistradas = new ArrayList<>();
        String tipoRegistro = "TCENCEN";
        ResultClassEntity response = inventarioCensoForestalDetalleService.listarEspeciesPorPlanManejo(idPlanManejo,
                tipoRegistro, null);

        if (response.getData() != null) {
            lsEspeciesRegistradas = (List<ActividadAprovechamientoEspecieEntity>) response.getData();
        }

        cell = new PdfPCell(new Paragraph("Nombre común", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Nombre Científico", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("DMC (cm)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (!lsEspeciesRegistradas.isEmpty()) {
            for (ActividadAprovechamientoEspecieEntity detalle : lsEspeciesRegistradas) {
                cell = new PdfPCell(
                        new Paragraph(detalle.getNombreComun() != null ? detalle.getNombreComun() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getNombreCientifico() != null ? detalle.getNombreCientifico() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getDmc() != null ? String.valueOf(redondearDecimales(detalle.getDmc().doubleValue(), 2))
                                : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createCensoResultadosAprov(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 8f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);

        cell = new PdfPCell(new Paragraph("Área total censada (ha)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("N° especies censadas", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("N° árboles censados", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        ResultEntity response = service.recursosForestalesMaderables(idPlanManejo, null, null);
        RecursosForestalesMaderablesDTO recursosforestales = (RecursosForestalesMaderablesDTO) response.getItem();

        if (recursosforestales != null) {
            cell = new PdfPCell(new Paragraph(recursosforestales.getAreaTotalCensada() != null
                    ? convertBigDecimalToFourDecimalsSm(recursosforestales.getAreaTotalCensada())
                    : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(recursosforestales.getEspeciesCensadas() != null
                    ? String.valueOf(recursosforestales.getEspeciesCensadas())
                    : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(recursosforestales.getArbolesCensados() != null
                    ? String.valueOf(recursosforestales.getArbolesCensados())
                    : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
        }

        return table;
    }

    public PdfPTable createCensoResultadosAprovTabla(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(11);// Genera una tabla de dos columnas
        PdfPCell cell;
        table.setWidthPercentage(100);
        int size = 25;
        float[] values = new float[11];
        for (int i = 0; i < values.length; i++) {
            if (i == 0) {
                values[i] = 110;
            } else {
                values[i] = 30;
            }
        }

        table.setWidths(values);

        Font cabecera = new Font(Font.HELVETICA, 8f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);

        ResultEntity response = service.recursosForestalesMaderables(idPlanManejo, null, null);
        RecursosForestalesMaderablesDTO recursosforestales = (RecursosForestalesMaderablesDTO) response.getItem();

        if (recursosforestales != null) {
            for (RecursosForestalesMaderablesParcelaDTO dto : recursosforestales
                    .getRecursosForestalesMaderablesParcelas()) {

                cell = new PdfPCell(new Paragraph(
                        "Parcela de corta: " + dto.getParcela() + "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tÁrea de la PC:"
                                + convertBigDecimalToFourDecimalsSm(dto.getAreaParcela()),
                        cabecera));
                cell.setFixedHeight(size);
                cell.setColspan(11);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Nombre común", cabecera));
                cell.setFixedHeight(size);
                cell.setRowspan(2);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Var.", cabecera));
                cell.setFixedHeight(size);
                cell.setRowspan(2);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        "\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\tDAP (cm)", cabecera));
                cell.setFixedHeight(size);
                cell.setColspan(7);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Total en PC", cabecera));
                cell.setFixedHeight(size);
                cell.setRowspan(2);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Total \npor ha", cabecera));
                cell.setFixedHeight(size);
                cell.setRowspan(2);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("30-40", cabecera));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("40-50", cabecera));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("50-60", cabecera));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("60-70", cabecera));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("70-80", cabecera));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("80-90", cabecera));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("90+", cabecera));
                cell.setFixedHeight(size);
                table.addCell(cell);
                List<ResultadosRFMTabla> listaResultados = new ArrayList<ResultadosRFMTabla>();
                if (!dto.getRecursosForestalesMaderablesParcelaDetalles().isEmpty()) {
                    for (RecursosForestalesMaderablesParcelaDetalleDTO detalle : dto
                            .getRecursosForestalesMaderablesParcelaDetalles()) {
                        ResultadosRFMTabla data = new ResultadosRFMTabla();
                        data.setNombreEspecie(detalle.getNombreComun());
                        data.setUnidadC("N");
                        data.setDap30a39(String.valueOf(detalle.getN30a40()));
                        data.setDap40a49(String.valueOf(detalle.getN40a50()));
                        data.setDap50a59(String.valueOf(detalle.getN50a60()));
                        data.setDap60a69(String.valueOf(detalle.getN60a70()));
                        data.setDap70a79(String.valueOf(detalle.getN70a80()));
                        data.setDap80a89(String.valueOf(detalle.getN80a90()));
                        data.setDap90aMas(String.valueOf(detalle.getN90amas()));
                        data.setDapTotalPC(String.valueOf(detalle.getTotalArboles()));
                        data.setDapTotalporHa(String.valueOf(detalle.getTotalArbolesHa()));
                        listaResultados.add(data);
                        ResultadosRFMTabla data2 = new ResultadosRFMTabla();
                        data2.setNombreEspecie(detalle.getNombreComun());
                        data2.setUnidadC("Vc (m3)");
                        data2.setDap30a39(String.valueOf(detalle.getV30a40()));
                        data2.setDap40a49(String.valueOf(detalle.getV40a50()));
                        data2.setDap50a59(String.valueOf(detalle.getV50a60()));
                        data2.setDap60a69(String.valueOf(detalle.getV60a70()));
                        data2.setDap70a79(String.valueOf(detalle.getV70a80()));
                        data2.setDap80a89(String.valueOf(detalle.getV80a90()));
                        data2.setDap90aMas(String.valueOf(detalle.getV90amas()));
                        data2.setDapTotalPC(String.valueOf(detalle.getTotalVolumen()));
                        data2.setDapTotalporHa(String.valueOf(detalle.getTotalVolumenHa()));
                        listaResultados.add(data2);
                    }
                }
                String nombreEspecie = "", nombreEspecie2 = "";
                if (!listaResultados.isEmpty()) {
                    for (ResultadosRFMTabla detalle2 : listaResultados) {
                        nombreEspecie = detalle2.getNombreEspecie() != null ? detalle2.getNombreEspecie() : "";
                        if (!nombreEspecie.equals(nombreEspecie2)) {
                            nombreEspecie2 = nombreEspecie;
                            cell = new PdfPCell(new Paragraph(
                                    detalle2.getNombreEspecie() != null ? detalle2.getNombreEspecie() : "", contenido));
                            cell.setFixedHeight(size);
                            cell.setRowspan(2);
                            table.addCell(cell);
                        }
                        cell = new PdfPCell(
                                new Paragraph(detalle2.getUnidadC() != null ? detalle2.getUnidadC() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(
                                new Paragraph(detalle2.getDap30a39() != null ? detalle2.getDap30a39() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(
                                new Paragraph(detalle2.getDap40a49() != null ? detalle2.getDap40a49() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(
                                new Paragraph(detalle2.getDap50a59() != null ? detalle2.getDap50a59() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(
                                new Paragraph(detalle2.getDap60a69() != null ? detalle2.getDap60a69() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(
                                new Paragraph(detalle2.getDap70a79() != null ? detalle2.getDap70a79() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(
                                new Paragraph(detalle2.getDap80a89() != null ? detalle2.getDap80a89() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle2.getDap90aMas() != null ? detalle2.getDap90aMas() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle2.getDapTotalPC() != null ? detalle2.getDapTotalPC() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle2.getDapTotalporHa() != null ? detalle2.getDapTotalporHa() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }

                cell = new PdfPCell(new Paragraph("", cabecera));
                cell.setFixedHeight(size);
                cell.setBorder(0);
                cell.setColspan(11);
                table.addCell(cell);

            }
        }
        return table;
    }

    public void createActividadAprovechamientoRecursosMPOCC(Document document, Integer idPlanManejo) throws Exception {

        try {

            ResultEntity data = inventarioCensoForestalDetalleService.recursosForestalesMaderables(idPlanManejo, null,
                    null);
            RecursosForestalesMaderablesDTO recursosforestales = new RecursosForestalesMaderablesDTO();
            List<RecursosForestalesMaderablesParcelaDTO> listaRecursosForestales = new ArrayList<>();
            if (data.getIsSuccess()) {
                recursosforestales = (RecursosForestalesMaderablesDTO) data.getItem();
                listaRecursosForestales = recursosforestales.getRecursosForestalesMaderablesParcelas();
            }

            PdfPTable tableCabecera = new PdfPTable(3);
            float[] medidaCeldas2 = { 1.20f, 1.20f, 1.20f };
            try {
                tableCabecera.setWidths(medidaCeldas2);
            } catch (DocumentException e) {
            }
            tableCabecera.setWidthPercentage(95);

            setearRowsColspanData(
                    "Área Total censada (ha): "
                            + convertBigDecimalToFourDecimalsSm(recursosforestales.getAreaTotalCensada()),
                    1, 1, tableCabecera, Element.ALIGN_CENTER);
            setearRowsColspanData("N° especies censadas: "
                    + (recursosforestales.getEspeciesCensadas() != null ? recursosforestales.getEspeciesCensadas()
                            : ""),
                    1, 1, tableCabecera, Element.ALIGN_CENTER);
            setearRowsColspanData("N° árboles censados: "
                    + (recursosforestales.getArbolesCensados() != null ? recursosforestales.getArbolesCensados() : ""),
                    1, 1, tableCabecera, Element.ALIGN_CENTER);

            document.add(tableCabecera);
            Paragraph preface = new Paragraph();
            addEmptyLine(preface, 1);
            document.add(preface);

            createDescripcionSubTitulo(document,
                    "Consignar el número de árboles aprovechables (N) y volumen comercial (Vc) por especie y clase");

            if (listaRecursosForestales != null && !listaRecursosForestales.isEmpty()) {

                for (RecursosForestalesMaderablesParcelaDTO e : listaRecursosForestales) {

                    PdfPTable table = new PdfPTable(11);
                    float[] medidaCeldas = { 1.20f, 0.40f, 0.40f, 0.40f, 0.40f, 0.40f, 0.40f, 0.40f, 0.40f, 0.40f,
                            0.40f };
                    try {
                        table.setWidths(medidaCeldas);
                    } catch (DocumentException ex) {
                    }
                    table.setWidthPercentage(95);

                    setearRowsColspanStatic("Parcela de corta: " + e.getParcela(), 1, 7, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Área de la PC: " + convertBigDecimalToFourDecimalsSm(e.getAreaParcela()),
                            1, 4, table, Element.ALIGN_CENTER);

                    setearRowsColspanStatic("Nombre Común", 2, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Var.", 2, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("DAP(cm)", 1, 7, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Total en PC", 2, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("Total por ha", 2, 1, table, Element.ALIGN_CENTER);

                    setearRowsColspanStatic("30-40", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("40-50", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("50-60", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("60-70", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("70-80", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("80-90", 1, 1, table, Element.ALIGN_CENTER);
                    setearRowsColspanStatic("90+", 1, 1, table, Element.ALIGN_CENTER);

                    for (RecursosForestalesMaderablesParcelaDetalleDTO y : e
                            .getRecursosForestalesMaderablesParcelaDetalles()) {

                        setearRowsColspanData(y.getNombreComun(), 2, 1, table, Element.ALIGN_CENTER);

                        setearRowsColspanData("N", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData((y.getN30a40() != null ? y.getN30a40().toString() : ""), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData((y.getN40a50() != null ? y.getN40a50().toString() : ""), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData((y.getN50a60() != null ? y.getN50a60().toString() : ""), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData((y.getN60a70() != null ? y.getN60a70().toString() : ""), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData((y.getN70a80() != null ? y.getN70a80().toString() : ""), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData((y.getN80a90() != null ? y.getN80a90().toString() : ""), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData((y.getN90amas() != null ? y.getN90amas().toString() : ""), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData((y.getTotalArboles() != null ? y.getTotalArboles().toString() : ""), 1, 1,
                                table, Element.ALIGN_CENTER);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(y.getTotalArbolesHa()), 1, 1, table,
                                Element.ALIGN_CENTER);

                        setearRowsColspanData("V", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getV30a40()), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getV40a50()), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getV50a60()), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getV60a70()), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getV70a80()), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getV80a90()), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData(convertBigDecimalToFourDecimals(y.getV90amas()), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(y.getTotalVolumen()), 1, 1, table,
                                Element.ALIGN_CENTER);
                        setearRowsColspanData(convertBigDecimalToFourDecimalsSm(y.getTotalVolumenHa()), 1, 1, table,
                                Element.ALIGN_CENTER);
                    }

                    setearRowsColspanData("Total", 1, 2, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalNoDecimals(e.getTotalN30a40()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalNoDecimals(e.getTotalN40a50()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalNoDecimals(e.getTotalN50a60()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalNoDecimals(e.getTotalN60a70()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalNoDecimals(e.getTotalN70a80()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalNoDecimals(e.getTotalN80a90()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalNoDecimals(e.getTotalN90amas()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalNoDecimals(e.getTotalNarboles()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(e.getTotalNarbolesHa()), 1, 1, table,
                            Element.ALIGN_CENTER);

                    setearRowsColspanData("Total", 1, 2, table, Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalToFourDecimals(e.getTotalV30a40()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalToFourDecimals(e.getTotalV40a50()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalToFourDecimals(e.getTotalV50a60()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalToFourDecimals(e.getTotalV60a70()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalToFourDecimals(e.getTotalV70a80()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalToFourDecimals(e.getTotalV80a90()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalToFourDecimals(e.getTotalV90amas()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(e.getTotalVolumen()), 1, 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData(convertBigDecimalToFourDecimalsSm(e.getTotalVolumenHa()), 1, 1, table,
                            Element.ALIGN_CENTER);

                    document.add(table);
                    preface = new Paragraph();
                    addEmptyLine(preface, 1);
                    document.add(preface);
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPGMFServiceImpl - createActividadAprovechamientoRecursosMPOCC " + e.getMessage());
        }

    }

    public PdfPTable createActAprovPlani(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(7);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 8f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);

        // 5.1
        ActividadAprovechamientoParam actAprov = new ActividadAprovechamientoParam();
        actAprov.setIdPlanManejo(idPlanManejo);
        actAprov.setCodActvAprove("POPAC");
        ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository
                .ListarActvidadAprovechamiento(actAprov);

        cell = new PdfPCell(new Paragraph("Nro", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Camino", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Construcción (km.)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Mantenimiento (km)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Alcantarillas (N°)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Puentes (N°)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Cunetas (n°)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                .filter(eval -> eval.getCodSubActvAprove().equals("POPACAAPCIA")).collect(Collectors.toList());

        List<ActividadAprovechamientoDetEntity> lstListaDetalle = new ArrayList<>();
        if (lstListaFil.size() > 0) {
            ActividadAprovechamientoEntity PGMFEVALI = lstListaFil.get(0);
            lstListaDetalle = PGMFEVALI.getLstactividadDet();
        }
        int contador = 0;
        for (ActividadAprovechamientoDetEntity detalle : lstListaDetalle) {
            contador++;
            cell = new PdfPCell(new Paragraph(contador + "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(
                    detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(
                    new Paragraph(detalle.getDetalle() != null ? detalle.getDetalle().toString() : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(
                    new Paragraph(detalle.getFamilia() != null ? detalle.getFamilia().toString() : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(
                    detalle.getObservacion() != null ? detalle.getObservacion().toString() : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(new Paragraph(
                    detalle.getOperaciones() != null ? detalle.getOperaciones().toString() : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(
                    new Paragraph(detalle.getPersonal() != null ? detalle.getPersonal().toString() : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);

        }

        return table;
    }

    public PdfPTable createActAprovPOACOperaCorta(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(2);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        // 5.1
        ActividadAprovechamientoParam actAprov = new ActividadAprovechamientoParam();
        actAprov.setIdPlanManejo(idPlanManejo);
        actAprov.setCodActvAprove("POPAC");
        ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository
                .ListarActvidadAprovechamiento(actAprov);

        cell = new PdfPCell(new Paragraph("", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                .filter(eval -> eval.getCodSubActvAprove().equals("POPACAAOC")).collect(Collectors.toList());

        List<ActividadAprovechamientoDetEntity> lstListaDetalle = new ArrayList<>();
        if (lstListaFil.size() > 0) {
            ActividadAprovechamientoEntity PGMFEVALI = lstListaFil.get(0);
            lstListaDetalle = PGMFEVALI.getLstactividadDet();
        }

        for (ActividadAprovechamientoDetEntity detalle : lstListaDetalle) {

            cell = new PdfPCell(new Paragraph(
                    detalle.getDescripcion() != null ? detalle.getDescripcion().toString() : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
            cell = new PdfPCell(
                    new Paragraph(detalle.getPersonal() != null ? detalle.getPersonal().toString() : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
        }
        return table;
    }

    public PdfPTable createActAprovPOACArras(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(2);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        // 5.1
        ActividadAprovechamientoParam actAprov = new ActividadAprovechamientoParam();
        actAprov.setIdPlanManejo(idPlanManejo);
        actAprov.setCodActvAprove("POPAC");
        ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository
                .ListarActvidadAprovechamiento(actAprov);

        cell = new PdfPCell(new Paragraph("", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                .filter(eval -> eval.getCodSubActvAprove().equals("POPACAAOAT")).collect(Collectors.toList());

        List<ActividadAprovechamientoDetEntity> lstListaDetalle = new ArrayList<>();
        if (!lstListaFil.isEmpty()) {
            ActividadAprovechamientoEntity PGMFEVALI = lstListaFil.get(0);
            lstListaDetalle = PGMFEVALI.getLstactividadDet();
        }

        List<ActividadAprovechamientoDetEntity> lstListaDet = lstListaDetalle.stream()
                .filter(eval -> eval.getCodSubActvAproveDet().equals("A")).collect(Collectors.toList());
        if (!lstListaDet.isEmpty()) {
            for (ActividadAprovechamientoDetEntity detalle : lstListaDet) {
                cell = new PdfPCell(new Paragraph(
                        detalle.getDescripcion() != null ? detalle.getDescripcion() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getPersonal() != null ? detalle.getPersonal() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);

            }
        }
        return table;
    }

    public String createActAprovMarcado1(Integer idPlanManejo) throws Exception {

        String response = "";

        // 5.1
        ActividadAprovechamientoParam actAprov = new ActividadAprovechamientoParam();
        actAprov.setIdPlanManejo(idPlanManejo);
        actAprov.setCodActvAprove("POPAC");
        ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository
                .ListarActvidadAprovechamiento(actAprov);

        List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                .filter(eval -> eval.getCodSubActvAprove().equals("POPACAAOAT")).collect(Collectors.toList());

        String manual = "MAN";
        String mecanizado = "MEC";
        String mixto = "MIX";
        if (lstListaFil != null) {
            for (ActividadAprovechamientoEntity detalle : lstListaFil) {
                if (detalle.getObservacion() != null) {
                    if (detalle.getObservacion().contains(manual)) {
                        response = "Arrastre:  Manual (X)  ";
                    } else {
                        response = "Arrastre:  Manual ()  ";
                    }
                    if (detalle.getObservacion().contains(mecanizado)) {
                        response += "Mecanizado (X) ";
                    } else {
                        response += "Mecanizado () ";
                    }

                    if (detalle.getObservacion().contains(mixto)) {
                        response += "Mixto (X) ";
                    } else {
                        response += "Mixto () ";
                    }
                } else {
                    response = "Arrastre:  Manual ()    Mecanizado ()    Mixto ()";
                }
            }

        } else {
            response = "Arrastre:  Manual ()    Mecanizado ()    Mixto ()";
        }
        return response;
    }

    public String createActAprovMarcado2(Integer idPlanManejo) throws Exception {

        String response = "";

        // 5.1
        ActividadAprovechamientoParam actAprov = new ActividadAprovechamientoParam();
        actAprov.setIdPlanManejo(idPlanManejo);
        actAprov.setCodActvAprove("POPAC");
        ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository
                .ListarActvidadAprovechamiento(actAprov);

        List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                .filter(eval -> eval.getCodSubActvAprove().equals("POPACAAOAT")).collect(Collectors.toList());

        String propio = "PRO";
        String alquilado = "ALQ";
        if (lstListaFil != null) {
            for (ActividadAprovechamientoEntity detalle : lstListaFil) {
                if (detalle.getDetalle() != null) {
                    if (detalle.getDetalle().contains(propio)) {
                        response = "Maquinaria/equipo:  Propio (X)  ";
                    } else {
                        response = "Maquinaria/equipo:  Propio ()  ";
                    }
                    if (detalle.getDetalle().contains(alquilado)) {
                        response += "Alquilado (X) ";
                    } else {
                        response += "Alquilado () ";
                    }
                } else {
                    response = "Maquinaria/equipo:  Propio ()    Alquilado ()";
                }
            }

        } else {
            response = "Maquinaria/equipo:  Propio ()    Alquilado ()";
        }
        return response;
    }

    public PdfPTable createActAprovPOACTrans(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 8f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);

        // 5.1
        ActividadAprovechamientoParam actAprov = new ActividadAprovechamientoParam();
        actAprov.setIdPlanManejo(idPlanManejo);
        actAprov.setCodActvAprove("POPAC");
        ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository
                .ListarActvidadAprovechamiento(actAprov);

        cell = new PdfPCell(new Paragraph("Transporte", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Personal (función y número)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Maquinaria / equupo (tipo y número)", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (lstAprovechamiento != null) {
            List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                    .filter(eval -> eval.getCodSubActvAprove().equals("POPACAAOAT")).collect(Collectors.toList());

            if (lstListaFil != null) {
                List<ActividadAprovechamientoDetEntity> lstListaDetalle = new ArrayList<>();
                if (!lstListaFil.isEmpty()) {
                    ActividadAprovechamientoEntity PGMFEVALI = lstListaFil.get(0);
                    lstListaDetalle = PGMFEVALI.getLstactividadDet();
                }

                List<ActividadAprovechamientoDetEntity> lstListaDet = lstListaDetalle.stream()
                        .filter(eval -> eval.getCodSubActvAproveDet().equals("T")).collect(Collectors.toList());

                if (!lstListaDet.isEmpty()) {
                    for (ActividadAprovechamientoDetEntity detalle : lstListaDet) {

                        cell = new PdfPCell(new Paragraph(
                                detalle.getDescripcion() != null ? detalle.getDescripcion() : "",
                                contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getPersonal() != null ? detalle.getPersonal() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getMaquinariaMaterial() != null ? detalle.getMaquinariaMaterial()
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

    public PdfPTable createActAprovPOACProce(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(1);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        // 5.1
        ActividadAprovechamientoParam actAprov = new ActividadAprovechamientoParam();
        actAprov.setIdPlanManejo(idPlanManejo);
        actAprov.setCodActvAprove("POPAC");
        ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository
                .ListarActvidadAprovechamiento(actAprov);

        if (lstAprovechamiento != null) {
            List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                    .filter(eval -> eval.getCodSubActvAprove().equals("POPACAAPL")).collect(Collectors.toList());
            if (lstListaFil != null) {
                for (ActividadAprovechamientoEntity detalle : lstListaFil) {

                    cell = new PdfPCell(
                            new Paragraph(detalle.getObservacion() != null ? detalle.getObservacion() : "", contenido));
                    cell.setFixedHeight(50);
                    table.addCell(cell);
                }
            }
        }

        return table;
    }

    public String createActAprovMarcado3(Integer idPlanManejo) throws Exception {

        String response = "";

        // 5.1
        ActividadAprovechamientoParam actAprov = new ActividadAprovechamientoParam();
        actAprov.setIdPlanManejo(idPlanManejo);
        actAprov.setCodActvAprove("POPAC");
        ResultEntity<ActividadAprovechamientoEntity> lstAprovechamiento = actividadAprovechamientoRepository
                .ListarActvidadAprovechamiento(actAprov);

        List<ActividadAprovechamientoEntity> lstListaFil = lstAprovechamiento.getData().stream()
                .filter(eval -> eval.getCodSubActvAprove().equals("POPACAAOAT")).collect(Collectors.toList());

        String terrestre = "TER";
        String fluvial = "FU";
        String mixto = "MIX";
        if (lstListaFil != null) {
            for (ActividadAprovechamientoEntity detalle : lstListaFil) {
                if (detalle.getDescripcion() != null) {
                    if (detalle.getDescripcion().contains(terrestre)) {
                        response = "Transporte:  Terrestre (X)  ";
                    } else {
                        response = "Transporte:  Terrestre ()  ";
                    }
                    if (detalle.getDescripcion().contains(fluvial)) {
                        response += "Fluvial (X) ";
                    } else {
                        response += "Fluvial () ";
                    }

                    if (detalle.getDescripcion().contains(mixto)) {
                        response += "Mixto (X) ";
                    } else {
                        response += "Mixto () ";
                    }
                } else {
                    response = "Transporte:  Terrestre ()    Fluvial ()    Mixto ()";
                }
            }

        } else {
            response = "Transporte:  Terrestre ()    Fluvial ()    Mixto ()";
        }
        return response;
    }

    public PdfPTable createActividadSilviculturalAplicacionPOAC(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        int sizeD = 350;
        float[] values = new float[3];
        values[0] = 110;
        values[1] = 30;
        values[2] = 130;
        table.setWidths(values);
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        /// 6 A
        ResultClassEntity<ActividadSilviculturalDto> lstActSilvicultural = actividadSilviculturalRepository
                .ListarActividadSilviculturalFiltroTipo(idPlanManejo, "POPAC1");

        cell = new PdfPCell(new Paragraph("Tratamiento Silviculturales", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción del tratamiento", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (lstActSilvicultural.getData() != null) {
            for (ActividadSilviculturalDetalleDto detalle : lstActSilvicultural.getData().getListaDetalle()) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getActividad() != null ? detalle.getActividad() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                if (detalle.getAccion() != null) {
                    if (detalle.getAccion()) {
                        cell = new PdfPCell(new Paragraph("(X)", contenido));
                    } else {
                        cell = new PdfPCell(new Paragraph("", contenido));
                    }
                } else {
                    cell = new PdfPCell(new Paragraph("", contenido));
                }

                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getDescripcionDetalle() != null ? detalle.getDescripcionDetalle() : "",
                        contenido));
                // cell.setFixedHeight(detalle.getAccion() ? sizeD : size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createActividadSilviculturalReforestacionPOAC(PdfWriter writer, Integer idPlanManejo)
            throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(2);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        int sizeD = 350;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        /// 6 B
        ResultClassEntity<ActividadSilviculturalDto> lstActSilvicultural = actividadSilviculturalRepository
                .ListarActividadSilviculturalFiltroTipo(idPlanManejo, "POPAC2");

        cell = new PdfPCell(new Paragraph("Reforestación", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (lstActSilvicultural.getData() != null) {
            for (ActividadSilviculturalDetalleDto detalle : lstActSilvicultural.getData().getListaDetalle()) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getActividad() != null ? detalle.getActividad() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);

                cell = new PdfPCell(new Paragraph(
                        detalle.getDescripcionDetalle() != null ? detalle.getDescripcionDetalle() : "",
                        contenido));
                cell.setFixedHeight(size);
                // cell.setFixedHeight((detalle.getDescripcionDetalle() != null &&
                // !detalle.getDescripcionDetalle().equals("")) ? sizeD : size);
                table.addCell(cell);
            }
        }
        return table;
    }

    public PdfPTable createProteccionBosquePOAC0(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(2);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 40;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        // 7. Protección del Bosque
        List<ProteccionBosqueDetalleDto> items = proteccionBosqueRespository
                .listarProteccionBosque(idPlanManejo, "POPAC", "POPACPBDML");

        if (items != null) {
            List<ProteccionBosqueDetalleDto> lstListaFil = items.stream()
                    .filter(eval -> eval.getSubCodPlanGeneralDet() != null
                            && eval.getSubCodPlanGeneralDet().equals("CAB"))
                    .collect(Collectors.toList());
            if (lstListaFil != null && lstListaFil.size() > 0) {
                var detalle = lstListaFil.get(0);

                cell = new PdfPCell(new Paragraph(
                        "Longitud estimada (en km.) de linderos a marcar en el año operativo: ", cabecera));
                cell.setFixedHeight(size);
                table.addCell(cell);

                cell = new PdfPCell(new Paragraph(
                        detalle.getImplementacion() != null ? detalle.getImplementacion() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);

                cell = new PdfPCell(new Paragraph(
                        "Longitud estimada (en km.) de linderos a mantener en el año operativo: ", cabecera));
                cell.setFixedHeight(size);
                table.addCell(cell);

                cell = new PdfPCell(new Paragraph(
                        detalle.getFactorAmbiental() != null ? detalle.getFactorAmbiental() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);

                cell = new PdfPCell(
                        new Paragraph("Delimitación y señalización de linderos a tráves de: ", cabecera));
                cell.setFixedHeight(size);
                table.addCell(cell);

                cell = new PdfPCell(new Paragraph(
                        detalle.getDescOtra() != null ? detalle.getDescOtra() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);

            }
        }

        return table;
    }

    public PdfPTable createProteccionBosquePOAC1(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        // 7. Protección del Bosque
        List<ProteccionBosqueDetalleDto> lstProteccionBosqueBDML = proteccionBosqueRespository
                .listarProteccionBosque(idPlanManejo, "POPAC", "POPACPBDML");

        cell = new PdfPCell(new Paragraph("Sistema de demarcación", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Acción", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Modo de implementación", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        if (lstProteccionBosqueBDML != null) {
            List<ProteccionBosqueDetalleDto> lstListaFil = lstProteccionBosqueBDML.stream()
                    .filter(eval -> eval.getSubCodPlanGeneralDet() != null
                            && eval.getSubCodPlanGeneralDet().equals("DET"))
                    .collect(Collectors.toList());
            if (lstListaFil != null) {
                for (ProteccionBosqueDetalleDto detalle : lstListaFil) {

                    cell = new PdfPCell(new Paragraph(
                            detalle.getTipoMarcacion() != null ? detalle.getTipoMarcacion() : "",
                            contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                    cell = new PdfPCell(new Paragraph(detalle.getNuAccion() == true ? "X" : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                    cell = new PdfPCell(new Paragraph(
                            detalle.getImplementacion() != null ? detalle.getImplementacion() : "",
                            contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                }
            }
        }

        return table;
    }

    public PdfPTable createProteccionBosquePOAC2(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(9);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 42;
        Font cabecera = new Font(Font.HELVETICA, 7f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);

        List<ProteccionBosqueDetalleDto> lstProteccionBosquePBAIA = proteccionBosqueRespository
                .listarProteccionBosque(idPlanManejo, "POPAC", "POPACPBAIA");

        cell = new PdfPCell(new Paragraph("Medio", cabecera));
        cell.setRowspan(2);
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Factores \nAmbientales", cabecera));
        cell.setRowspan(2);
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Impactos \nIdentificados", cabecera));
        cell.setRowspan(2);
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Actividades (causa)", cabecera));
        cell.setColspan(6);
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Censo", cabecera));
        cell.setFixedHeight(42);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Demarcación \nde Linderos", cabecera));
        cell.setFixedHeight(45);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Construcción \nde campamentos", cabecera));
        cell.setFixedHeight(45);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Construcción \nde caminos", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Tala", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Arrastre", cabecera));
        cell.setFixedHeight(40);
        table.addCell(cell);
        int i = 0;
        if (lstProteccionBosquePBAIA != null) {
            for (ProteccionBosqueDetalleDto detalle2 : lstProteccionBosquePBAIA) {

                cell = new PdfPCell(new Paragraph(
                        detalle2.getActividad() != null ? detalle2.getActividad().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle2.getTipoMarcacion() != null ? detalle2.getTipoMarcacion().toString() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(detalle2.getImpacto() != null ? detalle2.getImpacto().toString() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);

                List<ProteccionBosqueDetalleActividadEntity> lstListaDetalle = new ArrayList<>();
                if (lstProteccionBosquePBAIA.size() > 0) {
                    ProteccionBosqueDetalleDto PGMFEVALI = lstProteccionBosquePBAIA.get(i);
                    lstListaDetalle = PGMFEVALI.getListProteccionBosqueActividad();
                }

                if (lstListaDetalle != null && !lstListaDetalle.isEmpty()) {
                    for (ProteccionBosqueDetalleActividadEntity detalle : lstListaDetalle) {
                        if (detalle.getDescripcion() == null) {
                            cell = new PdfPCell(new Paragraph("", contenido));
                            cell.setFixedHeight(size);
                            table.addCell(cell);
                        } else {
                            if (detalle.getDescripcion().equals("Censo")) {
                                cell = new PdfPCell(new Paragraph(detalle.isAccion() == true ? "X" : "", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            } else if (detalle.getDescripcion().equals("Demarcación de linderos")) {
                                cell = new PdfPCell(new Paragraph(detalle.isAccion() == true ? "X" : "", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            } else if (detalle.getDescripcion().equals("Construcción de campamentos")) {
                                cell = new PdfPCell(new Paragraph(detalle.isAccion() == true ? "X" : "", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            } else if (detalle.getDescripcion().equals("Construcción de caminos")) {
                                cell = new PdfPCell(new Paragraph(detalle.isAccion() == true ? "X" : "", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            } else if (detalle.getDescripcion().equals("Tala")) {
                                cell = new PdfPCell(new Paragraph(detalle.isAccion() == true ? "X" : "", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            } else if (detalle.getDescripcion().equals("Arrastre")) {
                                cell = new PdfPCell(new Paragraph(detalle.isAccion() == true ? "X" : "", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                            }
                        }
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
                }
                i++;
            }
        }

        return table;
    }

    public PdfPTable createProteccionBosquePOAC3(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 50;
        int contadorI = 0;
        String impactos = "";
        int contadorM = 0;
        String mitigaciones = "";
        Font cabecera = new Font(Font.HELVETICA, 8f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);

        List<ProteccionBosqueDetalleDto> lstProteccionBosquePBPGA = proteccionBosqueRespository
                .listarProteccionBosque(idPlanManejo, "POPAC", "POPACPBPGA");

        cell = new PdfPCell(new Paragraph("ACTIVIDAD", cabecera));
        cell.setFixedHeight(25);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("DESCRIPCIÓN DEL IMPACTO ", cabecera));
        cell.setFixedHeight(25);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("MEDIDAS DE MITIGACIÓN AMBIENTAL", cabecera));
        cell.setFixedHeight(25);
        table.addCell(cell);
        if (lstProteccionBosquePBPGA != null) {
            for (ProteccionBosqueDetalleDto detalle : lstProteccionBosquePBPGA) {
                if (detalle.getCodPlanGeneralDet().equals("POPACOPPGA") &&
                        detalle.getSubCodPlanGeneralDet().equals("POPACOPPGAPPC")) {

                    cell = new PdfPCell(new Paragraph(
                            detalle.getActividad() != null ? detalle.getActividad() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                    List<ProteccionBosqueDetalleActividadEntity> listPBActividadI = new ArrayList<>();
                    if (lstProteccionBosquePBPGA.size() > 0) {
                        ProteccionBosqueDetalleDto PBPGAI = lstProteccionBosquePBPGA.get(contadorI);
                        listPBActividadI = PBPGAI.getListProteccionBosqueActividad();
                    }
                    if (listPBActividadI.size() > 0) {
                        for (ProteccionBosqueDetalleActividadEntity t : listPBActividadI) {
                            if (t.getCodigo().equals("IMPACTO")) {
                                impactos += t.getDescripcion() != null ? t.getDescripcion() + ",\n" : "";
                            }
                        }
                    }
                    cell = new PdfPCell(new Paragraph(impactos, contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    impactos = "";
                    contadorI++;

                    List<ProteccionBosqueDetalleActividadEntity> listPBActividadM = new ArrayList<>();
                    if (lstProteccionBosquePBPGA.size() > 0) {
                        ProteccionBosqueDetalleDto PBPGAM = lstProteccionBosquePBPGA.get(contadorM);
                        listPBActividadM = PBPGAM.getListProteccionBosqueActividad();
                    }
                    if (listPBActividadM.size() > 0) {
                        for (ProteccionBosqueDetalleActividadEntity t : listPBActividadM) {
                            if (t.getCodigo().equals("MITIGACION")) {
                                mitigaciones += t.getDescripcion() != null ? t.getDescripcion() + ",\n" : "";
                            }
                        }
                    }
                    cell = new PdfPCell(new Paragraph(mitigaciones, contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    mitigaciones = "";
                    contadorM++;
                }
            }
        }

        return table;
    }

    public PdfPTable createProteccionBosquePOAC4(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 50;
        Font cabecera = new Font(Font.HELVETICA, 8f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);
        int contadorI = 0;
        String impactos = "";
        int contadorM = 0;
        String mitigaciones = "";
        List<ProteccionBosqueDetalleDto> lstProteccionBosquePBPGA = proteccionBosqueRespository
                .listarProteccionBosque(idPlanManejo, "POPAC", "POPACPBPGA");

        cell = new PdfPCell(new Paragraph("ACTIVIDADES", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("DESCRIPCIÓN DE IMPACTO ", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("MEDIDAS DE MITIGACIÓN AMBIENTAL", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        if (lstProteccionBosquePBPGA != null) {
            for (ProteccionBosqueDetalleDto detalle : lstProteccionBosquePBPGA) {
                if (detalle.getCodPlanGeneralDet().equals("POPACOPPGA") &&
                        detalle.getSubCodPlanGeneralDet().equals("POPACOPPGAPVS")) {
                    cell = new PdfPCell(new Paragraph(
                            detalle.getActividad() != null ? detalle.getActividad() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    System.out.println("contadorI {} " + contadorI);
                    List<ProteccionBosqueDetalleActividadEntity> listPBActividadI = new ArrayList<>();
                    if (lstProteccionBosquePBPGA.size() > 0) {
                        ProteccionBosqueDetalleDto PBPGAI = lstProteccionBosquePBPGA.get(contadorI);
                        listPBActividadI = PBPGAI.getListProteccionBosqueActividad();
                    }
                    if (listPBActividadI.size() > 0) {
                        for (ProteccionBosqueDetalleActividadEntity t : listPBActividadI) {
                            if (t.getCodigo().equals("IMPACTO")) {
                                impactos += t.getDescripcion() != null ? t.getDescripcion() + ",\n" : "";
                            }
                        }
                    }
                    cell = new PdfPCell(new Paragraph(impactos, contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    impactos = "";
                    // contadorI++;

                    List<ProteccionBosqueDetalleActividadEntity> listPBActividadM = new ArrayList<>();
                    if (lstProteccionBosquePBPGA.size() > 0) {
                        ProteccionBosqueDetalleDto PBPGAM = lstProteccionBosquePBPGA.get(contadorM);
                        listPBActividadM = PBPGAM.getListProteccionBosqueActividad();
                    }
                    if (listPBActividadM.size() > 0) {
                        for (ProteccionBosqueDetalleActividadEntity t : listPBActividadM) {
                            if (t.getCodigo().equals("MITIGACION")) {
                                mitigaciones += t.getDescripcion() != null ? t.getDescripcion() + ",\n" : "";
                            }
                        }
                    }
                    cell = new PdfPCell(new Paragraph(mitigaciones, contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    mitigaciones = "";
                    // contadorM++;
                }
                contadorI++;
                contadorM++;
            }
        }

        return table;
    }

    public void createInventarioFinesAprovechamientoNoMaderables_5_7(Document document, Integer idPlanManejo)
            throws Exception {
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
                itemsByTeam2 = lista.get(0).getLista().stream()
                        .collect(Collectors.groupingBy(item -> item.getUnidadTrabajo()));

                for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry : itemsByTeam2.entrySet()) {
                    Map<Object, List<InventarioCensoForestalDetalleEntity>> itemsByTeam3 = entry.getValue().stream()
                            .collect(Collectors.groupingBy(
                                    p -> p.getNombreCientifico() + p.getProductoTipo() + p.getUnidadMedida()));
                    setearRowsColspanData(entry.getKey().toString(), itemsByTeam3.size(), 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData("", itemsByTeam3.size(), 1, table, Element.ALIGN_CENTER);

                    for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry2 : itemsByTeam3
                            .entrySet()) {

                        Double cantidad = entry2.getValue().stream().mapToDouble(t -> t.getCantidad()).sum();
                        Integer numeroArbol = entry2.getValue().stream()
                                .mapToInt(t -> Integer.valueOf(t.getNumeroArbol())).sum();
                        String nombreCientifico = entry2.getValue().get(0).getNombreCientifico();
                        String productoTipo = entry2.getValue().get(0).getProductoTipo();
                        String unidadMedida = entry2.getValue().get(0).getUnidadMedida();
                        Integer cantidad2 = cantidad.intValue();
                        setearRowsColspanData(nombreCientifico, 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData(productoTipo, 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData(numeroArbol.toString(), 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData("", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData(unidadMedida, 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData(cantidad.toString(), 1, 1, table, Element.ALIGN_CENTER);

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

    public PdfPTable createProteccionBosquePOAC5(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 60;
        Font cabecera = new Font(Font.HELVETICA, 8f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);
        int contadorI = 0;
        String impactos = "";
        int contadorM = 0;
        String mitigaciones = "";
        List<ProteccionBosqueDetalleDto> lstProteccionBosquePBPGA = proteccionBosqueRespository
                .listarProteccionBosque(idPlanManejo, "POPAC", "POPACPBPGA");

        cell = new PdfPCell(new Paragraph("CONTINGENCIAS", cabecera));
        cell.setFixedHeight(20);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("DESCRIPCIÓN DEL IMPACTO ", cabecera));
        cell.setFixedHeight(20);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("MEDIDAS DE MITIGACIÓN AMBIENTAL", cabecera));
        cell.setFixedHeight(20);
        table.addCell(cell);
        if (lstProteccionBosquePBPGA != null) {
            for (ProteccionBosqueDetalleDto detalle : lstProteccionBosquePBPGA) {
                if (detalle.getCodPlanGeneralDet().equals("POPACOPPGA") &&
                        detalle.getSubCodPlanGeneralDet().equals("POPACOPPGAPCA")) {

                    cell = new PdfPCell(new Paragraph(
                            detalle.getActividad() != null ? detalle.getActividad() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);

                    List<ProteccionBosqueDetalleActividadEntity> listPBActividadI = new ArrayList<>();
                    if (lstProteccionBosquePBPGA.size() > 0) {
                        ProteccionBosqueDetalleDto PBPGAI = lstProteccionBosquePBPGA.get(contadorI);
                        listPBActividadI = PBPGAI.getListProteccionBosqueActividad();
                    }
                    if (listPBActividadI.size() > 0) {
                        for (ProteccionBosqueDetalleActividadEntity t : listPBActividadI) {
                            if (t.getCodigo().equals("IMPACTO")) {
                                impactos += t.getDescripcion() != null ? t.getDescripcion() + ",\n" : "";
                            }
                        }
                    }
                    cell = new PdfPCell(new Paragraph(impactos, contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    impactos = "";
                    // contadorI++;

                    List<ProteccionBosqueDetalleActividadEntity> listPBActividadM = new ArrayList<>();
                    if (lstProteccionBosquePBPGA.size() > 0) {
                        ProteccionBosqueDetalleDto PBPGAM = lstProteccionBosquePBPGA.get(contadorM);
                        listPBActividadM = PBPGAM.getListProteccionBosqueActividad();
                    }
                    if (listPBActividadM.size() > 0) {
                        for (ProteccionBosqueDetalleActividadEntity t : listPBActividadM) {
                            if (t.getCodigo().equals("MITIGACION")) {
                                mitigaciones += t.getDescripcion() != null ? t.getDescripcion() + ",\n" : "";
                            }
                        }
                    }
                    cell = new PdfPCell(new Paragraph(mitigaciones, contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    mitigaciones = "";
                    // contadorM++;
                }
                contadorI++;
                contadorM++;
            }
        }

        return table;
    }

    public PdfPTable createMonitoreoPOAC(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 8f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);

        // 8 Monitoreo -- 30
        MonitoreoEntity monitoreo = new MonitoreoEntity();
        monitoreo.setIdPlanManejo(idPlanManejo);
        monitoreo.setCodigoMonitoreo("POPAC");
        List<MonitoreoEntity> lstMonitoreo = monitoreoRepository.listarMonitoreoPOCC(idPlanManejo, "POPAC");

        cell = new PdfPCell(new Paragraph("Actividades", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Descripción deL monitoreo ", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Responsable", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        size = 40;
        Integer contador = 0;
        if (!lstMonitoreo.isEmpty()) {
            for (MonitoreoEntity cab : lstMonitoreo) {
                List<MonitoreoDetalleEntity> lstListaDetalle = new ArrayList<>();
                MonitoreoEntity cabMonitoreo = lstMonitoreo.get(contador);
                lstListaDetalle = cabMonitoreo.getLstDetalle();

                if (!lstListaDetalle.isEmpty()) {
                    for (MonitoreoDetalleEntity detalle : lstListaDetalle) {
                        cell = new PdfPCell(new Paragraph(
                                detalle.getActividad() != null ? detalle.getActividad() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getDescripcion() != null ? detalle.getDescripcion() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                detalle.getResponsable() != null ? detalle.getResponsable() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
                contador++;
            }

        }
        return table;
    }

    public PdfPTable createParticipacionComunalPOAC(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(3);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        // 9. PARTICIPACION COMUNAL 31
        ParticipacionComunalEntity participacionRequest = new ParticipacionComunalEntity();
        participacionRequest.setCodTipoPartComunal("POPAC");
        participacionRequest.setIdPlanManejo(idPlanManejo);
        ResultClassEntity<List<ParticipacionComunalEntity>> lstParticipacion = participacionComunalRepository
                .ListarPorFiltroParticipacionComunal(participacionRequest);

        cell = new PdfPCell(new Paragraph("Actividades", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Responsable ", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Seguimiento actividades ", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        size = 40;
        if (lstParticipacion.getData() != null) {
            for (ParticipacionComunalEntity detalle : lstParticipacion.getData()) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getActividad() != null ? detalle.getActividad() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getResponsable() != null ? detalle.getResponsable() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getSeguimientoActividad() != null ? detalle.getSeguimientoActividad() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
            }
        }

        return table;
    }

    public PdfPTable createCapacitacionPOAC(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(4);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 9f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 8f, Font.COURIER);

        // 10. Capacitacion 32
        CapacitacionDto obj = new CapacitacionDto();
        obj.setIdPlanManejo(idPlanManejo);
        obj.setCodTipoCapacitacion("POPAC");
        List<CapacitacionDto> lstCapacitacion = capacitacionRepository.ListarCapacitacion(obj);

        cell = new PdfPCell(new Paragraph("Temas o actividades ", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Personal a capacitar", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Modalidad de capacitación  ", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Lugar de Capacitación ", cabecera));
        cell.setFixedHeight(size);
        table.addCell(cell);

        size = 40;
        if (lstCapacitacion != null) {
            for (CapacitacionDto detalle : lstCapacitacion) {

                cell = new PdfPCell(new Paragraph(
                        detalle.getTema() != null ? detalle.getTema() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getPersonaCapacitar() != null ? detalle.getPersonaCapacitar() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(
                        detalle.getResponsable() != null ? detalle.getResponsable() : "",
                        contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(
                        new Paragraph(detalle.getLugar() != null ? detalle.getLugar() : "", contenido));
                cell.setFixedHeight(size);
                table.addCell(cell);

            }
        }

        return table;
    }

    public PdfPTable createActividadSilviculturalOrganizPOAC(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(1);// Genera una tabla de dos columnas
        table.setWidthPercentage(90);
        PdfPCell cell;
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        // 11. Organizacion para el desarrollo 32
        ResultClassEntity<ActividadSilviculturalDto> lstActSilviculturalOrg = actividadSilviculturalRepository
                .ListarActividadSilviculturalFiltroTipo(idPlanManejo, "POPAC");

        ActividadSilviculturalDetalleDto lstListaDet = new ActividadSilviculturalDetalleDto();
        if (lstActSilviculturalOrg != null) {

            if (!lstActSilviculturalOrg.getData().getListaDetalle().isEmpty()) {
                lstListaDet = lstActSilviculturalOrg.getData().getListaDetalle().stream()
                        .filter(eval -> eval.getCodActividad().equals("POPACORGDESACT")).collect(Collectors.toList())
                        .get(0);
            }

        }

        size = 40;
        if (lstListaDet != null) {
            cell = new PdfPCell(new Paragraph(
                    lstListaDet.getDescripcion() != null ? lstListaDet.getDescripcion() : "", contenido));
            cell.setFixedHeight(size);
            table.addCell(cell);
        }

        return table;
    }

    public PdfPTable createResumenActividadesPositivos(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(1);// Genera una tabla de dos columnas
        PdfPCell cell;
        int size = 25;
        Font titulo = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo2 = new Font(Font.HELVETICA, 10f, Font.HELVETICA);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        cell = new PdfPCell(new Paragraph("Aspectos Positivos", titulo));
        cell.setFixedHeight(size);
        table.addCell(cell);

        size = 50;
        // 2 - Resumen de actividades 2
        ResumenActividadPoEntity resumenRequest = new ResumenActividadPoEntity();
        resumenRequest.setCodTipoResumen("POPAC");
        resumenRequest.setIdPlanManejo(idPlanManejo);
        List<ResumenActividadPoEntity> lstResumen = resumenActividadPoRepository
                .ListarResumenActividad_Detalle(resumenRequest);
        if (lstResumen != null) {
            List<ResumenActividadPoEntity> listPGMFEVALI = lstResumen.stream()
                    .filter(eval -> eval.getCodigoSubResumen() != null && eval.getCodigoSubResumen().equals("POPACRPA"))
                    .collect(Collectors.toList());
            List<ResumenActividadPoDetalleEntity> lstListaDetalle = new ArrayList<>();
            /*
            if (listPGMFEVALI.size() > 0) {
                ResumenActividadPoEntity PGMFEVALI = listPGMFEVALI.get(0);
                lstListaDetalle = PGMFEVALI.getListResumenActividadDetalle();
            }*/
            if (lstListaDetalle != null) {
                List<ResumenActividadPoDetalleEntity> lstListaDetalle2 = lstListaDetalle.stream()
                        .filter(eval -> eval.getTipoResumen() == 1).collect(Collectors.toList());
                if (lstListaDetalle2 != null) {
                    for (ResumenActividadPoDetalleEntity resumen : lstListaDetalle2) {
                        cell = new PdfPCell(new Paragraph(
                                resumen.getResumen() != null ? resumen.getResumen().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }

            }

        }

        return table;
    }

    public PdfPTable createResumenActividadesNegativos(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(1);// Genera una tabla de dos columnas
        PdfPCell cell;
        int size = 25;
        Font titulo = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo2 = new Font(Font.HELVETICA, 10f, Font.HELVETICA);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        cell = new PdfPCell(new Paragraph("Aspectos Negativos", titulo));
        cell.setFixedHeight(size);
        table.addCell(cell);
        size = 50;
        // 2 - Resumen de actividades 2
        ResumenActividadPoEntity resumenRequest = new ResumenActividadPoEntity();
        resumenRequest.setCodTipoResumen("POPAC");
        resumenRequest.setIdPlanManejo(idPlanManejo);
        List<ResumenActividadPoEntity> lstResumen = resumenActividadPoRepository
                .ListarResumenActividad_Detalle(resumenRequest);

        if (lstResumen != null) {
            List<ResumenActividadPoEntity> listPGMFEVALI = lstResumen.stream()
                    .filter(eval -> eval.getCodigoSubResumen() != null && eval.getCodigoSubResumen().equals("POPACRPA"))
                    .collect(Collectors.toList());
            List<ResumenActividadPoDetalleEntity> lstListaDetalle = new ArrayList<>();
            /*if (listPGMFEVALI.size() > 0) {
                ResumenActividadPoEntity PGMFEVALI = listPGMFEVALI.get(0);
                lstListaDetalle = PGMFEVALI.getListResumenActividadDetalle();
            }*/
            if (lstListaDetalle != null) {
                List<ResumenActividadPoDetalleEntity> lstListaDetalle2 = lstListaDetalle.stream()
                        .filter(eval -> eval.getTipoResumen() == 2).collect(Collectors.toList());

                if (lstListaDetalle2 != null) {
                    for (ResumenActividadPoDetalleEntity resumen : lstListaDetalle2) {
                        cell = new PdfPCell(new Paragraph(
                                resumen.getResumen() != null ? resumen.getResumen().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }

            }

        }

        return table;
    }

    public PdfPTable createResumenActividadesRecomendaciones(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(1);// Genera una tabla de dos columnas
        PdfPCell cell;
        int size = 25;
        Font titulo = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo2 = new Font(Font.HELVETICA, 10f, Font.HELVETICA);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        cell = new PdfPCell(new Paragraph("Recomendaciones", titulo));
        cell.setFixedHeight(size);
        table.addCell(cell);
        size = 50;
        // 2 - Resumen de actividades 2
        ResumenActividadPoEntity resumenRequest = new ResumenActividadPoEntity();
        resumenRequest.setCodTipoResumen("POPAC");
        resumenRequest.setIdPlanManejo(idPlanManejo);
        List<ResumenActividadPoEntity> lstResumen = resumenActividadPoRepository
                .ListarResumenActividad_Detalle(resumenRequest);

        if (lstResumen != null) {
            List<ResumenActividadPoEntity> listPGMFEVALI = lstResumen.stream()
                    .filter(eval -> eval.getCodigoSubResumen() != null && eval.getCodigoSubResumen().equals("POPACRPA"))
                    .collect(Collectors.toList());
            List<ResumenActividadPoDetalleEntity> lstListaDetalle = new ArrayList<>();
            /*if (listPGMFEVALI.size() > 0) {
                ResumenActividadPoEntity PGMFEVALI = listPGMFEVALI.get(0);
                lstListaDetalle = PGMFEVALI.getListResumenActividadDetalle();
            }*/
            if (lstListaDetalle != null) {
                List<ResumenActividadPoDetalleEntity> lstListaDetalle2 = lstListaDetalle.stream()
                        .filter(eval -> eval.getTipoResumen() == 3).collect(Collectors.toList());
                if (lstListaDetalle2 != null) {
                    for (ResumenActividadPoDetalleEntity resumen : lstListaDetalle2) {
                        cell = new PdfPCell(new Paragraph(
                                resumen.getResumen() != null ? resumen.getResumen().toString() : "", contenido));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                    }
                }
            }
        }
        return table;
    }

    public PdfPTable createInfBasicaCoor(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(5);// Genera una tabla de dos columnas
        PdfPCell cell;
        table.setWidthPercentage(100);
        setearRowsColspanStatic("Anexo o sector", 1, 1, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Punto", 1, 1, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Este", 1, 1, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Norte", 1, 1, table, Element.ALIGN_CENTER);
        setearRowsColspanStatic("Referencia", 1, 1, table, Element.ALIGN_CENTER);

        GeometriaEspacialRequest parametros = new GeometriaEspacialRequest();
        parametros.setTipoGeometria("TPPARC");
        parametros.setIdPlanManejo(idPlanManejo);
        ResultClassEntity respuestaParcela = this.servicioPlanManejoGeometria.encontrarGeometrias(parametros);
        if (respuestaParcela.getSuccess() == true) {
            Map<String, Object> itemParcela = (Map<String, Object>) respuestaParcela
                    .getData();
            PlanManejoGeometriaResponse geometriaResponse = (PlanManejoGeometriaResponse) itemParcela
                    .get("TPPARC");
            String parcelasTotal = geometriaResponse.getFeatures().stream()
                    .map(t -> t.getProperties().get("pc").toString())
                    .collect(Collectors.joining(","));
            respuestaParcela = this.servicioPlanManejoGeometria.encontrarVerticesPorPropiedad(idPlanManejo,
                    "TPVERTPARC", "pc", parcelasTotal);
            if (respuestaParcela.getSuccess() == true) {
                List<VerticeResponse> itemParcelas = (List<VerticeResponse>) respuestaParcela.getData();
                // itemParcelas.sort(null);
                var grupoFilas = itemParcelas.stream().map(t -> t.getVertices()).flatMap(Collection::stream)
                        .map(t -> (Map<String, Object>) t).collect(Collectors
                                .groupingBy(t -> ((Map<String, Object>) t.get("properties")).get("pc").toString()));
                for (Map.Entry<String, List<Map<String, Object>>> grupoFila : grupoFilas.entrySet()) {
                    this.setearRowsColspanData("PC-" + grupoFila.getKey(), grupoFila.getValue().size(), 1, table,
                            Element.ALIGN_CENTER);
                    Integer i = 0;
                    for (Map<String, Object> t : grupoFila.getValue()) {
                        List<Object> coordinates = (List<Object>) (((Map<String, Object>) t.get("geometry"))
                                .get("coordinates"));
                        Double d = DocUtil.convertirObjectToDouble(coordinates.get(0));
                        var x = DocUtil.convertDoubleToFourDecimals(d);
                        d = DocUtil.convertirObjectToDouble(coordinates.get(0));
                        var y = DocUtil.convertDoubleToFourDecimals(d);
                        var referencia = ((Map<String, String>) t.get("properties")).get("referencia");
                        this.setearRowsColspanData(Integer.toString(i + 1), 1, 1, table,
                                Element.ALIGN_RIGHT);
                        this.setearRowsColspanData(x, 1, 1, table,
                                Element.ALIGN_RIGHT);
                        this.setearRowsColspanData(y, 1, 1, table,
                                Element.ALIGN_RIGHT);
                        this.setearRowsColspanData(referencia == null ? "" : referencia.toString(), 1, 1, table,
                                Element.ALIGN_JUSTIFIED);
                        i++;
                    }
                }
            }
        }

        return table;
    }

    public void createInfBasicaTipoBosque(Document document, Integer idPlanManejo) throws Exception {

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

            if (data != null && data.getSuccess()) {
                objList = (List<PlanManejoGeometriaEntity>) data.getData();
            }

            List<PlanManejoGeometriaEntity> items = new ArrayList<>();
            PlanManejoGeometriaEntity it = new PlanManejoGeometriaEntity();
            List<TipoBosquesResponse> listaFrenteCorta = new ArrayList<>();
            Map<Object, List<TipoBosquesResponse>> itemsByTeam = new HashMap<Object, List<TipoBosquesResponse>>();

            for (PlanManejoGeometriaEntity element : objList) {

                PdfPTable table = new PdfPTable(3);
                float[] medidaCeldas = { 1.00f, 0.60f, 0.60f };
                try {
                    table.setWidths(medidaCeldas);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);

                setearRowsColspanStaticLeft(element.getNombreCapa(), 1, 3, table);

                setearRowsColspanStatic("Tipos de bosques", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("AFP", 1, 2, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Ha", 1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_RIGHT);

                items = new ArrayList<>();
                it = new PlanManejoGeometriaEntity();
                it.setIdPlanManejo(planManejoList.getIdPlanManejoPadre());
                it.setIdPlanManejoGeometria(element.getIdPlanManejoGeometria());
                items.add(it);
                ResultClassEntity resultFrenteCorta = planManejoGeometriaService.listarTipoBosqueByIdParcela(items);

                if (resultFrenteCorta.getSuccess()) {
                    listaFrenteCorta = (List<TipoBosquesResponse>) resultFrenteCorta.getData();
                }

                Double totalArea = 0.00;

                if (listaFrenteCorta != null && !listaFrenteCorta.isEmpty()) {

                    itemsByTeam = listaFrenteCorta.stream()
                            .collect(Collectors.groupingBy(item -> item.getDescripcion()));

                    Double area = 0.00;
                    for (Map.Entry<Object, List<TipoBosquesResponse>> entry : itemsByTeam.entrySet()) {
                        totalArea += sumaAreaGeometriaTipoBosque(entry.getValue());
                    }

                    for (Map.Entry<Object, List<TipoBosquesResponse>> entry : itemsByTeam.entrySet()) {
                        area = sumaAreaGeometriaTipoBosque(entry.getValue());
                        setearRowsColspanData(entry.getKey().toString(), 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData(convertDoubleToFourDecimalsSm(area), 1, 1, table, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertDoubleToTwoDecimals(obtenerPorcentaje(area, totalArea)), 1, 1,
                                table, Element.ALIGN_RIGHT);
                    }

                }

                setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanData(convertDoubleToFourDecimalsSm(totalArea), 1, 1, table, Element.ALIGN_RIGHT);
                setearRowsColspanData(convertDoubleToTwoDecimals(100.00), 1, 1, table, Element.ALIGN_RIGHT);

                document.add(table);
                preface = new Paragraph();
                addEmptyLine(preface, 1);
                document.add(preface);
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPOCCServiceImpl - createInfBasicaUbicacionParcela" + e.getMessage());
        }

    }

    public PdfPTable createAnexos2(PdfWriter writer, Integer idPlanManejo) throws Exception {
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        PdfPTable table = new PdfPTable(11);// Genera una tabla de dos columnas
        PdfPCell cell;
        Color colorBody = new Color(242, 242, 242);
        table.setWidthPercentage(100);
        int size = 25;
        Font cabecera = new Font(Font.HELVETICA, 10f, Font.BOLD);
        Font subTitulo = new Font(Font.HELVETICA, 10f, Font.COURIER);
        Font contenido = new Font(Font.HELVETICA, 9f, Font.COURIER);

        // List<Anexo2Dto> lista =
        // censoForestalRepository.ResultadosPOConcesionesAnexos2(idPlanManejo, "POPAC",
        // null,
        // null);
        ResultEntity result = inventarioCensoForestalDetalleService.listarInventario(idPlanManejo, "TCENCEN");
        List<InventarioCensoForestalEntity> lista = result.getData();
        cell = new PdfPCell(new Paragraph("N°", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(3);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("N° Faja", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("N° árbol", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Especie", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("DAP \n(cm)", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Altura comercial \n (m)", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Calidad de fuste", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Coordenadas UTM", cabecera));
        cell.setFixedHeight(size);
        cell.setColspan(2);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Vc (m3)", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Arbol semillero", cabecera));
        cell.setFixedHeight(size);
        cell.setRowspan(2);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("X", cabecera));
        cell.setFixedHeight(size);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(5);
        table.addCell(cell);
        cell = new PdfPCell(new Paragraph("Y", cabecera));
        cell.setFixedHeight(size);
        cell.setBackgroundColor(colorBody);
        cell.setPadding(5);
        table.addCell(cell);

        if (lista != null && !lista.isEmpty()) {
            if(lista.get(0).getLista()!= null){
                int count = 0;
                for (InventarioCensoForestalDetalleEntity detalle : lista.get(0).getLista()) {
                    cell = new PdfPCell(new Paragraph((count++ + 1) + "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(
                            detalle.getFaja() != null ? detalle.getFaja() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(
                            new Paragraph(detalle.getNumeroArbol() != null ? detalle.getNumeroArbol() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(
                            detalle.getNombreCientifico() != null ? detalle.getNombreCientifico() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(
                            new Paragraph(detalle.getDap() != null ? convertDoubleToTwoDecimals(detalle.getDap()) : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(
                            detalle.getAlturaComercial() != null ? convertDoubleToTwoDecimals(detalle.getAlturaComercial()) : "",
                            contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(
                            detalle.getCalidadFuste() != null ? detalle.getCalidadFuste() : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(
                            new Paragraph(detalle.getCoordenadaEste() != null ? convertBigDecimalToFourDecimals(detalle.getCoordenadaEste()) : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(
                            new Paragraph(detalle.getCoordenaddNorte() != null ? convertBigDecimalToFourDecimals(detalle.getCoordenaddNorte()) : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(
                            new Paragraph(detalle.getVolumen() != null ? convertDoubleToThreeDecimals(detalle.getVolumen()) : "", contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                    cell = new PdfPCell(new Paragraph(
                            detalle.getCondicionArbol() != null ? validarCondicionArbol(detalle.getCondicionArbol())
                                    : "",
                            contenido));
                    cell.setFixedHeight(size);
                    table.addCell(cell);
                }
            }

        }

        return table;
    }

    private String validarCondicionArbol(String condicion) {
        String result = "";
        if (condicion.equals("S")) {
            result = "SI";
        }
        return result;
    }

    private String obtenerCuenca(CuencaDto cuenca, String idCuenca) {
        String data = "";

        try {
            if (cuenca != null && cuenca.getData() != null && !cuenca.getData().isEmpty()) {
                List<CuencaDto.Data> d = cuenca.getData().stream()
                        .filter(c -> c.getCodigo().equals(idCuenca))
                        .collect(Collectors.toList());

                if (d != null && !d.isEmpty()) {
                    data = d.get(0).getValor();
                }
            }
        } catch (Exception e) {
            data = "";
        }

        return data;
    }

    public static String toString(Object o) {
        if (o == null) {
            return "";
        }
        return o.toString();
    }

    public String redondearDecimales(double valorInicial, int numeroDecimales) {
        double parteEntera, resultado;
        BigDecimal number = new BigDecimal(valorInicial);
        long iPart = number.longValue();
        BigDecimal fraccion = number.remainder(BigDecimal.ONE);

        System.out.println("Integer part = " + iPart);
        System.out.println("Fractional part = " + fraccion);
        resultado = valorInicial;
        parteEntera = Math.floor(resultado);
        resultado = (resultado - parteEntera) * Math.pow(10, numeroDecimales);
        resultado = Math.round(resultado);
        if (resultado > 0) {
            resultado = (resultado / Math.pow(10, numeroDecimales)) + parteEntera;
            return String.valueOf(resultado);
        } else {
            return String.valueOf(iPart);
        }
    }

    public void anexosResultadoAnexo4(Document document, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(8);

        try {

            table.setWidthPercentage(100);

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
                itemsByTeam2 = lista.get(0).getLista().stream()
                        .collect(Collectors.groupingBy(item -> item.getUnidadTrabajo()));

                for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry : itemsByTeam2.entrySet()) {
                    Map<Object, List<InventarioCensoForestalDetalleEntity>> itemsByTeam3 = entry.getValue().stream()
                            .collect(Collectors
                                    .groupingBy(
                                            p -> p.getNombreCientifico() + p.getProductoTipo() + p.getUnidadMedida()));
                    setearRowsColspanData(entry.getKey().toString(), itemsByTeam3.size(), 1, table,
                            Element.ALIGN_CENTER);
                    setearRowsColspanData("", itemsByTeam3.size(), 1, table, Element.ALIGN_CENTER);

                    for (Map.Entry<Object, List<InventarioCensoForestalDetalleEntity>> entry2 : itemsByTeam3
                            .entrySet()) {

                        Double cantidad = entry2.getValue().stream().mapToDouble(t -> t.getCantidad()).sum();
                        Integer numeroArbol = entry2.getValue().stream()
                                .mapToInt(t -> Integer.valueOf(t.getNumeroArbol())).sum();
                        String nombreCientifico = entry2.getValue().get(0).getNombreCientifico();
                        String productoTipo = entry2.getValue().get(0).getProductoTipo();
                        String unidadMedida = entry2.getValue().get(0).getUnidadMedida();
                        Integer cantidad2 = cantidad.intValue();

                        setearRowsColspanData(nombreCientifico, 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData(productoTipo, 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData(numeroArbol.toString(), 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData("", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData(unidadMedida, 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanData(cantidad.toString(), 1, 1, table, Element.ALIGN_CENTER);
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

    public PdfPTable createProteccionBosquePGMFA2(PdfWriter writer, Integer idPlanManejo) throws Exception {

        PdfPTable table = new PdfPTable(9);

        try {
            table.setWidthPercentage(95);
            List<ProteccionBosqueDetalleDto> lstProteccionBosque = proteccionBosqueRespository
                    .listarProteccionBosque(idPlanManejo, "POPAC", "POPACPBAIA");

            if (lstProteccionBosque != null && !lstProteccionBosque.isEmpty()) {
                lstProteccionBosque = lstProteccionBosque.stream().filter(
                        p -> p.getSubCodPlanGeneralDet() == null && p.getSubCodPlanGeneralDet().equals("PGMFADEMALI"))
                        .collect(Collectors.toList());

                System.out.println(lstProteccionBosque);
                List<ProteccionBosqueDetalleActividadEntity> listaActividadesHeader = new ArrayList<>();
                int cantidadActividades = 0;
                for (ProteccionBosqueDetalleDto e : lstProteccionBosque) {
                    cantidadActividades = e.getListProteccionBosqueActividad().size();
                    listaActividadesHeader = e.getListProteccionBosqueActividad();
                }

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

                setearRowsColspanStatic("Factores Ambientales", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Impactos Identificados", 1, 1, table, Element.ALIGN_LEFT);

                for (ProteccionBosqueDetalleActividadEntity e : listaActividadesHeader) {
                    setearRowsColspanStatic(e.getDescripcion(), 1, 1, table, Element.ALIGN_LEFT);
                }

                for (ProteccionBosqueDetalleDto e : lstProteccionBosque) {
                    setearRowsColspanData(e.getFactorAmbiental(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getImpacto(), 1, 1, table, Element.ALIGN_LEFT);

                    for (ProteccionBosqueDetalleActividadEntity x : e.getListProteccionBosqueActividad()) {
                        setearRowsColspanData(x.isAccion() ? "X" : "", 1, 1, table, Element.ALIGN_LEFT);
                    }
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPOPACServiceImpl - createProteccionBosquePOPAC");
        }

        return table;
    }

    public PdfPTable createProteccionBosquePGMFA3(PdfWriter writer, Integer idPlanManejo) throws Exception {
        PdfPTable table = new PdfPTable(3);
        try {
            table.setWidthPercentage(95);
            List<ProteccionBosqueDetalleDto> lstProteccionBosque = proteccionBosqueRespository
                    .listarProteccionBosque(idPlanManejo, "POPAC", "POPACPBPGA");

            if (lstProteccionBosque != null && !lstProteccionBosque.isEmpty()) {
                lstProteccionBosque = lstProteccionBosque.stream().filter(
                        p -> p.getSubCodPlanGeneralDet() != null && p.getSubCodPlanGeneralDet().equals("POPACOPPGAPPC"))
                        .collect(Collectors.toList());

                setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Descripción del Impacto", 1, 1, table, Element.ALIGN_LEFT);
                setearRowsColspanStatic("Medidas de Mitigación Ambiental", 1, 1, table, Element.ALIGN_LEFT);

                for (ProteccionBosqueDetalleDto e : lstProteccionBosque) {
                    setearRowsColspanData(e.getActividad(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getImpacto(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getMitigacionAmbiental(), 1, 1, table, Element.ALIGN_LEFT);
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
                    setearRowsColspanData(e.getActividad(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getImpacto(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getMitigacionAmbiental(), 1, 1, table, Element.ALIGN_LEFT);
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
                    setearRowsColspanData(e.getActividad(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getImpacto(), 1, 1, table, Element.ALIGN_LEFT);
                    setearRowsColspanData(e.getMitigacionAmbiental(), 1, 1, table, Element.ALIGN_LEFT);
                }
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPGMFAServiceImpl - createProteccionBosquePGMFA3");
        }

        return table;
    }

    private static void addEmptyLine(Paragraph paragraph, int number) {
        try {

            for (int i = 0; i < number; i++) {
                paragraph.add(new Paragraph(" "));
            }

        } catch (Exception e) {
            log.error("ArchivoPDFPOPACServiceImpl - addEmptyLine");
        }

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

    private String convertBigDecimalToFourDecimalsSm(BigDecimal d) {

        String data = "";
        if (d != null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.0000");

            d = d.setScale(4, BigDecimal.ROUND_HALF_EVEN);
            data = formatter.format(d);
        }
        return data;
    }

    private static void setearRowsColspanData(String dato, Integer row, Integer colum, PdfPTable table,
            Integer alignHorizontal) {

        dato = dato != null ? dato : "";
        PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

        c.setPadding(5);
        c.setHorizontalAlignment(alignHorizontal);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
    }

    private static void setearRowsColspanStaticLeft(String dato, Integer row, Integer colum, PdfPTable table) {
        String data = dato == null ? "" : dato;

        PdfPCell c = new PdfPCell(new Phrase(data, contenido));
        java.awt.Color colorBody = new java.awt.Color(242, 242, 242);

        c.setBackgroundColor(colorBody);
        c.setPadding(5);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        c.setVerticalAlignment(Element.ALIGN_CENTER);
        c.setRowspan(row);
        c.setColspan(colum);
        c.setMinimumHeight(20);
        table.addCell(c);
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
            log.error("ArchivoPDFPOPACServiceImpl - createSubTitulo " + e.getMessage());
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
            log.error("ArchivoPOPACServiceImpl - createSubSubTitulo " + e.getMessage());
            e.printStackTrace();
        }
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
            log.error("ArchivoPGMFServiceImpl - createDescripcionSubTitulo " + e.getMessage());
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

    private String convertDoubleToThreeDecimals(Double d) {

        String data = "";
        if (d != null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.3f", d).toString();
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

    private String convertDoubleNoDecimals(Double d) {

        String data = "";
        if (d != null) {
            Formatter formatter = new Formatter();
            data = formatter.format("%.0f", d).toString();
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

    private String convertBigDecimalNoDecimals(BigDecimal d) {

        String data = "";
        if (d != null) {
            d = d.setScale(0, BigDecimal.ROUND_HALF_EVEN);
            data = d.toString();
        }
        return data;
    }

    private Double sumaAreaGeometriaTipoBosque(List<TipoBosquesResponse> lista) {
        Double sumaTotal = 0.0;
        for (TipoBosquesResponse e : lista) {
            if (e.getArea() != null) {
                sumaTotal += e.getArea();
            }

        }
        return sumaTotal;
    }

    private String convertDoubleToFourDecimalsSm(Double d) {

        String data = "";
        if (d != null) {
            DecimalFormat formatter = new DecimalFormat("#,##0.0000");
            data = formatter.format(d);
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

    private Double obtenerPorcentaje(Double numero, Double total) {

        Double d = 0.0;

        try {
            if (total > 0) {
                d = (numero / total) * 100;
            }
            d = Math.round(d * 100.0) / 100.0;
        } catch (Exception e) {
        }
        return d;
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

    private Double convertirObjectToDouble(Object data) {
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

}
