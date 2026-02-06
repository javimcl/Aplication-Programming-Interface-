import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CuentaService } from '../../services/cuenta.service';
import { Cuenta } from '../../models/cuenta.model';

@Component({
  selector: 'app-cuentas',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './cuentas.component.html',
  styleUrls: ['./cuentas.component.css']
})
export class CuentasComponent implements OnInit {
  cuentas: Cuenta[] = [];
  cuentaActual: Cuenta = this.crearCuentaVacia();
  modoEdicion = false;
  busqueda = '';
  mensaje = '';
  tipoMensaje: 'success' | 'error' = 'success';

  constructor(private cuentaService: CuentaService) {}

  ngOnInit(): void {
    // Inicialización
  }

  crearCuentaVacia(): Cuenta {
    return {
      numeroCuenta: undefined as any,
      tipoCuenta: '',
      saldoInicial: undefined as any,
      estado: 'Activo',
      identificacion: ''
    };
  }

  buscar(): void {
    if (!this.busqueda.trim()) {
      this.mostrarMensaje('Ingrese una identificación para buscar', 'error');
      return;
    }

    console.log('Buscando cuentas para identificación:', this.busqueda);

    this.cuentaService.obtenerPorIdentificacion(this.busqueda).subscribe({
      next: (cuentas) => {
        console.log('Cuentas encontradas:', cuentas);
        this.cuentas = cuentas;
        if (cuentas.length === 0) {
          this.mostrarMensaje('No se encontraron cuentas para esta identificación', 'error');
        } else {
          this.mostrarMensaje(`Se encontraron ${cuentas.length} cuenta(s)`, 'success');
        }
      },
      error: (error) => {
        console.error('Error al buscar cuentas:', error);
        console.error('Status:', error.status);
        console.error('Error body:', error.error);
        this.cuentas = [];
        const mensaje = error?.error?.message || error?.message || 'No se encontraron cuentas o el cliente no existe';
        this.mostrarMensaje(mensaje, 'error');
      }
    });
  }

  nuevo(): void {
    this.cuentaActual = this.crearCuentaVacia();
    this.modoEdicion = false;
  }

  guardar(): void {
    if (!this.validarCuenta()) {
      return;
    }

    if (this.modoEdicion && this.cuentaActual.idCuenta) {
      this.actualizar();
    } else {
      this.crear();
    }
  }

  crear(): void {
    const cuentaACrear = {
      ...this.cuentaActual,
      numeroCuenta: Number(this.cuentaActual.numeroCuenta),
      saldoInicial: Number(this.cuentaActual.saldoInicial),
      estado: this.cuentaActual.estado || 'Activo'
    };
    
    console.log('Datos a enviar:', JSON.stringify(cuentaACrear, null, 2));
    
    this.cuentaService.crear(cuentaACrear).subscribe({
      next: (cuenta) => {
        this.cuentas.push(cuenta);
        this.mostrarMensaje('Cuenta creada exitosamente', 'success');
        this.cuentaActual = this.crearCuentaVacia();
        // Recargar lista solo si hay una búsqueda activa
        if (this.busqueda && this.busqueda.trim()) {
          this.buscar();
        }
      },
      error: (error) => {
        console.error('Error al crear cuenta:', error);
        const mensaje = error?.error?.message || 'Error al crear la cuenta';
        this.mostrarMensaje(mensaje, 'error');
      }
    });
  }

  actualizar(): void {
    if (!this.cuentaActual.idCuenta) {
      this.mostrarMensaje('Error: ID de cuenta no encontrado', 'error');
      return;
    }
    
    const cuentaAActualizar = {
      idCuenta: this.cuentaActual.idCuenta,
      numero: this.cuentaActual.numero || Number(this.cuentaActual.numeroCuenta),
      tipoCuenta: this.cuentaActual.tipoCuenta,
      saldoInicial: Number(this.cuentaActual.saldoInicial),
      estado: this.cuentaActual.estado === 'Activo' || this.cuentaActual.estado === 'true' || this.cuentaActual.estado === 'True' ? 'Activo' : 'Inactivo',
      identificacion: this.cuentaActual.identificacion
    };
    
    console.log('Datos a actualizar:', JSON.stringify(cuentaAActualizar, null, 2));
    
    this.cuentaService.actualizar(this.cuentaActual.idCuenta, cuentaAActualizar).subscribe({
      next: (cuenta) => {
        const index = this.cuentas.findIndex(c => c.idCuenta === cuenta.idCuenta);
        if (index !== -1) {
          this.cuentas[index] = cuenta;
        }
        this.mostrarMensaje('Cuenta actualizada exitosamente', 'success');
        this.cuentaActual = this.crearCuentaVacia();
        this.modoEdicion = false;
      },
      error: (error) => {
        console.error('Error al actualizar cuenta:', error);
        const mensaje = error?.error?.message || 'Error al actualizar la cuenta';
        this.mostrarMensaje(mensaje, 'error');
      }
    });
  }

  editar(cuenta: Cuenta): void {
    this.cuentaActual = { 
      ...cuenta,
      // Normalizar el estado a "Activo" o "Inactivo"
      estado: cuenta.estado === 'Activo' || cuenta.estado === 'true' || cuenta.estado === 'True' ? 'Activo' : 'Inactivo'
    };
    this.modoEdicion = true;
  }

  eliminar(id: number | undefined): void {
    if (!id) {
      return;
    }

    if (!confirm('¿Está seguro de eliminar esta cuenta?')) {
      return;
    }

    this.cuentaService.eliminar(id).subscribe({
      next: () => {
        this.cuentas = this.cuentas.filter(c => c.idCuenta !== id);
        this.mostrarMensaje('Cuenta eliminada exitosamente', 'success');
      },
      error: () => {
        this.mostrarMensaje('Error al eliminar la cuenta', 'error');
      }
    });
  }

  validarCuenta(): boolean {
    const numeroCuenta = this.cuentaActual.numeroCuenta || this.cuentaActual.numero;
    
    // Validar que el número de cuenta exista
    if (!numeroCuenta || numeroCuenta === 0 || numeroCuenta === undefined) {
      this.mostrarMensaje('El número de cuenta es requerido', 'error');
      return false;
    }
    
    // Validar que sea solo números y tenga exactamente 10 dígitos
    const numeroCuentaStr = numeroCuenta.toString();
    if (!/^[0-9]+$/.test(numeroCuentaStr)) {
      this.mostrarMensaje('El número de cuenta solo debe contener números', 'error');
      return false;
    }
    
    if (numeroCuentaStr.length !== 10) {
      this.mostrarMensaje('El número de cuenta debe tener exactamente 10 dígitos', 'error');
      return false;
    }
    
    // Validar tipo de cuenta
    if (!this.cuentaActual.tipoCuenta || !this.cuentaActual.tipoCuenta.trim()) {
      this.mostrarMensaje('El tipo de cuenta es requerido', 'error');
      return false;
    }
    
    // Validar saldo inicial
    if (this.cuentaActual.saldoInicial === undefined || this.cuentaActual.saldoInicial === null) {
      this.mostrarMensaje('El saldo inicial es requerido', 'error');
      return false;
    }
    
    if (this.cuentaActual.saldoInicial < 0) {
      this.mostrarMensaje('El saldo inicial no puede ser negativo', 'error');
      return false;
    }
    
    // Validar identificación
    if (!this.cuentaActual.identificacion || !this.cuentaActual.identificacion.trim()) {
      this.mostrarMensaje('La identificación del cliente es requerida', 'error');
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

  obtenerEstadoNormalizado(estado: string): string {
    return estado === 'Activo' || estado === 'true' || estado === 'True' ? 'Activo' : 'Inactivo';
  }
}
