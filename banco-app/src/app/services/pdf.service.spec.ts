import { PdfService } from './pdf.service';
import { MovimientoReporte } from '../models/movimiento.model';

describe('PdfService', () => {
  let service: PdfService;

  beforeEach(() => {
    service = new PdfService();
  });

  it('deberia crear el servicio', () => {
    expect(service).toBeTruthy();
  });

  describe('generarReportePDF', () => {
    it('deberia generar PDF sin errores con datos validos', () => {
      const mockMovimientos: MovimientoReporte[] = [
        {
          fecha: '2024-01-01',
          cliente: 'Test Cliente',
          numeroCuenta: '1234567890',
          tipo: 'Ahorro',
          saldoInicial: 1000,
          estado: true,
          movimiento: 500,
          saldoDisponible: 1500
        }
      ];

      const fechaInicio = '2024-01-01';
      const fechaFin = '2024-01-31';

      expect(() => {
        service.generarReportePDF(mockMovimientos, fechaInicio, fechaFin);
      }).not.toThrow();
    });

    it('deberia manejar lista vacia de movimientos', () => {
      const mockMovimientos: MovimientoReporte[] = [];
      const fechaInicio = '2024-01-01';
      const fechaFin = '2024-01-31';

      expect(() => {
        service.generarReportePDF(mockMovimientos, fechaInicio, fechaFin);
      }).not.toThrow();
    });

    it('deberia manejar multiples movimientos', () => {
      const mockMovimientos: MovimientoReporte[] = [
        {
          fecha: '2024-01-01',
          cliente: 'Cliente 1',
          numeroCuenta: '1111111111',
          tipo: 'Ahorro',
          saldoInicial: 1000,
          estado: true,
          movimiento: 500,
          saldoDisponible: 1500
        },
        {
          fecha: '2024-01-02',
          cliente: 'Cliente 2',
          numeroCuenta: '2222222222',
          tipo: 'Corriente',
          saldoInicial: 2000,
          estado: false,
          movimiento: -300,
          saldoDisponible: 1700
        }
      ];

      const fechaInicio = '2024-01-01';
      const fechaFin = '2024-01-31';

      expect(() => {
        service.generarReportePDF(mockMovimientos, fechaInicio, fechaFin);
      }).not.toThrow();
    });
  });
});
