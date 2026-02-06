import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MovimientoService } from '../../services/movimiento.service';
import { Movimiento } from '../../models/movimiento.model';

@Component({
  selector: 'app-movimientos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './movimientos.component.html',
  styleUrls: ['./movimientos.component.css']
})
export class MovimientosComponent implements OnInit {
  movimientos: Movimiento[] = [];
  movimientoActual: Movimiento = this.crearMovimientoVacio();
  busqueda = '';
  mensaje = '';
  tipoMensaje: 'success' | 'error' = 'success';

  constructor(private movimientoService: MovimientoService) {}

  ngOnInit(): void {
    // Inicialización
  }

  crearMovimientoVacio(): Movimiento {
    return {
      tipoMovimiento: '',
      valor: 0,
      numeroCuenta: '',
      identificacion: ''
    };
  }

  buscar(): void {
    if (!this.busqueda.trim()) {
      this.mostrarMensaje('Ingrese un número de cuenta para buscar', 'error');
      return;
    }

    console.log('Buscando movimientos para cuenta:', this.busqueda);

    this.movimientoService.obtenerPorNumeroCuenta(this.busqueda).subscribe({
      next: (movimientos) => {
        console.log('Movimientos encontrados:', movimientos);
        this.movimientos = movimientos;
        if (movimientos.length === 0) {
          this.mostrarMensaje('No se encontraron movimientos para esta cuenta', 'error');
        } else {
          this.mostrarMensaje(`Se encontraron ${movimientos.length} movimiento(s)`, 'success');
        }
      },
      error: (error) => {
        console.error('Error al buscar movimientos:', error);
        this.movimientos = [];
        const mensaje = error?.error?.message || 'No se encontraron movimientos o la cuenta no existe';
        this.mostrarMensaje(mensaje, 'error');
      }
    });
  }

  nuevo(): void {
    this.movimientoActual = this.crearMovimientoVacio();
  }

  guardar(): void {
    if (!this.validarMovimiento()) {
      return;
    }
    this.crear();
  }

  crear(): void {
    const movimientoACrear = {
      ...this.movimientoActual,
      valor: Number(this.movimientoActual.valor)
    };
    
    console.log('Datos a enviar:', JSON.stringify(movimientoACrear, null, 2));
    
    this.movimientoService.crear(movimientoACrear).subscribe({
      next: (movimiento) => {
        this.movimientos.push(movimiento);
        this.mostrarMensaje('Movimiento creado exitosamente', 'success');
        this.movimientoActual = this.crearMovimientoVacio();
        // Recargar lista solo si hay una búsqueda activa
        if (this.busqueda && this.busqueda.trim()) {
          this.buscar();
        }
      },
      error: (error) => {
        console.error('Error al crear movimiento:', error);
        const mensaje = error?.error?.message || 'Error al crear el movimiento';
        this.mostrarMensaje(mensaje, 'error');
      }
    });
  }


  eliminar(id: number | undefined): void {
    if (!id) {
      return;
    }

    if (!confirm('¿Está seguro de eliminar este movimiento?')) {
      return;
    }

    this.movimientoService.eliminar(id).subscribe({
      next: () => {
        this.movimientos = this.movimientos.filter(m => m.idMovimiento !== id);
        this.mostrarMensaje('Movimiento eliminado exitosamente', 'success');
      },
      error: () => {
        this.mostrarMensaje('Error al eliminar el movimiento', 'error');
      }
    });
  }

  validarMovimiento(): boolean {
    if (!this.movimientoActual.identificacion || !this.movimientoActual.identificacion.trim()) {
      this.mostrarMensaje('La identificación del cliente es requerida', 'error');
      return false;
    }
    
    if (!this.movimientoActual.numeroCuenta || !this.movimientoActual.numeroCuenta.trim()) {
      this.mostrarMensaje('El número de cuenta es requerido', 'error');
      return false;
    }
    
    if (!this.movimientoActual.tipoMovimiento || !this.movimientoActual.tipoMovimiento.trim()) {
      this.mostrarMensaje('El tipo de movimiento es requerido', 'error');
      return false;
    }
    
    if (!this.movimientoActual.valor || this.movimientoActual.valor === 0) {
      this.mostrarMensaje('El valor debe ser mayor a cero', 'error');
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
}
