import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReporteService } from '../../services/reporte.service';
import { PdfService } from '../../services/pdf.service';
import { MovimientoReporte } from '../../models/movimiento.model';

@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reportes.component.html',
  styleUrls: ['./reportes.component.css']
})
export class ReportesComponent implements OnInit {
  movimientos: MovimientoReporte[] = [];
  identificacion = '';
  fechaInicio = '';
  fechaFin = '';
  mensaje = '';
  tipoMensaje: 'success' | 'error' = 'success';
  cargando = false;

  constructor(
    private readonly reporteService: ReporteService,
    private readonly pdfService: PdfService
  ) {}

  ngOnInit(): void {
    this.establecerFechasDefault();
  }

  establecerFechasDefault(): void {
    const hoy = new Date();
    const hace7Dias = new Date();
    hace7Dias.setDate(hoy.getDate() - 7);

    this.fechaFin = this.formatearFecha(hoy);
    this.fechaInicio = this.formatearFecha(hace7Dias);
  }

  formatearFecha(fecha: Date): string {
    const year = fecha.getFullYear();
    const month = String(fecha.getMonth() + 1).padStart(2, '0');
    const day = String(fecha.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  buscar(): void {
    if (!this.validarDatos()) {
      return;
    }

    this.cargando = true;
    this.reporteService.obtenerReporte(this.identificacion, this.fechaInicio, this.fechaFin).subscribe({
      next: (movimientos) => {
        this.movimientos = movimientos;
        this.cargando = false;
        if (movimientos.length === 0) {
          this.mostrarMensaje('No se encontraron movimientos para los criterios especificados', 'error');
        } else {
          this.mostrarMensaje(`Se encontraron ${movimientos.length} movimiento(s)`, 'success');
        }
      },
      error: (error) => {
        console.error('Error al obtener el reporte:', error);
        this.movimientos = [];
        this.cargando = false;
        const mensaje = error?.error?.message || 'Error al obtener el reporte';
        this.mostrarMensaje(mensaje, 'error');
      }
    });
  }

  descargarPDF(): void {
    if (this.movimientos.length === 0) {
      this.mostrarMensaje('No hay datos para exportar', 'error');
      return;
    }

    try {
      this.pdfService.generarReportePDF(this.movimientos, this.fechaInicio, this.fechaFin);
      this.mostrarMensaje('PDF generado exitosamente', 'success');
    } catch (error) {
      this.mostrarMensaje('Error al generar el PDF', 'error');
    }
  }

  validarDatos(): boolean {
    if (!this.identificacion?.trim()) {
      this.mostrarMensaje('La identificación del cliente es requerida', 'error');
      return false;
    }

    if (!this.fechaInicio || !this.fechaFin) {
      this.mostrarMensaje('Debe seleccionar ambas fechas', 'error');
      return false;
    }

    const inicio = new Date(this.fechaInicio);
    const fin = new Date(this.fechaFin);

    if (inicio > fin) {
      this.mostrarMensaje('La fecha de inicio no puede ser mayor a la fecha fin', 'error');
      return false;
    }

    return true;
  }

  mostrarMensaje(mensaje: string, tipo: 'success' | 'error'): void {
    this.mensaje = mensaje;
    this.tipoMensaje = tipo;
    setTimeout(() => {
      this.mensaje = '';
    }, 3000);
  }

  calcularTotales(): { totalCreditos: number; totalDebitos: number; saldoFinal: number } {
    const totales = this.movimientos.reduce((acc, mov) => {
      if (mov.movimiento > 0) {
        acc.totalCreditos += mov.movimiento;
      } else {
        acc.totalDebitos += Math.abs(mov.movimiento);
      }
      return acc;
    }, { totalCreditos: 0, totalDebitos: 0 });

    return {
      ...totales,
      saldoFinal: totales.totalCreditos - totales.totalDebitos
    };
  }
}
