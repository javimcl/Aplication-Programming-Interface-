export interface Movimiento {
  idMovimiento?: number;
  fecha?: string;
  tipoMovimiento: string;
  valor: number;
  saldo?: number;
  identificacion: string;
  numeroCuenta: string;
}

export interface MovimientoReporte {
  fecha: string;
  cliente: string;
  numeroCuenta: string;
  tipo: string;
  saldoInicial: number;
  estado: boolean;
  movimiento: number;
  saldoDisponible: number;
}
