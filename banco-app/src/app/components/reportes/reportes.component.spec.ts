import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { FormsModule } from '@angular/forms';
import { of, throwError } from 'rxjs';
import { ReportesComponent } from './reportes.component';
import { ReporteService } from '../../services/reporte.service';
import { PdfService } from '../../services/pdf.service';
import { MovimientoReporte } from '../../models/movimiento.model';

describe('ReportesComponent', () => {
  let component: ReportesComponent;
  let fixture: ComponentFixture<ReportesComponent>;
  let reporteService: jest.Mocked<ReporteService>;
  let pdfService: jest.Mocked<PdfService>;

  const mockMovimientoReporte: MovimientoReporte = {
    fecha: '2024-01-01',
    cliente: 'Test Cliente',
    numeroCuenta: '1234567890',
    tipo: 'Ahorro',
    saldoInicial: 1000,
    estado: true,
    movimiento: 500,
    saldoDisponible: 1500
  };

  beforeEach(async () => {
    const reporteServiceMock = {
      obtenerReporte: jest.fn()
    };

    const pdfServiceMock = {
      generarReportePDF: jest.fn()
    };

    await TestBed.configureTestingModule({
      imports: [ReportesComponent, FormsModule],
      providers: [
        { provide: ReporteService, useValue: reporteServiceMock },
        { provide: PdfService, useValue: pdfServiceMock },
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(ReportesComponent);
    component = fixture.componentInstance;
    reporteService = TestBed.inject(ReporteService) as jest.Mocked<ReporteService>;
    pdfService = TestBed.inject(PdfService) as jest.Mocked<PdfService>;
    fixture.detectChanges();
  });

  it('deberia crear el componente', () => {
    expect(component).toBeTruthy();
  });

  describe('ngOnInit', () => {
    it('deberia establecer fechas por defecto', () => {
      expect(component.fechaInicio).toBeTruthy();
      expect(component.fechaFin).toBeTruthy();
    });
  });

  describe('formatearFecha', () => {
    it('deberia formatear fecha correctamente', () => {
      const fecha = new Date('2024-01-15');
      const resultado = component.formatearFecha(fecha);
      
      expect(resultado).toBe('2024-01-15');
    });

    it('deberia agregar ceros a la izquierda en mes y dia', () => {
      const fecha = new Date('2024-03-05');
      const resultado = component.formatearFecha(fecha);
      
      expect(resultado).toBe('2024-03-05');
    });
  });

  describe('buscar', () => {
    it('deberia buscar reporte exitosamente', () => {
      component.fechaInicio = '2024-01-01';
      component.fechaFin = '2024-01-31';
      reporteService.obtenerReporte.mockReturnValue(of([mockMovimientoReporte]));

      component.buscar();

      expect(reporteService.obtenerReporte).toHaveBeenCalledWith('2024-01-01', '2024-01-31');
      expect(component.movimientos.length).toBe(1);
      expect(component.cargando).toBe(false);
      expect(component.mensaje).toContain('Se encontraron 1 movimiento(s)');
    });

    it('deberia manejar error al buscar reporte', () => {
      component.fechaInicio = '2024-01-01';
      component.fechaFin = '2024-01-31';
      reporteService.obtenerReporte.mockReturnValue(throwError(() => new Error('Error')));

      component.buscar();

      expect(component.movimientos.length).toBe(0);
      expect(component.cargando).toBe(false);
      expect(component.mensaje).toBe('Error al obtener el reporte');
    });

    it('no deberia buscar si validacion falla', () => {
      component.fechaInicio = '';
      component.fechaFin = '';

      component.buscar();

      expect(reporteService.obtenerReporte).not.toHaveBeenCalled();
    });
  });

  describe('descargarPDF', () => {
    it('deberia generar PDF exitosamente', () => {
      component.movimientos = [mockMovimientoReporte];
      component.fechaInicio = '2024-01-01';
      component.fechaFin = '2024-01-31';

      component.descargarPDF();

      expect(pdfService.generarReportePDF).toHaveBeenCalledWith(
        [mockMovimientoReporte],
        '2024-01-01',
        '2024-01-31'
      );
      expect(component.mensaje).toBe('PDF generado exitosamente');
    });

    it('deberia mostrar error si no hay datos', () => {
      component.movimientos = [];

      component.descargarPDF();

      expect(pdfService.generarReportePDF).not.toHaveBeenCalled();
      expect(component.mensaje).toBe('No hay datos para exportar');
      expect(component.tipoMensaje).toBe('error');
    });

    it('deberia manejar error al generar PDF', () => {
      component.movimientos = [mockMovimientoReporte];
      component.fechaInicio = '2024-01-01';
      component.fechaFin = '2024-01-31';
      pdfService.generarReportePDF.mockImplementation(() => {
        throw new Error('Error PDF');
      });

      component.descargarPDF();

      expect(component.mensaje).toBe('Error al generar el PDF');
      expect(component.tipoMensaje).toBe('error');
    });
  });

  describe('validarFechas', () => {
    it('deberia validar fechas correctamente', () => {
      component.fechaInicio = '2024-01-01';
      component.fechaFin = '2024-01-31';

      const resultado = component.validarFechas();

      expect(resultado).toBe(true);
    });

    it('deberia fallar si falta fecha inicio', () => {
      component.fechaInicio = '';
      component.fechaFin = '2024-01-31';

      const resultado = component.validarFechas();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('Debe seleccionar ambas fechas');
    });

    it('deberia fallar si falta fecha fin', () => {
      component.fechaInicio = '2024-01-01';
      component.fechaFin = '';

      const resultado = component.validarFechas();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('Debe seleccionar ambas fechas');
    });

    it('deberia fallar si fecha inicio es mayor a fecha fin', () => {
      component.fechaInicio = '2024-01-31';
      component.fechaFin = '2024-01-01';

      const resultado = component.validarFechas();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La fecha de inicio no puede ser mayor a la fecha fin');
    });
  });

  describe('calcularTotales', () => {
    it('deberia calcular totales correctamente', () => {
      component.movimientos = [
        { ...mockMovimientoReporte, movimiento: 500 },
        { ...mockMovimientoReporte, movimiento: -200 },
        { ...mockMovimientoReporte, movimiento: 300 }
      ];

      const totales = component.calcularTotales();

      expect(totales.totalCreditos).toBe(800);
      expect(totales.totalDebitos).toBe(200);
      expect(totales.saldoFinal).toBe(600);
    });

    it('deberia retornar ceros si no hay movimientos', () => {
      component.movimientos = [];

      const totales = component.calcularTotales();

      expect(totales.totalCreditos).toBe(0);
      expect(totales.totalDebitos).toBe(0);
      expect(totales.saldoFinal).toBe(0);
    });

    it('deberia manejar solo creditos', () => {
      component.movimientos = [
        { ...mockMovimientoReporte, movimiento: 500 },
        { ...mockMovimientoReporte, movimiento: 300 }
      ];

      const totales = component.calcularTotales();

      expect(totales.totalCreditos).toBe(800);
      expect(totales.totalDebitos).toBe(0);
      expect(totales.saldoFinal).toBe(800);
    });

    it('deberia manejar solo debitos', () => {
      component.movimientos = [
        { ...mockMovimientoReporte, movimiento: -500 },
        { ...mockMovimientoReporte, movimiento: -300 }
      ];

      const totales = component.calcularTotales();

      expect(totales.totalCreditos).toBe(0);
      expect(totales.totalDebitos).toBe(800);
      expect(totales.saldoFinal).toBe(-800);
    });
  });

  describe('mostrarMensaje', () => {
    it('deberia mostrar mensaje y ocultarlo despues de 3 segundos', (done) => {
      jest.useFakeTimers();
      
      component.mostrarMensaje('Test mensaje', 'success');
      
      expect(component.mensaje).toBe('Test mensaje');
      expect(component.tipoMensaje).toBe('success');
      
      jest.advanceTimersByTime(3000);
      
      expect(component.mensaje).toBe('');
      
      jest.useRealTimers();
      done();
    });
  });
});
