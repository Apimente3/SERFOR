package pe.gob.serfor.mcsniffs.service.impl;

import org.mockito.MockitoAnnotations;
import pe.gob.serfor.mcsniffs.entity.Parametro.DatosTHDto;
import pe.gob.serfor.mcsniffs.entity.ParametroValorEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.CensoForestalRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import pe.gob.serfor.mcsniffs.repository.PlanManejoRepository;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

public class CensoForestalDetalleServiceImplTest {

    @InjectMocks
    private CensoForestalDetalleServiceImpl censoForestalDetalleService;

    @Mock
    private CensoForestalRepository censoForestalRepository;

    @Mock
    private PlanManejoRepository planManejoRepository;

    @BeforeEach
    public void setup() throws Exception {
      censoForestalDetalleService = new CensoForestalDetalleServiceImpl();
      MockitoAnnotations.initMocks(this);
    }

    @Test
    public void shouldReturnDatosTHWhenIdPlanDeManejoIsProvided() throws Exception {
      DatosTHDto datosTHDto = new DatosTHDto();
      when(censoForestalRepository.ContratoObtener(1)).thenReturn(datosTHDto);
      when(planManejoRepository.listarPorPlanManejoBloqueQuinquenal(1)).thenReturn(new ResultClassEntity<>());
      when(censoForestalRepository.listarPorPlanManejoParcelaCorta(1)).thenReturn(new ArrayList<>());
      when(censoForestalRepository.listarPorPlanManejoFrenteCorta(1)).thenReturn(new ArrayList<>());

      ResultClassEntity<DatosTHDto> result = censoForestalDetalleService.ListaDatosTHObtener(1);

      assertEquals(datosTHDto, result.getData());
    }

    @Test
    public void shouldThrowExceptionWhenIdPlanDeManejoIsNull() throws Exception {
      when(censoForestalRepository.ContratoObtener(null)).thenThrow(new Exception());

      assertThrows(Exception.class, () -> censoForestalDetalleService.ListaDatosTHObtener(null));
    }
  }
