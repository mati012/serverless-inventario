package com.example.functions.warehouse.model;

public class Warehouse {
  public Long id;
  public String nombre;
  public String direccion;

  public Warehouse() {}
  public Warehouse(Long id, String nombre, String direccion) {
    this.id = id; this.nombre = nombre; this.direccion = direccion;
  }
}
