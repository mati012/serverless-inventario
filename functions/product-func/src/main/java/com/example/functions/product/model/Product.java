package com.example.functions.product.model;

public class Product {
  public Long id;
  public String sku;
  public String nombre;
  public Integer stock;
  public Long bodegaId;

  public Product() {}
  public Product(Long id, String sku, String nombre, Integer stock, Long bodegaId) {
    this.id = id; this.sku = sku; this.nombre = nombre; this.stock = stock; this.bodegaId = bodegaId;
  }
}
