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
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.apache.logging.log4j.LogManager;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.dto.planmanejo.GeometriaEspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalQueryRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioForestalResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.PlanManejoGeometriaResponse;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.*;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.DocumentoEntity;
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
import pe.gob.serfor.mcsniffs.repository.TituloHabilitanteArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitantePersonaRepository;
import pe.gob.serfor.mcsniffs.repository.ZonificacionRepository;
import pe.gob.serfor.mcsniffs.service.ArchivoPDFDEMAService;
import pe.gob.serfor.mcsniffs.service.ArchivoService;
import pe.gob.serfor.mcsniffs.service.CensoForestalDetalleService;
import pe.gob.serfor.mcsniffs.service.ImpactoAmbientalService;
import pe.gob.serfor.mcsniffs.service.ObjetivoManejoService;
import pe.gob.serfor.mcsniffs.service.PlanManejoEvaluacionService;
import pe.gob.serfor.mcsniffs.service.SistemaManejoForestalService;
import pe.gob.serfor.mcsniffs.service.planmanejo.InventarioCensoForestalService;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoGeometriaService;
import pe.gob.serfor.mcsniffs.service.titulohabilitante.SolicitudPermisoService;
import pe.gob.serfor.mcsniffs.service.util.DocUtil;

@Service("ArchivoPDFDEMAService")
public class ArchivoPDFDEMAServiceImpl implements ArchivoPDFDEMAService {

        private static final org.apache.logging.log4j.Logger log = LogManager
                        .getLogger(ArchivoPDFDEMAServiceImpl.class);

        //@Autowired
        //private SolicitudAccesoServiceImpl acceso;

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
        TituloHabilitantePersonaRepository tituloHabilitantePersonaRepository;

        @Autowired
        InventarioCensoForestalService inventarioCensoForestalService;
        /*
         * @Autowired
         * SolicitudAccesoRepository acceso;
         */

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
        PlanManejoGeometriaService servicioPlanManejoGeometria;

        @Autowired
        private TituloHabilitanteArchivoRepository repositorioTituloHabilitante;
        @Autowired
        private SolicitudPermisoService servicioSolicitudPermiso;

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

        private XWPFDocument getDoc(String nameFile) throws NullPointerException, IOException {
                InputStream file = getClass().getClassLoader().getResourceAsStream(nameFile);
                return new XWPFDocument(file);
        }

        /**
         * @autor: Rafael Azaña / 18-03-2022
         * @modificado:
         * @descripción: {consolidado PDF con itext}
         */
        @Override
        public ByteArrayResource consolidadoDEMA_PDF(Integer idPlanManejo) throws Exception {

                File archivo = File.createTempFile("consolidadoDEMA", ".pdf");
                FileOutputStream os = new FileOutputStream(archivo);
                return createPdfDEMA(os, idPlanManejo, archivo);
        }

        public PdfPTable createCodigoPlanManejo(PdfWriter writer, Integer idPlanManejo) throws Exception {
                PdfPTable table = new PdfPTable(2);
                try {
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

                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - createCodigoPlanManejo");
                }

                return table;
        }

        public ByteArrayResource createPdfDEMA(FileOutputStream os, Integer idPlanManejo, File archivo) {
                Document document = new Document(PageSize.A4, 40, 40, 40, 40);
                document.setMargins(60, 60, 40, 40);
                Rectangle rectangle = new Rectangle(842.0F, 595.0F);
                rectangle = new Rectangle(842.0F, 595.0F);

                Document document2 = new Document(PageSize.A4, 40, 40, 40, 40);
                document2.setMargins(60, 60, 40, 40);
                document2.setPageSize(rectangle);

                Document document3 = new Document(PageSize.A4,40,40,40,40);
                document3.setMargins(60, 60, 40, 40);
                document3.setPageSize(rectangle);

                try {
                        String cabeceraPagina = "";
                        String piePagina = "";
                        PlanManejoEstadoEntity param = new PlanManejoEstadoEntity();
                        param.setIdPlanManejo(idPlanManejo);
                        param.setCodigoProceso("DEMA");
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

                        InputStream inputStreamCaratula = obtenerArchivoporCodigo(idPlanManejo, "DEMACONSCAR");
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

                        archivo = File.createTempFile("ConsolidadoDEMA_CCNN", ".pdf");
                        os = new FileOutputStream(archivo);

                        PdfWriter writer = PdfWriter.getInstance(document, os);
                        PdfPTable tableGlobal = null;
                        Paragraph preface = new Paragraph();
                        document.setHeader(header);
                        document.setFooter(footer);
                        document.open();

                        Paragraph titlePara1 = new Paragraph(
                                        "FORMATO DE LA DECLARACIÓN DE MANEJO PARA PERMISOS DE APROVECHAMIENTO FORESTAL EN COMUNIDADES NATIVAS Y COMUNIDADES CAMPESINAS\n",
                                        titulo);
                        titlePara1.setAlignment(Element.ALIGN_CENTER);
                        document.add(new Paragraph(titlePara1));
                        document.add(new Paragraph("\r\n\r\n"));
                        createTitulo(document, "1.", "INFORMACION GENERAL");
                        document.add(new Paragraph("\r\n"));
                        PdfPTable table0 = createCodigoPlanManejo(writer, idPlanManejo);
                        document.add(table0);
                        document.add(new Paragraph("\r\n"));
                        PdfPTable table1 = createTableInformacionGeneral(writer, idPlanManejo);
                        document.add(table1);

                        document.add(new Paragraph("\r\n\r\n"));
                        createTitulo(document, "2.", "ZONIFICACIÓN U ORDENAMIENTO INTERNO DEL ÁREA");
                        document.add(new Paragraph("\r\n"));
                        PdfPTable table2 = createZonificacion(writer, idPlanManejo);
                        document.add(table2);

                        document.add(new Paragraph("\r\n\r\n"));
                        createTitulo(document, "3.", "APROVECHAMIENTO DE RECURSOS FORESTALES MADERABLES");

                        PdfPTable table4 = createAprovechamientoPorEspecie(writer, idPlanManejo);
                        document.add(table4);

                        document.add(new Paragraph("\r\n"));
                        createTitulo(document, "4.", "RECURSOS FORESTALES NO MADERABLES");
                        document.add(new Paragraph("\r\n"));
                        PdfPTable table5 = createAprovechamientoNMaderable(writer, idPlanManejo);
                        document.add(table5);

                        document.add(new Paragraph("\r\n"));
                        createTitulo(document, "5.", "SISTEMA DE MANEJO Y LABORES SILVICULTURALES");
                        document.add(new Paragraph("\r\n"));
                        PdfPTable table7 = setearTabSistemaManejoLaboresSiviculturales(writer, idPlanManejo);
                        document.add(table7);
                        document.add(new Paragraph("\r\n"));
                        document.add(new Paragraph("6. MEDIDAS DE PROTECCIÓN DE LA UNIDAD DE MANEJO FORESTAL",
                                        subTitulo));
                        document.add(new Paragraph("\r\n"));
                        PdfPTable table8 = setearMedidasDeProteccionUnidadManejoForestal(writer, idPlanManejo);
                        document.add(table8);
                        document.add(new Paragraph("\r\n"));
                        document.add(new Paragraph("7. ACTIVIDADES DE APROVECHAMIENTO Y EQUIPOS", subTitulo));
                        document.add(new Paragraph("\r\n"));
                        PdfPTable table9 = procesarActividadesEquipos(writer, idPlanManejo);
                        document.add(table9);
                        document.add(new Paragraph("\r\n"));
                        document.add(new Paragraph("8. IMPACTOS AMBIENTALES NEGATIVOS", subTitulo));
                        document.add(new Paragraph("\r\n"));
                        PdfPTable table10 = procesarImpactosAmbientales(writer, idPlanManejo);
                        document.add(table10);
                        Rectangle two = new Rectangle(1191.0F, 842.0F);
                        document.setPageSize(two);
                        document.setMargins(30, 30, 30, 30);
                        document.newPage();


                        document.add(new Paragraph("\r\n"));
                        document.add(new Paragraph("9. CRONOGRAMA DE ACTIVIDADES", subTitulo));
                        document.add(new Paragraph("\r\n"));
                        PdfPTable table11 = createCronogramaActividadesAnios(writer, idPlanManejo);
                        document.add(table11);


                        document.add(new Paragraph("\r\n"));
                        document.add(new Paragraph("10. ANEXOS", subTitulo));
                        document.add(new Paragraph("\r\n"));
                        Paragraph titleAnexo1 = new Paragraph("Anexo 1", titulo);
                        titleAnexo1.setAlignment(Element.ALIGN_CENTER);
                        document.add(new Paragraph(titleAnexo1));
                        document.add(new Paragraph("\r\n"));
                        document.add(new Paragraph("\r\n"));
                        Paragraph titleMapaAnexo1 = new Paragraph("Mapas", titulo);
                        titleMapaAnexo1.setAlignment(Element.ALIGN_CENTER);
                        document.add(new Paragraph(titleMapaAnexo1));
                        document.add(new Paragraph("\r\n"));

                        document.close();
                        os.flush();
                        os.close();

                        /* se convierte el pdf generado para unir con otros pdf */
                        byte[] fileContent = Files.readAllBytes(archivo.toPath());
                        InputStream is = new ByteArrayInputStream(fileContent);
                        //List<InputStream> list = new ArrayList<InputStream>();
                        list.add(is);

                        // mapa anexo 1
                        InputStream inputStreamMapa = obtenerArchivoporCodigo(idPlanManejo, "DEMAMapa1");
                        if (inputStreamMapa!=null) { list.add(inputStreamMapa); }

                        /* Segunda parte */
                        File sec11 = File.createTempFile("sec11", ".pdf");
                        FileOutputStream os11 = new FileOutputStream(sec11);

                        PdfWriter writerSec14 = PdfWriter.getInstance(document2, os11);
                        document2.open();

                        Paragraph titlePara2 = new Paragraph("Anexo 2", titulo);
                        titlePara2.setAlignment(Element.ALIGN_CENTER);
                        document2.add(new Paragraph(titlePara2));
                        document2.add(new Paragraph("\r\n"));
                        Paragraph titlePara3 = new Paragraph("Detalle de los volúmenes comerciales maderables\n" +
                                        "(Resultados del mateo por anexo o sector)\n", titulo);
                        titlePara3.setAlignment(Element.ALIGN_CENTER);
                        document2.add(new Paragraph(titlePara3));
                        document2.add(new Paragraph("\r\n"));
                        PdfPTable table12 = anexos2(writer, idPlanManejo);
                        document2.add(table12);

                        document2.add(new Paragraph("\r\n"));
                        Paragraph titlePara4 = new Paragraph("Anexo 3", titulo);
                        titlePara4.setAlignment(Element.ALIGN_CENTER);
                        document2.add(new Paragraph(titlePara4));
                        document2.add(new Paragraph("\r\n"));
                        Paragraph titlePara5 = new Paragraph("Detalle de los volúmenes comerciales no maderables\n" +
                                        "(Resultados del mateo por anexo o sector)\n", titulo);
                        titlePara5.setAlignment(Element.ALIGN_CENTER);
                        document2.add(new Paragraph(titlePara5));
                        document2.add(new Paragraph("\r\n"));
                        PdfPTable table13 = anexos3(writer, idPlanManejo);
                        document2.add(table13);

                        Paragraph titleAnexo4 = new Paragraph("Anexo 4", titulo);
                        titleAnexo4.setAlignment(Element.ALIGN_CENTER);
                        document2.add(new Paragraph(titleAnexo4));
                        document2.add(new Paragraph("\r\n"));
                        document2.add(new Paragraph("\r\n"));
                        Paragraph titleDocAnexo4 = new Paragraph("Acta de Asamblea Comunal", titulo);
                        titleDocAnexo4.setAlignment(Element.ALIGN_CENTER);
                        document2.add(new Paragraph(titleDocAnexo4));

                        document2.close();
                        os11.flush();
                        os11.close();
                        /* Fin segunda parte */

                        /* se convierte el pdf generado para unir con otros pdf */
                        byte[] fileContentSec11 = Files.readAllBytes(sec11.toPath());
                        InputStream isSec11 = new ByteArrayInputStream(fileContentSec11);
                        list.add(isSec11);

                        // documento anexo 4
                        InputStream inputStreamActa = obtenerArchivoporCodigo(idPlanManejo, "TDOCACTAASAM");
                        if (inputStreamActa!=null) { list.add(inputStreamActa); }

                        //Tercera parte
                        File sec15_3_9 = File.createTempFile("sec15_3_9", ".pdf");
                        FileOutputStream os15_3_9 = new FileOutputStream(sec15_3_9);

                        PdfWriter writerSec15_3_9 = PdfWriter.getInstance(document3, os15_3_9);
                        document3.open();

                        createSubSubTitulo(document3, "", "Anexo 5");
                        createSubSubTitulo(document3, "", "Listado de archivos adjuntos donde se ha activado el check para adjuntar anexo");

                        pintarTablaAnexoComplementario(document3, idPlanManejo,"DEMA","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

                        document3.close();
                        os15_3_9.flush();
                        os15_3_9.close();

                        // Leer el contenido del archivo PDF generado
                        byte[] fileContentSec16 = Files.readAllBytes(sec15_3_9.toPath());
                        InputStream isSec16 = new ByteArrayInputStream(fileContentSec16);
                        list.add(isSec16);

                        /*DOCUMENTOS PDF_SECCION Documentos Complementarios*/
                        List<PlanManejoArchivoEntity> inputStreamDocComplement = obtenerArchivosAnexoComplementario(idPlanManejo,"DEMA","POCCOBJOE,POCCOPCPUMFCO,POCCAAPROCCRR,POCCAAPROCCAR,POCCAAPROOA,POCCASILVNIS,POCCASILVTS,POCCASILVEAD,POCCEIAPCA,POCCMON,POCCCAPA");

                        if (inputStreamDocComplement!=null) {
                                for (PlanManejoArchivoEntity obj2 : inputStreamDocComplement) {
                                        InputStream isSec14_3 = obtenerArchivoxIdArchivo(idPlanManejo,obj2.getIdArchivo());
                                        list.add(isSec14_3);
                                }
                        }


                        /* Se crea un nuevo documento para unir todos los pdfs */
                        File consolidadoDEMA = File.createTempFile("consolidado", ".pdf");
                        OutputStream outputStream = new FileOutputStream(consolidadoDEMA);

                        mergePdf(list, outputStream);
                        byte[] fileContent2 = Files.readAllBytes(consolidadoDEMA.toPath());

                        return new ByteArrayResource(fileContent2);

                } catch (Exception e) {
                        e.printStackTrace();
                        log.error("ArchivoPDFDEMAServiceImpl - createPdfDEMA" + e.getMessage());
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



        public PdfPTable createAprovechamientoMaderable(PdfWriter writer, Integer idPlanManejo) throws Exception {

                PdfPTable table = new PdfPTable(7);

                try {

                        Integer totalNArbolesAprov = 0, totalNArbolesSemi = 0, totalNTotalArboles = 0;
                        Double totalVolumen = 0.00;
                        List<Anexo2Dto> items = censoForestalRepository.resumenRecursoForestalMaderableDEMA(
                                        idPlanManejo,
                                        "DEMA", 3, "TCENCEN");

                        table.setWidthPercentage(95);

                        setearRowsColspanStatic("Especie", 1, 3, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Árbol aprovechable", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Volumen comercial m3", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Árbol semillero", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Nro Total de Árboles", 1, 1, table, Element.ALIGN_CENTER);
                        // segunda fila de la cabecera
                        setearRowsColspanStatic("Nombre común español", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Nombre científico", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Nombre en idioma nativo", 1, 1, table, Element.ALIGN_CENTER);

                        if (items != null && !items.isEmpty()) {

                                for (Anexo2Dto e : items) {
                                        setearRowsColspanData(e.getNombreComun(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getNombreCientifico(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getNombreNativo(), 1, 1, table, Element.ALIGN_LEFT);

                                        setearRowsColspanData(e.getnArbolesAprovechables() + "", 1, 1, table,
                                                        Element.ALIGN_RIGHT);
                                        setearRowsColspanData(convertDoubleToThreeDecimalsSm(
                                                        e.getVolumen() != null && !e.getVolumen().trim().equals("")
                                                                        ? Double.parseDouble(e.getVolumen())
                                                                        : null),
                                                        1, 1, table, Element.ALIGN_RIGHT);
                                        setearRowsColspanData(e.getnArbolesSemilleros() + "", 1, 1, table,
                                                        Element.ALIGN_RIGHT);
                                        setearRowsColspanData(e.getnTotalArboles() + "", 1, 1, table,
                                                        Element.ALIGN_RIGHT);

                                        totalNArbolesAprov += e.getnArbolesAprovechables() != null
                                                        ? e.getnArbolesAprovechables()
                                                        : 0;
                                        totalVolumen += e.getVolumen() != null ? !e.getVolumen().trim().equals("")
                                                        ? Double.parseDouble(e.getVolumen())
                                                        : 0 : 0;
                                        totalNArbolesSemi += e.getnArbolesSemilleros() != null
                                                        ? e.getnArbolesSemilleros()
                                                        : 0;
                                        totalNTotalArboles += e.getnTotalArboles() != null ? e.getnTotalArboles() : 0;
                                }

                        }

                        setearRowsColspanData("Total", 1, 5, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(totalNArbolesAprov + "", 1, 1, table, Element.ALIGN_RIGHT);
                        setearRowsColspanData(convertDoubleToThreeDecimalsSm(totalVolumen), 1, 1, table,
                                        Element.ALIGN_RIGHT);
                        setearRowsColspanData(totalNArbolesSemi + "", 1, 1, table, Element.ALIGN_RIGHT);
                        setearRowsColspanData(totalNTotalArboles + "", 1, 1, table, Element.ALIGN_RIGHT);

                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - createAprovechamientoMaderable");
                }

                return table;
        }

        public PdfPTable createZonificacion(PdfWriter writer, Integer idPlanManejo) throws Exception {

                PdfPTable table = new PdfPTable(1);

                try {
                        GeometriaEspacialRequest parametros = new GeometriaEspacialRequest();
                        parametros.setTipoGeometria("TPZOINTAREA");
                        parametros.setIdPlanManejo(idPlanManejo);
                        ResultClassEntity respuestaOrdenamiento = this.servicioPlanManejoGeometria
                                        .encontrarGeometrias(parametros);
                        if (respuestaOrdenamiento.getSuccess() == true) {
                                Map<String, Object> item = (Map<String, Object>) respuestaOrdenamiento
                                                .getData();
                                PlanManejoGeometriaResponse geometria = (PlanManejoGeometriaResponse) item
                                                .get("TPZOINTAREA");
                                Double areaTotal = geometria.getFeatures().stream().mapToDouble(t -> t.getArea()).sum()
                                                / 10000;
                                Double porcentajeTotal = 0D;
                                var grupoFilas = geometria.getFeatures().stream()
                                                .collect(Collectors.groupingBy(t -> t.getProperties().get("zona")));
                                var grupoColumnas = geometria.getFeatures().stream()
                                                .collect(Collectors.groupingBy(t -> t.getProperties().get("sector")));
                                table = new PdfPTable(grupoColumnas.size() + 3);
                                table.setWidthPercentage(95);
                                this.setearRowsColspanStatic("Zona", 2, 1, table, Element.ALIGN_CENTER);
                                this.setearRowsColspanStatic("Superficie estimada (Ha)", 1, grupoColumnas.size() + 2,
                                                table, Element.ALIGN_CENTER);
                                for (var t : grupoColumnas.entrySet()) {
                                        this.setearRowsColspanStatic(t.getKey().toString(), 1, 1, table,
                                                        Element.ALIGN_CENTER);
                                }
                                this.setearRowsColspanStatic("Total", 1, 1, table, Element.ALIGN_CENTER);
                                this.setearRowsColspanStatic("%", 1, 1, table, Element.ALIGN_CENTER);

                                for (var t : grupoFilas.entrySet()) {
                                        var area = t.getValue().stream().mapToDouble(tn -> tn.getArea()).sum()
                                                        / 10000;
                                        var porcentaje = area * 100 / areaTotal;
                                        porcentajeTotal += porcentaje;
                                        this.setearRowsColspanData(t.getKey().toString(), 1, 1, table,
                                                        Element.ALIGN_CENTER);
                                        for (var t2 : grupoColumnas.entrySet()) {
                                                var valor = geometria.getFeatures().stream().filter(tn -> tn
                                                                .getProperties().get("zona").equals(t.getKey())
                                                                && tn.getProperties().get("sector").equals(t2.getKey()))
                                                                .mapToDouble(tn -> tn.getArea()).sum() / 10000;
                                                this.setearRowsColspanData(convertDoubleToThreeDecimalsSm4(
                                                                valor), 1, 1, table,
                                                                Element.ALIGN_RIGHT);
                                        }

                                        this.setearRowsColspanData(
                                                        convertDoubleToThreeDecimalsSm4(area), 1, 1, table,
                                                        Element.ALIGN_RIGHT);
                                        this.setearRowsColspanData(
                                                        convertDoubleToThreeDecimalsSm2(porcentaje), 1, 1, table,
                                                        Element.ALIGN_RIGHT);
                                }
                                this.setearRowsColspanData("Total", 1, 1, table, Element.ALIGN_RIGHT);
                                this.setearRowsColspanData("", 1, grupoColumnas.size(), table, Element.ALIGN_RIGHT);
                                this.setearRowsColspanData(convertDoubleToThreeDecimalsSm4(
                                                areaTotal), 1, 1, table, Element.ALIGN_RIGHT);
                                this.setearRowsColspanData(convertDoubleToThreeDecimalsSm2(
                                                porcentajeTotal), 1, 1, table, Element.ALIGN_RIGHT);

                        } else {
                                table = new PdfPTable(3);
                                PdfPCell cell = new PdfPCell(new Paragraph("Zona", subTitulo2));
                                cell.setFixedHeight(25);
                                table.addCell(cell);
                                cell = new PdfPCell(new Paragraph("Total", subTitulo2));
                                cell.setFixedHeight(25);
                                table.addCell(cell);
                                cell = new PdfPCell(new Paragraph("%", subTitulo2));
                                cell.setFixedHeight(25);
                                table.addCell(cell);
                        }

                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - createZonificacion");
                }
                return table;
        }

        public PdfPTable createTableInformacionGeneral(PdfWriter writer, Integer idPlanManejo) throws Exception {

                PdfPTable table = new PdfPTable(3);

                try {
                        //InformacionGeneralDEMAEntity o = new InformacionGeneralDEMAEntity();
                        //o.setIdPlanManejo(idPlanManejo);
                        //o.setCodigoProceso("DEMA");
                        //o = infoGeneralDemaRepo.listarInformacionGeneralDema(o).getData().get(0);

                        // titulo habilitante
                        //TituloHabilitantePersonaInput inputTit = new TituloHabilitantePersonaInput();
                        //inputTit.setIdPlanManejo(idPlanManejo);
                        //ResultClassEntity resultTit = tituloHabilitantePersonaRepository
                        //                .listarTituloHabilitantePersona(inputTit);

                        //TituloHabilitantePersona titular = new TituloHabilitantePersona();
                        //TituloHabilitantePersona representanteLegal = new TituloHabilitantePersona();
                        //if (resultTit != null) {
                        //        List<TituloHabilitantePersona> listaTituloH = (List<TituloHabilitantePersona>) resultTit
                        //                        .getData();
                        //        if (listaTituloH != null && !listaTituloH.isEmpty()) {
                        //                titular = listaTituloH.stream()
                        //                                .filter(t -> t.getCodigo().equals("PERTIRETIT")).collect(
                        //                                                Collectors.toList())
                        //                                .get(0);
                        //                representanteLegal = listaTituloH.stream()
                        //                                .filter(t -> t.getCodigo().equals("PERTIRERLE")).collect(
                        //                                                Collectors.toList())
                        //                                .get(0);
                        //        }
                        //}

                        InformacionGeneralDto info = new InformacionGeneralDto();
                        InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
                        oip.setIdPlanManejo(idPlanManejo);
                        var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
                        if(listInfo!=null && !listInfo.isEmpty()){
                                info = listInfo.get(0);
                        }

                        // aprovechamiento maderable
                        List<Anexo2Dto> listAprovechamientoMaderable = censoForestalRepository
                                        .resumenRecursoForestalMaderableDEMA(idPlanManejo, "DEMA", 3, "TCENCEN");

                        Integer nroArbolesMaderables = listAprovechamientoMaderable.stream()
                                        .mapToInt(t -> t.getnArbolesAprovechables()).sum();
                        Integer nroArbolesMaderablesSemilleros = listAprovechamientoMaderable.stream()
                                        .mapToInt(t -> t.getnArbolesSemilleros()).sum();
                        Double totalVolumen = listAprovechamientoMaderable.stream()
                                        .mapToDouble(t -> (t.getVolumen() != null ? !t.getVolumen().trim().equals("")
                                                        ? Double.parseDouble(t.getVolumen())
                                                        : 0 : 0))
                                        .sum();
                        List<Anexo2Dto> listAprovechamientoNoMaderable = censoForestalRepository
                                        .resumenRecursoForestalMaderableDEMA(idPlanManejo, "DEMA", 4, "TCENCENNM");
                        Integer nroArbolesNoMaderables = listAprovechamientoNoMaderable.stream()
                                        .mapToInt(t -> (t.getnArbolesAprovechables() != null
                                                        ? t.getnArbolesAprovechables()
                                                        : 0))
                                        .sum();
                        Integer nroArbolesNoMaderablesSemilleros = listAprovechamientoNoMaderable.stream()
                                        .mapToInt(t -> (t.getnArbolesAprovechables() != null ? t.getnArbolesSemilleros()
                                                        : 0))
                                        .sum();
                        Double totalVolumenNoMaderable = listAprovechamientoNoMaderable.stream()
                                        .mapToDouble(t -> (t.getVolumen() != null ? !t.getVolumen().trim().equals("")
                                                        ? Double.parseDouble(t.getVolumen())
                                                        : 0 : 0))
                                        .sum();
                        Double superficieHaNoMaderables = 0.00;
                        if (listAprovechamientoNoMaderable.size() > 0) {
                                GeometriaEspacialRequest parametros = new GeometriaEspacialRequest();
                                parametros.setTipoGeometria("TPZOINTAREA");
                                parametros.setIdPlanManejo(idPlanManejo);
                                ResultClassEntity respuestaOrdenamiento = this.servicioPlanManejoGeometria
                                                .encontrarGeometrias(parametros);
                                if (respuestaOrdenamiento.getSuccess() == true) {
                                        Map<String, Object> item = (Map<String, Object>) respuestaOrdenamiento
                                                        .getData();
                                        PlanManejoGeometriaResponse geometria = (PlanManejoGeometriaResponse) item
                                                        .get("TPZOINTAREA");
                                        superficieHaNoMaderables = geometria.getFeatures().stream()
                                                        .mapToDouble(t -> t.getArea()).sum() / 10000;

                                }
                        }
                        Double superficieHaMaderables = 0.00;
                        GeometriaEspacialRequest parametros = new GeometriaEspacialRequest();
                        parametros.setTipoGeometria("TPAREAUMF");
                        parametros.setIdPlanManejo(idPlanManejo);
                        ResultClassEntity respuestaOrdenamiento = this.servicioPlanManejoGeometria
                                        .encontrarGeometrias(parametros);
                        if (respuestaOrdenamiento.getSuccess() == true) {
                                Map<String, Object> item = (Map<String, Object>) respuestaOrdenamiento
                                                .getData();
                                PlanManejoGeometriaResponse geometria = (PlanManejoGeometriaResponse) item
                                                .get("TPAREAUMF");
                                superficieHaMaderables = geometria.getFeatures().stream()
                                                .mapToDouble(t -> t.getArea()).sum() / 10000;

                        }
                        table.setWidthPercentage(95);
                        PdfPCell cell;
                        int size = 20;
                        cell = new PdfPCell(new Paragraph("1.1. De la Comunidad", subTitulo));
                        cell.setColspan(3);
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Nombre de la Comunidad", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getNombreTitular()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Nombre y Apellidos del jefe de la comunidad", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        String nombres = String.format("%s %s %s", info.getNombreRepresentante(),
                                        info.getApellidoPaternoRepresentante(),
                                        info.getApellidoMaternoRepresentante());
                        cell = new PdfPCell(new Paragraph(toString(nombres), contenido));

                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("DNI del jefe de la comunidad", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(
                                        new Paragraph(toString(info.getDocRepresentante()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Federación u organización a la que pertenece la comunidad",
                                        subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getFederacionComunidad()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Departamento", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getDepartamentoTitular()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Provincia", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getProvinciaTitular()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Distrito", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getDistritoTitular()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Cuenca", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getCuenca()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph("Subcuenca", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getSubCuenca()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("N° Anexos", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getNroAnexos()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph("N° de resolución de reconocimiento de la comunidad",
                                        subTitulo2));
                        cell.setFixedHeight(40);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getNroResolucion()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(40);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph("N° de título de propiedad de la comunidad", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getNroTituloPropiedad()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph("N° total de familias de la comunidad", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getNroTotalFamilias()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("N° de RUC de la comunidad", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getDocumentoTitular()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("1.2. De la DEMA", subTitulo));
                        cell.setColspan(3);
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Periodo de Vigencia de la DEMA (de mes/año a mes/año)",
                                        subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        if (info.getFechaInicio() != null && info.getFechaFin() != null) {
                                cell = new PdfPCell(new Paragraph(
                                                toString(info.getFechaInicio()).substring(0, 10) + " a "
                                                                + toString(info.getFechaFin()).substring(0, 10),
                                                contenido));
                        } else {
                                cell = new PdfPCell(new Paragraph("", contenido));
                        }
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Nombre de la persona que elabora la DEMA", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        String elaborador = String.format("%s %s %s", info.getNombreRepresentante(),
                                        info.getApellidoPaternoRepresentante(), info.getApellidoMaternoRepresentante());
                        cell = new PdfPCell(new Paragraph(toString(elaborador), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("DNI de la persona que elabora la DEMA", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getDocRepresentante()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("N° de familias involucradas en el aprovechamiento forestal",
                                        subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(toString(info.getNroTotalFamilias()), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Aprovechamiento Maderable", subTitulo));
                        cell.setColspan(3);
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                        cell = new PdfPCell(
                                        new Paragraph("N° total de árboles maderables para aprovechar", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(String.valueOf(nroArbolesMaderables), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("N° total de árboles maderables semilleros", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(String.valueOf(nroArbolesMaderablesSemilleros), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(
                                        new Paragraph("Superficie para el aprovechamiento maderable (ha)", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(this.convertDoubleToThreeDecimalsSm4(superficieHaMaderables),
                                        contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(
                                        new Paragraph("Volumen maderable total para aprovechar [m3 (r)]", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(
                                        new Paragraph(this.convertDoubleToThreeDecimalsSm3(totalVolumen), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Aprovechamiento No Maderable", subTitulo));
                        cell.setColspan(3);
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                        cell = new PdfPCell(
                                        new Paragraph("N° total de árboles no maderables para aprovechar", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(String.valueOf(nroArbolesNoMaderables), contenido));

                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("N° total de árboles no maderables semilleros", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(String.valueOf(nroArbolesNoMaderablesSemilleros), contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Superficie para el aprovechamiento no maderable (ha)",
                                        subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                        toString(this.convertDoubleToThreeDecimalsSm4(superficieHaNoMaderables)),
                                        contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Volumen no maderable total para aprovechar [m3 (r)]",
                                        subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(
                                        new Paragraph(this.convertDoubleToThreeDecimalsSm3(totalVolumenNoMaderable),
                                                        contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Utilidades", subTitulo));
                        cell.setColspan(3);
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Total de ingresos estimado (S/)", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                        toString(redondearDecimales(info.getTotalIngresoEstimado() == null ? 0
                                                        : info.getTotalIngresoEstimado().doubleValue(),
                                                        2)),
                                        contenido));

                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Total de costos estimado (S/)", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                        convertDoubleToThreeDecimalsSm2(info.getTotalCostoEstimado() == null ? 0
                                                        : info.getTotalCostoEstimado().doubleValue()),
                                        contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph("Total de utilidades estimado (S/)", subTitulo2));
                        cell.setFixedHeight(25);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph(
                                        toString(redondearDecimales(info.getTotalUtilidadesEstimado() == null ? 0
                                                        : info.getTotalUtilidadesEstimado().doubleValue(),
                                                        2)),
                                        contenido));
                        cell.setColspan(2);
                        cell.setFixedHeight(25);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph(
                                        "1.3. De los regímenes promocionales aplicables al aprovechamiento forestal (si ó no)",
                                        subTitulo));
                        cell.setColspan(3);
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                        cell = new PdfPCell(new Paragraph(""));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph("SI", subTitulo));
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        cell = new PdfPCell(new Paragraph("NO", subTitulo));
                        cell.setFixedHeight(size);
                        table.addCell(cell);

                        if (info.getLstUmf() != null) {
                                for (int c = 0; c < 6; c++) {
                                        if (c == 0) {
                                                cell = new PdfPCell(new Paragraph(
                                                                "La UMF se desarrolla investigación alineada al Programa de Investigación Forestal aprobado por el SERFOR",
                                                                subTitulo2));
                                                //cell.setFixedHeight(25);
                                                table.addCell(cell);
                                        } else if (c == 1) {
                                                cell = new PdfPCell(new Paragraph(
                                                                "La UMF se ubica en zona prioritaria para el Estado",
                                                                subTitulo2));
                                                //cell.setFixedHeight(25);
                                                table.addCell(cell);
                                        } else if (c == 2) {
                                                cell = new PdfPCell(new Paragraph(
                                                                "En la UMF se realizan proyectos integrales de transformación",
                                                                subTitulo2));
                                                //cell.setFixedHeight(25);
                                                table.addCell(cell);
                                        } else if (c == 3) {
                                                cell = new PdfPCell(
                                                                new Paragraph("La UMF cuenta con certificación forestal voluntaria de buenas prácticas",
                                                                                subTitulo2));
                                                //cell.setFixedHeight(25);
                                                table.addCell(cell);
                                        } else if (c == 4) {
                                                cell = new PdfPCell(new Paragraph(
                                                                "En al UMF se protege, conserva y/o recupera áreas no destinadas al aprovechamiento forestal.",
                                                                subTitulo2));
                                                //cell.setFixedHeight(25);
                                                table.addCell(cell);
                                        } else if (c == 5) {
                                                cell = new PdfPCell(new Paragraph(
                                                                "La UMF se encuentra bajo manejo de uso múltiple.",
                                                                subTitulo2));
                                                //cell.setFixedHeight(25);
                                                table.addCell(cell);
                                        }
                                        if (info.getLstUmf().size() > c) {
                                                if (info.getLstUmf().get(c).getDetalle() != null
                                                                && info.getLstUmf().get(c).getDetalle().equals("SI")) {
                                                        cell = new PdfPCell(new Paragraph(toString("X"), contenido));
                                                        //cell.setFixedHeight(25);
                                                        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                        cell.setVerticalAlignment(Element.ALIGN_CENTER);
                                                        table.addCell(cell);
                                                        cell = new PdfPCell(new Paragraph(toString(""), contenido));
                                                        //cell.setFixedHeight(25);
                                                        table.addCell(cell);
                                                } else {
                                                        cell = new PdfPCell(new Paragraph(toString(""), contenido));
                                                        //cell.setFixedHeight(25);
                                                        table.addCell(cell);
                                                        cell = new PdfPCell(new Paragraph(toString("X"), contenido));
                                                        //cell.setFixedHeight(25);
                                                        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                        cell.setVerticalAlignment(Element.ALIGN_CENTER);
                                                        table.addCell(cell);
                                                }
                                        } else {
                                                cell = new PdfPCell(new Paragraph(toString(""), contenido));
                                                //cell.setFixedHeight(25);
                                                table.addCell(cell);
                                                cell = new PdfPCell(new Paragraph(toString(""), contenido));
                                                //cell.setFixedHeight(25);
                                                table.addCell(cell);
                                        }
                                }
                        }

                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - createTableInformacionGeneral");
                }

                return table;
        }

        public PdfPTable createAprovechamientoPorEspecie(PdfWriter writer, Integer idPlanManejo) throws Exception {
                PdfPTable table = new PdfPTable(7);
                float[] medidaCeldasInfraServicion = { 1.00f, 1.00f, 1.20f, 1.00f, 0.80f, 1.20f };
                try {
                        table.setWidths(medidaCeldasInfraServicion);
                } catch (DocumentException e) {
                }
                table.setWidthPercentage(95);
                try {
                        setearRowsColspanStatic("Especie", 1, 3, table, Element.ALIGN_CENTER);

                        setearRowsColspanStatic("N° de árboles aprovechables", 2, 1, table, Element.ALIGN_CENTER);

                        setearRowsColspanStatic("Volumen comercial m3(r)", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("N° de árboles semilleros", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("N° Total de árboles", 2, 1, table, Element.ALIGN_CENTER);
                        // Segunda fila
                        setearRowsColspanStatic("Nombre común en español", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Nombre científico", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Nomre en idioma nativo", 1, 1, table, Element.ALIGN_CENTER);
                        List<Anexo2Dto> listaAnexo = censoForestalRepository.resumenRecursoForestalMaderableDEMA(
                                        idPlanManejo,
                                        "DEMA", 3, "TCENCEN");

                        Integer totalArbol = 0;
                        Integer totalArbolAprovechable = 0;
                        Integer totalArbolSemillero = 0;
                        BigDecimal totalVolumen = new BigDecimal("0");

                        if (listaAnexo != null && !listaAnexo.isEmpty()) {

                                Map<Object, List<Anexo2Dto>> grupos = listaAnexo.stream()
                                                .collect(Collectors.groupingBy(Anexo2Dto::getNombreEspecies));
                                List<Anexo2Dto> resumen = grupos.entrySet().stream()
                                                .map(entry -> {
                                                        Anexo2Dto item = new Anexo2Dto();
                                                        String especie = entry.getKey().equals("null") ? ""
                                                                        : entry.getKey().toString();
                                                        String nombreComun = entry.getValue().get(0).getNombreComun();
                                                        String nombreNativo = entry.getValue().get(0).getNombreNativo();
                                                        List<Anexo2Dto> listaArboles = entry.getValue();

                                                        int nArbolesAprovechables = listaArboles.stream()
                                                                        .mapToInt(t -> t.getnArbolesAprovechables())
                                                                        .sum();
                                                        double volumen = listaArboles.stream()
                                                                        .filter(t -> t.getCondicion().equals("A"))
                                                                        .mapToDouble(t -> DocUtil
                                                                                        .convertirObjectToDouble(
                                                                                                        t.getVolumen()))
                                                                        .sum();
                                                        int nArbolesSemilleros = listaArboles.stream()
                                                                        .mapToInt(t -> t.getnArbolesSemilleros())
                                                                        .sum();
                                                        int nTotalArboles = listaArboles.stream()
                                                                        .mapToInt(Anexo2Dto::getnTotalArboles).sum();
                                                        item.setNombreEspecies(especie);
                                                        item.setNombreComun(nombreComun);
                                                        item.setNombreNativo(nombreNativo);
                                                        item.setnArbolesAprovechables(nArbolesAprovechables);
                                                        item.setVolumen("" + volumen);
                                                        item.setnArbolesSemilleros(nArbolesSemilleros);
                                                        item.setnTotalArboles(nTotalArboles);
                                                        return item;
                                                }).collect(Collectors.toList());

                                for (Anexo2Dto e : resumen) {
                                        setearRowsColspanData(e.getNombreComun(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getNombreEspecies(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getNombreNativo(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(
                                                        e.getnArbolesAprovechables() != null
                                                                        ? e.getnArbolesAprovechables().toString()
                                                                        : "0",
                                                        1, 1,
                                                        table, Element.ALIGN_RIGHT);
                                        setearRowsColspanData(
                                                        convertBigDecimalToThreeDecimalsSm(
                                                                        new BigDecimal(DocUtil.convertirObjectToDouble(
                                                                                        e.getVolumen()))),
                                                        1, 1,
                                                        table, Element.ALIGN_RIGHT);
                                        setearRowsColspanData(
                                                        e.getnArbolesSemilleros() != null
                                                                        ? e.getnArbolesSemilleros().toString()
                                                                        : "0",
                                                        1, 1, table,
                                                        Element.ALIGN_RIGHT);
                                        setearRowsColspanData(
                                                        e.getnTotalArboles() != null ? e.getnTotalArboles().toString()
                                                                        : "0",
                                                        1, 1,
                                                        table, Element.ALIGN_RIGHT);
                                        totalArbol += e.getnTotalArboles();
                                        totalVolumen = totalVolumen.add(new BigDecimal(e.getVolumen()));
                                        totalArbolAprovechable += e.getnArbolesAprovechables();
                                        totalArbolSemillero += e.getnArbolesSemilleros();
                                }
                        }
                        setearRowsColspanStatic("Total", 1, 3, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic(totalArbolAprovechable.toString(), 1, 1, table, Element.ALIGN_RIGHT);
                        setearRowsColspanStatic(convertBigDecimalToThreeDecimalsSm(totalVolumen), 1, 1, table,
                                        Element.ALIGN_RIGHT);
                        setearRowsColspanStatic(totalArbolSemillero.toString(), 1, 1, table, Element.ALIGN_RIGHT);
                        setearRowsColspanStatic(totalArbol.toString(), 1, 1, table, Element.ALIGN_RIGHT);

                } catch (Exception e) {
                        log.error("ArchivoDEMAPrediosServiceImpl - createAprovechamientoPorEspecie"
                                        + e.getMessage());
                        e.printStackTrace();
                }
                return table;
        }

        public PdfPTable createAprovechamientoNMaderable(PdfWriter writer, Integer idPlanManejo) throws Exception {
                PdfPTable table = new PdfPTable(9);
                table.setWidthPercentage(100);

                try {
                        List<Anexo2Dto> items = censoForestalRepository.resumenRecursoForestalMaderableDEMA(
                                        idPlanManejo,
                                        "DEMA", 4, "TCENCENNM");

                        Integer totalNArbolAprov = 0, totalNArbolSemi = 0, totalNTotalArbol = 0;
                        Double totalCantidadProd = 0.00;

                        setearRowsColspanStatic("Especie", 1, 3, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("N° de individuos aprovechables", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Producto", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Unidad de medida (kg,l,t)", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Cantidad", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("N° de individuos semilleros", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("N° total de individuos", 2, 1, table, Element.ALIGN_CENTER);

                        setearRowsColspanStatic("Nombre común español", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Nombre científico", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Nombre en idioma nativo", 1, 1, table, Element.ALIGN_CENTER);

                        if (items != null && !items.isEmpty()) {
                                for (Anexo2Dto e : items) {
                                        setearRowsColspanData(e.getNombreComun(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getNombreCientifico(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getNombreNativo(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getnArbolesAprovechables() + "", 1, 1, table,
                                                        Element.ALIGN_RIGHT);
                                        setearRowsColspanData(e.getProducto(), 1, 1, table, Element.ALIGN_RIGHT);
                                        setearRowsColspanData(e.getUnidadMedida(), 1, 1, table, Element.ALIGN_RIGHT);
                                        setearRowsColspanData(e.getCantidadProducto(), 1, 1, table,
                                                        Element.ALIGN_RIGHT);
                                        setearRowsColspanData(e.getnArbolesSemilleros() + "", 1, 1, table,
                                                        Element.ALIGN_RIGHT);
                                        setearRowsColspanData(e.getnTotalArboles() + "", 1, 1, table,
                                                        Element.ALIGN_RIGHT);

                                        totalNArbolAprov += e.getnArbolesAprovechables() != null
                                                        ? e.getnArbolesAprovechables()
                                                        : 0;
                                        totalCantidadProd += e.getCantidadProducto() != null
                                                        ? !e.getCantidadProducto().trim().equals("")
                                                                        ? Double.parseDouble(e.getCantidadProducto())
                                                                        : 0
                                                        : 0;
                                        totalNArbolSemi += e.getnArbolesSemilleros() != null ? e.getnArbolesSemilleros()
                                                        : 0;
                                        totalNTotalArbol += e.getnTotalArboles() != null ? e.getnTotalArboles() : 0;
                                }
                        }
                        setearRowsColspanData("Total", 1, 6, table, Element.ALIGN_LEFT);
                        setearRowsColspanData(convertDoubleToThreeDecimals(totalCantidadProd) + "", 1, 1, table, Element.ALIGN_RIGHT);
                        setearRowsColspanData(totalNArbolSemi + "", 1, 1, table, Element.ALIGN_RIGHT);
                        setearRowsColspanData(totalNTotalArbol + "", 1, 1, table, Element.ALIGN_RIGHT);
                        //setearRowsColspanData( , 1, 1, table,Element.ALIGN_RIGHT);
                        //setearRowsColspanData(totalNArbolSemi + "", 1, 1, table, Element.ALIGN_RIGHT);
                        //setearRowsColspanData(totalNTotalArbol + "", 1, 1, table, Element.ALIGN_RIGHT);

                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - createAprovechamientoNMaderable");
                }

                return table;
        }

        public PdfPTable createAprovechamientoPorEspecieNM(PdfWriter writer, Integer idPlanManejo) throws Exception {
                PdfPTable table = new PdfPTable(6);
                table.setWidthPercentage(90);

                PdfPCell cell;
                int size = 30;
                cell = new PdfPCell(new Paragraph("Especie", subTitulo));
                // cell.setColspan(3);
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Nº de árboles aprovechables", subTitulo));
                // cell.setRowspan(2);
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Producto", subTitulo));
                // cell.setRowspan(2);
                cell.setFixedHeight(size);
                table.addCell(cell);
                /*
                 * cell = new PdfPCell(new Paragraph("Unidad de medida", subTitulo));
                 * cell.setRowspan(2);
                 * cell.setFixedHeight(size);
                 * table.addCell(cell);
                 */
                cell = new PdfPCell(new Paragraph("Cantidad de producto", subTitulo));
                // cell.setRowspan(2);
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Nº de árboles semilleros", subTitulo));
                // cell.setRowspan(2);
                cell.setFixedHeight(size);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("Nº total de árboles", subTitulo));
                // cell.setRowspan(2);
                cell.setFixedHeight(size);
                table.addCell(cell);

                /*
                 * cell = new PdfPCell(new Paragraph("Nombre común español", subTitulo));
                 * cell.setFixedHeight(size);
                 * table.addCell(cell);
                 * cell = new PdfPCell(new Paragraph("Nombre científico", subTitulo));
                 * cell.setFixedHeight(size);
                 * table.addCell(cell);
                 * cell = new PdfPCell(new Paragraph("Nombre en idioma nativo", subTitulo));
                 * cell.setFixedHeight(size);
                 * table.addCell(cell);
                 */

                Integer totalNArbolAprov = 0, totalNArbolSemi = 0, totalNTotalArbol = 0;
                Double totalCantidadProd = 0.00;
                // List<ListaEspecieDto> lstLista =
                // censoForestalDetalleRepo.ListaResumenEspecies(idPlanManejo, "", "2");
                List<ResultadoAprovechamientoForestalNMResumenDto> lstLista = (List<ResultadoAprovechamientoForestalNMResumenDto>) censoForestalRepository
                                .AprovechamientoForestalNMResumen(idPlanManejo, "DEMA", 4).getData();
                if (lstLista != null)
                        if (lstLista.size() > 0) {
                                for (ResultadoAprovechamientoForestalNMResumenDto resultado : lstLista) {
                                        String unidMed = resultado.getUnidadMedidaResumen() != null
                                                        ? resultado.getUnidadMedidaResumen().toString()
                                                        : "";
                                        cell = new PdfPCell(new Paragraph("Unidad de medida: " + unidMed, subTitulo));
                                        cell.setColspan(6);
                                        cell.setFixedHeight(size);
                                        table.addCell(cell);
                                        for (Anexo2Dto detalleEntity : resultado.getListaAnexo2Dto()) {
                                                cell = new PdfPCell(
                                                                new Paragraph(detalleEntity.getNombreEspecies() != null
                                                                                ? detalleEntity.getNombreEspecies()
                                                                                                .toString()
                                                                                : "", subTitulo2));
                                                cell.setFixedHeight(25);
                                                table.addCell(cell);
                                                /*
                                                 * cell = new PdfPCell(new Paragraph(detalleEntity.getCientifico() !=
                                                 * null ? detalleEntity.getCientifico().toString(): "", subTitulo2));
                                                 * cell.setFixedHeight(25);
                                                 * table.addCell(cell);
                                                 * cell = new PdfPCell(new Paragraph(detalleEntity.getNativo() != null ?
                                                 * detalleEntity.getNativo().toString() : "",subTitulo2));
                                                 * cell.setFixedHeight(25);
                                                 * table.addCell(cell);
                                                 */
                                                cell = new PdfPCell(new Paragraph(detalleEntity
                                                                .getnArbolesAprovechables() != null ? detalleEntity
                                                                                .getnArbolesAprovechables().toString()
                                                                                : "",
                                                                subTitulo2));
                                                cell.setFixedHeight(25);
                                                table.addCell(cell);
                                                totalNArbolAprov += detalleEntity.getnArbolesAprovechables() != null
                                                                ? detalleEntity.getnArbolesAprovechables()
                                                                : 0;
                                                cell = new PdfPCell(new Paragraph(detalleEntity.getProducto() != null
                                                                ? detalleEntity.getProducto().toString()
                                                                : "", subTitulo2));
                                                cell.setFixedHeight(25);
                                                table.addCell(cell);
                                                cell = new PdfPCell(new Paragraph(
                                                                detalleEntity.getCantidadProducto() != null
                                                                                ? detalleEntity.getCantidadProducto()
                                                                                                .toString()
                                                                                : "",
                                                                subTitulo2));
                                                cell.setFixedHeight(25);
                                                table.addCell(cell);
                                                totalCantidadProd += detalleEntity.getCantidadProducto() != null
                                                                ? !detalleEntity.getCantidadProducto().trim().equals("")
                                                                                ? Double.parseDouble(detalleEntity
                                                                                                .getCantidadProducto())
                                                                                : 0
                                                                : 0;
                                                cell = new PdfPCell(new Paragraph(
                                                                detalleEntity.getnArbolesSemilleros() != null
                                                                                ? detalleEntity.getnArbolesSemilleros()
                                                                                                .toString()
                                                                                : "",
                                                                subTitulo2));
                                                cell.setFixedHeight(25);
                                                table.addCell(cell);
                                                totalNArbolSemi += detalleEntity.getnArbolesSemilleros() != null
                                                                ? detalleEntity.getnArbolesSemilleros()
                                                                : 0;
                                                cell = new PdfPCell(
                                                                new Paragraph(detalleEntity.getnTotalArboles() != null
                                                                                ? String.valueOf(detalleEntity
                                                                                                .getnTotalArboles())
                                                                                : "", subTitulo2));
                                                cell.setFixedHeight(25);
                                                table.addCell(cell);
                                                totalNTotalArbol += detalleEntity.getnTotalArboles() != null
                                                                ? detalleEntity.getnTotalArboles()
                                                                : 0;
                                        }
                                }
                        }
                // totales
                cell = new PdfPCell(new Paragraph("TOTAL", subTitulo));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(totalNArbolAprov.toString(), subTitulo));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph("", subTitulo));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(totalCantidadProd.toString(), subTitulo));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(totalNArbolSemi.toString(), subTitulo));
                cell.setFixedHeight(25);
                table.addCell(cell);
                cell = new PdfPCell(new Paragraph(totalNTotalArbol.toString(), subTitulo));
                cell.setFixedHeight(25);
                table.addCell(cell);

                return table;
        }

        public PdfPTable setearTabSistemaManejoLaboresSiviculturales(PdfWriter writer, Integer idPlanManejo)
                        throws Exception {

                PdfPTable table = new PdfPTable(6);
                table.setWidthPercentage(95);

                try {

                        ResultClassEntity<ActividadSilviculturalDto> result = actividadSilviculturalRepository
                                        .ListarActividadSilviculturalFiltroTipo(idPlanManejo, null);
                        ActividadSilviculturalDto dto = new ActividadSilviculturalDto();
                        List<ActividadSilviculturalDetalleDto> listObli = new ArrayList<>();
                        List<ActividadSilviculturalDetalleDto> listOpc = new ArrayList<>();
                        if (result != null && result.getSuccess()) {
                                dto = result.getData();
                        }

                        if (dto != null && dto.getListaDetalle() != null) {
                                listObli = dto.getListaDetalle().stream()
                                                .filter(m -> m.getIdTipoTratamiento() != null
                                                                && m.getIdTipoTratamiento().equals("1"))
                                                .collect(Collectors.toList());
                                listOpc = dto.getListaDetalle().stream()
                                                .filter(m -> m.getIdTipoTratamiento() != null
                                                                && m.getIdTipoTratamiento().equals("2"))
                                                .collect(Collectors.toList());
                        }

                        setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Descripción", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Equipos", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Insumos", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Personal", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);

                        setearRowsColspanData("Obligatorias", 1, 6, table, Element.ALIGN_LEFT);
                        if (listObli != null && !listObli.isEmpty()) {
                                for (ActividadSilviculturalDetalleDto e : listObli) {
                                        setearRowsColspanData(e.getActividad(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getDescripcionDetalle(), 1, 1, table,
                                                        Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getEquipo(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getInsumo(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getPersonal(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getObservacionDetalle(), 1, 1, table,
                                                        Element.ALIGN_LEFT);
                                }
                        }

                        setearRowsColspanData("Opcional", 1, 6, table, Element.ALIGN_LEFT);
                        if (listOpc != null && !listOpc.isEmpty()) {
                                for (ActividadSilviculturalDetalleDto e : listOpc) {
                                        setearRowsColspanData(e.getActividad(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getDescripcionDetalle(), 1, 1, table,
                                                        Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getEquipo(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getInsumo(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getPersonal(), 1, 1, table, Element.ALIGN_LEFT);
                                        setearRowsColspanData(e.getObservacionDetalle(), 1, 1, table,
                                                        Element.ALIGN_LEFT);
                                }
                        }

                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - setearTabSistemaManejoLaboresSiviculturales");
                }

                return table;
        }

        private List<ActividadSilviculturalDetalleEntity> getObligatoriasOpcionales(
                        List<ActividadSilviculturalDetalleEntity> list, String tipo) {
                List<ActividadSilviculturalDetalleEntity> lista = new ArrayList<>();
                for (ActividadSilviculturalDetalleEntity ac : list) {
                        if (ac.getIdTipoTratamiento().equals(tipo)) {
                                lista.add(ac);
                        }
                }
                return lista;
        }

        public PdfPTable setearMedidasDeProteccionUnidadManejoForestal(PdfWriter writer, Integer idPlanManejo)
                        throws Exception {
                PdfPTable table = new PdfPTable(2);
                table.setWidthPercentage(95);

                try {
                        setearRowsColspanStatic("Medidas", 1, 1, table, Element.ALIGN_LEFT);
                        setearRowsColspanStatic("Descripción", 1, 1, table, Element.ALIGN_LEFT);

                        SistemaManejoForestalDto list = (SistemaManejoForestalDto) smfRepo
                                        .obtener(idPlanManejo, "MPUMF").getData();
                        if (list != null) {
                                List<SistemaManejoForestalDetalleEntity> listaDetalle = list.getDetalle();
                                if (listaDetalle.size() > 0) {
                                        for (SistemaManejoForestalDetalleEntity detalleEntity : listaDetalle) {

                                                setearRowsColspanData(detalleEntity.getActividades(), 1, 1, table,
                                                                Element.ALIGN_LEFT);
                                                setearRowsColspanData(detalleEntity.getDescripcionSistema(), 1, 1,
                                                                table, Element.ALIGN_LEFT);

                                        }
                                }
                        }
                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - setearMedidasDeProteccionUnidadManejoForestal");
                }
                return table;
        }

        public PdfPTable procesarActividadesEquipos(PdfWriter writer, Integer idPlanManejo) throws Exception {
                PdfPTable table = new PdfPTable(5);
                table.setWidthPercentage(95);

                try {
                        setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Descripción", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Equipos e insumos a utilizar", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Personal requerido", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Observaciones", 1, 1, table, Element.ALIGN_CENTER);

                        // 7 - actividades y equipos a utilizae
                        ResultClassEntity<SistemaManejoForestalDto> lstSistema = sistema.obtener(idPlanManejo, "AAE");
                        if (lstSistema.getData().getDetalle().size() > 0) {
                                List<SistemaManejoForestalDetalleEntity> objList = lstSistema.getData().getDetalle();

                                if (objList.size() > 0) {

                                        // Primero se tiene que ordenar la data
                                        List<SistemaManejoForestalDetalleEntity> lstAproveMadera = new ArrayList<>();
                                        objList.stream().forEach((a) -> {
                                                if (a.getCodigoTipoDetalle().equals("AAEAM")) {
                                                        lstAproveMadera.add(a);
                                                }
                                        });
                                        List<SistemaManejoForestalDetalleEntity> lstAproveNoMadera = new ArrayList<>();
                                        objList.stream().forEach((a) -> {
                                                if (a.getCodigoTipoDetalle().equals("AAEANM")) {
                                                        lstAproveNoMadera.add(a);
                                                }
                                        });
                                        List<SistemaManejoForestalDetalleEntity> lstAproveOtros = new ArrayList<>();
                                        objList.stream().forEach((a) -> {
                                                if (a.getCodigoTipoDetalle().equals("AAEOTRO")) {
                                                        lstAproveOtros.add(a);
                                                }
                                        });

                                        setearRowsColspanData("Aprovechamiento Maderable", 1, 5, table,
                                                        Element.ALIGN_LEFT);

                                        if (lstAproveMadera.size() > 0) {
                                                for (SistemaManejoForestalDetalleEntity detalleEntity : lstAproveMadera) {
                                                        setearRowsColspanData(detalleEntity.getActividades(), 1, 1,
                                                                        table, Element.ALIGN_LEFT);
                                                        setearRowsColspanData(detalleEntity.getDescripcionSistema(), 1,
                                                                        1, table, Element.ALIGN_LEFT);
                                                        setearRowsColspanData(detalleEntity.getMaquinariasInsumos(), 1,
                                                                        1, table, Element.ALIGN_LEFT);
                                                        setearRowsColspanData(detalleEntity.getPersonalRequerido(), 1,
                                                                        1, table, Element.ALIGN_LEFT);
                                                        setearRowsColspanData(detalleEntity.getObservacion(), 1, 1,
                                                                        table, Element.ALIGN_LEFT);
                                                }
                                        }

                                        setearRowsColspanData("Aprovechamiento No Maderable", 1, 5, table,
                                                        Element.ALIGN_LEFT);

                                        if (lstAproveNoMadera.size() > 0) {
                                                for (SistemaManejoForestalDetalleEntity detalleEntity : lstAproveNoMadera) {

                                                        setearRowsColspanData(detalleEntity.getActividades(), 1, 1,
                                                                        table, Element.ALIGN_LEFT);
                                                        setearRowsColspanData(detalleEntity.getDescripcionSistema(), 1,
                                                                        1, table, Element.ALIGN_LEFT);
                                                        setearRowsColspanData(detalleEntity.getMaquinariasInsumos(), 1,
                                                                        1, table, Element.ALIGN_LEFT);
                                                        setearRowsColspanData(detalleEntity.getPersonalRequerido(), 1,
                                                                        1, table, Element.ALIGN_LEFT);
                                                        setearRowsColspanData(detalleEntity.getObservacion(), 1, 1,
                                                                        table, Element.ALIGN_LEFT);

                                                }
                                        }

                                        /*
                                         * setearRowsColspanData("Otros (especificar)", 1, 5, table,
                                         * Element.ALIGN_LEFT);
                                         * 
                                         * if (lstAproveOtros.size() > 0) {
                                         * for (SistemaManejoForestalDetalleEntity detalleEntity : lstAproveOtros) {
                                         * 
                                         * setearRowsColspanData(detalleEntity.getActividades(), 1, 1, table,
                                         * Element.ALIGN_LEFT);
                                         * setearRowsColspanData(detalleEntity.getDescripcionSistema(), 1, 1, table,
                                         * Element.ALIGN_LEFT);
                                         * setearRowsColspanData(detalleEntity.getMaquinariasInsumos(), 1, 1, table,
                                         * Element.ALIGN_LEFT);
                                         * setearRowsColspanData(detalleEntity.getPersonalRequerido(), 1, 1, table,
                                         * Element.ALIGN_LEFT);
                                         * setearRowsColspanData(detalleEntity.getObservacion(), 1, 1, table,
                                         * Element.ALIGN_LEFT);
                                         * }
                                         * }
                                         */
                                }
                        }
                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - procesarActividadesEquipos");
                }

                return table;
        }

        public PdfPTable procesarImpactosAmbientales(PdfWriter writer, Integer idPlanManejo) throws Exception {
                PdfPTable table = new PdfPTable(3);
                table.setWidthPercentage(95);

                try {
                        setearRowsColspanStatic("Actividades", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Descripción del impacto", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic(
                                        "Medidas de Prevención y/o Mitigación, incluido el Manejo de Residuos Sólidos",
                                        1, 1, table, Element.ALIGN_CENTER);

                        // 8 - Impactos ambientales dengativos
                        ImpactoAmbientalEntity impactoAmbientalEntity = new ImpactoAmbientalEntity();
                        impactoAmbientalEntity.setIdPlanManejo(idPlanManejo);
                        ResultClassEntity response = ambiental.ListarImpactoAmbiental(impactoAmbientalEntity);
                        if (response != null) {
                                List<ImpactoAmbientalDto> impactoAmbientalEntityList = (List<ImpactoAmbientalDto>) response
                                                .getData();
                                if (impactoAmbientalEntityList != null) {
                                        for (ImpactoAmbientalDto detalleEntity : impactoAmbientalEntityList) {

                                                setearRowsColspanData(detalleEntity.getActividad(), 1, 1, table,
                                                                Element.ALIGN_LEFT);
                                                setearRowsColspanData(detalleEntity.getDescripcion(), 1, 1, table,
                                                                Element.ALIGN_LEFT);
                                                setearRowsColspanData(detalleEntity.getMedidasPrevencion(), 1, 1, table,
                                                                Element.ALIGN_LEFT);
                                        }
                                }
                        }
                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - procesarImpactosAmbientales");
                }

                return table;
        }

        public PdfPTable createCronogramaActividadesAnios(PdfWriter writer, Integer idPlanManejo) throws Exception {

                PdfPTable table = new PdfPTable(15);
                table.setWidthPercentage(95);

                try {
                        CronogramaActividadEntity request = new CronogramaActividadEntity();
                        request.setCodigoProceso("DEMA");
                        request.setIdPlanManejo(idPlanManejo);
                        request.setIdCronogramaActividad(null);
                        List<CronogramaActividadEntity> lstcrono = cronograma.listarCronogramaActividad(request)
                                        .getData();

                        PdfPCell cell;
                        float[] values = new float[15];
                        for (int i = 0; i < values.length; i++) {
                                if (i == 0) {
                                        values[i] = 80;
                                } else {
                                        values[i] = 15;
                                }
                        }

                        table.setWidths(values);
                        int size = 30;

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
                        cell.setColspan(14);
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
                        cell.setRowspan(2);
                        cell.setFixedHeight(size);
                        table.addCell(cell);
                        Paragraph titlePara6 = new Paragraph("3", cabecera);
                        titlePara6.setAlignment(Element.ALIGN_CENTER);
                        cell = new PdfPCell(titlePara6);
                        cell.setRowspan(2);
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

                        String marca = "";
                        if (lstcrono != null) {
                                List<CronogramaActividadEntity> lstMaderable = lstcrono.stream()
                                                .filter(m -> m.getCodigoActividad().equals("APMADE"))
                                                .collect(Collectors.toList());
                                List<CronogramaActividadEntity> lstNoMaderable = lstcrono.stream()
                                                .filter(m -> m.getCodigoActividad().equals("APNMAD"))
                                                .collect(Collectors.toList());

                                // maderables
                                cell = new PdfPCell(new Paragraph("Aprovechamiento Maderable", cabecera));
                                cell.setColspan(15);
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                                for (CronogramaActividadEntity detalle : lstMaderable) {
                                        cell = new PdfPCell(new Paragraph(toString(detalle.getActividad()), contenido));
                                        cell.setFixedHeight(size);
                                        table.addCell(cell);
                                        List<CronogramaActividadDetalleEntity> lstDetalle = detalle.getDetalle()
                                                        .stream().filter(a -> a.getAnio() == 1)
                                                        .collect(Collectors.toList());
                                        if (lstDetalle != null) {
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 1)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses1.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses2 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 2)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses2.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeseS3 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 3)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeseS3.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses4 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 4)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses4.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses5 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 5)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses5.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses6 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 6)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses6.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses7 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 7)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses7.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses8 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 8)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses8.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses9 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 9)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses9.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses10 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 10)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses10.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses11 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 11)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses11.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses12 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 12)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses12.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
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
                                        List<CronogramaActividadDetalleEntity> lstDetalle2 = detalle.getDetalle()
                                                        .stream().filter(a -> a.getAnio() == 2)
                                                        .collect(Collectors.toList());
                                        if (lstDetalle2 != null) {
                                                cell = new PdfPCell(new Paragraph(lstDetalle2.size() > 0 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                        } else {
                                                cell = new PdfPCell(new Paragraph("", contenido));
                                                cell.setFixedHeight(size);
                                                table.addCell(cell);
                                        }
                                        List<CronogramaActividadDetalleEntity> lstDetalle3 = detalle.getDetalle()
                                                        .stream().filter(a -> a.getAnio() == 3)
                                                        .collect(Collectors.toList());
                                        if (lstDetalle3 != null) {
                                                cell = new PdfPCell(new Paragraph(lstDetalle3.size() > 0 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);

                                        } else {
                                                cell = new PdfPCell(new Paragraph("", contenido));
                                                cell.setFixedHeight(size);
                                                table.addCell(cell);
                                        }
                                }

                                // no maderables
                                cell = new PdfPCell(new Paragraph("Aprovechamiento No Maderable", cabecera));
                                cell.setColspan(15);
                                cell.setFixedHeight(size);
                                table.addCell(cell);
                                for (CronogramaActividadEntity detalle : lstNoMaderable) {
                                        cell = new PdfPCell(new Paragraph(detalle.getActividad() != null
                                                        ? detalle.getActividad().toString()
                                                        : "", contenido));
                                        cell.setFixedHeight(size);
                                        table.addCell(cell);
                                        List<CronogramaActividadDetalleEntity> lstDetalle = detalle.getDetalle()
                                                        .stream().filter(a -> a.getAnio() == 1)
                                                        .collect(Collectors.toList());
                                        if (lstDetalle != null) {
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses1 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 1)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses1.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses2 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 2)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses2.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeseS3 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 3)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeseS3.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses4 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 4)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses4.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses5 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 5)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses5.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses6 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 6)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses6.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses7 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 7)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses7.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses8 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 8)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses8.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses9 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 9)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses9.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses10 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 10)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses10.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses11 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 11)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses11.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                                List<CronogramaActividadDetalleEntity> lstDetalleMeses12 = detalle
                                                                .getDetalle().stream()
                                                                .filter(a -> a.getAnio() == 1 && a.getMes() == 12)
                                                                .collect(Collectors.toList());
                                                cell = new PdfPCell(new Paragraph(
                                                                lstDetalleMeses12.get(0).getMarcado() == 1 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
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
                                        List<CronogramaActividadDetalleEntity> lstDetalle2 = detalle.getDetalle()
                                                        .stream().filter(a -> a.getAnio() == 2)
                                                        .collect(Collectors.toList());
                                        if (lstDetalle2 != null) {
                                                cell = new PdfPCell(new Paragraph(lstDetalle2.size() > 0 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);
                                        } else {
                                                cell = new PdfPCell(new Paragraph("", contenido));
                                                cell.setFixedHeight(size);
                                                table.addCell(cell);
                                        }
                                        List<CronogramaActividadDetalleEntity> lstDetalle3 = detalle.getDetalle()
                                                        .stream().filter(a -> a.getAnio() == 3)
                                                        .collect(Collectors.toList());
                                        if (lstDetalle3 != null) {
                                                cell = new PdfPCell(new Paragraph(lstDetalle3.size() > 0 ? "X" : "",
                                                                contenido));
                                                cell.setFixedHeight(size);
                                                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                                                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                                                table.addCell(cell);

                                        } else {
                                                cell = new PdfPCell(new Paragraph("", contenido));
                                                cell.setFixedHeight(size);
                                                table.addCell(cell);
                                        }
                                }
                        }
                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - createCronogramaActividadesAnios");
                }
                return table;
        }

        public PdfPTable anexos3(PdfWriter writer, Integer idPlanManejo) throws Exception {
                PdfPTable table = new PdfPTable(8);
                table.setWidthPercentage(95);

                setearRowsColspanStatic("N° Individuo (Código)", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Especie (nombre en español)", 2, 1, table, Element.ALIGN_CENTER);
                //setearRowsColspanStatic("Nombre científico", 2, 1, table, Element.ALIGN_CENTER);
                //setearRowsColspanStatic("Nombre nativo", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Coordenadas UTM", 1, 2, table, Element.ALIGN_CENTER);
                //setearRowsColspanStatic("N° de árbol", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Producto", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Unidad de medida (kg,l,t)", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Cantidad", 2, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Observaciones", 2, 1, table, Element.ALIGN_CENTER);

                setearRowsColspanStatic("Este", 1, 1, table, Element.ALIGN_CENTER);
                setearRowsColspanStatic("Norte", 1, 1, table, Element.ALIGN_CENTER);

                try {
                        InventarioCensoForestalQueryRequest request = new InventarioCensoForestalQueryRequest();
                        request.setIdPlanManejo(idPlanManejo);
                        request.setTipo("TCENCENNM");
                        ResultClassEntity result = inventarioCensoForestalService.encontrarDataPor(request);
                        if (result != null && result.getSuccess() == true) {
                                Map<String, Object> dtos = (Map<String, Object>) result.getData();
                                InventarioForestalResponse response = (InventarioForestalResponse) dtos
                                                .get("TPUESPECIE");
                                if (response.getFeatures() != null) {
                                        List<InventarioForestalResponse.Detalle> detalles = (List<InventarioForestalResponse.Detalle>) response
                                                        .getFeatures();
                                        for (InventarioForestalResponse.Detalle detalle : detalles) {
                                                setearRowsColspanData(detalle.getCodigo(), 1, 1, table,
                                                                Element.ALIGN_CENTER);
                                                setearRowsColspanData(detalle.getNombreComun(), 1, 1, table,
                                                                Element.ALIGN_CENTER);
                                                /*setearRowsColspanData(detalle.getNombreCientifico(), 1, 1, table,
                                                                Element.ALIGN_CENTER);
                                                setearRowsColspanData(detalle.getNombreNativo(), 1, 1, table,
                                                                Element.ALIGN_CENTER);*/
                                                setearRowsColspanData(convertDoubleToTwoDecimals(detalle.getX()), 1, 1,
                                                                table,
                                                                Element.ALIGN_RIGHT);
                                                setearRowsColspanData(convertDoubleToTwoDecimals(detalle.getY()), 1, 1,
                                                                table,
                                                                Element.ALIGN_RIGHT);
                                                /*setearRowsColspanData(detalle.getNumeroArbol(), 1, 1, table,
                                                                Element.ALIGN_CENTER);*/
                                                setearRowsColspanData(detalle.getTipoProducto(), 1, 1, table, Element.ALIGN_CENTER);
                                                setearRowsColspanData(detalle.getUnidadMedida(), 1, 1, table, Element.ALIGN_CENTER);
                                                setearRowsColspanData(convertDoubleNoDecimals(detalle.getCantidad()), 1,
                                                                1, table, Element.ALIGN_CENTER);
                                                setearRowsColspanData(detalle.getObservacion(), 1, 1, table,
                                                                Element.ALIGN_CENTER);
                                        }
                                }
                        }
                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - anexos3 " + e.getMessage());
                }

                return table;
        }

        public PdfPTable anexos2(PdfWriter writer, Integer idPlanManejo) throws Exception {
                PdfPTable table = new PdfPTable(9);
                table.setWidthPercentage(95);
                try {
                        InventarioCensoForestalQueryRequest request = new InventarioCensoForestalQueryRequest();
                        request.setIdPlanManejo(idPlanManejo);
                        request.setTipo("TCENCEN");
                        ResultClassEntity result = inventarioCensoForestalService.encontrarPor(request);

                        setearRowsColspanStatic("N° Árbol (Código)", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Especie", 1, 2, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Coordenadas UTM", 1, 2, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Diámetro (m)", 2, 1, table, Element.ALIGN_CENTER);

                        setearRowsColspanStatic("Altura comercial (m)", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Volumen comercial m3(r)", 2, 1, table, Element.ALIGN_CENTER);
                        //setearRowsColspanStatic("Condición", 2, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Observaciones", 2, 1, table, Element.ALIGN_CENTER);
                        // segunda fila
                        setearRowsColspanStatic("Nombre común en español", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Nombre científico", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Este", 1, 1, table, Element.ALIGN_CENTER);
                        setearRowsColspanStatic("Norte", 1, 1, table, Element.ALIGN_CENTER);
                        Map<String, Object> dtos = new HashMap<>();
                        if (result != null) {
                                dtos = (Map<String, Object>) result.getData();
                        }

                        InventarioForestalResponse response = (InventarioForestalResponse) dtos.get("TPUESPECIE");
                        if (response.getFeatures() != null) {
                                Double totalVolumen = 0.0;
                                List<InventarioForestalResponse.Detalle> detalles = (List<InventarioForestalResponse.Detalle>) response
                                                .getFeatures();
                                for (InventarioForestalResponse.Detalle det : detalles) {
                                        totalVolumen += det.getVolumen();
                                }

                                Map<Object, List<InventarioForestalResponse.Detalle>> itemsByTeam = new HashMap<Object, List<InventarioForestalResponse.Detalle>>();
                                itemsByTeam = detalles.stream().collect(Collectors
                                                .groupingBy(t -> (t.getParcela() != null) ? t.getParcela() : "null"));
                                for (Map.Entry<Object, List<InventarioForestalResponse.Detalle>> entry : itemsByTeam
                                                .entrySet()) {
                                        String sector = entry.getKey().equals("null") ? "" : entry.getKey().toString();
                                        setearRowsColspanData("Anexo o sector: " + sector, 1, 9, table,
                                                        Element.ALIGN_LEFT);
                                        for (InventarioForestalResponse.Detalle detalle : entry.getValue()) {
                                                setearRowsColspanData(detalle.getCodigo(), 1, 1, table,
                                                                Element.ALIGN_CENTER);
                                                setearRowsColspanData(detalle.getNombreComun(), 1, 1, table,
                                                                Element.ALIGN_CENTER);
                                                setearRowsColspanData(detalle.getNombreCientifico(), 1, 1, table,
                                                                Element.ALIGN_CENTER);
                                                setearRowsColspanData(convertDoubleToTwoDecimals(detalle.getX()), 1, 1,
                                                                table, Element.ALIGN_RIGHT);
                                                setearRowsColspanData(convertDoubleToTwoDecimals(detalle.getY()), 1, 1,
                                                                table, Element.ALIGN_RIGHT);
                                                                setearRowsColspanData(toString(detalle.getDap() / 100), 1, 1, table,
                                                                Element.ALIGN_CENTER);
                                                setearRowsColspanData(
                                                                convertDoubleToThreeDecimalsSm2(
                                                                                detalle.getAlturaComercial()),
                                                                1, 1, table, Element.ALIGN_CENTER);               
                                                setearRowsColspanData(
                                                                convertDoubleToThreeDecimalsSm(detalle.getVolumen()), 1,
                                                                1, table, Element.ALIGN_CENTER);
                                                //setearRowsColspanData(detalle.getCondicion(), 1, 1, table,Element.ALIGN_CENTER);
                                                setearRowsColspanData(detalle.getObservacion(), 1, 1, table,
                                                                Element.ALIGN_CENTER);
                                        }
                                }

                                setearRowsColspanStatic("Total", 1, 6, table, Element.ALIGN_LEFT);
                                setearRowsColspanStatic(convertDoubleToThreeDecimalsSm(totalVolumen), 1, 1, table,
                                                Element.ALIGN_CENTER);
                                setearRowsColspanStatic("", 1, 1, table,
                                                Element.ALIGN_CENTER);
                                setearRowsColspanStatic("", 1, 1, table,
                                                Element.ALIGN_CENTER);
                        }

                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - anexos2 " + e.getMessage());
                }
                return table;
        }

        private InputStream analisisAnexo(Integer idPlanManejo, String idTipoDocumento) throws Exception {
                InputStream inputStream = null;
                Image imagen = null;
                PlanManejoArchivoEntity archivoAdjunto = new PlanManejoArchivoEntity();
                ArchivoEntity fileArchivoAdjunto = new ArchivoEntity();
                try {
                        archivoAdjunto.setIdPlanManejo(idPlanManejo);
                        archivoAdjunto.setSubCodigoProceso(null);
                        ResultClassEntity result = this.planManejoRepository
                                        .ListarPorFiltroPlanManejoArchivo(archivoAdjunto);
                        archivoAdjunto = null;
                        List<PlanManejoArchivoEntity> items = new ArrayList<>();

                        if (result != null && result.getSuccess() && result.getData() != null) {
                                items = (List<PlanManejoArchivoEntity>) result.getData();
                                if (items.size() > 0) {
                                        for (PlanManejoArchivoEntity element : items) {
                                                ResultClassEntity<ArchivoEntity> file = archivoRepository
                                                                .obtenerArchivo(element.getIdArchivo());

                                                if (file != null && file.getSuccess() && file.getData() != null
                                                                && file.getData().getFile() != null) {

                                                        if (element.getIdTipoDocumento().equals(idTipoDocumento)) {
                                                                fileArchivoAdjunto = file.getData();
                                                                archivoAdjunto = element;
                                                                if (!archivoAdjunto.getExtension().equals(".pdf")) {
                                                                        imagen = Image.getInstance(
                                                                                        file.getData().getFile());
                                                                        imagen.scaleAbsolute(350f, 350f);
                                                                        imagen.setAlignment(Image.MIDDLE);
                                                                }
                                                        }
                                                }
                                        }
                                }

                        }

                        if (archivoAdjunto != null) {

                                if (archivoAdjunto.getNombre() != null &&
                                                archivoAdjunto.getExtension().equals(".pdf")) {

                                        inputStream = new ByteArrayInputStream(fileArchivoAdjunto.getFile());
                                } else {

                                        Document documentSec14 = new Document(PageSize.A4, 40, 40, 40, 40);
                                        documentSec14.setMargins(60, 60, 40, 40);
                                        Rectangle rectangle = new Rectangle(842.0F, 595.0F);
                                        rectangle = new Rectangle(842.0F, 595.0F);
                                        documentSec14.setPageSize(rectangle);

                                        File sec14 = File.createTempFile("anexoA", ".pdf");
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

                                        byte[] fileContentAnexoA = Files.readAllBytes(sec14.toPath());
                                        InputStream isA = new ByteArrayInputStream(fileContentAnexoA);

                                        return isA;
                                }
                        }
                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - analisisAnexo" + e.getMessage());
                        e.printStackTrace();
                }

                return inputStream;

        }

        private InputStream encontrarAnexo(Integer idPlanManejo, String idTipoDocumento) throws Exception {
                InputStream inputStream = null;
                Image imagen = null;
                ArchivoEntity fileArchivoAdjunto = null;
                try {
                        //InformacionGeneralDEMAEntity o = new InformacionGeneralDEMAEntity();
                        //o.setIdPlanManejo(idPlanManejo);
                        //o.setCodigoProceso("DEMA");
                        //o = infoGeneralDemaRepo.listarInformacionGeneralDema(o).getData().get(0);

                        InformacionGeneralDto info = new InformacionGeneralDto();
                        InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
                        oip.setIdPlanManejo(idPlanManejo);
                        var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
                        if(listInfo!=null && !listInfo.isEmpty()){
                                info = listInfo.get(0);
                        }
                        //EPB 05/03/2025: codigo:recuperararchivospermisos
                        ResultClassEntity respuesta = this.servicioSolicitudPermiso
                                        .encontrarDocumentos(0);
                        if (respuesta.getSuccess() == true && respuesta.getData() != null) {
                                List<DocumentoEntity> itemsDocumentos = (List<DocumentoEntity>) respuesta.getData();
                                if (itemsDocumentos.size() > 0) {
                                        itemsDocumentos = itemsDocumentos.stream()
                                                        .filter(t -> t.getCodigo().equals(idTipoDocumento))
                                                        .collect(Collectors.toList());
                                        if (itemsDocumentos.size() > 0) {
                                                DocumentoEntity documento = itemsDocumentos.get(0);
                                                ResultClassEntity<ArchivoEntity> file = archivoRepository
                                                                .obtenerArchivo(documento.getIdArchivo());

                                                if (file != null && file.getSuccess() && file.getData() != null
                                                                && file.getData().getFile() != null) {
                                                        fileArchivoAdjunto = file.getData();
                                                        // archivoAdjunto = documento;
                                                        if (!fileArchivoAdjunto.getExtension().equals(".pdf")) {
                                                                imagen = Image.getInstance(file.getData().getFile());
                                                                imagen.scaleAbsolute(350f, 350f);
                                                                imagen.setAlignment(Image.MIDDLE);
                                                        }

                                                }
                                        }
                                }
                        }
                        if (fileArchivoAdjunto != null) {

                                if (fileArchivoAdjunto.getNombre() != null
                                                && fileArchivoAdjunto.getExtension().equals(".pdf")) {
                                        inputStream = new ByteArrayInputStream(fileArchivoAdjunto.getFile());
                                } else {
                                        Document documentSec14 = new Document(PageSize.A4, 40, 40, 40, 40);
                                        documentSec14.setMargins(60, 60, 40, 40);
                                        Rectangle rectangle = new Rectangle(842.0F, 595.0F);
                                        rectangle = new Rectangle(842.0F, 595.0F);
                                        documentSec14.setPageSize(rectangle);

                                        File sec14 = File.createTempFile("anexoA", ".pdf");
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

                                        byte[] fileContentAnexoA = Files.readAllBytes(sec14.toPath());
                                        InputStream isA = new ByteArrayInputStream(fileContentAnexoA);

                                        return isA;
                                }
                        }

                } catch (Exception e) {
                        log.error("ArchivoPDFDEMAServiceImpl - encontrarAnexo" + e.getMessage());
                        e.printStackTrace();
                }

                return inputStream;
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

        public static String toString(Object o) {
                if (o == null || o.equals("null")) {
                        return "";
                }
                return o.toString();
        }

        public String redondearDecimales(double valorInicial, int numeroDecimales) {
                double parteEntera, resultado;
                BigDecimal number = new BigDecimal(valorInicial);
                long iPart = number.longValue();
                BigDecimal fraccion = number.remainder(BigDecimal.ONE);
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

        private static void setearRowsColspanStatic(String dato, Integer row, Integer colum, PdfPTable table,
                        Integer alignHorizontal) {

                PdfPCell c = new PdfPCell(new Phrase(dato, contenido));
                Color colorBody = new Color(242, 242, 242);

                c.setBackgroundColor(colorBody);
                c.setPadding(5);
                c.setHorizontalAlignment(alignHorizontal);
                c.setVerticalAlignment(Element.ALIGN_CENTER);
                if (row > 1)
                        c.setRowspan(row);
                if (colum > 1)
                        c.setColspan(colum);
                c.setMinimumHeight(20);
                table.addCell(c);
        }

        private static void setearRowsColspanData(String dato, Integer row, Integer colum, PdfPTable table,
                        Integer alignHorizontal) {

                dato = dato != null && dato.equals("null") == false ? dato : "";
                PdfPCell c = new PdfPCell(new Phrase(dato, contenido));

                c.setPadding(5);
                c.setHorizontalAlignment(alignHorizontal);
                c.setVerticalAlignment(Element.ALIGN_CENTER);
                c.setRowspan(row);
                c.setColspan(colum);
                c.setMinimumHeight(20);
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

        private String convertDoubleToThreeDecimalsSm3(Double d) {

                String data = "";
                if (d != null) {
                        DecimalFormat formatter = new DecimalFormat("#,##0.000");
                        data = formatter.format(d);
                }
                return data;
        }

        private String convertDoubleToThreeDecimalsSm4(Double d) {

                String data = "";
                if (d != null) {
                        DecimalFormat formatter = new DecimalFormat("#,##0.0000");
                        data = formatter.format(d);
                }
                return data;
        }

        private String convertDoubleToThreeDecimalsSm2(Double d) {

                String data = "";
                if (d != null) {
                        DecimalFormat formatter = new DecimalFormat("#,##0.00");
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
}
