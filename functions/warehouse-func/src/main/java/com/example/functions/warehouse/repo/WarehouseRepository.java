package com.example.functions.warehouse.repo;

import com.example.functions.warehouse.model.Warehouse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class WarehouseRepository {

  private final JdbcTemplate jdbc;

  private static final RowMapper<Warehouse> RM = new RowMapper<Warehouse>() {
    @Override public Warehouse mapRow(ResultSet rs, int rowNum) throws SQLException {
      return new Warehouse(
        rs.getLong("ID"),
        rs.getString("NOMBRE"),
        rs.getString("DIRECCION")
      );
    }
  };

  public WarehouseRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

  public List<Warehouse> findAll() {
    return jdbc.query("SELECT ID, NOMBRE, DIRECCION FROM BODEGAS ORDER BY ID", RM);
  }

  public Optional<Warehouse> findById(Long id) {
    List<Warehouse> list = jdbc.query("SELECT ID, NOMBRE, DIRECCION FROM BODEGAS WHERE ID = ?", RM, id);
    return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
  }

  public Warehouse insert(Warehouse w) {
    jdbc.update("INSERT INTO BODEGAS (NOMBRE, DIRECCION) VALUES (?,?)", w.nombre, w.direccion);
    Long id = jdbc.queryForObject("SELECT MAX(ID) FROM BODEGAS", Long.class);
    return findById(id).orElseThrow();
  }

  public Warehouse update(Warehouse w) {
    jdbc.update("UPDATE BODEGAS SET NOMBRE = ?, DIRECCION = ? WHERE ID = ?", w.nombre, w.direccion, w.id);
    return findById(w.id).orElseThrow();
  }

  public void deleteById(Long id) {
    jdbc.update("DELETE FROM BODEGAS WHERE ID = ?", id);
  }
}
