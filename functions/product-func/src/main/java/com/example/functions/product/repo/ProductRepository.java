package com.example.functions.product.repo;

import com.example.functions.product.model.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {

  private final JdbcTemplate jdbc;

  private static final RowMapper<Product> RM = new RowMapper<Product>() {
    @Override public Product mapRow(ResultSet rs, int rowNum) throws SQLException {
      return new Product(
        rs.getLong("ID"),
        rs.getString("SKU"),
        rs.getString("NOMBRE"),
        rs.getInt("STOCK"),
        (Long) rs.getObject("BODEGA_ID")
      );
    }
  };

  public ProductRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

  public List<Product> findAll() {
    return jdbc.query("SELECT ID, SKU, NOMBRE, STOCK, BODEGA_ID FROM PRODUCTOS ORDER BY ID", RM);
  }

  public Optional<Product> findById(Long id) {
    List<Product> list = jdbc.query("SELECT ID, SKU, NOMBRE, STOCK, BODEGA_ID FROM PRODUCTOS WHERE ID = ?", RM, id);
    return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
  }

  public Product insert(Product p) {
    jdbc.update("INSERT INTO PRODUCTOS (SKU, NOMBRE, STOCK, BODEGA_ID) VALUES (?,?,?,?)",
        p.sku, p.nombre, p.stock == null ? 0 : p.stock, p.bodegaId);
    // Recuperar ID recién creado (simple para Oracle: usar IDENTIFIER y secuencia implícita)
    Long id = jdbc.queryForObject("SELECT MAX(ID) FROM PRODUCTOS", Long.class);
    return findById(id).orElseThrow();
  }

  public Product update(Product p) {
    jdbc.update("UPDATE PRODUCTOS SET SKU = ?, NOMBRE = ?, STOCK = ?, BODEGA_ID = ? WHERE ID = ?",
        p.sku, p.nombre, p.stock, p.bodegaId, p.id);
    return findById(p.id).orElseThrow();
  }

  public void deleteById(Long id) {
    jdbc.update("DELETE FROM PRODUCTOS WHERE ID = ?", id);
  }
}
