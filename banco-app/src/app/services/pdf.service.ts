import { Injectable } from '@angular/core';
import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';
import { MovimientoReporte } from '../models/movimiento.model';

@Injectable({
  providedIn: 'root'
})
export class PdfService {
  generarReportePDF(movimientos: MovimientoReporte[], fechaInicio: string, fechaFin: string): void {
    const doc = new jsPDF();
    
    doc.setFontSize(18);
    doc.text('Reporte de Movimientos', 14, 22);
    
    doc.setFontSize(11);
    doc.text(`Período: ${fechaInicio} - ${fechaFin}`, 14, 32);
    
    const tableData = movimientos.map(m => [
      m.fecha,
      m.cliente,
      m.numeroCuenta,
      m.tipo,
      m.saldoInicial.toFixed(2),
      m.estado ? 'Activo' : 'Inactivo',
      m.movimiento.toFixed(2),
      m.saldoDisponible.toFixed(2)
    ]);
    
    autoTable(doc, {
      startY: 40,
      head: [['Fecha', 'Cliente', 'N° Cuenta', 'Tipo', 'Saldo Inicial', 'Estado', 'Movimiento', 'Saldo Disponible']],
      body: tableData,
      theme: 'striped',
      headStyles: { fillColor: [41, 128, 185] },
      styles: { fontSize: 8 }
    });
    
    doc.save(`reporte_movimientos_${fechaInicio}_${fechaFin}.pdf`);
  }
}
